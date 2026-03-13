package com.recruitment.system.resumescreening.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.resumescreening.enums.ResumeParseStatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "hr_resume_parse_result")
public class ResumeParseResultEntity extends BaseTenantAuditEntity {

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Column(name = "resume_attachment_id", nullable = false)
    private Long resumeAttachmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "parse_status", nullable = false, length = 32)
    private ResumeParseStatusEnum parseStatus;

    @Column(name = "parse_retry_count", nullable = false)
    private Integer parseRetryCount;

    @Column(name = "raw_text", columnDefinition = "LONGTEXT")
    private String rawText;

    @Column(name = "structured_json", columnDefinition = "json")
    private String structuredJson;

    @Column(name = "parser_name", length = 128)
    private String parserName;

    @Column(name = "parser_version", length = 64)
    private String parserVersion;

    @Column(name = "error_code", length = 64)
    private String errorCode;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "parsed_at")
    private LocalDateTime parsedAt;
}
