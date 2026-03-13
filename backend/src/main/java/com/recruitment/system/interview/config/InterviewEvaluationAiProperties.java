package com.recruitment.system.interview.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "ai.interview.answer-evaluation")
public class InterviewEvaluationAiProperties {

    private String baseUrl;
    private String apiKey;
    private Integer timeoutMs = 15000;
    private Integer maxRetries = 2;
    private String defaultModel = "gpt-4.1-mini";
    private Double defaultTemperature = 0.2;
    private Integer defaultMaxTokens = 1800;
    private String promptTemplateKey = "interview_evaluation_v1";
    private String promptTemplateVersion = "1.0.0";
    private String systemPromptTemplate;
    private String userPromptTemplate;
}
