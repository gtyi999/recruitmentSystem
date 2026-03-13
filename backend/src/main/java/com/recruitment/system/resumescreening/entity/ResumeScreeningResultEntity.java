package com.recruitment.system.resumescreening.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.resumescreening.enums.HrMarkStatusEnum;
import com.recruitment.system.resumescreening.enums.ResumeScreeningResultStatusEnum;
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
@Table(name = "ai_resume_screening_result")
public class ResumeScreeningResultEntity extends BaseTenantAuditEntity {

    @Column(name = "screening_task_id", nullable = false)
    private Long screeningTaskId;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "resume_attachment_id", nullable = false)
    private Long resumeAttachmentId;

    @Column(name = "resume_parse_result_id", nullable = false)
    private Long resumeParseResultId;

    @Enumerated(EnumType.STRING)
    @Column(name = "result_status", nullable = false, length = 32)
    private ResumeScreeningResultStatusEnum resultStatus;

    @Column(name = "match_score", precision = 5, scale = 2)
    private BigDecimal matchScore;

    @Column(name = "match_level", length = 16)
    private String matchLevel;

    @Column(name = "matched_items", columnDefinition = "json")
    private String matchedItems;

    @Column(name = "unmatched_items", columnDefinition = "json")
    private String unmatchedItems;

    @Column(name = "risk_tips", columnDefinition = "json")
    private String riskTips;

    @Column(name = "recommendation_reason", columnDefinition = "TEXT")
    private String recommendationReason;

    @Column(name = "suggest_next_round")
    private Boolean suggestNextRound;

    @Column(name = "ai_model", length = 128)
    private String aiModel;

    @Column(name = "ai_temperature", precision = 4, scale = 2)
    private BigDecimal aiTemperature;

    @Column(name = "ai_max_tokens")
    private Integer aiMaxTokens;

    @Column(name = "ai_retry_count", nullable = false)
    private Integer aiRetryCount;

    @Column(name = "ai_request_payload", columnDefinition = "json")
    private String aiRequestPayload;

    @Column(name = "ai_response_payload", columnDefinition = "json")
    private String aiResponsePayload;

    @Enumerated(EnumType.STRING)
    @Column(name = "hr_mark_status", nullable = false, length = 32)
    private HrMarkStatusEnum hrMarkStatus;

    @Column(name = "hr_remark", length = 1000)
    private String hrRemark;

    @Column(name = "error_code", length = 64)
    private String errorCode;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;
}
