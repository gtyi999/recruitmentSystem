import { ApiResponse } from './job';

export type AiCapabilityCode =
  | 'TALENT_PROFILE'
  | 'RESUME_SCREENING'
  | 'SALARY_BAND'
  | 'INTERVIEW_QUESTION'
  | 'INTERVIEW_EVALUATION'
  | 'EXAM_PAPER'
  | 'EXAM_SUBJECTIVE_EVALUATION'
  | 'ATTENDANCE_ANALYSIS'
  | 'PERFORMANCE_ANALYSIS';

export interface AiCapabilityConfig {
  id: number;
  capabilityCode: AiCapabilityCode;
  capabilityName: string;
  modelName: string;
  temperature: number;
  maxTokens: number;
  maxRetries: number;
  systemPrompt: string;
  userPromptTemplate: string;
  outputSchema: Record<string, unknown>;
  enabled: boolean;
  versionNo: number;
  remark?: string;
  updatedAt?: string;
}

export interface AiCapabilityConfigVersion extends AiCapabilityConfig {
  changeType: 'CREATE' | 'UPDATE' | 'ROLLBACK';
  capabilityConfigId: number;
  createdAt?: string;
}

export interface AiCallLog {
  source: string;
  bizId: number;
  capabilityCode: AiCapabilityCode;
  model?: string;
  status?: string;
  retryCount?: number;
  errorCode?: string;
  errorMessage?: string;
  startedAt?: string;
  endedAt?: string;
  createdAt?: string;
}

export interface AiConfigApiResponse<T> extends ApiResponse<T> {}

