package com.recruitment.system.performance.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformanceMetricItemDTO {

    @NotBlank
    private String metricName;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("1")
    private BigDecimal completionRate;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("1")
    private BigDecimal weight;

    private String comment;
}
