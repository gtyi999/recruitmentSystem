package com.recruitment.system.salaryband.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum SalaryBandErrorCode implements ErrorCode {
    TENANT_REQUIRED("SB_400_001", "Tenant header X-Tenant-Id is required"),
    JOB_NOT_FOUND("SB_404_001", "Job not found"),
    CANDIDATE_NOT_FOUND("SB_404_002", "Candidate not found"),
    ANALYSIS_NOT_FOUND("SB_404_003", "Salary band analysis not found"),
    REGION_COEFFICIENT_NOT_FOUND("SB_404_004", "Region coefficient not found"),
    INDUSTRY_REFERENCE_NOT_FOUND("SB_404_005", "Industry salary reference not found"),
    EDUCATION_FACTOR_NOT_FOUND("SB_404_006", "Education/experience factor not found"),
    TALENT_PROFILE_VERSION_NOT_FOUND("SB_404_007", "Talent profile version not found"),
    AI_ANALYSIS_FAILED("SB_500_001", "AI salary band analysis failed"),
    INVALID_SALARY_RANGE("SB_400_002", "Invalid salary range"),
    INVALID_ANALYSIS_STATUS("SB_400_003", "Invalid analysis status"),
    PROFILE_JOB_MISMATCH("SB_400_004", "Talent profile version does not match job"),
    ONLY_DRAFT_CAN_CONFIRM("SB_409_001", "Only draft analysis can be confirmed");

    private final String code;
    private final String message;

    SalaryBandErrorCode(String code, String message) {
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
