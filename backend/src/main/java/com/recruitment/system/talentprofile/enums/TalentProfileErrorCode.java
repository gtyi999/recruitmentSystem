package com.recruitment.system.talentprofile.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum TalentProfileErrorCode implements ErrorCode {
    TALENT_PROFILE_NOT_FOUND("TP_404_001", "Talent profile not found"),
    TALENT_PROFILE_VERSION_NOT_FOUND("TP_404_002", "Talent profile version not found"),
    TALENT_PROFILE_JOB_NOT_FOUND("TP_404_003", "Job not found for talent profile"),
    TALENT_PROFILE_TENANT_MISSING("TP_400_001", "Tenant header X-Tenant-Id is required"),
    TALENT_PROFILE_GENERATE_FAILED("TP_500_001", "AI talent profile generation failed"),
    TALENT_PROFILE_INVALID_CONTENT("TP_400_002", "Invalid talent profile content"),
    TALENT_PROFILE_ONLY_DRAFT_CAN_CONFIRM("TP_409_001", "Only draft version can be confirmed");

    private final String code;
    private final String message;

    TalentProfileErrorCode(String code, String message) {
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
