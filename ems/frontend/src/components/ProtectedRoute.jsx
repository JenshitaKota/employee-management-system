import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

/**
 * Route guard: redirects to /login if not authenticated, and to a
 * "not authorized" state if the user's role isn't in `allowedRoles`.
 * This is the frontend's RBAC layer - purely a UX convenience though,
 * since the real enforcement lives in the backend (never trust the client).
 */
export default function ProtectedRoute({ children, allowedRoles }) {
  const { user } = useAuth();

  if (!user) return <Navigate to="/login" replace />;

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return <div className="page"><p>You don't have permission to view this page.</p></div>;
  }

  return children;
}
