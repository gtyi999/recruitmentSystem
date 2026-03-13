package com.recruitment.system.performance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PerformanceSupervisorReviewVO {

    private Long id;
    private Long assessmentId;
    private String reviewerUserId;
    private String reviewerName;
    private BigDecimal leadershipScore;
    private BigDecimal collaborationScore;
    private BigDecimal executionScore;
    private BigDecimal innovationScore;
    private BigDecimal overallScore;
    private String strengthComment;
    private String improvementComment;
    private String riskComment;
    private LocalDateTime createdAt;
}
