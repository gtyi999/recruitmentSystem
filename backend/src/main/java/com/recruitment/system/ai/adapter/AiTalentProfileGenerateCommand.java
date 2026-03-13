package com.recruitment.system.ai.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiTalentProfileGenerateCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String systemPrompt;
    private String userPrompt;
}
