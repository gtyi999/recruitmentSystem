package com.recruitment.system.attendance.adapter;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AiAttendanceAnalysisCommand {

    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String scope;
    private String scopeValue;
    private String dateRange;
    private String ruleSummaryJson;
    private String customInstruction;
    private String systemPrompt;
    private String userPrompt;
}
