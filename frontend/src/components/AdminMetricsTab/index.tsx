import { TELEMETRY_LOGS, TRAFFIC_BARS } from "../../mock/admin";

export const AdminMetricsTab = () => (
  <>
    <header className="px-8 py-10">
      <h1 className="text-3xl font-bold">Métricas de Performance</h1>
      <p className="text-sm italic text-neutral-500">
        Análise de tráfego e telemetria da IA em tempo real.
      </p>
    </header>

    <section className="mb-10 grid grid-cols-1 gap-6 px-8 md:grid-cols-2 lg:grid-cols-4">
      {[
        { label: "Mensagens Totais", value: "42.851", sub: "+12% vs ontem", subColor: "text-green-500" },
        { label: "Tempo Médio de Resposta", value: "1.8s", valueColor: "text-cyan-500", sub: "Llama 3.2 3B @ GTX 1650", subColor: "text-neutral-500 font-mono" },
        { label: "Conversas Ativas", value: "158", sub: "UUIDs únicos em memória", subColor: "text-cyan-500" },
        { label: "Criptografia em Uso", value: "100%", sub: "AES-256 GCM Verified", subColor: "text-green-500" },
      ].map((kpi) => (
        <div
          key={kpi.label}
          className="rounded-3xl border border-white/5 bg-neutral-900/70 p-6 backdrop-blur-md"
        >
          <p className="mb-1 text-[10px] font-bold uppercase tracking-widest text-neutral-500">
            {kpi.label}
          </p>
          <h3 className={`text-3xl font-bold ${kpi.valueColor ?? "text-white"}`}>
            {kpi.value}
          </h3>
          <p className={`mt-2 text-xs font-bold ${kpi.subColor}`}>{kpi.sub}</p>
        </div>
      ))}
    </section>

    <section className="grid grid-cols-1 gap-8 px-8 pb-8 lg:grid-cols-2">
      <div className="rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md">
        <h4 className="mb-8 text-sm font-bold uppercase tracking-widest text-neutral-400">
          Fluxo de Dados (Últimas 24h)
        </h4>
        <div className="flex h-48 items-end justify-between gap-2">
          {TRAFFIC_BARS.map((height, idx) => (
            <div
              key={idx}
              className={`w-full rounded-t-lg transition-all duration-700 ${
                idx === 2
                  ? "bg-cyan-600 shadow-[0_0_15px_rgba(6,182,212,0.4)]"
                  : "bg-neutral-800"
              }`}
              style={{ height: `${height}%` }}
            />
          ))}
        </div>
        <div className="mt-4 flex justify-between text-[10px] font-bold uppercase text-neutral-600">
          <span>00:00</span>
          <span>08:00</span>
          <span>16:00</span>
          <span>23:59</span>
        </div>
      </div>

      <div className="rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md">
        <h4 className="mb-8 text-sm font-bold uppercase tracking-widest text-neutral-400">
          Saúde do Modelo (Llama 3.2)
        </h4>
        <div className="space-y-6">
          {[
            { label: "Uso de GPU (GTX 1650)", value: "84%", width: "w-[84%]", color: "bg-cyan-500", text: "text-cyan-500" },
            { label: "Consumo de VRAM", value: "3.2GB / 4GB", width: "w-[78%]", color: "bg-cyan-500", text: "text-cyan-500" },
            { label: "Tokens por Segundo (t/s)", value: "24 t/s (Estável)", width: "w-[92%]", color: "bg-green-500", text: "text-green-500" },
          ].map((bar) => (
            <div key={bar.label}>
              <div className="mb-2 flex justify-between text-xs">
                <span className="font-bold text-neutral-400">{bar.label}</span>
                <span className={`font-bold ${bar.text}`}>{bar.value}</span>
              </div>
              <div className="h-2 w-full overflow-hidden rounded-full bg-neutral-900">
                <div className={`h-full ${bar.width} ${bar.color}`} />
              </div>
            </div>
          ))}
        </div>
      </div>
    </section>

    <section className="px-8 pb-12">
      <div className="rounded-3xl border border-white/5 bg-neutral-900/70 p-8 backdrop-blur-md">
        <h4 className="mb-6 text-sm font-bold uppercase tracking-widest text-neutral-400">
          Logs de Telemetria Recentes
        </h4>
        <div className="space-y-2 font-mono text-[11px] opacity-75">
          {TELEMETRY_LOGS.map((log, i) => (
            <p key={i}>
              <span className="text-neutral-500">[{log.time}]</span>{" "}
              <span className={log.color}>{log.level}:</span> {log.message}
            </p>
          ))}
        </div>
      </div>
    </section>
  </>
);