package com.recruitment.system.resumescreening.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum ResumeScreeningErrorCode implements ErrorCode {
    TENANT_REQUIRED("RS_400_001", "Tenant header X-Tenant-Id is required"),
    CANDIDATE_NOT_FOUND("RS_404_001", "Candidate not found"),
    RESUME_ATTACHMENT_NOT_FOUND("RS_404_002", "Resume attachment not found"),
    RESUME_PARSE_RESULT_NOT_FOUND("RS_404_003", "Resume parse result not found"),
    TALENT_PROFILE_NOT_FOUND("RS_404_004", "Confirmed talent profile not found"),
    SCREENING_TASK_NOT_FOUND("RS_404_005", "Screening task not found"),
    SCREENING_RESULT_NOT_FOUND("RS_404_006", "Screening result not found"),
    RESUME_PARSE_FAILED("RS_500_001", "Resume parse failed"),
    SCREENING_EXECUTE_FAILED("RS_500_002", "Resume screening execution failed"),
    INVALID_TASK_STATUS("RS_409_001", "Invalid screening task status"),
    INVALID_RESULT_STATUS("RS_409_002", "Invalid screening result status"),
    INVALID_REQUEST("RS_400_002", "Invalid request");

    private final String code;
    private final String message;

    ResumeScreeningErrorCode(String code, String message) {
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
