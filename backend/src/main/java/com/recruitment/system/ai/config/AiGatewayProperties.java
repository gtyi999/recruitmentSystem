package com.recruitment.system.ai.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "ai.gateway")
public class AiGatewayProperties {

    private String baseUrl;
    private String apiKey;
    private Integer timeoutMs = 15000;
    private String defaultModel = "gpt-4.1-mini";
    private Double defaultTemperature = 0.2;
    private Integer defaultMaxTokens = 1800;
    private Integer maxRetries = 2;
}
