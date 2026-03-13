package com.recruitment.system.performance.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class PerformanceAssessmentCreateRequest {

    private Long employeeId;

    @NotBlank
    private String employeeNo;

    @NotBlank
    private String employeeName;

    @NotBlank
    private String departmentName;

    private String teamName;

    @NotBlank
    private String assessmentPeriod;

    @NotNull
    private Long templateId;

    @Valid
    @NotEmpty
    private List<PerformanceMetricItemDTO> performanceData;
}
