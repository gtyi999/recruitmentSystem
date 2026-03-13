package com.recruitment.system.ai.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.ai.config.AiGatewayProperties;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.talentprofile.enums.TalentProfileErrorCode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
public class AiGatewayAdapterImpl implements AiGatewayAdapter {

    private final RestTemplate aiRestTemplate;
    private final AiGatewayProperties aiGatewayProperties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public AiGatewayAdapterImpl(@Qualifier("aiRestTemplate") RestTemplate aiRestTemplate,
                                AiGatewayProperties aiGatewayProperties,
                                AiCapabilityRuntimeService runtimeService,
                                ObjectMapper objectMapper) {
        this.aiRestTemplate = aiRestTemplate;
        this.aiGatewayProperties = aiGatewayProperties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public AiTalentProfileGenerateResult generateTalentProfile(AiTalentProfileGenerateCommand command) {
        if (aiGatewayProperties.getBaseUrl() == null || aiGatewayProperties.getBaseUrl().isBlank()) {
            throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_GENERATE_FAILED.code(),
                "AI gateway base URL is not configured");
        }

        int maxRetries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.TALENT_PROFILE).getMaxRetries();
        RuntimeException lastEx = null;
        String requestJson = null;
        String responseJson = null;

        for (int retry = 0; retry <= maxRetries; retry++) {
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
                requestJson = writeValue(payload);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                if (aiGatewayProperties.getApiKey() != null && !aiGatewayProperties.getApiKey().isBlank()) {
                    headers.setBearerAuth(aiGatewayProperties.getApiKey());
                }

                HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);
                ResponseEntity<String> response = aiRestTemplate.postForEntity(aiGatewayProperties.getBaseUrl(), entity, String.class);
                responseJson = response.getBody();
                String result = extractResultContent(responseJson);

                return AiTalentProfileGenerateResult.builder()
                    .requestPayload(requestJson)
                    .responsePayload(responseJson)
                    .resultContentJson(result)
                    .retryCount(retry)
                    .build();
            } catch (RuntimeException ex) {
                lastEx = ex;
            }
        }

        throw new BusinessException(TalentProfileErrorCode.TALENT_PROFILE_GENERATE_FAILED.code(),
            "AI gateway invocation failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private String extractResultContent(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);
            JsonNode direct = root.path("content");
            if (direct.isTextual() && !direct.asText().isBlank()) {
                return direct.asText();
            }
            JsonNode choices = root.path("choices");
            if (choices.isArray() && !choices.isEmpty()) {
                JsonNode message = choices.get(0).path("message");
                JsonNode content = message.path("content");
                if (content.isTextual()) {
                    return content.asText();
                }
            }
            throw new IllegalArgumentException("Cannot find AI content in response");
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("AI response is not valid JSON", e);
        }
    }

    private String writeValue(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize AI request", e);
        }
    }
}
