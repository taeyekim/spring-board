import { useState, useEffect } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import axios from 'axios';
import { boardAPI, commentAPI } from '../api/api';
import { useAuth } from '../hooks/useAuth';
import type { Board, Comment } from '../types';

export default function BoardDetailPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { user, isAuthenticated } = useAuth();

  const [board, setBoard] = useState<Board | null>(null);
  const [comments, setComments] = useState<Comment[]>([]);
  const [newComment, setNewComment] = useState('');
  const [editingCommentId, setEditingCommentId] = useState<number | null>(null);
  const [editingContent, setEditingContent] = useState('');
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState('');

  // 게시글 & 댓글 가져오기
  useEffect(() => {
    const fetchData = async () => {
      if (!id) return;
      setIsLoading(true);
      try {
        const [boardRes, commentsRes] = await Promise.all([
          boardAPI.getBoard(Number(id)),
          commentAPI.getComments(Number(id)),
        ]);
        setBoard(boardRes.data);
        setComments(commentsRes.data);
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
    fetchData();
  }, [id]);

  // 게시글 삭제
  const handleDeleteBoard = async () => {
    if (!window.confirm('정말 삭제하시겠습니까?')) return;
    try {
      await boardAPI.deleteBoard(Number(id));
      navigate('/boards');
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        alert(err.response?.data?.message || '삭제에 실패했습니다.');
      } else {
        alert('삭제에 실패했습니다.');
      }
    }
  };

  // 댓글 작성
  const handleSubmitComment = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newComment.trim()) return;
    try {
      const response = await commentAPI.createComment(Number(id), newComment);
      setComments([response.data, ...comments]);
      setNewComment('');
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        alert(err.response?.data?.message || '댓글 작성에 실패했습니다.');
      } else {
        alert('댓글 작성에 실패했습니다.');
      }
    }
  };

  // 댓글 수정
  const handleUpdateComment = async (commentId: number) => {
    if (!editingContent.trim()) return;
    try {
      const response = await commentAPI.updateComment(Number(id), commentId, editingContent);
      setComments(comments.map((c) => (c.id === commentId ? response.data : c)));
      setEditingCommentId(null);
      setEditingContent('');
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        alert(err.response?.data?.message || '댓글 수정에 실패했습니다.');
      } else {
        alert('댓글 수정에 실패했습니다.');
      }
    }
  };

  // 댓글 삭제
  const handleDeleteComment = async (commentId: number) => {
    if (!window.confirm('댓글을 삭제하시겠습니까?')) return;
    try {
      await commentAPI.deleteComment(Number(id), commentId);
      setComments(comments.filter((c) => c.id !== commentId));
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        alert(err.response?.data?.message || '댓글 삭제에 실패했습니다.');
      } else {
        alert('댓글 삭제에 실패했습니다.');
      }
    }
  };

  // 날짜 포맷
  const formatDate = (dateString: string) => {
    const date = new Date(dateString);
    return date.toLocaleString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-slate-900 flex items-center justify-center">
        <div className="text-white text-xl">로딩 중...</div>
      </div>
    );
  }

  if (error || !board) {
    return (
      <div className="min-h-screen bg-slate-900 flex items-center justify-center">
        <div className="text-red-400 text-xl">{error || '게시글을 찾을 수 없습니다.'}</div>
      </div>
    );
  }

  const isAuthor = user?.nickname === board.authorNickname;

  return (
    <div className="min-h-screen bg-slate-900">
      <div className="max-w-4xl mx-auto px-4 py-8">
        {/* 뒤로가기 */}
        <Link
          to="/boards"
          className="inline-flex items-center text-slate-400 hover:text-white mb-6 transition-colors"
        >
          ← 목록으로
        </Link>

        {/* 게시글 */}
        <article className="bg-slate-800 rounded-xl p-8 mb-8">
          {/* 제목 */}
          <h1 className="text-3xl font-bold text-white mb-4">{board.title}</h1>

          {/* 메타 정보 */}
          <div className="flex items-center justify-between text-slate-400 mb-6 pb-6 border-b border-slate-700">
            <div className="flex items-center gap-4">
              <span>👤 {board.authorNickname}</span>
              <span>📅 {formatDate(board.createdAt)}</span>
              <span>👁️ {board.viewCount}</span>
            </div>
            {isAuthor && (
              <div className="flex gap-2">
                <Link
                  to={`/boards/${id}/edit`}
                  className="text-emerald-400 hover:text-emerald-300 transition-colors"
                >
                  수정
                </Link>
                <button
                  onClick={handleDeleteBoard}
                  className="text-red-400 hover:text-red-300 transition-colors"
                >
                  삭제
                </button>
              </div>
            )}
          </div>

          {/* 내용 */}
          <div className="text-slate-300 whitespace-pre-wrap leading-relaxed">
            {board.content}
          </div>
        </article>

        {/* 댓글 섹션 */}
        <section className="bg-slate-800 rounded-xl p-8">
          <h2 className="text-xl font-bold text-white mb-6">
            💬 댓글 ({comments.length})
          </h2>

          {/* 댓글 작성 */}
          {isAuthenticated ? (
            <form onSubmit={handleSubmitComment} className="mb-6">
              <textarea
                value={newComment}
                onChange={(e) => setNewComment(e.target.value)}
                placeholder="댓글을 입력하세요..."
                className="w-full px-4 py-3 bg-slate-700 border border-slate-600 rounded-lg text-white focus:outline-none focus:border-emerald-500 transition-colors resize-none"
                rows={3}
              />
              <div className="flex justify-end mt-2">
                <button
                  type="submit"
                  className="bg-emerald-500 hover:bg-emerald-600 text-white px-6 py-2 rounded-lg transition-colors"
                >
                  댓글 작성
                </button>
              </div>
            </form>
          ) : (
            <p className="text-slate-400 mb-6">
              댓글을 작성하려면{' '}
              <Link to="/login" className="text-emerald-400 hover:text-emerald-300">
                로그인
              </Link>
              이 필요합니다.
            </p>
          )}

          {/* 댓글 목록 */}
          <div className="space-y-4">
            {comments.length === 0 ? (
              <p className="text-slate-400 text-center py-8">
                아직 댓글이 없습니다. 첫 댓글을 작성해보세요!
              </p>
            ) : (
              comments.map((comment) => (
                <div
                  key={comment.id}
                  className="bg-slate-700/50 rounded-lg p-4"
                >
                  {editingCommentId === comment.id ? (
                    // 수정 모드
                    <div>
                      <textarea
                        value={editingContent}
                        onChange={(e) => setEditingContent(e.target.value)}
                        className="w-full px-3 py-2 bg-slate-600 border border-slate-500 rounded-lg text-white focus:outline-none focus:border-emerald-500 resize-none"
                        rows={2}
                      />
                      <div className="flex justify-end gap-2 mt-2">
                        <button
                          onClick={() => setEditingCommentId(null)}
                          className="text-slate-400 hover:text-white px-3 py-1 transition-colors"
                        >
                          취소
                        </button>
                        <button
                          onClick={() => handleUpdateComment(comment.id)}
                          className="bg-emerald-500 hover:bg-emerald-600 text-white px-3 py-1 rounded transition-colors"
                        >
                          수정
                        </button>
                      </div>
                    </div>
                  ) : (
                    // 일반 모드
                    <>
                      <div className="flex justify-between items-start mb-2">
                        <div className="flex items-center gap-2 text-sm">
                          <span className="text-emerald-400 font-medium">
                            {comment.authorNickname}
                          </span>
                          <span className="text-slate-500">
                            {formatDate(comment.createdAt)}
                          </span>
                        </div>
                        {user?.nickname === comment.authorNickname && (
                          <div className="flex gap-2 text-sm">
                            <button
                              onClick={() => {
                                setEditingCommentId(comment.id);
                                setEditingContent(comment.content);
                              }}
                              className="text-slate-400 hover:text-white transition-colors"
                            >
                              수정
                            </button>
                            <button
                              onClick={() => handleDeleteComment(comment.id)}
                              className="text-red-400 hover:text-red-300 transition-colors"
                            >
                              삭제
                            </button>
                          </div>
                        )}
                      </div>
                      <p className="text-slate-300 whitespace-pre-wrap">
                        {comment.content}
                      </p>
                    </>
                  )}
                </div>
              ))
            )}
          </div>
        </section>
      </div>
    </div>
  );
}

