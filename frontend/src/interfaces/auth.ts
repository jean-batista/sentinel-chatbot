import type { UserRole } from '../types/user';

export interface LoginPayload {
  username: string;
  password: string;
}

export interface RegisterPayload {
  firstName: string;
  lastName: string;
  birthDate: string;
  username: string;
  password: string;
}

export interface RegisterFormState extends RegisterPayload {
  confirmPassword: string;
}

export interface UserProfile {
  firstName: string;
  lastName: string;
  birthDate: string;
}

export interface PasswordUpdateState {
  oldPassword: string;
  newPassword: string;
  confirmNewPassword: string;
}

// Responses da API (OpenAPI)
export interface AuthUserResponse {
  id: string;
  fullName: string;
  username: string;
  roles: UserRole[];
  token: string;
}

export interface UserInfoResponse {
  id: string;
  fullName: string;
  username: string;
  birthDate: string;
  roles: UserRole[];
  createdAt: string;
  active: boolean;
}
