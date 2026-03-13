package com.recruitment.system.exam.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ExamSubmitRequest {

    @Size(max = 128)
    private String model;

    @DecimalMin(value = "0")
    @DecimalMax(value = "1")
    private Double temperature;

    @Min(128)
    @Max(4096)
    private Integer maxTokens;

    @Size(max = 1000)
    private String customInstruction;
}
