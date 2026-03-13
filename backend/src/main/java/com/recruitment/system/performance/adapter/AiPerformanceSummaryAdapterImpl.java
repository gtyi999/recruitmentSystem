package com.recruitment.system.performance.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.performance.config.PerformanceAiProperties;
import com.recruitment.system.performance.enums.PerformanceErrorCode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class AiPerformanceSummaryAdapterImpl implements AiPerformanceSummaryAdapter {

    private final RestTemplate performanceAiRestTemplate;
    private final PerformanceAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AiPerformanceSummaryAdapterImpl(@Qualifier("performanceAiRestTemplate") RestTemplate performanceAiRestTemplate,
                                           PerformanceAiProperties properties,
                                           AiCapabilityRuntimeService runtimeService,
                                           ObjectMapper objectMapper) {
        this.performanceAiRestTemplate = performanceAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiPerformanceSummaryResult summarize(AiPerformanceSummaryCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristic(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.PERFORMANCE_ANALYSIS).getMaxRetries();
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

                ResponseEntity<String> response = performanceAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);
                String responseJson = response.getBody();
                JsonNode contentNode = extractContentNode(responseJson);
                return parseResult(contentNode, requestJson, responseJson, i);
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }
        throw new BusinessException(PerformanceErrorCode.AI_SUMMARY_FAILED.code(),
            "AI performance summary failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private AiPerformanceSummaryResult heuristic(AiPerformanceSummaryCommand command) {
        try {
            JsonNode rule = objectMapper.readTree(command.getRuleResultJson());
            double score = rule.path("finalScore").asDouble(0D);
            String grade = rule.path("gradeSuggestion").asText("C");
            List<String> risks = objectMapper.convertValue(rule.path("riskTips"), objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
            if (risks == null || risks.isEmpty()) {
                risks = List.of("暂未识别到高风险项，但建议持续跟踪目标完成稳定性");
            }

            String overall = String.format(Locale.ROOT, "本期综合得分%.2f，建议绩效等级%s，整体表现与岗位目标基本匹配。", score, grade);
            String indicator = "绩效指标、KPI/OKR、考勤与主管评价已纳入统一评分，建议持续提升低权重项的完成稳定性。";
            List<String> strengths = List.of("执行目标清晰", "关键事项推进较稳定");
            List<String> improvements = List.of("进一步提升高权重指标达成率", "保持跨团队协作反馈闭环");
            String promotion = score >= 85
                ? "可纳入晋升/核心人才池观察，建议配置更高难度目标。"
                : "建议优先进入针对性培养计划，强化短板能力后再评估晋升。";

            String responsePayload = objectMapper.writeValueAsString(Map.of(
                "overallComment", overall,
                "indicatorSummary", indicator,
                "strengths", strengths,
                "improvements", improvements,
                "gradeSuggestion", grade,
                "promotionSuggestion", promotion,
                "riskTips", risks
            ));

            return AiPerformanceSummaryResult.builder()
                .overallComment(overall)
                .indicatorSummary(indicator)
                .strengths(strengths)
                .improvements(improvements)
                .gradeSuggestion(grade)
                .promotionSuggestion(promotion)
                .riskTips(risks)
                .requestPayload(null)
                .responsePayload(responsePayload)
                .retryCount(0)
                .build();
        } catch (JsonProcessingException ex) {
            throw new BusinessException(PerformanceErrorCode.AI_SUMMARY_FAILED.code(), ex.getMessage());
        }
    }

    private AiPerformanceSummaryResult parseResult(JsonNode node,
                                                   String requestPayload,
                                                   String responsePayload,
                                                   int retryCount) {
        return AiPerformanceSummaryResult.builder()
            .overallComment(node.path("overallComment").asText(""))
            .indicatorSummary(node.path("indicatorSummary").asText(""))
            .strengths(readArray(node.path("strengths")))
            .improvements(readArray(node.path("improvements")))
            .gradeSuggestion(node.path("gradeSuggestion").asText(""))
            .promotionSuggestion(node.path("promotionSuggestion").asText(""))
            .riskTips(readArray(node.path("riskTips")))
            .requestPayload(requestPayload)
            .responsePayload(responsePayload)
            .retryCount(retryCount)
            .build();
    }

    private List<String> readArray(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        return objectMapper.convertValue(node, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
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
}

