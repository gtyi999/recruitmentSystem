package com.recruitment.system.performance.dto;

import com.recruitment.system.performance.enums.PerformanceObjectiveTypeEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PerformanceKpiRecordSaveRequest {

    @NotNull
    private PerformanceObjectiveTypeEnum objectiveType;

    @NotBlank
    private String objectiveName;

    @NotNull
    @DecimalMin("0")
    private BigDecimal targetValue;

    @NotNull
    @DecimalMin("0")
    private BigDecimal actualValue;

    @NotNull
    @DecimalMin("0")
    private BigDecimal weight;

    private String comment;
}
