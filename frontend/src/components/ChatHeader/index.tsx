import { Menu, ShieldCheck, Trash2 } from 'lucide-react';

interface ChatHeaderProps {
  title: string;
  activeModel?: string;
  onOpenSidebar: () => void;
  onDeleteActiveChat: () => void;
}

export const ChatHeader = ({
  title,
  activeModel,
  onOpenSidebar,
  onDeleteActiveChat,
}: ChatHeaderProps) => (
  <header className='z-20 flex items-center justify-between border-b border-white/5 bg-neutral-950/80 px-6 py-4 backdrop-blur-md'>
    <div className='flex items-center gap-3'>
      <button
        type='button'
        onClick={onOpenSidebar}
        className='rounded-lg p-1.5 text-neutral-400 hover:bg-white/5 hover:text-white md:hidden'
        aria-label='Abrir menu'
      >
        <Menu className='h-5 w-5' />
      </button>
      <div>
        <h1 className='text-base font-bold md:text-lg'>{title}</h1>
        <p className='flex items-center gap-1.5 text-[10px] font-bold uppercase tracking-widest text-neutral-500'>
          <ShieldCheck className='h-3 w-3 text-cyan-500' />
          {activeModel || 'Carregando modelo...'} • AES-256
        </p>
      </div>
    </div>

    <button
      type='button'
      onClick={onDeleteActiveChat}
      className='cursor-pointer rounded-lg p-2 text-neutral-400 transition hover:bg-red-500/10 hover:text-red-400'
      aria-label='Desativar chat atual'
    >
      <Trash2 className='h-5 w-5' />
    </button>
  </header>
);
