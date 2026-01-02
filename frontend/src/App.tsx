import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import Header from './components/Header';
import PrivateRoute from './components/privateRoute';

// 페이지들
import LoginPage from './pages/LoginPage';
import SignupPage from './pages/SignupPage';
import BoardListPage from './pages/BoardListPage';
import BoardDetailPage from './pages/BoardDetailPage';
import BoardWritePage from './pages/BoardWritePage';
import ProfilePage from './pages/ProfilePage';

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <div className="min-h-screen bg-slate-900">
          {/* 헤더 */}
          <Header />

          {/* 라우터 */}
          <Routes>
            {/* 홈 → 게시판으로 리다이렉트 */}
            <Route path="/" element={<Navigate to="/boards" replace />} />

            {/* 인증 */}
            <Route path="/login" element={<LoginPage />} />
            <Route path="/signup" element={<SignupPage />} />

            {/* 게시판 */}
            <Route path="/boards" element={<BoardListPage />} />
            
            {/* 로그인 필요한 페이지 (구체적인 경로가 먼저!) */}
            <Route
              path="/boards/write"
              element={
                <PrivateRoute>
                  <BoardWritePage />
                </PrivateRoute>
              }
            />
            <Route
              path="/boards/:id/edit"
              element={
                <PrivateRoute>
                  <BoardWritePage />
                </PrivateRoute>
              }
            />
            
            {/* :id 파라미터 경로는 맨 마지막에! */}
            <Route path="/boards/:id" element={<BoardDetailPage />} />
            <Route
              path="/profile"
              element={
                <PrivateRoute>
                  <ProfilePage />
                </PrivateRoute>
              }
            />

            {/* 404 */}
            <Route
              path="*"
              element={
                <div className="min-h-screen bg-slate-900 flex items-center justify-center">
                  <div className="text-center">
                    <h1 className="text-6xl font-bold text-slate-600 mb-4">404</h1>
                    <p className="text-slate-400">페이지를 찾을 수 없습니다.</p>
                  </div>
                </div>
              }
            />
          </Routes>
        </div>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
