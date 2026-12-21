import { Link } from 'react-router-dom';
import { Check, Lock, ShieldCheck } from 'lucide-react';
import { CardWithCircle } from '../../components/CardWithCircle';
import { FeatureCard } from '../../components/FeatureCard';
import { SectionHeader } from '../../components/SectionHeader';
import {
  LANDING_FEATURES,
  SECURITY_HIGHLIGHTS,
  TECH_STACK,
} from '../../mock/landing';

export const Home = () => {
  return (
    <main className='mx-auto flex max-w-7xl flex-col gap-30 px-8 py-6'>
      {/* 1. SEÇÃO HERO */}
      <section className='mt-30 flex flex-col items-center justify-between gap-12 md:flex-row'>
        <div className='max-w-xl'>
          <h1 className='mb-10 text-5xl font-extrabold leading-tight md:text-7xl'>
            O Chatbot com <br />
            <span className='text-cyan-500'>Segurança Blindada.</span>
          </h1>
          <p className='mb-8 text-lg leading-relaxed text-neutral-400'>
            Inteligência Artificial avançada com histórico imutável (BlackBox),
            criptografia de ponta (AES-256) e Llama 3.2 local para total
            privacidade dos seus segredos.
          </p>
          <div className='flex flex-col gap-4 sm:flex-row sm:gap-6'>
            <Link
              to='/register'
              className='transform rounded-xl bg-cyan-600 px-8 py-4 text-center text-lg font-bold text-white shadow-[0_0_20px_rgba(6,182,212,0.3)] transition-all hover:scale-105 hover:bg-cyan-500'
            >
              Começar Agora
            </Link>
            <a
              href='#recursos'
              className='rounded-xl border border-neutral-700 px-8 py-4 text-center text-lg font-bold text-neutral-300 transition-all hover:border-cyan-500 hover:text-cyan-400'
            >
              Saiba Mais
            </a>
          </div>
        </div>

        {/* Shield icon */}
        <div className='relative flex items-center justify-center'>
          <div className='absolute h-64 w-64 rounded-full bg-cyan-600/20 blur-[100px]' />
          <div className='relative flex h-72 w-64 items-center justify-center rounded-b-full rounded-t-lg border-4 border-cyan-500/50 shadow-[inset_0_0_30px_rgba(6,182,212,0.2)]'>
            <div className='flex h-32 w-32 animate-pulse items-center justify-center rounded-full border border-cyan-400/30 bg-cyan-500/10'>
              <Lock className='h-16 w-16 text-cyan-400' />
            </div>
          </div>
        </div>
      </section>

      {/* 2. SEÇÃO RECURSOS */}
      <section
        id='recursos'
        className='flex flex-col items-center justify-center gap-20 pt-10'
      >
        <SectionHeader
          badge='Core Engine'
          title='Recursos de Elite'
          description='Projetado para desenvolvedores que não abrem mão da privacidade. O Sentinel combina o poder da IA local com uma arquitetura de segurança nível bancário.'
        />

        <div className='grid grid-cols-1 gap-8 md:grid-cols-2 lg:grid-cols-3'>
          {LANDING_FEATURES.map((feature) => (
            <FeatureCard key={feature.title} {...feature} />
          ))}
        </div>
      </section>

      {/* 3. SEÇÃO SEGURANÇA */}
      <section
        id='seguranca'
        className='flex flex-col items-center justify-center gap-16 border-y border-white/5 py-20'
      >
        <SectionHeader
          badge='Sistemas Ativos'
          badgeIcon={ShieldCheck}
          title='Sua Privacidade é o'
          highlight='Nosso Protocolo Principal.'
          description='No Sentinel, segurança não é um recurso adicional. É a fundação sobre a qual cada linha de código foi escrita.'
        />

        <div className='grid w-full grid-cols-1 items-center gap-12 md:grid-cols-2'>
          <div>
            <h3 className='mb-6 flex items-center gap-3 text-3xl font-bold'>
              <ShieldCheck className='h-8 w-8 text-cyan-500' />
              Criptografia em Repouso
            </h3>
            <p className='mb-6 leading-relaxed text-neutral-400'>
              Utilizamos o algoritmo <strong>AES-256</strong> para proteger suas
              mensagens no banco de dados. Através de JPA Attribute Converters,
              o conteúdo é cifrado antes de ser gravado no PostgreSQL.
            </p>
            <ul className='space-y-4'>
              {SECURITY_HIGHLIGHTS.map((item) => (
                <li key={item} className='flex items-start gap-3'>
                  <Check className='mt-0.5 h-5 w-5 shrink-0 text-cyan-500' />
                  <span className='text-neutral-300'>{item}</span>
                </li>
              ))}
            </ul>
          </div>

          <div className='group relative overflow-hidden rounded-2xl border border-neutral-800 bg-neutral-900 p-8'>
            <div className='scan-line' />
            <div className='select-none space-y-4 font-mono text-sm opacity-60'>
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
            <div className='absolute inset-0 flex items-center justify-center bg-neutral-900/60 opacity-0 transition-opacity group-hover:opacity-100'>
              <span className='rounded border border-cyan-400 px-4 py-2 font-bold italic uppercase tracking-tighter text-cyan-400'>
                Encrypted Data
              </span>
            </div>
          </div>
        </div>
      </section>

      {/* 4. SEÇÃO SOBRE */}
      <section id='sobre' className='pb-20 pt-10'>
        <div className='mb-16'>
          <SectionHeader
            badge='The Origin'
            title='Privacidade não é opcional,'
            highlight='é um Direito.'
            description='O Sentinel nasceu de uma necessidade simples: por que precisamos sacrificar nossa privacidade para usar a inteligência artificial? Construímos uma BlackBox onde você é o único dono das suas palavras.'
          />
        </div>

        <div className='grid grid-cols-1 gap-12 md:grid-cols-2'>
          <div className='rounded-2xl border border-neutral-800 bg-neutral-900/50 p-8'>
            <h3 className='mb-2 text-2xl font-bold'>O Stack Tecnológico</h3>
            <p className='mb-6 text-neutral-400'>
              Arquitetura moderna e resiliente
            </p>
            <div className='mt-4 flex flex-wrap gap-3'>
              {TECH_STACK.map((tech) => (
                <CardWithCircle
                  key={tech.content}
                  content={tech.content}
                  color={tech.color}
                />
              ))}
            </div>
          </div>

          <div className='flex flex-col justify-center'>
            <h3 className='mb-4 text-2xl font-bold'>
              Desenvolvimento e Arquitetura
            </h3>
            <p className='mb-6 leading-relaxed text-neutral-400'>
              Este projeto é o resultado de estudos intensivos em sistemas
              distribuídos, segurança da informação e integração de modelos de
              linguagem (LLMs) on-premise com o ecossistema Spring.
            </p>
            <div className='flex items-center gap-4'>
              <div className='flex h-12 w-12 items-center justify-center rounded-full border border-neutral-700 bg-neutral-800'>
                <span className='text-xl font-bold text-neutral-400'>J</span>
              </div>
              <div className='text-sm'>
                <p className='font-bold text-white'>Jean Batista</p>
                <p className='text-neutral-500'>
                  Software Developer & Security Enthusiast
                </p>
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
};