import { httpClient } from '../adapters/httpClient';
import type { AuthUserResponse, UserInfoResponse } from '../interfaces/auth';
import type {
  UserEmailUpdateRequest,
  UserPasswordUpdateRequest,
  UserProfileUpdateRequest,
} from '../interfaces/user';

export const userService = {
  getMe: () => httpClient.get<UserInfoResponse>('/api/v1/users/me'),

  updateProfile: (payload: UserProfileUpdateRequest) =>
    httpClient.put<UserInfoResponse>('/api/v1/users/me', payload),

  updateEmail: (payload: UserEmailUpdateRequest) =>
    httpClient.patch<AuthUserResponse>('/api/v1/users/me/email', payload),

  updatePassword: (payload: UserPasswordUpdateRequest) =>
    httpClient.patch<void>('/api/v1/users/me/password', payload),
};
