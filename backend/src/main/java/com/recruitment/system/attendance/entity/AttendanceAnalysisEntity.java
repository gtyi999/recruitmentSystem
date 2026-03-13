package com.recruitment.system.attendance.entity;

import com.recruitment.system.attendance.enums.AttendanceAnalysisScopeEnum;
import com.recruitment.system.attendance.enums.AttendanceAnalysisStatusEnum;
import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_attendance_analysis")
public class AttendanceAnalysisEntity extends BaseTenantAuditEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_scope", nullable = false, length = 16)
    private AttendanceAnalysisScopeEnum analysisScope;

    @Column(name = "scope_value", nullable = false, length = 128)
    private String scopeValue;

    @Column(name = "date_from", nullable = false)
    private LocalDate dateFrom;

    @Column(name = "date_to", nullable = false)
    private LocalDate dateTo;

    @Column(name = "rule_summary_json", nullable = false, columnDefinition = "json")
    private String ruleSummaryJson;

    @Column(name = "late_frequency_analysis", columnDefinition = "TEXT")
    private String lateFrequencyAnalysis;

    @Column(name = "absence_anomaly_analysis", columnDefinition = "TEXT")
    private String absenceAnomalyAnalysis;

    @Column(name = "leave_pattern_analysis", columnDefinition = "TEXT")
    private String leavePatternAnalysis;

    @Column(name = "overtime_anomaly_analysis", columnDefinition = "TEXT")
    private String overtimeAnomalyAnalysis;

    @Column(name = "team_trend_analysis", columnDefinition = "TEXT")
    private String teamTrendAnalysis;

    @Column(name = "management_suggestion", columnDefinition = "TEXT")
    private String managementSuggestion;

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

    @Column(name = "ai_request_payload", columnDefinition = "json")
    private String aiRequestPayload;

    @Column(name = "ai_response_payload", columnDefinition = "json")
    private String aiResponsePayload;

    @Enumerated(EnumType.STRING)
    @Column(name = "analysis_status", nullable = false, length = 16)
    private AttendanceAnalysisStatusEnum analysisStatus;

    @Column(name = "error_code", length = 64)
    private String errorCode;

    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    @Column(name = "analyzed_at")
    private LocalDateTime analyzedAt;
}
