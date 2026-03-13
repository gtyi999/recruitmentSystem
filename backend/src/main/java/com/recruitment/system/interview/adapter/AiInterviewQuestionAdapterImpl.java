package com.recruitment.system.interview.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.interview.config.InterviewQuestionAiProperties;
import com.recruitment.system.interview.enums.InterviewErrorCode;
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
import java.util.Locale;
import java.util.Map;

@Component
public class AiInterviewQuestionAdapterImpl implements AiInterviewQuestionAdapter {

    private final RestTemplate interviewQuestionAiRestTemplate;
    private final InterviewQuestionAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AiInterviewQuestionAdapterImpl(@Qualifier("interviewQuestionAiRestTemplate") RestTemplate interviewQuestionAiRestTemplate,
                                          InterviewQuestionAiProperties properties,
                                          AiCapabilityRuntimeService runtimeService,
                                          ObjectMapper objectMapper) {
        this.interviewQuestionAiRestTemplate = interviewQuestionAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiInterviewQuestionResult generate(AiInterviewQuestionCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristic(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.INTERVIEW_QUESTION).getMaxRetries();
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

                ResponseEntity<String> response = interviewQuestionAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);
                String responseJson = response.getBody();

                JsonNode contentNode = extractContentNode(responseJson);
                List<AiInterviewQuestionItem> questions = readQuestions(contentNode);
                return AiInterviewQuestionResult.builder()
                    .questions(questions)
                    .requestPayload(requestJson)
                    .responsePayload(responseJson)
                    .retryCount(i)
                    .build();
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }

        throw new BusinessException(InterviewErrorCode.AI_QUESTION_GENERATION_FAILED.code(),
            "AI interview question generation failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private AiInterviewQuestionResult heuristic(AiInterviewQuestionCommand command) {
        try {
            JsonNode jobNode = objectMapper.readTree(command.getJobJson());
            String jobName = jobNode.path("jobName").asText("目标岗位");
            Map<String, Integer> categoryCounts = resolveCategoryCounts(command.getQuestionConfigJson());

            List<AiInterviewQuestionItem> questions = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
                for (int i = 0; i < entry.getValue(); i++) {
                    AiInterviewQuestionItem item = new AiInterviewQuestionItem();
                    item.setQuestionCategory(entry.getKey());
                    item.setQuestionText(buildQuestionText(entry.getKey(), jobName, i + 1));
                    item.setExpectedPoints(buildExpectedPoints(entry.getKey()));
                    questions.add(item);
                }
            }

            return AiInterviewQuestionResult.builder()
                .questions(questions)
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(Map.of("questions", questions)))
                .retryCount(0)
                .build();
        } catch (JsonProcessingException ex) {
            throw new BusinessException(InterviewErrorCode.AI_QUESTION_GENERATION_FAILED.code(), ex.getMessage());
        }
    }

    private Map<String, Integer> resolveCategoryCounts(String questionConfigJson) throws JsonProcessingException {
        JsonNode configNode = objectMapper.readTree(questionConfigJson);
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("BASIC", configNode.path("basicCount").asInt(2));
        counts.put("PROFESSIONAL", configNode.path("professionalCount").asInt(3));
        counts.put("PROJECT_EXPERIENCE", configNode.path("projectExperienceCount").asInt(2));
        counts.put("BEHAVIORAL", configNode.path("behavioralCount").asInt(2));
        counts.put("MANAGEMENT", configNode.path("managementCount").asInt(1));
        return counts;
    }

    private String buildQuestionText(String category, String jobName, int index) {
        return switch (category) {
            case "BASIC" -> "[基础题" + index + "] 你如何理解" + jobName + "岗位的核心职责，并给出最近一次实践案例？";
            case "PROFESSIONAL" -> "[专业题" + index + "] 请说明你在" + jobName + "相关技术栈中的关键决策与取舍。";
            case "PROJECT_EXPERIENCE" -> "[项目经验题" + index + "] 选一个代表性项目，说明目标、方案、结果和你的贡献。";
            case "BEHAVIORAL" -> "[行为题" + index + "] 描述一次跨团队冲突，你如何推动共识并达成结果？";
            case "MANAGEMENT" -> "[管理题" + index + "] 如果你负责带队交付高压项目，你会如何进行目标拆解与风险管理？";
            default -> "请介绍与你申请岗位最相关的一次工作经历。";
        };
    }

    private List<String> buildExpectedPoints(String category) {
        return switch (category) {
            case "BASIC" -> List.of("职责理解准确", "案例结构完整", "结果可量化");
            case "PROFESSIONAL" -> List.of("技术原理清晰", "方案有取舍", "能说明边界");
            case "PROJECT_EXPERIENCE" -> List.of("问题定义明确", "贡献可验证", "复盘有深度");
            case "BEHAVIORAL" -> List.of("沟通路径清晰", "行动导向", "反思到位");
            case "MANAGEMENT" -> List.of("目标拆解清楚", "风险识别全面", "推进机制有效");
            default -> List.of("表达清晰", "逻辑完整");
        };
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

    private List<AiInterviewQuestionItem> readQuestions(JsonNode contentNode) {
        JsonNode array = contentNode.path("questions");
        if (!array.isArray()) {
            return List.of();
        }

        List<AiInterviewQuestionItem> result = new ArrayList<>();
        for (JsonNode item : array) {
            String text = item.path("questionText").asText("").trim();
            if (text.isBlank()) {
                continue;
            }
            String category = normalizeCategory(item.path("questionCategory").asText("BASIC"));
            AiInterviewQuestionItem questionItem = new AiInterviewQuestionItem();
            questionItem.setQuestionCategory(category);
            questionItem.setQuestionText(text);
            questionItem.setExpectedPoints(readList(item.path("expectedPoints")));
            result.add(questionItem);
        }
        return result;
    }

    private String normalizeCategory(String category) {
        String normalized = category == null ? "BASIC" : category.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "BASIC", "PROFESSIONAL", "PROJECT_EXPERIENCE", "BEHAVIORAL", "MANAGEMENT" -> normalized;
            default -> "BASIC";
        };
    }

    private List<String> readList(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        return objectMapper.convertValue(node, new TypeReference<>() {
        });
    }
}


