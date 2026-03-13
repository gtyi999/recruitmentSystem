package com.recruitment.system.interview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class InterviewEvaluateRequest {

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
