package com.recruitment.system.aiconfig.vo;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AiCapabilityRuntimeConfig {

    private AiCapabilityCodeEnum capabilityCode;
    private String capabilityName;
    private String modelName;
    private BigDecimal temperature;
    private Integer maxTokens;
    private Integer maxRetries;
    private String systemPrompt;
    private String userPromptTemplate;
    private String promptVersion;
    private Boolean enabled;
}

