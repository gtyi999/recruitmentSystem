package com.recruitment.system.attendance.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruitment.system.attendance.entity.AttendanceAnalysisEntity;
import com.recruitment.system.attendance.entity.AttendanceClockRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceLeaveRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceOvertimeRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceScheduleEntity;
import com.recruitment.system.attendance.entity.EmployeeEntity;
import com.recruitment.system.attendance.enums.AttendanceErrorCode;
import com.recruitment.system.attendance.repository.AttendanceAnalysisRepository;
import com.recruitment.system.attendance.repository.AttendanceClockRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceLeaveRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceOvertimeRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceScheduleRepository;
import com.recruitment.system.attendance.repository.EmployeeRepository;
import com.recruitment.system.common.context.TenantContextHolder;
import com.recruitment.system.common.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceSupportService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceScheduleRepository scheduleRepository;
    private final AttendanceClockRecordRepository clockRepository;
    private final AttendanceLeaveRecordRepository leaveRepository;
    private final AttendanceOvertimeRecordRepository overtimeRepository;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceAnalysisRepository analysisRepository;
    private final ObjectMapper objectMapper;

    public AttendanceSupportService(EmployeeRepository employeeRepository,
                                    AttendanceScheduleRepository scheduleRepository,
                                    AttendanceClockRecordRepository clockRepository,
                                    AttendanceLeaveRecordRepository leaveRepository,
                                    AttendanceOvertimeRecordRepository overtimeRepository,
                                    AttendanceRecordRepository recordRepository,
                                    AttendanceAnalysisRepository analysisRepository,
                                    ObjectMapper objectMapper) {
        this.employeeRepository = employeeRepository;
        this.scheduleRepository = scheduleRepository;
        this.clockRepository = clockRepository;
        this.leaveRepository = leaveRepository;
        this.overtimeRepository = overtimeRepository;
        this.recordRepository = recordRepository;
        this.analysisRepository = analysisRepository;
        this.objectMapper = objectMapper;
    }

    public Long requiredTenantId() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            throw new BusinessException(AttendanceErrorCode.TENANT_REQUIRED);
        }
        return tenantId;
    }

    public EmployeeEntity getEmployeeOrThrow(Long tenantId, Long employeeId) {
        return employeeRepository.findByIdAndTenantIdAndDeletedFalse(employeeId, tenantId)
            .orElseThrow(() -> new BusinessException(AttendanceErrorCode.EMPLOYEE_NOT_FOUND));
    }

    public AttendanceScheduleEntity getScheduleOrThrow(Long tenantId, Long scheduleId) {
        return scheduleRepository.findByIdAndTenantIdAndDeletedFalse(scheduleId, tenantId)
            .orElseThrow(() -> new BusinessException(AttendanceErrorCode.SCHEDULE_NOT_FOUND));
    }

    public AttendanceClockRecordEntity getClockOrThrow(Long tenantId, Long clockId) {
        return clockRepository.findByIdAndTenantIdAndDeletedFalse(clockId, tenantId)
            .orElseThrow(() -> new BusinessException(AttendanceErrorCode.CLOCK_RECORD_NOT_FOUND));
    }

    public AttendanceLeaveRecordEntity getLeaveOrThrow(Long tenantId, Long leaveId) {
        return leaveRepository.findByIdAndTenantIdAndDeletedFalse(leaveId, tenantId)
            .orElseThrow(() -> new BusinessException(AttendanceErrorCode.LEAVE_RECORD_NOT_FOUND));
    }

    public AttendanceOvertimeRecordEntity getOvertimeOrThrow(Long tenantId, Long overtimeId) {
        return overtimeRepository.findByIdAndTenantIdAndDeletedFalse(overtimeId, tenantId)
            .orElseThrow(() -> new BusinessException(AttendanceErrorCode.OVERTIME_RECORD_NOT_FOUND));
    }

    public AttendanceRecordEntity getRecordOrThrow(Long tenantId, Long recordId) {
        return recordRepository.findByIdAndTenantIdAndDeletedFalse(recordId, tenantId)
            .orElseThrow(() -> new BusinessException(AttendanceErrorCode.ATTENDANCE_RECORD_NOT_FOUND));
    }

    public AttendanceAnalysisEntity getAnalysisOrThrow(Long tenantId, Long analysisId) {
        return analysisRepository.findByIdAndTenantIdAndDeletedFalse(analysisId, tenantId)
            .orElseThrow(() -> new BusinessException(AttendanceErrorCode.ANALYSIS_NOT_FOUND));
    }

    public String writeValue(Object data) {
        try {
            return objectMapper.writeValueAsString(data);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Failed to serialize json", ex);
        }
    }

    public List<String> readList(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException ex) {
            return Collections.emptyList();
        }
    }

    public Map<String, Object> readMap(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException ex) {
            return Collections.emptyMap();
        }
    }
}
