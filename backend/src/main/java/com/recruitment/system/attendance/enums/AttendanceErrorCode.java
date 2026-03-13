package com.recruitment.system.attendance.enums;

import com.recruitment.system.common.exception.ErrorCode;

public enum AttendanceErrorCode implements ErrorCode {
    TENANT_REQUIRED("AT_400_001", "Tenant header X-Tenant-Id is required"),
    EMPLOYEE_NOT_FOUND("AT_404_001", "Employee not found"),
    SCHEDULE_NOT_FOUND("AT_404_002", "Attendance schedule not found"),
    CLOCK_RECORD_NOT_FOUND("AT_404_003", "Clock record not found"),
    LEAVE_RECORD_NOT_FOUND("AT_404_004", "Leave record not found"),
    OVERTIME_RECORD_NOT_FOUND("AT_404_005", "Overtime record not found"),
    ATTENDANCE_RECORD_NOT_FOUND("AT_404_006", "Attendance record not found"),
    ANALYSIS_NOT_FOUND("AT_404_007", "Attendance analysis not found"),
    INVALID_REQUEST("AT_400_002", "Invalid request"),
    AI_ANALYSIS_FAILED("AT_500_001", "AI attendance analysis failed");

    private final String code;
    private final String message;

    AttendanceErrorCode(String code, String message) {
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
