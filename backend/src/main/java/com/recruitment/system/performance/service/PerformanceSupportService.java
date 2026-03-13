package com.recruitment.system.performance.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.performance.entity.PerformanceAssessmentEntity;
import com.recruitment.system.performance.entity.PerformanceTemplateEntity;
import com.recruitment.system.performance.enums.PerformanceErrorCode;
import com.recruitment.system.performance.repository.PerformanceAssessmentRepository;
import com.recruitment.system.performance.repository.PerformanceTemplateRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class PerformanceSupportService {

    private final PerformanceTemplateRepository templateRepository;
    private final PerformanceAssessmentRepository assessmentRepository;
    private final ObjectMapper objectMapper;

    public PerformanceSupportService(PerformanceTemplateRepository templateRepository,
                                     PerformanceAssessmentRepository assessmentRepository,
                                     ObjectMapper objectMapper) {
        this.templateRepository = templateRepository;
        this.assessmentRepository = assessmentRepository;
        this.objectMapper = objectMapper;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(PerformanceErrorCode.TENANT_REQUIRED);
        }
        return tenantId;
    }

    public PerformanceTemplateEntity getTemplateOrThrow(Long tenantId, Long templateId) {
        return templateRepository.findByIdAndTenantIdAndDeletedFalse(templateId, tenantId)
            .orElseThrow(() -> new BusinessException(PerformanceErrorCode.TEMPLATE_NOT_FOUND));
    }

    public PerformanceAssessmentEntity getAssessmentOrThrow(Long tenantId, Long assessmentId) {
        return assessmentRepository.findByIdAndTenantIdAndDeletedFalse(assessmentId, tenantId)
            .orElseThrow(() -> new BusinessException(PerformanceErrorCode.ASSESSMENT_NOT_FOUND));
    }

    public String writeValue(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Failed to serialize json", ex);
        }
    }

    public Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException ex) {
            return Collections.emptyMap();
        }
    }

    public List<String> readStringList(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException ex) {
            return Collections.emptyList();
        }
    }

    public <T> List<T> readList(String json, TypeReference<List<T>> typeReference) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, typeReference);
        } catch (JsonProcessingException ex) {
            return Collections.emptyList();
        }
    }
}
