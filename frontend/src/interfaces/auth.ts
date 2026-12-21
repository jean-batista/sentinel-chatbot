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