import { describe, expect, it } from 'vitest';
import { createRecipeMock } from '@/mocks/handlers/recipe-fixtures';
import { emptyDraft, issueMessage, validateDraft, videoPreview, type DraftInput, type EditorOptions } from '../model';

const account = { owner: 'contract', emailVerified: true };
async function request(respond: ReturnType<typeof createRecipeMock>, path: string, method = 'GET', body?: object, verified = true) {
  return respond(new Request('http://mock/api/v1' + path, { method, ...(body && { body: JSON.stringify(body) }) }), { ...account, emailVerified: verified });
}

describe('060 contract parity with backend #129', () => {
  it.each([
    ['https://m.tiktok.com/@user.name_01/video/1234567', 'https://www.tiktok.com/embed/v2/1234567'],
    ['https://youtube.com/watch/?v=dQw4w9WgXcQ', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ'],
    ['https://tiktok.com/@user-name/video/123', null],
    [`https://tiktok.com/@${'a'.repeat(65)}/video/123`, null],
    ['https://tiktok.com/@user/video/' + '1'.repeat(26), null],
    ['https://youtube.com:443/watch?v=dQw4w9WgXcQ', null],
    ['https://youtube.com/watch?v=%64Qw4w9WgXcQ', null],
  ])('matches the backend parser for %s', (url, expected) => expect(videoPreview(url)).toBe(expected));

  it('uses contract field paths and contextual messages without duplicate name aliases', async () => {
    const respond = createRecipeMock();
    const opts = await (await request(respond, '/recipes/editor/options')).json() as EditorOptions;
    const issues = validateDraft({ ...emptyDraft(), general: { title: 'a', servings: 0 }, ingredients: [{ proposedName: '', unitId: 1 }] }, null, opts);
    expect(issues).toContainEqual({ step: 1, field: 'general.title', code: 'TOO_SHORT' });
    expect(issues).toContainEqual({ step: 1, field: 'general.servings', code: 'OUT_OF_RANGE' });
    expect(issues).toContainEqual({ step: 2, field: 'ingredients[0].ingredientId', code: 'REQUIRED' });
    expect(issues.some(issue => issue.field.endsWith('.name'))).toBe(false);
    expect(issueMessage({ step: 4, field: 'steps[0].timerSeconds', code: 'OUT_OF_RANGE' })).toContain('86400');
  });

  it.each([
    { general: { servings: 0 } }, { general: { prepTimeMinutes: 1441 } },
    { steps: [{ content: 'Nấu', timerSeconds: 9 }] }, { video: { url: 'https://invalid.example/video' } },
    { ingredients: [{ ingredientId: 103, unitId: 1, quantityText: 'abc' }] },
    { general: { cuisineId: 9999 } },
  ])('rejects invalid draft formats with 400 and leaves the saved document unchanged: %j', async patch => {
    const respond = createRecipeMock();
    const draft = await (await request(respond, '/recipes', 'POST', { clientDraftId: crypto.randomUUID() })).json();
    const response = await request(respond, `/recipes/${draft.id}/draft`, 'PUT', { ...emptyDraft(), version: draft.version, ...patch });
    expect(response.status).toBe(400);
    expect(await response.json()).toMatchObject({ code: 'VALIDATION_ERROR', issues: expect.any(Array) });
    const unchanged = await (await request(respond, `/recipes/${draft.id}/draft`)).json();
    expect(unchanged.version).toBe(draft.version);
  });

  it('canonicalizes proposed names to stable ingredient IDs and preserves the proposed flag', async () => {
    const respond = createRecipeMock();
    const draft = await (await request(respond, '/recipes', 'POST', { clientDraftId: crypto.randomUUID() })).json();
    const response = await request(respond, `/recipes/${draft.id}/draft`, 'PUT', {
      ...emptyDraft(), version: draft.version, ingredients: [{ proposedName: 'Lá mới trong vườn', unitId: 26 }],
    });
    expect(response.status).toBe(200);
    const saved = await response.json();
    expect(saved.ingredients[0]).toMatchObject({ ingredientId: expect.any(Number), proposedName: null, proposed: true, ingredientName: 'Lá mới trong vườn' });
    const again = await request(respond, `/recipes/${draft.id}/draft`, 'PUT', saved);
    expect((await again.json()).ingredients[0]).toMatchObject(saved.ingredients[0]);
  });

  it('rejects invalid clientDraftId and uses EMAIL_NOT_VERIFIED for submission', async () => {
    const respond = createRecipeMock();
    expect((await request(respond, '/recipes', 'POST', { clientDraftId: 'manually-edited' })).status).toBe(400);
    const draft = await (await request(respond, '/recipes', 'POST', { clientDraftId: crypto.randomUUID() })).json();
    const response = await request(respond, `/recipes/${draft.id}/submit`, 'POST', { version: draft.version }, false);
    expect(response.status).toBe(403);
    expect((await response.json()).code).toBe('EMAIL_NOT_VERIFIED');
  });

  it('withdraws a pending recipe idempotently and reports all six status counts', async () => {
    const draft = { ...emptyDraft(), id: 8, status: 'PENDING' as const, updatedAt: '2026-12-04T00:00:00Z', issues: [] };
    const respond = createRecipeMock([draft], account.owner);
    const response = await request(respond, '/recipes/8/withdraw', 'POST');
    expect(response.status).toBe(200);
    const withdrawn = await response.json();
    expect(withdrawn.status).toBe('DRAFT');
    const again = await (await request(respond, '/recipes/8/withdraw', 'POST')).json();
    expect(again.version).toBe(withdrawn.version);
    const list = await (await request(respond, '/me/recipes')).json();
    expect(Object.keys(list.counts)).toHaveLength(6);
  });

  it('allows an incomplete draft but checks required ingredient rows at save level', async () => {
    const respond = createRecipeMock();
    const options = await (await request(respond, '/recipes/editor/options')).json() as EditorOptions;
    expect(validateDraft(emptyDraft(), null, options, 'save')).toEqual([]);
    const input: DraftInput = { ...emptyDraft(), ingredients: [{}] };
    expect(validateDraft(input, null, options, 'save')).toContainEqual({ step: 2, field: 'ingredients[0].ingredientId', code: 'REQUIRED' });
  });
});
