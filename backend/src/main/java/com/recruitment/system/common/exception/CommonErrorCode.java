package com.recruitment.system.common.exception;

public enum CommonErrorCode implements ErrorCode {
    VALIDATION_ERROR("SYS_400_001", "Invalid request parameters"),
    INTERNAL_ERROR("SYS_500_001", "Internal server error");

    private final String code;
    private final String message;

    CommonErrorCode(String code, String message) {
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
