package com.recruitment.system.interview.service;

import com.recruitment.system.interview.dto.InterviewPlanCreateRequest;
import com.recruitment.system.interview.entity.InterviewPlanEntity;
import com.recruitment.system.interview.entity.InterviewRecordEntity;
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
import com.recruitment.system.resumescreening.enums.CandidateStatusEnum;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceImplTest {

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
    private com.recruitment.system.interview.adapter.AiInterviewQuestionAdapter questionAdapter;
    @Mock
    private com.recruitment.system.interview.adapter.AiInterviewEvaluationAdapter evaluationAdapter;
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
    void shouldCreatePlanSuccess() {
        InterviewPlanCreateRequest request = new InterviewPlanCreateRequest();
        request.setJobId(10L);
        request.setCandidateId(20L);
        request.setPlanName("Java一面");

        CandidateEntity candidate = new CandidateEntity();
        candidate.setId(20L);
        candidate.setCandidateName("Alice");
        candidate.setCandidateStatus(CandidateStatusEnum.NEW);

        TalentProfileVersionEntity profileVersion = new TalentProfileVersionEntity();
        profileVersion.setId(30L);

        ResumeParseResultEntity parseResult = new ResumeParseResultEntity();
        parseResult.setId(40L);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getJobOrThrow(1001L, 10L)).thenReturn(new JobEntity());
        when(supportService.getCandidateOrThrow(1001L, 20L)).thenReturn(candidate);
        when(supportService.resolveTalentProfileVersionOrThrow(1001L, 10L, null)).thenReturn(profileVersion);
        when(supportService.getLatestSuccessResumeParseResultOrThrow(1001L, 20L)).thenReturn(parseResult);
        when(planRepository.save(any(InterviewPlanEntity.class))).thenAnswer(invocation -> {
            InterviewPlanEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });
        when(recordRepository.save(any(InterviewRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(supportService.writeValue(any())).thenReturn("{}");

        var vo = interviewService.createPlan(request);

        Assertions.assertEquals(1L, vo.getId());
        Assertions.assertEquals(InterviewPlanStatusEnum.PENDING_INTERVIEW.name(), vo.getPlanStatus());
        verify(candidateRepository).save(org.mockito.ArgumentMatchers.argThat(item -> item.getCandidateStatus() == CandidateStatusEnum.INTERVIEW));

        ArgumentCaptor<InterviewRecordEntity> recordCaptor = ArgumentCaptor.forClass(InterviewRecordEntity.class);
        verify(recordRepository).save(recordCaptor.capture());
        Assertions.assertEquals(1L, recordCaptor.getValue().getPlanId());
    }
}

