import { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import axios from 'axios';
import { boardAPI } from '../api/api';

export default function BoardWritePage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const isEditMode = !!id;

  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');

  // 수정 모드일 때 기존 데이터 불러오기
  useEffect(() => {
    if (isEditMode) {
      const fetchBoard = async () => {
        try {
          const response = await boardAPI.getBoard(Number(id));
          setTitle(response.data.title);
          setContent(response.data.content);
        } catch (err: unknown) {
          if (axios.isAxiosError(err)) {
            setError(err.response?.data?.message || '게시글을 불러오는데 실패했습니다.');
          } else {
            setError('게시글을 불러오는데 실패했습니다.');
          }
        }
      };
      fetchBoard();
    }
  }, [id, isEditMode]);

  // 폼 제출
  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!title.trim() || !content.trim()) {
      setError('제목과 내용을 모두 입력해주세요.');
      return;
    }

    setIsLoading(true);
    setError('');

    try {
      if (isEditMode) {
        await boardAPI.updateBoard(Number(id), title, content);
        navigate(`/boards/${id}`);
      } else {
        const response = await boardAPI.createBoard(title, content);
        navigate(`/boards/${response.data.id}`);
      }
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        setError(err.response?.data?.message || '저장에 실패했습니다.');
      } else {
        setError('저장에 실패했습니다.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-slate-900">
      <div className="max-w-4xl mx-auto px-4 py-8">
        <h1 className="text-3xl font-bold text-white mb-8">
          {isEditMode ? '✏️ 게시글 수정' : '✏️ 새 글 작성'}
        </h1>

        {/* 에러 메시지 */}
        {error && (
          <div className="bg-red-500/20 border border-red-500 text-red-400 px-4 py-3 rounded-lg mb-6">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-6">
          {/* 제목 */}
          <div>
            <label className="block text-slate-300 mb-2 font-medium">제목</label>
            <input
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="w-full px-4 py-3 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-emerald-500 transition-colors"
              placeholder="제목을 입력하세요"
              maxLength={100}
              required
            />
          </div>

          {/* 내용 */}
          <div>
            <label className="block text-slate-300 mb-2 font-medium">내용</label>
            <textarea
              value={content}
              onChange={(e) => setContent(e.target.value)}
              className="w-full px-4 py-3 bg-slate-800 border border-slate-700 rounded-lg text-white focus:outline-none focus:border-emerald-500 transition-colors resize-none"
              placeholder="내용을 입력하세요"
              rows={15}
              required
            />
          </div>

          {/* 버튼 */}
          <div className="flex justify-end gap-4">
            <button
              type="button"
              onClick={() => navigate(-1)}
              className="px-6 py-3 bg-slate-700 hover:bg-slate-600 text-white rounded-lg transition-colors"
            >
              취소
            </button>
            <button
              type="submit"
              disabled={isLoading}
              className="px-6 py-3 bg-emerald-500 hover:bg-emerald-600 disabled:bg-emerald-800 text-white font-semibold rounded-lg transition-colors"
            >
              {isLoading ? '저장 중...' : isEditMode ? '수정하기' : '작성하기'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

