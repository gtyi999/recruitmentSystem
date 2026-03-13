package com.recruitment.system.performance.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "ai_performance_attendance_link")
public class PerformanceAttendanceLinkEntity extends BaseTenantAuditEntity {

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "date_from", nullable = false)
    private LocalDate dateFrom;

    @Column(name = "date_to", nullable = false)
    private LocalDate dateTo;

    @Column(name = "late_count", nullable = false)
    private Integer lateCount;

    @Column(name = "absent_count", nullable = false)
    private Integer absentCount;

    @Column(name = "leave_days", nullable = false, precision = 8, scale = 2)
    private BigDecimal leaveDays;

    @Column(name = "overtime_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal overtimeHours;

    @Column(name = "attendance_score", precision = 6, scale = 2)
    private BigDecimal attendanceScore;

    @Column(name = "attendance_evidence_json", columnDefinition = "json")
    private String attendanceEvidenceJson;
}
