package com.recruitment.system.performance.service;

import com.recruitment.system.performance.enums.PerformanceGradeEnum;
import lombok.Builder;
import lombok.Data;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PerformanceRuleEngineService {

    public PerformanceRuleResult evaluate(PerformanceRuleInput input) {
        Weights weights = Weights.fromConfig(input.getScoringConfig());

        BigDecimal metricScore = weightedAverage(input.getMetrics(),
            item -> clamp100(item.getCompletionRate().multiply(new BigDecimal("100"))),
            MetricData::getWeight);

        BigDecimal kpiScore = weightedAverage(input.getKpis(),
            item -> clamp100(item.getCompletionRate().multiply(new BigDecimal("100"))),
            KpiData::getWeight);

        BigDecimal attendanceScore = calculateAttendanceScore(input.getAttendanceLinks());
        BigDecimal supervisorScore = calculateSupervisorScore(input.getSupervisorReviews());

        BigDecimal finalScore = metricScore.multiply(weights.metricWeight)
            .add(kpiScore.multiply(weights.kpiWeight))
            .add(attendanceScore.multiply(weights.attendanceWeight))
            .add(supervisorScore.multiply(weights.supervisorWeight))
            .setScale(2, RoundingMode.HALF_UP);

        PerformanceGradeEnum gradeSuggestion = toGrade(finalScore);
        List<String> strengths = new ArrayList<>();
        List<String> improvements = new ArrayList<>();
        List<String> riskTips = new ArrayList<>();

        classify(metricScore, "绩效指标", strengths, improvements, riskTips);
        classify(kpiScore, "KPI/OKR", strengths, improvements, riskTips);
        classify(attendanceScore, "考勤表现", strengths, improvements, riskTips);
        classify(supervisorScore, "主管评价", strengths, improvements, riskTips);

        if (finalScore.compareTo(new BigDecimal("60")) < 0) {
            riskTips.add("综合绩效分低于60，存在绩效不达标风险");
        }

        Map<String, Object> evidence = new LinkedHashMap<>();
        evidence.put("metricScore", metricScore);
        evidence.put("kpiScore", kpiScore);
        evidence.put("attendanceScore", attendanceScore);
        evidence.put("supervisorScore", supervisorScore);
        evidence.put("weights", Map.of(
            "metricWeight", weights.metricWeight,
            "kpiWeight", weights.kpiWeight,
            "attendanceWeight", weights.attendanceWeight,
            "supervisorWeight", weights.supervisorWeight
        ));
        evidence.put("finalScore", finalScore);
        evidence.put("gradeSuggestion", gradeSuggestion.name());

        PerformanceRuleResult result = new PerformanceRuleResult();
        result.setMetricScore(metricScore);
        result.setKpiScore(kpiScore);
        result.setAttendanceScore(attendanceScore);
        result.setSupervisorScore(supervisorScore);
        result.setFinalScore(finalScore);
        result.setGradeSuggestion(gradeSuggestion);
        result.setStrengths(distinct(strengths));
        result.setImprovements(distinct(improvements));
        result.setRiskTips(distinct(riskTips));
        result.setEvidence(evidence);
        return result;
    }

    private void classify(BigDecimal score,
                          String label,
                          List<String> strengths,
                          List<String> improvements,
                          List<String> risks) {
        if (score.compareTo(new BigDecimal("85")) >= 0) {
            strengths.add(label + "表现突出");
        } else if (score.compareTo(new BigDecimal("70")) < 0) {
            improvements.add(label + "需要改进");
            risks.add(label + "低于预期，需制定改进计划");
        }
    }

    private BigDecimal calculateAttendanceScore(List<AttendanceData> attendanceLinks) {
        if (attendanceLinks == null || attendanceLinks.isEmpty()) {
            return new BigDecimal("80.00");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (AttendanceData item : attendanceLinks) {
            BigDecimal score = new BigDecimal("100")
                .subtract(BigDecimal.valueOf(item.getLateCount() == null ? 0 : item.getLateCount()).multiply(new BigDecimal("2")))
                .subtract(BigDecimal.valueOf(item.getAbsentCount() == null ? 0 : item.getAbsentCount()).multiply(new BigDecimal("10")))
                .subtract(valueOrZero(item.getLeaveDays()).multiply(new BigDecimal("1")))
                .subtract(valueOrZero(item.getOvertimeHours()).multiply(new BigDecimal("0.2")));
            if (score.compareTo(BigDecimal.ZERO) < 0) {
                score = BigDecimal.ZERO;
            }
            total = total.add(score);
        }
        return total.divide(new BigDecimal(attendanceLinks.size()), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateSupervisorScore(List<SupervisorData> supervisorReviews) {
        if (supervisorReviews == null || supervisorReviews.isEmpty()) {
            return new BigDecimal("80.00");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (SupervisorData item : supervisorReviews) {
            total = total.add(valueOrZero(item.getOverallScore()));
        }
        return total.divide(new BigDecimal(supervisorReviews.size()), 2, RoundingMode.HALF_UP);
    }

    private <T> BigDecimal weightedAverage(List<T> items,
                                           java.util.function.Function<T, BigDecimal> valueFn,
                                           java.util.function.Function<T, BigDecimal> weightFn) {
        if (items == null || items.isEmpty()) {
            return new BigDecimal("80.00");
        }
        BigDecimal weightTotal = BigDecimal.ZERO;
        BigDecimal scoreTotal = BigDecimal.ZERO;
        for (T item : items) {
            BigDecimal weight = valueOrZero(weightFn.apply(item));
            if (weight.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            scoreTotal = scoreTotal.add(clamp100(valueFn.apply(item)).multiply(weight));
            weightTotal = weightTotal.add(weight);
        }
        if (weightTotal.compareTo(BigDecimal.ZERO) == 0) {
            return new BigDecimal("80.00");
        }
        return scoreTotal.divide(weightTotal, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal clamp100(BigDecimal value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        if (value.compareTo(new BigDecimal("100")) > 0) {
            return new BigDecimal("100");
        }
        return value;
    }

    private List<String> distinct(List<String> source) {
        return source.stream().distinct().toList();
    }

    private PerformanceGradeEnum toGrade(BigDecimal score) {
        if (score.compareTo(new BigDecimal("90")) >= 0) {
            return PerformanceGradeEnum.A;
        }
        if (score.compareTo(new BigDecimal("80")) >= 0) {
            return PerformanceGradeEnum.B;
        }
        if (score.compareTo(new BigDecimal("70")) >= 0) {
            return PerformanceGradeEnum.C;
        }
        if (score.compareTo(new BigDecimal("60")) >= 0) {
            return PerformanceGradeEnum.D;
        }
        return PerformanceGradeEnum.E;
    }

    private static class Weights {
        private final BigDecimal metricWeight;
        private final BigDecimal kpiWeight;
        private final BigDecimal attendanceWeight;
        private final BigDecimal supervisorWeight;

        private Weights(BigDecimal metricWeight,
                        BigDecimal kpiWeight,
                        BigDecimal attendanceWeight,
                        BigDecimal supervisorWeight) {
            this.metricWeight = metricWeight;
            this.kpiWeight = kpiWeight;
            this.attendanceWeight = attendanceWeight;
            this.supervisorWeight = supervisorWeight;
        }

        private static Weights fromConfig(Map<String, Object> config) {
            BigDecimal metric = decimal(config, "metricWeight", "0.35");
            BigDecimal kpi = decimal(config, "kpiWeight", "0.30");
            BigDecimal attendance = decimal(config, "attendanceWeight", "0.15");
            BigDecimal supervisor = decimal(config, "supervisorWeight", "0.20");
            BigDecimal sum = metric.add(kpi).add(attendance).add(supervisor);
            if (sum.compareTo(BigDecimal.ZERO) <= 0) {
                return new Weights(new BigDecimal("0.35"), new BigDecimal("0.30"), new BigDecimal("0.15"), new BigDecimal("0.20"));
            }
            return new Weights(
                metric.divide(sum, 4, RoundingMode.HALF_UP),
                kpi.divide(sum, 4, RoundingMode.HALF_UP),
                attendance.divide(sum, 4, RoundingMode.HALF_UP),
                supervisor.divide(sum, 4, RoundingMode.HALF_UP)
            );
        }

        private static BigDecimal decimal(Map<String, Object> config, String key, String fallback) {
            if (config == null || !config.containsKey(key) || config.get(key) == null) {
                return new BigDecimal(fallback);
            }
            Object value = config.get(key);
            try {
                return new BigDecimal(String.valueOf(value));
            } catch (NumberFormatException ex) {
                return new BigDecimal(fallback);
            }
        }
    }

    @Data
    @Builder
    public static class PerformanceRuleInput {
        private List<MetricData> metrics;
        private List<KpiData> kpis;
        private List<AttendanceData> attendanceLinks;
        private List<SupervisorData> supervisorReviews;
        private Map<String, Object> scoringConfig;
    }

    @Data
    @Builder
    public static class MetricData {
        private BigDecimal completionRate;
        private BigDecimal weight;
    }

    @Data
    @Builder
    public static class KpiData {
        private BigDecimal completionRate;
        private BigDecimal weight;
    }

    @Data
    @Builder
    public static class AttendanceData {
        private Integer lateCount;
        private Integer absentCount;
        private BigDecimal leaveDays;
        private BigDecimal overtimeHours;
    }

    @Data
    @Builder
    public static class SupervisorData {
        private BigDecimal overallScore;
    }

    @Data
    public static class PerformanceRuleResult {
        private BigDecimal metricScore;
        private BigDecimal kpiScore;
        private BigDecimal attendanceScore;
        private BigDecimal supervisorScore;
        private BigDecimal finalScore;
        private PerformanceGradeEnum gradeSuggestion;
        private List<String> strengths;
        private List<String> improvements;
        private List<String> riskTips;
        private Map<String, Object> evidence;
    }
}
