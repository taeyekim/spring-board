import { createContext } from 'react';
import type { User } from '../types';

// Context 타입 정의
export interface AuthContextType {
  user: User | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  login: (email: string, password: string) => Promise<void>;
  signup: (email: string, password: string, nickname: string) => Promise<void>;
  logout: () => void;
}

// Context 생성
export const AuthContext = createContext<AuthContextType | null>(null);

