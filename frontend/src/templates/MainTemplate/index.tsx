import { Outlet } from "react-router-dom";
import { Footer } from "../../components/Footer";
import { Navbar } from "../../components/Navbar";

/**
 * Template base para as páginas públicas do Sentinel.
 * Mantém o Navbar e o Footer fixos enquanto o React Router
 * injeta o conteúdo da página ativa no lugar do <Outlet />.
 */
export const MainTemplate = () => {
  return (
    <div className="flex min-h-screen flex-col justify-between bg-neutral-950 text-white">
      <Navbar />

      <div className="flex-1">
        <Outlet />
      </div>

      <Footer />
    </div>
  );
};