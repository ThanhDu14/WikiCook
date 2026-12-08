import { API_BASE, ApiError, api, fetchJson } from '@/shared/api/client';
import type { AiErrorCode, ConfirmRequest, ConfirmResult, Day, DraftResponse, GenerateRequest, GenerationOptions, Meal, SuggestionList } from '../types';

/** A failed AI planner call: HTTP status (0 = no response) and the ProblemDetail `code`; `problem` keeps the rest. */
export class AiPlannerApiError extends Error {
  readonly status: number;
  readonly code: AiErrorCode;
  readonly problem: Record<string, unknown>;

  constructor(status: number, code: AiErrorCode, message: string, problem: Record<string, unknown> = {}) {
    super(message);
    this.name = 'AiPlannerApiError';
    this.status = status;
    this.code = code;
    this.problem = problem;
  }
}

function toError(error: unknown): AiPlannerApiError {
  if (error instanceof AiPlannerApiError) return error;
  if (error instanceof ApiError) {
    const code = typeof error.problem.code === 'string' ? (error.problem.code as AiErrorCode) : 'UNKNOWN';
    return new AiPlannerApiError(error.status, code, error.message, error.problem);
  }
  if (error instanceof DOMException && error.name === 'AbortError') {
    return new AiPlannerApiError(0, 'ABORTED', 'Aborted');
  }
  // fetch rejects with a TypeError when the network is down
  return new AiPlannerApiError(0, 'NETWORK', error instanceof Error ? error.message : 'Network error');
}

async function call<T>(request: () => Promise<T>, signal?: AbortSignal): Promise<T> {
  try {
    return await request();
  } catch (error) {
    if (signal?.aborted) throw new AiPlannerApiError(0, 'ABORTED', 'Aborted');
    throw toError(error);
  }
}

const week = (weekStart: string) => `/ai-planner/weeks/${encodeURIComponent(weekStart)}`;

/** Calls of specs/031 contracts/openapi.yaml (T026). */
export const aiPlannerApi = {
  getOptions: (weekStart: string) => call(() => api.get<GenerationOptions>(`${week(weekStart)}/options`)),

  /** Synchronous, up to 60 s; `signal` aborts the wait (FR-023). */
  generate: (weekStart: string, body: GenerateRequest, signal?: AbortSignal) =>
    call(
      () => fetchJson<DraftResponse>(`${API_BASE}${week(weekStart)}/generations`, { method: 'POST', body: JSON.stringify(body), signal }),
      signal,
    ),

  cancel: (requestId: string) => call(() => api.delete(`/ai-planner/generations/${encodeURIComponent(requestId)}`)),

  confirm: (weekStart: string, body: ConfirmRequest) => call(() => api.post<ConfirmResult>(`${week(weekStart)}/confirm`, body)),

  /** "Gợi ý cho bạn" of one meal (FR-033 – FR-041); `signal` ends the wait (the caller gives up after 3 s). */
  getSuggestions: (weekStart: string, query: SuggestionQuery, signal?: AbortSignal) => {
    const params = new URLSearchParams({ day: query.day, meal: query.meal });
    if (query.exclude && query.exclude.length > 0) params.set('exclude', query.exclude.join(','));
    if (query.requestId) params.set('requestId', query.requestId);
    if (query.replacing != null) params.set('replacing', String(query.replacing));
    return call(() => fetchJson<SuggestionList>(`${API_BASE}${week(weekStart)}/suggestions?${params}`, { signal }), signal);
  },
};

export interface SuggestionQuery {
  day: Day;
  meal: Meal;
  /** recipes of the open draft, at most 21 */
  exclude?: number[];
  /** the open draft's generation: its constraints apply (FR-040) */
  requestId?: string | null;
  /** the dish being replaced (FR-041) */
  replacing?: number | null;
}

/** A random v4 UUID for `GenerateRequest.requestId`. */
export function newRequestId(): string {
  if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') return crypto.randomUUID();
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const r = (Math.random() * 16) | 0;
    return (c === 'x' ? r : (r & 0x3) | 0x8).toString(16);
  });
}
