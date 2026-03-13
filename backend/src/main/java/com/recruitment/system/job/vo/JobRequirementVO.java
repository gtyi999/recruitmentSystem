package com.recruitment.system.job.vo;

import com.recruitment.system.job.enums.EducationRequirementEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class JobRequirementVO {

    private EducationRequirementEnum educationRequirement;
    private String majorRequirement;
    private Integer experienceMinYears;
    private Integer experienceMaxYears;
    private List<String> skillRequirements;
    private List<String> certificateRequirements;
    private List<String> softSkillRequirements;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String salaryCurrency;
    private String remark;
}
