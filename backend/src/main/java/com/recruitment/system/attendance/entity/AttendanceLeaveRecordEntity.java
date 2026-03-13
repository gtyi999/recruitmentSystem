package com.recruitment.system.attendance.entity;

import com.recruitment.system.attendance.enums.AttendanceApprovalStatusEnum;
import com.recruitment.system.attendance.enums.AttendanceLeaveTypeEnum;
import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "hr_attendance_leave_record")
public class AttendanceLeaveRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false, length = 32)
    private AttendanceLeaveTypeEnum leaveType;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "duration_hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal durationHours;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 32)
    private AttendanceApprovalStatusEnum approvalStatus;

    @Column(name = "reason", length = 1000)
    private String reason;
}
