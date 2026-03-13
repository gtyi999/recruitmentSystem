package com.recruitment.system.performance.service;

import com.recruitment.system.performance.adapter.AiPerformanceSummaryAdapter;
import com.recruitment.system.performance.adapter.AiPerformanceSummaryCommand;
import com.recruitment.system.performance.adapter.AiPerformanceSummaryResult;
import com.recruitment.system.performance.dto.PerformanceAnalyzeRequest;
import com.recruitment.system.performance.entity.PerformanceAiRecordEntity;
import com.recruitment.system.performance.entity.PerformanceAssessmentEntity;
import com.recruitment.system.performance.entity.PerformanceAttendanceLinkEntity;
import com.recruitment.system.performance.entity.PerformanceKpiRecordEntity;
import com.recruitment.system.performance.entity.PerformanceSupervisorReviewEntity;
import com.recruitment.system.performance.enums.PerformanceAiRecordStatusEnum;
import com.recruitment.system.performance.enums.PerformanceErrorCode;
import com.recruitment.system.performance.repository.PerformanceAiRecordRepository;
import com.recruitment.system.performance.vo.PerformanceMetricItemVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PerformanceAiSummaryServiceImpl implements PerformanceAiSummaryService {

    private final AiPerformanceSummaryAdapter aiAdapter;
    private final PerformancePromptService promptService;
    private final PerformanceAiRecordRepository aiRecordRepository;
    private final PerformanceSupportService supportService;

    public PerformanceAiSummaryServiceImpl(AiPerformanceSummaryAdapter aiAdapter,
                                           PerformancePromptService promptService,
                                           PerformanceAiRecordRepository aiRecordRepository,
                                           PerformanceSupportService supportService) {
        this.aiAdapter = aiAdapter;
        this.promptService = promptService;
        this.aiRecordRepository = aiRecordRepository;
        this.supportService = supportService;
    }

    @Override
    @Transactional
    public AiSummaryBundle summarize(Long assessmentId,
                                     PerformanceAssessmentEntity assessment,
                                     List<PerformanceMetricItemVO> metrics,
                                     List<PerformanceKpiRecordEntity> kpis,
                                     List<PerformanceAttendanceLinkEntity> attendanceLinks,
                                     List<PerformanceSupervisorReviewEntity> supervisorReviews,
                                     Map<String, Object> ruleResultMap,
                                     PerformanceAnalyzeRequest request) {
        String model = request.getModel() == null || request.getModel().isBlank()
            ? promptService.defaultModel() : request.getModel();
        Double temperature = request.getTemperature() == null ? promptService.defaultTemperature() : request.getTemperature();
        Integer maxTokens = request.getMaxTokens() == null ? promptService.defaultMaxTokens() : request.getMaxTokens();

        String systemPrompt = promptService.renderSystemPrompt();
        Map<String, Object> employeeData = new LinkedHashMap<>();
        employeeData.put("employeeNo", assessment.getEmployeeNo());
        employeeData.put("employeeName", assessment.getEmployeeName());
        employeeData.put("departmentName", assessment.getDepartmentName());
        employeeData.put("teamName", assessment.getTeamName());

        Map<String, Object> assessmentData = new LinkedHashMap<>();
        assessmentData.put("assessmentId", assessmentId);
        assessmentData.put("assessmentPeriod", assessment.getAssessmentPeriod());

        String userPrompt = promptService.renderUserPrompt(Map.of(
            "employeeJson", supportService.writeValue(employeeData),
            "assessmentJson", supportService.writeValue(assessmentData),
            "metricJson", supportService.writeValue(metrics),
            "kpiJson", supportService.writeValue(kpis),
            "attendanceJson", supportService.writeValue(attendanceLinks),
            "supervisorJson", supportService.writeValue(supervisorReviews),
            "ruleResultJson", supportService.writeValue(ruleResultMap),
            "customInstruction", request.getCustomInstruction() == null ? "" : request.getCustomInstruction()
        ));

        PerformanceAiRecordEntity record = new PerformanceAiRecordEntity();
        record.setAssessmentId(assessmentId);
        record.setModel(model);
        record.setTemperature(BigDecimal.valueOf(temperature));
        record.setMaxTokens(maxTokens);
        record.setPromptTemplateKey(promptService.promptTemplateKey());
        record.setPromptTemplateVersion(promptService.promptTemplateVersion());
        record.setSystemPrompt(systemPrompt);
        record.setUserPrompt(userPrompt);
        record.setGenerationStatus(PerformanceAiRecordStatusEnum.FAILED);
        record.setRetryCount(0);
        record.setStartedAt(LocalDateTime.now());

        try {
            AiPerformanceSummaryResult aiResult = aiAdapter.summarize(AiPerformanceSummaryCommand.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .ruleResultJson(supportService.writeValue(ruleResultMap))
                .build());

            record.setRequestPayload(aiResult.getRequestPayload());
            record.setResponsePayload(aiResult.getResponsePayload());
            record.setAiResultJson(supportService.writeValue(aiResult));
            record.setGenerationStatus(PerformanceAiRecordStatusEnum.SUCCESS);
            record.setRetryCount(aiResult.getRetryCount());
            record.setEndedAt(LocalDateTime.now());
            aiRecordRepository.save(record);

            return new AiSummaryBundle(
                aiResult.getOverallComment(),
                aiResult.getIndicatorSummary(),
                aiResult.getStrengths(),
                aiResult.getImprovements(),
                aiResult.getPromotionSuggestion(),
                aiResult.getRiskTips()
            );
        } catch (Exception ex) {
            record.setErrorCode(PerformanceErrorCode.AI_SUMMARY_FAILED.code());
            record.setErrorMessage(ex.getMessage());
            record.setEndedAt(LocalDateTime.now());
            aiRecordRepository.save(record);
            throw ex;
        }
    }
}
