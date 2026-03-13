package com.recruitment.system.exam.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiSubjectiveEvaluateCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String jobJson;
    private String talentProfileJson;
    private String qaJson;
    private String systemPrompt;
    private String userPrompt;
}
