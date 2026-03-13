package com.recruitment.system.attendance.dto;

import com.recruitment.system.attendance.enums.AttendanceApprovalStatusEnum;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AttendanceOvertimeRecordSaveRequest {

    @NotNull
    private Long employeeId;

    @NotNull
    private LocalDateTime startTime;

    @NotNull
    private LocalDateTime endTime;

    @DecimalMin(value = "0")
    private BigDecimal durationHours;

    @NotNull
    private AttendanceApprovalStatusEnum approvalStatus;

    @Size(max = 1000)
    private String reason;
}
