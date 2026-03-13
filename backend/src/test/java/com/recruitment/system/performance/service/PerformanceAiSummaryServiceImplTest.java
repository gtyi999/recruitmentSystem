package com.recruitment.system.performance.service;

import com.recruitment.system.performance.adapter.AiPerformanceSummaryAdapter;
import com.recruitment.system.performance.adapter.AiPerformanceSummaryResult;
import com.recruitment.system.performance.dto.PerformanceAnalyzeRequest;
import com.recruitment.system.performance.entity.PerformanceAiRecordEntity;
import com.recruitment.system.performance.entity.PerformanceAssessmentEntity;
import com.recruitment.system.performance.enums.PerformanceAiRecordStatusEnum;
import com.recruitment.system.performance.enums.PerformanceErrorCode;
import com.recruitment.system.performance.repository.PerformanceAiRecordRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerformanceAiSummaryServiceImplTest {

    @Mock
    private AiPerformanceSummaryAdapter aiAdapter;
    @Mock
    private PerformancePromptService promptService;
    @Mock
    private PerformanceAiRecordRepository aiRecordRepository;
    @Mock
    private PerformanceSupportService supportService;

    @InjectMocks
    private PerformanceAiSummaryServiceImpl aiSummaryService;

    @Test
    void shouldSummarizeSuccessAndPersistAiRecord() {
        PerformanceAnalyzeRequest request = new PerformanceAnalyzeRequest();
        request.setCustomInstruction("focus on execution");
        PerformanceAssessmentEntity assessment = new PerformanceAssessmentEntity();
        assessment.setEmployeeNo("E1001");
        assessment.setEmployeeName("Alice");
        assessment.setDepartmentName("Engineering");
        assessment.setTeamName("Platform");
        assessment.setAssessmentPeriod("2026-Q1");

        when(promptService.defaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.defaultTemperature()).thenReturn(0.2);
        when(promptService.defaultMaxTokens()).thenReturn(1800);
        when(promptService.promptTemplateKey()).thenReturn("performance_summary_v1");
        when(promptService.promptTemplateVersion()).thenReturn("1.0.0");
        when(promptService.renderSystemPrompt()).thenReturn("sys");
        when(promptService.renderUserPrompt(any())).thenReturn("user");
        when(supportService.writeValue(any())).thenReturn("{}");
        when(aiAdapter.summarize(any())).thenReturn(AiPerformanceSummaryResult.builder()
            .overallComment("overall")
            .indicatorSummary("indicator")
            .strengths(List.of("ownership"))
            .improvements(List.of("communication"))
            .promotionSuggestion("keep mentoring")
            .riskTips(List.of("burnout"))
            .requestPayload("{req}")
            .responsePayload("{resp}")
            .retryCount(1)
            .build());
        when(aiRecordRepository.save(any(PerformanceAiRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PerformanceAiSummaryService.AiSummaryBundle bundle = aiSummaryService.summarize(
            1L,
            assessment,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            Map.of("finalScore", new BigDecimal("88")),
            request
        );

        Assertions.assertEquals("overall", bundle.overallComment());
        Assertions.assertEquals("indicator", bundle.indicatorSummary());
        Assertions.assertEquals(List.of("ownership"), bundle.strengths());

        ArgumentCaptor<PerformanceAiRecordEntity> captor = ArgumentCaptor.forClass(PerformanceAiRecordEntity.class);
        verify(aiRecordRepository).save(captor.capture());
        Assertions.assertEquals(PerformanceAiRecordStatusEnum.SUCCESS, captor.getValue().getGenerationStatus());
        Assertions.assertEquals("performance_summary_v1", captor.getValue().getPromptTemplateKey());
    }

    @Test
    void shouldMarkFailedAndThrowWhenAiCallFails() {
        PerformanceAnalyzeRequest request = new PerformanceAnalyzeRequest();
        PerformanceAssessmentEntity assessment = new PerformanceAssessmentEntity();
        assessment.setEmployeeNo("E1001");
        assessment.setEmployeeName("Alice");
        assessment.setDepartmentName("Engineering");
        assessment.setTeamName("Platform");
        assessment.setAssessmentPeriod("2026-Q1");

        when(promptService.defaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.defaultTemperature()).thenReturn(0.2);
        when(promptService.defaultMaxTokens()).thenReturn(1800);
        when(promptService.promptTemplateKey()).thenReturn("performance_summary_v1");
        when(promptService.promptTemplateVersion()).thenReturn("1.0.0");
        when(promptService.renderSystemPrompt()).thenReturn("sys");
        when(promptService.renderUserPrompt(any())).thenReturn("user");
        when(supportService.writeValue(any())).thenReturn("{}");
        when(aiAdapter.summarize(any())).thenThrow(new RuntimeException("ai timeout"));
        when(aiRecordRepository.save(any(PerformanceAiRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RuntimeException exception = Assertions.assertThrows(RuntimeException.class, () -> aiSummaryService.summarize(
            1L,
            assessment,
            List.of(),
            List.of(),
            List.of(),
            List.of(),
            Map.of(),
            request
        ));
        Assertions.assertEquals("ai timeout", exception.getMessage());

        ArgumentCaptor<PerformanceAiRecordEntity> captor = ArgumentCaptor.forClass(PerformanceAiRecordEntity.class);
        verify(aiRecordRepository).save(captor.capture());
        Assertions.assertEquals(PerformanceAiRecordStatusEnum.FAILED, captor.getValue().getGenerationStatus());
        Assertions.assertEquals(PerformanceErrorCode.AI_SUMMARY_FAILED.code(), captor.getValue().getErrorCode());
    }
}

