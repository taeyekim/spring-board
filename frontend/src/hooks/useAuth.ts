import { useContext } from 'react';
import { AuthContext } from '../context/AuthContextType';

// 커스텀 훅: Context 쉽게 사용하기
export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
}

