import { useAuth } from '../context/AuthContext';

export default function Dashboard() {
  const { user } = useAuth();

  return (
    <div className="page">
      <h1>Welcome, {user.fullName}</h1>
      <p>Role: <strong>{user.role}</strong></p>
      <div className="card-grid">
        <div className="card">
          <h3>Leave</h3>
          <p>Apply for leave or review pending requests from your team.</p>
        </div>
        <div className="card">
          <h3>Attendance</h3>
          <p>Check in/out for today, or view company-wide attendance.</p>
        </div>
        {(user.role === 'ADMIN' || user.role === 'MANAGER') && (
          <div className="card">
            <h3>Employees</h3>
            <p>Manage employee records and view team structure.</p>
          </div>
        )}
      </div>
    </div>
  );
}
