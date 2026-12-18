import { Check, Server, ShieldCheck } from 'lucide-react';
import { Footer } from '../../components/Footer';
import { Navbar } from '../../components/Navbar';
import { CardWithCircle } from '../../components/CardWithCircle';

export const Home = () => {
  return (
    <>
      <Navbar />
      <main className='flex flex-col gap-30 px-8 py-6 max-w-7xl mx-auto'>
        <section className='flex justify-between items-center mt-30'>
          {/* Chatbot com seguranca blindada */}
          <div className='max-w-xl'>
            <h1 className='text-7xl font-extrabold mb-10'>
              O Chatbot com <br />
              <span className='text-cyan-500'>Segurança Blindada.</span>
            </h1>
            <p className='text-neutral-400 text-lg mb-8'>
              Inteligência Artificial avançada com histórico imutável
              (BlackBox), criptografia de ponta (AES-256) e Llama 3.2 local para
              total privacidade dos seus segredos.
            </p>
            <div className='flex flex-row gap-6'>
              <a
                href='#'
                className='bg-cyan-600 hover:bg-cyan-500 text-white px-8 py-4 rounded-xl font-bold text-lg transition-all transform hover:scale-105 shadow-[0_0_20px_rgba(6,182,212,0.3)]'
              >
                Começar Agora
              </a>
              <a
                href='#'
                className='border border-neutral-700 hover:border-cyan-500 text-neutral-300 hover:text-cyan-400 px-8 py-4 rounded-xl font-bold text-lg transition-all'
              >
                Saiba Mais
              </a>
            </div>
          </div>
          {/* Shield icon */}
          <div className='relative flex justify-center items-center'>
            <div className='absolute w-64 h-64 bg-cyan-600/20 rounded-full blur-[100px]'></div>

            <div className='relative w-64 h-72 border-4 border-cyan-500/50 rounded-b-full rounded-t-lg flex items-center justify-center shadow-[inset_0_0_30px_rgba(6,182,212,0.2)]'>
              <div className='w-32 h-32 bg-cyan-500/10 rounded-full flex items-center justify-center border border-cyan-400/30 animate-pulse'>
                <svg
                  xmlns='http://www.w3.org/2000/svg'
                  className='h-16 w-16 text-cyan-400'
                  fill='none'
                  viewBox='0 0 24 24'
                  stroke='currentColor'
                >
                  <path
                    stroke-linecap='round'
                    stroke-linejoin='round'
                    stroke-width='2'
                    d='M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z'
                  ></path>
                </svg>
              </div>
            </div>
          </div>
        </section>
        <section className='flex flex-col gap-20 justify-center items-center'>
          {/* Recursos de elite */}
          <div className='flex flex-col items-center gap-6 max-w-4xl mx-auto'>
            <span className='text-cyan-500 font-bold uppercase'>
              Core Engine
            </span>
            <h2 className='text-6xl font-bold'>Recursos de Elite</h2>
            <p className='text-neutral-400 text-lg text-center'>
              Projetado para desenvolvedores que não abrem mão da privacidade. O
              Sentinel combina o poder da IA local com uma arquitetura de
              segurança nível bancário.
            </p>
          </div>
          {/* Cards */}
          <div className='grid grid-cols-3 gap-8'>
            <article className='feature-card bg-neutral-900/50 border border-neutral-800 p-8 rounded-2xl transition-all duration-300'>
              <div className='w-12 h-12 bg-cyan-500/10 rounded-xl flex items-center justify-center mb-6 border border-cyan-500/20'>
                <svg
                  className='w-6 h-6 text-cyan-400'
                  fill='none'
                  stroke='currentColor'
                  viewBox='0 0 24 24'
                >
                  <path
                    stroke-linecap='round'
                    stroke-linejoin='round'
                    stroke-width='2'
                    d='M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z'
                  ></path>
                </svg>
              </div>
              <h3 className='text-xl font-bold mb-3'>Criptografia AES-256</h3>
              <p className='text-neutral-400 leading-relaxed'>
                Utilizamos JPA Attribute Converters para embaralhar cada
                mensagem antes de atingir o banco de dados. Seus dados nunca são
                armazenados em texto puro.
              </p>
            </article>
            <article className='feature-card bg-neutral-900/50 border border-neutral-800 p-8 rounded-2xl transition-all duration-300'>
              <div className='w-12 h-12 bg-cyan-500/10 rounded-xl flex items-center justify-center mb-6 border border-cyan-500/20'>
                <svg
                  className='w-6 h-6 text-cyan-400'
                  fill='none'
                  stroke='currentColor'
                  viewBox='0 0 24 24'
                >
                  <path
                    stroke-linecap='round'
                    stroke-linejoin='round'
                    stroke-width='2'
                    d='M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z'
                  ></path>
                </svg>
              </div>
              <h3 className='text-xl font-bold mb-3'>Llama 3.2 Offline</h3>
              <p className='text-neutral-400 leading-relaxed'>
                Integração nativa com Ollama. O processamento ocorre na sua
                máquina (GTX 1650), garantindo que nada saia da sua rede local.
              </p>
            </article>
            <article className='feature-card bg-neutral-900/50 border border-neutral-800 p-8 rounded-2xl transition-all duration-300'>
              <div className='w-12 h-12 bg-cyan-500/10 rounded-xl flex items-center justify-center mb-6 border border-cyan-500/20'>
                <svg
                  className='w-6 h-6 text-cyan-400'
                  fill='none'
                  stroke='currentColor'
                  viewBox='0 0 24 24'
                >
                  <path
                    stroke-linecap='round'
                    stroke-linejoin='round'
                    stroke-width='2'
                    d='M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-5 5v-5z'
                  ></path>
                </svg>
              </div>
              <h3 className='text-xl font-bold mb-3'>Sessões Dinâmicas</h3>
              <p className='text-neutral-400 leading-relaxed'>
                Organize seus pensamentos com múltiplos chats. Cada conversa
                possui seu próprio UUID único e histórico persistente no
                Postgres.
              </p>
            </article>
            <article className='feature-card bg-neutral-900/50 border border-neutral-800 p-8 rounded-2xl transition-all duration-300'>
              <div className='w-12 h-12 bg-cyan-500/10 rounded-xl flex items-center justify-center mb-6 border border-cyan-500/20'>
                <svg
                  className='w-6 h-6 text-cyan-400'
                  fill='none'
                  stroke='currentColor'
                  viewBox='0 0 24 24'
                >
                  <path
                    stroke-linecap='round'
                    stroke-linejoin='round'
                    stroke-width='2'
                    d='M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16'
                  ></path>
                </svg>
              </div>
              <h3 className='text-xl font-bold mb-3'>BlackBox Persistence</h3>
              <p className='text-neutral-400 leading-relaxed'>
                Lógica de Soft Delete avançada. Desative chats ou usuários
                mantendo a integridade referencial e auditoria total do sistema.
              </p>
            </article>
            <article className='feature-card bg-neutral-900/50 border border-neutral-800 p-8 rounded-2xl transition-all duration-300'>
              <div className='w-12 h-12 bg-cyan-500/10 rounded-xl flex items-center justify-center mb-6 border border-cyan-500/20'>
                <svg
                  className='w-6 h-6 text-cyan-400'
                  fill='none'
                  stroke='currentColor'
                  viewBox='0 0 24 24'
                >
                  <path
                    stroke-linecap='round'
                    stroke-linejoin='round'
                    stroke-width='2'
                    d='M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0zm6 3a2 2 0 11-4 0 2 2 0 014 0zM7 10a2 2 0 11-4 0 2 2 0 014 0z'
                  ></path>
                </svg>
              </div>
              <h3 className='text-xl font-bold mb-3'>Gestão de Níveis</h3>
              <p className='text-neutral-400 leading-relaxed'>
                Controle de acesso baseado em Roles (ADMIN/USER). Segurança
                granular para endpoints e gerenciamento de permissões.
              </p>
            </article>
            <article className='feature-card bg-neutral-900/50 border border-neutral-800 p-8 rounded-2xl transition-all duration-300'>
              <div className='w-12 h-12 bg-cyan-500/10 rounded-xl flex items-center justify-center mb-6 border border-cyan-500/20'>
                <svg
                  className='w-6 h-6 text-cyan-400'
                  fill='none'
                  stroke='currentColor'
                  viewBox='0 0 24 24'
                >
                  <path
                    stroke-linecap='round'
                    stroke-linejoin='round'
                    stroke-width='2'
                    d='M10 20l4-16m4 4l4 4-4 4M6 16l-4-4 4-4'
                  ></path>
                </svg>
              </div>
              <h3 className='text-xl font-bold mb-3'>Spring Boot 3.3+</h3>
              <p className='text-neutral-400 leading-relaxed'>
                Backend robusto em Java, utilizando as melhores práticas de
                Clean Code, DTOs, e validações sintáticas com Jakarta
                Validation.
              </p>
            </article>
          </div>
        </section>
        <section className='flex flex-col gap-20 items-center'>
          {/* Nosso protocolo principal */}
          <div className='flex flex-col items-center gap-6 mx-auto'>
            <div className='w-fit inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-500/10 border border-cyan-500/20 text-cyan-400 text-xs font-bold uppercase tracking-widest'>
              <span className='relative flex h-2 w-2'>
                <span className='animate-ping absolute inline-flex h-full w-full rounded-full bg-cyan-400 opacity-75'></span>
                <span className='relative inline-flex rounded-full h-2 w-2 bg-cyan-500'></span>
              </span>
              Sistemas Ativos
            </div>
            <h2 className='text-6xl text-center'>
              Sua Privacidade é o <br />
              <span className='text-cyan-500 font-bold'>
                Nosso Protocolo Principal.
              </span>
            </h2>
            <p className='max-w-2xl text-neutral-400 text-lg text-center'>
              No Sentinel, segurança não é um "recurso adicional". É a fundação
              sobre a qual cada linha de código foi escrita.
            </p>
          </div>
          {/* Criptografia em repouso */}
          <div className='flex flex-row gap-10'>
            <div className='flex flex-col gap-5 max-w-xl mx-auto'>
              <h3 className='text-3xl font-bold'>
                <ShieldCheck className='inline mr-3' color='cyan' />
                Criptografia em Repouso (AES-256)
              </h3>
              <p className='text-neutral-400'>
                Utilizamos o algoritmo AES-256 GCM para proteger suas mensagens
                no banco de dados. Através de JPA Attribute Converters, o
                conteúdo é cifrado antes de ser gravado no PostgreSQL.{' '}
              </p>
              <ul className='flex flex-col gap-5'>
                <li>
                  <Check className='inline mr-3' color='cyan' />
                  <span>
                    Zero-Knowledge: Nem mesmo os DBAs conseguem ler o conteúdo
                    das mensagens.
                  </span>
                </li>
                <li>
                  <Check className='inline mr-3' color='cyan' />
                  <span>
                    Chaves dinâmicas armazenadas em variáveis de ambiente
                    seguras.
                  </span>
                </li>
              </ul>
            </div>
            <div className='relative bg-neutral-900 border border-neutral-800 rounded-2xl p-8 overflow-hidden group'>
              <div className='scan-line'></div>
              <div className='space-y-4 font-mono text-sm opacity-50 select-none'>
                <div className='text-cyan-500'>
                  INSERT INTO chat_messages (id, content) VALUES
                </div>
                <div className='text-neutral-500'>
                  ('550e8400-e29b', 'U2FsdGVkX19pYm67+o0m8...');
                </div>
                <div className='text-neutral-500'>
                  ('a3c0f2d4-110a', 'aH7G1+asJ8Kll92mZ0Wp...');
                </div>
                <div className='text-neutral-500'>
                  ('99b2e1e0-c8f2', 'qW9Z2+ksL0Poo11mX8Rt...');
                </div>
              </div>
              <div className='absolute inset-0 flex items-center justify-center bg-neutral-900/60 opacity-0 group-hover:opacity-100 transition-opacity'>
                <span className='text-cyan-400 font-bold tracking-tighter border border-cyan-400 px-4 py-2 rounded uppercase italic'>
                  Encrypted Data
                </span>
              </div>
            </div>
          </div>
          {/* Soberania total de dados */}
          <div className='w-full flex flex-row justify-between'>
            <div className='flex justify-center items-center ml-50'>
              <div className='order-2 flex justify-center'>
                <div className='relative w-64 h-64 border-2 border-dashed border-neutral-800 rounded-full flex items-center justify-center'>
                  <div className='w-48 h-48 border-2 border-cyan-500/30 rounded-full flex items-center justify-center animate-[spin_10s_linear_infinite]'>
                    <div className='w-4 h-4 bg-cyan-500 rounded-full absolute -top-2'></div>
                  </div>
                  <div className='absolute flex flex-col items-center'>
                    <svg
                      className='w-16 h-16 text-cyan-500 mb-2'
                      fill='none'
                      stroke='currentColor'
                      viewBox='0 0 24 24'
                    >
                      <path
                        stroke-linecap='round'
                        stroke-linejoin='round'
                        stroke-width='2'
                        d='M13 10V3L4 14h7v7l9-11h-7z'
                      ></path>
                    </svg>
                    <span className='text-xs font-bold text-neutral-500 uppercase tracking-widest'>
                      Local GPU
                    </span>
                  </div>
                </div>
              </div>
            </div>
            <div className='flex flex-col gap-5 max-w-xl'>
              <h3 className='text-2xl font-bold'>
                <Server className='inline mr-3' color='cyan' />
                Soberania Total de Dados
              </h3>
              <p className='text-neutral-400'>
                Diferente de outras soluções de IA, o Sentinel não envia seus
                dados para a nuvem. O processamento acontece via{' '}
                <span className='font-bold'>Ollama</span> diretamente na sua
                infraestrutura.
              </p>
              <div className='p-6 bg-neutral-900/80 border border-neutral-800 rounded-xl'>
                <h4 className='font-bold mb-2 text-white'>
                  Modelo: Llama 3.2 1B/3B
                </h4>
                <div className='w-full bg-neutral-800 h-2 rounded-full mb-2'>
                  <div className='bg-cyan-500 h-2 rounded-full w-full'></div>
                </div>
                <p className='text-xs text-neutral-500 uppercase font-bold tracking-widest'>
                  Infraestrutura: Localhost Processed
                </p>
              </div>
            </div>
          </div>
        </section>
        <section className='flex flex-col items-center gap-20 mb-20'>
          {/* The origin */}
          <div className='w-2/3 mx-auto'>
            <span className='text-cyan-500 font-bold uppercase block mb-6'>
              The Origin
            </span>
            <h2 className='text-6xl font-bold mb-6'>
              Privacidade não é opcional, é um{' '}
              <span className='text-cyan-500'>Direito</span>.
            </h2>
            <p className='text-neutral-400 text-lg mb-6'>
              O Sentinel nasceu de uma necessidade simples: por que precisamos
              sacrificar nossa privacidade para usar a inteligência artificial?
              Em um mundo onde dados são o novo petróleo, decidimos construir
              uma <strong>BlackBox</strong> (Caixa Preta).
            </p>
            <p className='text-neutral-400 text-lg'>
              Nosso objetivo é fornecer uma interface de conversação onde o
              usuário é o único dono das suas palavras. Através de processamento
              local e criptografia de nível militar, garantimos que suas ideias
              permaneçam exatamente onde devem: com você.
            </p>
          </div>
          {/* Stack tecnologico */}
          <div className='px-8 py-16 bg-neutral-900/30 border-y border-white/5'>
            <h3 className='text-center text-2xl font-bold mb-12'>
              O Stack Tecnológico
            </h3>
            <div className='flex flex-wrap justify-center gap-4 max-w-4xl mx-auto'>
              <CardWithCircle content='Spring Boot 3' color='green' />
              <CardWithCircle content='React + Tailwind' color='blue' />
              <CardWithCircle content='Ollama / Llama 3.2' color='cyan' />
              <CardWithCircle content='PostgreSQL' color='indigo' />
              <CardWithCircle content='Flyway Migrations' color='orange' />
              <CardWithCircle content='AES-256 GCM' color='red' />
            </div>
          </div>
          {/* Desenvolvimento academico */}
          <div className='flex flex-row justify-center align-middle gap-20'>
            <div className='bg-neutral-900/50 p-10 rounded-3xl border border-neutral-800 w-1/2'>
              <h3 className='text-2xl font-bold mb-4'>O Conceito BlackBox</h3>
              <p className='text-neutral-400'>
                Assim como a caixa preta de uma aeronave, o Sentinel é projetado
                para resistir. Mesmo em cenários de comprometimento de servidor,
                os dados em repouso permanecem cifrados, garantindo a
                imutabilidade e o sigilo do histórico de chat.
              </p>
            </div>
            <div className='w-1/2 flex flex-col justify-center align-middle'>
              <h3 className='text-2xl font-bold mb-4'>
                Desenvolvimento Acadêmico
              </h3>
              <p className='text-neutral-400 mb-4'>
                Este projeto é o resultado de estudos intensivos em sistemas
                distribuídos, segurança da informação e integração de modelos de
                linguagem (LLMs) em ambientes on-premise.{' '}
              </p>
              <div className='flex items-center gap-4'>
                <div className='w-12 h-12 bg-neutral-800 rounded-full border border-neutral-700 flex items-center justify-center'>
                  <svg
                    className='w-6 h-6 text-neutral-400'
                    fill='currentColor'
                    viewBox='0 0 24 24'
                  >
                    <path d='M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z'></path>
                  </svg>
                </div>
                <div className='text-sm'>
                  <p className='font-bold text-white'>Jean</p>
                  <p className='text-neutral-500'>
                    Software Developer &amp; Security Enthusiast
                  </p>
                </div>
              </div>
            </div>
          </div>
        </section>
      </main>
      <Footer />
    </>
  );
};
