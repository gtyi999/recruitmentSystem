package com.recruitment.system.job.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum JobErrorCode implements ErrorCode {
    JOB_NOT_FOUND("JOB_404_001", "Job not found"),
    JOB_CODE_DUPLICATED("JOB_409_001", "Job code already exists"),
    JOB_INVALID_STATUS_TRANSITION("JOB_409_002", "Invalid job status transition"),
    JOB_INVALID_SALARY_RANGE("JOB_400_002", "Invalid salary range"),
    JOB_INVALID_EXPERIENCE_RANGE("JOB_400_003", "Invalid experience range"),
    JOB_TENANT_MISSING("JOB_400_004", "Tenant header X-Tenant-Id is required");

    private final String code;
    private final String message;

    JobErrorCode(String code, String message) {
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
