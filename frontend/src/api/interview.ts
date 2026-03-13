import http from './http';
import {
  InterviewApiResponse,
  InterviewAnswer,
  InterviewAnswerSaveItem,
  InterviewEvaluation,
  InterviewPlan,
  InterviewPlanCreateRequest,
  InterviewPlanDetail,
  InterviewQuestion,
  InterviewQuestionGenerateRequest,
  InterviewRecord,
} from '../types/interview';

export async function createInterviewPlan(payload: InterviewPlanCreateRequest): Promise<InterviewPlan> {
  const res = await http.post<InterviewApiResponse<InterviewPlan>>('/api/v1/ai/interviews/plans', payload);
  return res.data.data;
}

export async function listInterviewPlans(): Promise<InterviewPlan[]> {
  const res = await http.get<InterviewApiResponse<InterviewPlan[]>>('/api/v1/ai/interviews/plans');
  return res.data.data;
}

export async function getInterviewPlanDetail(planId: number): Promise<InterviewPlanDetail> {
  const res = await http.get<InterviewApiResponse<InterviewPlanDetail>>(`/api/v1/ai/interviews/plans/${planId}`);
  return res.data.data;
}

export async function updateInterviewPlanStatus(planId: number, targetStatus: string): Promise<InterviewPlan> {
  const res = await http.put<InterviewApiResponse<InterviewPlan>>(`/api/v1/ai/interviews/plans/${planId}/status`, { targetStatus });
  return res.data.data;
}

export async function generateInterviewQuestions(planId: number, payload: InterviewQuestionGenerateRequest): Promise<InterviewQuestion[]> {
  const res = await http.post<InterviewApiResponse<InterviewQuestion[]>>(`/api/v1/ai/interviews/plans/${planId}/questions/generate`, payload);
  return res.data.data;
}

export async function listInterviewQuestions(planId: number): Promise<InterviewQuestion[]> {
  const res = await http.get<InterviewApiResponse<InterviewQuestion[]>>(`/api/v1/ai/interviews/plans/${planId}/questions`);
  return res.data.data;
}

export async function addInterviewQuestion(planId: number, payload: { questionCategory: string; questionText: string; expectedPoints?: string[] }): Promise<InterviewQuestion> {
  const res = await http.post<InterviewApiResponse<InterviewQuestion>>(`/api/v1/ai/interviews/plans/${planId}/questions`, payload);
  return res.data.data;
}

export async function updateInterviewQuestion(
  questionId: number,
  payload: { questionCategory: string; questionText: string; expectedPoints?: string[] },
): Promise<InterviewQuestion> {
  const res = await http.put<InterviewApiResponse<InterviewQuestion>>(`/api/v1/ai/interviews/questions/${questionId}`, payload);
  return res.data.data;
}

export async function deleteInterviewQuestion(questionId: number): Promise<void> {
  await http.delete<InterviewApiResponse<void>>(`/api/v1/ai/interviews/questions/${questionId}`);
}

export async function updateInterviewRecord(
  planId: number,
  payload: { recordStatus?: string; interviewer?: string; interviewMode?: string; recordSummary?: string; startedAt?: string; endedAt?: string },
): Promise<InterviewRecord> {
  const res = await http.put<InterviewApiResponse<InterviewRecord>>(`/api/v1/ai/interviews/plans/${planId}/record`, payload);
  return res.data.data;
}

export async function saveInterviewAnswers(planId: number, answers: InterviewAnswerSaveItem[]): Promise<InterviewAnswer[]> {
  const res = await http.post<InterviewApiResponse<InterviewAnswer[]>>(`/api/v1/ai/interviews/plans/${planId}/answers`, { answers });
  return res.data.data;
}

export async function listInterviewAnswers(planId: number): Promise<InterviewAnswer[]> {
  const res = await http.get<InterviewApiResponse<InterviewAnswer[]>>(`/api/v1/ai/interviews/plans/${planId}/answers`);
  return res.data.data;
}

export async function evaluateInterview(planId: number, payload?: { model?: string; temperature?: number; maxTokens?: number; customInstruction?: string }): Promise<InterviewEvaluation> {
  const res = await http.post<InterviewApiResponse<InterviewEvaluation>>(`/api/v1/ai/interviews/plans/${planId}/evaluate`, payload ?? {});
  return res.data.data;
}

export async function getInterviewEvaluation(planId: number): Promise<InterviewEvaluation> {
  const res = await http.get<InterviewApiResponse<InterviewEvaluation>>(`/api/v1/ai/interviews/plans/${planId}/evaluation`);
  return res.data.data;
}

export async function adjustInterviewEvaluation(
  planId: number,
  payload: { manualScore?: number; manualComment?: string; manualRecommendation?: string; manualStrengths?: string[]; manualRiskPoints?: string[] },
): Promise<InterviewEvaluation> {
  const res = await http.put<InterviewApiResponse<InterviewEvaluation>>(`/api/v1/ai/interviews/plans/${planId}/evaluation/adjust`, payload);
  return res.data.data;
}
