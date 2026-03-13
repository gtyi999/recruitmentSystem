package com.recruitment.system.interview.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiInterviewEvaluationCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String jobJson;
    private String talentProfileJson;
    private String candidateJson;
    private String qaJson;
    private String systemPrompt;
    private String userPrompt;
}
