package com.recruitment.system.exam.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExamPaperGenerateRequest {

    @NotNull
    private Long jobId;

    private Long talentProfileVersionId;

    @Size(max = 128)
    private String paperName;

    @DecimalMin(value = "1")
    @DecimalMax(value = "1000")
    private BigDecimal passScore;

    @Min(0)
    @Max(100)
    private Integer singleChoiceCount = 4;

    @Min(0)
    @Max(100)
    private Integer multipleChoiceCount = 3;

    @Min(0)
    @Max(100)
    private Integer trueFalseCount = 3;

    @Min(0)
    @Max(100)
    private Integer shortAnswerCount = 2;

    @Min(0)
    @Max(100)
    private Integer scenarioAnalysisCount = 1;

    @DecimalMin(value = "0")
    private BigDecimal singleChoiceScore = new BigDecimal("5");

    @DecimalMin(value = "0")
    private BigDecimal multipleChoiceScore = new BigDecimal("6");

    @DecimalMin(value = "0")
    private BigDecimal trueFalseScore = new BigDecimal("4");

    @DecimalMin(value = "0")
    private BigDecimal shortAnswerScore = new BigDecimal("12");

    @DecimalMin(value = "0")
    private BigDecimal scenarioAnalysisScore = new BigDecimal("18");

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
