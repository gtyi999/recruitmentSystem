package com.recruitment.system.interview.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class InterviewEvaluationAdjustRequest {

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private BigDecimal manualScore;

    @Size(max = 5000)
    private String manualComment;

    @Size(max = 16)
    private String manualRecommendation;

    @Size(max = 20)
    private List<@Size(max = 200) String> manualStrengths;

    @Size(max = 20)
    private List<@Size(max = 200) String> manualRiskPoints;
}
