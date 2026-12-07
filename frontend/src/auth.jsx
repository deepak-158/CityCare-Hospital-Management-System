import { createContext, useContext, useEffect, useState } from 'react';
import { setUnauthorizedHandler } from './api.js';

const AuthCtx = createContext(null);
export const useAuth = () => useContext(AuthCtx);

export const homeFor = (user) => {
  if (!user) return '/login';
  if (user.roles.includes('ADMIN')) return '/admin';
  if (user.roles.includes('DOCTOR')) return '/doctor';
  return '/patient';
};

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('user')); } catch { return null; }
  });

  const login = (data) => {
    const u = { id: data.userId, username: data.username, roles: data.roles };
    localStorage.setItem('jwt', data.jwt);
    localStorage.setItem('user', JSON.stringify(u));
    setUser(u);
  };
  const logout = () => {
    localStorage.removeItem('jwt');
    localStorage.removeItem('user');
    setUser(null);
  };

  useEffect(() => { setUnauthorizedHandler(logout); }, []);

  return <AuthCtx.Provider value={{ user, login, logout }}>{children}</AuthCtx.Provider>;
}
