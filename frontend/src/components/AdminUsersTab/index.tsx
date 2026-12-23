import { ArrowDown, ArrowUp, Power } from 'lucide-react';
import { ROLE_LABELS, ROLE_STYLES } from '../../mock/admin';
import type { AdminUser } from '../../interfaces/user';
import type { UserRole } from '../../types/user';

interface AdminUsersTabProps {
  users: AdminUser[];
  isLoading: boolean;
  canManageUsers: boolean;
  onPromote: (id: string) => void;
  onDemote: (id: string) => void;
  onToggleActive: (id: string) => void;
}

const getInitials = (first: string, last: string) =>
  `${first[0] ?? ''}${last[0] ?? ''}`.toUpperCase();

const getHighestRole = (roles: UserRole[]): UserRole => {
  if (roles.includes('ROLE_SUPER_ADMIN')) return 'ROLE_SUPER_ADMIN';
  if (roles.includes('ROLE_ADMIN')) return 'ROLE_ADMIN';
  return 'ROLE_USER';
};

export const AdminUsersTab = ({
  users,
  isLoading,
  canManageUsers,
  onPromote,
  onDemote,
  onToggleActive,
}: AdminUsersTabProps) => (
  <>
    <header className='px-8 py-10'>
      <div className='flex flex-col justify-between gap-4 md:flex-row md:items-center'>
        <div>
          <h1 className='text-3xl font-bold'>Gestão de Usuários</h1>
          <p className='text-sm text-neutral-500'>
            Controle de acessos, papéis e integridade de dados.
          </p>
        </div>
        <div className='flex items-center gap-3 rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-2'>
          <span className='text-xs font-bold uppercase tracking-tighter text-neutral-500'>
            Total de Usuários
          </span>
          <span className='text-xl font-bold text-cyan-500'>
            {users.length}
          </span>
        </div>
      </div>
    </header>

    <section className='px-8 pb-12'>
      <div className='overflow-x-auto rounded-3xl border border-white/5 bg-neutral-900/70 shadow-2xl backdrop-blur-md'>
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
                      {!canManageUsers ? (
                        <span className='text-[10px] uppercase tracking-widest text-neutral-600'>
                          Somente Super Admin
                        </span>
                      ) : user.active ? (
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
                      ) : (
                        <button
                          type='button'
                          onClick={() => onToggleActive(user.id)}
                          className='cursor-pointer rounded-lg border border-cyan-500/20 px-3 py-1 text-xs font-bold uppercase tracking-widest text-cyan-500 transition hover:bg-cyan-500/10 hover:text-cyan-400'
                        >
                          Reativar
                        </button>
                      )}
                    </td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>
      <p className='mt-6 text-center text-[10px] font-bold uppercase tracking-widest text-neutral-600'>
        Sentinel Security Core - Acesso Restrito ao Nível Administrativo
      </p>
    </section>
  </>
);
