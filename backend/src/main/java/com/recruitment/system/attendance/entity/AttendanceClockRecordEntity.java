package com.recruitment.system.attendance.entity;

import com.recruitment.system.attendance.enums.AttendanceClockSourceEnum;
import com.recruitment.system.attendance.enums.AttendanceClockTypeEnum;
import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "hr_attendance_clock_record")
public class AttendanceClockRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "clock_time", nullable = false)
    private LocalDateTime clockTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "clock_type", nullable = false, length = 16)
    private AttendanceClockTypeEnum clockType;

    @Enumerated(EnumType.STRING)
    @Column(name = "clock_source", nullable = false, length = 16)
    private AttendanceClockSourceEnum clockSource;

    @Column(name = "device_id", length = 128)
    private String deviceId;
}
