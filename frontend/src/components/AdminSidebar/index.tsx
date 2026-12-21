import { Link } from "react-router-dom";
import { NAV_ITEMS } from "../../mock/admin";
import { ArrowLeftCircle, X } from "lucide-react";
import type { AdminTab } from "../../types/admin";

interface AdminSidebarProps {
  activeTab: AdminTab;
  isOpen: boolean;
  onClose: () => void;
  onSelectTab: (tab: AdminTab) => void;
}

export const AdminSidebar = ({
  activeTab,
  isOpen,
  onClose,
  onSelectTab,
}: AdminSidebarProps) => (
  <>
    {isOpen && (
      <div
        className="fixed inset-0 z-30 bg-black/60 backdrop-blur-sm lg:hidden"
        onClick={onClose}
      />
    )}
    <aside
      className={`fixed inset-y-0 left-0 z-40 flex w-64 shrink-0 flex-col border-r border-white/5 bg-neutral-900 transition-transform duration-300 lg:static lg:translate-x-0 ${
        isOpen ? "translate-x-0" : "-translate-x-full"
      }`}
    >
      <div className="flex items-center justify-between p-8">
        <div className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-cyan-500 text-xl font-bold text-black">
            S
          </div>
          <span className="font-bold uppercase tracking-tight">
            Sentinel Admin
          </span>
        </div>
        <button
          type="button"
          onClick={onClose}
          className="text-neutral-400 hover:text-white lg:hidden"
          aria-label="Fechar menu"
        >
          <X className="h-5 w-5" />
        </button>
      </div>

      <nav className="flex-grow space-y-2 px-4">
        {NAV_ITEMS.map(({ id, label, icon: Icon }) => (
          <button
            key={id}
            type="button"
            onClick={() => onSelectTab(id)}
            className={`flex w-full cursor-pointer items-center gap-3 rounded-xl px-4 py-3 text-left transition-all ${
              activeTab === id
                ? "border border-cyan-500/20 bg-cyan-500/10 text-cyan-400"
                : "border border-transparent text-neutral-400 hover:bg-white/5 hover:text-white"
            }`}
          >
            <Icon className="h-5 w-5 shrink-0" />
            <span className="text-sm font-semibold">{label}</span>
          </button>
        ))}
      </nav>

      <div className="border-t border-white/5 p-4">
        <Link
          to="/chat"
          className="flex w-full items-center gap-2 p-2 text-neutral-500 transition hover:text-white"
        >
          <ArrowLeftCircle className="h-4 w-4" />
          <span className="text-xs font-bold uppercase tracking-widest">
            Voltar ao Chat
          </span>
        </Link>
      </div>
    </aside>
  </>
);