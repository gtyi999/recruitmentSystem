package com.recruitment.system.performance.entity;

import com.recruitment.system.common.entity.BaseTenantAuditEntity;
import com.recruitment.system.performance.enums.PerformanceAssessmentStatusEnum;
import com.recruitment.system.performance.enums.PerformanceGradeEnum;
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
@Table(name = "ai_performance_assessment")
public class PerformanceAssessmentEntity extends BaseTenantAuditEntity {

    @Column(name = "employee_id")
    private Long employeeId;

    @Column(name = "employee_no", nullable = false, length = 64)
    private String employeeNo;

    @Column(name = "employee_name", nullable = false, length = 100)
    private String employeeName;

    @Column(name = "department_name", nullable = false, length = 100)
    private String departmentName;

    @Column(name = "team_name", length = 100)
    private String teamName;

    @Column(name = "assessment_period", nullable = false, length = 32)
    private String assessmentPeriod;

    @Column(name = "template_id", nullable = false)
    private Long templateId;

    @Column(name = "performance_data_json", nullable = false, columnDefinition = "json")
    private String performanceDataJson;

    @Column(name = "rule_score", precision = 6, scale = 2)
    private BigDecimal ruleScore;

    @Column(name = "metric_score", precision = 6, scale = 2)
    private BigDecimal metricScore;

    @Column(name = "kpi_score", precision = 6, scale = 2)
    private BigDecimal kpiScore;

    @Column(name = "attendance_score", precision = 6, scale = 2)
    private BigDecimal attendanceScore;

    @Column(name = "supervisor_score", precision = 6, scale = 2)
    private BigDecimal supervisorScore;

    @Column(name = "final_score", precision = 6, scale = 2)
    private BigDecimal finalScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "grade_suggestion", length = 16)
    private PerformanceGradeEnum gradeSuggestion;

    @Column(name = "rule_evidence_json", columnDefinition = "json")
    private String ruleEvidenceJson;

    @Column(name = "overall_comment", columnDefinition = "TEXT")
    private String overallComment;

    @Column(name = "indicator_summary", columnDefinition = "TEXT")
    private String indicatorSummary;

    @Column(name = "strengths_json", columnDefinition = "json")
    private String strengthsJson;

    @Column(name = "improvements_json", columnDefinition = "json")
    private String improvementsJson;

    @Column(name = "promotion_suggestion", columnDefinition = "TEXT")
    private String promotionSuggestion;

    @Column(name = "risk_tips_json", columnDefinition = "json")
    private String riskTipsJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 16)
    private PerformanceAssessmentStatusEnum status;

    @Column(name = "manual_override", nullable = false)
    private Boolean manualOverride;

    @Enumerated(EnumType.STRING)
    @Column(name = "manual_grade", length = 16)
    private PerformanceGradeEnum manualGrade;

    @Column(name = "manual_comment", columnDefinition = "TEXT")
    private String manualComment;

    @Column(name = "manual_strengths_json", columnDefinition = "json")
    private String manualStrengthsJson;

    @Column(name = "manual_improvements_json", columnDefinition = "json")
    private String manualImprovementsJson;

    @Column(name = "manual_risk_tips_json", columnDefinition = "json")
    private String manualRiskTipsJson;

    @Column(name = "reviewed_by", length = 64)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;
}
