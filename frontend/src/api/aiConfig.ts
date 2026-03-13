import http from './http';
import {
  AiCallLog,
  AiCapabilityCode,
  AiCapabilityConfig,
  AiCapabilityConfigVersion,
  AiConfigApiResponse,
} from '../types/aiConfig';

export async function listAiCapabilities(): Promise<AiCapabilityConfig[]> {
  const res = await http.get<AiConfigApiResponse<AiCapabilityConfig[]>>('/api/v1/ai/config-center/capabilities');
  return res.data.data;
}

export async function getAiCapability(configId: number): Promise<AiCapabilityConfig> {
  const res = await http.get<AiConfigApiResponse<AiCapabilityConfig>>(`/api/v1/ai/config-center/capabilities/${configId}`);
  return res.data.data;
}

export async function createAiCapability(payload: Omit<AiCapabilityConfig, 'id' | 'versionNo' | 'updatedAt'>): Promise<AiCapabilityConfig> {
  const res = await http.post<AiConfigApiResponse<AiCapabilityConfig>>('/api/v1/ai/config-center/capabilities', payload);
  return res.data.data;
}

export async function updateAiCapability(configId: number, payload: Omit<AiCapabilityConfig, 'id' | 'versionNo' | 'updatedAt'>): Promise<AiCapabilityConfig> {
  const res = await http.put<AiConfigApiResponse<AiCapabilityConfig>>(`/api/v1/ai/config-center/capabilities/${configId}`, payload);
  return res.data.data;
}

export async function listAiCapabilityVersions(configId: number): Promise<AiCapabilityConfigVersion[]> {
  const res = await http.get<AiConfigApiResponse<AiCapabilityConfigVersion[]>>(`/api/v1/ai/config-center/capabilities/${configId}/versions`);
  return res.data.data;
}

export async function rollbackAiCapability(configId: number, versionNo: number): Promise<AiCapabilityConfig> {
  const res = await http.post<AiConfigApiResponse<AiCapabilityConfig>>(
    `/api/v1/ai/config-center/capabilities/${configId}/rollback`,
    null,
    { params: { versionNo } },
  );
  return res.data.data;
}

export async function queryAiCallLogs(params?: {
  capabilityCode?: AiCapabilityCode;
  status?: string;
  dateFrom?: string;
  dateTo?: string;
  limit?: number;
}): Promise<AiCallLog[]> {
  const res = await http.get<AiConfigApiResponse<AiCallLog[]>>('/api/v1/ai/config-center/logs', { params });
  return res.data.data;
}

