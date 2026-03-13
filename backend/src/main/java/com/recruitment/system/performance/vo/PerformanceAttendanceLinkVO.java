package com.recruitment.system.performance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class PerformanceAttendanceLinkVO {

    private Long id;
    private Long assessmentId;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Integer lateCount;
    private Integer absentCount;
    private BigDecimal leaveDays;
    private BigDecimal overtimeHours;
    private BigDecimal attendanceScore;
    private Map<String, Object> attendanceEvidence;
    private LocalDateTime createdAt;
}
