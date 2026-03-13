import http from './http';
import {
  PerformanceApiResponse,
  PerformanceAssessment,
  PerformanceAttendanceLink,
  PerformanceKpiRecord,
  PerformanceSupervisorReview,
  PerformanceTemplate,
} from '../types/performance';

export async function createPerformanceTemplate(payload: {
  templateName: string;
  templateVersion: string;
  description?: string;
  scoringConfig?: Record<string, unknown>;
  active?: boolean;
}): Promise<PerformanceTemplate> {
  const res = await http.post<PerformanceApiResponse<PerformanceTemplate>>('/api/v1/ai/performance/templates', payload);
  return res.data.data;
}

export async function listPerformanceTemplates(): Promise<PerformanceTemplate[]> {
  const res = await http.get<PerformanceApiResponse<PerformanceTemplate[]>>('/api/v1/ai/performance/templates');
  return res.data.data;
}

export async function createPerformanceAssessment(payload: {
  employeeId?: number;
  employeeNo: string;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  assessmentPeriod: string;
  templateId: number;
  performanceData: Array<{ metricName: string; completionRate: number; weight: number; comment?: string }>;
}): Promise<PerformanceAssessment> {
  const res = await http.post<PerformanceApiResponse<PerformanceAssessment>>('/api/v1/ai/performance/assessments', payload);
  return res.data.data;
}

export async function listPerformanceAssessments(): Promise<PerformanceAssessment[]> {
  const res = await http.get<PerformanceApiResponse<PerformanceAssessment[]>>('/api/v1/ai/performance/assessments');
  return res.data.data;
}

export async function getPerformanceAssessment(assessmentId: number): Promise<PerformanceAssessment> {
  const res = await http.get<PerformanceApiResponse<PerformanceAssessment>>(`/api/v1/ai/performance/assessments/${assessmentId}`);
  return res.data.data;
}

export async function addPerformanceKpiRecord(assessmentId: number, payload: {
  objectiveType: 'KPI' | 'OKR';
  objectiveName: string;
  targetValue: number;
  actualValue: number;
  weight: number;
  comment?: string;
}): Promise<PerformanceKpiRecord> {
  const res = await http.post<PerformanceApiResponse<PerformanceKpiRecord>>(
    `/api/v1/ai/performance/assessments/${assessmentId}/kpi-records`,
    payload,
  );
  return res.data.data;
}

export async function listPerformanceKpiRecords(assessmentId: number): Promise<PerformanceKpiRecord[]> {
  const res = await http.get<PerformanceApiResponse<PerformanceKpiRecord[]>>(`/api/v1/ai/performance/assessments/${assessmentId}/kpi-records`);
  return res.data.data;
}

export async function addPerformanceAttendanceLink(assessmentId: number, payload: {
  dateFrom: string;
  dateTo: string;
  lateCount: number;
  absentCount: number;
  leaveDays: number;
  overtimeHours: number;
  attendanceEvidence?: Record<string, unknown>;
}): Promise<PerformanceAttendanceLink> {
  const res = await http.post<PerformanceApiResponse<PerformanceAttendanceLink>>(
    `/api/v1/ai/performance/assessments/${assessmentId}/attendance-links`,
    payload,
  );
  return res.data.data;
}

export async function listPerformanceAttendanceLinks(assessmentId: number): Promise<PerformanceAttendanceLink[]> {
  const res = await http.get<PerformanceApiResponse<PerformanceAttendanceLink[]>>(
    `/api/v1/ai/performance/assessments/${assessmentId}/attendance-links`,
  );
  return res.data.data;
}

export async function addPerformanceSupervisorReview(assessmentId: number, payload: {
  reviewerUserId: string;
  reviewerName: string;
  leadershipScore: number;
  collaborationScore: number;
  executionScore: number;
  innovationScore: number;
  strengthComment?: string;
  improvementComment?: string;
  riskComment?: string;
}): Promise<PerformanceSupervisorReview> {
  const res = await http.post<PerformanceApiResponse<PerformanceSupervisorReview>>(
    `/api/v1/ai/performance/assessments/${assessmentId}/supervisor-reviews`,
    payload,
  );
  return res.data.data;
}

export async function listPerformanceSupervisorReviews(assessmentId: number): Promise<PerformanceSupervisorReview[]> {
  const res = await http.get<PerformanceApiResponse<PerformanceSupervisorReview[]>>(
    `/api/v1/ai/performance/assessments/${assessmentId}/supervisor-reviews`,
  );
  return res.data.data;
}

export async function analyzePerformanceAssessment(assessmentId: number, payload?: {
  model?: string;
  temperature?: number;
  maxTokens?: number;
  customInstruction?: string;
}): Promise<PerformanceAssessment> {
  const res = await http.post<PerformanceApiResponse<PerformanceAssessment>>(
    `/api/v1/ai/performance/assessments/${assessmentId}/analyze`,
    payload ?? {},
  );
  return res.data.data;
}

export async function manualReviewPerformanceAssessment(assessmentId: number, payload: {
  manualGrade?: 'A' | 'B' | 'C' | 'D' | 'E';
  manualComment?: string;
  strengths?: string[];
  improvements?: string[];
  riskTips?: string[];
}): Promise<PerformanceAssessment> {
  const res = await http.put<PerformanceApiResponse<PerformanceAssessment>>(
    `/api/v1/ai/performance/assessments/${assessmentId}/manual-review`,
    payload,
  );
  return res.data.data;
}
