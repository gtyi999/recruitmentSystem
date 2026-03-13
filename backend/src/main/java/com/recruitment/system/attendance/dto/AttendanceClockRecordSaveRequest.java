package com.recruitment.system.attendance.dto;

import com.recruitment.system.attendance.enums.AttendanceClockSourceEnum;
import com.recruitment.system.attendance.enums.AttendanceClockTypeEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AttendanceClockRecordSaveRequest {

    @NotNull
    private Long employeeId;

    @NotNull
    private LocalDateTime clockTime;

    @NotNull
    private AttendanceClockTypeEnum clockType;

    @NotNull
    private AttendanceClockSourceEnum clockSource;

    @Size(max = 128)
    private String deviceId;
}
