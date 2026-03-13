package com.recruitment.system.resumescreening.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.resumescreening.config.ResumeParserProperties;
import com.recruitment.system.resumescreening.enums.ResumeScreeningErrorCode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class ResumeParserAdapterImpl implements ResumeParserAdapter {

    private final RestTemplate resumeParserRestTemplate;
    private final ResumeParserProperties properties;
    private final ObjectMapper objectMapper;

    public ResumeParserAdapterImpl(@Qualifier("resumeParserRestTemplate") RestTemplate resumeParserRestTemplate,
                                   ResumeParserProperties properties,
                                   ObjectMapper objectMapper) {
        this.resumeParserRestTemplate = resumeParserRestTemplate;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    @Override
    public ResumeParseResult parse(ResumeParseCommand command) {
        if (properties.getBaseUrl() == null || properties.getBaseUrl().isBlank()) {
            return heuristicParse(command);
        }

        RuntimeException lastEx = null;
        int retries = properties.getMaxRetries() == null ? 0 : properties.getMaxRetries();
        for (int i = 0; i <= retries; i++) {
            try {
                Map<String, Object> payload = new HashMap<>();
                payload.put("fileName", command.getFileName());
                payload.put("fileType", command.getFileType());
                payload.put("fileUrl", command.getFileUrl());
                payload.put("rawResumeText", command.getRawResumeText());
                String requestJson = objectMapper.writeValueAsString(payload);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                if (properties.getApiKey() != null && !properties.getApiKey().isBlank()) {
                    headers.setBearerAuth(properties.getApiKey());
                }

                HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);
                ResponseEntity<String> response = resumeParserRestTemplate.postForEntity(properties.getBaseUrl(), entity, String.class);
                String responseJson = response.getBody();

                Map<String, Object> normalized = Map.of(
                    "rawText", command.getRawResumeText(),
                    "structured", responseJson
                );

                return ResumeParseResult.builder()
                    .rawText(command.getRawResumeText())
                    .structuredJson(objectMapper.writeValueAsString(normalized))
                    .parserName(properties.getParserName())
                    .parserVersion(properties.getParserVersion())
                    .retryCount(i)
                    .requestPayload(requestJson)
                    .responsePayload(responseJson)
                    .build();
            } catch (RuntimeException | JsonProcessingException ex) {
                lastEx = ex instanceof RuntimeException ? (RuntimeException) ex : new RuntimeException(ex);
            }
        }
        throw new BusinessException(ResumeScreeningErrorCode.RESUME_PARSE_FAILED.code(),
            "Resume parser invocation failed: " + (lastEx == null ? "unknown" : lastEx.getMessage()));
    }

    private ResumeParseResult heuristicParse(ResumeParseCommand command) {
        try {
            String rawText = command.getRawResumeText() == null ? "" : command.getRawResumeText();
            String lower = rawText.toLowerCase(Locale.ROOT);
            List<String> skillPool = List.of("java", "spring", "mysql", "redis", "kafka", "python", "react", "go", "docker");
            List<String> skills = skillPool.stream().filter(lower::contains).map(String::toUpperCase).toList();

            Map<String, Object> structured = new LinkedHashMap<>();
            structured.put("candidateSummary", rawText.length() > 300 ? rawText.substring(0, 300) : rawText);
            structured.put("skills", skills);
            structured.put("estimatedYears", extractYears(lower));
            structured.put("educationHint", lower.contains("master") || lower.contains("硕士") ? "MASTER"
                : lower.contains("phd") || lower.contains("博士") ? "PHD"
                : lower.contains("bachelor") || lower.contains("本科") ? "BACHELOR" : "UNKNOWN");

            return ResumeParseResult.builder()
                .rawText(rawText)
                .structuredJson(objectMapper.writeValueAsString(structured))
                .parserName("heuristic-parser")
                .parserVersion("1.0")
                .retryCount(0)
                .requestPayload(null)
                .responsePayload(objectMapper.writeValueAsString(structured))
                .build();
        } catch (JsonProcessingException e) {
            throw new BusinessException(ResumeScreeningErrorCode.RESUME_PARSE_FAILED.code(), e.getMessage());
        }
    }

    private int extractYears(String lowerText) {
        for (int i = 15; i >= 1; i--) {
            if (lowerText.contains(i + " year") || lowerText.contains(i + "年")) {
                return i;
            }
        }
        return 0;
    }
}
