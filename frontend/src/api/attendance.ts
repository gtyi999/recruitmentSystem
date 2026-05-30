import http from './http';
import {
  AttendanceAnalysis,
  AttendanceAnomaly,
  AttendanceApiResponse,
  AttendanceClockRecord,
  AttendanceLeaveRecord,
  AttendanceOvertimeRecord,
  AttendanceRecord,
  AttendanceSchedule,
  AttendanceScopeType,
  AttendanceStats,
  EmployeeInfo,
} from '../types/attendance';

export async function createEmployee(payload: {
  employeeNo: string;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  managerUserId?: string;
  employmentStatus: 'ACTIVE' | 'INACTIVE';
}): Promise<EmployeeInfo> {
  const res = await http.post<AttendanceApiResponse<EmployeeInfo>>('/api/v1/ai/attendance/employees', payload);
  return res.data.data;
}

export async function listEmployees(): Promise<EmployeeInfo[]> {
  const res = await http.get<AttendanceApiResponse<EmployeeInfo[]>>('/api/v1/ai/attendance/employees');
  return res.data.data;
}

export async function deleteEmployee(employeeId: number): Promise<void> {
  await http.delete<AttendanceApiResponse<void>>(`/api/v1/ai/attendance/employees/${employeeId}`);
}

export async function createSchedule(payload: {
  employeeId: number;
  workDate: string;
  shiftName?: string;
  shiftStartTime: string;
  shiftEndTime: string;
  restMinutes?: number;
  graceLateMinutes?: number;
  graceEarlyLeaveMinutes?: number;
}): Promise<AttendanceSchedule> {
  const res = await http.post<AttendanceApiResponse<AttendanceSchedule>>('/api/v1/ai/attendance/schedules', payload);
  return res.data.data;
}

export async function listSchedules(params?: { dateFrom?: string; dateTo?: string; employeeId?: number }): Promise<AttendanceSchedule[]> {
  const res = await http.get<AttendanceApiResponse<AttendanceSchedule[]>>('/api/v1/ai/attendance/schedules', { params });
  return res.data.data;
}

export async function deleteSchedule(scheduleId: number): Promise<void> {
  await http.delete<AttendanceApiResponse<void>>(`/api/v1/ai/attendance/schedules/${scheduleId}`);
}

export async function createClock(payload: {
  employeeId: number;
  clockTime: string;
  clockType: 'IN' | 'OUT';
  clockSource: 'APP' | 'DEVICE' | 'WEB';
  deviceId?: string;
}): Promise<AttendanceClockRecord> {
  const res = await http.post<AttendanceApiResponse<AttendanceClockRecord>>('/api/v1/ai/attendance/clocks', payload);
  return res.data.data;
}

export async function updateClock(clockId: number, payload: {
  employeeId: number;
  clockTime: string;
  clockType: 'IN' | 'OUT';
  clockSource: 'APP' | 'DEVICE' | 'WEB';
  deviceId?: string;
}): Promise<AttendanceClockRecord> {
  const res = await http.put<AttendanceApiResponse<AttendanceClockRecord>>(`/api/v1/ai/attendance/clocks/${clockId}`, payload);
  return res.data.data;
}

export async function getClock(clockId: number): Promise<AttendanceClockRecord> {
  const res = await http.get<AttendanceApiResponse<AttendanceClockRecord>>(`/api/v1/ai/attendance/clocks/${clockId}`);
  return res.data.data;
}

export async function listClocks(params?: { dateFrom?: string; dateTo?: string; employeeId?: number }): Promise<AttendanceClockRecord[]> {
  const res = await http.get<AttendanceApiResponse<AttendanceClockRecord[]>>('/api/v1/ai/attendance/clocks', { params });
  return res.data.data;
}

export async function deleteClock(clockId: number): Promise<void> {
  await http.delete<AttendanceApiResponse<void>>(`/api/v1/ai/attendance/clocks/${clockId}`);
}

