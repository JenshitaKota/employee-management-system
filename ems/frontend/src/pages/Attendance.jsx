import { useEffect, useState } from 'react';
import api from '../api/axios';
import { useAuth } from '../context/AuthContext';

export default function Attendance() {
  const { user } = useAuth();
  const [history, setHistory] = useState([]);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const loadHistory = () => {
    api.get(`/attendance/${user.employeeId}/history`).then((res) => setHistory(res.data));
  };

  useEffect(() => { loadHistory(); }, []);

  const handleCheckIn = async () => {
    setError(''); setMessage('');
    try {
      await api.post(`/attendance/${user.employeeId}/check-in`);
      setMessage('Checked in successfully.');
      loadHistory();
    } catch (err) {
      setError(err.response?.data?.error || 'Check-in failed');
    }
  };

  const handleCheckOut = async () => {
    setError(''); setMessage('');
    try {
      await api.post(`/attendance/${user.employeeId}/check-out`);
      setMessage('Checked out successfully.');
      loadHistory();
    } catch (err) {
      setError(err.response?.data?.error || 'Check-out failed');
    }
  };

  return (
    <div className="page">
      <h1>Attendance</h1>
      {error && <p className="error">{error}</p>}
      {message && <p className="success">{message}</p>}

      <div className="button-row">
        <button onClick={handleCheckIn}>Check In</button>
        <button onClick={handleCheckOut}>Check Out</button>
      </div>

      <h2>My History</h2>
      <table className="data-table">
        <thead><tr><th>Date</th><th>Check In</th><th>Check Out</th></tr></thead>
        <tbody>
          {history.map((a) => (
            <tr key={a.id}>
              <td>{a.date}</td>
              <td>{a.checkInTime ? new Date(a.checkInTime).toLocaleTimeString() : '—'}</td>
              <td>{a.checkOutTime ? new Date(a.checkOutTime).toLocaleTimeString() : '—'}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
