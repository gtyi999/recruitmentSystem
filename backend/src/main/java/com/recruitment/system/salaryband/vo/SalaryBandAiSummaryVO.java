package com.recruitment.system.salaryband.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SalaryBandAiSummaryVO {

    private BigDecimal aiSalaryLow;
    private BigDecimal aiSalaryMedian;
    private BigDecimal aiSalaryHigh;
    private String analysisExplanation;
    private String factorExplanation;
    private List<String> riskTips;
    private String offerRangeSuggestion;
}
