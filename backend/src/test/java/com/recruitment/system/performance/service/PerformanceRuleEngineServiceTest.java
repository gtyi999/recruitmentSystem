package com.recruitment.system.performance.service;

import com.recruitment.system.performance.enums.PerformanceGradeEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

class PerformanceRuleEngineServiceTest {

    private final PerformanceRuleEngineService service = new PerformanceRuleEngineService();

    @Test
    void shouldReturnGradeAForHighPerformance() {
        PerformanceRuleEngineService.PerformanceRuleResult result = service.evaluate(
            PerformanceRuleEngineService.PerformanceRuleInput.builder()
                .metrics(List.of(PerformanceRuleEngineService.MetricData.builder()
                    .completionRate(new BigDecimal("0.95"))
                    .weight(new BigDecimal("1"))
                    .build()))
                .kpis(List.of(PerformanceRuleEngineService.KpiData.builder()
                    .completionRate(new BigDecimal("0.92"))
                    .weight(new BigDecimal("1"))
                    .build()))
                .attendanceLinks(List.of(PerformanceRuleEngineService.AttendanceData.builder()
                    .lateCount(1)
                    .absentCount(0)
                    .leaveDays(new BigDecimal("0.5"))
                    .overtimeHours(new BigDecimal("4"))
                    .build()))
                .supervisorReviews(List.of(PerformanceRuleEngineService.SupervisorData.builder()
                    .overallScore(new BigDecimal("93"))
                    .build()))
                .scoringConfig(Map.of(
                    "metricWeight", 0.35,
                    "kpiWeight", 0.30,
                    "attendanceWeight", 0.15,
                    "supervisorWeight", 0.20
                ))
                .build()
        );

        Assertions.assertEquals(PerformanceGradeEnum.A, result.getGradeSuggestion());
        Assertions.assertTrue(result.getFinalScore().compareTo(new BigDecimal("90")) >= 0);
    }

    @Test
    void shouldProduceRiskTipsWhenAttendanceAndKpiLow() {
        PerformanceRuleEngineService.PerformanceRuleResult result = service.evaluate(
            PerformanceRuleEngineService.PerformanceRuleInput.builder()
                .metrics(List.of(PerformanceRuleEngineService.MetricData.builder()
                    .completionRate(new BigDecimal("0.75"))
                    .weight(new BigDecimal("1"))
                    .build()))
                .kpis(List.of(PerformanceRuleEngineService.KpiData.builder()
                    .completionRate(new BigDecimal("0.55"))
                    .weight(new BigDecimal("1"))
                    .build()))
                .attendanceLinks(List.of(PerformanceRuleEngineService.AttendanceData.builder()
                    .lateCount(8)
                    .absentCount(2)
                    .leaveDays(new BigDecimal("3"))
                    .overtimeHours(new BigDecimal("10"))
                    .build()))
                .supervisorReviews(List.of(PerformanceRuleEngineService.SupervisorData.builder()
                    .overallScore(new BigDecimal("68"))
                    .build()))
                .scoringConfig(Map.of())
                .build()
        );

        Assertions.assertTrue(result.getRiskTips().stream().anyMatch(item -> item.contains("KPI/OKR")));
        Assertions.assertTrue(result.getRiskTips().stream().anyMatch(item -> item.contains("考勤表现")));
    }
}

