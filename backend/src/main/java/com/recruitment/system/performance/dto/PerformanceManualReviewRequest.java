package com.recruitment.system.performance.dto;

import com.recruitment.system.performance.enums.PerformanceGradeEnum;
import lombok.Data;

import java.util.List;

@Data
public class PerformanceManualReviewRequest {

    private PerformanceGradeEnum manualGrade;

    private String manualComment;

    private List<String> strengths;

    private List<String> improvements;

    private List<String> riskTips;
}