export async function createLeave(payload: {
  employeeId: number;
  leaveType: 'SICK' | 'ANNUAL' | 'PERSONAL' | 'OTHER';
  startTime: string;
  endTime: string;
  durationHours?: number;
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
  reason?: string;
}): Promise<AttendanceLeaveRecord> {
  const res = await http.post<AttendanceApiResponse<AttendanceLeaveRecord>>('/api/v1/ai/attendance/leaves', payload);
  return res.data.data;
}

export async function listLeaves(params?: { dateFrom?: string; dateTo?: string; employeeId?: number }): Promise<AttendanceLeaveRecord[]> {
  const res = await http.get<AttendanceApiResponse<AttendanceLeaveRecord[]>>('/api/v1/ai/attendance/leaves', { params });
  return res.data.data;
}

export async function deleteLeave(leaveId: number): Promise<void> {
  await http.delete<AttendanceApiResponse<void>>(`/api/v1/ai/attendance/leaves/${leaveId}`);
}

export async function createOvertime(payload: {
  employeeId: number;
  startTime: string;
  endTime: string;
  durationHours?: number;
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
  reason?: string;
}): Promise<AttendanceOvertimeRecord> {
  const res = await http.post<AttendanceApiResponse<AttendanceOvertimeRecord>>('/api/v1/ai/attendance/overtimes', payload);
  return res.data.data;
}

export async function listOvertimes(params?: { dateFrom?: string; dateTo?: string; employeeId?: number }): Promise<AttendanceOvertimeRecord[]> {
  const res = await http.get<AttendanceApiResponse<AttendanceOvertimeRecord[]>>('/api/v1/ai/attendance/overtimes', { params });
  return res.data.data;
}

export async function deleteOvertime(overtimeId: number): Promise<void> {
  await http.delete<AttendanceApiResponse<void>>(`/api/v1/ai/attendance/overtimes/${overtimeId}`);
}

export async function computeAttendanceRecords(payload: {
  dateFrom: string;
  dateTo: string;
  scopeType?: AttendanceScopeType;
  scopeValue?: string;
}): Promise<AttendanceRecord[]> {
  const res = await http.post<AttendanceApiResponse<AttendanceRecord[]>>('/api/v1/ai/attendance/records/compute', payload);
  return res.data.data;
}

export async function listAttendanceRecords(params: {
  dateFrom?: string;
  dateTo?: string;
  employeeId?: number;
  scopeType?: AttendanceScopeType;
  scopeValue?: string;
}): Promise<AttendanceRecord[]> {
  const res = await http.get<AttendanceApiResponse<AttendanceRecord[]>>('/api/v1/ai/attendance/records', { params });
  return res.data.data;
}

export async function getAttendanceStats(params: {
  dateFrom: string;
  dateTo: string;
  scopeType?: AttendanceScopeType;
  scopeValue?: string;
}): Promise<AttendanceStats> {
  const res = await http.get<AttendanceApiResponse<AttendanceStats>>('/api/v1/ai/attendance/stats', { params });
  return res.data.data;
}

export async function getAttendanceAnomalies(params: {
  dateFrom: string;
  dateTo: string;
  scopeType?: AttendanceScopeType;
  scopeValue?: string;
}): Promise<AttendanceAnomaly[]> {
  const res = await http.get<AttendanceApiResponse<AttendanceAnomaly[]>>('/api/v1/ai/attendance/anomalies', { params });
  return res.data.data;
}

export async function analyzeAttendance(payload: {
  dateFrom: string;
  dateTo: string;
  scopeType: AttendanceScopeType;
  scopeValue: string;
  model?: string;
  temperature?: number;
  maxTokens?: number;
  customInstruction?: string;
}): Promise<AttendanceAnalysis> {
  const res = await http.post<AttendanceApiResponse<AttendanceAnalysis>>('/api/v1/ai/attendance/analysis', payload);
  return res.data.data;
}

export async function listAttendanceAnalysis(params?: { scopeType?: AttendanceScopeType; scopeValue?: string }): Promise<AttendanceAnalysis[]> {
  const res = await http.get<AttendanceApiResponse<AttendanceAnalysis[]>>('/api/v1/ai/attendance/analysis', { params });
  return res.data.data;
}
