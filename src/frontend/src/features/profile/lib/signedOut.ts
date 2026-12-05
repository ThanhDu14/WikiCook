import { setAccessToken } from '@/shared/api/session';

/** The channel `AuthProvider` listens on (spec 010 R12): a `signed-out` message sends every other tab to the guest state. */
const CHANNEL = 'wikicook-auth';

/**
 * The account is gone (spec 011 R11): drop the access token, and tell the other tabs of this browser so none of them keeps
 * showing the account. The refresh cookie that is left is harmless, its session no longer exists (FR-032).
 */
export function announceAccountGone(): void {
  setAccessToken(null);
  if (typeof BroadcastChannel === 'undefined') return;
  const channel = new BroadcastChannel(CHANNEL);
  channel.postMessage({ type: 'signed-out' });
  channel.close();
}
