import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { authApi } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadUser = useCallback(async () => {
    const token = localStorage.getItem('accessToken');
    const storedUser = localStorage.getItem('user');

    if (token) {
      try {
        const response = await authApi.getMe();
        const userData = response.data;
        localStorage.setItem('user', JSON.stringify(userData));
        setUser(userData);
      } catch {
        if (storedUser) {
          try {
            setUser(JSON.parse(storedUser));
          } catch {
            localStorage.removeItem('accessToken');
            localStorage.removeItem('user');
          }
        }
      }
    }
    setLoading(false);
  }, []);

  useEffect(() => {
    loadUser();
  }, [loadUser]);

  const login = async (email, password) => {
    const response = await authApi.login({ email, password });
    const { accessToken, user: userData } = response.data;
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
    return userData;
  };

  const register = async (data) => {
    const response = await authApi.register(data);
    const { accessToken, user: userData } = response.data;
    localStorage.setItem('accessToken', accessToken);
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
    return userData;
  };

  const logout = () => {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');
    setUser(null);
  };

  const submitFaceCheck = async (imageBase64) => {
    await authApi.faceCheck({ imageBase64 });
    setUser(prev => prev ? { ...prev, faceCheckDone: true } : null);
    const stored = localStorage.getItem('user');
    if (stored) {
      const parsed = JSON.parse(stored);
      parsed.faceCheckDone = true;
      localStorage.setItem('user', JSON.stringify(parsed));
    }
  };

  const refreshUser = useCallback(async () => {
    try {
      const response = await authApi.getMe();
      const userData = response.data;
      localStorage.setItem('user', JSON.stringify(userData));
      setUser(userData);
    } catch {
      logout();
    }
  }, []);

  const value = {
    user,
    loading,
    login,
    register,
    logout,
    submitFaceCheck,
    refreshUser,
    isAuthenticated: !!user,
    isAdmin: user?.role === 'ROLE_ADMIN',
    isVoter: user?.role === 'ROLE_VOTER',
    isApproved: user?.approved === true,
    faceCheckDone: user?.faceCheckDone === true,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}