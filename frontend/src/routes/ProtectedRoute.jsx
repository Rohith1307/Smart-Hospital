import { Navigate, Outlet } from 'react-router-dom';
import { useAuth, homeFor } from '../context/AuthContext';

export default function ProtectedRoute({ role }) {
  const { token, user, loading } = useAuth();
  if (loading) return <div className="grid min-h-screen place-items-center text-muted" role="status">Loading your workspace…</div>;
  if (!token || !user) return <Navigate to="/login" replace />;
  if (role && !user.roles?.includes(`ROLE_${role}`)) return <Navigate to={homeFor(user.roles)} replace />;
  return <Outlet />;
}
