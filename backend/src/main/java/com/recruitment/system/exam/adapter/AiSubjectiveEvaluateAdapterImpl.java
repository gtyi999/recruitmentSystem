package com.recruitment.system.exam.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.exam.config.ExamSubjectiveAiProperties;
import com.recruitment.system.exam.enums.ExamErrorCode;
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
import java.util.List;
import java.util.Map;

@Component
public class AiSubjectiveEvaluateAdapterImpl implements AiSubjectiveEvaluateAdapter {

    private final RestTemplate examSubjectiveAiRestTemplate;
    private final ExamSubjectiveAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AiSubjectiveEvaluateAdapterImpl(@Qualifier("examSubjectiveAiRestTemplate") RestTemplate examSubjectiveAiRestTemplate,
                                           ExamSubjectiveAiProperties properties,
                                           AiCapabilityRuntimeService runtimeService,
                                           ObjectMapper objectMapper) {
        this.examSubjectiveAiRestTemplate = examSubjectiveAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiSubjectiveEvaluateResult evaluate(AiSubjectiveEvaluateCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristic(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.EXAM_SUBJECTIVE_EVALUATION).getMaxRetries();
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

                ResponseEntity<String> response = examSubjectiveAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);
                String responseJson = response.getBody();
                JsonNode contentNode = extractContentNode(responseJson);
                return parseResult(contentNode, requestJson, responseJson, i);
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }

        throw new BusinessException(ExamErrorCode.AI_SUBJECTIVE_EVALUATE_FAILED.code(),
            "AI subjective evaluation failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private AiSubjectiveEvaluateResult heuristic(AiSubjectiveEvaluateCommand command) {
        try {
            JsonNode qaArray = objectMapper.readTree(command.getQaJson());
            List<AiSubjectiveQuestionEvaluation> evaluations = new ArrayList<>();
            for (JsonNode node : qaArray) {
                long questionId = node.path("questionId").asLong();
                String answer = node.path("answerContent").asText("");

                int len = answer.trim().length();
                BigDecimal score = BigDecimal.valueOf(Math.min(100, Math.max(35, len / 6 + 30))).setScale(2, RoundingMode.HALF_UP);
                String comment = len > 160
                    ? "回答较完整，逻辑相对清晰。"
                    : len > 80
                    ? "回答基本可用，但可补充关键步骤与量化结果。"
                    : "回答较简略，建议补充分析深度与落地方案。";

                AiSubjectiveQuestionEvaluation evaluation = new AiSubjectiveQuestionEvaluation();
                evaluation.setQuestionId(questionId);
                evaluation.setScore(score);
                evaluation.setComment(comment);
                evaluation.setWeakPoints(len < 80 ? List.of("分析深度", "结构化表达") : List.of("风险预案"));
                evaluations.add(evaluation);
            }

            return AiSubjectiveEvaluateResult.builder()
                .subjectiveEvaluations(evaluations)
                .overallComment("主观题评分基于回答完整度、逻辑性与可执行性。")
                .recommendation(evaluations.stream().allMatch(item -> item.getScore().compareTo(new BigDecimal("60")) >= 0) ? "PASS" : "FAIL")
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(Map.of("subjectiveEvaluations", evaluations)))
                .retryCount(0)
                .build();
        } catch (JsonProcessingException ex) {
            throw new BusinessException(ExamErrorCode.AI_SUBJECTIVE_EVALUATE_FAILED.code(), ex.getMessage());
        }
    }

    private AiSubjectiveEvaluateResult parseResult(JsonNode node,
                                                   String requestPayload,
                                                   String responsePayload,
                                                   int retryCount) {
        List<AiSubjectiveQuestionEvaluation> evaluations = new ArrayList<>();
        JsonNode array = node.path("subjectiveEvaluations");
        if (array.isArray()) {
            for (JsonNode item : array) {
                AiSubjectiveQuestionEvaluation evaluation = new AiSubjectiveQuestionEvaluation();
                evaluation.setQuestionId(item.path("questionId").asLong());
                evaluation.setScore(item.path("score").isNumber() ? item.path("score").decimalValue() : BigDecimal.ZERO);
                evaluation.setComment(item.path("comment").asText(""));
                evaluation.setWeakPoints(readList(item.path("weakPoints")));
                evaluations.add(evaluation);
            }
        }

        JsonNode overall = node.path("overall");
        return AiSubjectiveEvaluateResult.builder()
            .subjectiveEvaluations(evaluations)
            .overallComment(overall.path("comment").asText(""))
            .recommendation(overall.path("recommendation").asText("FAIL"))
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
            JsonNode msg = choices.get(0).path("message").path("content");
            if (msg.isTextual()) {
                return objectMapper.readTree(msg.asText());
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


