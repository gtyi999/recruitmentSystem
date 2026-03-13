package com.recruitment.system.salaryband.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "salary_industry_reference")
public class SalaryIndustryReferenceEntity extends BaseTenantAuditEntity {

    @Column(name = "industry_code", nullable = false, length = 64)
    private String industryCode;

    @Column(name = "industry_name", nullable = false, length = 128)
    private String industryName;

    @Column(name = "experience_min_years", nullable = false)
    private Integer experienceMinYears;

    @Column(name = "experience_max_years", nullable = false)
    private Integer experienceMaxYears;

    @Column(name = "reference_salary_low", nullable = false, precision = 12, scale = 2)
    private BigDecimal referenceSalaryLow;

    @Column(name = "reference_salary_median", nullable = false, precision = 12, scale = 2)
    private BigDecimal referenceSalaryMedian;

    @Column(name = "reference_salary_high", nullable = false, precision = 12, scale = 2)
    private BigDecimal referenceSalaryHigh;

    @Column(name = "currency", nullable = false, length = 16)
    private String currency;

    @Column(name = "data_source", length = 128)
    private String dataSource;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;
}
