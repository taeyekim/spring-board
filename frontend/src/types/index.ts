// 사용자 관련 타입
export interface User {
    id: number;
    email: string;
    nickname: string;
    role: string;
    createdAt: string;
  }
  
  // 게시글 관련 타입
  export interface Board {
    id: number;
    title: string;
    content: string;
    authorNickname: string;
    viewCount: number;
    createdAt: string;
    updatedAt: string;
  }
  
  // 댓글 관련 타입
  export interface Comment {
    id: number;
    content: string;
    authorNickname: string;
    createdAt: string;
    updatedAt: string;
  }
  
  // 로그인 응답 타입
  export interface LoginResponse {
    email: string;
    nickname: string;
    accessToken: string;
    tokenType: string;
  }
  
  // 페이지네이션 응답 타입
  export interface PageResponse<T> {
    content: T[];
    totalPages: number;
    totalElements: number;
    size: number;
    number: number;
  }