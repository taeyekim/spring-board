import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import axios from 'axios';
import { boardAPI } from '../api/api';
import { useAuth } from '../hooks/useAuth';
import type { Board, PageResponse } from '../types';

export default function BoardListPage() {
  const [boards, setBoards] = useState<Board[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [keyword, setKeyword] = useState('');
  const [searchInput, setSearchInput] = useState('');
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  const { isAuthenticated } = useAuth();

  // 게시글 목록 가져오기
  const fetchBoards = async () => {
    setIsLoading(true);
    setError('');
    try {
      const response = await boardAPI.getBoards(page, 10, keyword || undefined);
      const data: PageResponse<Board> = response.data;
      setBoards(data.content);
      setTotalPages(data.totalPages);
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        setError(err.response?.data?.message || '게시글을 불러오는데 실패했습니다.');
      } else {
        setError('게시글을 불러오는데 실패했습니다.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchBoards();
  }, [page, keyword]);

  // 검색
  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    setPage(0);
    setKeyword(searchInput);
  };

  // 날짜 포맷
  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
    });
  };

  return (
    <div className="min-h-screen bg-slate-900">
      <div className="max-w-6xl mx-auto px-4 py-8">
        {/* 헤더 */}
        <div className="flex justify-between items-center mb-8">
          <h1 className="text-3xl font-bold text-white">📋 게시판</h1>
          {isAuthenticated && (
            <Link
              to="/boards/write"
              className="bg-emerald-500 hover:bg-emerald-600 text-white px-6 py-3 rounded-lg font-semibold transition-colors"
            >
              ✏️ 글쓰기
            </Link>
          )}
        </div>

        {/* 검색 */}
        <form onSubmit={handleSearch} className="mb-6">
          <div className="flex gap-2">
            <input
              type="text"
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              placeholder="검색어를 입력하세요..."
              className="flex-1 px-4 py-3 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-emerald-500 transition-colors"
            />
            <button
              type="submit"
              className="bg-slate-700 hover:bg-slate-600 text-white px-6 py-3 rounded-lg transition-colors"
            >
              🔍 검색
            </button>
          </div>
        </form>

        {/* 로딩 */}
        {isLoading ? (
          <div className="text-center text-slate-400 py-20">로딩 중...</div>
        ) : error ? (
          /* 에러 메시지 */
          <div className="bg-red-500/20 border border-red-500 text-red-400 px-4 py-3 rounded-lg">
            {error}
          </div>
        ) : boards.length === 0 ? (
          <div className="text-center text-slate-400 py-20">
            게시글이 없습니다.
          </div>
        ) : (
          <>
            {/* 게시글 목록 */}
            <div className="bg-slate-800 rounded-xl overflow-hidden">
              <table className="w-full">
                <thead className="bg-slate-700">
                  <tr>
                    <th className="px-6 py-4 text-left text-slate-300 font-semibold">제목</th>
                    <th className="px-6 py-4 text-center text-slate-300 font-semibold w-32">작성자</th>
                    <th className="px-6 py-4 text-center text-slate-300 font-semibold w-24">조회수</th>
                    <th className="px-6 py-4 text-center text-slate-300 font-semibold w-32">작성일</th>
                  </tr>
                </thead>
                <tbody>
                  {boards.map((board) => (
                    <tr
                      key={board.id}
                      className="border-t border-slate-700 hover:bg-slate-700/50 transition-colors"
                    >
                      <td className="px-6 py-4">
                        <Link
                          to={`/boards/${board.id}`}
                          className="text-white hover:text-emerald-400 transition-colors"
                        >
                          {board.title}
                        </Link>
                      </td>
                      <td className="px-6 py-4 text-center text-slate-400">
                        {board.authorNickname}
                      </td>
                      <td className="px-6 py-4 text-center text-slate-400">
                        {board.viewCount}
                      </td>
                      <td className="px-6 py-4 text-center text-slate-400">
                        {formatDate(board.createdAt)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            {/* 페이지네이션 */}
            {totalPages > 1 && (
              <div className="flex justify-center gap-2 mt-6">
                <button
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                  disabled={page === 0}
                  className="px-4 py-2 bg-slate-700 hover:bg-slate-600 disabled:bg-slate-800 disabled:text-slate-600 text-white rounded-lg transition-colors"
                >
                  이전
                </button>
                <span className="px-4 py-2 text-slate-400">
                  {page + 1} / {totalPages}
                </span>
                <button
                  onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                  disabled={page === totalPages - 1}
                  className="px-4 py-2 bg-slate-700 hover:bg-slate-600 disabled:bg-slate-800 disabled:text-slate-600 text-white rounded-lg transition-colors"
                >
                  다음
                </button>
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}

