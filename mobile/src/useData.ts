import {useEffect, useState} from 'react';
import {message, request} from './api';

export function useData<T>(path: string, token: string, revision = 0, interval = 0) {
  const [data, setData] = useState<T>();
  const [error, setError] = useState('');
  useEffect(() => {
    let mounted = true;
    let working = false;
    async function load() {
      if (working) return;
      working = true;
      try {
        const value = await request<T>(path, token);
        if (mounted) { setData(value); setError(''); }
      } catch (failure) {
        if (mounted) setError(message(failure));
      } finally {
        working = false;
      }
    }
    load();
    const timer = interval > 0 ? setInterval(load, interval) : undefined;
    return () => {
      mounted = false;
      if (timer !== undefined) clearInterval(timer);
    };
  }, [path, token, revision, interval]);
  return {data, error};
}
