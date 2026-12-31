import { ArrowDown, ArrowUp, Power } from 'lucide-react';
import type { AdminUser } from '../../interfaces/user';

interface AdminUserActionsProps {
  user: AdminUser;
  canManageUsers: boolean;
  onPromote: (id: string) => void;
  onDemote: (id: string) => void;
  onToggleActive: (id: string) => void;
}

export const AdminUserActions = ({
  user,
  canManageUsers,
  onPromote,
  onDemote,
  onToggleActive,
}: AdminUserActionsProps) => {
  if (!canManageUsers) {
    return (
      <span className='text-[10px] uppercase tracking-widest text-neutral-600'>
        Somente Super Admin
      </span>
    );
  }

  if (!user.active) {
    return (
      <button
        type='button'
        onClick={() => onToggleActive(user.id)}
        className='cursor-pointer rounded-lg border border-cyan-500/20 px-3 py-1.5 text-xs font-bold uppercase tracking-widest text-cyan-500 transition hover:bg-cyan-500/10 hover:text-cyan-400'
      >
        Reativar
      </button>
    );
  }

  return (
    <div className='flex items-center justify-end gap-2'>
      <button
        type='button'
        onClick={() => onPromote(user.id)}
        title='Promover'
        className='cursor-pointer rounded-lg border border-neutral-800 p-1.5 text-neutral-400 transition hover:border-cyan-500/40 hover:text-cyan-400'
      >
        <ArrowUp className='h-4 w-4' />
      </button>
      <button
        type='button'
        onClick={() => onDemote(user.id)}
        title='Rebaixar'
        className='cursor-pointer rounded-lg border border-neutral-800 p-1.5 text-neutral-400 transition hover:border-amber-500/40 hover:text-amber-400'
      >
        <ArrowDown className='h-4 w-4' />
      </button>
      <button
        type='button'
        onClick={() => onToggleActive(user.id)}
        title='Desativar'
        className='cursor-pointer rounded-lg border border-neutral-800 p-1.5 text-neutral-400 transition hover:border-red-500/40 hover:text-red-400'
      >
        <Power className='h-4 w-4' />
      </button>
    </div>
  );
};
