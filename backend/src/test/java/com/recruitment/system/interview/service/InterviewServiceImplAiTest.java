package com.recruitment.system.interview.service;

import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.interview.adapter.AiInterviewEvaluationAdapter;
import com.recruitment.system.interview.adapter.AiInterviewQuestionAdapter;
import com.recruitment.system.interview.adapter.AiInterviewQuestionResult;
import com.recruitment.system.interview.dto.InterviewEvaluateRequest;
import com.recruitment.system.interview.dto.InterviewQuestionGenerateRequest;
import com.recruitment.system.interview.entity.InterviewPlanEntity;
import com.recruitment.system.interview.enums.InterviewErrorCode;
import com.recruitment.system.interview.enums.InterviewPlanStatusEnum;
import com.recruitment.system.interview.repository.InterviewAnswerRepository;
import com.recruitment.system.interview.repository.InterviewEvaluationRepository;
import com.recruitment.system.interview.repository.InterviewPlanRepository;
import com.recruitment.system.interview.repository.InterviewQuestionRepository;
import com.recruitment.system.interview.repository.InterviewRecordRepository;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import com.recruitment.system.resumescreening.entity.CandidateEntity;
import com.recruitment.system.resumescreening.entity.ResumeParseResultEntity;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceImplAiTest {

    @Mock
    private InterviewSupportService supportService;
    @Mock
    private InterviewPlanStateMachine stateMachine;
    @Mock
    private InterviewPromptService promptService;
    @Mock
    private com.recruitment.system.interview.config.InterviewQuestionAiProperties questionAiProperties;
    @Mock
    private com.recruitment.system.interview.config.InterviewEvaluationAiProperties evaluationAiProperties;
    @Mock
    private AiInterviewQuestionAdapter questionAdapter;
    @Mock
    private AiInterviewEvaluationAdapter evaluationAdapter;
    @Mock
    private InterviewPlanRepository planRepository;
    @Mock
    private InterviewQuestionRepository questionRepository;
    @Mock
    private InterviewRecordRepository recordRepository;
    @Mock
    private InterviewAnswerRepository answerRepository;
    @Mock
    private InterviewEvaluationRepository evaluationRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private InterviewServiceImpl interviewService;

    @Test
    void shouldThrowWhenAiQuestionGenerationReturnsEmpty() {
        InterviewPlanEntity plan = new InterviewPlanEntity();
        plan.setId(1L);
        plan.setJobId(10L);
        plan.setCandidateId(20L);
        plan.setTalentProfileVersionId(30L);
        plan.setPlanStatus(InterviewPlanStatusEnum.PENDING_INTERVIEW);

        InterviewQuestionGenerateRequest request = new InterviewQuestionGenerateRequest();
        request.setTotalQuestionCount(10);

        TalentProfileVersionEntity profileVersion = new TalentProfileVersionEntity();
        profileVersion.setId(30L);
        profileVersion.setProfileContentJson("{}");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getPlanOrThrow(1001L, 1L)).thenReturn(plan);
        when(supportService.getJobOrThrow(1001L, 10L)).thenReturn(new JobEntity());
        when(supportService.getJobRequirementOrNull(1001L, 10L)).thenReturn(null);
        when(supportService.getCandidateOrThrow(1001L, 20L)).thenReturn(new CandidateEntity());
        when(supportService.getLatestSuccessResumeParseResultOrThrow(1001L, 20L)).thenReturn(new ResumeParseResultEntity());
        when(supportService.resolveTalentProfileVersionOrThrow(1001L, 10L, 30L)).thenReturn(profileVersion);
        when(promptService.questionDefaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.questionDefaultTemperature()).thenReturn(0.2);
        when(promptService.questionDefaultMaxTokens()).thenReturn(1800);
        when(promptService.renderQuestionSystemPrompt()).thenReturn("sys");
        when(promptService.renderQuestionUserPrompt(any())).thenReturn("user");
        when(supportService.writeValue(any())).thenReturn("{}");
        when(questionAdapter.generate(any())).thenReturn(AiInterviewQuestionResult.builder()
            .questions(List.of())
            .retryCount(0)
            .build());
        when(questionRepository.findByTenantIdAndPlanIdAndSourceTypeAndDeletedFalse(any(), any(), any())).thenReturn(List.of());
        when(questionRepository.findByTenantIdAndPlanIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(1001L, 1L, Boolean.TRUE))
            .thenReturn(List.of());

        BusinessException exception = Assertions.assertThrows(BusinessException.class,
            () -> interviewService.generateQuestions(1L, request));
        Assertions.assertEquals(InterviewErrorCode.AI_QUESTION_GENERATION_FAILED.code(), exception.getCode());
    }

    @Test
    void shouldThrowWhenEvaluateWithoutAnswers() {
        InterviewPlanEntity plan = new InterviewPlanEntity();
        plan.setId(1L);
        plan.setPlanStatus(InterviewPlanStatusEnum.COMPLETED);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getPlanOrThrow(1001L, 1L)).thenReturn(plan);
        when(planRepository.save(any(InterviewPlanEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(answerRepository.findByTenantIdAndPlanIdAndDeletedFalse(1001L, 1L)).thenReturn(List.of());

        BusinessException exception = Assertions.assertThrows(BusinessException.class,
            () -> interviewService.evaluate(1L, new InterviewEvaluateRequest()));
        Assertions.assertEquals(InterviewErrorCode.INVALID_REQUEST.code(), exception.getCode());
    }
}

