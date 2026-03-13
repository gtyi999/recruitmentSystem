package com.recruitment.system.aiconfig.service;

import com.recruitment.system.aiconfig.enums.AiCapabilityCodeEnum;
import com.recruitment.system.aiconfig.vo.AiCapabilityRuntimeConfig;

import java.util.Map;

public interface AiCapabilityRuntimeService {

    AiCapabilityRuntimeConfig getRequiredConfig(AiCapabilityCodeEnum capabilityCode);

    default String renderUserPrompt(AiCapabilityCodeEnum capabilityCode, Map<String, String> vars) {
        String output = getRequiredConfig(capabilityCode).getUserPromptTemplate();
        for (Map.Entry<String, String> entry : vars.entrySet()) {
            output = output.replace("${" + entry.getKey() + "}", entry.getValue() == null ? "" : entry.getValue());
        }
        return output;
    }
}

