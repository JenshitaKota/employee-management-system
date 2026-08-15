import { useEffect, useState } from 'react';
import api from '../api/axios';
import { useAuth } from '../context/AuthContext';

export default function Employees() {
  const { user } = useAuth();
  const [employees, setEmployees] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/employees')
      .then((res) => setEmployees(res.data))
      .catch((err) => setError(err.response?.data?.error || 'Failed to load employees'));
  }, []);

  const handleDelete = async (id) => {
    if (!window.confirm('Remove this employee?')) return;
    try {
      await api.delete(`/employees/${id}`);
      setEmployees(employees.filter((e) => e.id !== id));
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to delete');
    }
  };

  return (
    <div className="page">
      <h1>Employees</h1>
      {error && <p className="error">{error}</p>}
      <table className="data-table">
        <thead>
          <tr>
            <th>Name</th><th>Email</th><th>Department</th><th>Designation</th>
            <th>Role</th><th>Manager</th><th>Leave Balance</th>
            {user.role === 'ADMIN' && <th>Actions</th>}
          </tr>
        </thead>
        <tbody>
          {employees.map((e) => (
            <tr key={e.id}>
              <td>{e.fullName}</td>
              <td>{e.email}</td>
              <td>{e.department}</td>
              <td>{e.designation}</td>
              <td>{e.role}</td>
              <td>{e.managerName || '—'}</td>
              <td>{e.annualLeaveBalance}</td>
              {user.role === 'ADMIN' && (
                <td><button onClick={() => handleDelete(e.id)}>Delete</button></td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
