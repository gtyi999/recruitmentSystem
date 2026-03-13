package com.recruitment.system.exam.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.exam.config.ExamPaperAiProperties;
import com.recruitment.system.exam.enums.ExamErrorCode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class AiExamPaperGenerateAdapterImpl implements AiExamPaperGenerateAdapter {

    private final RestTemplate examPaperAiRestTemplate;
    private final ExamPaperAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AiExamPaperGenerateAdapterImpl(@Qualifier("examPaperAiRestTemplate") RestTemplate examPaperAiRestTemplate,
                                          ExamPaperAiProperties properties,
                                          AiCapabilityRuntimeService runtimeService,
                                          ObjectMapper objectMapper) {
        this.examPaperAiRestTemplate = examPaperAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiExamPaperGenerateResult generate(AiExamPaperGenerateCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristic(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.EXAM_PAPER).getMaxRetries();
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

                ResponseEntity<String> response = examPaperAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);

                String responseJson = response.getBody();
                JsonNode contentNode = extractContentNode(responseJson);
                List<AiExamQuestionItem> questions = readQuestions(contentNode);
                return AiExamPaperGenerateResult.builder()
                    .questions(questions)
                    .requestPayload(requestJson)
                    .responsePayload(responseJson)
                    .retryCount(i)
                    .build();
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }
        throw new BusinessException(ExamErrorCode.AI_PAPER_GENERATE_FAILED.code(),
            "AI exam paper generation failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private AiExamPaperGenerateResult heuristic(AiExamPaperGenerateCommand command) {
        try {
            JsonNode config = objectMapper.readTree(command.getPaperConfigJson());
            Map<String, Integer> countMap = new LinkedHashMap<>();
            countMap.put("SINGLE_CHOICE", config.path("singleChoiceCount").asInt(4));
            countMap.put("MULTIPLE_CHOICE", config.path("multipleChoiceCount").asInt(3));
            countMap.put("TRUE_FALSE", config.path("trueFalseCount").asInt(3));
            countMap.put("SHORT_ANSWER", config.path("shortAnswerCount").asInt(2));
            countMap.put("SCENARIO_ANALYSIS", config.path("scenarioAnalysisCount").asInt(1));

            List<AiExamQuestionItem> questions = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : countMap.entrySet()) {
                for (int i = 1; i <= entry.getValue(); i++) {
                    questions.add(buildHeuristicQuestion(entry.getKey(), i));
                }
            }

            return AiExamPaperGenerateResult.builder()
                .questions(questions)
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(Map.of("questions", questions)))
                .retryCount(0)
                .build();
        } catch (JsonProcessingException e) {
            throw new BusinessException(ExamErrorCode.AI_PAPER_GENERATE_FAILED.code(), e.getMessage());
        }
    }

    private AiExamQuestionItem buildHeuristicQuestion(String type, int index) {
        AiExamQuestionItem item = new AiExamQuestionItem();
        item.setQuestionType(type);
        item.setKnowledgePoints(List.of("基础知识", "问题分析"));

        if ("SINGLE_CHOICE".equals(type)) {
            item.setQuestionStem("[单选题" + index + "] 下列哪项最能体现系统可扩展性设计？");
            item.setOptions(List.of("A. 硬编码配置", "B. 分层与解耦", "C. 关闭监控", "D. 减少日志"));
            item.setCorrectAnswer(List.of("B"));
        } else if ("MULTIPLE_CHOICE".equals(type)) {
            item.setQuestionStem("[多选题" + index + "] 关于高可用架构，哪些做法合理？");
            item.setOptions(List.of("A. 健康检查", "B. 单点依赖", "C. 限流熔断", "D. 读写分离"));
            item.setCorrectAnswer(List.of("A", "C", "D"));
        } else if ("TRUE_FALSE".equals(type)) {
            item.setQuestionStem("[判断题" + index + "] 缓存可以在任何场景下完全替代数据库。 (True/False)");
            item.setOptions(List.of("True", "False"));
            item.setCorrectAnswer(List.of("False"));
        } else if ("SHORT_ANSWER".equals(type)) {
            item.setQuestionStem("[简答题" + index + "] 简述你在项目中做技术选型时的关键判断维度。");
            item.setReferenceAnswer("应包含业务目标、性能、稳定性、成本、团队能力和可维护性等维度。");
        } else {
            item.setQuestionStem("[场景分析题" + index + "] 某核心服务在高峰期响应超时，请给出排查与优化方案。");
            item.setReferenceAnswer("应包含指标定位、瓶颈分析、限流降级、扩容、SQL/缓存优化、压测验证与复盘。");
        }
        return item;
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
        throw new IllegalArgumentException("Invalid AI response");
    }

    private List<AiExamQuestionItem> readQuestions(JsonNode contentNode) {
        JsonNode array = contentNode.path("questions");
        if (!array.isArray()) {
            return List.of();
        }

        List<AiExamQuestionItem> items = new ArrayList<>();
        for (JsonNode node : array) {
            AiExamQuestionItem item = new AiExamQuestionItem();
            item.setQuestionType(node.path("questionType").asText("SINGLE_CHOICE"));
            item.setQuestionStem(node.path("questionStem").asText(""));
            item.setOptions(readList(node.path("options")));
            item.setCorrectAnswer(readList(node.path("correctAnswer")));
            item.setReferenceAnswer(node.path("referenceAnswer").asText(""));
            item.setKnowledgePoints(readList(node.path("knowledgePoints")));
            if (item.getQuestionStem() != null && !item.getQuestionStem().isBlank()) {
                items.add(item);
            }
        }
        return items;
    }

    private List<String> readList(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        return objectMapper.convertValue(node, new TypeReference<>() {
        });
    }
}


