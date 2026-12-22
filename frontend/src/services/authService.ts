import { httpClient } from '../adapters/httpClient';
import type {
  AuthUserResponse,
  LoginPayload,
  RegisterPayload,
  UserInfoResponse,
} from '../interfaces/auth';

export const authService = {
  login: (payload: LoginPayload) =>
    httpClient.post<AuthUserResponse>('/api/v1/auth/login', payload, {
      skipAuth: true,
    }),

  register: (payload: RegisterPayload) =>
    httpClient.post<UserInfoResponse>('/api/v1/auth/register', payload, {
      skipAuth: true,
    }),

  refreshToken: (token: string) =>
    httpClient.post<AuthUserResponse>('/api/v1/auth/refresh', undefined, {
      skipAuth: true,
      headers: {
        Authorization: `Bearer ${token}`,
      },
    }),
};
