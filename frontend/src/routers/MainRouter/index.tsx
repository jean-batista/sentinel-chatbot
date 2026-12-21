import { BrowserRouter, Route, Routes } from "react-router-dom";
import { Chat } from "../../pages/Chat";
import { Home } from "../../pages/Landing";
import { Login } from "../../pages/Login";
import { Register } from "../../pages/Register";
import { AuthTemplate } from "../../templates/AuthTemplate";
import { MainTemplate } from "../../templates/MainTemplate";
import { Settings } from "../../pages/Settings";
import { Admin } from "../../pages/Admin";

/**
 * Roteador principal da aplicação Sentinel.
 * - MainTemplate: páginas públicas (com Navbar e Footer).
 * - AuthTemplate: área logada em tela cheia (sem Navbar e Footer públicos).
 */
export function MainRouter() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Rotas públicas */}
        <Route element={<MainTemplate />}>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="*" element={<Home />} />
        </Route>

        {/* Rotas autenticadas */}
        <Route element={<AuthTemplate />}>
          <Route path="/chat" element={<Chat />} />
          <Route path="/settings" element={<Settings />} />
          <Route path="/admin" element={<Admin />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}