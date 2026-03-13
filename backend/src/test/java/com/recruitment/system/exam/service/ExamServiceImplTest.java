package com.recruitment.system.exam.service;

import com.recruitment.system.exam.adapter.AiExamPaperGenerateAdapter;
import com.recruitment.system.exam.adapter.AiExamPaperGenerateResult;
import com.recruitment.system.exam.adapter.AiExamQuestionItem;
import com.recruitment.system.exam.config.ExamPaperAiProperties;
import com.recruitment.system.exam.config.ExamSubjectiveAiProperties;
import com.recruitment.system.exam.dto.ExamPaperGenerateRequest;
import com.recruitment.system.exam.entity.ExamPaperEntity;
import com.recruitment.system.exam.entity.ExamQuestionEntity;
import com.recruitment.system.exam.enums.ExamErrorCode;
import com.recruitment.system.exam.enums.ExamPaperStatusEnum;
import com.recruitment.system.exam.enums.ExamQuestionTypeEnum;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.exam.repository.ExamAnswerItemRepository;
import com.recruitment.system.exam.repository.ExamAnswerSheetRepository;
import com.recruitment.system.exam.repository.ExamPaperRepository;
import com.recruitment.system.exam.repository.ExamQuestionRepository;
import com.recruitment.system.exam.repository.ExamScoreResultRepository;
import com.recruitment.system.job.entity.JobEntity;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import com.recruitment.system.resumescreening.repository.CandidateRepository;
import com.recruitment.system.talentprofile.entity.TalentProfileVersionEntity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ExamServiceImplTest {

    @Mock
    private ExamSupportService supportService;
    @Mock
    private ExamPromptService promptService;
    @Mock
    private ExamPaperAiProperties paperAiProperties;
    @Mock
    private ExamSubjectiveAiProperties subjectiveAiProperties;
    @Mock
    private AiExamPaperGenerateAdapter paperGenerateAdapter;
    @Mock
    private com.recruitment.system.exam.adapter.AiSubjectiveEvaluateAdapter subjectiveEvaluateAdapter;
    @Mock
    private ExamPaperRepository paperRepository;
    @Mock
    private ExamQuestionRepository questionRepository;
    @Mock
    private ExamAnswerSheetRepository answerSheetRepository;
    @Mock
    private ExamAnswerItemRepository answerItemRepository;
    @Mock
    private ExamScoreResultRepository scoreResultRepository;
    @Mock
    private CandidateRepository candidateRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private ExamServiceImpl examService;

    @Test
    void shouldGeneratePaperSuccess() {
        ExamPaperGenerateRequest request = new ExamPaperGenerateRequest();
        request.setJobId(10L);
        request.setSingleChoiceCount(1);
        request.setMultipleChoiceCount(0);
        request.setTrueFalseCount(0);
        request.setShortAnswerCount(0);
        request.setScenarioAnalysisCount(0);

        JobEntity job = new JobEntity();
        job.setId(10L);
        job.setJobName("Java工程师");

        TalentProfileVersionEntity profileVersion = new TalentProfileVersionEntity();
        profileVersion.setId(20L);
        profileVersion.setProfileContentJson("{}");

        ExamPaperEntity savedPaper = new ExamPaperEntity();
        savedPaper.setId(1L);
        savedPaper.setPaperName("paper");
        savedPaper.setJobId(10L);
        savedPaper.setTalentProfileVersionId(20L);
        savedPaper.setPaperStatus(ExamPaperStatusEnum.DRAFT);
        savedPaper.setPassScore(new BigDecimal("60"));
        savedPaper.setQuestionCount(1);
        savedPaper.setObjectiveTotalScore(new BigDecimal("5"));
        savedPaper.setSubjectiveTotalScore(BigDecimal.ZERO);
        savedPaper.setTotalScore(new BigDecimal("5"));

        AiExamQuestionItem aiQuestion = new AiExamQuestionItem();
        aiQuestion.setQuestionType(ExamQuestionTypeEnum.SINGLE_CHOICE.name());
        aiQuestion.setQuestionStem("Q1");
        aiQuestion.setOptions(List.of("A", "B"));
        aiQuestion.setCorrectAnswer(List.of("A"));

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getJobOrThrow(1001L, 10L)).thenReturn(job);
        when(supportService.getJobRequirementOrNull(1001L, 10L)).thenReturn(null);
        when(supportService.resolveProfileVersionOrThrow(1001L, 10L, null)).thenReturn(profileVersion);
        when(supportService.writeValue(any())).thenReturn("{}");
        when(paperAiProperties.getDefaultModel()).thenReturn("gpt-4.1-mini");
        when(paperAiProperties.getDefaultTemperature()).thenReturn(0.2);
        when(paperAiProperties.getDefaultMaxTokens()).thenReturn(1800);
        when(promptService.renderPaperSystemPrompt()).thenReturn("sys");
        when(promptService.renderPaperUserPrompt(any())).thenReturn("user");
        when(paperGenerateAdapter.generate(any())).thenReturn(AiExamPaperGenerateResult.builder()
            .questions(List.of(aiQuestion))
            .retryCount(0)
            .build());
        when(paperRepository.save(any(ExamPaperEntity.class))).thenAnswer(invocation -> {
            ExamPaperEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });
        when(questionRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(questionRepository.findByTenantIdAndPaperIdAndActiveAndDeletedFalseOrderByQuestionNoAsc(1001L, 1L, true)).thenReturn(List.of());
        when(supportService.getPaperOrThrow(eq(1001L), eq(1L))).thenReturn(savedPaper);

        var vo = examService.generatePaper(request);

        Assertions.assertEquals(1L, vo.getId());
        Assertions.assertEquals("DRAFT", vo.getPaperStatus());
    }

    @Test
    void shouldThrowWhenAiReturnsNoQuestion() {
        ExamPaperGenerateRequest request = new ExamPaperGenerateRequest();
        request.setJobId(10L);
        request.setSingleChoiceCount(1);

        JobEntity job = new JobEntity();
        job.setId(10L);
        job.setJobName("Java Engineer");

        TalentProfileVersionEntity profileVersion = new TalentProfileVersionEntity();
        profileVersion.setId(20L);
        profileVersion.setProfileContentJson("{}");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getJobOrThrow(1001L, 10L)).thenReturn(job);
        when(supportService.getJobRequirementOrNull(1001L, 10L)).thenReturn(null);
        when(supportService.resolveProfileVersionOrThrow(1001L, 10L, null)).thenReturn(profileVersion);
        when(supportService.writeValue(any())).thenReturn("{}");
        when(promptService.renderPaperSystemPrompt()).thenReturn("sys");
        when(promptService.renderPaperUserPrompt(any())).thenReturn("user");
        when(promptService.paperDefaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.paperDefaultTemperature()).thenReturn(0.2);
        when(promptService.paperDefaultMaxTokens()).thenReturn(1800);
        when(paperGenerateAdapter.generate(any())).thenReturn(AiExamPaperGenerateResult.builder()
            .questions(List.of())
            .retryCount(0)
            .build());
        when(paperRepository.save(any(ExamPaperEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BusinessException exception = Assertions.assertThrows(BusinessException.class, () -> examService.generatePaper(request));
        Assertions.assertEquals(ExamErrorCode.AI_PAPER_GENERATE_FAILED.code(), exception.getCode());
    }
}

