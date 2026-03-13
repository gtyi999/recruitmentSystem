package com.recruitment.system.salaryband.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.salaryband.enums.SalaryBandAnalysisStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_salary_band_analysis")
public class SalaryBandAnalysisEntity extends BaseTenantAuditEntity {

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "talent_profile_version_id")
    private Long talentProfileVersionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_status", nullable = false, length = 32)
    private SalaryBandAnalysisStatusEnum analysisStatus;

    @Column(name = "region_code", nullable = false, length = 64)
    private String regionCode;

    @Column(name = "industry_code", nullable = false, length = 64)
    private String industryCode;

    @Column(name = "education_level", nullable = false, length = 64)
    private String educationLevel;

    @Column(name = "years_of_experience", nullable = false)
    private Integer yearsOfExperience;

    @Column(name = "input_params_json", nullable = false, columnDefinition = "json")
    private String inputParamsJson;

    @Column(name = "rule_calc_json", nullable = false, columnDefinition = "json")
    private String ruleCalcJson;

    @Column(name = "ai_summary_json", columnDefinition = "json")
    private String aiSummaryJson;

    @Column(name = "rule_salary_low", nullable = false, precision = 12, scale = 2)
    private BigDecimal ruleSalaryLow;

    @Column(name = "rule_salary_median", nullable = false, precision = 12, scale = 2)
    private BigDecimal ruleSalaryMedian;

    @Column(name = "rule_salary_high", nullable = false, precision = 12, scale = 2)
    private BigDecimal ruleSalaryHigh;

    @Column(name = "ai_salary_low", precision = 12, scale = 2)
    private BigDecimal aiSalaryLow;

    @Column(name = "ai_salary_median", precision = 12, scale = 2)
    private BigDecimal aiSalaryMedian;

    @Column(name = "ai_salary_high", precision = 12, scale = 2)
    private BigDecimal aiSalaryHigh;

    @Column(name = "final_salary_low", nullable = false, precision = 12, scale = 2)
    private BigDecimal finalSalaryLow;

    @Column(name = "final_salary_median", nullable = false, precision = 12, scale = 2)
    private BigDecimal finalSalaryMedian;

    @Column(name = "final_salary_high", nullable = false, precision = 12, scale = 2)
    private BigDecimal finalSalaryHigh;

    @Column(name = "analysis_explanation", columnDefinition = "TEXT")
    private String analysisExplanation;

    @Column(name = "factor_explanation", columnDefinition = "TEXT")
    private String factorExplanation;

    @Column(name = "risk_tips", columnDefinition = "json")
    private String riskTips;

    @Column(name = "offer_range_suggestion", length = 255)
    private String offerRangeSuggestion;

    @Column(name = "hr_adjust_remark", length = 1000)
    private String hrAdjustRemark;

    @Column(name = "confirmed_by", length = 64)
    private String confirmedBy;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;
}
