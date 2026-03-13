package com.recruitment.system.exam.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum ExamErrorCode implements ErrorCode {
    TENANT_REQUIRED("EX_400_001", "Tenant header X-Tenant-Id is required"),
    PAPER_NOT_FOUND("EX_404_001", "Exam paper not found"),
    QUESTION_NOT_FOUND("EX_404_002", "Exam question not found"),
    ANSWER_SHEET_NOT_FOUND("EX_404_003", "Exam answer sheet not found"),
    SCORE_RESULT_NOT_FOUND("EX_404_004", "Exam score result not found"),
    JOB_NOT_FOUND("EX_404_005", "Job not found"),
    CANDIDATE_NOT_FOUND("EX_404_006", "Candidate not found"),
    TALENT_PROFILE_VERSION_NOT_FOUND("EX_404_007", "Talent profile version not found"),
    INVALID_REQUEST("EX_400_002", "Invalid request"),
    INVALID_SHEET_STATUS("EX_409_001", "Invalid answer sheet status"),
    AI_PAPER_GENERATE_FAILED("EX_500_001", "AI exam paper generation failed"),
    AI_SUBJECTIVE_EVALUATE_FAILED("EX_500_002", "AI subjective evaluation failed");

    private final String code;
    private final String message;

    ExamErrorCode(String code, String message) {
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
