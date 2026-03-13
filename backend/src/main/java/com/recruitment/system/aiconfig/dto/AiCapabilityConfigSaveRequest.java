package com.recruitment.system.aiconfig.dto;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class AiCapabilityConfigSaveRequest {

    @NotNull
    private AiCapabilityCodeEnum capabilityCode;

    @NotBlank
    private String capabilityName;

    @NotBlank
    private String modelName;

    @NotNull
    @DecimalMin("0")
    @DecimalMax("2")
    private BigDecimal temperature;

    @NotNull
    private Integer maxTokens;

    @NotNull
    private Integer maxRetries;

    @NotBlank
    private String systemPrompt;

    @NotBlank
    private String userPromptTemplate;

    private Map<String, Object> outputSchema;

    @NotNull
    private Boolean enabled;

    private String remark;
}

