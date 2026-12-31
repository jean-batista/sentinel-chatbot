import { ROLE_LABELS, ROLE_STYLES } from '../../mock/admin';
import type { AdminUser } from '../../interfaces/user';
import { AdminUserActions } from '../AdminUserActions';
import { getHighestRole, getInitials } from '../../utils/adminUserUtils';

interface AdminUsersTableProps {
  users: AdminUser[];
  isLoading: boolean;
  canManageUsers: boolean;
  onPromote: (id: string) => void;
  onDemote: (id: string) => void;
  onToggleActive: (id: string) => void;
}

export const AdminUsersTable = ({
  users,
  isLoading,
  canManageUsers,
  onPromote,
  onDemote,
  onToggleActive,
}: AdminUsersTableProps) => (
  <div className='hidden overflow-x-auto rounded-3xl border border-white/5 bg-neutral-900/70 shadow-2xl backdrop-blur-md md:block'>
    <table className='w-full border-collapse text-left'>
      <thead>
        <tr className='border-b border-white/5 bg-white/5'>
          <th className='px-6 py-4 text-[10px] font-bold uppercase tracking-widest text-neutral-400'>
            Usuário / Email
          </th>
          <th className='px-6 py-4 text-[10px] font-bold uppercase tracking-widest text-neutral-400'>
            Nível de Acesso
          </th>
          <th className='px-6 py-4 text-[10px] font-bold uppercase tracking-widest text-neutral-400'>
            Status (active)
          </th>
          <th className='px-6 py-4 text-right text-[10px] font-bold uppercase tracking-widest text-neutral-400'>
            Ações
          </th>
        </tr>
      </thead>
      <tbody className='divide-y divide-white/5'>
        {isLoading ? (
          <tr>
            <td
              colSpan={4}
              className='px-6 py-10 text-center text-sm text-neutral-500'
            >
              Carregando usuários...
            </td>
          </tr>
        ) : users.length === 0 ? (
          <tr>
            <td
              colSpan={4}
              className='px-6 py-10 text-center text-sm text-neutral-500'
            >
              Nenhum usuário encontrado.
            </td>
          </tr>
        ) : (
          users.map(user => {
            const role = getHighestRole(user.roles);
            return (
              <tr
                key={user.id}
                className='transition-all hover:bg-white/[0.02]'
              >
                <td className='px-6 py-4'>
                  <div className='flex items-center gap-3'>
                    <div
                      className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-sm font-bold ${
                        user.active ? 'bg-cyan-600' : 'bg-neutral-800'
                      }`}
                    >
                      {getInitials(user.firstName, user.lastName)}
                    </div>
                    <div>
                      <p className='text-sm font-semibold'>
                        {user.firstName} {user.lastName}
                      </p>
                      <p className='text-xs italic text-neutral-500'>
                        {user.username}
                      </p>
                    </div>
                  </div>
                </td>
                <td className='px-6 py-4'>
                  <span
                    className={`rounded-full border px-3 py-1 text-[10px] font-bold uppercase tracking-tighter ${ROLE_STYLES[role]}`}
                  >
                    {ROLE_LABELS[role]}
                  </span>
                </td>
                <td className='px-6 py-4'>
                  {user.active ? (
                    <span className='flex items-center gap-2 text-xs font-bold text-green-500'>
                      <span className='h-2 w-2 animate-pulse rounded-full bg-green-500' />
                      Ativo
                    </span>
                  ) : (
                    <span className='flex items-center gap-2 text-xs font-bold text-red-500 opacity-60'>
                      <span className='h-2 w-2 rounded-full bg-red-500' />
                      Desativado
                    </span>
                  )}
                </td>
                <td className='px-6 py-4 text-right'>
                  <AdminUserActions
                    user={user}
                    canManageUsers={canManageUsers}
                    onPromote={onPromote}
                    onDemote={onDemote}
                    onToggleActive={onToggleActive}
                  />
                </td>
              </tr>
            );
          })
        )}
      </tbody>
    </table>
  </div>
);
