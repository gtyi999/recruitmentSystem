package com.recruitment.system.attendance.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class AttendanceAnalysisVO {

    private Long id;
    private String analysisScope;
    private String scopeValue;
    private LocalDate dateFrom;
    private LocalDate dateTo;
    private Map<String, Object> ruleSummary;
    private String lateFrequencyAnalysis;
    private String absenceAnomalyAnalysis;
    private String leavePatternAnalysis;
    private String overtimeAnomalyAnalysis;
    private String teamTrendAnalysis;
    private String managementSuggestion;
    private String model;
    private String analysisStatus;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime analyzedAt;
    private LocalDateTime createdAt;
}
