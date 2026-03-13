package com.recruitment.system.resumescreening.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ResumeScreeningTaskCreateRequest {

    @NotNull
    private Long jobId;

    @NotNull
    private Long talentProfileVersionId;

    @Size(max = 128)
    private String taskName;

    private List<Long> candidateIds;

    @Size(max = 128)
    private String model;

    private Double temperature;

    private Integer maxTokens;
}
