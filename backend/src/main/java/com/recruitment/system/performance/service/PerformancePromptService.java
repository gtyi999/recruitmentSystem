package com.recruitment.system.performance.service;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class PerformancePromptService {

    private final AiCapabilityRuntimeService runtimeService;

    public PerformancePromptService(AiCapabilityRuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    public String renderSystemPrompt() {
        return getConfig().getSystemPrompt();
    }

    public String renderUserPrompt(Map<String, String> vars) {
        return runtimeService.renderUserPrompt(AiCapabilityCodeEnum.PERFORMANCE_ANALYSIS, vars);
    }

    public String promptTemplateKey() {
        return AiCapabilityCodeEnum.PERFORMANCE_ANALYSIS.name();
    }

    public String promptTemplateVersion() {
        return getConfig().getPromptVersion();
    }

    public String defaultModel() {
        return getConfig().getModelName();
    }

    public Double defaultTemperature() {
        BigDecimal value = getConfig().getTemperature();
        return value == null ? 0.2D : value.doubleValue();
    }

    public Integer defaultMaxTokens() {
        return getConfig().getMaxTokens();
    }

    private AiCapabilityRuntimeConfig getConfig() {
        return runtimeService.getRequiredConfig(AiCapabilityCodeEnum.PERFORMANCE_ANALYSIS);
    }
}

