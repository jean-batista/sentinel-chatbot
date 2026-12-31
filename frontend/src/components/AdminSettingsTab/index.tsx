import { Cpu, Lock, Megaphone, Save } from 'lucide-react';
import { useEffect, useState } from 'react';
import { useAuth } from '../../contexts/AuthContext';
import { adminService } from '../../services/adminService';
import { ApiError } from '../../adapters/httpClient';
import { notify } from '../../adapters/notify';
import type { SystemConfigKey } from '../../interfaces/admin';

type ConfigMap = Record<SystemConfigKey, string>;

const INITIAL_CONFIGS: ConfigMap = {
  ACTIVE_MODEL: 'llama3.2',
  HARDWARE_PRIORITY: 'AUTO',
  OLLAMA_ENDPOINT: 'http://localhost:11434',
  MAINTENANCE_MODE: 'false',
  JWT_EXPIRATION_HOURS: '24',
  SYSTEM_BROADCAST_MSG: '',
};

const FALLBACK_MODELS = [
  { value: 'llama3.2', label: 'Llama 3.2 3B (Padrão)' },
  { value: 'llama3.2:1b', label: 'Llama 3.2 1B (Leve)' },
  { value: 'mistral', label: 'Mistral 7B (Avançado)' },
  { value: 'phi3:mini', label: 'Phi-3 Mini (Ultra Leve)' },
];

