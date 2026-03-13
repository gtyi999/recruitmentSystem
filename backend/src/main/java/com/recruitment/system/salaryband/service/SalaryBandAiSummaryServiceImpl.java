package com.recruitment.system.salaryband.service;

import com.recruitment.system.salaryband.adapter.SalaryBandAiAdapter;
import com.recruitment.system.salaryband.adapter.SalaryBandAiCommand;
import com.recruitment.system.salaryband.adapter.SalaryBandAiResult;
import com.recruitment.system.salaryband.dto.SalaryBandAnalysisCreateRequest;
import com.recruitment.system.salaryband.entity.SalaryBandAiRecordEntity;
import com.recruitment.system.salaryband.enums.SalaryBandAiRecordStatusEnum;
import com.recruitment.system.salaryband.enums.SalaryBandErrorCode;
import com.recruitment.system.salaryband.repository.SalaryBandAiRecordRepository;
import com.recruitment.system.salaryband.vo.SalaryBandAiSummaryVO;
import com.recruitment.system.salaryband.vo.SalaryBandRuleCalcVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class SalaryBandAiSummaryServiceImpl implements SalaryBandAiSummaryService {

    private final SalaryBandAiAdapter aiAdapter;
    private final SalaryBandPromptService promptService;
    private final SalaryBandAiRecordRepository aiRecordRepository;
    private final SalaryBandSupportService supportService;

    public SalaryBandAiSummaryServiceImpl(SalaryBandAiAdapter aiAdapter,
                                          SalaryBandPromptService promptService,
                                          SalaryBandAiRecordRepository aiRecordRepository,
                                          SalaryBandSupportService supportService) {
        this.aiAdapter = aiAdapter;
        this.promptService = promptService;
        this.aiRecordRepository = aiRecordRepository;
        this.supportService = supportService;
    }

    @Override
    @Transactional
    public SalaryBandAiSummaryVO summarize(Long analysisId,
                                           SalaryBandAnalysisCreateRequest request,
                                           SalaryBandRuleCalcVO ruleCalc,
                                           String candidateJson,
                                           String jobJson) {
        String model = request.getModel() == null || request.getModel().isBlank()
            ? promptService.defaultModel() : request.getModel();
        Double temperature = request.getTemperature() == null ? promptService.defaultTemperature() : request.getTemperature();
        Integer maxTokens = request.getMaxTokens() == null ? promptService.defaultMaxTokens() : request.getMaxTokens();

        String systemPrompt = promptService.renderSystemPrompt();
        String userPrompt = promptService.renderUserPrompt(Map.of(
            "jobJson", jobJson,
            "candidateJson", candidateJson,
            "ruleCalcJson", supportService.writeValue(ruleCalc),
            "customInstruction", request.getCustomInstruction() == null ? "" : request.getCustomInstruction()
        ));

        SalaryBandAiRecordEntity record = new SalaryBandAiRecordEntity();
        record.setAnalysisId(analysisId);
        record.setModel(model);
        record.setTemperature(BigDecimal.valueOf(temperature));
        record.setMaxTokens(maxTokens);
        record.setPromptTemplateKey(promptService.promptTemplateKey());
        record.setPromptTemplateVersion(promptService.promptTemplateVersion());
        record.setSystemPrompt(systemPrompt);
        record.setUserPrompt(userPrompt);
        record.setGenerationStatus(SalaryBandAiRecordStatusEnum.FAILED);
        record.setRetryCount(0);
        record.setStartedAt(LocalDateTime.now());

        try {
            SalaryBandAiResult aiResult = aiAdapter.analyze(SalaryBandAiCommand.builder()
                .model(model)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .ruleCalcJson(supportService.writeValue(ruleCalc))
                .candidateJson(candidateJson)
                .build());

            record.setRequestPayload(aiResult.getRequestPayload());
            record.setResponsePayload(aiResult.getResponsePayload());
            record.setAiResultJson(supportService.writeValue(aiResult));
            record.setGenerationStatus(SalaryBandAiRecordStatusEnum.SUCCESS);
            record.setRetryCount(aiResult.getRetryCount());
            record.setEndedAt(LocalDateTime.now());
            aiRecordRepository.save(record);

            SalaryBandAiSummaryVO vo = new SalaryBandAiSummaryVO();
            vo.setAiSalaryLow(aiResult.getAiSalaryLow());
            vo.setAiSalaryMedian(aiResult.getAiSalaryMedian());
            vo.setAiSalaryHigh(aiResult.getAiSalaryHigh());
            vo.setAnalysisExplanation(aiResult.getAnalysisExplanation());
            vo.setFactorExplanation(aiResult.getFactorExplanation());
            vo.setRiskTips(aiResult.getRiskTips());
            vo.setOfferRangeSuggestion(aiResult.getOfferRangeSuggestion());
            return vo;
        } catch (Exception ex) {
            record.setErrorCode(SalaryBandErrorCode.AI_ANALYSIS_FAILED.code());
            record.setErrorMessage(ex.getMessage());
            record.setEndedAt(LocalDateTime.now());
            aiRecordRepository.save(record);
            throw ex;
        }
    }
}
