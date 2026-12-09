import { useEffect, useRef } from 'react';
import { useAuth } from '@/features/auth/useAuth';
import { clearDrafts } from './recovery';

/** Expired/offline sessions retain their account; explicit logout and account switches clear private copies. */
export function useDraftPrivacy() {
  const { account } = useAuth();
  const owner = account ? `${account.id}:${account.email}` : undefined;
  const previous = useRef(owner);
  useEffect(() => {
    if (previous.current && previous.current !== owner) void clearDrafts(previous.current).catch(() => undefined);
    previous.current = owner;
  }, [owner]);
}
