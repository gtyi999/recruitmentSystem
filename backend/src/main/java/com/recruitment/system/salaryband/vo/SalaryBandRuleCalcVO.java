package com.recruitment.system.salaryband.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalaryBandRuleCalcVO {

    private BigDecimal baseSalaryLow;
    private BigDecimal baseSalaryMedian;
    private BigDecimal baseSalaryHigh;

    private BigDecimal industryReferenceLow;
    private BigDecimal industryReferenceMedian;
    private BigDecimal industryReferenceHigh;

    private BigDecimal regionLowCoefficient;
    private BigDecimal regionMedianCoefficient;
    private BigDecimal regionHighCoefficient;

    private BigDecimal educationExperienceAdjustmentPercent;

    private BigDecimal ruleSalaryLow;
    private BigDecimal ruleSalaryMedian;
    private BigDecimal ruleSalaryHigh;

    private String ruleExplain;
}
