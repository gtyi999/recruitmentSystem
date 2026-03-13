package com.recruitment.system.talentprofile.service;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class TalentProfilePromptService {

    private final AiCapabilityRuntimeService runtimeService;

    public TalentProfilePromptService(AiCapabilityRuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    public String systemPrompt() {
        return getConfig().getSystemPrompt();
    }

    public String userPrompt(Map<String, String> variables) {
        return runtimeService.renderUserPrompt(AiCapabilityCodeEnum.TALENT_PROFILE, variables);
    }

    public String templateKey() {
        return AiCapabilityCodeEnum.TALENT_PROFILE.name();
    }

    public String templateVersion() {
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
        return runtimeService.getRequiredConfig(AiCapabilityCodeEnum.TALENT_PROFILE);
    }
}
