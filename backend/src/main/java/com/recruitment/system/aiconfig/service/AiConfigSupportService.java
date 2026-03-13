package com.recruitment.system.aiconfig.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.aiconfig.entity.AiCapabilityConfigEntity;
import com.recruitment.system.aiconfig.enums.AiConfigErrorCode;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;

@Service
public class AiConfigSupportService {

    private final ObjectMapper objectMapper;

    public AiConfigSupportService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(AiConfigErrorCode.TENANT_REQUIRED);
        }
        return tenantId;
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

    public void validateEnabled(AiCapabilityConfigEntity config) {
        if (!Boolean.TRUE.equals(config.getEnabled())) {
            throw new BusinessException(AiConfigErrorCode.CAPABILITY_DISABLED.code(),
                "AI capability disabled: " + config.getCapabilityCode().name());
        }
    }
}

