package com.recruitment.system.resumescreening.adapter;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class AiResumeScreeningResult {

    private BigDecimal matchScore;
    private String matchLevel;
    private List<String> matchedItems;
    private List<String> unmatchedItems;
    private List<String> riskTips;
    private String recommendationReason;
    private Boolean suggestNextRound;
    private Integer retryCount;
    private String requestPayload;
    private String responsePayload;
}
