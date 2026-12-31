import { ROLE_LABELS, ROLE_STYLES } from '../../mock/admin';
import type { AdminUser } from '../../interfaces/user';
import { AdminUserActions } from '../AdminUserActions';
import { getHighestRole, getInitials } from '../../utils/adminUserUtils';

interface AdminUserCardProps {
  user: AdminUser;
  canManageUsers: boolean;
  onPromote: (id: string) => void;
  onDemote: (id: string) => void;
  onToggleActive: (id: string) => void;
}

export const AdminUserCard = ({
  user,
  canManageUsers,
  onPromote,
  onDemote,
  onToggleActive,
}: AdminUserCardProps) => {
  const role = getHighestRole(user.roles);

  return (
    <div className='rounded-2xl border border-white/5 bg-neutral-900/70 p-4 backdrop-blur-md'>
      <div className='flex items-start justify-between gap-3'>
        <div className='flex min-w-0 items-center gap-3'>
          <div
            className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-sm font-bold ${
              user.active ? 'bg-cyan-600' : 'bg-neutral-800'
            }`}
          >
            {getInitials(user.firstName, user.lastName)}
          </div>
          <div className='min-w-0'>
            <p className='truncate text-sm font-semibold'>
              {user.firstName} {user.lastName}
            </p>
            <p className='truncate text-xs italic text-neutral-500'>
              {user.username}
            </p>
          </div>
        </div>

        {user.active ? (
          <span className='flex shrink-0 items-center gap-1.5 text-[11px] font-bold text-green-500'>
            <span className='h-2 w-2 animate-pulse rounded-full bg-green-500' />
            Ativo
          </span>
        ) : (
          <span className='flex shrink-0 items-center gap-1.5 text-[11px] font-bold text-red-500 opacity-60'>
            <span className='h-2 w-2 rounded-full bg-red-500' />
            Desativado
          </span>
        )}
      </div>

      <div className='mt-4 flex items-center justify-between gap-3 border-t border-white/5 pt-3'>
        <span
          className={`shrink-0 rounded-full border px-2.5 py-0.5 text-[10px] font-bold uppercase tracking-tighter ${ROLE_STYLES[role]}`}
        >
          {ROLE_LABELS[role]}
        </span>
        <AdminUserActions
          user={user}
          canManageUsers={canManageUsers}
          onPromote={onPromote}
          onDemote={onDemote}
          onToggleActive={onToggleActive}
        />
      </div>
    </div>
  );
};
