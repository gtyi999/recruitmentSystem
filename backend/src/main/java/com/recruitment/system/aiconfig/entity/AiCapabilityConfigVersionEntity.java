package com.recruitment.system.aiconfig.entity;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.enums.AiConfigChangeTypeEnum;
import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "ai_capability_config_version")
public class AiCapabilityConfigVersionEntity extends BaseTenantAuditEntity {

    @Column(name = "capability_config_id", nullable = false)
    private Long capabilityConfigId;

    @Enumerated(EnumType.STRING)
    @Column(name = "capability_code", nullable = false, length = 64)
    private AiCapabilityCodeEnum capabilityCode;

    @Column(name = "capability_name", nullable = false, length = 128)
    private String capabilityName;

    @Column(name = "model_name", nullable = false, length = 128)
    private String modelName;

    @Column(name = "temperature", nullable = false, precision = 4, scale = 2)
    private BigDecimal temperature;

    @Column(name = "max_tokens", nullable = false)
    private Integer maxTokens;

    @Column(name = "max_retries", nullable = false)
    private Integer maxRetries;

    @Column(name = "system_prompt", nullable = false, columnDefinition = "TEXT")
    private String systemPrompt;

    @Column(name = "user_prompt_template", nullable = false, columnDefinition = "TEXT")
    private String userPromptTemplate;

    @Column(name = "output_schema", columnDefinition = "json")
    private String outputSchema;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled;

    @Column(name = "version_no", nullable = false)
    private Integer versionNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false, length = 16)
    private AiConfigChangeTypeEnum changeType;

    @Column(name = "remark", length = 1000)
    private String remark;
}

