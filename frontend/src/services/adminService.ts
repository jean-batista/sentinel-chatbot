import { httpClient } from '../adapters/httpClient';
import type { UserInfoResponse } from '../interfaces/auth';
import type {
  HardwareMetricsResponse,
  PageUserInfoResponse,
  SystemConfigKey,
  SystemConfigResponse,
} from '../interfaces/admin';

interface FindUsersParams {
  page?: number;
  size?: number;
  active?: boolean;
}

export const adminService = {
  // Usuários
  findAllUsers: ({ page = 0, size = 10, active }: FindUsersParams = {}) => {
    const params = new URLSearchParams({
      page: String(page),
      size: String(size),
    });
    if (active !== undefined) {
      params.append('active', String(active));
    }
    return httpClient.get<PageUserInfoResponse>(
      `/api/v1/admin/users?${params.toString()}`,
    );
  },

  findUserById: (id: string) =>
    httpClient.get<UserInfoResponse>(`/api/v1/admin/users/${id}`),

  findUserByUsername: (username: string) =>
    httpClient.get<UserInfoResponse>(
      `/api/v1/admin/users/username/${encodeURIComponent(username)}`,
    ),

  promoteUser: (id: string) =>
    httpClient.patch<UserInfoResponse>(`/api/v1/admin/users/${id}/promote`),

  demoteUser: (id: string) =>
    httpClient.patch<UserInfoResponse>(`/api/v1/admin/users/${id}/demote`),

  reactivateUser: (id: string) =>
    httpClient.patch<void>(`/api/v1/admin/users/${id}/reactivate`),

  deactivateUser: (id: string) =>
    httpClient.delete<void>(`/api/v1/admin/users/${id}/deactivate`),

  // Hardware
  getHardwareMetrics: () =>
    httpClient.get<HardwareMetricsResponse>('/api/v1/hardware/metrics'),

  getHardwareProvider: () =>
    httpClient.get<string>('/api/v1/hardware/provider'),

  // Configurações do Sistema
  getAllConfigs: () =>
    httpClient.get<SystemConfigResponse[]>('/api/v1/configs'),

  getConfigValue: (key: SystemConfigKey) =>
    httpClient.get<string>(`/api/v1/configs/${key}`),

  updateConfigValue: (key: string, value: string) =>
    httpClient.put<void>(`/api/v1/configs/${key}`, { value }),

  getOllamaModels: () =>
    httpClient.get<string[]>('/api/v1/configs/ollama/models'),
};
