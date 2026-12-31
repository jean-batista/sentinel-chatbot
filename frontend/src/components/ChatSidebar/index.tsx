import { useState } from 'react';
import {
  Check,
  LogOut,
  MessageSquare,
  Pencil,
  Plus,
  Settings,
  Shield,
  Trash2,
  X,
} from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';

interface ChatSidebarSession {
  id: string;
  title: string;
}

interface ChatSidebarProps {
  sessions: ChatSidebarSession[];
  activeSessionId: string;
  isOpen: boolean;
  onClose: () => void;
  onNewChat: () => void;
  onSelectChat: (id: string) => void;
  onDeleteChat: (id: string) => void;
  onRenameChat: (id: string, newTitle: string) => Promise<void> | void;
}

const getInitials = (fullName?: string) => {
  if (!fullName?.trim()) return 'US';
  const parts = fullName.trim().split(/\s+/);
  const first = parts[0]?.[0] ?? '';
  const last = parts.length > 1 ? (parts[parts.length - 1]?.[0] ?? '') : '';
  return `${first}${last}`.toUpperCase();
};

export const ChatSidebar = ({
  sessions,
  activeSessionId,
  isOpen,
  onClose,
  onNewChat,
  onSelectChat,
  onDeleteChat,
  onRenameChat,
}: ChatSidebarProps) => {
  const { user, isAdmin, isSuperAdmin, logout } = useAuth();
  const navigate = useNavigate();
  const canAccessAdmin = isAdmin || isSuperAdmin;

  const [editingId, setEditingId] = useState<string | null>(null);
  const [editingTitle, setEditingTitle] = useState('');

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const startEditing = (session: ChatSidebarSession) => {
    setEditingId(session.id);
    setEditingTitle(session.title);
  };

  const cancelEditing = () => {
    setEditingId(null);
    setEditingTitle('');
  };

  const submitEditing = async (id: string) => {
    const trimmed = editingTitle.trim();
    if (!trimmed) {
      cancelEditing();
      return;
    }
    await onRenameChat(id, trimmed);
    cancelEditing();
  };

  return (
    <>
      {isOpen && (
        <div
          className='fixed inset-0 z-30 bg-black/60 backdrop-blur-sm md:hidden'
          onClick={onClose}
        />
      )}

      <aside
        className={`fixed inset-y-0 left-0 z-40 flex w-72 flex-col border-r border-white/5 bg-neutral-900 transition-transform duration-300 md:static md:translate-x-0 ${
          isOpen ? 'translate-x-0' : '-translate-x-full'
        }`}
      >
        {/* Logo + Fechar Mobile */}
        <div className='flex items-center justify-between px-5 py-5'>
          <Link to='/' className='flex items-center gap-2'>
            <div className='flex h-8 w-8 items-center justify-center rounded-lg bg-cyan-500 shadow-[0_0_15px_rgba(6,182,212,0.4)]'>
              <span className='text-lg font-bold text-black'>S</span>
            </div>
            <span className='text-lg font-bold uppercase tracking-tight'>
              Sentinel
            </span>
          </Link>
          <button
            type='button'
            onClick={onClose}
            className='text-neutral-400 hover:text-white md:hidden'
            aria-label='Fechar menu'
          >
            <X className='h-5 w-5' />
          </button>
        </div>

        {/* Botão Novo Chat */}
        <div className='px-4 pb-4'>
          <button
            type='button'
            onClick={onNewChat}
            className='flex w-full cursor-pointer items-center gap-3 rounded-xl border border-neutral-700 px-4 py-3 text-sm font-semibold transition-all hover:border-cyan-500 hover:bg-cyan-500/5'
          >
            <Plus className='h-4 w-4 text-cyan-500' />
            <span>Novo Chat</span>
          </button>
        </div>

        {/* Lista de Sessões */}
        <nav className='flex-1 space-y-1 overflow-y-auto px-3'>
          <div className='px-3 py-2 text-[10px] font-bold uppercase tracking-widest text-neutral-500'>
            Sessões Recentes
          </div>

          {sessions.map(session => {
            const isActive = session.id === activeSessionId;
            const isEditing = editingId === session.id;

            return (
              <div
                key={session.id}
                className={`group flex items-center justify-between rounded-xl border px-3 py-2.5 transition-all ${
                  isActive
                    ? 'border-cyan-500/20 bg-cyan-500/10 text-cyan-400'
                    : 'border-transparent text-neutral-400 hover:bg-white/5 hover:text-white'
                }`}
              >
                {isEditing ? (
                  <div className='flex w-full min-w-0 items-center gap-1.5'>
                    <input
                      type='text'
                      value={editingTitle}
                      onChange={e => setEditingTitle(e.target.value)}
                      onKeyDown={e => {
                        if (e.key === 'Enter') submitEditing(session.id);
                        if (e.key === 'Escape') cancelEditing();
                      }}
                      autoFocus
                      className='min-w-0 flex-1 rounded bg-neutral-950 px-2 py-1 text-sm text-white outline-none ring-1 ring-cyan-500/50'
                    />
                    <div className='flex shrink-0 items-center gap-1'>
                      <button
                        type='button'
                        onClick={() => submitEditing(session.id)}
                        className='cursor-pointer rounded p-1 text-cyan-400 transition hover:bg-cyan-500/10 hover:text-cyan-300'
                        aria-label='Salvar título'
                      >
                        <Check className='h-4 w-4' />
                      </button>
                      <button
                        type='button'
                        onClick={cancelEditing}
                        className='cursor-pointer rounded p-1 text-neutral-400 transition hover:bg-white/5 hover:text-white'
                        aria-label='Cancelar edição'
                      >
                        <X className='h-4 w-4' />
                      </button>
                    </div>
                  </div>
                ) : (
                  <>
                    <button
                      type='button'
                      onClick={() => onSelectChat(session.id)}
                      className='flex flex-1 cursor-pointer items-center gap-3 overflow-hidden text-left'
                    >
                      <MessageSquare className='h-4 w-4 shrink-0' />
                      <span className='truncate text-sm font-medium'>
                        {session.title}
                      </span>
                    </button>
                    <div className='ml-2 flex shrink-0 items-center gap-1.5 opacity-100 transition md:gap-1 md:opacity-0 md:group-hover:opacity-100 md:group-focus-within:opacity-100'>
                      <button
                        type='button'
                        onClick={() => startEditing(session)}
                        className='cursor-pointer rounded p-1.5 text-neutral-400 transition hover:text-cyan-400 md:p-0.5 md:text-neutral-500'
                        aria-label='Renomear conversa'
                      >
                        <Pencil className='h-3.5 w-3.5' />
                      </button>
                      <button
                        type='button'
                        onClick={() => onDeleteChat(session.id)}
                        className='cursor-pointer rounded p-1.5 text-neutral-400 transition hover:text-red-400 md:p-0.5 md:text-neutral-500'
                        aria-label='Excluir conversa'
                      >
                        <Trash2 className='h-3.5 w-3.5' />
                      </button>
                    </div>
                  </>
                )}
              </div>
            );
          })}
        </nav>

        {/* Perfil do Usuário */}
        <div className='border-t border-white/5 bg-neutral-900/50 p-4'>
          <div className='flex items-center gap-3 px-1'>
            <div className='flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-cyan-600 text-xs font-bold'>
              {getInitials(user?.fullName)}
            </div>
            <div className='min-w-0 flex-1'>
              <p className='truncate text-sm font-bold'>
                {user?.fullName ?? 'Usuário'}
              </p>
              <p className='text-[10px] uppercase tracking-tighter text-cyan-400'>
                Sessão Ativa
              </p>
            </div>
            <div className='flex items-center gap-1'>
              {canAccessAdmin && (
                <Link
                  to='/admin'
                  title='Painel Admin'
                  className='rounded-lg p-1.5 text-neutral-400 transition hover:bg-cyan-500/10 hover:text-cyan-400'
                  aria-label='Painel Admin'
                >
                  <Shield className='h-4 w-4' />
                </Link>
              )}
              <Link
                to='/settings'
                title='Configurações'
                className='rounded-lg p-1.5 text-neutral-400 transition hover:bg-white/5 hover:text-white'
                aria-label='Configurações'
              >
                <Settings className='h-4 w-4' />
              </Link>
              <button
                type='button'
                onClick={handleLogout}
                title='Sair'
                className='cursor-pointer rounded-lg p-1.5 text-neutral-400 transition hover:bg-red-500/10 hover:text-red-400'
                aria-label='Sair'
              >
                <LogOut className='h-4 w-4' />
              </button>
            </div>
          </div>
        </div>
      </aside>
    </>
  );
};
