package com.recruitment.system.performance.service;

import com.recruitment.system.performance.dto.PerformanceAnalyzeRequest;
import com.recruitment.system.performance.entity.PerformanceAssessmentEntity;
import com.recruitment.system.performance.entity.PerformanceAttendanceLinkEntity;
import com.recruitment.system.performance.entity.PerformanceKpiRecordEntity;
import com.recruitment.system.performance.entity.PerformanceSupervisorReviewEntity;
import com.recruitment.system.performance.vo.PerformanceMetricItemVO;

import java.util.List;
import java.util.Map;

public interface PerformanceAiSummaryService {

    PerformanceAiSummaryService.AiSummaryBundle summarize(Long assessmentId,
                                                          PerformanceAssessmentEntity assessment,
                                                          List<PerformanceMetricItemVO> metrics,
                                                          List<PerformanceKpiRecordEntity> kpis,
                                                          List<PerformanceAttendanceLinkEntity> attendanceLinks,
                                                          List<PerformanceSupervisorReviewEntity> supervisorReviews,
                                                          Map<String, Object> ruleResultMap,
                                                          PerformanceAnalyzeRequest request);

    record AiSummaryBundle(String overallComment,
                           String indicatorSummary,
                           List<String> strengths,
                           List<String> improvements,
                           String promotionSuggestion,
                           List<String> riskTips) {
    }
}
