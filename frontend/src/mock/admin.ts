import { BarChart3, Settings, Users } from "lucide-react";

type AdminTab = "users" | "metrics" | "settings";
type UserRole = "ROLE_USER" | "ROLE_ADMIN" | "ROLE_SUPER_ADMIN";

interface AdminUser {
  id: string;
  firstName: string;
  lastName: string;
  username: string;
  active: boolean;
  roles: UserRole[];
}

/* ---------- MOCKS & HELPERS ---------- */

export const INITIAL_USERS: AdminUser[] = [
  {
    id: "u-1",
    firstName: "Jean",
    lastName: "Silva",
    username: "jean@exemplo.com",
    active: true,
    roles: ["ROLE_USER", "ROLE_ADMIN", "ROLE_SUPER_ADMIN"],
  },
  {
    id: "u-2",
    firstName: "Maria",
    lastName: "Oliveira",
    username: "maria@exemplo.com",
    active: true,
    roles: ["ROLE_USER", "ROLE_ADMIN"],
  },
  {
    id: "u-3",
    firstName: "Usuário",
    lastName: "X",
    username: "user@teste.com",
    active: false,
    roles: ["ROLE_USER"],
  },
];

export const TRAFFIC_BARS = [40, 65, 90, 50, 75, 30, 55, 85];

export const TELEMETRY_LOGS = [
  {
    time: "2026-03-28 23:15:02",
    level: "INFO",
    color: "text-green-500",
    message: "Chat persistent saved (UUID: 550e8400-e29b-41d4-a716-446655440000)",
  },
  {
    time: "2026-03-28 23:15:10",
    level: "OLLAMA",
    color: "text-cyan-400",
    message: "Token generation completed in 1.2s for user jean@email.com",
  },
  {
    time: "2026-03-28 23:15:45",
    level: "INFO",
    color: "text-green-500",
    message: "Security handshake complete (AES-256-GCM)",
  },
  {
    time: "2026-03-28 23:16:12",
    level: "WARN",
    color: "text-yellow-500",
    message: "GPU VRAM near threshold (3.4GB/4.0GB)",
  },
];

export const NAV_ITEMS: { id: AdminTab; label: string; icon: typeof Users }[] = [
  { id: "users", label: "Gestão de Usuários", icon: Users },
  { id: "metrics", label: "Métricas de Uso", icon: BarChart3 },
  { id: "settings", label: "Configurações Gerais", icon: Settings },
];

export const ROLE_STYLES: Record<UserRole, string> = {
  ROLE_SUPER_ADMIN: "border-indigo-500/20 bg-indigo-500/10 text-indigo-400",
  ROLE_ADMIN: "border-cyan-500/20 bg-cyan-500/10 text-cyan-400",
  ROLE_USER: "border-neutral-700 bg-neutral-800 text-neutral-400",
};

export const ROLE_LABELS: Record<UserRole, string> = {
  ROLE_SUPER_ADMIN: "SUPER_ADMIN",
  ROLE_ADMIN: "ADMINISTRATOR",
  ROLE_USER: "COMMON_USER",
};