import { useState } from 'react';
import axios from 'axios';
import { useAuth } from '../hooks/useAuth';
import { userAPI } from '../api/api';

export default function ProfilePage() {
  const { user } = useAuth();

  const [nickname, setNickname] = useState(user?.nickname || '');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setMessage('');
    setError('');

    // 비밀번호 확인
    if (password && password !== confirmPassword) {
      setError('비밀번호가 일치하지 않습니다.');
      return;
    }

    // 변경사항 체크
    if (!nickname.trim() && !password) {
      setError('변경할 내용을 입력해주세요.');
      return;
    }

    setIsLoading(true);

    try {
      await userAPI.updateProfile(
        nickname.trim() || undefined,
        password || undefined
      );
      setMessage('프로필이 성공적으로 수정되었습니다.');
      setPassword('');
      setConfirmPassword('');
    } catch (err: unknown) {
      if (axios.isAxiosError(err)) {
        setError(err.response?.data?.message || '프로필 수정에 실패했습니다.');
      } else {
        setError('프로필 수정에 실패했습니다.');
      }
    } finally {
      setIsLoading(false);
    }
  };

  // 날짜 포맷
  const formatDate = (dateString?: string) => {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric',
    });
  };

  return (
    <div className="min-h-screen bg-slate-900">
      <div className="max-w-2xl mx-auto px-4 py-8">
        <h1 className="text-3xl font-bold text-white mb-8">👤 내 프로필</h1>

        {/* 프로필 정보 */}
        <div className="bg-slate-800 rounded-xl p-6 mb-8">
          <h2 className="text-xl font-semibold text-white mb-4">계정 정보</h2>
          <div className="space-y-3 text-slate-300">
            <div className="flex justify-between">
              <span className="text-slate-400">이메일</span>
              <span>{user?.email}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">닉네임</span>
              <span>{user?.nickname}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">등급</span>
              <span className="text-emerald-400">{user?.role}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-slate-400">가입일</span>
              <span>{formatDate(user?.createdAt)}</span>
            </div>
          </div>
        </div>

        {/* 프로필 수정 폼 */}
        <div className="bg-slate-800 rounded-xl p-6">
          <h2 className="text-xl font-semibold text-white mb-4">프로필 수정</h2>

          {/* 성공 메시지 */}
          {message && (
            <div className="bg-emerald-500/20 border border-emerald-500 text-emerald-400 px-4 py-3 rounded-lg mb-6">
              {message}
            </div>
          )}

          {/* 에러 메시지 */}
          {error && (
            <div className="bg-red-500/20 border border-red-500 text-red-400 px-4 py-3 rounded-lg mb-6">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-6">
            {/* 닉네임 */}
            <div>
              <label className="block text-slate-300 mb-2">닉네임</label>
              <input
                type="text"
                value={nickname}
                onChange={(e) => setNickname(e.target.value)}
                className="w-full px-4 py-3 bg-slate-700 border border-slate-600 rounded-lg text-white focus:outline-none focus:border-emerald-500 transition-colors"
                placeholder="새 닉네임 (2~10자)"
                minLength={2}
                maxLength={10}
              />
            </div>

            {/* 새 비밀번호 */}
            <div>
              <label className="block text-slate-300 mb-2">새 비밀번호</label>
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full px-4 py-3 bg-slate-700 border border-slate-600 rounded-lg text-white focus:outline-none focus:border-emerald-500 transition-colors"
                placeholder="새 비밀번호 (6자 이상)"
                minLength={6}
              />
            </div>

            {/* 비밀번호 확인 */}
            <div>
              <label className="block text-slate-300 mb-2">비밀번호 확인</label>
              <input
                type="password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                className="w-full px-4 py-3 bg-slate-700 border border-slate-600 rounded-lg text-white focus:outline-none focus:border-emerald-500 transition-colors"
                placeholder="비밀번호 확인"
              />
            </div>

            <button
              type="submit"
              disabled={isLoading}
              className="w-full bg-emerald-500 hover:bg-emerald-600 disabled:bg-emerald-800 text-white font-semibold py-3 rounded-lg transition-colors"
            >
              {isLoading ? '저장 중...' : '변경사항 저장'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

