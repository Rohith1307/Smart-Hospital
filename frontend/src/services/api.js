import axios from 'axios';

const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080' });

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('medicore_token');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (response) => response.data.data,
  (error) => {
    if (error.response?.status === 401 && !error.config?.url?.startsWith('/api/auth/')) {
      sessionStorage.removeItem('medicore_token');
      window.dispatchEvent(new Event('medicore:unauthorized'));
    }
    return Promise.reject(new Error(error.response?.data?.message || error.message || 'Request failed'));
  },
);

export default api;
