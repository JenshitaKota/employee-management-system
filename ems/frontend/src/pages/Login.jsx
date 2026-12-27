import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// Shown only when the build sets a demo password. The Admin login is in the browser demo only.
const DEMO_PASSWORD = import.meta.env.VITE_DEMO_PASSWORD;
const DEMO_ROLES = ['Employee', 'Manager', ...(import.meta.env.VITE_DEMO === 'true' ? ['Admin'] : [])];

export default function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await login(email, password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.error || 'Login failed. Check your credentials.');
    }
  };

  return (
    <div className="auth-page">
      <form className="auth-form" onSubmit={handleSubmit}>
        <h1>EMS Login</h1>
        {error && <p className="error">{error}</p>}
        <input type="email" placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <input type="password" placeholder="Password" value={password} onChange={(e) => setPassword(e.target.value)} required />
        <button type="submit">Log In</button>
        {DEMO_PASSWORD && (
          <div className="demo-logins">
            <span>Try it as</span>
            {DEMO_ROLES.map((role) => (
              <button key={role} type="button" onClick={() => {
                setEmail(`${role.toLowerCase()}@ems.demo`);
                setPassword(DEMO_PASSWORD);
              }}>{role}</button>
            ))}
          </div>
        )}
        <p>No account? <Link to="/register">Register</Link></p>
      </form>
    </div>
  );
}
