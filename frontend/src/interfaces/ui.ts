import type { ButtonHTMLAttributes, InputHTMLAttributes, ReactNode } from 'react';
import type { LucideIcon } from 'lucide-react';
import type { ButtonVariant, FeedbackType } from '../types/ui';

export interface InputFieldProps extends InputHTMLAttributes<HTMLInputElement> {
  label: string;
  icon?: LucideIcon;
  helperText?: string;
}

export interface PasswordFieldProps extends Omit<InputFieldProps, 'type'> {
  showToggle?: boolean;
}

export interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant;
  isLoading?: boolean;
  loadingText?: string;
  fullWidth?: boolean;
}

export interface FeedbackAlertProps {
  type: FeedbackType;
  message: string;
}

export interface AuthCardLayoutProps {
  badge: string;
  title: string;
  subtitle: string;
  maxWidth?: 'md' | 'lg';
  children: ReactNode;
  footer: ReactNode;
}