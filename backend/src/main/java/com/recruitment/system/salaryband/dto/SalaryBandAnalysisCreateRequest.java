package com.recruitment.system.salaryband.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SalaryBandAnalysisCreateRequest {

    @NotNull
    private Long jobId;

    @NotNull
    private Long candidateId;

    private Long talentProfileVersionId;

    @NotBlank
    @Size(max = 64)
    private String regionCode;

    @NotBlank
    @Size(max = 64)
    private String industryCode;

    @NotBlank
    @Size(max = 64)
    private String educationLevel;

    @NotNull
    private Integer yearsOfExperience;

    @Size(max = 128)
    private String model;

    private Double temperature;

    private Integer maxTokens;

    @Size(max = 2000)
    private String customInstruction;
}
