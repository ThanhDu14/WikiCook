import { ApiError } from '@/shared/api/client';

export function emitBadgesRefresh(): void {
  window.dispatchEvent(new CustomEvent('admin:badges-refresh'));
}

export function formatRelativeAge(iso: string | null | undefined): string {
  if (!iso) return '—';
  const targetMs = Date.parse(iso);
  if (Number.isNaN(targetMs)) return '—';
  const diffMinutes = Math.max(1, Math.floor((Date.now() - targetMs) / 60_000));
  if (diffMinutes < 60) return `${diffMinutes} phút`;
  const diffHours = Math.floor(diffMinutes / 60);
  if (diffHours < 24) return `${diffHours} giờ`;
  const diffDays = Math.floor(diffHours / 24);
  return `${diffDays} ngày`;
}

export function formatShortDate(iso: string | null | undefined): string {
  if (!iso) return '—';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return '—';
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const yyyy = d.getFullYear();
  return `${dd}/${mm}/${yyyy}`;
}

export function formatShortDateTime(iso: string | null | undefined): string {
  if (!iso) return '—';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return '—';
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const hh = String(d.getHours()).padStart(2, '0');
  const min = String(d.getMinutes()).padStart(2, '0');
  return `${dd}/${mm} ${hh}:${min}`;
}

export function isConflictError(error: unknown): boolean {
  return error instanceof ApiError && error.status === 409;
}

export function isReauthRequiredError(error: unknown): boolean {
  return error instanceof ApiError && error.status === 403 && String(error.problem.code) === 'REAUTH_REQUIRED';
}

export function getProblemCode(error: unknown): string | null {
  if (error instanceof ApiError && error.problem.code) {
    return String(error.problem.code);
  }
  return null;
}

export function getErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof ApiError) {
    return error.problem.detail ?? error.message ?? fallback;
  }
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}
