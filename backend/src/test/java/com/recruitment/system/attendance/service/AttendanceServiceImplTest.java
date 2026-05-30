package com.recruitment.system.attendance.service;

import com.recruitment.system.attendance.adapter.AiAttendanceAnalysisAdapter;
import com.recruitment.system.attendance.adapter.AiAttendanceAnalysisResult;
import com.recruitment.system.attendance.config.AttendanceAiProperties;
import com.recruitment.system.attendance.dto.AttendanceAnalysisRequest;
import com.recruitment.system.attendance.dto.AttendanceClockRecordSaveRequest;
import com.recruitment.system.attendance.entity.AttendanceAnalysisEntity;
import com.recruitment.system.attendance.entity.AttendanceClockRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceRecordEntity;
import com.recruitment.system.attendance.entity.EmployeeEntity;
import com.recruitment.system.attendance.enums.AttendanceAnalysisScopeEnum;
import com.recruitment.system.attendance.enums.AttendanceAnalysisStatusEnum;
import com.recruitment.system.attendance.enums.AttendanceClockSourceEnum;
import com.recruitment.system.attendance.enums.AttendanceClockTypeEnum;
import com.recruitment.system.attendance.enums.AttendanceErrorCode;
import com.recruitment.system.attendance.enums.AttendanceStatusEnum;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.attendance.repository.AttendanceAnalysisRepository;
import com.recruitment.system.attendance.repository.AttendanceClockRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceLeaveRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceOvertimeRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceScheduleRepository;
import com.recruitment.system.attendance.repository.EmployeeRepository;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AttendanceServiceImplTest {

    @Mock
    private AttendanceSupportService supportService;
    @Mock
    private AttendancePromptService promptService;
    @Mock
    private AttendanceRuleEngineService ruleEngineService;
    @Mock
    private AttendanceAiProperties aiProperties;
    @Mock
    private AiAttendanceAnalysisAdapter aiAnalysisAdapter;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private AttendanceScheduleRepository scheduleRepository;
    @Mock
    private AttendanceClockRecordRepository clockRepository;
    @Mock
    private AttendanceLeaveRecordRepository leaveRepository;
    @Mock
    private AttendanceOvertimeRecordRepository overtimeRepository;
    @Mock
    private AttendanceRecordRepository recordRepository;
    @Mock
    private AttendanceAnalysisRepository analysisRepository;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private OperationLogService operationLogService;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    @Test
    void shouldCreateClockRecord() {
        EmployeeEntity employee = employee(1L, "Alice");
        AttendanceClockRecordSaveRequest request = clockRequest(1L, AttendanceClockTypeEnum.IN);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getEmployeeOrThrow(1001L, 1L)).thenReturn(employee);
        when(clockRepository.save(any(AttendanceClockRecordEntity.class))).thenAnswer(invocation -> {
            AttendanceClockRecordEntity entity = invocation.getArgument(0);
            entity.setId(10L);
            return entity;
        });

        var result = attendanceService.createClock(request);

        Assertions.assertEquals(10L, result.getId());
        Assertions.assertEquals(1L, result.getEmployeeId());
        Assertions.assertEquals("Alice", result.getEmployeeName());
        Assertions.assertEquals("IN", result.getClockType());
        Assertions.assertEquals("APP", result.getClockSource());
        Assertions.assertEquals("web-01", result.getDeviceId());
    }

    @Test
    void shouldUpdateClockRecord() {
        EmployeeEntity employee = employee(1L, "Alice");
        AttendanceClockRecordEntity entity = clockEntity(10L, 1L, AttendanceClockTypeEnum.IN);
        AttendanceClockRecordSaveRequest request = clockRequest(1L, AttendanceClockTypeEnum.OUT);
        request.setDeviceId("device-02");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getEmployeeOrThrow(1001L, 1L)).thenReturn(employee);
        when(supportService.getClockOrThrow(1001L, 10L)).thenReturn(entity);
        when(clockRepository.save(any(AttendanceClockRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = attendanceService.updateClock(10L, request);

        Assertions.assertEquals("OUT", result.getClockType());
        Assertions.assertEquals("device-02", result.getDeviceId());
        verify(clockRepository).save(entity);
    }

    @Test
    void shouldGetClockRecord() {
        EmployeeEntity employee = employee(1L, "Alice");
        AttendanceClockRecordEntity entity = clockEntity(10L, 1L, AttendanceClockTypeEnum.IN);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getClockOrThrow(1001L, 10L)).thenReturn(entity);
        when(employeeRepository.findByTenantIdAndIdInAndDeletedFalse(eq(1001L), any())).thenReturn(List.of(employee));

        var result = attendanceService.getClock(10L);

        Assertions.assertEquals(10L, result.getId());
        Assertions.assertEquals("Alice", result.getEmployeeName());
    }

    @Test
    void shouldListClockRecordsByEmployeeAndDateRange() {
        EmployeeEntity employee = employee(1L, "Alice");
        AttendanceClockRecordEntity entity = clockEntity(10L, 1L, AttendanceClockTypeEnum.IN);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getEmployeeOrThrow(1001L, 1L)).thenReturn(employee);
        when(clockRepository.findByTenantIdAndEmployeeIdInAndClockTimeBetweenAndDeletedFalse(
            eq(1001L), eq(List.of(1L)), any(), any())).thenReturn(List.of(entity));
        when(employeeRepository.findByTenantIdAndIdInAndDeletedFalse(eq(1001L), any())).thenReturn(List.of(employee));

        var result = attendanceService.listClocks(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31), 1L);

        Assertions.assertEquals(1, result.size());
        Assertions.assertEquals(10L, result.get(0).getId());
        verify(clockRepository).findByTenantIdAndEmployeeIdInAndClockTimeBetweenAndDeletedFalse(
            eq(1001L), eq(List.of(1L)), any(), any());
    }

    @Test
    void shouldDeleteClockRecord() {
        AttendanceClockRecordEntity entity = clockEntity(10L, 1L, AttendanceClockTypeEnum.IN);

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(supportService.getClockOrThrow(1001L, 10L)).thenReturn(entity);
        when(clockRepository.save(any(AttendanceClockRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        attendanceService.deleteClock(10L);

        Assertions.assertTrue(entity.getDeleted());
        verify(clockRepository).save(entity);
    }

    @Test
    void shouldAnalyzeSuccess() {
        AttendanceAnalysisRequest request = new AttendanceAnalysisRequest();
        request.setDateFrom(LocalDate.of(2026, 3, 1));
        request.setDateTo(LocalDate.of(2026, 3, 31));
        request.setScopeType(AttendanceAnalysisScopeEnum.DEPARTMENT);
        request.setScopeValue("Engineering");

        EmployeeEntity employee = new EmployeeEntity();
        employee.setId(1L);
        employee.setEmployeeName("Alice");
        employee.setDepartmentName("Engineering");
        employee.setTeamName("Platform");

        AttendanceRecordEntity record = new AttendanceRecordEntity();
        record.setEmployeeId(1L);
        record.setWorkDate(LocalDate.of(2026, 3, 11));
        record.setAttendanceStatus(AttendanceStatusEnum.LATE);
        record.setLateMinutes(20);
        record.setLeaveHours(BigDecimal.ZERO);
        record.setOvertimeHours(new BigDecimal("2.00"));
        record.setAnomalyTags("[\"LATE\"]");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(employeeRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(1001L)).thenReturn(List.of(employee));
        when(recordRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            any(), any(), any(), any())).thenReturn(List.of(record));
        when(supportService.readList("[\"LATE\"]")).thenReturn(List.of("LATE"));
        when(supportService.writeValue(any())).thenReturn("{}");
        when(supportService.readMap("{}")).thenReturn(Map.of());
        when(aiProperties.getDefaultModel()).thenReturn("gpt-4.1-mini");
        when(aiProperties.getDefaultTemperature()).thenReturn(0.2);
        when(aiProperties.getDefaultMaxTokens()).thenReturn(1800);
        when(promptService.promptTemplateKey()).thenReturn("attendance_analysis_v1");
        when(promptService.promptTemplateVersion()).thenReturn("1.0.0");
        when(promptService.renderSystemPrompt()).thenReturn("sys");
        when(promptService.renderUserPrompt(any())).thenReturn("user");
        when(aiAnalysisAdapter.analyze(any())).thenReturn(AiAttendanceAnalysisResult.builder()
            .lateFrequencyAnalysis("late analysis")
            .absenceAnomalyAnalysis("absence analysis")
            .leavePatternAnalysis("leave analysis")
            .overtimeAnomalyAnalysis("overtime analysis")
            .teamTrendAnalysis("trend analysis")
            .managementSuggestion("suggestion")
            .requestPayload("{}")
            .responsePayload("{}")
            .retryCount(0)
            .build());
        when(analysisRepository.save(any(AttendanceAnalysisEntity.class))).thenAnswer(invocation -> {
            AttendanceAnalysisEntity entity = invocation.getArgument(0);
            entity.setId(99L);
            if (entity.getAnalysisStatus() == null) {
                entity.setAnalysisStatus(AttendanceAnalysisStatusEnum.SUCCESS);
            }
            return entity;
        });

        var result = attendanceService.analyze(request);

        Assertions.assertEquals(99L, result.getId());
        Assertions.assertEquals("SUCCESS", result.getAnalysisStatus());
        Assertions.assertEquals("late analysis", result.getLateFrequencyAnalysis());

        ArgumentCaptor<AttendanceAnalysisEntity> captor = ArgumentCaptor.forClass(AttendanceAnalysisEntity.class);
        verify(analysisRepository).save(captor.capture());
        Assertions.assertEquals(AttendanceAnalysisScopeEnum.DEPARTMENT, captor.getValue().getAnalysisScope());
        Assertions.assertEquals("Engineering", captor.getValue().getScopeValue());
    }

    @Test
    void shouldThrowBusinessExceptionWhenAiAnalyzeFails() {
        AttendanceAnalysisRequest request = new AttendanceAnalysisRequest();
        request.setDateFrom(LocalDate.of(2026, 3, 1));
        request.setDateTo(LocalDate.of(2026, 3, 31));
        request.setScopeType(AttendanceAnalysisScopeEnum.DEPARTMENT);
        request.setScopeValue("Engineering");

        EmployeeEntity employee = new EmployeeEntity();
        employee.setId(1L);
        employee.setEmployeeName("Alice");
        employee.setDepartmentName("Engineering");
        employee.setTeamName("Platform");

        AttendanceRecordEntity record = new AttendanceRecordEntity();
        record.setEmployeeId(1L);
        record.setWorkDate(LocalDate.of(2026, 3, 11));
        record.setAttendanceStatus(AttendanceStatusEnum.LATE);
        record.setLateMinutes(20);
        record.setLeaveHours(BigDecimal.ZERO);
        record.setOvertimeHours(new BigDecimal("2.00"));
        record.setAnomalyTags("[\"LATE\"]");

        when(supportService.requiredTenantId()).thenReturn(1001L);
        when(employeeRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(1001L)).thenReturn(List.of(employee));
        when(recordRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            any(), any(), any(), any())).thenReturn(List.of(record));
        when(supportService.readList("[\"LATE\"]")).thenReturn(List.of("LATE"));
        when(supportService.writeValue(any())).thenReturn("{}");
        when(supportService.readMap("{}")).thenReturn(Map.of());
        when(promptService.defaultModel()).thenReturn("gpt-4.1-mini");
        when(promptService.defaultTemperature()).thenReturn(0.2);
        when(promptService.defaultMaxTokens()).thenReturn(1800);
        when(promptService.promptTemplateKey()).thenReturn("attendance_analysis_v1");
        when(promptService.promptTemplateVersion()).thenReturn("1.0.0");
        when(promptService.renderSystemPrompt()).thenReturn("sys");
        when(promptService.renderUserPrompt(any())).thenReturn("user");
        when(aiAnalysisAdapter.analyze(any())).thenThrow(new RuntimeException("ai timeout"));
        when(analysisRepository.save(any(AttendanceAnalysisEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BusinessException ex = Assertions.assertThrows(BusinessException.class, () -> attendanceService.analyze(request));
        Assertions.assertEquals(AttendanceErrorCode.AI_ANALYSIS_FAILED.code(), ex.getCode());

        ArgumentCaptor<AttendanceAnalysisEntity> captor = ArgumentCaptor.forClass(AttendanceAnalysisEntity.class);
        verify(analysisRepository).save(captor.capture());
        Assertions.assertEquals(AttendanceAnalysisStatusEnum.FAILED, captor.getValue().getAnalysisStatus());
        Assertions.assertEquals(AttendanceErrorCode.AI_ANALYSIS_FAILED.code(), captor.getValue().getErrorCode());
    }

    private EmployeeEntity employee(Long employeeId, String employeeName) {
        EmployeeEntity employee = new EmployeeEntity();
        employee.setId(employeeId);
        employee.setEmployeeNo("E" + employeeId);
        employee.setEmployeeName(employeeName);
        employee.setDepartmentName("Engineering");
        employee.setTeamName("Platform");
        return employee;
    }

    private AttendanceClockRecordSaveRequest clockRequest(Long employeeId, AttendanceClockTypeEnum clockType) {
        AttendanceClockRecordSaveRequest request = new AttendanceClockRecordSaveRequest();
        request.setEmployeeId(employeeId);
        request.setClockTime(LocalDateTime.of(2026, 3, 11, 9, 0));
        request.setClockType(clockType);
        request.setClockSource(AttendanceClockSourceEnum.APP);
        request.setDeviceId("web-01");
        return request;
    }

    private AttendanceClockRecordEntity clockEntity(Long clockId, Long employeeId, AttendanceClockTypeEnum clockType) {
        AttendanceClockRecordEntity entity = new AttendanceClockRecordEntity();
        entity.setId(clockId);
        entity.setEmployeeId(employeeId);
        entity.setClockTime(LocalDateTime.of(2026, 3, 11, 9, 0));
        entity.setClockType(clockType);
        entity.setClockSource(AttendanceClockSourceEnum.APP);
        entity.setDeviceId("web-01");
        entity.setDeleted(Boolean.FALSE);
        return entity;
    }
}
