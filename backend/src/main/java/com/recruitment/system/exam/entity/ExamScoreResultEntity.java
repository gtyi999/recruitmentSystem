package com.recruitment.system.exam.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_exam_score_result")
public class ExamScoreResultEntity extends BaseTenantAuditEntity {

    @Column(name = "answer_sheet_id", nullable = false)
    private Long answerSheetId;

    @Column(name = "objective_total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal objectiveTotalScore;

    @Column(name = "subjective_ai_total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal subjectiveAiTotalScore;

    @Column(name = "final_total_score", nullable = false, precision = 10, scale = 2)
    private BigDecimal finalTotalScore;

    @Column(name = "pass_suggestion", nullable = false)
    private Boolean passSuggestion;

    @Column(name = "weak_knowledge_points", columnDefinition = "json")
    private String weakKnowledgePoints;

    @Column(name = "ai_comment", columnDefinition = "TEXT")
    private String aiComment;

    @Column(name = "ai_recommendation", length = 16)
    private String aiRecommendation;

    @Column(name = "review_comment", columnDefinition = "TEXT")
    private String reviewComment;

    @Column(name = "reviewed_by", length = 64)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "ai_request_payload", columnDefinition = "json")
    private String aiRequestPayload;

    @Column(name = "ai_response_payload", columnDefinition = "json")
    private String aiResponsePayload;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;
}
