import type { UserRole } from "../types/user";

export interface AdminUser {
  id: string;
  firstName: string;
  lastName: string;
  username: string;
  active: boolean;
  roles: UserRole[];
}

