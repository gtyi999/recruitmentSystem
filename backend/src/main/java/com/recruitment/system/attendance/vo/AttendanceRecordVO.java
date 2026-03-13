package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AttendanceRecordVO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private LocalDate workDate;
    private LocalDateTime scheduledStartTime;
    private LocalDateTime scheduledEndTime;
    private LocalDateTime actualFirstInTime;
    private LocalDateTime actualLastOutTime;
    private String attendanceStatus;
    private Integer lateMinutes;
    private Integer earlyLeaveMinutes;
    private BigDecimal workHours;
    private BigDecimal leaveHours;
    private BigDecimal overtimeHours;
    private List<String> anomalyTags;
    private LocalDateTime updatedAt;
}
