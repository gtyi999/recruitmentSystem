package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AttendanceClockRecordVO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private LocalDateTime clockTime;
    private String clockType;
    private String clockSource;
    private String deviceId;
    private LocalDateTime createdAt;
}
