package com.recruitment.system.job.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.job.enums.EducationRequirementEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "hr_job_requirement")
public class JobRequirementEntity extends BaseTenantAuditEntity {

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Enumerated(EnumType.STRING)
    @Column(name = "education_requirement", nullable = false, length = 32)
    private EducationRequirementEnum educationRequirement;

    @Column(name = "major_requirement", length = 255)
    private String majorRequirement;

    @Column(name = "experience_min_years", nullable = false)
    private Integer experienceMinYears;

    @Column(name = "experience_max_years", nullable = false)
    private Integer experienceMaxYears;

    @Column(name = "skill_requirements", columnDefinition = "json")
    private String skillRequirements;

    @Column(name = "certificate_requirements", columnDefinition = "json")
    private String certificateRequirements;

    @Column(name = "soft_skill_requirements", columnDefinition = "json")
    private String softSkillRequirements;

    @Column(name = "salary_min", nullable = false, precision = 12, scale = 2)
    private BigDecimal salaryMin;

    @Column(name = "salary_max", nullable = false, precision = 12, scale = 2)
    private BigDecimal salaryMax;

    @Column(name = "salary_currency", nullable = false, length = 16)
    private String salaryCurrency;

    @Column(name = "remark", length = 500)
    private String remark;
}
