package com.recruitment.system.performance.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "ai_performance_supervisor_review")
public class PerformanceSupervisorReviewEntity extends BaseTenantAuditEntity {

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "reviewer_user_id", nullable = false, length = 64)
    private String reviewerUserId;

    @Column(name = "reviewer_name", nullable = false, length = 100)
    private String reviewerName;

    @Column(name = "leadership_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal leadershipScore;

    @Column(name = "collaboration_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal collaborationScore;

    @Column(name = "execution_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal executionScore;

    @Column(name = "innovation_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal innovationScore;

    @Column(name = "overall_score", nullable = false, precision = 6, scale = 2)
    private BigDecimal overallScore;

    @Column(name = "strength_comment", length = 1000)
    private String strengthComment;

    @Column(name = "improvement_comment", length = 1000)
    private String improvementComment;

    @Column(name = "risk_comment", length = 1000)
    private String riskComment;
}
