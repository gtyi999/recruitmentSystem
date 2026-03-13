package com.recruitment.system.salaryband.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SalaryBandAdjustmentRequest {

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal finalSalaryLow;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal finalSalaryMedian;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal finalSalaryHigh;

    @Size(max = 1000)
    private String hrAdjustRemark;

    @Size(max = 1000)
    private String analysisExplanation;

    private List<String> riskTips;
}
