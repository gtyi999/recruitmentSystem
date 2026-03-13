package com.recruitment.system.interview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InterviewQuestionGenerateRequest {

    @Min(5)
    @Max(30)
    private Integer totalQuestionCount = 10;

    @Min(0)
    @Max(20)
    private Integer basicCount;

    @Min(0)
    @Max(20)
    private Integer professionalCount;

    @Min(0)
    @Max(20)
    private Integer projectExperienceCount;

    @Min(0)
    @Max(20)
    private Integer behavioralCount;

    @Min(0)
    @Max(20)
    private Integer managementCount;

    @Size(max = 128)
    private String model;

    @Min(0)
    @Max(1)
    private Double temperature;

    @Min(128)
    @Max(4096)
    private Integer maxTokens;

    @Size(max = 1000)
    private String customInstruction;
}
