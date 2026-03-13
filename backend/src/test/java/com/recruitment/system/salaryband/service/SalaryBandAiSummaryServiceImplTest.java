package com.recruitment.system.salaryband.service;

import com.recruitment.system.salaryband.adapter.SalaryBandAiAdapter;
import com.recruitment.system.salaryband.adapter.SalaryBandAiResult;
import com.recruitment.system.salaryband.dto.SalaryBandAnalysisCreateRequest;
import com.recruitment.system.salaryband.entity.SalaryBandAiRecordEntity;
import com.recruitment.system.salaryband.enums.SalaryBandAiRecordStatusEnum;
import com.recruitment.system.salaryband.enums.SalaryBandErrorCode;
import com.recruitment.system.salaryband.repository.SalaryBandAiRecordRepository;
import com.recruitment.system.salaryband.vo.SalaryBandAiSummaryVO;
import com.recruitment.system.salaryband.vo.SalaryBandRuleCalcVO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SalaryBandAiSummaryServiceImplTest {

    @Mock
    private SalaryBandAiAdapter aiAdapter;
    @Mock
    private SalaryBandPromptService promptService;
    @Mock
    private SalaryBandAiRecordRepository aiRecordRepository;
    @Mock
    private SalaryBandSupportService supportService;

    @InjectMocks
    private SalaryBandAiSummaryServiceImpl aiSummaryService;

    @Test
    void shouldSummarizeSalaryBandSuccess() {
        SalaryBandAnalysisCreateRequest request = new SalaryBandAnalysisCreateRequest();
        request.setCustomInstruction("be conservative");
        SalaryBandRuleCalcVO ruleCalc = new SalaryBandRuleCalcVO();
        ruleCalc.setRuleSalaryMedian(new BigDecimal("25000"));

        when(promptService.defaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.defaultTemperature()).thenReturn(0.2);
        when(promptService.defaultMaxTokens()).thenReturn(1800);
        when(promptService.promptTemplateKey()).thenReturn("salary_band_v1");
        when(promptService.promptTemplateVersion()).thenReturn("1.0.0");
        when(promptService.renderSystemPrompt()).thenReturn("sys");
        when(promptService.renderUserPrompt(any())).thenReturn("user");
        when(supportService.writeValue(any())).thenReturn("{}");
        when(aiAdapter.analyze(any())).thenReturn(SalaryBandAiResult.builder()
            .aiSalaryLow(new BigDecimal("22000"))
            .aiSalaryMedian(new BigDecimal("25000"))
            .aiSalaryHigh(new BigDecimal("30000"))
            .analysisExplanation("market aligned")
            .factorExplanation("skills + region")
            .riskTips(List.of("competing offers"))
            .offerRangeSuggestion("24k-27k")
            .requestPayload("{req}")
            .responsePayload("{resp}")
            .retryCount(1)
            .build());
        when(aiRecordRepository.save(any(SalaryBandAiRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SalaryBandAiSummaryVO result = aiSummaryService.summarize(
            1L,
            request,
            ruleCalc,
            "{\"candidate\":\"Alice\"}",
            "{\"job\":\"Java\"}"
        );

        Assertions.assertEquals(new BigDecimal("25000"), result.getAiSalaryMedian());
        Assertions.assertEquals("24k-27k", result.getOfferRangeSuggestion());

        ArgumentCaptor<SalaryBandAiRecordEntity> captor = ArgumentCaptor.forClass(SalaryBandAiRecordEntity.class);
        verify(aiRecordRepository).save(captor.capture());
        Assertions.assertEquals(SalaryBandAiRecordStatusEnum.SUCCESS, captor.getValue().getGenerationStatus());
        Assertions.assertEquals("salary_band_v1", captor.getValue().getPromptTemplateKey());
    }

    @Test
    void shouldPersistFailedRecordWhenAiFails() {
        SalaryBandAnalysisCreateRequest request = new SalaryBandAnalysisCreateRequest();
        SalaryBandRuleCalcVO ruleCalc = new SalaryBandRuleCalcVO();

        when(promptService.defaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.defaultTemperature()).thenReturn(0.2);
        when(promptService.defaultMaxTokens()).thenReturn(1800);
        when(promptService.promptTemplateKey()).thenReturn("salary_band_v1");
        when(promptService.promptTemplateVersion()).thenReturn("1.0.0");
        when(promptService.renderSystemPrompt()).thenReturn("sys");
        when(promptService.renderUserPrompt(any())).thenReturn("user");
        when(supportService.writeValue(any())).thenReturn("{}");
        when(aiAdapter.analyze(any())).thenThrow(new RuntimeException("ai error"));
        when(aiRecordRepository.save(any(SalaryBandAiRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RuntimeException exception = Assertions.assertThrows(RuntimeException.class, () -> aiSummaryService.summarize(
            1L,
            request,
            ruleCalc,
            "{}",
            "{}"
        ));
        Assertions.assertEquals("ai error", exception.getMessage());

        ArgumentCaptor<SalaryBandAiRecordEntity> captor = ArgumentCaptor.forClass(SalaryBandAiRecordEntity.class);
        verify(aiRecordRepository).save(captor.capture());
        Assertions.assertEquals(SalaryBandAiRecordStatusEnum.FAILED, captor.getValue().getGenerationStatus());
        Assertions.assertEquals(SalaryBandErrorCode.AI_ANALYSIS_FAILED.code(), captor.getValue().getErrorCode());
    }
}

