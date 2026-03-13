package com.recruitment.system.interview.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.interview.enums.InterviewRecordStatusEnum;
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
@Table(name = "ai_interview_record")
public class InterviewRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Enumerated(EnumType.STRING)
    @Column(name = "record_status", nullable = false, length = 32)
    private InterviewRecordStatusEnum recordStatus;

    @Column(name = "interviewer", length = 64)
    private String interviewer;

    @Column(name = "interview_mode", length = 32)
    private String interviewMode;

    @Column(name = "record_summary", columnDefinition = "TEXT")
    private String recordSummary;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;
}
