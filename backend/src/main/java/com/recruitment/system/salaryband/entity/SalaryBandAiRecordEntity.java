package com.recruitment.system.salaryband.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.salaryband.enums.SalaryBandAiRecordStatusEnum;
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
@Table(name = "ai_salary_band_ai_record")
public class SalaryBandAiRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "analysis_id", nullable = false)
    private Long analysisId;

    @Column(name = "model", nullable = false, length = 128)
    private String model;

    @Column(name = "temperature", nullable = false, precision = 4, scale = 2)
    private BigDecimal temperature;

    @Column(name = "max_tokens", nullable = false)
    private Integer maxTokens;

    @Column(name = "prompt_template_key", nullable = false, length = 128)
    private String promptTemplateKey;

    @Column(name = "prompt_template_version", nullable = false, length = 64)
    private String promptTemplateVersion;

    @Column(name = "system_prompt", nullable = false, columnDefinition = "TEXT")
    private String systemPrompt;

    @Column(name = "user_prompt", nullable = false, columnDefinition = "TEXT")
    private String userPrompt;

    @Column(name = "request_payload", columnDefinition = "json")
    private String requestPayload;

    @Column(name = "response_payload", columnDefinition = "json")
    private String responsePayload;

    @Column(name = "ai_result_json", columnDefinition = "json")
    private String aiResultJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "generation_status", nullable = false, length = 32)
    private SalaryBandAiRecordStatusEnum generationStatus;

    @Column(name = "error_code", length = 64)
    private String errorCode;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "ended_at")
    private LocalDateTime endedAt;
}
