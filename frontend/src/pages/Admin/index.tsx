import { Menu } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { AdminSidebar } from '../../components/AdminSidebar';
import { AdminUsersTab } from '../../components/AdminUsersTab';
import { AdminMetricsTab } from '../../components/AdminMetricsTab';
import { AdminSettingsTab } from '../../components/AdminSettingsTab';
import { useAuth } from '../../contexts/AuthContext';
import { adminService } from '../../services/adminService';
import { ApiError } from '../../adapters/httpClient';
import { notify } from '../../adapters/notify';
import type { AdminTab } from '../../types/admin';
import type { AdminUser } from '../../interfaces/user';
import type { UserInfoResponse } from '../../interfaces/auth';

const mapToAdminUser = (user: UserInfoResponse): AdminUser => {
  const [firstName = '', ...rest] = user.fullName.trim().split(' ');
  return {
    id: user.id,
    firstName,
    lastName: rest.join(' '),
    username: user.username,
    active: user.active,
    roles: user.roles,
  };
};

export const Admin = () => {
  const { isSuperAdmin } = useAuth();
  const [activeTab, setActiveTab] = useState<AdminTab>('users');
  const [isSidebarOpen, setIsSidebarOpen] = useState(false);
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [isLoadingUsers, setIsLoadingUsers] = useState(true);

  const loadUsers = useCallback(async () => {
    try {
      setIsLoadingUsers(true);
      const page = await adminService.findAllUsers({ page: 0, size: 50 });
      setUsers(page.content.map(mapToAdminUser));
    } catch (error) {
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Não foi possível carregar a lista de usuários.',
      );
    } finally {
      setIsLoadingUsers(false);
    }
  }, []);

  useEffect(() => {
    if (activeTab === 'users') {
      loadUsers();
    }
  }, [activeTab, loadUsers]);

  const handleToggleActive = async (id: string) => {
    const target = users.find(u => u.id === id);
    if (!target) return;

    try {
      if (target.active) {
        await adminService.deactivateUser(id);
        notify.success('Usuário desativado com sucesso.');
      } else {
        await adminService.reactivateUser(id);
        notify.success('Usuário reativado com sucesso.');
      }

      setUsers(prev =>
        prev.map(u => (u.id === id ? { ...u, active: !u.active } : u)),
      );
    } catch (error) {
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Não foi possível atualizar o status do usuário.',
      );
    }
  };

  const handlePromote = async (id: string) => {
    try {
      const updated = await adminService.promoteUser(id);
      setUsers(prev =>
        prev.map(u => (u.id === id ? mapToAdminUser(updated) : u)),
      );
      notify.success('Usuário promovido com sucesso.');
    } catch (error) {
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Não foi possível promover o usuário.',
      );
    }
  };

  const handleDemote = async (id: string) => {
    try {
      const updated = await adminService.demoteUser(id);
      setUsers(prev =>
        prev.map(u => (u.id === id ? mapToAdminUser(updated) : u)),
      );
      notify.success('Usuário rebaixado com sucesso.');
    } catch (error) {
      notify.error(
        error instanceof ApiError
          ? error.message
          : 'Não foi possível rebaixar o usuário.',
      );
    }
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
            isLoading={isLoadingUsers}
            canManageUsers={isSuperAdmin}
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
