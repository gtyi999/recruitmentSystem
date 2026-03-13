package com.recruitment.system.attendance.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "hr_attendance_schedule")
public class AttendanceScheduleEntity extends BaseTenantAuditEntity {

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "shift_name", length = 64)
    private String shiftName;

    @Column(name = "shift_start_time", nullable = false)
    private LocalDateTime shiftStartTime;

    @Column(name = "shift_end_time", nullable = false)
    private LocalDateTime shiftEndTime;

    @Column(name = "rest_minutes", nullable = false)
    private Integer restMinutes;

    @Column(name = "grace_late_minutes", nullable = false)
    private Integer graceLateMinutes;

    @Column(name = "grace_early_leave_minutes", nullable = false)
    private Integer graceEarlyLeaveMinutes;
}
