package com.recruitment.system.attendance.dto;

import com.recruitment.system.attendance.enums.AttendanceAnalysisScopeEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class AttendanceRecordComputeRequest {

    @NotNull
    private LocalDate dateFrom;

    @NotNull
    private LocalDate dateTo;

    private AttendanceAnalysisScopeEnum scopeType;

    @Size(max = 128)
    private String scopeValue;
}
