import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Chat } from '../../pages/Chat';
import { Home } from '../../pages/Landing';
import { Login } from '../../pages/Login';
import { Register } from '../../pages/Register';
import { AuthTemplate } from '../../templates/AuthTemplate';
import { MainTemplate } from '../../templates/MainTemplate';
import { Settings } from '../../pages/Settings';
import { Admin } from '../../pages/Admin';
import { ProtectedRoute } from '../ProtectedRouter';

export const MainRouter = () => {
  return (
    <BrowserRouter>
      <Routes>
        {/* Rotas públicas */}
        <Route element={<MainTemplate />}>
          <Route path='/' element={<Home />} />
          <Route path='/login' element={<Login />} />
          <Route path='/register' element={<Register />} />
        </Route>

        <Route element={<AuthTemplate />}>
          {/* Rotas autenticadas */}
          <Route element={<ProtectedRoute />}>
            <Route path='/chat' element={<Chat />} />
            <Route path='/settings' element={<Settings />} />
          </Route>

          {/* Rotas de administração */}
          <Route element={<ProtectedRoute requireAdmin />}>
            <Route path='/admin' element={<Admin />} />
          </Route>

          <Route path='*' element={<Navigate to='/' replace />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
};
