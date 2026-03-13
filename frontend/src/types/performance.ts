import { ApiResponse } from './job';

export type PerformanceStatus = 'DRAFT' | 'ANALYZED' | 'REVIEWED';
export type PerformanceGrade = 'A' | 'B' | 'C' | 'D' | 'E';

export interface PerformanceTemplate {
  id: number;
  templateName: string;
  templateVersion: string;
  description?: string;
  scoringConfig: Record<string, unknown>;
  active: boolean;
}

export interface PerformanceMetricItem {
  metricName: string;
  completionRate: number;
  weight: number;
  comment?: string;
}

export interface PerformanceKpiRecord {
  id: number;
  assessmentId: number;
  objectiveType: 'KPI' | 'OKR';
  objectiveName: string;
  targetValue: number;
  actualValue: number;
  completionRate: number;
  weight: number;
  comment?: string;
}

export interface PerformanceAttendanceLink {
  id: number;
  assessmentId: number;
  dateFrom: string;
  dateTo: string;
  lateCount: number;
  absentCount: number;
  leaveDays: number;
  overtimeHours: number;
  attendanceScore: number;
}

export interface PerformanceSupervisorReview {
  id: number;
  assessmentId: number;
  reviewerUserId: string;
  reviewerName: string;
  leadershipScore: number;
  collaborationScore: number;
  executionScore: number;
  innovationScore: number;
  overallScore: number;
  strengthComment?: string;
  improvementComment?: string;
  riskComment?: string;
}

export interface PerformanceAssessment {
  id: number;
  employeeId?: number;
  employeeNo: string;
  employeeName: string;
  departmentName: string;
  teamName?: string;
  assessmentPeriod: string;
  templateId: number;
  status: PerformanceStatus;
  performanceData: PerformanceMetricItem[];
  metricScore?: number;
  kpiScore?: number;
  attendanceScore?: number;
  supervisorScore?: number;
  finalScore?: number;
  gradeSuggestion?: PerformanceGrade;
  ruleEvidence?: Record<string, unknown>;
  overallComment?: string;
  indicatorSummary?: string;
  strengths: string[];
  improvements: string[];
  promotionSuggestion?: string;
  riskTips: string[];
  manualOverride: boolean;
  manualGrade?: PerformanceGrade;
  manualComment?: string;
  manualStrengths: string[];
  manualImprovements: string[];
  manualRiskTips: string[];
  reviewedBy?: string;
  reviewedAt?: string;
  createdAt?: string;
}

export interface PerformanceApiResponse<T> extends ApiResponse<T> {}
