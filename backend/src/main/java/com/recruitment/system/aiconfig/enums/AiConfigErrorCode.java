package com.recruitment.system.aiconfig.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum AiConfigErrorCode implements ErrorCode {
    TENANT_REQUIRED("AIC_400_001", "Tenant header X-Tenant-Id is required"),
    CONFIG_NOT_FOUND("AIC_404_001", "AI capability config not found"),
    VERSION_NOT_FOUND("AIC_404_002", "AI capability config version not found"),
    CAPABILITY_DISABLED("AIC_400_002", "AI capability is disabled"),
    INVALID_REQUEST("AIC_400_003", "Invalid request");

    private final String code;
    private final String message;

    AiConfigErrorCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }
}

