import { lazy, Suspense } from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Navbar from './components/Navbar';
import Login from './pages/Login';
import Register from './pages/Register';
import Dashboard from './pages/Dashboard';
import Employees from './pages/Employees';
import LeaveRequests from './pages/LeaveRequests';
import Attendance from './pages/Attendance';

const DemoBanner = import.meta.env.VITE_DEMO === 'true' ? lazy(() => import('./components/DemoBanner')) : null;

function AppRoutes() {
  const { user } = useAuth();

  return (
    <BrowserRouter basename={import.meta.env.BASE_URL}>
      <Navbar />
      <Routes>
        <Route path="/login" element={user ? <Navigate to="/dashboard" /> : <Login />} />
        <Route path="/register" element={user ? <Navigate to="/dashboard" /> : <Register />} />

        <Route path="/dashboard" element={<ProtectedRoute><Dashboard /></ProtectedRoute>} />

        <Route path="/employees" element={
          <ProtectedRoute allowedRoles={['ADMIN', 'MANAGER']}><Employees /></ProtectedRoute>
        } />

        <Route path="/leave" element={<ProtectedRoute><LeaveRequests /></ProtectedRoute>} />
        <Route path="/attendance" element={<ProtectedRoute><Attendance /></ProtectedRoute>} />

        <Route path="/" element={<Navigate to={user ? '/dashboard' : '/login'} />} />
      </Routes>
    </BrowserRouter>
  );
}

export default function App() {
  return (
    <AuthProvider>
      {DemoBanner && <Suspense fallback={null}><DemoBanner /></Suspense>}
      <AppRoutes />
    </AuthProvider>
  );
}
