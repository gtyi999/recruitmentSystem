package com.recruitment.system.attendance.dto;

import com.recruitment.system.attendance.enums.AttendanceAnalysisScopeEnum;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AttendanceAnalysisRequest {

    @NotNull
    private LocalDate dateFrom;

    @NotNull
    private LocalDate dateTo;

    @NotNull
    private AttendanceAnalysisScopeEnum scopeType;

    @NotBlank
    @Size(max = 128)
    private String scopeValue;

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
