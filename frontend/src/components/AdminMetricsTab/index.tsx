import { useCallback, useEffect, useState } from 'react';
import { RefreshCw } from 'lucide-react';
import { adminService } from '../../services/adminService';
import { ApiError } from '../../adapters/httpClient';
import { notify } from '../../adapters/notify';
import { MetricKpiCard } from '../MetricKpiCard';
import { MetricProgressBar } from '../MetricProgressBar';
import type { HardwareMetricsResponse } from '../../interfaces/admin';

const formatBytesToGB = (bytes: number) =>
  `${(bytes / 1024 ** 3).toFixed(1)} GB`;

const formatUptime = (seconds: number) => {
  const days = Math.floor(seconds / 86400);
  const hours = Math.floor((seconds % 86400) / 3600);
  const minutes = Math.floor((seconds % 3600) / 60);
  if (days > 0) return `${days}d ${hours}h ${minutes}m`;
  if (hours > 0) return `${hours}h ${minutes}m`;
  return `${minutes}m`;
};

export const AdminMetricsTab = () => {
  const [metrics, setMetrics] = useState<HardwareMetricsResponse | null>(null);
  const [provider, setProvider] = useState<string>('—');
  const [isLoading, setIsLoading] = useState(true);
  const [isRefreshing, setIsRefreshing] = useState(false);

  const loadMetrics = useCallback(async (silent = false) => {
    try {
      if (!silent) setIsRefreshing(true);
      const [metricsData, providerData] = await Promise.all([
        adminService.getHardwareMetrics(),
        adminService.getHardwareProvider(),
      ]);
      setMetrics(metricsData);
      setProvider(providerData);
    } catch (error) {
      if (!silent) {
        notify.error(
          error instanceof ApiError
            ? error.message
            : 'Não foi possível carregar as métricas de hardware.',
        );
      }
    } finally {
      setIsLoading(false);
      setIsRefreshing(false);
    }
  }, []);

  useEffect(() => {
    loadMetrics();
    const interval = setInterval(() => loadMetrics(true), 5000);
    return () => clearInterval(interval);
  }, [loadMetrics]);

  const cpuPercent = metrics ? Math.round(metrics.cpuUsagePercentage) : 0;
  const memPercent =
    metrics && metrics.totalMemoryBytes > 0
      ? Math.round((metrics.usedMemoryBytes / metrics.totalMemoryBytes) * 100)
      : 0;
  const freeMemPercent =
    metrics && metrics.totalMemoryBytes > 0
      ? Math.round((metrics.freeMemoryBytes / metrics.totalMemoryBytes) * 100)
      : 0;

  const gpu = metrics?.gpu ?? null;
  const gpuPercent = gpu ? Math.round(gpu.usagePercentage) : 0;
  const vramPercent =
    gpu && gpu.totalMemoryBytes > 0
      ? Math.round((gpu.usedMemoryBytes / gpu.totalMemoryBytes) * 100)
      : 0;

  return (
    <>
      <header className='flex flex-col justify-between gap-4 px-8 py-10 md:flex-row md:items-center'>
        <div>
          <h1 className='text-3xl font-bold'>Métricas de Performance</h1>
          <p className='text-sm italic text-neutral-500'>
            Telemetria de hardware em tempo real ({provider}).
          </p>
        </div>
        <button
          type='button'
          onClick={() => loadMetrics()}
          disabled={isRefreshing}
          className='flex items-center gap-2 self-start rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-2 text-xs font-bold uppercase tracking-widest text-neutral-300 transition hover:border-cyan-500/50 hover:text-white disabled:opacity-50 md:self-auto'
        >
          <RefreshCw
            className={`h-4 w-4 ${isRefreshing ? 'animate-spin' : ''}`}
          />
          Atualizar
        </button>
      </header>

      {isLoading && !metrics ? (
        <p className='px-8 text-sm text-neutral-500'>
          Carregando telemetria...
        </p>
      ) : (
        <>
          {/* KPIs Principais (CPU / Host) */}
          <section className='mb-6 grid grid-cols-1 gap-6 px-8 md:grid-cols-2 lg:grid-cols-4'>
            <MetricKpiCard
              label='Uso de CPU'
              value={`${cpuPercent}%`}
              valueColor={cpuPercent > 85 ? 'text-red-500' : 'text-cyan-500'}
              sub={`${metrics?.logicalProcessorCount ?? 0} núcleos lógicos`}
              subColor='text-neutral-500 font-mono'
            />
            <MetricKpiCard
              label='Memória RAM'
              value={`${memPercent}%`}
              valueColor={memPercent > 85 ? 'text-amber-500' : 'text-white'}
              sub={
                metrics
                  ? `${formatBytesToGB(metrics.usedMemoryBytes)} / ${formatBytesToGB(metrics.totalMemoryBytes)}`
                  : '—'
              }
              subColor='text-cyan-500'
            />
            <MetricKpiCard
              label='Temperatura CPU'
              value={
                metrics ? `${metrics.systemTemperature.toFixed(1)}°C` : '—'
              }
              valueColor={
                (metrics?.systemTemperature ?? 0) > 80
                  ? 'text-red-500'
                  : 'text-green-500'
              }
              sub={`Provedor: ${provider}`}
              subColor='text-neutral-500 font-mono'
            />
            <MetricKpiCard
              label='Uptime do Sistema'
              value={metrics ? formatUptime(metrics.systemUptimeSeconds) : '—'}
              sub={metrics?.osName ?? '—'}
              subColor='text-green-500'
            />
          </section>

          {/* KPIs da GPU (exibidos apenas quando o provider retorna GPU) */}
          {gpu && (
            <section className='mb-10 grid grid-cols-1 gap-6 px-8 md:grid-cols-3'>
              <MetricKpiCard
                label='Uso de GPU'
                value={`${gpuPercent}%`}
                valueColor={gpuPercent > 85 ? 'text-red-500' : 'text-cyan-500'}
                sub={gpu.name}
                subColor='text-neutral-500 font-mono'
              />
              <MetricKpiCard
                label='VRAM'
                value={`${vramPercent}%`}
                valueColor={vramPercent > 85 ? 'text-amber-500' : 'text-white'}
                sub={`${formatBytesToGB(gpu.usedMemoryBytes)} / ${formatBytesToGB(gpu.totalMemoryBytes)}`}
                subColor='text-cyan-500'
              />
              <MetricKpiCard
                label='Temperatura GPU'
                value={`${gpu.temperatureCelsius.toFixed(1)}°C`}
                valueColor={
                  gpu.temperatureCelsius > 80
                    ? 'text-red-500'
                    : 'text-green-500'
                }
                sub='NVIDIA Telemetria (nvidia-smi)'
                subColor='text-neutral-500 font-mono'
              />
            </section>
          )}

          <section className='grid grid-cols-1 gap-8 px-8 pb-12 lg:grid-cols-2'>
            <div className='rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md'>
              <h4 className='mb-8 text-sm font-bold uppercase tracking-widest text-neutral-400'>
                Saúde do Host
              </h4>
              <div className='space-y-6'>
                <MetricProgressBar
                  label='Carga de CPU'
                  value={`${cpuPercent}%`}
                  percent={cpuPercent}
                  barColor={cpuPercent > 85 ? 'bg-red-500' : 'bg-cyan-500'}
                  textColor={cpuPercent > 85 ? 'text-red-500' : 'text-cyan-500'}
                />
                <MetricProgressBar
                  label='Uso de Memória'
                  value={
                    metrics
                      ? `${formatBytesToGB(metrics.usedMemoryBytes)} / ${formatBytesToGB(metrics.totalMemoryBytes)}`
                      : '—'
                  }
                  percent={memPercent}
                  barColor={memPercent > 85 ? 'bg-amber-500' : 'bg-cyan-500'}
                  textColor={
                    memPercent > 85 ? 'text-amber-500' : 'text-cyan-500'
                  }
                />
                <MetricProgressBar
                  label='Memória Livre'
                  value={
                    metrics ? formatBytesToGB(metrics.freeMemoryBytes) : '—'
                  }
                  percent={freeMemPercent}
                  barColor='bg-green-500'
                  textColor='text-green-500'
                />

                {gpu && (
                  <>
                    <MetricProgressBar
                      label='Carga de GPU'
                      value={`${gpuPercent}%`}
                      percent={gpuPercent}
                      barColor={gpuPercent > 85 ? 'bg-red-500' : 'bg-cyan-500'}
                      textColor={
                        gpuPercent > 85 ? 'text-red-500' : 'text-cyan-500'
                      }
                    />
                    <MetricProgressBar
                      label='Uso de VRAM'
                      value={`${formatBytesToGB(gpu.usedMemoryBytes)} / ${formatBytesToGB(gpu.totalMemoryBytes)}`}
                      percent={vramPercent}
                      barColor={
                        vramPercent > 85 ? 'bg-amber-500' : 'bg-cyan-500'
                      }
                      textColor={
                        vramPercent > 85 ? 'text-amber-500' : 'text-cyan-500'
                      }
                    />
                  </>
                )}
              </div>
            </div>

            <div className='rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md'>
              <h4 className='mb-6 text-sm font-bold uppercase tracking-widest text-neutral-400'>
                Snapshot de Telemetria
              </h4>
              <div className='space-y-3 font-mono text-xs text-neutral-300'>
                <p>
                  <span className='text-neutral-500'>Sistema Operacional:</span>{' '}
                  {metrics?.osName ?? '—'}
                </p>
                <p>
                  <span className='text-neutral-500'>Provedor Ativo:</span>{' '}
                  <span className='text-cyan-400'>{provider}</span>
                </p>
                {gpu && (
                  <p>
                    <span className='text-neutral-500'>GPU Detectada:</span>{' '}
                    <span className='text-cyan-400'>{gpu.name}</span>
                  </p>
                )}
                <p>
                  <span className='text-neutral-500'>Última Atualização:</span>{' '}
                  {metrics
                    ? new Date(metrics.timestamp).toLocaleTimeString('pt-BR')
                    : '—'}
                </p>
                <p>
                  <span className='text-neutral-500'>
                    Atualização Automática:
                  </span>{' '}
                  <span className='text-green-500'>Ativa (a cada 5s)</span>
                </p>
              </div>
            </div>
          </section>
        </>
      )}
    </>
  );
};
