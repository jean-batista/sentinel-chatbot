import { Link } from "react-router-dom";
import { Check, Cpu, Lock, MessageSquare, Server, ShieldCheck, Trash2, Users } from "lucide-react";
import { CardWithCircle } from "../../components/CardWithCircle";

export const Home = () => {
  return (
    <main className="mx-auto flex max-w-7xl flex-col gap-30 px-8 py-6">
        {/* 1. SEÇÃO HERO */}
        <section className="mt-30 flex flex-col items-center justify-between gap-12 md:flex-row">
          {/* Chatbot com segurança blindada */}
          <div className="max-w-xl">
            <h1 className="mb-10 text-5xl font-extrabold leading-tight md:text-7xl">
              O Chatbot com <br />
              <span className="text-cyan-500">Segurança Blindada.</span>
            </h1>
            <p className="mb-8 text-lg leading-relaxed text-neutral-400">
              Inteligência Artificial avançada com histórico imutável (BlackBox),
              criptografia de ponta (AES-256) e Llama 3.2 local para total
              privacidade dos seus segredos.
            </p>
            <div className="flex flex-col gap-4 sm:flex-row sm:gap-6">
              <Link
                to="/register"
                className="transform rounded-xl bg-cyan-600 px-8 py-4 text-center text-lg font-bold text-white shadow-[0_0_20px_rgba(6,182,212,0.3)] transition-all hover:scale-105 hover:bg-cyan-500"
              >
                Começar Agora
              </Link>
              <a
                href="#recursos"
                className="rounded-xl border border-neutral-700 px-8 py-4 text-center text-lg font-bold text-neutral-300 transition-all hover:border-cyan-500 hover:text-cyan-400"
              >
                Saiba Mais
              </a>
            </div>
          </div>

          {/* Shield icon */}
          <div className="relative flex items-center justify-center">
            <div className="absolute h-64 w-64 rounded-full bg-cyan-600/20 blur-[100px]" />

            <div className="relative flex h-72 w-64 items-center justify-center rounded-b-full rounded-t-lg border-4 border-cyan-500/50 shadow-[inset_0_0_30px_rgba(6,182,212,0.2)]">
              <div className="flex h-32 w-32 animate-pulse items-center justify-center rounded-full border border-cyan-400/30 bg-cyan-500/10">
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  className="h-16 w-16 text-cyan-400"
                  fill="none"
                  viewBox="0 0 24 24"
                  stroke="currentColor"
                >
                  <path
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    strokeWidth="2"
                    d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z"
                  />
                </svg>
              </div>
            </div>
          </div>
        </section>

        {/* 2. SEÇÃO RECURSOS */}
        <section
          id="recursos"
          className="flex flex-col items-center justify-center gap-20 pt-10"
        >
          {/* Recursos de elite */}
          <div className="mx-auto flex max-w-4xl flex-col items-center gap-6">
            <span className="font-bold uppercase tracking-widest text-cyan-500">
              Core Engine
            </span>
            <h2 className="text-center text-4xl font-bold md:text-6xl">
              Recursos de Elite
            </h2>
            <p className="text-center text-lg text-neutral-400">
              Projetado para desenvolvedores que não abrem mão da privacidade. O
              Sentinel combina o poder da IA local com uma arquitetura de
              segurança nível bancário.
            </p>
          </div>

          {/* Cards */}
          <div className="grid grid-cols-1 gap-8 md:grid-cols-2 lg:grid-cols-3">
            <article className="feature-card rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8 transition-all duration-300">
              <div className="mb-6 flex h-12 w-12 items-center justify-center rounded-xl border border-cyan-500/20 bg-cyan-500/10">
                <Lock className="h-6 w-6 text-cyan-400" />
              </div>
              <h3 className="mb-3 text-xl font-bold">Criptografia AES-256</h3>
              <p className="leading-relaxed text-neutral-400">
                Utilizamos JPA Attribute Converters para embaralhar cada
                mensagem antes de atingir o banco de dados. Seus dados nunca são
                armazenados em texto puro.
              </p>
            </article>

            <article className="feature-card rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8 transition-all duration-300">
              <div className="mb-6 flex h-12 w-12 items-center justify-center rounded-xl border border-cyan-500/20 bg-cyan-500/10">
                <Cpu className="h-6 w-6 text-cyan-400" />
              </div>
              <h3 className="mb-3 text-xl font-bold">Llama 3.2 Offline</h3>
              <p className="leading-relaxed text-neutral-400">
                Integração nativa com Ollama. O processamento ocorre na sua
                máquina local, garantindo que nada saia da sua rede privada.
              </p>
            </article>

            <article className="feature-card rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8 transition-all duration-300">
              <div className="mb-6 flex h-12 w-12 items-center justify-center rounded-xl border border-cyan-500/20 bg-cyan-500/10">
                <MessageSquare className="h-6 w-6 text-cyan-400" />
              </div>
              <h3 className="mb-3 text-xl font-bold">Sessões Dinâmicas</h3>
              <p className="leading-relaxed text-neutral-400">
                Organize seus pensamentos com múltiplos chats. Cada conversa
                possui seu próprio UUID único e histórico persistente no
                Postgres.
              </p>
            </article>

            <article className="feature-card rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8 transition-all duration-300">
              <div className="mb-6 flex h-12 w-12 items-center justify-center rounded-xl border border-cyan-500/20 bg-cyan-500/10">
                <Trash2 className="h-6 w-6 text-cyan-400" />
              </div>
              <h3 className="mb-3 text-xl font-bold">BlackBox Persistence</h3>
              <p className="leading-relaxed text-neutral-400">
                Lógica de Soft Delete avançada. Desative chats ou usuários
                mantendo a integridade referencial e auditoria total do sistema.
              </p>
            </article>

            <article className="feature-card rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8 transition-all duration-300">
              <div className="mb-6 flex h-12 w-12 items-center justify-center rounded-xl border border-cyan-500/20 bg-cyan-500/10">
                <Users className="h-6 w-6 text-cyan-400" />
              </div>
              <h3 className="mb-3 text-xl font-bold">Gestão de Níveis</h3>
              <p className="leading-relaxed text-neutral-400">
                Controle de acesso baseado em Roles (USER/ADMIN/SUPER_ADMIN).
                Segurança granular para endpoints e gerenciamento de permissões.
              </p>
            </article>

            <article className="feature-card rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8 transition-all duration-300">
              <div className="mb-6 flex h-12 w-12 items-center justify-center rounded-xl border border-cyan-500/20 bg-cyan-500/10">
                <Server className="h-6 w-6 text-cyan-400" />
              </div>
              <h3 className="mb-3 text-xl font-bold">Spring Boot 3</h3>
              <p className="leading-relaxed text-neutral-400">
                Backend robusto em Java, utilizando as melhores práticas de
                Clean Code, DTOs e validações sintáticas com Jakarta Validation.
              </p>
            </article>
          </div>
        </section>

        {/* 3. SEÇÃO SEGURANÇA */}
        <section
          id="seguranca"
          className="flex flex-col items-center justify-center gap-16 border-y border-white/5 py-20"
        >
          <div className="mx-auto max-w-4xl text-center">
            <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-cyan-500/20 bg-cyan-500/10 px-3 py-1 text-xs font-bold uppercase tracking-widest text-cyan-400">
              <ShieldCheck className="h-4 w-4" />
              Sistemas Ativos
            </div>
            <h2 className="mb-6 text-4xl font-extrabold leading-tight md:text-6xl">
              Sua Privacidade é o <br />
              <span className="text-cyan-500">Nosso Protocolo Principal.</span>
            </h2>
            <p className="mx-auto max-w-2xl text-lg leading-relaxed text-neutral-400">
              No Sentinel, segurança não é um recurso adicional. É a fundação
              sobre a qual cada linha de código foi escrita.
            </p>
          </div>

          <div className="grid w-full grid-cols-1 items-center gap-12 md:grid-cols-2">
            <div>
              <h3 className="mb-6 flex items-center gap-3 text-3xl font-bold">
                <ShieldCheck className="h-8 w-8 text-cyan-500" />
                Criptografia em Repouso
              </h3>
              <p className="mb-6 leading-relaxed text-neutral-400">
                Utilizamos o algoritmo <strong>AES-256</strong> para proteger
                suas mensagens no banco de dados. Através de JPA Attribute
                Converters, o conteúdo é cifrado antes de ser gravado no
                PostgreSQL.
              </p>
              <ul className="space-y-4">
                <li className="flex items-start gap-3">
                  <Check className="mt-0.5 h-5 w-5 shrink-0 text-cyan-500" />
                  <span className="text-neutral-300">
                    Zero-Knowledge: Nem mesmo os DBAs conseguem ler o conteúdo
                    das mensagens.
                  </span>
                </li>
                <li className="flex items-start gap-3">
                  <Check className="mt-0.5 h-5 w-5 shrink-0 text-cyan-500" />
                  <span className="text-neutral-300">
                    Chaves dinâmicas armazenadas em variáveis de ambiente
                    seguras.
                  </span>
                </li>
              </ul>
            </div>

            <div className="group relative overflow-hidden rounded-2xl border border-neutral-800 bg-neutral-900 p-8">
              <div className="scan-line" />
              <div className="select-none space-y-4 font-mono text-sm opacity-60">
                <div className="text-cyan-500">
                  INSERT INTO chat_messages (id, content) VALUES
                </div>
                <div className="text-neutral-500">
                  (&apos;550e8400-e29b&apos;, &apos;U2FsdGVkX19pYm67+o0m8...&apos;);
                </div>
                <div className="text-neutral-500">
                  (&apos;a3c0f2d4-110a&apos;, &apos;aH7G1+asJ8Kll92mZ0Wp...&apos;);
                </div>
                <div className="text-neutral-500">
                  (&apos;99b2e1e0-c8f2&apos;, &apos;qW9Z2+ksL0Poo11mX8Rt...&apos;);
                </div>
              </div>
              <div className="absolute inset-0 flex items-center justify-center bg-neutral-900/60 opacity-0 transition-opacity group-hover:opacity-100">
                <span className="rounded border border-cyan-400 px-4 py-2 font-bold italic uppercase tracking-tighter text-cyan-400">
                  Encrypted Data
                </span>
              </div>
            </div>
          </div>
        </section>

        {/* 4. SEÇÃO SOBRE */}
        <section id="sobre" className="pb-20 pt-10">
          <div className="mx-auto mb-16 max-w-4xl text-center">
            <span className="mb-4 block text-sm font-bold uppercase tracking-widest text-cyan-500">
              The Origin
            </span>
            <h2 className="mb-8 text-4xl font-extrabold leading-tight md:text-6xl">
              Privacidade não é opcional, <br />é um{" "}
              <span className="text-cyan-500">Direito.</span>
            </h2>
            <p className="mx-auto max-w-2xl text-lg leading-relaxed text-neutral-400">
              O Sentinel nasceu de uma necessidade simples: por que precisamos
              sacrificar nossa privacidade para usar a inteligência artificial?
              Construímos uma <strong>BlackBox</strong> onde você é o único dono
              das suas palavras.
            </p>
          </div>

          <div className="grid grid-cols-1 gap-12 md:grid-cols-2">
            <div className="rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8">
              <h3 className="mb-2 text-2xl font-bold">O Stack Tecnológico</h3>
              <p className="mb-6 text-neutral-400">
                Arquitetura moderna e resiliente
              </p>
              <div className="mt-4 flex flex-wrap gap-3">
                <CardWithCircle content="Spring Boot 3" color="green" />
                <CardWithCircle content="React + Tailwind" color="blue" />
                <CardWithCircle content="Ollama Llama 3.2" color="cyan" />
                <CardWithCircle content="PostgreSQL" color="indigo" />
              </div>
            </div>

            <div className="flex flex-col justify-center">
              <h3 className="mb-4 text-2xl font-bold">
                Desenvolvimento e Arquitetura
              </h3>
              <p className="mb-6 leading-relaxed text-neutral-400">
                Este projeto é o resultado de estudos intensivos em sistemas
                distribuídos, segurança da informação e integração de modelos de
                linguagem (LLMs) on-premise com o ecossistema Spring.
              </p>
              <div className="flex items-center gap-4">
                <div className="flex h-12 w-12 items-center justify-center rounded-full border border-neutral-700 bg-neutral-800">
                  <span className="text-xl font-bold text-neutral-400">J</span>
                </div>
                <div className="text-sm">
                  <p className="font-bold text-white">Jean Batista</p>
                  <p className="text-neutral-500">
                    Software Developer &amp; Security Enthusiast
                  </p>
                </div>
              </div>
            </div>
          </div>
        </section>
      </main>
  );
};