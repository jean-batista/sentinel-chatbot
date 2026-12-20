import { Outlet } from "react-router-dom";

/**
 * Template base para as páginas autenticadas (Chat, Configurações, Admin).
 * Ocupa 100% da altura da tela (h-screen) sem Navbar e Footer públicos,
 * permitindo que cada tela gerencie sua própria Sidebar/Header.
 */
export const AuthTemplate = () => {
  return (
    <div className="h-screen w-full overflow-hidden bg-neutral-950 text-white antialiased">
      <Outlet />
    </div>
  );
};