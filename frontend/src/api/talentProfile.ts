import http from './http';
import { ApiResponse } from '../types/job';
import {
  TalentProfileDetail,
  TalentProfileGenerateRequest,
  TalentProfileGenerationResult,
  TalentProfileVersion,
  TalentProfileContent,
} from '../types/talentProfile';

export async function generateTalentProfile(payload: TalentProfileGenerateRequest): Promise<TalentProfileGenerationResult> {
  const res = await http.post<ApiResponse<TalentProfileGenerationResult>>('/api/v1/ai/talent-profiles/generate', payload);
  return res.data.data;
}

export async function getTalentProfileByJob(jobId: number): Promise<TalentProfileDetail> {
  const res = await http.get<ApiResponse<TalentProfileDetail>>(`/api/v1/ai/talent-profiles/jobs/${jobId}`);
  return res.data.data;
}

export async function listTalentProfileVersions(jobId: number): Promise<TalentProfileVersion[]> {
  const res = await http.get<ApiResponse<TalentProfileVersion[]>>(`/api/v1/ai/talent-profiles/jobs/${jobId}/versions`);
  return res.data.data;
}

export async function getTalentProfileVersion(versionId: number): Promise<TalentProfileVersion> {
  const res = await http.get<ApiResponse<TalentProfileVersion>>(`/api/v1/ai/talent-profiles/versions/${versionId}`);
  return res.data.data;
}

export async function updateTalentProfileDraft(versionId: number, profileContent: TalentProfileContent): Promise<TalentProfileVersion> {
  const res = await http.put<ApiResponse<TalentProfileVersion>>(`/api/v1/ai/talent-profiles/versions/${versionId}/draft`, {
    profileContent,
  });
  return res.data.data;
}

export async function confirmTalentProfile(
  versionId: number,
  payload: {
    profileContent: TalentProfileContent;
    confirmRemark?: string;
    usedForResumeScreening?: boolean;
    usedForAiInterview?: boolean;
    usedForAiExam?: boolean;
  },
): Promise<TalentProfileVersion> {
  const res = await http.put<ApiResponse<TalentProfileVersion>>(`/api/v1/ai/talent-profiles/versions/${versionId}/confirm`, payload);
  return res.data.data;
}

export async function getConfirmedTalentProfile(jobId: number): Promise<TalentProfileVersion | null> {
  const res = await http.get<ApiResponse<TalentProfileVersion | null>>('/api/v1/ai/talent-profiles/confirmed', {
    params: { jobId },
  });
  return res.data.data;
}
