package com.recruitment.system.salaryband.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SalaryBandAiCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String systemPrompt;
    private String userPrompt;
    private String ruleCalcJson;
    private String candidateJson;
}
