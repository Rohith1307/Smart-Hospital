import { useEffect } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import useApiData from './useApiData';

export default function useQueue() {
  const state = useApiData('/api/doctors/queue');
  useEffect(() => {
    const wsUrl = import.meta.env.VITE_WS_URL || import.meta.env.VITE_API_BASE_URL;
    let client;
    if (wsUrl) {
      client = new Client({
        webSocketFactory: () => new SockJS(`${wsUrl.replace(/\/$/, '')}/ws`),
        connectHeaders: { Authorization: `Bearer ${sessionStorage.getItem('medicore_token')}` },
        reconnectDelay: 5000,
        onConnect: () => {
          client.subscribe('/topic/queue', (message) => {
            try { state.setData(JSON.parse(message.body)); } catch { state.reload({ silent: true }); }
          });
          state.reload({ silent: true });
        },
      });
      client.activate();
    }
    const fallback = window.setInterval(() => {
      if (!client?.connected && document.visibilityState === 'visible') state.reload({ silent: true });
    }, 30000);
    return () => { window.clearInterval(fallback); client?.deactivate(); };
  }, [state.reload, state.setData]);
  return state;
}
