import { useCallback, useEffect, useState } from 'react';
import api from '../services/api';

export default function useApiData(path) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const reload = useCallback(async () => {
    setLoading(true); setError('');
    try { setData(await api.get(path)); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }, [path]);
  useEffect(() => { reload(); }, [reload]);
  return { data, loading, error, reload, setData };
}
