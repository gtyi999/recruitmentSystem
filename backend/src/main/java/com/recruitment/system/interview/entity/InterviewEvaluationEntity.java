package com.recruitment.system.interview.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.interview.enums.InterviewEvaluationScopeEnum;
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
@Table(name = "ai_interview_evaluation")
public class InterviewEvaluationEntity extends BaseTenantAuditEntity {

    @Column(name = "plan_id", nullable = false)
    private Long planId;

    @Column(name = "answer_id")
    private Long answerId;

    @Column(name = "question_id")
    private Long questionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "evaluation_scope", nullable = false, length = 16)
    private InterviewEvaluationScopeEnum evaluationScope;

    @Column(name = "ai_score", precision = 5, scale = 2)
    private BigDecimal aiScore;

    @Column(name = "ai_comment", columnDefinition = "TEXT")
    private String aiComment;

    @Column(name = "strengths", columnDefinition = "json")
    private String strengths;

    @Column(name = "risk_points", columnDefinition = "json")
    private String riskPoints;

    @Column(name = "recommendation", length = 16)
    private String recommendation;

    @Column(name = "model", length = 128)
    private String model;

    @Column(name = "temperature", precision = 4, scale = 2)
    private BigDecimal temperature;

    @Column(name = "max_tokens")
    private Integer maxTokens;

    @Column(name = "prompt_template_key", length = 64)
    private String promptTemplateKey;

    @Column(name = "prompt_template_version", length = 32)
    private String promptTemplateVersion;

    @Column(name = "request_payload", columnDefinition = "json")
    private String requestPayload;

    @Column(name = "response_payload", columnDefinition = "json")
    private String responsePayload;

    @Column(name = "evaluated_at")
    private LocalDateTime evaluatedAt;

    @Column(name = "manual_score", precision = 5, scale = 2)
    private BigDecimal manualScore;

    @Column(name = "manual_comment", columnDefinition = "TEXT")
    private String manualComment;

    @Column(name = "manual_recommendation", length = 16)
    private String manualRecommendation;

    @Column(name = "final_score", precision = 5, scale = 2)
    private BigDecimal finalScore;

    @Column(name = "final_comment", columnDefinition = "TEXT")
    private String finalComment;

    @Column(name = "final_recommendation", length = 16)
    private String finalRecommendation;

    @Column(name = "adjusted_by", length = 64)
    private String adjustedBy;

    @Column(name = "adjusted_at")
    private LocalDateTime adjustedAt;
}
