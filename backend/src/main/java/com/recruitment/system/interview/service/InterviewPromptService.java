package com.recruitment.system.interview.service;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.service.AiCapabilityRuntimeService;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class InterviewPromptService {

    private final AiCapabilityRuntimeService runtimeService;

    public InterviewPromptService(AiCapabilityRuntimeService runtimeService) {
        this.runtimeService = runtimeService;
    }

    public String renderQuestionSystemPrompt() {
        return questionConfig().getSystemPrompt();
    }

    public String renderQuestionUserPrompt(Map<String, String> vars) {
        return runtimeService.renderUserPrompt(AiCapabilityCodeEnum.INTERVIEW_QUESTION, vars);
    }

    public String questionPromptTemplateKey() {
        return AiCapabilityCodeEnum.INTERVIEW_QUESTION.name();
    }

    public String questionPromptTemplateVersion() {
        return questionConfig().getPromptVersion();
    }

    public String renderEvaluationSystemPrompt() {
        return evaluationConfig().getSystemPrompt();
    }

    public String renderEvaluationUserPrompt(Map<String, String> vars) {
        return runtimeService.renderUserPrompt(AiCapabilityCodeEnum.INTERVIEW_EVALUATION, vars);
    }

    public String evaluationPromptTemplateKey() {
        return AiCapabilityCodeEnum.INTERVIEW_EVALUATION.name();
    }

    public String evaluationPromptTemplateVersion() {
        return evaluationConfig().getPromptVersion();
    }

    public String questionDefaultModel() {
        return questionConfig().getModelName();
    }

    public Double questionDefaultTemperature() {
        BigDecimal value = questionConfig().getTemperature();
        return value == null ? 0.2D : value.doubleValue();
    }

    public Integer questionDefaultMaxTokens() {
        return questionConfig().getMaxTokens();
    }

    public String evaluationDefaultModel() {
        return evaluationConfig().getModelName();
    }

    public Double evaluationDefaultTemperature() {
        BigDecimal value = evaluationConfig().getTemperature();
        return value == null ? 0.2D : value.doubleValue();
    }

    public Integer evaluationDefaultMaxTokens() {
        return evaluationConfig().getMaxTokens();
    }

    private AiCapabilityRuntimeConfig questionConfig() {
        return runtimeService.getRequiredConfig(AiCapabilityCodeEnum.INTERVIEW_QUESTION);
    }

    private AiCapabilityRuntimeConfig evaluationConfig() {
        return runtimeService.getRequiredConfig(AiCapabilityCodeEnum.INTERVIEW_EVALUATION);
    }
}

