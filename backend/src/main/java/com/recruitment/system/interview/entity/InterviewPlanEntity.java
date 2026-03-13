package com.recruitment.system.interview.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.interview.enums.InterviewPlanStatusEnum;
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
@Table(name = "ai_interview_plan")
public class InterviewPlanEntity extends BaseTenantAuditEntity {

    @Column(name = "plan_name", nullable = false, length = 128)
    private String planName;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "talent_profile_version_id", nullable = false)
    private Long talentProfileVersionId;

    @Column(name = "resume_parse_result_id", nullable = false)
    private Long resumeParseResultId;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan_status", nullable = false, length = 32)
    private InterviewPlanStatusEnum planStatus;

    @Column(name = "scheduled_start_at")
    private LocalDateTime scheduledStartAt;

    @Column(name = "scheduled_end_at")
    private LocalDateTime scheduledEndAt;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "final_score", precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(name = "final_comment", columnDefinition = "TEXT")
    private String finalComment;

    @Column(name = "final_strengths", columnDefinition = "json")
    private String finalStrengths;

    @Column(name = "final_risk_points", columnDefinition = "json")
    private String finalRiskPoints;

    @Column(name = "final_recommendation", length = 16)
    private String finalRecommendation;

    @Column(name = "manual_adjusted", nullable = false)
    private Boolean manualAdjusted;

    @Column(name = "adjusted_by", length = 64)
    private String adjustedBy;

    @Column(name = "adjusted_at")
    private LocalDateTime adjustedAt;

    @Column(name = "remark", length = 500)
    private String remark;
}
