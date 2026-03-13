package com.recruitment.system.interview.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.interview.config.InterviewEvaluationAiProperties;
import com.recruitment.system.interview.enums.InterviewErrorCode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Component
public class AiInterviewEvaluationAdapterImpl implements AiInterviewEvaluationAdapter {

    private final RestTemplate interviewEvaluationAiRestTemplate;
    private final InterviewEvaluationAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AiInterviewEvaluationAdapterImpl(@Qualifier("interviewEvaluationAiRestTemplate") RestTemplate interviewEvaluationAiRestTemplate,
                                            InterviewEvaluationAiProperties properties,
                                            AiCapabilityRuntimeService runtimeService,
                                            ObjectMapper objectMapper) {
        this.interviewEvaluationAiRestTemplate = interviewEvaluationAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiInterviewEvaluationResult evaluate(AiInterviewEvaluationCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristic(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.INTERVIEW_EVALUATION).getMaxRetries();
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

                ResponseEntity<String> response = interviewEvaluationAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);
                String responseJson = response.getBody();

                JsonNode contentNode = extractContentNode(responseJson);
                return parseResult(contentNode, requestJson, responseJson, i);
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }

        throw new BusinessException(InterviewErrorCode.AI_EVALUATION_FAILED.code(),
            "AI interview evaluation failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private AiInterviewEvaluationResult heuristic(AiInterviewEvaluationCommand command) {
        try {
            JsonNode qaNode = objectMapper.readTree(command.getQaJson());
            List<AiInterviewEvaluationItem> questionEvaluations = new ArrayList<>();

            for (JsonNode item : qaNode) {
                long questionId = item.path("questionId").asLong();
                String answer = item.path("candidateAnswer").asText("");

                int length = answer.trim().length();
                BigDecimal score = BigDecimal.valueOf(Math.min(100, Math.max(35, length / 8 + 35)));
                String comment = length >= 160
                    ? "回答结构较完整，细节覆盖较多。"
                    : length >= 80
                    ? "回答较为完整，但可补充量化结果与关键决策。"
                    : "回答偏简略，建议补充背景、行动与结果。";

                AiInterviewEvaluationItem evaluationItem = new AiInterviewEvaluationItem();
                evaluationItem.setQuestionId(questionId);
                evaluationItem.setScore(score);
                evaluationItem.setComment(comment);
                evaluationItem.setStrengths(List.of("表达清晰", "能围绕问题作答"));
                evaluationItem.setRiskPoints(length < 80
                    ? List.of("细节不足", "缺少量化结果")
                    : List.of("可进一步补充复盘深度"));
                questionEvaluations.add(evaluationItem);
            }

            BigDecimal overallScore = questionEvaluations.isEmpty()
                ? BigDecimal.ZERO
                : questionEvaluations.stream()
                .map(AiInterviewEvaluationItem::getScore)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(questionEvaluations.size()), 2, RoundingMode.HALF_UP);

            String recommendation = overallScore.compareTo(new BigDecimal("80")) >= 0 ? "HIRE"
                : overallScore.compareTo(new BigDecimal("60")) >= 0 ? "HOLD" : "REJECT";

            return AiInterviewEvaluationResult.builder()
                .questionEvaluations(questionEvaluations)
                .overallScore(overallScore)
                .overallComment("基于回答完整度与关键能力匹配度的综合评估。")
                .overallStrengths(List.of("沟通表达较稳定", "具备基础岗位能力"))
                .overallRiskPoints(overallScore.compareTo(new BigDecimal("60")) < 0
                    ? List.of("核心能力证据不足", "项目复盘深度不够")
                    : List.of("建议下一轮重点验证复杂场景处理能力"))
                .recommendation(recommendation)
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(Map.of(
                    "overallScore", overallScore,
                    "recommendation", recommendation,
                    "questionEvaluations", questionEvaluations.stream().sorted(Comparator.comparing(AiInterviewEvaluationItem::getQuestionId)).toList()
                )))
                .retryCount(0)
                .build();
        } catch (JsonProcessingException ex) {
            throw new BusinessException(InterviewErrorCode.AI_EVALUATION_FAILED.code(), ex.getMessage());
        }
    }

    private AiInterviewEvaluationResult parseResult(JsonNode contentNode,
                                                    String requestJson,
                                                    String responseJson,
                                                    int retryCount) {
        List<AiInterviewEvaluationItem> items = new ArrayList<>();
        JsonNode itemArray = contentNode.path("questionEvaluations");
        if (itemArray.isArray()) {
            for (JsonNode node : itemArray) {
                AiInterviewEvaluationItem item = new AiInterviewEvaluationItem();
                item.setQuestionId(node.path("questionId").asLong());
                item.setScore(node.path("score").isNumber() ? node.path("score").decimalValue() : BigDecimal.ZERO);
                item.setComment(node.path("comment").asText(""));
                item.setStrengths(readList(node.path("strengths")));
                item.setRiskPoints(readList(node.path("riskPoints")));
                items.add(item);
            }
        }

        JsonNode overall = contentNode.path("overall");
        return AiInterviewEvaluationResult.builder()
            .questionEvaluations(items)
            .overallScore(overall.path("score").isNumber() ? overall.path("score").decimalValue() : BigDecimal.ZERO)
            .overallComment(overall.path("comment").asText(""))
            .overallStrengths(readList(overall.path("strengths")))
            .overallRiskPoints(readList(overall.path("riskPoints")))
            .recommendation(overall.path("recommendation").asText("HOLD"))
            .requestPayload(requestJson)
            .responsePayload(responseJson)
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

    private List<String> readList(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        return objectMapper.convertValue(node, new TypeReference<>() {
        });
    }
}


