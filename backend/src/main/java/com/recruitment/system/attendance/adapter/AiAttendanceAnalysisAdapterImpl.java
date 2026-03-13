package com.recruitment.system.attendance.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.attendance.config.AttendanceAiProperties;
import com.recruitment.system.attendance.enums.AttendanceErrorCode;
import com.recruitment.system.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class AiAttendanceAnalysisAdapterImpl implements AiAttendanceAnalysisAdapter {

    private final RestTemplate attendanceAiRestTemplate;
    private final AttendanceAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AiAttendanceAnalysisAdapterImpl(@Qualifier("attendanceAiRestTemplate") RestTemplate attendanceAiRestTemplate,
                                           AttendanceAiProperties properties,
                                           AiCapabilityRuntimeService runtimeService,
                                           ObjectMapper objectMapper) {
        this.attendanceAiRestTemplate = attendanceAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiAttendanceAnalysisResult analyze(AiAttendanceAnalysisCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristic(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.ATTENDANCE_ANALYSIS).getMaxRetries();
        for (int i = 0; i <= retries; i++) {
            try {
                Map<String, Object> payload = Map.of(
                    "model", command.getModel(),
                    "temperature", command.getTemperature(),
                    "max_tokens", command.getMaxTokens(),
                    "messages", List.of(
                        Map.of("role", "system", "content", command.getSystemPrompt()),
                        Map.of("role", "user", "content", command.getUserPrompt())
                    ),
                    "response_format", Map.of("type", "json_object")
                );
                String requestJson = objectMapper.writeValueAsString(payload);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                if (properties.getApiKey() != null && !properties.getApiKey().isBlank()) {
                    headers.setBearerAuth(properties.getApiKey());
                }

                ResponseEntity<String> response = attendanceAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);
                String responseJson = response.getBody();
                JsonNode contentNode = extractContentNode(responseJson);
                return parseResult(contentNode, requestJson, responseJson, i);
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }

        throw new BusinessException(AttendanceErrorCode.AI_ANALYSIS_FAILED.code(),
            "AI attendance analysis failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private AiAttendanceAnalysisResult heuristic(AiAttendanceAnalysisCommand command) {
        try {
            JsonNode summary = objectMapper.readTree(command.getRuleSummaryJson());
            BigDecimal lateRate = decimal(summary.path("lateRate").asDouble(0D));
            BigDecimal absenceRate = decimal(summary.path("absenceRate").asDouble(0D));
            BigDecimal leaveHours = decimal(summary.path("totalLeaveHours").asDouble(0D));
            BigDecimal overtimeHours = decimal(summary.path("totalOvertimeHours").asDouble(0D));
            int lateCount = summary.path("lateCount").asInt(0);
            int absentCount = summary.path("absentCount").asInt(0);
            int employeeCount = summary.path("employeeCount").asInt(0);

            String lateText = String.format(Locale.ROOT,
                "%s维度共%d人，迟到%d次，迟到率%s。建议聚焦高频迟到人员并校准到岗节奏。",
                command.getScopeValue(), employeeCount, lateCount, percent(lateRate));
            String absenceText = String.format(Locale.ROOT,
                "区间内缺勤%d次，缺勤率%s。建议复核排班覆盖与请假审批时效，降低未报备缺勤。",
                absentCount, percent(absenceRate));
            String leaveText = String.format(Locale.ROOT,
                "累计请假时长%s小时，建议按周跟踪连续请假与集中请假模式，提前安排替补班次。",
                leaveHours.stripTrailingZeros().toPlainString());
            String overtimeText = String.format(Locale.ROOT,
                "累计加班%s小时。若持续高位，建议进行任务拆分与排班再平衡。",
                overtimeHours.stripTrailingZeros().toPlainString());
            String trendText = String.format(Locale.ROOT,
                "当前%s维度呈现“迟到率%s、缺勤率%s、加班%s小时”的组合特征，需同步优化考勤纪律与负荷管理。",
                command.getScope(), percent(lateRate), percent(absenceRate), overtimeHours.stripTrailingZeros().toPlainString());
            String suggestion = "建议建立月度阈值预警（迟到、缺勤、加班），并将团队负责人纳入考勤治理闭环。";

            return AiAttendanceAnalysisResult.builder()
                .lateFrequencyAnalysis(lateText)
                .absenceAnomalyAnalysis(absenceText)
                .leavePatternAnalysis(leaveText)
                .overtimeAnomalyAnalysis(overtimeText)
                .teamTrendAnalysis(trendText)
                .managementSuggestion(suggestion)
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(Map.of(
                    "lateFrequencyAnalysis", lateText,
                    "absenceAnomalyAnalysis", absenceText,
                    "leavePatternAnalysis", leaveText,
                    "overtimeAnomalyAnalysis", overtimeText,
                    "teamTrendAnalysis", trendText,
                    "managementSuggestion", suggestion
                )))
                .retryCount(0)
                .build();
        } catch (JsonProcessingException ex) {
            throw new BusinessException(AttendanceErrorCode.AI_ANALYSIS_FAILED.code(), ex.getMessage());
        }
    }

    private AiAttendanceAnalysisResult parseResult(JsonNode node,
                                                   String requestPayload,
                                                   String responsePayload,
                                                   int retryCount) {
        return AiAttendanceAnalysisResult.builder()
            .lateFrequencyAnalysis(node.path("lateFrequencyAnalysis").asText(""))
            .absenceAnomalyAnalysis(node.path("absenceAnomalyAnalysis").asText(""))
            .leavePatternAnalysis(node.path("leavePatternAnalysis").asText(""))
            .overtimeAnomalyAnalysis(node.path("overtimeAnomalyAnalysis").asText(""))
            .teamTrendAnalysis(node.path("teamAttendanceTrendAnalysis").asText(node.path("teamTrendAnalysis").asText("")))
            .managementSuggestion(node.path("managementSuggestion").asText(""))
            .requestPayload(requestPayload)
            .responsePayload(responsePayload)
            .retryCount(retryCount)
            .build();
    }

    private JsonNode extractContentNode(String responseJson) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(responseJson);
        JsonNode content = root.path("content");
        if (content.isObject()) {
            return content;
        }
        if (content.isTextual()) {
            return objectMapper.readTree(content.asText());
        }
        JsonNode choices = root.path("choices");
        if (choices.isArray() && !choices.isEmpty()) {
            JsonNode msgContent = choices.get(0).path("message").path("content");
            if (msgContent.isTextual()) {
                return objectMapper.readTree(msgContent.asText());
            }
        }
        throw new IllegalArgumentException("Invalid AI response content");
    }

    private BigDecimal decimal(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
    }

    private String percent(BigDecimal decimalRate) {
        return decimalRate.multiply(new BigDecimal("100")).setScale(2, RoundingMode.HALF_UP) + "%";
    }
}
