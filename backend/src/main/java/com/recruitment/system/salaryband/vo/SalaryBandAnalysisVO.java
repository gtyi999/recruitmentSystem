package com.recruitment.system.salaryband.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SalaryBandAnalysisVO {

    private Long id;
    private Long jobId;
    private Long candidateId;
    private Long talentProfileVersionId;
    private String analysisStatus;
    private String regionCode;
    private String industryCode;
    private String educationLevel;
    private Integer yearsOfExperience;

    private BigDecimal ruleSalaryLow;
    private BigDecimal ruleSalaryMedian;
    private BigDecimal ruleSalaryHigh;

    private BigDecimal aiSalaryLow;
    private BigDecimal aiSalaryMedian;
    private BigDecimal aiSalaryHigh;

    private BigDecimal finalSalaryLow;
    private BigDecimal finalSalaryMedian;
    private BigDecimal finalSalaryHigh;

    private String analysisExplanation;
    private String factorExplanation;
    private List<String> riskTips;
    private String offerRangeSuggestion;
    private String hrAdjustRemark;
    private String confirmedBy;
    private LocalDateTime confirmedAt;

    private SalaryBandRuleCalcVO ruleCalc;
    private SalaryBandAiSummaryVO aiSummary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
