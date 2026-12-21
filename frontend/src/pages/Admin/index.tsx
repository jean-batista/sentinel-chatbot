import { Menu } from 'lucide-react';
import { useState } from 'react';
import { Link } from 'react-router-dom';
import { INITIAL_USERS } from '../../mock/admin';
import { AdminSidebar } from '../../components/AdminSidebar';
import { AdminUsersTab } from '../../components/AdminUsersTab';
import { AdminMetricsTab } from '../../components/AdminMetricsTab';
import { AdminSettingsTab } from '../../components/AdminSettingsTab';
import type { AdminTab } from '../../types/admin';
import type { AdminUser } from '../../interfaces/user';
import type { UserRole } from '../../types/user';
import { notify } from '../../adapters/notify';

export const Admin = () => {
  const [activeTab, setActiveTab] = useState<AdminTab>('users');
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [users, setUsers] = useState<AdminUser[]>(INITIAL_USERS);

  const handleToggleActive = (id: string) => {
    setUsers(prev =>
      prev.map(u => (u.id === id ? { ...u, active: !u.active } : u)),
    );
    notify.success('Status do usuário atualizado (mock).');
  };

  const handlePromote = (id: string) => {
    setUsers(prev =>
      prev.map(u => {
        if (u.id !== id) return u;
        if (u.roles.includes('ROLE_SUPER_ADMIN')) {
          notify.info('Este usuário já possui o nível máximo.');
          return u;
        }
        const next: UserRole[] = u.roles.includes('ROLE_ADMIN')
          ? [...u.roles, 'ROLE_SUPER_ADMIN']
          : [...u.roles, 'ROLE_ADMIN'];
        notify.success('Usuário promovido com sucesso (mock).');
        return { ...u, roles: next };
      }),
    );
  };

  const handleDemote = (id: string) => {
    setUsers(prev => {
      const target = prev.find(u => u.id === id);
      if (!target) return prev;
      if (!target.roles.includes('ROLE_ADMIN')) {
        notify.info('Este usuário já está no nível mais baixo.');
        return prev;
      }
      if (target.roles.includes('ROLE_SUPER_ADMIN')) {
        const superCount = prev.filter(
          u => u.active && u.roles.includes('ROLE_SUPER_ADMIN'),
        ).length;
        if (superCount <= 1) {
          notify.warning(
            'O sistema deve manter pelo menos um Super Admin ativo.',
          );
          return prev;
        }
        notify.success('Usuário rebaixado para ADMINISTRATOR (mock).');
        return prev.map(u =>
          u.id === id
            ? { ...u, roles: u.roles.filter(r => r !== 'ROLE_SUPER_ADMIN') }
            : u,
        );
      }
      notify.success('Usuário rebaixado para COMMON_USER (mock).');
      return prev.map(u =>
        u.id === id
          ? { ...u, roles: u.roles.filter(r => r !== 'ROLE_ADMIN') }
          : u,
      );
    });
  };

  return (
    <div
      className='flex h-full w-full overflow-hidden bg-neutral-950 text-white'
      style={{
        backgroundImage:
          'radial-gradient(circle, #1e293b 1px, transparent 1px)',
        backgroundSize: '30px 30px',
      }}
    >
      <AdminSidebar
        activeTab={activeTab}
        isOpen={isSidebarOpen}
        onClose={() => setIsSidebarOpen(false)}
        onSelectTab={tab => {
          setActiveTab(tab);
          setIsSidebarOpen(false);
        }}
      />

      <main className='flex flex-1 flex-col overflow-y-auto'>
        <div className='flex items-center justify-between border-b border-white/5 bg-neutral-950/80 px-6 py-4 backdrop-blur-md lg:hidden'>
          <button
            type='button'
            onClick={() => setIsSidebarOpen(true)}
            className='rounded-lg p-1.5 text-neutral-400 hover:bg-white/5 hover:text-white'
            aria-label='Abrir menu admin'
          >
            <Menu className='h-5 w-5' />
          </button>
          <span className='text-xs font-bold uppercase tracking-widest text-cyan-400'>
            Sentinel Admin
          </span>
          <Link
            to='/chat'
            className='text-xs text-neutral-400 hover:text-white'
          >
            Chat
          </Link>
        </div>

        {activeTab === 'users' && (
          <AdminUsersTab
            users={users}
            onPromote={handlePromote}
            onDemote={handleDemote}
            onToggleActive={handleToggleActive}
          />
        )}
        {activeTab === 'metrics' && <AdminMetricsTab />}
        {activeTab === 'settings' && (
          <AdminSettingsTab onNotify={msg => notify.success(msg)} />
        )}
      </main>
    </div>
  );
};
