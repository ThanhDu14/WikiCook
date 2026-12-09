import { useCallback, useEffect, useRef, useState } from 'react';
import { ApiError } from '@/shared/api/client';
import { isOfflineError } from '../lib/problem';

export type Remote<T> =
  | { state: 'loading' }
  | { state: 'data'; data: T }
  | { state: 'offline' }
  | { state: 'notFound' }
  | { state: 'error' };

/**
 * Loads one thing for a page (loading / data / offline / not found / error, FR-022). Without a connection nothing is
 * shown and nothing is kept (FR-025); the page reloads by itself when the browser says it is online again. A result
 * belongs to the inputs it was loaded for: when they change the page is "loading" again without any extra state.
 */
export function useRemote<T>(load: () => Promise<T>, deps: unknown[]) {
  const [attempt, setAttempt] = useState(0);
  const key = `${attempt}:${JSON.stringify(deps)}`;
  const [stored, setStored] = useState<{ key: string; value: Remote<T> } | null>(null);
  const loadRef = useRef(load);
  useEffect(() => {
    loadRef.current = load;
  });

  useEffect(() => {
    let live = true;
    loadRef
      .current()
      .then((data) => live && setStored({ key, value: { state: 'data', data } }))
      .catch((error: unknown) => {
        if (!live) return;
        const value: Remote<T> = isOfflineError(error)
          ? { state: 'offline' }
          : error instanceof ApiError && error.status === 404
            ? { state: 'notFound' }
            : { state: 'error' };
        setStored({ key, value });
      });
    return () => {
      live = false;
    };
  }, [key]);

  const result: Remote<T> = stored && stored.key === key ? stored.value : { state: 'loading' };
  const reload = useCallback(() => setAttempt((n) => n + 1), []);

  useEffect(() => {
    if (result.state !== 'offline') return;
    window.addEventListener('online', reload);
    return () => window.removeEventListener('online', reload);
  }, [result.state, reload]);

  return { result, reload };
}
