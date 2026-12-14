import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { setAccessToken } from '@/shared/api/session';
import { ApiError } from '@/shared/api/client';
import { nutritionApi } from '../api/nutritionApi';

const problem = (status: number, body: Record<string, unknown>) =>
  HttpResponse.json({ status, ...body }, { status, headers: { 'Content-Type': 'application/problem+json' } });

describe('nutritionApi (090 contracts/openapi.yaml, T012)', () => {
  it('calls the documented method and URL for every operation', async () => {
    const seen: string[] = [];
    const origins = new Set<string>();
    const record = (body: unknown, status = 200) => async ({ request }: { request: Request }) => {
      const url = new URL(request.url);
      origins.add(url.origin);
      const text = request.method === 'GET' ? '' : await request.text();
      seen.push(`${request.method} ${url.pathname}${url.search} ${text}`.trim());
      return status === 204 ? new HttpResponse(null, { status }) : HttpResponse.json(body as object, { status });
    };
    server.use(
      http.get('/api/v1/recipes/:id/nutrition', record({ recipeId: 7, state: 'NO_DATA' })),
      http.get('/api/v1/recipes/:id/allergens', record({ recipeId: 7, allergens: [] })),
      http.get('/api/v1/admin/nutrition', record({ items: [], page: 0, size: 20, totalElements: 0 })),
      http.get('/api/v1/admin/nutrition/:id/attempts', record([])),
      http.post('/api/v1/admin/nutrition/:id/recalculate', record(null, 204)),
      http.post('/api/v1/admin/nutrition/:id/hide', record(null, 204)),
      http.post('/api/v1/admin/nutrition/:id/unhide', record(null, 204)),
    );

    await nutritionApi.getNutrition(7);
    await nutritionApi.getAllergens(7);
    await nutritionApi.listEstimates({ status: 'FAILED', q: 'phở bò', page: 1, size: 20 });
    await nutritionApi.listEstimates();
    await nutritionApi.listAttempts(7);
    await nutritionApi.recalculate(7);
    await nutritionApi.hide(7, { reason: 'Số liệu sai' });
    await nutritionApi.unhide(7);

    expect(seen).toEqual([
      'GET /api/v1/recipes/7/nutrition',
      'GET /api/v1/recipes/7/allergens',
      'GET /api/v1/admin/nutrition?status=FAILED&q=ph%E1%BB%9F+b%C3%B2&page=1&size=20',
      'GET /api/v1/admin/nutrition',
      'GET /api/v1/admin/nutrition/7/attempts',
      'POST /api/v1/admin/nutrition/7/recalculate',
      'POST /api/v1/admin/nutrition/7/hide {"reason":"Số liệu sai"}',
      'POST /api/v1/admin/nutrition/7/unhide',
    ]);
    // FR-003: only our own server, never the AI provider
    expect([...origins]).toEqual([window.location.origin]);
  });

  it('returns the parsed body', async () => {
    const body = {
      recipeId: 7,
      state: 'AVAILABLE',
      lowConfidence: false,
      servings: 4,
      kcal: 520,
      proteinG: 30,
      carbsG: 60,
      fatG: 15,
      dietLabels: ['DAIRY_FREE'],
      excluded: { toTaste: [], optional: [] },
      computedAt: '2026-11-25T03:00:00Z',
    };
    server.use(http.get('/api/v1/recipes/:id/nutrition', () => HttpResponse.json(body)));

    await expect(nutritionApi.getNutrition(7)).resolves.toEqual(body);
  });

  it('sends the access token with getAllergens when signed in (FR-018)', async () => {
    let authorization: string | null = 'unset';
    server.use(
      http.get('/api/v1/recipes/:id/allergens', ({ request }) => {
        authorization = request.headers.get('Authorization');
        return HttpResponse.json({ recipeId: 7, allergens: [] });
      }),
    );

    setAccessToken('token-123');
    await nutritionApi.getAllergens(7);

    expect(authorization).toBe('Bearer token-123');
  });

  it('turns a ProblemDetail into an ApiError with its code', async () => {
    server.use(
      http.post('/api/v1/admin/nutrition/:id/recalculate', () =>
        problem(409, { code: 'ALREADY_QUEUED', title: 'Conflict' }),
      ),
    );

    const error = await nutritionApi.recalculate(7).catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiError);
    expect(error).toMatchObject({ status: 409, problem: { code: 'ALREADY_QUEUED' } });
  });
});
