package com.recruitment.system.job.dto;

import com.recruitment.system.job.enums.EducationRequirementEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class JobRequirementUpdateRequest {

    @NotNull
    private EducationRequirementEnum educationRequirement;

    @Size(max = 255)
    private String majorRequirement;

    @NotNull
    @Min(0)
    private Integer experienceMinYears;

    @NotNull
    @Min(0)
    private Integer experienceMaxYears;

    private List<String> skillRequirements;

    private List<String> certificateRequirements;

    private List<String> softSkillRequirements;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal salaryMin;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal salaryMax;

    @NotNull
    @Size(min = 1, max = 16)
    private String salaryCurrency;

    @Size(max = 500)
    private String remark;
}
