package com.recruitment.system.performance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
public class PerformanceAttendanceLinkSaveRequest {

    @NotNull
    private LocalDate dateFrom;

    @NotNull
    private LocalDate dateTo;

    @NotNull
    private Integer lateCount;

    @NotNull
    private Integer absentCount;

    @NotNull
    @DecimalMin("0")
    private BigDecimal leaveDays;

    @NotNull
    @DecimalMin("0")
    private BigDecimal overtimeHours;

    private Map<String, Object> attendanceEvidence;
}
