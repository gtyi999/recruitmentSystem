package com.recruitment.system.attendance.service;

import com.recruitment.system.attendance.dto.AttendanceAnalysisRequest;
import com.recruitment.system.attendance.dto.AttendanceClockRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceLeaveRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceOvertimeRecordSaveRequest;
import com.recruitment.system.attendance.dto.AttendanceRecordComputeRequest;
import com.recruitment.system.attendance.dto.AttendanceScheduleSaveRequest;
import com.recruitment.system.attendance.dto.EmployeeSaveRequest;
import com.recruitment.system.attendance.enums.AttendanceAnalysisScopeEnum;
import com.recruitment.system.attendance.vo.AttendanceAnalysisVO;
import com.recruitment.system.attendance.vo.AttendanceAnomalyVO;
import com.recruitment.system.attendance.vo.AttendanceClockRecordVO;
import com.recruitment.system.attendance.vo.AttendanceLeaveRecordVO;
import com.recruitment.system.attendance.vo.AttendanceOvertimeRecordVO;
import com.recruitment.system.attendance.vo.AttendanceRecordVO;
import com.recruitment.system.attendance.vo.AttendanceScheduleVO;
import com.recruitment.system.attendance.vo.AttendanceStatsVO;
import com.recruitment.system.attendance.vo.EmployeeVO;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {

    EmployeeVO createEmployee(EmployeeSaveRequest request);

    EmployeeVO updateEmployee(Long employeeId, EmployeeSaveRequest request);

    List<EmployeeVO> listEmployees();

    void deleteEmployee(Long employeeId);

    AttendanceScheduleVO createSchedule(AttendanceScheduleSaveRequest request);

    AttendanceScheduleVO updateSchedule(Long scheduleId, AttendanceScheduleSaveRequest request);

    List<AttendanceScheduleVO> listSchedules(LocalDate dateFrom, LocalDate dateTo, Long employeeId);

    void deleteSchedule(Long scheduleId);

    AttendanceClockRecordVO createClock(AttendanceClockRecordSaveRequest request);

    AttendanceClockRecordVO updateClock(Long clockId, AttendanceClockRecordSaveRequest request);

    AttendanceClockRecordVO getClock(Long clockId);

    List<AttendanceClockRecordVO> listClocks(LocalDate dateFrom, LocalDate dateTo, Long employeeId);

    void deleteClock(Long clockId);

    AttendanceLeaveRecordVO createLeave(AttendanceLeaveRecordSaveRequest request);

    AttendanceLeaveRecordVO updateLeave(Long leaveId, AttendanceLeaveRecordSaveRequest request);

    List<AttendanceLeaveRecordVO> listLeaves(LocalDate dateFrom, LocalDate dateTo, Long employeeId);

    void deleteLeave(Long leaveId);

    AttendanceOvertimeRecordVO createOvertime(AttendanceOvertimeRecordSaveRequest request);

    AttendanceOvertimeRecordVO updateOvertime(Long overtimeId, AttendanceOvertimeRecordSaveRequest request);

    List<AttendanceOvertimeRecordVO> listOvertimes(LocalDate dateFrom, LocalDate dateTo, Long employeeId);

    void deleteOvertime(Long overtimeId);

    List<AttendanceRecordVO> computeRecords(AttendanceRecordComputeRequest request);

    List<AttendanceRecordVO> listRecords(LocalDate dateFrom,
                                         LocalDate dateTo,
                                         Long employeeId,
                                         AttendanceAnalysisScopeEnum scopeType,
                                         String scopeValue);

    AttendanceStatsVO getStats(LocalDate dateFrom,
                               LocalDate dateTo,
                               AttendanceAnalysisScopeEnum scopeType,
                               String scopeValue);

    List<AttendanceAnomalyVO> getAnomalies(LocalDate dateFrom,
                                           LocalDate dateTo,
                                           AttendanceAnalysisScopeEnum scopeType,
                                           String scopeValue);

    AttendanceAnalysisVO analyze(AttendanceAnalysisRequest request);

    List<AttendanceAnalysisVO> listAnalysis(AttendanceAnalysisScopeEnum scopeType, String scopeValue);

    AttendanceAnalysisVO getAnalysis(Long analysisId);
}
