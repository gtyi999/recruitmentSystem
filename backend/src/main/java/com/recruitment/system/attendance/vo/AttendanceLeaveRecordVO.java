package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AttendanceLeaveRecordVO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private String leaveType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal durationHours;
    private String approvalStatus;
    private String reason;
    private LocalDateTime createdAt;
}
