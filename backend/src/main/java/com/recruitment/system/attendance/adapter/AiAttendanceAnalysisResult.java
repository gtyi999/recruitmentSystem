package com.recruitment.system.attendance.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiAttendanceAnalysisResult {

    private String lateFrequencyAnalysis;
    private String absenceAnomalyAnalysis;
    private String leavePatternAnalysis;
    private String overtimeAnomalyAnalysis;
    private String teamTrendAnalysis;
    private String managementSuggestion;
    private String requestPayload;
    private String responsePayload;
    private Integer retryCount;
}
