package com.recruitment.system.performance.adapter;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AiPerformanceSummaryResult {

    private String overallComment;
    private String indicatorSummary;
    private List<String> strengths;
    private List<String> improvements;
    private String gradeSuggestion;
    private String promotionSuggestion;
    private List<String> riskTips;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
