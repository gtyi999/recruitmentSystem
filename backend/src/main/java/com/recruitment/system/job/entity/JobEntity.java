package com.recruitment.system.job.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.job.enums.EmploymentTypeEnum;
import com.recruitment.system.job.enums.JobStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "hr_job")
public class JobEntity extends BaseTenantAuditEntity {

    @Column(name = "job_code", nullable = false, length = 64)
    private String jobCode;

    @Column(name = "job_name", nullable = false, length = 100)
    private String jobName;

    @Column(name = "department", nullable = false, length = 100)
    private String department;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false, length = 32)
    private EmploymentTypeEnum employmentType;

    @Column(name = "work_location", nullable = false, length = 128)
    private String workLocation;

    @Column(name = "headcount", nullable = false)
    private Integer headcount;

    @Column(name = "owner_user_id", nullable = false, length = 64)
    private String ownerUserId;

    @Column(name = "owner_user_name", nullable = false, length = 64)
    private String ownerUserName;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private JobStatusEnum status;

    @Column(name = "online_at")
    private LocalDateTime onlineAt;

    @Column(name = "offline_at")
    private LocalDateTime offlineAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "close_reason", length = 255)
    private String closeReason;

    @Version
    @Column(name = "version", nullable = false)
    private Integer version;
}
