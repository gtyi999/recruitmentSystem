package com.recruitment.system.interview.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class InterviewOverallEvaluationVO {

    private Long evaluationId;
    private BigDecimal aiScore;
    private String aiComment;
    private List<String> strengths;
    private List<String> riskPoints;
    private String aiRecommendation;
    private BigDecimal manualScore;
    private String manualComment;
    private String manualRecommendation;
    private BigDecimal finalScore;
    private String finalComment;
    private String finalRecommendation;
    private LocalDateTime evaluatedAt;
    private LocalDateTime adjustedAt;
}
