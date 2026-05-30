package com.recruitment.system.attendance.service;

import com.recruitment.system.attendance.adapter.AiAttendanceAnalysisAdapter;
import com.recruitment.system.attendance.adapter.AiAttendanceAnalysisCommand;
import com.recruitment.system.attendance.adapter.AiAttendanceAnalysisResult;
import com.recruitment.system.attendance.dto.AttendanceAnalysisRequest;
import com.recruitment.system.attendance.dto.AttendanceClockRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceLeaveRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceOvertimeRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceRecordComputeRequest;
import com.recruitment.system.attendance.dto.AttendanceScheduleSaveRequest;
import com.recruitment.system.attendance.dto.EmployeeSaveRequest;
import com.recruitment.system.attendance.entity.AttendanceAnalysisEntity;
import com.recruitment.system.attendance.entity.AttendanceClockRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceLeaveRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceOvertimeRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceRecordEntity;
import com.recruitment.system.attendance.entity.AttendanceScheduleEntity;
import com.recruitment.system.attendance.entity.EmployeeEntity;
import com.recruitment.system.attendance.enums.AttendanceAnalysisScopeEnum;
import com.recruitment.system.attendance.enums.AttendanceAnalysisStatusEnum;
import com.recruitment.system.attendance.enums.AttendanceApprovalStatusEnum;
import com.recruitment.system.attendance.enums.AttendanceClockTypeEnum;
import com.recruitment.system.attendance.enums.AttendanceErrorCode;
import com.recruitment.system.attendance.enums.AttendanceStatusEnum;
import com.recruitment.system.attendance.repository.AttendanceAnalysisRepository;
import com.recruitment.system.attendance.repository.AttendanceClockRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceLeaveRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceOvertimeRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceRecordRepository;
import com.recruitment.system.attendance.repository.AttendanceScheduleRepository;
import com.recruitment.system.attendance.repository.EmployeeRepository;
import com.recruitment.system.attendance.vo.AttendanceAnalysisVO;
import com.recruitment.system.attendance.vo.AttendanceAnomalyVO;
import com.recruitment.system.attendance.vo.AttendanceClockRecordVO;
import com.recruitment.system.attendance.vo.AttendanceLeaveRecordVO;
import com.recruitment.system.attendance.vo.AttendanceOvertimeRecordVO;
import com.recruitment.system.attendance.vo.AttendanceRecordVO;
import com.recruitment.system.attendance.vo.AttendanceScheduleVO;
import com.recruitment.system.attendance.vo.AttendanceStatsVO;
import com.recruitment.system.attendance.vo.AttendanceTopEmployeeVO;
import com.recruitment.system.attendance.vo.EmployeeVO;
import com.recruitment.system.common.exception.BusinessException;
import com.recruitment.system.log.service.AuditLogService;
import com.recruitment.system.log.service.OperationLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private static final String BIZ_TYPE = "AI_ATTENDANCE";

    private final AttendanceSupportService supportService;
    private final AttendancePromptService promptService;
    private final AttendanceRuleEngineService ruleEngineService;
    private final AiAttendanceAnalysisAdapter aiAnalysisAdapter;
    private final EmployeeRepository employeeRepository;
    private final AttendanceScheduleRepository scheduleRepository;
    private final AttendanceClockRecordRepository clockRepository;
    private final AttendanceLeaveRecordRepository leaveRepository;
    private final AttendanceOvertimeRecordRepository overtimeRepository;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceAnalysisRepository analysisRepository;
    private final AuditLogService auditLogService;
    private final OperationLogService operationLogService;

    public AttendanceServiceImpl(AttendanceSupportService supportService,
                                 AttendancePromptService promptService,
                                 AttendanceRuleEngineService ruleEngineService,
                                 AiAttendanceAnalysisAdapter aiAnalysisAdapter,
                                 EmployeeRepository employeeRepository,
                                 AttendanceScheduleRepository scheduleRepository,
                                 AttendanceClockRecordRepository clockRepository,
                                 AttendanceLeaveRecordRepository leaveRepository,
                                 AttendanceOvertimeRecordRepository overtimeRepository,
                                 AttendanceRecordRepository recordRepository,
                                 AttendanceAnalysisRepository analysisRepository,
                                 AuditLogService auditLogService,
                                 OperationLogService operationLogService) {
        this.supportService = supportService;
        this.promptService = promptService;
        this.ruleEngineService = ruleEngineService;
        this.aiAnalysisAdapter = aiAnalysisAdapter;
        this.employeeRepository = employeeRepository;
        this.scheduleRepository = scheduleRepository;
        this.clockRepository = clockRepository;
        this.leaveRepository = leaveRepository;
        this.overtimeRepository = overtimeRepository;
        this.recordRepository = recordRepository;
        this.analysisRepository = analysisRepository;
        this.auditLogService = auditLogService;
        this.operationLogService = operationLogService;
    }

    @Override
    @Transactional
    public EmployeeVO createEmployee(EmployeeSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        employeeRepository.findByTenantIdAndEmployeeNoAndDeletedFalse(tenantId, request.getEmployeeNo())
            .ifPresent(item -> {
                throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), "Employee no already exists");
            });

        EmployeeEntity entity = new EmployeeEntity();
        applyEmployee(entity, request);
        EmployeeEntity saved = employeeRepository.save(entity);
        return toEmployeeVO(saved);
    }

    @Override
    @Transactional
    public EmployeeVO updateEmployee(Long employeeId, EmployeeSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity entity = supportService.getEmployeeOrThrow(tenantId, employeeId);

        employeeRepository.findByTenantIdAndEmployeeNoAndDeletedFalse(tenantId, request.getEmployeeNo())
            .ifPresent(item -> {
                if (!item.getId().equals(employeeId)) {
                    throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), "Employee no already exists");
                }
            });

        applyEmployee(entity, request);
        return toEmployeeVO(employeeRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeVO> listEmployees() {
        Long tenantId = supportService.requiredTenantId();
        return employeeRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId).stream().map(this::toEmployeeVO).toList();
    }

    @Override
    @Transactional
    public void deleteEmployee(Long employeeId) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity entity = supportService.getEmployeeOrThrow(tenantId, employeeId);
        entity.setDeleted(Boolean.TRUE);
        employeeRepository.save(entity);
    }

    @Override
    @Transactional
    public AttendanceScheduleVO createSchedule(AttendanceScheduleSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());
        validateDateTimeRange(request.getShiftStartTime(), request.getShiftEndTime(), "Shift end time must be after start time");

        scheduleRepository.findByTenantIdAndEmployeeIdAndWorkDateAndDeletedFalse(tenantId, request.getEmployeeId(), request.getWorkDate())
            .ifPresent(item -> {
                throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), "Schedule already exists on work date");
            });

        AttendanceScheduleEntity entity = new AttendanceScheduleEntity();
        applySchedule(entity, request);
        AttendanceScheduleEntity saved = scheduleRepository.save(entity);
        return toScheduleVO(saved, Map.of(request.getEmployeeId(), supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId())));
    }

    @Override
    @Transactional
    public AttendanceScheduleVO updateSchedule(Long scheduleId, AttendanceScheduleSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());
        validateDateTimeRange(request.getShiftStartTime(), request.getShiftEndTime(), "Shift end time must be after start time");

        AttendanceScheduleEntity entity = supportService.getScheduleOrThrow(tenantId, scheduleId);
        scheduleRepository.findByTenantIdAndEmployeeIdAndWorkDateAndDeletedFalse(tenantId, request.getEmployeeId(), request.getWorkDate())
            .ifPresent(item -> {
                if (!item.getId().equals(scheduleId)) {
                    throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), "Schedule already exists on work date");
                }
            });

        applySchedule(entity, request);
        AttendanceScheduleEntity saved = scheduleRepository.save(entity);
        return toScheduleVO(saved, Map.of(request.getEmployeeId(), supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceScheduleVO> listSchedules(LocalDate dateFrom, LocalDate dateTo, Long employeeId) {
        Long tenantId = supportService.requiredTenantId();
        LocalDate from = dateFrom == null ? LocalDate.now().minusDays(30) : dateFrom;
        LocalDate to = dateTo == null ? LocalDate.now() : dateTo;
        validateDateRange(from, to);

        List<AttendanceScheduleEntity> entities;
        if (employeeId != null) {
            supportService.getEmployeeOrThrow(tenantId, employeeId);
            entities = scheduleRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
                tenantId, List.of(employeeId), from, to);
        } else {
            entities = scheduleRepository.findByTenantIdAndWorkDateBetweenAndDeletedFalse(tenantId, from, to);
        }

        Map<Long, EmployeeEntity> employeeMap = loadEmployeeMap(tenantId, entities.stream().map(AttendanceScheduleEntity::getEmployeeId).collect(Collectors.toSet()));
        return entities.stream()
            .sorted(Comparator.comparing(AttendanceScheduleEntity::getWorkDate).reversed())
            .map(item -> toScheduleVO(item, employeeMap))
            .toList();
    }

    @Override
    @Transactional
    public void deleteSchedule(Long scheduleId) {
        Long tenantId = supportService.requiredTenantId();
        AttendanceScheduleEntity entity = supportService.getScheduleOrThrow(tenantId, scheduleId);
        entity.setDeleted(Boolean.TRUE);
        scheduleRepository.save(entity);
    }

    @Override
    @Transactional
    public AttendanceClockRecordVO createClock(AttendanceClockRecordSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity employee = supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());

        AttendanceClockRecordEntity entity = new AttendanceClockRecordEntity();
        applyClock(entity, request);
        AttendanceClockRecordEntity saved = clockRepository.save(entity);
        return toClockVO(saved, Map.of(employee.getId(), employee));
    }

    @Override
    @Transactional
    public AttendanceClockRecordVO updateClock(Long clockId, AttendanceClockRecordSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity employee = supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());
        AttendanceClockRecordEntity entity = supportService.getClockOrThrow(tenantId, clockId);
        applyClock(entity, request);
        AttendanceClockRecordEntity saved = clockRepository.save(entity);
        return toClockVO(saved, Map.of(employee.getId(), employee));
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceClockRecordVO getClock(Long clockId) {
        Long tenantId = supportService.requiredTenantId();
        AttendanceClockRecordEntity entity = supportService.getClockOrThrow(tenantId, clockId);
        Map<Long, EmployeeEntity> employeeMap = loadEmployeeMap(tenantId, List.of(entity.getEmployeeId()));
        return toClockVO(entity, employeeMap);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceClockRecordVO> listClocks(LocalDate dateFrom, LocalDate dateTo, Long employeeId) {
        Long tenantId = supportService.requiredTenantId();
        LocalDate from = dateFrom == null ? LocalDate.now().minusDays(30) : dateFrom;
        LocalDate to = dateTo == null ? LocalDate.now() : dateTo;
        validateDateRange(from, to);

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay().minusNanos(1);

        List<AttendanceClockRecordEntity> entities;
        if (employeeId != null) {
            supportService.getEmployeeOrThrow(tenantId, employeeId);
            entities = clockRepository.findByTenantIdAndEmployeeIdInAndClockTimeBetweenAndDeletedFalse(
                tenantId, List.of(employeeId), start, end);
        } else {
            entities = clockRepository.findByTenantIdAndClockTimeBetweenAndDeletedFalse(tenantId, start, end);
        }

        Map<Long, EmployeeEntity> employeeMap = loadEmployeeMap(tenantId, entities.stream().map(AttendanceClockRecordEntity::getEmployeeId).collect(Collectors.toSet()));
        return entities.stream()
            .sorted(Comparator.comparing(AttendanceClockRecordEntity::getClockTime).reversed())
            .map(item -> toClockVO(item, employeeMap))
            .toList();
    }

    @Override
    @Transactional
    public void deleteClock(Long clockId) {
        Long tenantId = supportService.requiredTenantId();
        AttendanceClockRecordEntity entity = supportService.getClockOrThrow(tenantId, clockId);
        entity.setDeleted(Boolean.TRUE);
        clockRepository.save(entity);
    }

    @Override
    @Transactional
    public AttendanceLeaveRecordVO createLeave(AttendanceLeaveRecordSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity employee = supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());
        validateDateTimeRange(request.getStartTime(), request.getEndTime(), "Leave end time must be after start time");

        AttendanceLeaveRecordEntity entity = new AttendanceLeaveRecordEntity();
        applyLeave(entity, request);
        AttendanceLeaveRecordEntity saved = leaveRepository.save(entity);
        return toLeaveVO(saved, Map.of(employee.getId(), employee));
    }

    @Override
    @Transactional
    public AttendanceLeaveRecordVO updateLeave(Long leaveId, AttendanceLeaveRecordSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity employee = supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());
        validateDateTimeRange(request.getStartTime(), request.getEndTime(), "Leave end time must be after start time");

        AttendanceLeaveRecordEntity entity = supportService.getLeaveOrThrow(tenantId, leaveId);
        applyLeave(entity, request);
        AttendanceLeaveRecordEntity saved = leaveRepository.save(entity);
        return toLeaveVO(saved, Map.of(employee.getId(), employee));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceLeaveRecordVO> listLeaves(LocalDate dateFrom, LocalDate dateTo, Long employeeId) {
        Long tenantId = supportService.requiredTenantId();
        LocalDate from = dateFrom == null ? LocalDate.now().minusDays(30) : dateFrom;
        LocalDate to = dateTo == null ? LocalDate.now() : dateTo;
        validateDateRange(from, to);

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay().minusNanos(1);

        List<AttendanceLeaveRecordEntity> entities = leaveRepository.findByTenantIdAndDeletedFalseOrderByStartTimeDesc(tenantId)
            .stream()
            .filter(item -> employeeId == null || Objects.equals(item.getEmployeeId(), employeeId))
            .filter(item -> isOverlap(item.getStartTime(), item.getEndTime(), start, end))
            .toList();

        Map<Long, EmployeeEntity> employeeMap = loadEmployeeMap(tenantId, entities.stream().map(AttendanceLeaveRecordEntity::getEmployeeId).collect(Collectors.toSet()));
        return entities.stream().map(item -> toLeaveVO(item, employeeMap)).toList();
    }

    @Override
    @Transactional
    public void deleteLeave(Long leaveId) {
        Long tenantId = supportService.requiredTenantId();
        AttendanceLeaveRecordEntity entity = supportService.getLeaveOrThrow(tenantId, leaveId);
        entity.setDeleted(Boolean.TRUE);
        leaveRepository.save(entity);
    }

    @Override
    @Transactional
    public AttendanceOvertimeRecordVO createOvertime(AttendanceOvertimeRecordSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity employee = supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());
        validateDateTimeRange(request.getStartTime(), request.getEndTime(), "Overtime end time must be after start time");

        AttendanceOvertimeRecordEntity entity = new AttendanceOvertimeRecordEntity();
        applyOvertime(entity, request);
        AttendanceOvertimeRecordEntity saved = overtimeRepository.save(entity);
        return toOvertimeVO(saved, Map.of(employee.getId(), employee));
    }

    @Override
    @Transactional
    public AttendanceOvertimeRecordVO updateOvertime(Long overtimeId, AttendanceOvertimeRecordSaveRequest request) {
        Long tenantId = supportService.requiredTenantId();
        EmployeeEntity employee = supportService.getEmployeeOrThrow(tenantId, request.getEmployeeId());
        validateDateTimeRange(request.getStartTime(), request.getEndTime(), "Overtime end time must be after start time");

        AttendanceOvertimeRecordEntity entity = supportService.getOvertimeOrThrow(tenantId, overtimeId);
        applyOvertime(entity, request);
        AttendanceOvertimeRecordEntity saved = overtimeRepository.save(entity);
        return toOvertimeVO(saved, Map.of(employee.getId(), employee));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceOvertimeRecordVO> listOvertimes(LocalDate dateFrom, LocalDate dateTo, Long employeeId) {
        Long tenantId = supportService.requiredTenantId();
        LocalDate from = dateFrom == null ? LocalDate.now().minusDays(30) : dateFrom;
        LocalDate to = dateTo == null ? LocalDate.now() : dateTo;
        validateDateRange(from, to);

        LocalDateTime start = from.atStartOfDay();
        LocalDateTime end = to.plusDays(1).atStartOfDay().minusNanos(1);

        List<AttendanceOvertimeRecordEntity> entities = overtimeRepository.findByTenantIdAndDeletedFalseOrderByStartTimeDesc(tenantId)
            .stream()
            .filter(item -> employeeId == null || Objects.equals(item.getEmployeeId(), employeeId))
            .filter(item -> isOverlap(item.getStartTime(), item.getEndTime(), start, end))
            .toList();

        Map<Long, EmployeeEntity> employeeMap = loadEmployeeMap(tenantId, entities.stream().map(AttendanceOvertimeRecordEntity::getEmployeeId).collect(Collectors.toSet()));
        return entities.stream().map(item -> toOvertimeVO(item, employeeMap)).toList();
    }

    @Override
    @Transactional
    public void deleteOvertime(Long overtimeId) {
        Long tenantId = supportService.requiredTenantId();
        AttendanceOvertimeRecordEntity entity = supportService.getOvertimeOrThrow(tenantId, overtimeId);
        entity.setDeleted(Boolean.TRUE);
        overtimeRepository.save(entity);
    }

    @Override
    @Transactional
    public List<AttendanceRecordVO> computeRecords(AttendanceRecordComputeRequest request) {
        Long tenantId = supportService.requiredTenantId();
        validateDateRange(request.getDateFrom(), request.getDateTo());

        Map<Long, EmployeeEntity> scopeEmployeeMap = resolveScopeEmployeeMap(tenantId, request.getScopeType(), request.getScopeValue());
        if (scopeEmployeeMap.isEmpty()) {
            return List.of();
        }

        Set<Long> employeeIds = scopeEmployeeMap.keySet();
        LocalDate dateFrom = request.getDateFrom();
        LocalDate dateTo = request.getDateTo();
        LocalDateTime start = dateFrom.atStartOfDay();
        LocalDateTime end = dateTo.plusDays(1).atStartOfDay().minusNanos(1);

        List<AttendanceScheduleEntity> schedules = scheduleRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            tenantId, employeeIds, dateFrom, dateTo);
        List<AttendanceClockRecordEntity> clocks = clockRepository.findByTenantIdAndEmployeeIdInAndClockTimeBetweenAndDeletedFalse(
            tenantId, employeeIds, start, end);
        List<AttendanceLeaveRecordEntity> leaves = leaveRepository
            .findByTenantIdAndEmployeeIdInAndApprovalStatusAndEndTimeGreaterThanEqualAndStartTimeLessThanEqualAndDeletedFalse(
                tenantId, employeeIds, AttendanceApprovalStatusEnum.APPROVED, start, end);
        List<AttendanceOvertimeRecordEntity> overtimes = overtimeRepository
            .findByTenantIdAndEmployeeIdInAndApprovalStatusAndEndTimeGreaterThanEqualAndStartTimeLessThanEqualAndDeletedFalse(
                tenantId, employeeIds, AttendanceApprovalStatusEnum.APPROVED, start, end);
        List<AttendanceRecordEntity> existingRecords = recordRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            tenantId, employeeIds, dateFrom, dateTo);

        Map<String, AttendanceScheduleEntity> scheduleMap = schedules.stream()
            .collect(Collectors.toMap(item -> key(item.getEmployeeId(), item.getWorkDate()), item -> item, (a, b) -> b));
        Map<String, List<AttendanceClockRecordEntity>> clockMap = new HashMap<>();
        for (AttendanceClockRecordEntity clock : clocks) {
            String dayKey = key(clock.getEmployeeId(), clock.getClockTime().toLocalDate());
            clockMap.computeIfAbsent(dayKey, ignored -> new ArrayList<>()).add(clock);
        }

        Map<Long, List<AttendanceLeaveRecordEntity>> leaveMap = leaves.stream()
            .collect(Collectors.groupingBy(AttendanceLeaveRecordEntity::getEmployeeId));
        Map<Long, List<AttendanceOvertimeRecordEntity>> overtimeMap = overtimes.stream()
            .collect(Collectors.groupingBy(AttendanceOvertimeRecordEntity::getEmployeeId));
        Map<String, AttendanceRecordEntity> existingMap = existingRecords.stream()
            .collect(Collectors.toMap(item -> key(item.getEmployeeId(), item.getWorkDate()), item -> item, (a, b) -> b));

        Map<Long, Set<LocalDate>> employeeDateMap = new HashMap<>();
        for (Long employeeId : employeeIds) {
            employeeDateMap.put(employeeId, new HashSet<>());
        }
        schedules.forEach(item -> employeeDateMap.computeIfAbsent(item.getEmployeeId(), ignored -> new HashSet<>()).add(item.getWorkDate()));
        clocks.forEach(item -> employeeDateMap.computeIfAbsent(item.getEmployeeId(), ignored -> new HashSet<>()).add(item.getClockTime().toLocalDate()));
        leaves.forEach(item -> appendRangeDate(employeeDateMap.computeIfAbsent(item.getEmployeeId(), ignored -> new HashSet<>()),
            item.getStartTime().toLocalDate(), item.getEndTime().toLocalDate(), dateFrom, dateTo));
        overtimes.forEach(item -> appendRangeDate(employeeDateMap.computeIfAbsent(item.getEmployeeId(), ignored -> new HashSet<>()),
            item.getStartTime().toLocalDate(), item.getEndTime().toLocalDate(), dateFrom, dateTo));

        List<AttendanceRecordEntity> upserts = new ArrayList<>();
        for (Long employeeId : employeeIds) {
            List<LocalDate> dates = employeeDateMap.getOrDefault(employeeId, Set.of()).stream().sorted().toList();
            for (LocalDate date : dates) {
                String dayKey = key(employeeId, date);
                AttendanceScheduleEntity schedule = scheduleMap.get(dayKey);
                List<AttendanceClockRecordEntity> dayClocks = clockMap.getOrDefault(dayKey, List.of());

                LocalDateTime firstIn = dayClocks.stream()
                    .filter(item -> item.getClockType() == AttendanceClockTypeEnum.IN)
                    .map(AttendanceClockRecordEntity::getClockTime)
                    .min(LocalDateTime::compareTo)
                    .orElse(null);
                LocalDateTime lastOut = dayClocks.stream()
                    .filter(item -> item.getClockType() == AttendanceClockTypeEnum.OUT)
                    .map(AttendanceClockRecordEntity::getClockTime)
                    .max(LocalDateTime::compareTo)
                    .orElse(null);

                LocalDateTime dayStart = date.atStartOfDay();
                LocalDateTime dayEnd = date.plusDays(1).atStartOfDay().minusNanos(1);
                BigDecimal leaveHours = overlapHours(leaveMap.get(employeeId), dayStart, dayEnd);
                BigDecimal overtimeHours = overlapHours(overtimeMap.get(employeeId), dayStart, dayEnd);
                BigDecimal scheduleHours = scheduleWorkHours(schedule);
                boolean leaveCoverShift = schedule != null
                    && scheduleHours.compareTo(BigDecimal.ZERO) > 0
                    && leaveHours.compareTo(scheduleHours.subtract(new BigDecimal("0.01"))) >= 0;

                AttendanceRuleEngineService.AttendanceRuleResult result = ruleEngineService.evaluate(
                    AttendanceRuleEngineService.AttendanceRuleInput.builder()
                        .hasSchedule(schedule != null)
                        .scheduledStartTime(schedule == null ? null : schedule.getShiftStartTime())
                        .scheduledEndTime(schedule == null ? null : schedule.getShiftEndTime())
                        .actualFirstInTime(firstIn)
                        .actualLastOutTime(lastOut)
                        .restMinutes(schedule == null ? 0 : schedule.getRestMinutes())
                        .graceLateMinutes(schedule == null ? 0 : schedule.getGraceLateMinutes())
                        .graceEarlyLeaveMinutes(schedule == null ? 0 : schedule.getGraceEarlyLeaveMinutes())
                        .leaveHours(leaveHours)
                        .overtimeHours(overtimeHours)
                        .leaveCoverShift(leaveCoverShift)
                        .baseTags(List.of())
                        .build()
                );

                AttendanceRecordEntity entity = existingMap.getOrDefault(dayKey, new AttendanceRecordEntity());
                entity.setEmployeeId(employeeId);
                entity.setWorkDate(date);
                entity.setScheduledStartTime(schedule == null ? null : schedule.getShiftStartTime());
                entity.setScheduledEndTime(schedule == null ? null : schedule.getShiftEndTime());
                entity.setActualFirstInTime(firstIn);
                entity.setActualLastOutTime(lastOut);
                entity.setAttendanceStatus(result.getAttendanceStatus());
                entity.setLateMinutes(result.getLateMinutes());
                entity.setEarlyLeaveMinutes(result.getEarlyLeaveMinutes());
                entity.setWorkHours(scale(result.getWorkHours()));
                entity.setLeaveHours(scale(result.getLeaveHours()));
                entity.setOvertimeHours(scale(result.getOvertimeHours()));
                entity.setAnomalyTags(supportService.writeValue(result.getAnomalyTags()));
                upserts.add(entity);
            }
        }

        if (!upserts.isEmpty()) {
            recordRepository.saveAll(upserts);
        }

        operationLogService.record("COMPUTE_RECORDS", BIZ_TYPE,
            dateFrom + "_" + dateTo, "SUCCESS", "Compute attendance records");
        return listRecords(dateFrom, dateTo, null, request.getScopeType(), request.getScopeValue());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceRecordVO> listRecords(LocalDate dateFrom,
                                                LocalDate dateTo,
                                                Long employeeId,
                                                AttendanceAnalysisScopeEnum scopeType,
                                                String scopeValue) {
        Long tenantId = supportService.requiredTenantId();
        LocalDate from = dateFrom == null ? LocalDate.now().minusDays(30) : dateFrom;
        LocalDate to = dateTo == null ? LocalDate.now() : dateTo;
        validateDateRange(from, to);

        Map<Long, EmployeeEntity> scopeEmployeeMap = resolveScopeEmployeeMap(tenantId, scopeType, scopeValue);
        if (employeeId != null) {
            EmployeeEntity employee = supportService.getEmployeeOrThrow(tenantId, employeeId);
            if (!scopeEmployeeMap.isEmpty() && !scopeEmployeeMap.containsKey(employeeId)) {
                return List.of();
            }
            scopeEmployeeMap = Map.of(employeeId, employee);
        }

        if (scopeEmployeeMap.isEmpty()) {
            return List.of();
        }
        Map<Long, EmployeeEntity> finalScopeEmployeeMap = scopeEmployeeMap;
        List<AttendanceRecordEntity> records = recordRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            tenantId, finalScopeEmployeeMap.keySet(), from, to);
        return records.stream()
            .sorted(Comparator.comparing(AttendanceRecordEntity::getWorkDate).reversed()
                .thenComparing(AttendanceRecordEntity::getEmployeeId))
            .map(item -> toRecordVO(item, finalScopeEmployeeMap))
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceStatsVO getStats(LocalDate dateFrom,
                                      LocalDate dateTo,
                                      AttendanceAnalysisScopeEnum scopeType,
                                      String scopeValue) {
        Long tenantId = supportService.requiredTenantId();
        validateDateRange(dateFrom, dateTo);

        Map<Long, EmployeeEntity> employeeMap = resolveScopeEmployeeMap(tenantId, scopeType, scopeValue);
        List<AttendanceRecordEntity> records = employeeMap.isEmpty()
            ? List.of()
            : recordRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            tenantId, employeeMap.keySet(), dateFrom, dateTo);

        return buildStats(scopeType, scopeValue, dateFrom, dateTo, employeeMap, records);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceAnomalyVO> getAnomalies(LocalDate dateFrom,
                                                  LocalDate dateTo,
                                                  AttendanceAnalysisScopeEnum scopeType,
                                                  String scopeValue) {
        Long tenantId = supportService.requiredTenantId();
        validateDateRange(dateFrom, dateTo);

        Map<Long, EmployeeEntity> employeeMap = resolveScopeEmployeeMap(tenantId, scopeType, scopeValue);
        if (employeeMap.isEmpty()) {
            return List.of();
        }

        List<AttendanceRecordEntity> records = recordRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            tenantId, employeeMap.keySet(), dateFrom, dateTo);
        return records.stream()
            .filter(this::isAnomalyRecord)
            .sorted(Comparator.comparing(AttendanceRecordEntity::getWorkDate).reversed())
            .map(item -> toAnomalyVO(item, employeeMap))
            .toList();
    }

    @Override
    @Transactional
    public AttendanceAnalysisVO analyze(AttendanceAnalysisRequest request) {
        Long tenantId = supportService.requiredTenantId();
        validateDateRange(request.getDateFrom(), request.getDateTo());

        Map<Long, EmployeeEntity> employeeMap = resolveScopeEmployeeMap(tenantId, request.getScopeType(), request.getScopeValue());
        List<AttendanceRecordEntity> records = employeeMap.isEmpty()
            ? List.of()
            : recordRepository.findByTenantIdAndEmployeeIdInAndWorkDateBetweenAndDeletedFalse(
            tenantId, employeeMap.keySet(), request.getDateFrom(), request.getDateTo());
        AttendanceStatsVO stats = buildStats(request.getScopeType(),
            request.getScopeValue(), request.getDateFrom(), request.getDateTo(), employeeMap, records);
        List<AttendanceAnomalyVO> anomalies = records.stream()
            .filter(this::isAnomalyRecord)
            .map(item -> toAnomalyVO(item, employeeMap))
            .toList();
        Map<String, Object> summaryMap = buildRuleSummary(request, stats, anomalies);
        String ruleSummaryJson = supportService.writeValue(summaryMap);

        AttendanceAnalysisEntity entity = new AttendanceAnalysisEntity();
        entity.setAnalysisScope(request.getScopeType());
        entity.setScopeValue(request.getScopeValue());
        entity.setDateFrom(request.getDateFrom());
        entity.setDateTo(request.getDateTo());
        entity.setRuleSummaryJson(ruleSummaryJson);
        entity.setModel(isBlank(request.getModel()) ? promptService.defaultModel() : request.getModel());
        entity.setTemperature(BigDecimal.valueOf(request.getTemperature() == null
            ? promptService.defaultTemperature() : request.getTemperature()));
        entity.setMaxTokens(request.getMaxTokens() == null ? promptService.defaultMaxTokens() : request.getMaxTokens());
        entity.setPromptTemplateKey(promptService.promptTemplateKey());
        entity.setPromptTemplateVersion(promptService.promptTemplateVersion());

        String dateRangeText = request.getDateFrom() + " ~ " + request.getDateTo();
        String systemPrompt = promptService.renderSystemPrompt();
        String userPrompt = promptService.renderUserPrompt(Map.of(
            "scope", request.getScopeType().name(),
            "scopeValue", request.getScopeValue(),
            "dateRange", dateRangeText,
            "ruleSummaryJson", ruleSummaryJson,
            "customInstruction", request.getCustomInstruction() == null ? "" : request.getCustomInstruction()
        ));

        try {
            AiAttendanceAnalysisResult aiResult = aiAnalysisAdapter.analyze(AiAttendanceAnalysisCommand.builder()
                .model(entity.getModel())
                .temperature(entity.getTemperature().doubleValue())
                .maxTokens(entity.getMaxTokens())
                .scope(request.getScopeType().name())
                .scopeValue(request.getScopeValue())
                .dateRange(dateRangeText)
                .ruleSummaryJson(ruleSummaryJson)
                .customInstruction(request.getCustomInstruction())
                .systemPrompt(systemPrompt)
                .userPrompt(userPrompt)
                .build());

            entity.setLateFrequencyAnalysis(aiResult.getLateFrequencyAnalysis());
            entity.setAbsenceAnomalyAnalysis(aiResult.getAbsenceAnomalyAnalysis());
            entity.setLeavePatternAnalysis(aiResult.getLeavePatternAnalysis());
            entity.setOvertimeAnomalyAnalysis(aiResult.getOvertimeAnomalyAnalysis());
            entity.setTeamTrendAnalysis(aiResult.getTeamTrendAnalysis());
            entity.setManagementSuggestion(aiResult.getManagementSuggestion());
            entity.setAiRequestPayload(aiResult.getRequestPayload());
            entity.setAiResponsePayload(aiResult.getResponsePayload());
            entity.setAnalysisStatus(AttendanceAnalysisStatusEnum.SUCCESS);
            entity.setAnalyzedAt(LocalDateTime.now());

            AttendanceAnalysisEntity saved = analysisRepository.save(entity);
            auditLogService.record(BIZ_TYPE, String.valueOf(saved.getId()), "AI_ANALYZE",
                "Generate attendance AI analysis", null, ruleSummaryJson);
            operationLogService.record("AI_ANALYZE", BIZ_TYPE, String.valueOf(saved.getId()), "SUCCESS", "Generate attendance AI analysis");
            return toAnalysisVO(saved);
        } catch (Exception ex) {
            entity.setAnalysisStatus(AttendanceAnalysisStatusEnum.FAILED);
            entity.setErrorCode(AttendanceErrorCode.AI_ANALYSIS_FAILED.code());
            entity.setErrorMessage(ex.getMessage());
            entity.setAnalyzedAt(LocalDateTime.now());
            analysisRepository.save(entity);
            throw new BusinessException(AttendanceErrorCode.AI_ANALYSIS_FAILED.code(), ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceAnalysisVO> listAnalysis(AttendanceAnalysisScopeEnum scopeType, String scopeValue) {
        Long tenantId = supportService.requiredTenantId();
        return analysisRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId).stream()
            .filter(item -> scopeType == null || item.getAnalysisScope() == scopeType)
            .filter(item -> isBlank(scopeValue) || scopeValue.equals(item.getScopeValue()))
            .map(this::toAnalysisVO)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceAnalysisVO getAnalysis(Long analysisId) {
        Long tenantId = supportService.requiredTenantId();
        return toAnalysisVO(supportService.getAnalysisOrThrow(tenantId, analysisId));
    }

    private void applyEmployee(EmployeeEntity entity, EmployeeSaveRequest request) {
        entity.setEmployeeNo(request.getEmployeeNo().trim());
        entity.setEmployeeName(request.getEmployeeName().trim());
        entity.setDepartmentName(request.getDepartmentName().trim());
        entity.setTeamName(isBlank(request.getTeamName()) ? null : request.getTeamName().trim());
        entity.setManagerUserId(isBlank(request.getManagerUserId()) ? null : request.getManagerUserId().trim());
        entity.setEmploymentStatus(request.getEmploymentStatus());
    }

    private void applySchedule(AttendanceScheduleEntity entity, AttendanceScheduleSaveRequest request) {
        entity.setEmployeeId(request.getEmployeeId());
        entity.setWorkDate(request.getWorkDate());
        entity.setShiftName(isBlank(request.getShiftName()) ? null : request.getShiftName().trim());
        entity.setShiftStartTime(request.getShiftStartTime());
        entity.setShiftEndTime(request.getShiftEndTime());
        entity.setRestMinutes(request.getRestMinutes() == null ? 0 : request.getRestMinutes());
        entity.setGraceLateMinutes(request.getGraceLateMinutes() == null ? 10 : request.getGraceLateMinutes());
        entity.setGraceEarlyLeaveMinutes(request.getGraceEarlyLeaveMinutes() == null ? 10 : request.getGraceEarlyLeaveMinutes());
    }

    private void applyClock(AttendanceClockRecordEntity entity, AttendanceClockRecordSaveRequest request) {
        entity.setEmployeeId(request.getEmployeeId());
        entity.setClockTime(request.getClockTime());
        entity.setClockType(request.getClockType());
        entity.setClockSource(request.getClockSource());
        entity.setDeviceId(isBlank(request.getDeviceId()) ? null : request.getDeviceId().trim());
    }

    private void applyLeave(AttendanceLeaveRecordEntity entity, AttendanceLeaveRecordSaveRequest request) {
        entity.setEmployeeId(request.getEmployeeId());
        entity.setLeaveType(request.getLeaveType());
        entity.setStartTime(request.getStartTime());
        entity.setEndTime(request.getEndTime());
        entity.setDurationHours(scale(request.getDurationHours() == null
            ? durationHours(request.getStartTime(), request.getEndTime())
            : request.getDurationHours()));
        entity.setApprovalStatus(request.getApprovalStatus());
        entity.setReason(isBlank(request.getReason()) ? null : request.getReason().trim());
    }

    private void applyOvertime(AttendanceOvertimeRecordEntity entity, AttendanceOvertimeRecordSaveRequest request) {
        entity.setEmployeeId(request.getEmployeeId());
        entity.setStartTime(request.getStartTime());
        entity.setEndTime(request.getEndTime());
        entity.setDurationHours(scale(request.getDurationHours() == null
            ? durationHours(request.getStartTime(), request.getEndTime())
            : request.getDurationHours()));
        entity.setApprovalStatus(request.getApprovalStatus());
        entity.setReason(isBlank(request.getReason()) ? null : request.getReason().trim());
    }

    private Map<Long, EmployeeEntity> resolveScopeEmployeeMap(Long tenantId,
                                                              AttendanceAnalysisScopeEnum scopeType,
                                                              String scopeValue) {
        List<EmployeeEntity> employees = employeeRepository.findByTenantIdAndDeletedFalseOrderByCreatedAtDesc(tenantId);
        if (scopeType == null) {
            return employees.stream().collect(Collectors.toMap(EmployeeEntity::getId, item -> item));
        }
        if (isBlank(scopeValue)) {
            throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), "scopeValue is required when scopeType is provided");
        }
        return employees.stream()
            .filter(item -> scopeType == AttendanceAnalysisScopeEnum.TEAM
                ? scopeValue.equals(item.getTeamName())
                : scopeValue.equals(item.getDepartmentName()))
            .collect(Collectors.toMap(EmployeeEntity::getId, item -> item));
    }

    private AttendanceStatsVO buildStats(AttendanceAnalysisScopeEnum scopeType,
                                         String scopeValue,
                                         LocalDate dateFrom,
                                         LocalDate dateTo,
                                         Map<Long, EmployeeEntity> employeeMap,
                                         List<AttendanceRecordEntity> records) {
        int total = records.size();
        int normalCount = 0;
        int lateCount = 0;
        int earlyCount = 0;
        int absentCount = 0;
        int leaveCount = 0;
        int totalLateMinutes = 0;
        BigDecimal totalLeaveHours = BigDecimal.ZERO;
        BigDecimal totalOvertimeHours = BigDecimal.ZERO;

        Map<Long, EmployeeMetric> metricMap = new HashMap<>();
        for (AttendanceRecordEntity record : records) {
            EmployeeMetric metric = metricMap.computeIfAbsent(record.getEmployeeId(), ignored -> new EmployeeMetric());
            metric.lateCount += record.getLateMinutes() == null ? 0 : (record.getLateMinutes() > 0 ? 1 : 0);
            metric.absentCount += record.getAttendanceStatus() == AttendanceStatusEnum.ABSENT ? 1 : 0;
            metric.overtimeHours = metric.overtimeHours.add(valueOrZero(record.getOvertimeHours()));

            AttendanceStatusEnum status = record.getAttendanceStatus();
            if (status == AttendanceStatusEnum.NORMAL) {
                normalCount++;
            } else if (status == AttendanceStatusEnum.LATE) {
                lateCount++;
            } else if (status == AttendanceStatusEnum.EARLY_LEAVE) {
                earlyCount++;
            } else if (status == AttendanceStatusEnum.ABSENT) {
                absentCount++;
            } else if (status == AttendanceStatusEnum.LEAVE) {
                leaveCount++;
            }
            totalLateMinutes += record.getLateMinutes() == null ? 0 : record.getLateMinutes();
            totalLeaveHours = totalLeaveHours.add(valueOrZero(record.getLeaveHours()));
            totalOvertimeHours = totalOvertimeHours.add(valueOrZero(record.getOvertimeHours()));
        }

        AttendanceStatsVO vo = new AttendanceStatsVO();
        vo.setScopeType(scopeType == null ? "ALL" : scopeType.name());
        vo.setScopeValue(isBlank(scopeValue) ? "ALL" : scopeValue);
        vo.setDateFrom(dateFrom);
        vo.setDateTo(dateTo);
        vo.setEmployeeCount(employeeMap.size());
        vo.setWorkDayCount(total);
        vo.setNormalCount(normalCount);
        vo.setLateCount(lateCount);
        vo.setEarlyLeaveCount(earlyCount);
        vo.setAbsentCount(absentCount);
        vo.setLeaveCount(leaveCount);
        vo.setTotalLateMinutes(totalLateMinutes);
        vo.setTotalLeaveHours(scale(totalLeaveHours));
        vo.setTotalOvertimeHours(scale(totalOvertimeHours));
        vo.setLateRate(total == 0 ? BigDecimal.ZERO : new BigDecimal(lateCount).divide(new BigDecimal(total), 4, RoundingMode.HALF_UP));
        vo.setAbsenceRate(total == 0 ? BigDecimal.ZERO : new BigDecimal(absentCount).divide(new BigDecimal(total), 4, RoundingMode.HALF_UP));

        vo.setLateTopEmployees(buildTopEmployees(metricMap, employeeMap, Comparator
            .comparingInt((Map.Entry<Long, EmployeeMetric> entry) -> entry.getValue().lateCount)
            .reversed(), entry -> entry.getValue().lateCount, null));
        vo.setAbsentTopEmployees(buildTopEmployees(metricMap, employeeMap, Comparator
            .comparingInt((Map.Entry<Long, EmployeeMetric> entry) -> entry.getValue().absentCount)
            .reversed(), entry -> entry.getValue().absentCount, null));
        vo.setOvertimeTopEmployees(buildTopEmployees(metricMap, employeeMap, Comparator
            .comparing((Map.Entry<Long, EmployeeMetric> entry) -> entry.getValue().overtimeHours)
            .reversed(), null, entry -> scale(entry.getValue().overtimeHours)));
        return vo;
    }

    private List<AttendanceTopEmployeeVO> buildTopEmployees(Map<Long, EmployeeMetric> metricMap,
                                                            Map<Long, EmployeeEntity> employeeMap,
                                                            Comparator<Map.Entry<Long, EmployeeMetric>> comparator,
                                                            java.util.function.Function<Map.Entry<Long, EmployeeMetric>, Integer> countFn,
                                                            java.util.function.Function<Map.Entry<Long, EmployeeMetric>, BigDecimal> hourFn) {
        return metricMap.entrySet().stream()
            .sorted(comparator.thenComparing(Map.Entry::getKey))
            .limit(5)
            .map(entry -> {
                EmployeeEntity employee = employeeMap.get(entry.getKey());
                AttendanceTopEmployeeVO item = new AttendanceTopEmployeeVO();
                item.setEmployeeId(entry.getKey());
                item.setEmployeeName(employee == null ? "" : employee.getEmployeeName());
                item.setDepartmentName(employee == null ? "" : employee.getDepartmentName());
                item.setTeamName(employee == null ? "" : employee.getTeamName());
                item.setCount(countFn == null ? 0 : countFn.apply(entry));
                item.setHours(hourFn == null ? BigDecimal.ZERO : hourFn.apply(entry));
                return item;
            })
            .toList();
    }

    private Map<String, Object> buildRuleSummary(AttendanceAnalysisRequest request,
                                                 AttendanceStatsVO stats,
                                                 List<AttendanceAnomalyVO> anomalies) {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("scopeType", request.getScopeType().name());
        summary.put("scopeValue", request.getScopeValue());
        summary.put("dateFrom", request.getDateFrom().toString());
        summary.put("dateTo", request.getDateTo().toString());
        summary.put("employeeCount", stats.getEmployeeCount());
        summary.put("workDayCount", stats.getWorkDayCount());
        summary.put("lateCount", stats.getLateCount());
        summary.put("absentCount", stats.getAbsentCount());
        summary.put("leaveCount", stats.getLeaveCount());
        summary.put("earlyLeaveCount", stats.getEarlyLeaveCount());
        summary.put("totalLateMinutes", stats.getTotalLateMinutes());
        summary.put("totalLeaveHours", stats.getTotalLeaveHours());
        summary.put("totalOvertimeHours", stats.getTotalOvertimeHours());
        summary.put("lateRate", stats.getLateRate());
        summary.put("absenceRate", stats.getAbsenceRate());
        summary.put("lateTopEmployees", stats.getLateTopEmployees());
        summary.put("absentTopEmployees", stats.getAbsentTopEmployees());
        summary.put("overtimeTopEmployees", stats.getOvertimeTopEmployees());

        Map<String, Integer> anomalyTagCounter = new HashMap<>();
        for (AttendanceAnomalyVO anomaly : anomalies) {
            if (anomaly.getAnomalyTags() == null) {
                continue;
            }
            for (String tag : anomaly.getAnomalyTags()) {
                anomalyTagCounter.put(tag, anomalyTagCounter.getOrDefault(tag, 0) + 1);
            }
        }
        summary.put("anomalyCountByTag", anomalyTagCounter);
        summary.put("anomalySampleCount", anomalies.size());
        summary.put("anomalySamples", anomalies.stream().limit(20).toList());
        return summary;
    }

    private boolean isAnomalyRecord(AttendanceRecordEntity record) {
        List<String> tags = supportService.readList(record.getAnomalyTags());
        return !tags.isEmpty()
            || record.getAttendanceStatus() == AttendanceStatusEnum.ABSENT
            || record.getAttendanceStatus() == AttendanceStatusEnum.LATE
            || record.getAttendanceStatus() == AttendanceStatusEnum.EARLY_LEAVE;
    }

    private BigDecimal overlapHours(List<? extends Object> records, LocalDateTime start, LocalDateTime end) {
        if (records == null || records.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Object record : records) {
            LocalDateTime recordStart;
            LocalDateTime recordEnd;
            if (record instanceof AttendanceLeaveRecordEntity leave) {
                recordStart = leave.getStartTime();
                recordEnd = leave.getEndTime();
            } else if (record instanceof AttendanceOvertimeRecordEntity overtime) {
                recordStart = overtime.getStartTime();
                recordEnd = overtime.getEndTime();
            } else {
                continue;
            }
            if (!isOverlap(recordStart, recordEnd, start, end)) {
                continue;
            }
            LocalDateTime overlapStart = recordStart.isAfter(start) ? recordStart : start;
            LocalDateTime overlapEnd = recordEnd.isBefore(end) ? recordEnd : end;
            long minutes = Math.max(0, Duration.between(overlapStart, overlapEnd).toMinutes());
            total = total.add(BigDecimal.valueOf(minutes).divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP));
        }
        return scale(total);
    }

    private BigDecimal scheduleWorkHours(AttendanceScheduleEntity schedule) {
        if (schedule == null || schedule.getShiftStartTime() == null || schedule.getShiftEndTime() == null
            || !schedule.getShiftEndTime().isAfter(schedule.getShiftStartTime())) {
            return BigDecimal.ZERO;
        }
        long minutes = Duration.between(schedule.getShiftStartTime(), schedule.getShiftEndTime()).toMinutes()
            - (schedule.getRestMinutes() == null ? 0 : schedule.getRestMinutes());
        return BigDecimal.valueOf(Math.max(0, minutes)).divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP);
    }

    private void appendRangeDate(Set<LocalDate> bucket,
                                 LocalDate sourceStart,
                                 LocalDate sourceEnd,
                                 LocalDate rangeStart,
                                 LocalDate rangeEnd) {
        LocalDate start = sourceStart.isBefore(rangeStart) ? rangeStart : sourceStart;
        LocalDate end = sourceEnd.isAfter(rangeEnd) ? rangeEnd : sourceEnd;
        if (end.isBefore(start)) {
            return;
        }
        LocalDate cursor = start;
        while (!cursor.isAfter(end)) {
            bucket.add(cursor);
            cursor = cursor.plusDays(1);
        }
    }

    private Map<Long, EmployeeEntity> loadEmployeeMap(Long tenantId, Collection<Long> employeeIds) {
        if (employeeIds == null || employeeIds.isEmpty()) {
            return Map.of();
        }
        return employeeRepository.findByTenantIdAndIdInAndDeletedFalse(tenantId, employeeIds)
            .stream().collect(Collectors.toMap(EmployeeEntity::getId, item -> item));
    }

    private String key(Long employeeId, LocalDate date) {
        return employeeId + "_" + date;
    }

    private boolean isOverlap(LocalDateTime startA, LocalDateTime endA, LocalDateTime startB, LocalDateTime endB) {
        return (startA.isBefore(endB) || startA.isEqual(endB)) && (endA.isAfter(startB) || endA.isEqual(startB));
    }

    private void validateDateRange(LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom == null || dateTo == null) {
            throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), "dateFrom and dateTo are required");
        }
        if (dateTo.isBefore(dateFrom)) {
            throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), "dateTo cannot be earlier than dateFrom");
        }
    }

    private void validateDateTimeRange(LocalDateTime startTime, LocalDateTime endTime, String message) {
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new BusinessException(AttendanceErrorCode.INVALID_REQUEST.code(), message);
        }
    }

    private BigDecimal durationHours(LocalDateTime start, LocalDateTime end) {
        long minutes = Math.max(0, Duration.between(start, end).toMinutes());
        return BigDecimal.valueOf(minutes).divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP);
    }

    private BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal scale(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private EmployeeVO toEmployeeVO(EmployeeEntity entity) {
        EmployeeVO vo = new EmployeeVO();
        vo.setId(entity.getId());
        vo.setEmployeeNo(entity.getEmployeeNo());
        vo.setEmployeeName(entity.getEmployeeName());
        vo.setDepartmentName(entity.getDepartmentName());
        vo.setTeamName(entity.getTeamName());
        vo.setManagerUserId(entity.getManagerUserId());
        vo.setEmploymentStatus(entity.getEmploymentStatus().name());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private AttendanceScheduleVO toScheduleVO(AttendanceScheduleEntity entity, Map<Long, EmployeeEntity> employeeMap) {
        EmployeeEntity employee = employeeMap.get(entity.getEmployeeId());
        AttendanceScheduleVO vo = new AttendanceScheduleVO();
        vo.setId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeId());
        vo.setEmployeeName(employee == null ? "" : employee.getEmployeeName());
        vo.setDepartmentName(employee == null ? "" : employee.getDepartmentName());
        vo.setTeamName(employee == null ? "" : employee.getTeamName());
        vo.setWorkDate(entity.getWorkDate());
        vo.setShiftName(entity.getShiftName());
        vo.setShiftStartTime(entity.getShiftStartTime());
        vo.setShiftEndTime(entity.getShiftEndTime());
        vo.setRestMinutes(entity.getRestMinutes());
        vo.setGraceLateMinutes(entity.getGraceLateMinutes());
        vo.setGraceEarlyLeaveMinutes(entity.getGraceEarlyLeaveMinutes());
        vo.setCreatedAt(entity.getCreatedAt());
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private AttendanceClockRecordVO toClockVO(AttendanceClockRecordEntity entity, Map<Long, EmployeeEntity> employeeMap) {
        EmployeeEntity employee = employeeMap.get(entity.getEmployeeId());
        AttendanceClockRecordVO vo = new AttendanceClockRecordVO();
        vo.setId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeId());
        vo.setEmployeeName(employee == null ? "" : employee.getEmployeeName());
        vo.setDepartmentName(employee == null ? "" : employee.getDepartmentName());
        vo.setTeamName(employee == null ? "" : employee.getTeamName());
        vo.setClockTime(entity.getClockTime());
        vo.setClockType(entity.getClockType().name());
        vo.setClockSource(entity.getClockSource().name());
        vo.setDeviceId(entity.getDeviceId());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private AttendanceLeaveRecordVO toLeaveVO(AttendanceLeaveRecordEntity entity, Map<Long, EmployeeEntity> employeeMap) {
        EmployeeEntity employee = employeeMap.get(entity.getEmployeeId());
        AttendanceLeaveRecordVO vo = new AttendanceLeaveRecordVO();
        vo.setId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeId());
        vo.setEmployeeName(employee == null ? "" : employee.getEmployeeName());
        vo.setDepartmentName(employee == null ? "" : employee.getDepartmentName());
        vo.setTeamName(employee == null ? "" : employee.getTeamName());
        vo.setLeaveType(entity.getLeaveType().name());
        vo.setStartTime(entity.getStartTime());
        vo.setEndTime(entity.getEndTime());
        vo.setDurationHours(entity.getDurationHours());
        vo.setApprovalStatus(entity.getApprovalStatus().name());
        vo.setReason(entity.getReason());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private AttendanceOvertimeRecordVO toOvertimeVO(AttendanceOvertimeRecordEntity entity, Map<Long, EmployeeEntity> employeeMap) {
        EmployeeEntity employee = employeeMap.get(entity.getEmployeeId());
        AttendanceOvertimeRecordVO vo = new AttendanceOvertimeRecordVO();
        vo.setId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeId());
        vo.setEmployeeName(employee == null ? "" : employee.getEmployeeName());
        vo.setDepartmentName(employee == null ? "" : employee.getDepartmentName());
        vo.setTeamName(employee == null ? "" : employee.getTeamName());
        vo.setStartTime(entity.getStartTime());
        vo.setEndTime(entity.getEndTime());
        vo.setDurationHours(entity.getDurationHours());
        vo.setApprovalStatus(entity.getApprovalStatus().name());
        vo.setReason(entity.getReason());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private AttendanceRecordVO toRecordVO(AttendanceRecordEntity entity, Map<Long, EmployeeEntity> employeeMap) {
        EmployeeEntity employee = employeeMap.get(entity.getEmployeeId());
        AttendanceRecordVO vo = new AttendanceRecordVO();
        vo.setId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeId());
        vo.setEmployeeName(employee == null ? "" : employee.getEmployeeName());
        vo.setDepartmentName(employee == null ? "" : employee.getDepartmentName());
        vo.setTeamName(employee == null ? "" : employee.getTeamName());
        vo.setWorkDate(entity.getWorkDate());
        vo.setScheduledStartTime(entity.getScheduledStartTime());
        vo.setScheduledEndTime(entity.getScheduledEndTime());
        vo.setActualFirstInTime(entity.getActualFirstInTime());
        vo.setActualLastOutTime(entity.getActualLastOutTime());
        vo.setAttendanceStatus(entity.getAttendanceStatus().name());
        vo.setLateMinutes(entity.getLateMinutes());
        vo.setEarlyLeaveMinutes(entity.getEarlyLeaveMinutes());
        vo.setWorkHours(entity.getWorkHours());
        vo.setLeaveHours(entity.getLeaveHours());
        vo.setOvertimeHours(entity.getOvertimeHours());
        vo.setAnomalyTags(supportService.readList(entity.getAnomalyTags()));
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    private AttendanceAnomalyVO toAnomalyVO(AttendanceRecordEntity entity, Map<Long, EmployeeEntity> employeeMap) {
        EmployeeEntity employee = employeeMap.get(entity.getEmployeeId());
        AttendanceAnomalyVO vo = new AttendanceAnomalyVO();
        vo.setRecordId(entity.getId());
        vo.setEmployeeId(entity.getEmployeeId());
        vo.setEmployeeName(employee == null ? "" : employee.getEmployeeName());
        vo.setDepartmentName(employee == null ? "" : employee.getDepartmentName());
        vo.setTeamName(employee == null ? "" : employee.getTeamName());
        vo.setWorkDate(entity.getWorkDate());
        vo.setAttendanceStatus(entity.getAttendanceStatus().name());
        vo.setLateMinutes(entity.getLateMinutes());
        vo.setEarlyLeaveMinutes(entity.getEarlyLeaveMinutes());
        vo.setLeaveHours(entity.getLeaveHours());
        vo.setOvertimeHours(entity.getOvertimeHours());
        vo.setAnomalyTags(supportService.readList(entity.getAnomalyTags()));
        return vo;
    }

    private AttendanceAnalysisVO toAnalysisVO(AttendanceAnalysisEntity entity) {
        AttendanceAnalysisVO vo = new AttendanceAnalysisVO();
        vo.setId(entity.getId());
        vo.setAnalysisScope(entity.getAnalysisScope().name());
        vo.setScopeValue(entity.getScopeValue());
        vo.setDateFrom(entity.getDateFrom());
        vo.setDateTo(entity.getDateTo());
        vo.setRuleSummary(supportService.readMap(entity.getRuleSummaryJson()));
        vo.setLateFrequencyAnalysis(entity.getLateFrequencyAnalysis());
        vo.setAbsenceAnomalyAnalysis(entity.getAbsenceAnomalyAnalysis());
        vo.setLeavePatternAnalysis(entity.getLeavePatternAnalysis());
        vo.setOvertimeAnomalyAnalysis(entity.getOvertimeAnomalyAnalysis());
        vo.setTeamTrendAnalysis(entity.getTeamTrendAnalysis());
        vo.setManagementSuggestion(entity.getManagementSuggestion());
        vo.setModel(entity.getModel());
        vo.setAnalysisStatus(entity.getAnalysisStatus().name());
        vo.setErrorCode(entity.getErrorCode());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setAnalyzedAt(entity.getAnalyzedAt());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    private static class EmployeeMetric {
        private int lateCount;
        private int absentCount;
        private BigDecimal overtimeHours = BigDecimal.ZERO;
    }
}
