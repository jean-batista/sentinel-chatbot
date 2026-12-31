import { Search } from 'lucide-react';
import { useMemo, useState } from 'react';
import type { AdminUser } from '../../interfaces/user';
import { AdminUserCard } from '../AdminUserCard';
import { AdminUsersTable } from '../AdminUserTable';
import { AdminUsersPagination } from '../AdminUsersPagination';

interface AdminUsersTabProps {
  users: AdminUser[];
  isLoading: boolean;
  canManageUsers: boolean;
  onPromote: (id: string) => void;
  onDemote: (id: string) => void;
  onToggleActive: (id: string) => void;
  page?: number;
  totalPages?: number;
  totalElements?: number;
  onPageChange?: (nextPage: number) => void;
}

export const AdminUsersTab = ({
  users,
  isLoading,
  canManageUsers,
  onPromote,
  onDemote,
  onToggleActive,
  page = 0,
  totalPages = 1,
  totalElements,
  onPageChange,
}: AdminUsersTabProps) => {
  const [searchTerm, setSearchTerm] = useState('');

  const filteredUsers = useMemo(() => {
    const query = searchTerm.trim().toLowerCase();
    if (!query) return users;
    return users.filter(user => {
      const fullName = `${user.firstName} ${user.lastName}`.toLowerCase();
      return (
        fullName.includes(query) || user.username.toLowerCase().includes(query)
      );
    });
  }, [users, searchTerm]);

  const displayedTotal = totalElements ?? users.length;
  const hasPagination = Boolean(onPageChange) && totalPages > 1;

  return (
    <>
      <header className='px-4 py-8 sm:px-8 sm:py-10'>
        <div className='flex flex-col justify-between gap-4 md:flex-row md:items-center'>
          <div>
            <h1 className='text-2xl font-bold sm:text-3xl'>
              Gestão de Usuários
            </h1>
            <p className='text-sm text-neutral-500'>
              Controle de acessos, papéis e integridade de dados.
            </p>
          </div>
          <div className='flex w-fit items-center gap-3 rounded-xl border border-neutral-800 bg-neutral-900 px-4 py-2'>
            <span className='text-xs font-bold uppercase tracking-tighter text-neutral-500'>
              Total de Usuários
            </span>
            <span className='text-xl font-bold text-cyan-500'>
              {displayedTotal}
            </span>
          </div>
        </div>

        <div className='relative mt-6 max-w-md'>
          <Search className='pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-neutral-500' />
          <input
            type='text'
            value={searchTerm}
            onChange={e => setSearchTerm(e.target.value)}
            placeholder='Buscar por nome ou email...'
            className='w-full rounded-xl border border-neutral-800 bg-neutral-900/80 py-2.5 pl-10 pr-4 text-sm text-white placeholder:text-neutral-500 focus:border-cyan-500 focus:outline-none'
          />
        </div>
      </header>

      <section className='px-4 pb-12 sm:px-8'>
        <div className='space-y-3 md:hidden'>
          {isLoading ? (
            <div className='rounded-2xl border border-white/5 bg-neutral-900/70 px-4 py-10 text-center text-sm text-neutral-500'>
              Carregando usuários...
            </div>
          ) : filteredUsers.length === 0 ? (
            <div className='rounded-2xl border border-white/5 bg-neutral-900/70 px-4 py-10 text-center text-sm text-neutral-500'>
              Nenhum usuário encontrado.
            </div>
          ) : (
            filteredUsers.map(user => (
              <AdminUserCard
                key={user.id}
                user={user}
                canManageUsers={canManageUsers}
                onPromote={onPromote}
                onDemote={onDemote}
                onToggleActive={onToggleActive}
              />
            ))
          )}
        </div>

        <AdminUsersTable
          users={filteredUsers}
          isLoading={isLoading}
          canManageUsers={canManageUsers}
          onPromote={onPromote}
          onDemote={onDemote}
          onToggleActive={onToggleActive}
        />

        {hasPagination && onPageChange && (
          <AdminUsersPagination
            page={page}
            totalPages={totalPages}
            onPageChange={onPageChange}
          />
        )}

        <p className='mt-6 text-center text-[10px] font-bold uppercase tracking-widest text-neutral-600'>
          Sentinel Security Core - Acesso Restrito ao Nível Administrativo
        </p>
      </section>
    </>
  );
};
