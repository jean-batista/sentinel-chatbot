import type { UserInfoResponse } from './auth';

export type SystemConfigKey =
  | 'ACTIVE_MODEL'
  | 'HARDWARE_PRIORITY'
  | 'OLLAMA_ENDPOINT'
  | 'MAINTENANCE_MODE'
  | 'JWT_EXPIRATION_HOURS'
  | 'SYSTEM_BROADCAST_MSG';

export interface PageUserInfoResponse {
  content: UserInfoResponse[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  numberOfElements: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

export interface HardwareMetricsResponse {
  cpuUsagePercentage: number;
  logicalProcessorCount: number;
  systemTemperature: number;
  totalMemoryBytes: number;
  usedMemoryBytes: number;
  freeMemoryBytes: number;
  osName: string;
  systemUptimeSeconds: number;
  timestamp: string;
  gpu: GpuMetrics | null;
}

export interface GpuMetrics {
  name: string;
  usagePercentage: number;
  temperatureCelsius: number;
  totalMemoryBytes: number;
  usedMemoryBytes: number;
}

export interface SystemConfigResponse {
  id: string;
  configKey: SystemConfigKey;
  configValue: string;
  updatedAt: string;
}
