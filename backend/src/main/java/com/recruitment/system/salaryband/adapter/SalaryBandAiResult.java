package com.recruitment.system.salaryband.adapter;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class SalaryBandAiResult {

    private BigDecimal aiSalaryLow;
    private BigDecimal aiSalaryMedian;
    private BigDecimal aiSalaryHigh;
    private String analysisExplanation;
    private String factorExplanation;
    private List<String> riskTips;
    private String offerRangeSuggestion;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
