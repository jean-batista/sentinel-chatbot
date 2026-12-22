import {
  createContext,
  useCallback,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from 'react';
import type { AuthUserResponse, LoginPayload } from '../../interfaces/auth';
import { storage } from '../../adapters/storage';
import { authService } from '../../services/authService';

type AuthUser = Omit<AuthUserResponse, 'token'>;

interface AuthContextData {
  user: AuthUser | null;
  token: string | null;
  isAuthenticated: boolean;
  isAdmin: boolean;
  isSuperAdmin: boolean;
  login: (payload: LoginPayload) => Promise<void>;
  logout: () => void;
  updateSession: (authResponse: AuthUserResponse) => void;
}

const AuthContext = createContext<AuthContextData | undefined>(undefined);

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [token, setToken] = useState<string | null>(() => storage.getToken());
  const [user, setUser] = useState<AuthUser | null>(() =>
    storage.getUser<AuthUser>(),
  );

  const updateSession = useCallback((authResponse: AuthUserResponse) => {
    const { token: newToken, ...userData } = authResponse;
    storage.setToken(newToken);
    storage.setUser(userData);
    setToken(newToken);
    setUser(userData);
  }, []);

  const login = useCallback(
    async (payload: LoginPayload) => {
      const response = await authService.login(payload);
      updateSession(response);
    },
    [updateSession],
  );

  const logout = useCallback(() => {
    storage.clearSession();
    setToken(null);
    setUser(null);
  }, []);

  const value = useMemo<AuthContextData>(
    () => ({
      user,
      token,
      isAuthenticated: Boolean(token && user),
      isAdmin: Boolean(
        user?.roles.includes('ROLE_ADMIN') ||
        user?.roles.includes('ROLE_SUPER_ADMIN'),
      ),
      isSuperAdmin: Boolean(user?.roles.includes('ROLE_SUPER_ADMIN')),
      login,
      logout,
      updateSession,
    }),
    [user, token, login, logout, updateSession],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
};

export const useAuth = (): AuthContextData => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth deve ser utilizado dentro de um AuthProvider.');
  }
  return context;
};
