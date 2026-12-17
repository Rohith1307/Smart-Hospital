import { useCallback, useEffect, useRef, useState } from 'react';
import api from '../services/api';

export default function useApiData(path) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const controllerRef = useRef(null);
  const reload = useCallback(async (options = {}) => {
    controllerRef.current?.abort();
    const controller = new AbortController();
    controllerRef.current = controller;
    if (options?.silent !== true) setLoading(true);
    setError('');
    try { setData(await api.get(path, { signal: controller.signal })); }
    catch (requestError) { if (requestError.name !== 'CanceledError') setError(requestError.message); }
    finally { if (!controller.signal.aborted) setLoading(false); }
  }, [path]);
  useEffect(() => { reload(); return () => controllerRef.current?.abort(); }, [reload]);
  useEffect(() => {
    if (!path.startsWith('/api/patients/') || path.includes('/notifications')) return;
    const refresh = () => reload({ silent: true });
    window.addEventListener('medicore:patient-data-changed', refresh);
    return () => window.removeEventListener('medicore:patient-data-changed', refresh);
  }, [path, reload]);
  return { data, loading, error, reload, setData };
}
