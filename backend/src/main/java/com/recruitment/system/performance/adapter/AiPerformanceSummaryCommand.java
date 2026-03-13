package com.recruitment.system.performance.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiPerformanceSummaryCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String systemPrompt;
    private String userPrompt;
    private String ruleResultJson;
}
