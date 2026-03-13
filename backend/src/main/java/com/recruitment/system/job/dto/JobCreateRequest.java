package com.recruitment.system.job.dto;

import com.recruitment.system.job.enums.EmploymentTypeEnum;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobCreateRequest {

    @Size(max = 64)
    private String jobCode;

    @NotBlank
    @Size(min = 2, max = 100)
    private String jobName;

    @NotBlank
    @Size(max = 100)
    private String department;

    @NotNull
    private EmploymentTypeEnum employmentType;

    @NotBlank
    @Size(max = 128)
    private String workLocation;

    @NotNull
    @Min(1)
    @Max(9999)
    private Integer headcount;

    @NotBlank
    @Size(max = 64)
    private String ownerUserId;

    @NotBlank
    @Size(max = 64)
    private String ownerUserName;
}
