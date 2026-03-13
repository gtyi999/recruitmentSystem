import axios from 'axios';
import { ApiResponse } from '../types/job';

const http = axios.create({
  baseURL: '/',
  timeout: 15000,
});

http.interceptors.request.use((config) => {
  config.headers['X-Tenant-Id'] = localStorage.getItem('tenantId') || '1001';
  config.headers['X-User-Id'] = localStorage.getItem('userId') || 'admin';
  return config;
});

http.interceptors.response.use((response) => {
  const payload = response.data as ApiResponse<unknown>;
  if (payload.code !== '0') {
    return Promise.reject(new Error(payload.message));
  }
  return response;
});

export default http;
