import { ApiResponse, PageResponse } from '../types/job';
import {
  ResumeListItem,
  ResumeParseResult,
  ResumeScreeningResult,
  ResumeScreeningTask,
  ResumeScreeningTaskCreateRequest,
  ResumeUploadRequest,
  ResumeUploadResponse,
} from '../types/resumeScreening';
import http from './http';

export async function uploadResume(payload: ResumeUploadRequest): Promise<ResumeUploadResponse> {
  const res = await http.post<ApiResponse<ResumeUploadResponse>>('/api/v1/resumes/upload', payload);
  return res.data.data;
}

export async function parseResume(attachmentId: number): Promise<ResumeParseResult> {
  const res = await http.post<ApiResponse<ResumeParseResult>>(`/api/v1/resumes/${attachmentId}/parse`);
  return res.data.data;
}

export async function getParseResult(attachmentId: number): Promise<ResumeParseResult> {
  const res = await http.get<ApiResponse<ResumeParseResult>>(`/api/v1/resumes/${attachmentId}/parse-result`);
  return res.data.data;
}

export async function queryResumeList(params: {
  pageNo: number;
  pageSize: number;
  candidateId?: number;
  keyword?: string;
  parseStatus?: string;
}): Promise<PageResponse<ResumeListItem>> {
  const res = await http.get<ApiResponse<PageResponse<ResumeListItem>>>('/api/v1/resumes', { params });
  return res.data.data;
}

export async function createScreeningTask(payload: ResumeScreeningTaskCreateRequest): Promise<ResumeScreeningTask> {
  const res = await http.post<ApiResponse<ResumeScreeningTask>>('/api/v1/ai/resume-screening/tasks', payload);
  return res.data.data;
}

export async function listScreeningTasks(): Promise<ResumeScreeningTask[]> {
  const res = await http.get<ApiResponse<ResumeScreeningTask[]>>('/api/v1/ai/resume-screening/tasks');
  return res.data.data;
}

export async function getScreeningTask(taskId: number): Promise<ResumeScreeningTask> {
  const res = await http.get<ApiResponse<ResumeScreeningTask>>(`/api/v1/ai/resume-screening/tasks/${taskId}`);
  return res.data.data;
}

export async function retryScreeningTask(taskId: number): Promise<ResumeScreeningTask> {
  const res = await http.post<ApiResponse<ResumeScreeningTask>>(`/api/v1/ai/resume-screening/tasks/${taskId}/retry`);
  return res.data.data;
}

export async function queryScreeningResults(
  taskId: number,
  params: { pageNo: number; pageSize: number; resultStatus?: string; matchLevel?: string; hrMarkStatus?: string },
): Promise<PageResponse<ResumeScreeningResult>> {
  const res = await http.get<ApiResponse<PageResponse<ResumeScreeningResult>>>(`/api/v1/ai/resume-screening/tasks/${taskId}/results`, { params });
  return res.data.data;
}

export async function markScreeningResult(resultId: number, payload: { hrMarkStatus: string; hrRemark?: string }): Promise<ResumeScreeningResult> {
  const res = await http.put<ApiResponse<ResumeScreeningResult>>(`/api/v1/ai/resume-screening/results/${resultId}/mark`, payload);
  return res.data.data;
}

export function getScreeningExportUrl(taskId: number): string {
  return `/api/v1/ai/resume-screening/tasks/${taskId}/export`;
}
