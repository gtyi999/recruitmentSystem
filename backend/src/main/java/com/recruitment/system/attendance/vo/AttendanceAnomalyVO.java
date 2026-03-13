package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class AttendanceAnomalyVO {

    private Long recordId;
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private LocalDate workDate;
    private String attendanceStatus;
    private Integer lateMinutes;
    private Integer earlyLeaveMinutes;
    private BigDecimal leaveHours;
    private BigDecimal overtimeHours;
    private List<String> anomalyTags;
}
