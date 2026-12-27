import axios from 'axios';

// The demo build has no server: see demo/adapter.js.
const demo = import.meta.env.VITE_DEMO === 'true'
  ? { adapter: async (config) => (await import('../demo/adapter')).demoAdapter(config) }
  : {};

const api = axios.create({
  ...demo,
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
});

// Attach the JWT to every request automatically, once logged in.
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('ems_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// If a token expires/is invalid, the backend returns 401 - kick the user
// back to login rather than showing a broken screen.
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const isAuthCall = error.config?.url?.startsWith('/auth/'); // let the login form show its own error
    if (error.response?.status === 401 && !isAuthCall) {
      localStorage.removeItem('ems_token');
      localStorage.removeItem('ems_user');
      window.location.href = `${import.meta.env.BASE_URL}login`;
    }
    return Promise.reject(error);
  }
);

export default api;
