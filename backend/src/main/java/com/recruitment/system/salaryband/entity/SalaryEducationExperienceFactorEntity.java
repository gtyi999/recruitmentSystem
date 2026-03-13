package com.recruitment.system.salaryband.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "salary_education_experience_factor")
public class SalaryEducationExperienceFactorEntity extends BaseTenantAuditEntity {

    @Column(name = "education_level", nullable = false, length = 64)
    private String educationLevel;

    @Column(name = "experience_min_years", nullable = false)
    private Integer experienceMinYears;

    @Column(name = "experience_max_years", nullable = false)
    private Integer experienceMaxYears;

    @Column(name = "adjustment_percent", nullable = false, precision = 8, scale = 4)
    private BigDecimal adjustmentPercent;

    @Column(name = "factor_note", length = 255)
    private String factorNote;
}
