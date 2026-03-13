package com.recruitment.system.resumescreening.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.resumescreening.enums.ResumeScreeningTaskStatusEnum;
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
@Table(name = "ai_resume_screening_task")
public class ResumeScreeningTaskEntity extends BaseTenantAuditEntity {

    @Column(name = "task_name", nullable = false, length = 128)
    private String taskName;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "talent_profile_id", nullable = false)
    private Long talentProfileId;

    @Column(name = "talent_profile_version_id", nullable = false)
    private Long talentProfileVersionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "task_status", nullable = false, length = 32)
    private ResumeScreeningTaskStatusEnum taskStatus;

    @Column(name = "total_count", nullable = false)
    private Integer totalCount;

    @Column(name = "success_count", nullable = false)
    private Integer successCount;

    @Column(name = "failed_count", nullable = false)
    private Integer failedCount;

    @Column(name = "progress_percent", nullable = false)
    private Integer progressPercent;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "filter_json", columnDefinition = "json")
    private String filterJson;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;
}
