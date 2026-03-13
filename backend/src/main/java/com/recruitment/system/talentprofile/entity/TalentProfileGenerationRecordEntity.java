package com.recruitment.system.talentprofile.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.talentprofile.enums.TalentProfileGenerationStatusEnum;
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
@Table(name = "ai_talent_profile_generation_record")
public class TalentProfileGenerationRecordEntity extends BaseTenantAuditEntity {

    @Column(name = "profile_id")
    private Long profileId;

    @Column(name = "profile_version_id")
    private Long profileVersionId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "trigger_source", nullable = false, length = 32)
    private String triggerSource;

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

    @Column(name = "result_content_json", columnDefinition = "json")
    private String resultContentJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "generation_status", nullable = false, length = 32)
    private TalentProfileGenerationStatusEnum generationStatus;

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
