package com.recruitment.system.resumescreening.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.config.ResumeScreeningAiProperties;
import com.recruitment.system.resumescreening.enums.ResumeScreeningErrorCode;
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
import java.util.Locale;
import java.util.Map;

@Component
public class AIResumeScreeningAdapterImpl implements AIResumeScreeningAdapter {

    private final RestTemplate resumeScreeningAiRestTemplate;
    private final ResumeScreeningAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AIResumeScreeningAdapterImpl(@Qualifier("resumeScreeningAiRestTemplate") RestTemplate resumeScreeningAiRestTemplate,
                                        ResumeScreeningAiProperties properties,
                                        AiCapabilityRuntimeService runtimeService,
                                        ObjectMapper objectMapper) {
        this.resumeScreeningAiRestTemplate = resumeScreeningAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiResumeScreeningResult screening(AiResumeScreeningCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristicScreening(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.RESUME_SCREENING).getMaxRetries();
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

                ResponseEntity<String> response = resumeScreeningAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);
                String responseJson = response.getBody();
                JsonNode contentNode = extractContentNode(responseJson);

                List<String> matched = readList(contentNode, "matchedItems");
                List<String> unmatched = readList(contentNode, "unmatchedItems");
                List<String> risks = readList(contentNode, "riskTips");
                BigDecimal score = contentNode.path("matchScore").isNumber()
                    ? contentNode.path("matchScore").decimalValue()
                    : BigDecimal.ZERO;

                return AiResumeScreeningResult.builder()
                    .matchScore(score)
                    .matchLevel(contentNode.path("matchLevel").asText("LOW"))
                    .matchedItems(matched)
                    .unmatchedItems(unmatched)
                    .riskTips(risks)
                    .recommendationReason(contentNode.path("recommendationReason").asText(""))
                    .suggestNextRound(contentNode.path("suggestNextRound").asBoolean(false))
                    .retryCount(i)
                    .requestPayload(requestJson)
                    .responsePayload(responseJson)
                    .build();
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }
        throw new BusinessException(ResumeScreeningErrorCode.SCREENING_EXECUTE_FAILED.code(),
            "AI screening invocation failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private AiResumeScreeningResult heuristicScreening(AiResumeScreeningCommand command) {
        try {
            JsonNode profileNode = objectMapper.readTree(command.getTalentProfileJson());
            List<String> coreSkills = readList(profileNode, "coreSkills");
            String resumeText = (command.getResumeRawText() == null ? "" : command.getResumeRawText()).toLowerCase(Locale.ROOT);

            List<String> matched = new ArrayList<>();
            List<String> unmatched = new ArrayList<>();
            for (String skill : coreSkills) {
                if (resumeText.contains(skill.toLowerCase(Locale.ROOT))) {
                    matched.add(skill);
                } else {
                    unmatched.add(skill);
                }
            }
            int total = coreSkills.isEmpty() ? 1 : coreSkills.size();
            BigDecimal score = BigDecimal.valueOf((matched.size() * 100.0) / total).setScale(2, RoundingMode.HALF_UP);
            String level = score.compareTo(new BigDecimal("75")) >= 0 ? "HIGH"
                : score.compareTo(new BigDecimal("45")) >= 0 ? "MEDIUM" : "LOW";

            List<String> risks = new ArrayList<>();
            if (score.compareTo(new BigDecimal("45")) < 0) {
                risks.add("核心技能匹配度偏低");
            }
            if (resumeText.length() < 80) {
                risks.add("简历信息较少，可能影响评估准确性");
            }

            return AiResumeScreeningResult.builder()
                .matchScore(score)
                .matchLevel(level)
                .matchedItems(matched)
                .unmatchedItems(unmatched)
                .riskTips(risks)
                .recommendationReason(level.equals("HIGH") ? "画像核心技能覆盖较好" : "建议人工复核关键技能与项目经验")
                .suggestNextRound(score.compareTo(new BigDecimal("60")) >= 0)
                .retryCount(0)
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(Map.of(
                    "score", score,
                    "level", level,
                    "matched", matched,
                    "unmatched", unmatched,
                    "riskTips", risks
                )))
                .build();
        } catch (JsonProcessingException ex) {
            throw new BusinessException(ResumeScreeningErrorCode.SCREENING_EXECUTE_FAILED.code(), ex.getMessage());
        }
    }

    private JsonNode extractContentNode(String responseJson) throws JsonProcessingException {
        JsonNode root = objectMapper.readTree(responseJson);
        JsonNode contentNode = root.path("content");
        if (contentNode.isObject()) {
            return contentNode;
        }
        if (contentNode.isTextual()) {
            return objectMapper.readTree(contentNode.asText());
        }
        JsonNode choices = root.path("choices");
        if (choices.isArray() && !choices.isEmpty()) {
            JsonNode first = choices.get(0).path("message").path("content");
            if (first.isTextual()) {
                return objectMapper.readTree(first.asText());
            }
        }
        throw new IllegalArgumentException("Invalid AI response content");
    }

    private List<String> readList(JsonNode node, String field) {
        JsonNode target = node.path(field);
        if (target.isArray()) {
            return objectMapper.convertValue(target, new TypeReference<>() {
            });
        }
        return List.of();
    }
}


