package com.recruitment.system.aiconfig.service;

import com.recruitment.system.aiconfig.entity.AiCapabilityConfigEntity;
import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.enums.AiConfigErrorCode;
import com.recruitment.system.aiconfig.repository.AiCapabilityConfigRepository;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;
import com.recruitment.system.common.exception.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AiCapabilityRuntimeServiceImpl implements AiCapabilityRuntimeService {

    private final AiConfigSupportService supportService;
    private final AiCapabilityConfigRepository configRepository;

    public AiCapabilityRuntimeServiceImpl(AiConfigSupportService supportService,
                                          AiCapabilityConfigRepository configRepository) {
        this.supportService = supportService;
        this.configRepository = configRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public AiCapabilityRuntimeConfig getRequiredConfig(AiCapabilityCodeEnum capabilityCode) {
        Long tenantId = supportService.requiredTenantId();
        AiCapabilityConfigEntity config = configRepository.findByTenantIdAndCapabilityCodeAndDeletedFalse(tenantId, capabilityCode)
            .or(() -> configRepository.findByTenantIdAndCapabilityCodeAndDeletedFalse(0L, capabilityCode))
            .orElseThrow(() -> new BusinessException(AiConfigErrorCode.CONFIG_NOT_FOUND.code(),
                "AI config not found for capability: " + capabilityCode.name()));

        supportService.validateEnabled(config);

        return AiCapabilityRuntimeConfig.builder()
            .capabilityCode(config.getCapabilityCode())
            .capabilityName(config.getCapabilityName())
            .modelName(config.getModelName())
            .temperature(config.getTemperature())
            .maxTokens(config.getMaxTokens())
            .maxRetries(config.getMaxRetries())
            .systemPrompt(config.getSystemPrompt())
            .userPromptTemplate(config.getUserPromptTemplate())
            .promptVersion(String.valueOf(config.getVersionNo()))
            .enabled(config.getEnabled())
            .build();
    }
}

