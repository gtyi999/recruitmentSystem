package com.recruitment.system.interview.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiInterviewQuestionCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String jobJson;
    private String talentProfileJson;
    private String candidateJson;
    private String resumeJson;
    private String questionConfigJson;
    private String systemPrompt;
    private String userPrompt;
}
