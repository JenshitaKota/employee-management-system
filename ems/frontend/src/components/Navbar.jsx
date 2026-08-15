import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  if (!user) return null;

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-brand">EMS</div>
      <div className="navbar-links">
        <Link to="/dashboard">Dashboard</Link>
        {(user.role === 'ADMIN' || user.role === 'MANAGER') && <Link to="/employees">Employees</Link>}
        <Link to="/leave">Leave</Link>
        <Link to="/attendance">Attendance</Link>
      </div>
      <div className="navbar-user">
        <span>{user.fullName} · {user.role}</span>
        <button onClick={handleLogout}>Logout</button>
      </div>
    </nav>
  );
}
