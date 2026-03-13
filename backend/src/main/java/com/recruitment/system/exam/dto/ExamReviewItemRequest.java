package com.recruitment.system.exam.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExamReviewItemRequest {

    @NotNull
    private Long questionId;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal manualScore;

    @Size(max = 2000)
    private String manualComment;
}