export const AdminSettingsTab = ({
  onNotify,
}: {
  onNotify: (msg: string) => void;
}) => {
  const { isSuperAdmin } = useAuth();
  const [configs, setConfigs] = useState<ConfigMap>(INITIAL_CONFIGS);
  const [availableModels, setAvailableModels] = useState<string[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [savingKey, setSavingKey] = useState<SystemConfigKey | null>(null);

  useEffect(() => {
    const loadConfigs = async () => {
      try {
        setIsLoading(true);
        const list = await adminService.getAllConfigs();
        setConfigs(prev => {
          const next = { ...prev };
          for (const item of list) {
            next[item.configKey] = item.configValue ?? '';
          }
          return next;
        });
      } catch (error) {
        notify.error(
          error instanceof ApiError
            ? error.message
            : 'Não foi possível carregar as configurações do sistema.',
        );
      } finally {
        setIsLoading(false);
      }
    };

    const loadModels = async () => {
      try {
        const models = await adminService.getOllamaModels();
        setAvailableModels(models);
      } catch {
        setAvailableModels([]);
      }
    };

    loadConfigs();
    loadModels();
  }, []);

  const saveConfig = async (
    key: SystemConfigKey,
    value: string,
    successMsg: string,
  ) => {
    if (!isSuperAdmin) {
      notify.warning('Apenas ROLE_SUPER_ADMIN pode alterar configurações.');
      return;
    }

    try {
      setSavingKey(key);
      await adminService.updateConfigValue(key, value);
      setConfigs(prev => ({ ...prev, [key]: value }));
      onNotify(successMsg);
    } catch (error) {
      notify.error(
        error instanceof ApiError ? error.message : `Erro ao atualizar ${key}.`,
      );
    } finally {
      setSavingKey(null);
    }
  };

  const maintenanceMode = configs.MAINTENANCE_MODE === 'true';

  const baseModelOptions =
    availableModels.length > 0
      ? availableModels.map(model => ({ value: model, label: model }))
      : FALLBACK_MODELS;

  const modelOptions = baseModelOptions.some(
    option => option.value === configs.ACTIVE_MODEL,
  )
    ? baseModelOptions
    : [
        { value: configs.ACTIVE_MODEL, label: configs.ACTIVE_MODEL },
        ...baseModelOptions,
      ].filter(option => Boolean(option.value));

  if (isLoading) {
    return (
      <p className='px-8 py-10 text-sm text-neutral-500'>
        Carregando configurações do sistema...
      </p>
    );
  }

  return (
    <>
      <header className='px-4 py-8 sm:px-8 sm:py-10'>
        <h1 className='text-2xl font-bold sm:text-3xl'>
          Configurações do Sistema
        </h1>
        <p className='text-sm text-neutral-500'>
          Gerencie o comportamento do core engine e protocolos de segurança.
        </p>
        {!isSuperAdmin && (
          <p className='mt-3 inline-block rounded-lg border border-amber-500/30 bg-amber-500/10 px-3 py-1.5 text-xs font-medium text-amber-400'>
            Modo somente leitura — alterações exigem ROLE_SUPER_ADMIN.
          </p>
        )}
      </header>

      <section className='max-w-5xl space-y-6 px-4 pb-20 sm:space-y-8 sm:px-8'>
        {/* Motor de Inteligência Local */}
        <div className='rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md'>
          <h2 className='mb-6 flex items-center gap-3 text-xl font-bold'>
            <Cpu className='h-6 w-6 text-cyan-500' />
            Motor de Inteligência Local
          </h2>
          <div className='grid gap-8 md:grid-cols-2'>
            <div>
              <label className='mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500'>
                Prioridade de Hardware
              </label>
              <select
                disabled={!isSuperAdmin || savingKey === 'HARDWARE_PRIORITY'}
                value={configs.HARDWARE_PRIORITY}
                onChange={e =>
                  saveConfig(
                    'HARDWARE_PRIORITY',
                    e.target.value,
                    'Prioridade de hardware atualizada.',
                  )
                }
                className='w-full rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none disabled:opacity-60'
              >
                <option value='AUTO'>Auto-Detectar (Recomendado)</option>
                <option value='GPU'>Apenas GPU Dedicada (NVIDIA/AMD)</option>
                <option value='NPU'>Apenas NPU (Neural Processing Unit)</option>
                <option value='CPU'>Modo CPU (Fallback)</option>
              </select>
            </div>

            <div>
              <label className='mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500'>
                Modelo Ativo (Ollama)
              </label>
              <select
                disabled={!isSuperAdmin || savingKey === 'ACTIVE_MODEL'}
                value={configs.ACTIVE_MODEL}
                onChange={e =>
                  saveConfig(
                    'ACTIVE_MODEL',
                    e.target.value,
                    'Modelo ativo atualizado.',
                  )
                }
                className='w-full rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none disabled:opacity-60'
              >
                {modelOptions.map(model => (
                  <option key={model.value} value={model.value}>
                    {model.label}
                  </option>
                ))}
              </select>
            </div>

            <div className='md:col-span-2'>
              <label className='mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500'>
                Endpoint do Ollama API
              </label>
              <div className='flex flex-col gap-3 sm:flex-row'>
                <input
                  type='text'
                  disabled={!isSuperAdmin}
                  value={configs.OLLAMA_ENDPOINT}
                  onChange={e =>
                    setConfigs(prev => ({
                      ...prev,
                      OLLAMA_ENDPOINT: e.target.value,
                    }))
                  }
                  className='flex-1 rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 font-mono text-sm text-cyan-400 focus:border-cyan-500 focus:outline-none disabled:opacity-60'
                />
                <button
                  type='button'
                  disabled={!isSuperAdmin || savingKey === 'OLLAMA_ENDPOINT'}
                  onClick={() =>
                    saveConfig(
                      'OLLAMA_ENDPOINT',
                      configs.OLLAMA_ENDPOINT.trim(),
                      'Endpoint do Ollama atualizado.',
                    )
                  }
                  className='flex cursor-pointer items-center justify-center gap-2 rounded-xl border border-neutral-700 px-5 py-3 text-xs font-bold uppercase tracking-widest transition hover:border-cyan-500 hover:bg-cyan-500/10 disabled:cursor-not-allowed disabled:opacity-50'
                >
                  <Save className='h-4 w-4' />
                  Salvar
                </button>
              </div>
            </div>
          </div>
        </div>

        {/* Segurança e Sessão (JWT) */}
        <div className='rounded-3xl border border-white/5 bg-neutral-900/70 p-5 backdrop-blur-md sm:p-8'>
          <h2 className='mb-6 flex items-center gap-3 text-lg font-bold sm:text-xl'>
            <Lock className='h-5 w-5 shrink-0 text-cyan-500 sm:h-6 sm:w-6' />
            Segurança e Sessão (JWT)
          </h2>
          <div className='grid gap-6 sm:gap-8 md:grid-cols-2'>
            <div className='min-w-0'>
              <label className='mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500'>
                Expiração do Token (Horas)
              </label>
              <div className='flex w-full min-w-0 gap-3'>
                <input
                  type='number'
                  min={1}
                  disabled={!isSuperAdmin}
                  value={configs.JWT_EXPIRATION_HOURS}
                  onChange={e =>
                    setConfigs(prev => ({
                      ...prev,
                      JWT_EXPIRATION_HOURS: e.target.value,
                    }))
                  }
                  className='min-w-0 flex-1 rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none disabled:opacity-60'
                />
                <button
                  type='button'
                  disabled={
                    !isSuperAdmin || savingKey === 'JWT_EXPIRATION_HOURS'
                  }
                  onClick={() =>
                    saveConfig(
                      'JWT_EXPIRATION_HOURS',
                      configs.JWT_EXPIRATION_HOURS,
                      'Tempo de expiração do JWT atualizado.',
                    )
                  }
                  className='shrink-0 cursor-pointer rounded-xl border border-neutral-700 px-4 py-3 text-xs font-bold uppercase tracking-widest transition hover:border-cyan-500 hover:bg-cyan-500/10 disabled:cursor-not-allowed disabled:opacity-50'
                >
                  Salvar
                </button>
              </div>
            </div>

            <div className='flex min-w-0 items-center justify-between gap-4 rounded-2xl border border-neutral-800 bg-neutral-900/50 p-4'>
              <div className='min-w-0'>
                <p className='text-sm font-bold'>Modo de Manutenção</p>
                <p className='text-[10px] uppercase text-neutral-500'>
                  Bloqueia acesso de usuários comuns
                </p>
              </div>
              <button
                type='button'
                disabled={!isSuperAdmin || savingKey === 'MAINTENANCE_MODE'}
                onClick={() =>
                  saveConfig(
                    'MAINTENANCE_MODE',
                    String(!maintenanceMode),
                    !maintenanceMode
                      ? 'Modo de manutenção ativado.'
                      : 'Modo de manutenção desativado.',
                  )
                }
                className='relative h-6 w-10 shrink-0 cursor-pointer rounded-full bg-neutral-800 transition disabled:cursor-not-allowed disabled:opacity-50'
              >
                <span
                  className={`absolute top-1 h-4 w-4 rounded-full transition-all ${
                    maintenanceMode
                      ? 'left-5 bg-cyan-500'
                      : 'left-1 bg-neutral-500'
                  }`}
                />
              </button>
            </div>
          </div>
        </div>

        {/* Aviso do Sistema (Broadcast) */}
        <div className='rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md'>
          <h2 className='mb-6 flex items-center gap-3 text-xl font-bold'>
            <Megaphone className='h-6 w-6 text-cyan-500' />
            Aviso do Sistema (Broadcast)
          </h2>
          <textarea
            disabled={!isSuperAdmin}
            value={configs.SYSTEM_BROADCAST_MSG}
            onChange={e =>
              setConfigs(prev => ({
                ...prev,
                SYSTEM_BROADCAST_MSG: e.target.value,
              }))
            }
            placeholder='Digite uma mensagem para aparecer no topo de todos os chats...'
            rows={3}
            className='w-full resize-none rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none disabled:opacity-60'
          />
          <div className='mt-4 flex justify-end'>
            <button
              type='button'
              disabled={!isSuperAdmin || savingKey === 'SYSTEM_BROADCAST_MSG'}
              onClick={() =>
                saveConfig(
                  'SYSTEM_BROADCAST_MSG',
                  configs.SYSTEM_BROADCAST_MSG.trim(),
                  'Aviso do sistema atualizado.',
                )
              }
              className='w-full cursor-pointer rounded-xl bg-cyan-600 px-8 py-2.5 text-sm font-bold text-white shadow-lg transition hover:bg-cyan-500 disabled:cursor-not-allowed disabled:opacity-50 sm:w-auto sm:py-2'
            >
              {savingKey === 'SYSTEM_BROADCAST_MSG'
                ? 'Publicando...'
                : 'Publicar Aviso'}
            </button>
          </div>
        </div>
      </section>
    </>
  );
};
