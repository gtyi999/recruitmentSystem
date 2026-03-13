package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AttendanceScheduleVO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private LocalDate workDate;
    private String shiftName;
    private LocalDateTime shiftStartTime;
    private LocalDateTime shiftEndTime;
    private Integer restMinutes;
    private Integer graceLateMinutes;
    private Integer graceEarlyLeaveMinutes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
