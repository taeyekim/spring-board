import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../hooks/useAuth';

export default function Header() {
  const { user, isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <header className="bg-slate-800 text-white shadow-lg">
      <div className="max-w-6xl mx-auto px-4 py-4 flex justify-between items-center">
        {/* 로고 */}
        <Link to="/" className="text-2xl font-bold text-emerald-400 hover:text-emerald-300">
          📋 Spring Board
        </Link>

        {/* 네비게이션 */}
        <nav className="flex items-center gap-4">
          <Link 
            to="/boards" 
            className="hover:text-emerald-400 transition-colors"
          >
            게시판
          </Link>

          {isAuthenticated ? (
            <>
              <Link 
                to="/profile" 
                className="hover:text-emerald-400 transition-colors"
              >
                {user?.nickname}님
              </Link>
              <button
                onClick={handleLogout}
                className="bg-red-500 hover:bg-red-600 px-4 py-2 rounded-lg transition-colors"
              >
                로그아웃
              </button>
            </>
          ) : (
            <>
              <Link
                to="/login"
                className="hover:text-emerald-400 transition-colors"
              >
                로그인
              </Link>
              <Link
                to="/signup"
                className="bg-emerald-500 hover:bg-emerald-600 px-4 py-2 rounded-lg transition-colors"
              >
                회원가입
              </Link>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}