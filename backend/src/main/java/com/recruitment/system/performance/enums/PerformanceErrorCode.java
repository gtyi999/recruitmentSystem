package com.recruitment.system.performance.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum PerformanceErrorCode implements ErrorCode {
    TENANT_REQUIRED("PF_400_001", "Tenant header X-Tenant-Id is required"),
    TEMPLATE_NOT_FOUND("PF_404_001", "Performance template not found"),
    ASSESSMENT_NOT_FOUND("PF_404_002", "Performance assessment not found"),
    KPI_RECORD_NOT_FOUND("PF_404_003", "KPI/OKR record not found"),
    ATTENDANCE_LINK_NOT_FOUND("PF_404_004", "Attendance link not found"),
    SUPERVISOR_REVIEW_NOT_FOUND("PF_404_005", "Supervisor review not found"),
    INVALID_REQUEST("PF_400_002", "Invalid request"),
    AI_SUMMARY_FAILED("PF_500_001", "AI performance summary failed");

    private final String code;
    private final String message;

    PerformanceErrorCode(String code, String message) {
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
