import type { UserRole } from '../types/user';

export const getInitials = (first: string, last: string) =>
  `${first[0] ?? ''}${last[0] ?? ''}`.toUpperCase();

export const getHighestRole = (roles: UserRole[]): UserRole => {
  if (roles.includes('ROLE_SUPER_ADMIN')) return 'ROLE_SUPER_ADMIN';
  if (roles.includes('ROLE_ADMIN')) return 'ROLE_ADMIN';
  return 'ROLE_USER';
};
