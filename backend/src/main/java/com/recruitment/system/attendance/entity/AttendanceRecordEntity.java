package com.recruitment.system.attendance.entity;

import com.recruitment.system.attendance.enums.AttendanceStatusEnum;
import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "hr_attendance_record")
public class AttendanceRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "scheduled_start_time")
    private LocalDateTime scheduledStartTime;

    @Column(name = "scheduled_end_time")
    private LocalDateTime scheduledEndTime;

    @Column(name = "actual_first_in_time")
    private LocalDateTime actualFirstInTime;

    @Column(name = "actual_last_out_time")
    private LocalDateTime actualLastOutTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "attendance_status", nullable = false, length = 32)
    private AttendanceStatusEnum attendanceStatus;

    @Column(name = "late_minutes", nullable = false)
    private Integer lateMinutes;

    @Column(name = "early_leave_minutes", nullable = false)
    private Integer earlyLeaveMinutes;

    @Column(name = "work_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal workHours;

    @Column(name = "leave_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal leaveHours;

    @Column(name = "overtime_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal overtimeHours;

    @Column(name = "anomaly_tags", columnDefinition = "json")
    private String anomalyTags;
}
