package com.recruitment.system.interview.adapter;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AiInterviewEvaluationResult {

    private List<AiInterviewEvaluationItem> questionEvaluations;
    private BigDecimal overallScore;
    private String overallComment;
    private List<String> overallStrengths;
    private List<String> overallRiskPoints;
    private String recommendation;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
