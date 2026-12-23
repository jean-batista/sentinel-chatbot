import { Link } from 'react-router-dom';
import { Shield } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';

/**
 * Barra de navegação principal do Sentinel.
 * Integrada ao React Router e ao AuthContext para adaptar a ação conforme a sessão.
 */
export const Navbar = () => {
  const { isAuthenticated, isAdmin, isSuperAdmin } = useAuth();
  const canAccessAdmin = isAdmin || isSuperAdmin;

  return (
    <header className='w-full'>
      <nav className='mx-auto flex w-full max-w-7xl items-center justify-between px-8 py-6'>
        {/* Logo */}
        <Link
          to='/'
          className='flex items-center gap-2 transition hover:opacity-90'
        >
          <div className='flex items-center justify-center rounded-lg bg-cyan-500 px-2.5 py-1 shadow-[0_0_15px_rgba(6,182,212,0.5)]'>
            <span className='text-xl font-bold text-black'>S</span>
          </div>
          <span className='text-xl font-bold uppercase tracking-tight'>
            Sentinel
          </span>
        </Link>

        {/* Links de navegação (âncoras funcionando a partir de qualquer rota) */}
        <div className='hidden gap-8 font-medium text-neutral-400 md:flex'>
          <a href='/#recursos' className='transition hover:text-cyan-400'>
            Recursos
          </a>
          <a href='/#seguranca' className='transition hover:text-cyan-400'>
            Segurança
          </a>
          <a href='/#sobre' className='transition hover:text-cyan-400'>
            Sobre
          </a>
        </div>

        {/* Botão de ação principal */}
        {isAuthenticated ? (
          <div className='flex items-center gap-3'>
            {canAccessAdmin && (
              <Link
                to='/admin'
                className='flex items-center gap-1.5 rounded-full border border-neutral-800 px-4 py-2 text-sm font-medium text-neutral-300 transition hover:border-cyan-500/50 hover:text-cyan-400'
              >
                <Shield className='h-4 w-4' />
                Admin
              </Link>
            )}
            <Link
              to='/chat'
              className='rounded-full bg-cyan-600 px-6 py-2 font-semibold text-white shadow-lg transition-all hover:bg-cyan-500'
            >
              Ir para o Chat
            </Link>
          </div>
        ) : (
          <Link
            to='/login'
            className='rounded-full bg-cyan-600 px-6 py-2 font-semibold text-white shadow-lg transition-all hover:bg-cyan-500'
          >
            Login
          </Link>
        )}
      </nav>
    </header>
  );
};
