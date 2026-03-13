package com.recruitment.system.attendance.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AttendanceScheduleSaveRequest {

    @NotNull
    private Long employeeId;

    @NotNull
    private LocalDate workDate;

    @Size(max = 64)
    private String shiftName;

    @NotNull
    private LocalDateTime shiftStartTime;

    @NotNull
    private LocalDateTime shiftEndTime;

    @Min(0)
    private Integer restMinutes = 0;

    @Min(0)
    private Integer graceLateMinutes = 10;

    @Min(0)
    private Integer graceEarlyLeaveMinutes = 10;
}
