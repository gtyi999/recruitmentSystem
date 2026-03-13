import http from './http';
import {
  ApiResponse,
  JobCreateRequest,
  JobDetail,
  JobQueryParams,
  JobRequirementUpdateRequest,
  JobUpdateRequest,
  JobListItem,
  PageResponse,
} from '../types/job';

export async function queryJobPage(params: JobQueryParams): Promise<PageResponse<JobListItem>> {
  const res = await http.get<ApiResponse<PageResponse<JobListItem>>>('/api/v1/jobs', { params });
  return res.data.data;
}

export async function createJob(payload: JobCreateRequest): Promise<number> {
  const res = await http.post<ApiResponse<number>>('/api/v1/jobs', payload);
  return res.data.data;
}

export async function updateJob(jobId: number, payload: JobUpdateRequest): Promise<void> {
  await http.put<ApiResponse<void>>(`/api/v1/jobs/${jobId}`, payload);
}

export async function getJobDetail(jobId: number): Promise<JobDetail> {
  const res = await http.get<ApiResponse<JobDetail>>(`/api/v1/jobs/${jobId}`);
  return res.data.data;
}

export async function updateJobRequirements(jobId: number, payload: JobRequirementUpdateRequest): Promise<void> {
  await http.put<ApiResponse<void>>(`/api/v1/jobs/${jobId}/requirements`, payload);
}

export async function onlineJob(jobId: number): Promise<void> {
  await http.post<ApiResponse<void>>(`/api/v1/jobs/${jobId}/online`);
}

export async function offlineJob(jobId: number): Promise<void> {
  await http.post<ApiResponse<void>>(`/api/v1/jobs/${jobId}/offline`);
}

export async function closeJob(jobId: number, reason: string): Promise<void> {
  await http.post<ApiResponse<void>>(`/api/v1/jobs/${jobId}/close`, { reason });
}
