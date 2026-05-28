import { createContext, ReactNode, useContext, useMemo, useState } from 'react';
import { api } from '../api/client';
import { AuthResponse, AuthUser } from '../types/api';

interface AuthContextValue {
  user: AuthUser | null;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const stored = localStorage.getItem('cliniqo_user');
  const [user, setUser] = useState<AuthUser | null>(stored ? JSON.parse(stored) : null);

  const value = useMemo<AuthContextValue>(() => ({
    user,
    async login(email, password) {
      const response = await api.post<{ data: AuthResponse }>('/auth/login', { email, password });
      localStorage.setItem('cliniqo_access_token', response.data.data.accessToken);
      localStorage.setItem('cliniqo_refresh_token', response.data.data.refreshToken);
      localStorage.setItem('cliniqo_user', JSON.stringify(response.data.data.user));
      setUser(response.data.data.user);
    },
    logout() {
      localStorage.removeItem('cliniqo_access_token');
      localStorage.removeItem('cliniqo_refresh_token');
      localStorage.removeItem('cliniqo_user');
      setUser(null);
    },
  }), [user]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}
