import type { UserRole } from '../types/user';

export interface AdminUser {
  id: string;
  firstName: string;
  lastName: string;
  username: string;
  active: boolean;
  roles: UserRole[];
}

export interface UserProfileUpdateRequest {
  firstName: string;
  lastName: string;
  birthDate: string;
}

export interface UserEmailUpdateRequest {
  username: string;
}

export interface UserPasswordUpdateRequest {
  oldPassword: string;
  newPassword: string;
}
