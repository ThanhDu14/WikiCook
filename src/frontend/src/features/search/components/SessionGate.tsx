import { Fragment, type ReactNode } from 'react';
import { useAuth } from '@/features/auth/useAuth';
import { ErrorState, LoadingState } from './ResultStates';

/**
 * Mounts `children` only once it is known who is asking. Searches made earlier would be answered as for a guest, so a
 * member would see recipes with their allergens and no warning (020 FR-018).
 */
export function SessionGate({ children }: { children: ReactNode }) {
  const { status, account } = useAuth();
  // A reload restores the member asynchronously. Never issue a guest search in the meantime.
  if (status === 'loading') return <LoadingState />;
  if (status === 'expired' || (status === 'offline' && !account)) {
    // Retry session restoration on the same URL before loading personalized results.
    return <ErrorState onRetry={() => window.location.reload()} />;
  }

  // Discard the previous account's results even if the page hasn't changed.
  return <Fragment key={account?.id ?? 'guest'}>{children}</Fragment>;
}
