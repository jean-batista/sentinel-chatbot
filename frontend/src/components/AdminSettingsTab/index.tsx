import { Cpu, Megaphone, Lock } from "lucide-react";
import { useState } from "react";

export const AdminSettingsTab = ({ onNotify }: { onNotify: (msg: string) => void }) => {
  const [maintenanceMode, setMaintenanceMode] = useState(false);
  const [auditLogs, setAuditLogs] = useState(true);
  const [broadcast, setBroadcast] = useState("");

  return (
    <>
      <header className="px-8 py-10">
        <h1 className="text-3xl font-bold">Configurações do Sistema</h1>
        <p className="text-sm text-neutral-500">
          Gerencie o comportamento do core engine e protocolos de segurança.
        </p>
      </header>

      <section className="max-w-5xl space-y-8 px-8 pb-20">
        <div className="rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md">
          <h2 className="mb-6 flex items-center gap-3 text-xl font-bold">
            <Cpu className="h-6 w-6 text-cyan-500" />
            Motor de Inteligência Local
          </h2>
          <div className="grid gap-8 md:grid-cols-2">
            <div>
              <label className="mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500">
                Prioridade de Hardware
              </label>
              <select className="w-full rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none">
                <option>Auto-Detectar (Recomendado)</option>
                <option>Apenas GPU Dedicada (NVIDIA/AMD)</option>
                <option>Apenas NPU (Neural Processing Unit)</option>
                <option>Modo CPU (Fallback)</option>
              </select>
            </div>
            <div>
              <label className="mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500">
                Modelo Ativo (Ollama)
              </label>
              <select className="w-full rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none">
                <option>Llama 3.2 3B (Padrão)</option>
                <option>Llama 3.2 1B (Leve)</option>
                <option>Mistral 7B (Avançado)</option>
                <option>Phi-3 Mini (Ultra Leve)</option>
              </select>
            </div>
            <div className="md:col-span-2">
              <label className="mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500">
                Endpoint do Ollama API
              </label>
              <input
                type="text"
                defaultValue="http://localhost:11434"
                className="w-full rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 font-mono text-sm text-cyan-400 focus:border-cyan-500 focus:outline-none"
              />
            </div>
          </div>
        </div>

        <div className="rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md">
          <h2 className="mb-6 flex items-center gap-3 text-xl font-bold">
            <Lock className="h-6 w-6 text-cyan-500" />
            Segurança e Sessão (JWT)
          </h2>
          <div className="grid gap-8 md:grid-cols-2">
            <div>
              <label className="mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500">
                Expiração do Token (Horas)
              </label>
              <input
                type="number"
                defaultValue={24}
                className="w-full rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none"
              />
            </div>
            <div>
              <label className="mb-2 ml-1 block text-[10px] font-bold uppercase tracking-widest text-neutral-500">
                Rotação de Chaves AES-256
              </label>
              <button
                type="button"
                onClick={() => onNotify("Novo segredo AES-256 gerado (simulação).")}
                className="w-full cursor-pointer rounded-xl border border-neutral-700 py-3 text-xs font-bold uppercase tracking-widest transition hover:border-cyan-500 hover:bg-cyan-500/10"
              >
                Gerar Novo Segredo
              </button>
            </div>
            {[
              { label: "Modo de Manutenção", desc: "Bloqueia acesso de usuários comuns", checked: maintenanceMode, toggle: () => setMaintenanceMode((v) => !v) },
              { label: "Logs de Auditoria Full", desc: "Registra todas as ações de Admin", checked: auditLogs, toggle: () => setAuditLogs((v) => !v) },
            ].map((item) => (
              <div
                key={item.label}
                className="flex items-center justify-between rounded-2xl border border-neutral-800 bg-neutral-900/50 p-4"
              >
                <div>
                  <p className="text-sm font-bold">{item.label}</p>
                  <p className="text-[10px] uppercase text-neutral-500">{item.desc}</p>
                </div>
                <button
                  type="button"
                  onClick={item.toggle}
                  className="relative h-6 w-10 cursor-pointer rounded-full bg-neutral-800 transition"
                >
                  <span
                    className={`absolute top-1 h-4 w-4 rounded-full transition-all ${
                      item.checked ? "left-5 bg-cyan-500" : "left-1 bg-neutral-500"
                    }`}
                  />
                </button>
              </div>
            ))}
          </div>
        </div>

        <div className="rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md">
          <h2 className="mb-6 flex items-center gap-3 text-xl font-bold">
            <Megaphone className="h-6 w-6 text-cyan-500" />
            Aviso do Sistema (Broadcast)
          </h2>
          <textarea
            value={broadcast}
            onChange={(e) => setBroadcast(e.target.value)}
            placeholder="Digite uma mensagem para aparecer no topo de todos os chats..."
            rows={3}
            className="w-full resize-none rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-3 text-sm focus:border-cyan-500 focus:outline-none"
          />
          <div className="mt-4 flex justify-end">
            <button
              type="button"
              onClick={() => {
                if (!broadcast.trim()) return;
                onNotify("Aviso publicado para todos os chats (mock).");
                setBroadcast("");
              }}
              className="cursor-pointer rounded-xl bg-cyan-600 px-8 py-2 text-sm font-bold text-white shadow-lg transition hover:bg-cyan-500"
            >
              Publicar Aviso
            </button>
          </div>
        </div>
      </section>
    </>
  );
};