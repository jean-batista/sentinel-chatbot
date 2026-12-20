import { LogOut, MessageSquare, Plus, Settings, Trash2, X } from "lucide-react";
import { Link } from "react-router-dom";

type MessageRole = "USER" | "ASSISTANT";

interface Message {
  id: string;
  role: MessageRole;
  content: string;
  timestamp: string;
}

interface ChatSession {
  id: string;
  title: string;
  messages: Message[];
}

interface ChatSidebarProps {
  sessions: ChatSession[];
  activeSessionId: string;
  isOpen: boolean;
  onClose: () => void;
  onNewChat: () => void;
  onSelectChat: (id: string) => void;
  onDeleteChat: (id: string) => void;
}

export const ChatSidebar = ({
  sessions,
  activeSessionId,
  isOpen,
  onClose,
  onNewChat,
  onSelectChat,
  onDeleteChat,
}: ChatSidebarProps) => (
  <>
    {isOpen && (
      <div
        className="fixed inset-0 z-30 bg-black/60 backdrop-blur-sm md:hidden"
        onClick={onClose}
      />
    )}

    <aside
      className={`fixed inset-y-0 left-0 z-40 flex w-72 flex-col border-r border-white/5 bg-neutral-900 transition-transform duration-300 md:static md:translate-x-0 ${
        isOpen ? "translate-x-0" : "-translate-x-full"
      }`}
    >
      {/* Logo + Fechar Mobile */}
      <div className="flex items-center justify-between px-5 py-5">
        <Link to="/" className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-cyan-500 shadow-[0_0_15px_rgba(6,182,212,0.4)]">
            <span className="text-lg font-bold text-black">S</span>
          </div>
          <span className="text-lg font-bold uppercase tracking-tight">
            Sentinel
          </span>
        </Link>
        <button
          type="button"
          onClick={onClose}
          className="text-neutral-400 hover:text-white md:hidden"
          aria-label="Fechar menu"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      {/* Botão Novo Chat */}
      <div className="px-4 pb-4">
        <button
          type="button"
          onClick={onNewChat}
          className="flex w-full cursor-pointer items-center gap-3 rounded-xl border border-neutral-700 px-4 py-3 text-sm font-semibold transition-all hover:border-cyan-500 hover:bg-cyan-500/5"
        >
          <Plus className="h-4 w-4 text-cyan-500" />
          <span>Novo Chat</span>
        </button>
      </div>

      {/* Lista de Sessões */}
      <nav className="flex-1 space-y-1 overflow-y-auto px-3">
        <div className="px-3 py-2 text-[10px] font-bold uppercase tracking-widest text-neutral-500">
          Sessões Recentes
        </div>

        {sessions.map((session) => {
          const isActive = session.id === activeSessionId;
          return (
            <div
              key={session.id}
              className={`group flex items-center justify-between rounded-xl border px-3 py-2.5 transition-all ${
                isActive
                  ? "border-cyan-500/20 bg-cyan-500/10 text-cyan-400"
                  : "border-transparent text-neutral-400 hover:bg-white/5 hover:text-white"
              }`}
            >
              <button
                type="button"
                onClick={() => onSelectChat(session.id)}
                className="flex flex-1 cursor-pointer items-center gap-3 overflow-hidden text-left"
              >
                <MessageSquare className="h-4 w-4 shrink-0" />
                <span className="truncate text-sm font-medium">
                  {session.title}
                </span>
              </button>
              <button
                type="button"
                onClick={() => onDeleteChat(session.id)}
                className="ml-2 cursor-pointer text-neutral-500 opacity-0 transition hover:text-red-400 group-hover:opacity-100"
                aria-label="Excluir conversa"
              >
                <Trash2 className="h-3.5 w-3.5" />
              </button>
            </div>
          );
        })}
      </nav>

      {/* Perfil do Usuário */}
      <div className="border-t border-white/5 bg-neutral-900/50 p-4">
        <div className="flex items-center gap-3 px-1">
          <div className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-cyan-600 text-xs font-bold">
            JB
          </div>
          <div className="min-w-0 flex-1">
            <p className="truncate text-sm font-bold">Jean Batista</p>
            <p className="text-[10px] uppercase tracking-tighter text-cyan-400">
              Sessão Ativa
            </p>
          </div>
          <div className="flex items-center gap-1">
            <Link
              to="/settings"
              className="rounded-lg p-1.5 text-neutral-400 transition hover:bg-white/5 hover:text-white"
              aria-label="Configurações"
            >
              <Settings className="h-4 w-4" />
            </Link>
            <Link
              to="/login"
              className="rounded-lg p-1.5 text-neutral-400 transition hover:bg-red-500/10 hover:text-red-400"
              aria-label="Sair"
            >
              <LogOut className="h-4 w-4" />
            </Link>
          </div>
        </div>
      </div>
    </aside>
  </>
);