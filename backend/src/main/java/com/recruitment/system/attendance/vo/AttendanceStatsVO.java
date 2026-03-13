package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class AttendanceStatsVO {

    private String scopeType;
    private String scopeValue;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Integer employeeCount;
    private Integer workDayCount;
    private Integer normalCount;
    private Integer lateCount;
    private Integer earlyLeaveCount;
    private Integer absentCount;
    private Integer leaveCount;
    private Integer totalLateMinutes;
    private BigDecimal totalLeaveHours;
    private BigDecimal totalOvertimeHours;
    private BigDecimal lateRate;
    private BigDecimal absenceRate;
    private List<AttendanceTopEmployeeVO> lateTopEmployees;
    private List<AttendanceTopEmployeeVO> absentTopEmployees;
    private List<AttendanceTopEmployeeVO> overtimeTopEmployees;
}
