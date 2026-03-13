package com.recruitment.system.resumescreening.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.adapter.AIResumeScreeningAdapter;
import com.recruitment.system.resumescreening.adapter.AiResumeScreeningCommand;
import com.recruitment.system.resumescreening.adapter.AiResumeScreeningResult;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningTaskEntity;
import com.recruitment.system.resumescreening.enums.ResumeScreeningResultStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeScreeningTaskStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningTaskRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ResumeScreeningAsyncProcessorImpl implements ResumeScreeningAsyncProcessor {

    private final ResumeScreeningTaskRepository taskRepository;
    private final ResumeScreeningResultRepository resultRepository;
    private final ResumeParseResultRepository parseResultRepository;
    private final CandidateRepository candidateRepository;
    private final TalentProfileVersionRepository profileVersionRepository;
    private final AIResumeScreeningAdapter aiResumeScreeningAdapter;
    private final AiCapabilityRuntimeService runtimeService;
    private final ResumeScreeningTaskStateMachine taskStateMachine;
    private final ObjectMapper objectMapper;

    public ResumeScreeningAsyncProcessorImpl(ResumeScreeningTaskRepository taskRepository,
                                             ResumeScreeningResultRepository resultRepository,
                                             ResumeParseResultRepository parseResultRepository,
                                             CandidateRepository candidateRepository,
                                             TalentProfileVersionRepository profileVersionRepository,
                                             AIResumeScreeningAdapter aiResumeScreeningAdapter,
                                             AiCapabilityRuntimeService runtimeService,
                                             ResumeScreeningTaskStateMachine taskStateMachine,
                                             ObjectMapper objectMapper) {
        this.taskRepository = taskRepository;
        this.resultRepository = resultRepository;
        this.parseResultRepository = parseResultRepository;
        this.candidateRepository = candidateRepository;
        this.profileVersionRepository = profileVersionRepository;
        this.aiResumeScreeningAdapter = aiResumeScreeningAdapter;
        this.runtimeService = runtimeService;
        this.taskStateMachine = taskStateMachine;
        this.objectMapper = objectMapper;
    }

    @Override
    @Async("resumeScreeningExecutor")
    @Transactional
    public void processTaskAsync(Long taskId) {
        ResumeScreeningTaskEntity task = taskRepository.findById(taskId).orElse(null);
        if (task == null || Boolean.TRUE.equals(task.getDeleted())) {
            return;
        }

        Long tenantId = task.getTenantId();
        taskStateMachine.validateTransition(task.getTaskStatus(), ResumeScreeningTaskStatusEnum.RUNNING);
        task.setTaskStatus(ResumeScreeningTaskStatusEnum.RUNNING);
        if (task.getStartedAt() == null) {
            task.setStartedAt(LocalDateTime.now());
        }
        taskRepository.save(task);

        TalentProfileVersionEntity profileVersion = profileVersionRepository
            .findByTenantIdAndIdAndDeletedFalse(tenantId, task.getTalentProfileVersionId()).orElse(null);
        if (profileVersion == null) {
            task.setTaskStatus(ResumeScreeningTaskStatusEnum.FAILED);
            task.setErrorMessage("Talent profile version missing");
            task.setEndedAt(LocalDateTime.now());
            taskRepository.save(task);
            return;
        }

        Map<String, Object> taskConfig = parseTaskConfig(task.getFilterJson());
        AiCapabilityRuntimeConfig runtimeConfig = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.RESUME_SCREENING);
        String model = pickModel(taskConfig, runtimeConfig);
        Double temperature = pickTemperature(taskConfig, runtimeConfig);
        Integer maxTokens = pickMaxTokens(taskConfig, runtimeConfig);

        List<ResumeScreeningResultEntity> pendingResults = resultRepository
            .findByTenantIdAndScreeningTaskIdAndResultStatusAndDeletedFalse(
                tenantId, task.getId(), ResumeScreeningResultStatusEnum.PENDING);

        for (ResumeScreeningResultEntity result : pendingResults) {
            processSingleResult(tenantId, profileVersion, result, model, temperature, maxTokens);
        }

        refreshTaskSummary(task);
    }

    private void processSingleResult(Long tenantId,
                                     TalentProfileVersionEntity profileVersion,
                                     ResumeScreeningResultEntity result,
                                     String model,
                                     Double temperature,
                                     Integer maxTokens) {
        try {
            ResumeParseResultEntity parseResult = parseResultRepository
                .findByIdAndTenantIdAndDeletedFalse(result.getResumeParseResultId(), tenantId)
                .orElseThrow(() -> new BusinessException("RS_404_003", "Resume parse result not found"));
            CandidateEntity candidate = candidateRepository.findByIdAndTenantIdAndDeletedFalse(result.getCandidateId(), tenantId)
                .orElseThrow(() -> new BusinessException("RS_404_001", "Candidate not found"));

            AiCapabilityRuntimeConfig config = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.RESUME_SCREENING);
            String systemPrompt = Optional.ofNullable(config.getSystemPrompt()).orElse("");
            String userPromptTemplate = Optional.ofNullable(config.getUserPromptTemplate()).orElse("");
            String userPrompt = renderTemplate(userPromptTemplate, Map.of(
                "candidateName", Optional.ofNullable(candidate.getCandidateName()).orElse(""),
                "talentProfileJson", profileVersion.getProfileContentJson(),
                "resumeRawText", Optional.ofNullable(parseResult.getRawText()).orElse(""),
                "resumeStructuredJson", Optional.ofNullable(parseResult.getStructuredJson()).orElse("{}")
            ));

            AiResumeScreeningResult aiResult = aiResumeScreeningAdapter.screening(AiResumeScreeningCommand.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .talentProfileJson(profileVersion.getProfileContentJson())
                .resumeRawText(parseResult.getRawText())
                .resumeStructuredJson(parseResult.getStructuredJson())
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .build());

            result.setResultStatus(ResumeScreeningResultStatusEnum.SUCCESS);
            result.setMatchScore(aiResult.getMatchScore());
            result.setMatchLevel(aiResult.getMatchLevel());
            result.setMatchedItems(writeValue(aiResult.getMatchedItems()));
            result.setUnmatchedItems(writeValue(aiResult.getUnmatchedItems()));
            result.setRiskTips(writeValue(aiResult.getRiskTips()));
            result.setRecommendationReason(aiResult.getRecommendationReason());
            result.setSuggestNextRound(aiResult.getSuggestNextRound());
            result.setAiModel(model);
            result.setAiTemperature(BigDecimal.valueOf(temperature));
            result.setAiMaxTokens(maxTokens);
            result.setAiRetryCount(aiResult.getRetryCount());
            result.setAiRequestPayload(aiResult.getRequestPayload());
            result.setAiResponsePayload(aiResult.getResponsePayload());
            result.setErrorCode(null);
            result.setErrorMessage(null);
            result.setCompletedAt(LocalDateTime.now());
        } catch (Exception ex) {
            result.setResultStatus(ResumeScreeningResultStatusEnum.FAILED);
            result.setErrorCode("RS_500_002");
            result.setErrorMessage(ex.getMessage());
            result.setCompletedAt(LocalDateTime.now());
            result.setAiRetryCount(result.getAiRetryCount() == null ? 1 : result.getAiRetryCount() + 1);
        }
        resultRepository.save(result);
    }

    private void refreshTaskSummary(ResumeScreeningTaskEntity task) {
        List<ResumeScreeningResultEntity> allResults = resultRepository
            .findByTenantIdAndScreeningTaskIdAndDeletedFalse(task.getTenantId(), task.getId());
        int total = allResults.size();
        int success = (int) allResults.stream().filter(item -> item.getResultStatus() == ResumeScreeningResultStatusEnum.SUCCESS).count();
        int failed = (int) allResults.stream().filter(item -> item.getResultStatus() == ResumeScreeningResultStatusEnum.FAILED).count();
        int pending = total - success - failed;

        task.setTotalCount(total);
        task.setSuccessCount(success);
        task.setFailedCount(failed);
        int progress = total == 0 ? 0 : (int) Math.floor(((success + failed) * 100.0) / total);
        task.setProgressPercent(progress);

        if (pending > 0) {
            task.setTaskStatus(ResumeScreeningTaskStatusEnum.RUNNING);
        } else if (success == total) {
            taskStateMachine.validateTransition(task.getTaskStatus(), ResumeScreeningTaskStatusEnum.SUCCESS);
            task.setTaskStatus(ResumeScreeningTaskStatusEnum.SUCCESS);
            task.setEndedAt(LocalDateTime.now());
        } else if (failed == total) {
            taskStateMachine.validateTransition(task.getTaskStatus(), ResumeScreeningTaskStatusEnum.FAILED);
            task.setTaskStatus(ResumeScreeningTaskStatusEnum.FAILED);
            task.setEndedAt(LocalDateTime.now());
        } else {
            taskStateMachine.validateTransition(task.getTaskStatus(), ResumeScreeningTaskStatusEnum.PARTIAL_SUCCESS);
            task.setTaskStatus(ResumeScreeningTaskStatusEnum.PARTIAL_SUCCESS);
            task.setEndedAt(LocalDateTime.now());
        }
        taskRepository.save(task);
    }

    private String pickModel(Map<String, Object> config, AiCapabilityRuntimeConfig runtimeConfig) {
        Object model = config.get("model");
        if (model instanceof String str && !str.isBlank()) {
            return str;
        }
        return runtimeConfig.getModelName();
    }

    private Double pickTemperature(Map<String, Object> config, AiCapabilityRuntimeConfig runtimeConfig) {
        Object temperature = config.get("temperature");
        if (temperature instanceof Number number) {
            return number.doubleValue();
        }
        return runtimeConfig.getTemperature() == null ? 0.2D : runtimeConfig.getTemperature().doubleValue();
    }

    private Integer pickMaxTokens(Map<String, Object> config, AiCapabilityRuntimeConfig runtimeConfig) {
        Object maxTokens = config.get("maxTokens");
        if (maxTokens instanceof Number number) {
            return number.intValue();
        }
        return runtimeConfig.getMaxTokens();
    }

    private Map<String, Object> parseTaskConfig(String json) {
        if (json == null || json.isBlank()) {
            return new HashMap<>();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            return new HashMap<>();
        }
    }

    private String renderTemplate(String template, Map<String, String> variables) {
        String rendered = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            rendered = rendered.replace("${" + entry.getKey() + "}", entry.getValue() == null ? "" : entry.getValue());
        }
        return rendered;
    }

    private String writeValue(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }
}

