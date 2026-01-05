import axios from 'axios';
import type { LoginResponse, User, Board, Comment, PageResponse } from '../types';

// Axios 인스턴스 생성
const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL,  // 백엔드 주소
  headers: {
    'Content-Type': 'application/json',
  },
});

// 요청 인터셉터: 모든 요청에 JWT 토큰 자동 첨부
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 응답 인터셉터: 401 에러 시 로그아웃 처리
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('accessToken');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// ============ Auth API ============
export const authAPI = {
  // 회원가입
  signup: (email: string, password: string, nickname: string) =>
    api.post('/auth/signup', { email, password, nickname }),

  // 로그인
  login: (email: string, password: string) =>
    api.post<LoginResponse>('/auth/login', { email, password }),
};

// ============ User API ============
export const userAPI = {
  // 내 프로필 조회
  getProfile: () => 
    api.get<User>('/users/me'),

  // 프로필 수정
  updateProfile: (nickname?: string, password?: string) =>
    api.put<User>('/users/me', { nickname, password }),
};

// ============ Board API ============
export const boardAPI = {
  // 게시글 목록 조회 (페이지네이션)
  getBoards: (page: number = 0, size: number = 10, keyword?: string) =>
    api.get<PageResponse<Board>>('/boards', { 
      params: { page, size, keyword } 
    }),

  // 게시글 상세 조회
  getBoard: (id: number) => 
    api.get<Board>(`/boards/${id}`),

  // 게시글 작성
  createBoard: (title: string, content: string) =>
    api.post<Board>('/boards', { title, content }),

  // 게시글 수정
  updateBoard: (id: number, title: string, content: string) =>
    api.put<Board>(`/boards/${id}`, { title, content }),

  // 게시글 삭제
  deleteBoard: (id: number) => 
    api.delete(`/boards/${id}`),
};

// ============ Comment API ============
export const commentAPI = {
  // 댓글 목록 조회
  getComments: (boardId: number) =>
    api.get<Comment[]>(`/boards/${boardId}/comments`),

  // 댓글 작성
  createComment: (boardId: number, content: string) =>
    api.post<Comment>(`/boards/${boardId}/comments`, { content }),

  // 댓글 수정
  updateComment: (boardId: number, commentId: number, content: string) =>
    api.put<Comment>(`/boards/${boardId}/comments/${commentId}`, { content }),

  // 댓글 삭제
  deleteComment: (boardId: number, commentId: number) =>
    api.delete(`/boards/${boardId}/comments/${commentId}`),
};

export default api;