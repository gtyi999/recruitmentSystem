package com.recruitment.system.aiconfig.vo;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class AiCapabilityConfigVersionVO {

    private Long id;
    private Long capabilityConfigId;
    private AiCapabilityCodeEnum capabilityCode;
    private String capabilityName;
    private String modelName;
    private BigDecimal temperature;
    private Integer maxTokens;
    private Integer maxRetries;
    private String systemPrompt;
    private String userPromptTemplate;
    private Map<String, Object> outputSchema;
    private Boolean enabled;
    private Integer versionNo;
    private String changeType;
    private String remark;
    private LocalDateTime createdAt;
}

