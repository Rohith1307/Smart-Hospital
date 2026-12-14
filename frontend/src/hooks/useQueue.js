import { useEffect } from 'react';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import useApiData from './useApiData';

export default function useQueue() {
  const state = useApiData('/api/doctors/queue');
  useEffect(() => {
    const client = new Client({
      webSocketFactory: () => new SockJS(`${import.meta.env.VITE_WS_URL || 'http://localhost:8080'}/ws`),
      reconnectDelay: 5000,
      onConnect: () => client.subscribe('/topic/queue', (message) => {
        try { state.setData(JSON.parse(message.body)); } catch { state.reload(); }
      }),
    });
    client.activate();
    return () => { client.deactivate(); };
  }, [state.reload, state.setData]);
  return state;
}
