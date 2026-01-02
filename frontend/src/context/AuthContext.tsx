import { useState, useEffect, type ReactNode } from 'react';
import { authAPI, userAPI } from '../api/api';
import { AuthContext } from './AuthContextType';

// Provider 컴포넌트
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<import('../types').User | null>(null);
  const [isLoading, setIsLoading] = useState(true);

  // 앱 시작 시 토큰이 있으면 사용자 정보 가져오기
  useEffect(() => {
    const initAuth = async () => {
      const token = localStorage.getItem('accessToken');
      if (token) {
        try {
          const response = await userAPI.getProfile();
          setUser(response.data);
        } catch {
          // 토큰이 만료되었거나 유효하지 않음
          localStorage.removeItem('accessToken');
        }
      }
      setIsLoading(false);
    };

    initAuth();
  }, []);

  // 로그인
  const login = async (email: string, password: string) => {
    const response = await authAPI.login(email, password);
    const { accessToken } = response.data;
    
    // 토큰 저장
    localStorage.setItem('accessToken', accessToken);
    
    // 사용자 정보 가져오기
    const userResponse = await userAPI.getProfile();
    setUser(userResponse.data);
  };

  // 회원가입
  const signup = async (email: string, password: string, nickname: string) => {
    await authAPI.signup(email, password, nickname);
    // 회원가입 후 자동 로그인
    await login(email, password);
  };

  // 로그아웃
  const logout = () => {
    localStorage.removeItem('accessToken');
    setUser(null);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        isAuthenticated: !!user,
        isLoading,
        login,
        signup,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
