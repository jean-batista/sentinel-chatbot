type UserRole = "ROLE_USER" | "ROLE_ADMIN" | "ROLE_SUPER_ADMIN";


interface AdminUser {
  id: string;
  firstName: string;
  lastName: string;
  username: string;
  active: boolean;
  roles: UserRole[];
  createdAt: string;
}

export const INITIAL_USERS: AdminUser[] = [
  {
    id: "u-1",
    firstName: "Root",
    lastName: "Admin",
    username: "admin@sentinel.local",
    active: true,
    roles: ["ROLE_USER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"],
    createdAt: "2026-01-10",
  },
  {
    id: "u-2",
    firstName: "Jean",
    lastName: "Batista",
    username: "jean@exemplo.com",
    active: true,
    roles: ["ROLE_USER", "ROLE_ADMIN"],
    createdAt: "2026-02-14",
  },
  {
    id: "u-3",
    firstName: "Maria",
    lastName: "Silva",
    username: "maria@exemplo.com",
    active: true,
    roles: ["ROLE_USER"],
    createdAt: "2026-03-02",
  },
  {
    id: "u-4",
    firstName: "Carlos",
    lastName: "Oliveira",
    username: "carlos@exemplo.com",
    active: false,
    roles: ["ROLE_USER"],
    createdAt: "2026-03-19",
  },
];