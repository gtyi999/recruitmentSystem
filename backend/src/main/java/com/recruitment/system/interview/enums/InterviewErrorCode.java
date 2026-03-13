package com.recruitment.system.interview.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum InterviewErrorCode implements ErrorCode {
    TENANT_REQUIRED("IV_400_001", "Tenant header X-Tenant-Id is required"),
    PLAN_NOT_FOUND("IV_404_001", "Interview plan not found"),
    QUESTION_NOT_FOUND("IV_404_002", "Interview question not found"),
    RECORD_NOT_FOUND("IV_404_003", "Interview record not found"),
    EVALUATION_NOT_FOUND("IV_404_004", "Interview evaluation not found"),
    JOB_NOT_FOUND("IV_404_005", "Job not found"),
    CANDIDATE_NOT_FOUND("IV_404_006", "Candidate not found"),
    TALENT_PROFILE_VERSION_NOT_FOUND("IV_404_007", "Talent profile version not found"),
    RESUME_PARSE_RESULT_NOT_FOUND("IV_404_008", "Resume parse result not found"),
    INVALID_STATUS_TRANSITION("IV_409_001", "Invalid interview status transition"),
    INVALID_REQUEST("IV_400_002", "Invalid request"),
    AI_QUESTION_GENERATION_FAILED("IV_500_001", "AI question generation failed"),
    AI_EVALUATION_FAILED("IV_500_002", "AI answer evaluation failed");

    private final String code;
    private final String message;

    InterviewErrorCode(String code, String message) {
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
