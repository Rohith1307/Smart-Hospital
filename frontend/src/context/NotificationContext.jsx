import { createContext, useContext, useEffect } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { useAuth } from './AuthContext';
import useApiData from '../hooks/useApiData';
import api from '../services/api';

const NotificationContext = createContext(null);

export function NotificationProvider({ role, children }) {
  const { token } = useAuth();
  const base = `/api/${role === 'patient' ? 'patients' : `${role}s`}/me/notifications`;
  const state = useApiData(base);

  useEffect(() => {
    const wsUrl = import.meta.env.VITE_WS_URL || import.meta.env.VITE_API_BASE_URL;
    if (!wsUrl || !token) return;
    const client = new Client({
      webSocketFactory: () => new SockJS(`${wsUrl.replace(/\/$/, '')}/ws`),
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 5000,
      onConnect: () => {
        const refresh = () => {
          state.reload();
          if (role === 'patient') window.dispatchEvent(new Event('medicore:patient-data-changed'));
        };
        client.subscribe('/user/queue/notifications', refresh);
        refresh();
      },
    });
    client.activate();
    return () => { client.deactivate(); };
  }, [token, role, state.reload]);

  async function markRead(id) {
    await api.put(`${base}/${id}/read`);
    state.setData((current) => current?.map((item) => item.id === id ? { ...item, isRead: true } : item));
  }

  async function deleteOne(id) {
    await api.delete(`/api/notifications/${id}`);
    state.setData((current) => current?.filter((item) => item.id !== id));
  }

  async function deleteSelected(ids) {
    await api.post('/api/notifications/delete-selected', { ids });
    const selected = new Set(ids);
    state.setData((current) => current?.filter((item) => !selected.has(item.id)));
  }

  async function clearAll() {
    await api.delete('/api/notifications');
    await state.reload();
  }

  return <NotificationContext.Provider value={{ ...state, markRead, deleteOne, deleteSelected, clearAll }}>
    {children}
  </NotificationContext.Provider>;
}

export function useNotifications() {
  const value = useContext(NotificationContext);
  if (!value) throw new Error('useNotifications must be used within NotificationProvider');
  return value;
}
