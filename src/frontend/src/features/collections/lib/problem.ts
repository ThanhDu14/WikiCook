import { ApiError } from '@/shared/api/client';
import { strings } from '../strings.vi';

/** No connection: the browser says so, or `fetch` itself failed (it throws a TypeError, not an ApiError). */
export function isOfflineError(error: unknown): boolean {
  if (typeof navigator !== 'undefined' && navigator.onLine === false) return true;
  return error instanceof TypeError;
}

export function problemCode(error: unknown): string | null {
  return error instanceof ApiError ? String(error.problem.code ?? '') || null : null;
}

/** The sentence for the user: the message of the code, the offline message, or the generic "not saved". */
export function messageFor(error: unknown): string {
  if (isOfflineError(error)) return strings.state.offlineAction;
  const code = problemCode(error);
  if (code && strings.errors[code]) return strings.errors[code];
  return strings.state.notSaved;
}
