import { ApiResponse } from './job';

export type AttendanceScopeType = 'TEAM' | 'DEPARTMENT';
export type AttendanceStatus = 'NORMAL' | 'LATE' | 'EARLY_LEAVE' | 'ABSENT' | 'LEAVE';

export interface EmployeeInfo {
  id: number;
  employeeNo: string;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  managerUserId?: string;
  employmentStatus: 'ACTIVE' | 'INACTIVE';
  createdAt?: string;
  updatedAt?: string;
}

export interface AttendanceSchedule {
  id: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  workDate: string;
  shiftName?: string;
  shiftStartTime: string;
  shiftEndTime: string;
  restMinutes: number;
  graceLateMinutes: number;
  graceEarlyLeaveMinutes: number;
}

export interface AttendanceClockRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  clockTime: string;
  clockType: 'IN' | 'OUT';
  clockSource: 'APP' | 'DEVICE' | 'WEB';
  deviceId?: string;
}

export interface AttendanceLeaveRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  leaveType: 'SICK' | 'ANNUAL' | 'PERSONAL' | 'OTHER';
  startTime: string;
  endTime: string;
  durationHours: number;
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
  reason?: string;
}

export interface AttendanceOvertimeRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  startTime: string;
  endTime: string;
  durationHours: number;
  approvalStatus: 'PENDING' | 'APPROVED' | 'REJECTED';
  reason?: string;
}

export interface AttendanceRecord {
  id: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  workDate: string;
  scheduledStartTime?: string;
  scheduledEndTime?: string;
  actualFirstInTime?: string;
  actualLastOutTime?: string;
  attendanceStatus: AttendanceStatus;
  lateMinutes: number;
  earlyLeaveMinutes: number;
  workHours: number;
  leaveHours: number;
  overtimeHours: number;
  anomalyTags: string[];
  updatedAt?: string;
}

export interface AttendanceTopEmployee {
  employeeId: number;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  count: number;
  hours: number;
}

export interface AttendanceStats {
  scopeType: string;
  scopeValue: string;
  dateFrom: string;
  dateTo: string;
  employeeCount: number;
  workDayCount: number;
  normalCount: number;
  lateCount: number;
  earlyLeaveCount: number;
  absentCount: number;
  leaveCount: number;
  totalLateMinutes: number;
  totalLeaveHours: number;
  totalOvertimeHours: number;
  lateRate: number;
  absenceRate: number;
  lateTopEmployees: AttendanceTopEmployee[];
  absentTopEmployees: AttendanceTopEmployee[];
  overtimeTopEmployees: AttendanceTopEmployee[];
}

export interface AttendanceAnomaly {
  recordId: number;
  employeeId: number;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  workDate: string;
  attendanceStatus: AttendanceStatus;
  lateMinutes: number;
  earlyLeaveMinutes: number;
  leaveHours: number;
  overtimeHours: number;
  anomalyTags: string[];
}

export interface AttendanceAnalysis {
  id: number;
  analysisScope: AttendanceScopeType;
  scopeValue: string;
  dateFrom: string;
  dateTo: string;
  ruleSummary: Record<string, unknown>;
  lateFrequencyAnalysis?: string;
  absenceAnomalyAnalysis?: string;
  leavePatternAnalysis?: string;
  overtimeAnomalyAnalysis?: string;
  teamTrendAnalysis?: string;
  managementSuggestion?: string;
  model?: string;
  analysisStatus: 'SUCCESS' | 'FAILED';
  errorCode?: string;
  errorMessage?: string;
  analyzedAt?: string;
  createdAt?: string;
}

export interface AttendanceApiResponse<T> extends ApiResponse<T> {}
