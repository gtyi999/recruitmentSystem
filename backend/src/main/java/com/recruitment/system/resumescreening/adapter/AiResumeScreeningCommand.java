package com.recruitment.system.resumescreening.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiResumeScreeningCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String talentProfileJson;
    private String resumeRawText;
    private String resumeStructuredJson;
    private String systemPrompt;
    private String userPrompt;
}
