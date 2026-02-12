import axios from 'axios';

const API_BASE = '/api';

const api = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (res) => res,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      window.location.href = '/';
    }
    return Promise.reject(error);
  }
);

// Auth
export const authApi = {
  register: (data: { username: string; email: string; password: string }) =>
    api.post('/auth/register', data),
  login: (data: { username: string; password: string }) =>
    api.post('/auth/login', data),
};

// Conversations
export const conversationApi = {
  create: (data: { title: string; channel?: string }) =>
    api.post('/conversations', data),
  list: () => api.get('/conversations'),
  get: (id: number) => api.get(`/conversations/${id}`),
  sendMessage: (id: number, data: { content: string; sender: string; senderType: string }) =>
    api.post(`/conversations/${id}/messages`, data),
  close: (id: number) => api.post(`/conversations/${id}/close`),
  recent: () => api.get('/conversations/recent'),
};

// Analytics
export const analyticsApi = {
  dashboard: () => api.get('/analytics/dashboard'),
};

export default api;
