import { ShieldCheck } from 'lucide-react';
import type { AuthCardLayoutProps } from '../../interfaces/ui';

export const AuthCardLayout = ({
  badge,
  title,
  subtitle,
  maxWidth = 'md',
  children,
  footer,
}: AuthCardLayoutProps) => {
  return (
    <div className='relative flex min-h-full flex-col justify-center overflow-hidden'>
      <div className='pointer-events-none absolute -left-40 -top-40 h-96 w-96 rounded-full bg-cyan-600/15 blur-[120px]' />
      <div className='pointer-events-none absolute -bottom-40 -right-40 h-96 w-96 rounded-full bg-cyan-500/10 blur-[120px]' />

      <main className='relative z-10 flex flex-1 items-center justify-center px-4 py-12'>
        <div
          className={`w-full ${
            maxWidth === 'lg' ? 'max-w-lg' : 'max-w-md'
          } rounded-3xl border border-neutral-800 bg-neutral-900/60 p-8 shadow-2xl backdrop-blur-md md:p-10`}
        >
          <div className='mb-8 text-center'>
            <div className='mb-4 inline-flex items-center gap-2 rounded-full border border-cyan-500/20 bg-cyan-500/10 px-3 py-1 text-xs font-bold uppercase tracking-widest text-cyan-400'>
              <ShieldCheck className='h-3.5 w-3.5' />
              {badge}
            </div>
            <h1 className='mb-2 text-3xl font-extrabold tracking-tight'>
              {title}
            </h1>
            <p className='text-sm text-neutral-400'>{subtitle}</p>
          </div>

          {children}

          <div className='mt-8 text-center text-sm text-neutral-400'>
            {footer}
          </div>
        </div>
      </main>
    </div>
  );
};