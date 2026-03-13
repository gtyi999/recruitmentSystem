import { ApiResponse } from './job';

export type InterviewPlanStatus = 'PENDING_INTERVIEW' | 'INTERVIEWING' | 'COMPLETED' | 'PENDING_EVALUATION' | 'EVALUATED';
export type InterviewQuestionCategory = 'BASIC' | 'PROFESSIONAL' | 'PROJECT_EXPERIENCE' | 'BEHAVIORAL' | 'MANAGEMENT';

export interface InterviewPlan {
  id: number;
  planName: string;
  jobId: number;
  candidateId: number;
  candidateName: string;
  talentProfileVersionId: number;
  resumeParseResultId: number;
  planStatus: InterviewPlanStatus;
  scheduledStartAt?: string;
  scheduledEndAt?: string;
  startedAt?: string;
  endedAt?: string;
  finalScore?: number;
  finalComment?: string;
  finalStrengths: string[];
  finalRiskPoints: string[];
  finalRecommendation?: string;
  manualAdjusted?: boolean;
  adjustedBy?: string;
  adjustedAt?: string;
  remark?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface InterviewQuestion {
  id: number;
  planId: number;
  questionNo: number;
  questionCategory: InterviewQuestionCategory;
  questionText: string;
  expectedPoints: string[];
  sourceType: 'AI' | 'MANUAL';
  active: boolean;
  createdAt?: string;
  updatedAt?: string;
}

export interface InterviewAnswer {
  id: number;
  planId: number;
  questionId: number;
  questionCategory?: InterviewQuestionCategory;
  questionNo?: number;
  questionTextSnapshot: string;
  candidateAnswer: string;
  interviewerNote?: string;
  answeredAt?: string;
  updatedAt?: string;
}

export interface InterviewRecord {
  id: number;
  planId: number;
  recordStatus: 'DRAFT' | 'COMPLETED';
  interviewer?: string;
  interviewMode?: string;
  recordSummary?: string;
  startedAt?: string;
  endedAt?: string;
  updatedAt?: string;
}

export interface InterviewQuestionEvaluation {
  evaluationId: number;
  answerId?: number;
  questionId?: number;
  aiScore?: number;
  aiComment?: string;
  strengths: string[];
  riskPoints: string[];
  finalScore?: number;
  finalComment?: string;
}

export interface InterviewOverallEvaluation {
  evaluationId: number;
  aiScore?: number;
  aiComment?: string;
  strengths: string[];
  riskPoints: string[];
  aiRecommendation?: string;
  manualScore?: number;
  manualComment?: string;
  manualRecommendation?: string;
  finalScore?: number;
  finalComment?: string;
  finalRecommendation?: string;
  evaluatedAt?: string;
  adjustedAt?: string;
}

export interface InterviewEvaluation {
  planId: number;
  questionEvaluations: InterviewQuestionEvaluation[];
  overall?: InterviewOverallEvaluation;
}

export interface InterviewPlanDetail {
  plan: InterviewPlan;
  record?: InterviewRecord;
  questions: InterviewQuestion[];
  answers: InterviewAnswer[];
  evaluation: InterviewEvaluation;
}

export interface InterviewPlanCreateRequest {
  jobId: number;
  candidateId: number;
  talentProfileVersionId?: number;
  planName?: string;
  scheduledStartAt?: string;
  scheduledEndAt?: string;
  interviewer?: string;
  interviewMode?: string;
  remark?: string;
}

export interface InterviewQuestionGenerateRequest {
  totalQuestionCount?: number;
  basicCount?: number;
  professionalCount?: number;
  projectExperienceCount?: number;
  behavioralCount?: number;
  managementCount?: number;
  model?: string;
  temperature?: number;
  maxTokens?: number;
  customInstruction?: string;
}

export interface InterviewAnswerSaveItem {
  questionId: number;
  candidateAnswer: string;
  interviewerNote?: string;
  answeredAt?: string;
}

export interface InterviewApiResponse<T> extends ApiResponse<T> {}
