import { BrowserRouter, Route, Routes } from "react-router-dom";
import { Home } from "../../pages/Landing";
import { Login } from "../../pages/Login";
import { Register } from "../../pages/Register";
import { MainTemplate } from "../../templates/MainTemplate";

/**
 * Roteador principal da aplicação Sentinel.
 * Utiliza o MainTemplate como rota pai (Layout Route) para envolver
 * as páginas públicas com Navbar e Footer automaticamente.
 */
export function MainRouter() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Rotas que compartilham o mesmo Navbar e Footer */}
        <Route element={<MainTemplate />}>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="*" element={<Home />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}