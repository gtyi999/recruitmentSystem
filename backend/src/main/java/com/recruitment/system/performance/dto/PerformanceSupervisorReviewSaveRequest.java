package com.recruitment.system.performance.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformanceSupervisorReviewSaveRequest {

    @NotBlank
    private String reviewerUserId;

    @NotBlank
    private String reviewerName;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("100")
    private BigDecimal leadershipScore;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("100")
    private BigDecimal collaborationScore;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("100")
    private BigDecimal executionScore;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("100")
    private BigDecimal innovationScore;

    private String strengthComment;

    private String improvementComment;

    private String riskComment;
}
