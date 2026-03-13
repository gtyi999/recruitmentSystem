package com.recruitment.system.resumescreening.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "ai.resume-screening")
public class ResumeScreeningAiProperties {

    private String baseUrl;
    private String apiKey;
    private Integer timeoutMs = 15000;
    private Integer maxRetries = 2;
    private String defaultModel = "gpt-4.1-mini";
    private Double defaultTemperature = 0.2;
    private Integer defaultMaxTokens = 1500;
    private String promptTemplateKey = "resume_screening_v1";
    private String promptTemplateVersion = "1.0.0";
    private String systemPromptTemplate;
    private String userPromptTemplate;
}
