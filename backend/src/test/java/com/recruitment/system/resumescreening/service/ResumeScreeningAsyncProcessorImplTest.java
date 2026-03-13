package com.recruitment.system.resumescreening.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;
import com.recruitment.system.resumescreening.adapter.AIResumeScreeningAdapter;
import com.recruitment.system.resumescreening.adapter.AiResumeScreeningResult;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningResultEntity;
import com.recruitment.system.resumescreening.entity.ResumeScreeningTaskEntity;
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
import com.recruitment.system.resumescreening.enums.HrMarkStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeScreeningResultStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeScreeningTaskStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.resumescreening.repository.ResumeParseResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningResultRepository;
import com.recruitment.system.resumescreening.repository.ResumeScreeningTaskRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import com.recruitment.system.talentprofile.repository.TalentProfileVersionRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumeScreeningAsyncProcessorImplTest {

    @Mock
    private ResumeScreeningTaskRepository taskRepository;
    @Mock
    private ResumeScreeningResultRepository resultRepository;
    @Mock
    private ResumeParseResultRepository parseResultRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private TalentProfileVersionRepository profileVersionRepository;
    @Mock
    private AIResumeScreeningAdapter aiResumeScreeningAdapter;
    @Mock
    private AiCapabilityRuntimeService runtimeService;
    @Mock
    private ResumeScreeningTaskStateMachine taskStateMachine;

    private ResumeScreeningAsyncProcessorImpl asyncProcessor;

    @BeforeEach
    void setUp() {
        asyncProcessor = new ResumeScreeningAsyncProcessorImpl(
            taskRepository,
            resultRepository,
            parseResultRepository,
            candidateRepository,
            profileVersionRepository,
            aiResumeScreeningAdapter,
            runtimeService,
            taskStateMachine,
            new ObjectMapper()
        );
    }

    @Test
    void shouldProcessTaskSuccessAndUpdateTaskSummary() {
        ResumeScreeningTaskEntity task = taskEntity();
        ResumeScreeningResultEntity pending = pendingResultEntity();
        ResumeParseResultEntity parseResult = new ResumeParseResultEntity();
        parseResult.setId(30L);
        parseResult.setCandidateId(20L);
        parseResult.setRawText("resume text");
        parseResult.setStructuredJson("{}");

        CandidateEntity candidate = new CandidateEntity();
        candidate.setId(20L);
        candidate.setCandidateName("Alice");
        candidate.setCandidateStatus(CandidateStatusEnum.SCREENING);

        TalentProfileVersionEntity profile = new TalentProfileVersionEntity();
        profile.setId(10L);
        profile.setProfileContentJson("{}");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(profileVersionRepository.findByTenantIdAndIdAndDeletedFalse(1001L, 10L)).thenReturn(Optional.of(profile));
        when(runtimeService.getRequiredConfig(AiCapabilityCodeEnum.RESUME_SCREENING)).thenReturn(runtimeConfig());
        when(resultRepository.findByTenantIdAndScreeningTaskIdAndResultStatusAndDeletedFalse(1001L, 1L, ResumeScreeningResultStatusEnum.PENDING))
            .thenReturn(List.of(pending));
        when(parseResultRepository.findByIdAndTenantIdAndDeletedFalse(30L, 1001L)).thenReturn(Optional.of(parseResult));
        when(candidateRepository.findByIdAndTenantIdAndDeletedFalse(20L, 1001L)).thenReturn(Optional.of(candidate));
        when(aiResumeScreeningAdapter.screening(any())).thenReturn(AiResumeScreeningResult.builder()
            .matchScore(new BigDecimal("88.5"))
            .matchLevel("HIGH")
            .matchedItems(List.of("Java"))
            .unmatchedItems(List.of("K8s"))
            .riskTips(List.of("missing cloud case"))
            .recommendationReason("overall match")
            .suggestNextRound(Boolean.TRUE)
            .retryCount(1)
            .requestPayload("{req}")
            .responsePayload("{resp}")
            .build());
        when(resultRepository.save(any(ResumeScreeningResultEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(resultRepository.findByTenantIdAndScreeningTaskIdAndDeletedFalse(1001L, 1L))
            .thenReturn(List.of(successResultEntity()));
        when(taskRepository.save(any(ResumeScreeningTaskEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        asyncProcessor.processTaskAsync(1L);

        ArgumentCaptor<ResumeScreeningResultEntity> resultCaptor = ArgumentCaptor.forClass(ResumeScreeningResultEntity.class);
        verify(resultRepository).save(resultCaptor.capture());
        Assertions.assertEquals(ResumeScreeningResultStatusEnum.SUCCESS, resultCaptor.getValue().getResultStatus());
        Assertions.assertEquals("HIGH", resultCaptor.getValue().getMatchLevel());

        ArgumentCaptor<ResumeScreeningTaskEntity> taskCaptor = ArgumentCaptor.forClass(ResumeScreeningTaskEntity.class);
        verify(taskRepository, org.mockito.Mockito.atLeastOnce()).save(taskCaptor.capture());
        ResumeScreeningTaskEntity finalTask = taskCaptor.getValue();
        Assertions.assertEquals(ResumeScreeningTaskStatusEnum.SUCCESS, finalTask.getTaskStatus());
        Assertions.assertEquals(100, finalTask.getProgressPercent());
    }

    @Test
    void shouldMarkResultFailedWhenAiCallThrows() {
        ResumeScreeningTaskEntity task = taskEntity();
        ResumeScreeningResultEntity pending = pendingResultEntity();
        ResumeParseResultEntity parseResult = new ResumeParseResultEntity();
        parseResult.setId(30L);
        parseResult.setCandidateId(20L);
        parseResult.setRawText("resume text");
        parseResult.setStructuredJson("{}");

        CandidateEntity candidate = new CandidateEntity();
        candidate.setId(20L);
        candidate.setCandidateName("Alice");
        candidate.setCandidateStatus(CandidateStatusEnum.SCREENING);

        TalentProfileVersionEntity profile = new TalentProfileVersionEntity();
        profile.setId(10L);
        profile.setProfileContentJson("{}");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(profileVersionRepository.findByTenantIdAndIdAndDeletedFalse(1001L, 10L)).thenReturn(Optional.of(profile));
        when(runtimeService.getRequiredConfig(AiCapabilityCodeEnum.RESUME_SCREENING)).thenReturn(runtimeConfig());
        when(resultRepository.findByTenantIdAndScreeningTaskIdAndResultStatusAndDeletedFalse(1001L, 1L, ResumeScreeningResultStatusEnum.PENDING))
            .thenReturn(List.of(pending));
        when(parseResultRepository.findByIdAndTenantIdAndDeletedFalse(30L, 1001L)).thenReturn(Optional.of(parseResult));
        when(candidateRepository.findByIdAndTenantIdAndDeletedFalse(20L, 1001L)).thenReturn(Optional.of(candidate));
        when(aiResumeScreeningAdapter.screening(any())).thenThrow(new RuntimeException("ai down"));
        when(resultRepository.save(any(ResumeScreeningResultEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(resultRepository.findByTenantIdAndScreeningTaskIdAndDeletedFalse(1001L, 1L))
            .thenReturn(List.of(failedResultEntity()));
        when(taskRepository.save(any(ResumeScreeningTaskEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        asyncProcessor.processTaskAsync(1L);

        ArgumentCaptor<ResumeScreeningResultEntity> resultCaptor = ArgumentCaptor.forClass(ResumeScreeningResultEntity.class);
        verify(resultRepository).save(resultCaptor.capture());
        Assertions.assertEquals(ResumeScreeningResultStatusEnum.FAILED, resultCaptor.getValue().getResultStatus());
        Assertions.assertEquals("RS_500_002", resultCaptor.getValue().getErrorCode());
    }

    private AiCapabilityRuntimeConfig runtimeConfig() {
        return AiCapabilityRuntimeConfig.builder()
            .capabilityCode(AiCapabilityCodeEnum.RESUME_SCREENING)
            .modelName("gpt-4.1-mini")
            .temperature(new BigDecimal("0.2"))
            .maxTokens(1800)
            .systemPrompt("sys")
            .userPromptTemplate("${candidateName}")
            .enabled(Boolean.TRUE)
            .build();
    }

    private ResumeScreeningTaskEntity taskEntity() {
        ResumeScreeningTaskEntity task = new ResumeScreeningTaskEntity();
        task.setId(1L);
        task.setTenantId(1001L);
        task.setTalentProfileVersionId(10L);
        task.setTaskStatus(ResumeScreeningTaskStatusEnum.PENDING);
        task.setTotalCount(1);
        task.setSuccessCount(0);
        task.setFailedCount(0);
        task.setProgressPercent(0);
        task.setRetryCount(0);
        task.setFilterJson("{}");
        return task;
    }

    private ResumeScreeningResultEntity pendingResultEntity() {
        ResumeScreeningResultEntity result = new ResumeScreeningResultEntity();
        result.setId(2L);
        result.setTenantId(1001L);
        result.setScreeningTaskId(1L);
        result.setCandidateId(20L);
        result.setResumeAttachmentId(21L);
        result.setResumeParseResultId(30L);
        result.setResultStatus(ResumeScreeningResultStatusEnum.PENDING);
        result.setAiRetryCount(0);
        result.setHrMarkStatus(HrMarkStatusEnum.UNMARKED);
        return result;
    }

    private ResumeScreeningResultEntity successResultEntity() {
        ResumeScreeningResultEntity result = pendingResultEntity();
        result.setResultStatus(ResumeScreeningResultStatusEnum.SUCCESS);
        return result;
    }

    private ResumeScreeningResultEntity failedResultEntity() {
        ResumeScreeningResultEntity result = pendingResultEntity();
        result.setResultStatus(ResumeScreeningResultStatusEnum.FAILED);
        return result;
    }
}
