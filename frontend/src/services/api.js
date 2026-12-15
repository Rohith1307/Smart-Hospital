import axios from 'axios';

const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL });

api.interceptors.request.use((config) => {
  if (!import.meta.env.VITE_API_BASE_URL) {
    return Promise.reject(new Error('VITE_API_BASE_URL is not configured. See frontend/.env.example.'));
  }
  const token = sessionStorage.getItem('medicore_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response.data.data,
  (error) => {
    if (axios.isCancel(error)) return Promise.reject(error);
    if (error.response?.status === 401 && !error.config?.url?.startsWith('/api/auth/')) {
      sessionStorage.removeItem('medicore_token');
      window.dispatchEvent(new Event('medicore:unauthorized'));
    }
    const fieldErrors = error.response?.data?.data;
    const details = fieldErrors && typeof fieldErrors === 'object' && !Array.isArray(fieldErrors)
      ? Object.values(fieldErrors).filter(Boolean).join(' ')
      : '';
    return Promise.reject(new Error(details || error.response?.data?.message || error.message || 'Request failed'));
  },
);

export default api;
