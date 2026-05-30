package com.recruitment.system.attendance.controller;

import com.recruitment.system.attendance.dto.AttendanceAnalysisRequest;
import com.recruitment.system.attendance.dto.AttendanceClockRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceLeaveRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceOvertimeRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceRecordComputeRequest;
import com.recruitment.system.attendance.dto.AttendanceScheduleSaveRequest;
import com.recruitment.system.attendance.dto.EmployeeSaveRequest;
import com.recruitment.system.attendance.enums.AttendanceAnalysisScopeEnum;
import com.recruitment.system.attendance.service.AttendanceService;
import com.recruitment.system.attendance.vo.AttendanceAnalysisVO;
import com.recruitment.system.attendance.vo.AttendanceAnomalyVO;
import com.recruitment.system.attendance.vo.AttendanceClockRecordVO;
import com.recruitment.system.attendance.vo.AttendanceLeaveRecordVO;
import com.recruitment.system.attendance.vo.AttendanceOvertimeRecordVO;
import com.recruitment.system.attendance.vo.AttendanceRecordVO;
import com.recruitment.system.attendance.vo.AttendanceScheduleVO;
import com.recruitment.system.attendance.vo.AttendanceStatsVO;
import com.recruitment.system.attendance.vo.EmployeeVO;
import com.recruitment.system.common.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/ai/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/employees")
    public ApiResponse<EmployeeVO> createEmployee(@Valid @RequestBody EmployeeSaveRequest request) {
        return ApiResponse.success(attendanceService.createEmployee(request));
    }

    @PutMapping("/employees/{employeeId}")
    public ApiResponse<EmployeeVO> updateEmployee(@PathVariable Long employeeId,
                                                  @Valid @RequestBody EmployeeSaveRequest request) {
        return ApiResponse.success(attendanceService.updateEmployee(employeeId, request));
    }

    @GetMapping("/employees")
    public ApiResponse<List<EmployeeVO>> listEmployees() {
        return ApiResponse.success(attendanceService.listEmployees());
    }

    @DeleteMapping("/employees/{employeeId}")
    public ApiResponse<Void> deleteEmployee(@PathVariable Long employeeId) {
        attendanceService.deleteEmployee(employeeId);
        return ApiResponse.success(null);
    }

    @PostMapping("/schedules")
    public ApiResponse<AttendanceScheduleVO> createSchedule(@Valid @RequestBody AttendanceScheduleSaveRequest request) {
        return ApiResponse.success(attendanceService.createSchedule(request));
    }

    @PutMapping("/schedules/{scheduleId}")
    public ApiResponse<AttendanceScheduleVO> updateSchedule(@PathVariable Long scheduleId,
                                                            @Valid @RequestBody AttendanceScheduleSaveRequest request) {
        return ApiResponse.success(attendanceService.updateSchedule(scheduleId, request));
    }

    @GetMapping("/schedules")
    public ApiResponse<List<AttendanceScheduleVO>> listSchedules(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        @RequestParam(required = false) Long employeeId) {
        return ApiResponse.success(attendanceService.listSchedules(dateFrom, dateTo, employeeId));
    }

    @DeleteMapping("/schedules/{scheduleId}")
    public ApiResponse<Void> deleteSchedule(@PathVariable Long scheduleId) {
        attendanceService.deleteSchedule(scheduleId);
        return ApiResponse.success(null);
    }

    @PostMapping("/clocks")
    public ApiResponse<AttendanceClockRecordVO> createClock(@Valid @RequestBody AttendanceClockRecordSaveRequest request) {
        return ApiResponse.success(attendanceService.createClock(request));
    }

    @PutMapping("/clocks/{clockId}")
    public ApiResponse<AttendanceClockRecordVO> updateClock(@PathVariable Long clockId,
                                                            @Valid @RequestBody AttendanceClockRecordSaveRequest request) {
        return ApiResponse.success(attendanceService.updateClock(clockId, request));
    }

    @GetMapping("/clocks/{clockId}")
    public ApiResponse<AttendanceClockRecordVO> getClock(@PathVariable Long clockId) {
        return ApiResponse.success(attendanceService.getClock(clockId));
    }

    @GetMapping("/clocks")
    public ApiResponse<List<AttendanceClockRecordVO>> listClocks(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        @RequestParam(required = false) Long employeeId) {
        return ApiResponse.success(attendanceService.listClocks(dateFrom, dateTo, employeeId));
    }

    @DeleteMapping("/clocks/{clockId}")
    public ApiResponse<Void> deleteClock(@PathVariable Long clockId) {
        attendanceService.deleteClock(clockId);
        return ApiResponse.success(null);
    }

    @PostMapping("/leaves")
    public ApiResponse<AttendanceLeaveRecordVO> createLeave(@Valid @RequestBody AttendanceLeaveRecordSaveRequest request) {
        return ApiResponse.success(attendanceService.createLeave(request));
    }

    @PutMapping("/leaves/{leaveId}")
    public ApiResponse<AttendanceLeaveRecordVO> updateLeave(@PathVariable Long leaveId,
                                                            @Valid @RequestBody AttendanceLeaveRecordSaveRequest request) {
        return ApiResponse.success(attendanceService.updateLeave(leaveId, request));
    }

    @GetMapping("/leaves")
    public ApiResponse<List<AttendanceLeaveRecordVO>> listLeaves(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        @RequestParam(required = false) Long employeeId) {
        return ApiResponse.success(attendanceService.listLeaves(dateFrom, dateTo, employeeId));
    }

    @DeleteMapping("/leaves/{leaveId}")
    public ApiResponse<Void> deleteLeave(@PathVariable Long leaveId) {
        attendanceService.deleteLeave(leaveId);
        return ApiResponse.success(null);
    }

    @PostMapping("/overtimes")
    public ApiResponse<AttendanceOvertimeRecordVO> createOvertime(@Valid @RequestBody AttendanceOvertimeRecordSaveRequest request) {
        return ApiResponse.success(attendanceService.createOvertime(request));
    }

    @PutMapping("/overtimes/{overtimeId}")
    public ApiResponse<AttendanceOvertimeRecordVO> updateOvertime(@PathVariable Long overtimeId,
                                                                  @Valid @RequestBody AttendanceOvertimeRecordSaveRequest request) {
        return ApiResponse.success(attendanceService.updateOvertime(overtimeId, request));
    }

    @GetMapping("/overtimes")
    public ApiResponse<List<AttendanceOvertimeRecordVO>> listOvertimes(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        @RequestParam(required = false) Long employeeId) {
        return ApiResponse.success(attendanceService.listOvertimes(dateFrom, dateTo, employeeId));
    }

    @DeleteMapping("/overtimes/{overtimeId}")
    public ApiResponse<Void> deleteOvertime(@PathVariable Long overtimeId) {
        attendanceService.deleteOvertime(overtimeId);
        return ApiResponse.success(null);
    }

    @PostMapping("/records/compute")
    public ApiResponse<List<AttendanceRecordVO>> compute(@Valid @RequestBody AttendanceRecordComputeRequest request) {
        return ApiResponse.success(attendanceService.computeRecords(request));
    }

    @GetMapping("/records")
    public ApiResponse<List<AttendanceRecordVO>> listRecords(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        @RequestParam(required = false) Long employeeId,
        @RequestParam(required = false) AttendanceAnalysisScopeEnum scopeType,
        @RequestParam(required = false) String scopeValue) {
        return ApiResponse.success(attendanceService.listRecords(dateFrom, dateTo, employeeId, scopeType, scopeValue));
    }

    @GetMapping("/stats")
    public ApiResponse<AttendanceStatsVO> stats(
        @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        @RequestParam(required = false) AttendanceAnalysisScopeEnum scopeType,
        @RequestParam(required = false) String scopeValue) {
        return ApiResponse.success(attendanceService.getStats(dateFrom, dateTo, scopeType, scopeValue));
    }

    @GetMapping("/anomalies")
    public ApiResponse<List<AttendanceAnomalyVO>> anomalies(
        @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
        @RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
        @RequestParam(required = false) AttendanceAnalysisScopeEnum scopeType,
        @RequestParam(required = false) String scopeValue) {
        return ApiResponse.success(attendanceService.getAnomalies(dateFrom, dateTo, scopeType, scopeValue));
    }

    @PostMapping("/analysis")
    public ApiResponse<AttendanceAnalysisVO> analyze(@Valid @RequestBody AttendanceAnalysisRequest request) {
        return ApiResponse.success(attendanceService.analyze(request));
    }

    @GetMapping("/analysis")
    public ApiResponse<List<AttendanceAnalysisVO>> listAnalysis(@RequestParam(required = false) AttendanceAnalysisScopeEnum scopeType,
                                                                @RequestParam(required = false) String scopeValue) {
        return ApiResponse.success(attendanceService.listAnalysis(scopeType, scopeValue));
    }

    @GetMapping("/analysis/{analysisId}")
    public ApiResponse<AttendanceAnalysisVO> getAnalysis(@PathVariable Long analysisId) {
        return ApiResponse.success(attendanceService.getAnalysis(analysisId));
    }
}
