package com.recruitment.system.performance.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class PerformanceAssessmentVO {

    private Long id;
    private Long employeeId;
    private String employeeNo;
    private String employeeName;
    private String departmentName;
    private String teamName;
    private String assessmentPeriod;
    private Long templateId;
    private String status;

    private List<PerformanceMetricItemVO> performanceData;

    private BigDecimal metricScore;
    private BigDecimal kpiScore;
    private BigDecimal attendanceScore;
    private BigDecimal supervisorScore;
    private BigDecimal finalScore;
    private String gradeSuggestion;

    private Map<String, Object> ruleEvidence;

    private String overallComment;
    private String indicatorSummary;
    private List<String> strengths;
    private List<String> improvements;
    private String promotionSuggestion;
    private List<String> riskTips;

    private Boolean manualOverride;
    private String manualGrade;
    private String manualComment;
    private List<String> manualStrengths;
    private List<String> manualImprovements;
    private List<String> manualRiskTips;

    private String reviewedBy;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
