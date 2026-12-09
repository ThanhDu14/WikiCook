import { aiPlannerApi, AiPlannerApiError } from '../api/aiPlannerApi';

/**
 * Generations whose answer the client will never use (research R9): cancelled by the user, or lost to the network.
 * The server is told with `DELETE …/generations/{requestId}`, so a running one stops and an AI draft never seen is
 * not counted. Kept in memory only, never in storage: a reload forgets them (accepted limit of R9).
 */
const waiting = new Set<string>();

function sendWaiting() {
  window.removeEventListener('online', sendWaiting);
  const ids = [...waiting];
  waiting.clear();
  ids.forEach(cancelGeneration);
}

/** Cancels `requestId` at the next `online` event, once. */
export function cancelWhenOnline(requestId: string): void {
  waiting.add(requestId);
  window.addEventListener('online', sendWaiting);
}

/** Cancels `requestId` now; without network, at the next `online` event. */
export function cancelGeneration(requestId: string): void {
  if (!navigator.onLine) {
    cancelWhenOnline(requestId);
    return;
  }
  aiPlannerApi.cancel(requestId).catch((e: unknown) => {
    if (e instanceof AiPlannerApiError && e.code === 'NETWORK') cancelWhenOnline(requestId);
  });
}
