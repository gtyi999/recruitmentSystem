package com.recruitment.system.performance.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.performance.enums.PerformanceAiRecordStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_performance_ai_record")
public class PerformanceAiRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "model", length = 128)
    private String model;

    @Column(name = "temperature", precision = 4, scale = 2)
    private BigDecimal temperature;

    @Column(name = "max_tokens")
    private Integer maxTokens;

    @Column(name = "prompt_template_key", length = 64)
    private String promptTemplateKey;

    @Column(name = "prompt_template_version", length = 32)
    private String promptTemplateVersion;

    @Column(name = "system_prompt", columnDefinition = "TEXT")
    private String systemPrompt;

    @Column(name = "user_prompt", columnDefinition = "TEXT")
    private String userPrompt;

    @Column(name = "request_payload", columnDefinition = "json")
    private String requestPayload;

    @Column(name = "response_payload", columnDefinition = "json")
    private String responsePayload;

    @Column(name = "ai_result_json", columnDefinition = "json")
    private String aiResultJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "generation_status", nullable = false, length = 16)
    private PerformanceAiRecordStatusEnum generationStatus;

    @Column(name = "error_code", length = 64)
    private String errorCode;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;
}
