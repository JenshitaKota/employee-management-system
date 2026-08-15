import { useEffect, useState } from 'react';
import api from '../api/axios';
import { useAuth } from '../context/AuthContext';

export default function LeaveRequests() {
  const { user } = useAuth();
  const isApprover = user.role === 'MANAGER' || user.role === 'ADMIN';

  const [myRequests, setMyRequests] = useState([]);
  const [pending, setPending] = useState([]);
  const [form, setForm] = useState({ startDate: '', endDate: '', reason: '' });
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');

  const loadMyRequests = () => {
    api.get(`/leave/employee/${user.employeeId}`).then((res) => setMyRequests(res.data));
  };

  const loadPending = () => {
    const url = user.role === 'ADMIN' ? '/leave/pending' : `/leave/manager/${user.employeeId}/pending`;
    api.get(url).then((res) => setPending(res.data));
  };

  useEffect(() => {
    loadMyRequests();
    if (isApprover) loadPending();
  }, []);

  const handleApply = async (e) => {
    e.preventDefault();
    setError(''); setMessage('');
    try {
      await api.post(`/leave/apply/${user.employeeId}`, form);
      setMessage('Leave request submitted.');
      setForm({ startDate: '', endDate: '', reason: '' });
      loadMyRequests();
    } catch (err) {
      setError(err.response?.data?.error || 'Failed to submit request');
    }
  };

  const handleDecision = async (id, decision) => {
    try {
      await api.put(`/leave/${id}/${decision}?reviewerEmployeeId=${user.employeeId}`);
      loadPending();
    } catch (err) {
      setError(err.response?.data?.error || 'Action failed');
    }
  };

  return (
    <div className="page">
      <h1>Leave</h1>
      {error && <p className="error">{error}</p>}
      {message && <p className="success">{message}</p>}

      <section>
        <h2>Apply for Leave</h2>
        <form className="inline-form" onSubmit={handleApply}>
          <input type="date" value={form.startDate} onChange={(e) => setForm({ ...form, startDate: e.target.value })} required />
          <input type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} required />
          <input type="text" placeholder="Reason" value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} />
          <button type="submit">Apply</button>
        </form>
      </section>

      <section>
        <h2>My Requests</h2>
        <table className="data-table">
          <thead><tr><th>Start</th><th>End</th><th>Reason</th><th>Status</th></tr></thead>
          <tbody>
            {myRequests.map((r) => (
              <tr key={r.id}>
                <td>{r.startDate}</td><td>{r.endDate}</td><td>{r.reason}</td>
                <td><span className={`badge badge-${r.status.toLowerCase()}`}>{r.status}</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {isApprover && (
        <section>
          <h2>Pending Approvals</h2>
          <table className="data-table">
            <thead><tr><th>Employee</th><th>Start</th><th>End</th><th>Reason</th><th>Actions</th></tr></thead>
            <tbody>
              {pending.map((r) => (
                <tr key={r.id}>
                  <td>{r.employee.fullName}</td><td>{r.startDate}</td><td>{r.endDate}</td><td>{r.reason}</td>
                  <td>
                    <button onClick={() => handleDecision(r.id, 'approve')}>Approve</button>
                    <button onClick={() => handleDecision(r.id, 'reject')}>Reject</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}
    </div>
  );
}
