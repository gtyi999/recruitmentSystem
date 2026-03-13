package com.recruitment.system.exam.service;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class ExamPromptService {

    private final AiCapabilityRuntimeService runtimeService;

    public ExamPromptService(AiCapabilityRuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    public String renderPaperSystemPrompt() {
        return paperConfig().getSystemPrompt();
    }

    public String renderPaperUserPrompt(Map<String, String> vars) {
        return runtimeService.renderUserPrompt(AiCapabilityCodeEnum.EXAM_PAPER, vars);
    }

    public String renderSubjectiveSystemPrompt() {
        return subjectiveConfig().getSystemPrompt();
    }

    public String renderSubjectiveUserPrompt(Map<String, String> vars) {
        return runtimeService.renderUserPrompt(AiCapabilityCodeEnum.EXAM_SUBJECTIVE_EVALUATION, vars);
    }

    public String paperDefaultModel() {
        return paperConfig().getModelName();
    }

    public Double paperDefaultTemperature() {
        BigDecimal value = paperConfig().getTemperature();
        return value == null ? 0.2D : value.doubleValue();
    }

    public Integer paperDefaultMaxTokens() {
        return paperConfig().getMaxTokens();
    }

    public String subjectiveDefaultModel() {
        return subjectiveConfig().getModelName();
    }

    public Double subjectiveDefaultTemperature() {
        BigDecimal value = subjectiveConfig().getTemperature();
        return value == null ? 0.2D : value.doubleValue();
    }

    public Integer subjectiveDefaultMaxTokens() {
        return subjectiveConfig().getMaxTokens();
    }

    private AiCapabilityRuntimeConfig paperConfig() {
        return runtimeService.getRequiredConfig(AiCapabilityCodeEnum.EXAM_PAPER);
    }

    private AiCapabilityRuntimeConfig subjectiveConfig() {
        return runtimeService.getRequiredConfig(AiCapabilityCodeEnum.EXAM_SUBJECTIVE_EVALUATION);
    }
}

