package com.recruitment.system.salaryband.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.salaryband.config.SalaryBandAiProperties;
import com.recruitment.system.salaryband.enums.SalaryBandErrorCode;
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
import java.util.Map;

@Component
public class SalaryBandAiAdapterImpl implements SalaryBandAiAdapter {

    private final RestTemplate salaryBandAiRestTemplate;
    private final SalaryBandAiProperties properties;
    private final AiCapabilityRuntimeService runtimeService;
    private final ObjectMapper objectMapper;

    public SalaryBandAiAdapterImpl(@Qualifier("salaryBandAiRestTemplate") RestTemplate salaryBandAiRestTemplate,
                                   SalaryBandAiProperties properties,
                                   AiCapabilityRuntimeService runtimeService,
                                   ObjectMapper objectMapper) {
        this.salaryBandAiRestTemplate = salaryBandAiRestTemplate;
        this.properties = properties;
        this.runtimeService = runtimeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public SalaryBandAiResult analyze(SalaryBandAiCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristic(command);
        }

        RuntimeException lastEx = null;
        int retries = runtimeService.getRequiredConfig(AiCapabilityCodeEnum.SALARY_BAND).getMaxRetries();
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

                ResponseEntity<String> response = salaryBandAiRestTemplate.postForEntity(
                    properties.getBaseUrl(), new HttpEntity<>(requestJson, headers), String.class);
                String responseJson = response.getBody();
                JsonNode contentNode = extractContent(responseJson);

                return SalaryBandAiResult.builder()
                    .aiSalaryLow(contentNode.path("aiSalaryLow").decimalValue())
                    .aiSalaryMedian(contentNode.path("aiSalaryMedian").decimalValue())
                    .aiSalaryHigh(contentNode.path("aiSalaryHigh").decimalValue())
                    .analysisExplanation(contentNode.path("analysisExplanation").asText(""))
                    .factorExplanation(contentNode.path("factorExplanation").asText(""))
                    .riskTips(readList(contentNode, "riskTips"))
                    .offerRangeSuggestion(contentNode.path("offerRangeSuggestion").asText(""))
                    .requestPayload(requestJson)
                    .responsePayload(responseJson)
                    .retryCount(i)
                    .build();
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }
        throw new BusinessException(SalaryBandErrorCode.AI_ANALYSIS_FAILED.code(),
            "AI salary band analyze failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private SalaryBandAiResult heuristic(SalaryBandAiCommand command) {
        try {
            JsonNode rule = objectMapper.readTree(command.getRuleCalcJson());
            BigDecimal low = rule.path("ruleSalaryLow").decimalValue();
            BigDecimal median = rule.path("ruleSalaryMedian").decimalValue();
            BigDecimal high = rule.path("ruleSalaryHigh").decimalValue();

            BigDecimal aiLow = low.multiply(new BigDecimal("0.98")).setScale(2, RoundingMode.HALF_UP);
            BigDecimal aiMedian = median.setScale(2, RoundingMode.HALF_UP);
            BigDecimal aiHigh = high.multiply(new BigDecimal("1.02")).setScale(2, RoundingMode.HALF_UP);

            return SalaryBandAiResult.builder()
                .aiSalaryLow(aiLow)
                .aiSalaryMedian(aiMedian)
                .aiSalaryHigh(aiHigh)
                .analysisExplanation("基于规则计算结果和候选人背景，建议在规则带宽附近给出offer。")
                .factorExplanation("规则计算已综合岗位基础范围、行业参考、地域系数、学历年限因子。")
                .riskTips(List.of("需结合候选人当前薪资与期望薪资进行二次校准"))
                .offerRangeSuggestion(aiLow + " - " + aiHigh)
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(Map.of(
                    "aiSalaryLow", aiLow,
                    "aiSalaryMedian", aiMedian,
                    "aiSalaryHigh", aiHigh
                )))
                .retryCount(0)
                .build();
        } catch (JsonProcessingException e) {
            throw new BusinessException(SalaryBandErrorCode.AI_ANALYSIS_FAILED.code(), e.getMessage());
        }
    }

    private JsonNode extractContent(String responseJson) throws JsonProcessingException {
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
        throw new IllegalArgumentException("Invalid AI response");
    }

    private List<String> readList(JsonNode node, String field) {
        JsonNode array = node.path(field);
        if (array.isArray()) {
            return objectMapper.convertValue(array, new TypeReference<>() {
            });
        }
        return List.of();
    }
}
