import { http, HttpResponse } from 'msw';
import { describe, expect, it } from 'vitest';
import { draftInput, emptyDraft, type RecipeDraft, type RecipeStatus } from '@/features/recipe-editor/model';
import { server } from '@/test/server';
import { createRecipeMock, handlesRecipeMock } from '../recipe-fixtures';
import { recipeEditorHandlers } from '../recipe';

const author = { owner: 'author', emailVerified: true };
const other = { owner: 'other-member', emailVerified: true };
const privateStatuses: RecipeStatus[] = ['DRAFT', 'PENDING', 'REJECTED', 'REVISION_REQUESTED', 'ARCHIVED'];

function seeded(status: RecipeStatus = 'DRAFT'): RecipeDraft {
  return {
    ...emptyDraft(), id: 201, status, updatedAt: '2026-12-11T08:00:00Z', issues: [],
    ...(['PUBLISHED', 'ARCHIVED'].includes(status) && { publishedAt: '2026-12-10T08:00:00Z' }),
    general: { title: 'Canh riêng của tác giả', description: 'Bản chưa công bố.', cuisineId: 1, categoryId: 3,
      difficulty: 'EASY', methodIds: [10], tagIds: [30], prepTimeMinutes: 5, cookTimeMinutes: 10, servings: 2 },
    ingredients: [
      { ingredientId: 103, ingredientName: 'Thịt gà', quantityText: '1/2', unitId: 1, groupName: 'Nước dùng', note: 'Thái nhỏ' },
      { ingredientId: 100, ingredientName: 'Hành lá', quantityText: '0,5', unitId: 1 },
      { ingredientId: 105, ingredientName: 'Gừng', unitId: 26, groupName: 'Nước dùng', optional: true },
    ],
    equipmentIds: [20], steps: [{ content: 'Đun nước.', timerSeconds: 90 }, { content: 'Cho rau vào.' }],
    video: { url: 'https://youtu.be/dQw4w9WgXcQ' },
  };
}

function input(path: string, method = 'GET', body?: object) {
  return new Request('http://localhost/api/v1' + path, { method,
    ...(body && { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body) }) });
}

describe('T003 shared recipe mock: detail access and read DTO', () => {
  it.each([null, author, other])('serves the contract published example to viewer %j', async viewer => {
    const response = await createRecipeMock()(input('/recipes/101'), viewer);
    expect(response.status).toBe(200);
    expect(await response.json()).toMatchObject({
      id: 101, status: 'PUBLISHED', title: 'Gà kho gừng', totalTimeMinutes: 25, servings: 3,
      ratingAvg: 4.7, reviewCount: 88, isOwner: false,
      methods: [{ id: 15, slug: 'kho', name: 'Kho' }],
      author: { id: 1, displayName: 'WikiCook' },
      ingredientGroups: [{ name: null, items: [
        { ingredientId: 12, quantity: 500, amountText: '500', note: 'chặt miếng' },
        { ingredientId: 31, quantity: 1, amountText: '1' },
      ] }],
      source: { name: 'angingon.com', url: 'https://angingon.com/ga-kho-gung' },
      publishedAt: '2026-11-08T10:00:00Z',
    });
  });

  it.each(privateStatuses)('only the author sees a %s recipe; guests/other members get the missing-ID response', async status => {
    const respond = createRecipeMock([seeded(status)], author.owner);
    const mine = await respond(input('/recipes/201'), author);
    expect(mine.status).toBe(200);
    expect(await mine.json()).toMatchObject({ id: 201, status, title: 'Canh riêng của tác giả', isOwner: true });
    for (const viewer of [null, other]) {
      const hidden = await respond(input('/recipes/201'), viewer);
      const missing = await respond(input('/recipes/999'), viewer);
      expect(hidden.status).toBe(404);
      expect(missing.status).toBe(404);
      expect(hidden.headers.get('content-type')).toContain('application/problem+json');
      const problem = await hidden.json();
      expect(problem).toEqual(await missing.json());
      expect(JSON.stringify(problem)).not.toContain('Canh riêng');
    }
  });

  it('does not clone seeded drafts into a second member account', async () => {
    const respond = createRecipeMock([seeded()]);
    const defaultAuthor = { ...author, owner: 'recipe-test' };
    expect((await respond(input('/recipes/201/draft'), defaultAuthor)).status).toBe(200);
    expect((await respond(input('/recipes/201/draft'), other)).status).toBe(404);
    expect((await respond(input('/recipes/201/draft', 'PUT', seeded()), other)).status).toBe(404);
    expect((await respond(input('/recipes/201/withdraw', 'POST'), other)).status).toBe(404);
    expect((await respond(input('/me/recipes'), other)).status).toBe(200);
    expect((await (await respond(input('/me/recipes'), other)).json()).items).toEqual([]);
  });

  it('marks an owned PUBLISHED record as owner while still allowing everyone to read it', async () => {
    const respond = createRecipeMock([seeded('PUBLISHED')], author.owner);
    for (const viewer of [author, other, null]) {
      const response = await respond(input('/recipes/201'), viewer);
      expect(response.status).toBe(200);
      expect(await response.json()).toMatchObject({ isOwner: viewer?.owner === author.owner, status: 'PUBLISHED', publishedAt: '2026-12-10T08:00:00Z' });
    }
  });

  it('maps saved content to the read DTO, with ungrouped ingredients first and no editor envelope', async () => {
    const respond = createRecipeMock([seeded()], author.owner);
    const detail = await (await respond(input('/recipes/201'), author)).json();
    expect(detail).toMatchObject({
      cuisine: { name: 'Việt Nam' }, category: { name: 'Món canh' }, methods: [{ name: 'Luộc' }],
      tags: [{ name: 'Món nhanh' }], equipment: [{ name: 'Nồi' }],
      prepTimeMinutes: 5, cookTimeMinutes: 10, totalTimeMinutes: 15,
      ratingAvg: null, reviewCount: 0, source: null, publishedAt: null,
      ingredientGroups: [
        { name: null, items: [{ ingredientId: 100, name: 'Hành lá', quantity: 0.5, amountText: '0,5' }] },
        { name: 'Nước dùng', items: [
          { ingredientId: 103, quantity: 0.5, amountText: '1/2', unit: { code: 'g', name: 'g' }, note: 'Thái nhỏ' },
          { ingredientId: 105, quantity: null, unit: { code: 'to_taste', name: 'vừa đủ' }, optional: true },
        ] },
      ],
      steps: [{ position: 1, title: null, content: 'Đun nước.', timerSeconds: 90, imageUrls: [] },
        { position: 2, title: null, content: 'Cho rau vào.', timerSeconds: null, imageUrls: [] }],
      video: { url: 'https://youtu.be/dQw4w9WgXcQ', platform: 'YOUTUBE' },
    });
    for (const field of ['version', 'general', 'issues', 'lastWizardStep', 'updatedAt', 'clientKey']) expect(detail).not.toHaveProperty(field);
  });

  it('reads the current saved draft and keeps the published example separate from new IDs', async () => {
    const respond = createRecipeMock();
    const created = await (await respond(input('/recipes', 'POST', { clientDraftId: crypto.randomUUID() }), author)).json() as RecipeDraft;
    expect(created.id).not.toBe(101);
    const saved = await respond(input(`/recipes/${created.id}/draft`, 'PUT', {
      ...draftInput(created), general: { title: 'Canh mới vừa lưu' },
    }), author);
    expect(saved.status).toBe(200);
    expect(await (await respond(input(`/recipes/${created.id}`), author)).json()).toMatchObject({ title: 'Canh mới vừa lưu', isOwner: true });
    expect((await respond(input(`/recipes/${created.id}`), other)).status).toBe(404);
    expect((await respond(input(`/recipes/${created.id}`), null)).status).toBe(404);
    expect(await (await respond(input('/recipes/101'), null)).json()).toMatchObject({ title: 'Gà kho gừng' });
    expect((await createRecipeMock()(input(`/recipes/${created.id}`), author)).status).toBe(404);
  });

  it('represents an incomplete private draft without inventing required fields', async () => {
    const respond = createRecipeMock([{ ...emptyDraft(), id: 202, status: 'DRAFT', issues: [], updatedAt: '2026-12-11T08:00:00Z' }], author.owner);
    const response = await respond(input('/recipes/202'), author);
    expect(response.status).toBe(200);
    expect(await response.json()).toMatchObject({ title: null, difficulty: null, servings: null,
      cuisine: null, category: null, ingredientGroups: [], steps: [], video: null, isOwner: true });
  });

  it('keeps private draft APIs authenticated while public detail is readable', async () => {
    const respond = createRecipeMock();
    for (const request of [input('/recipes/201/draft'), input('/recipes/editor/options'), input('/me/recipes'),
      input('/recipes', 'POST', { clientDraftId: crypto.randomUUID() })]) {
      expect((await respond(request, null)).status).toBe(401);
    }
  });

  it.each([['1 1/2', 1.5], ['0.0005', 0.001], ['9999999.999', 9999999.999]])(
    'reads saved amount %s with backend three-decimal rounding', async (quantityText, expected) => {
      const record = seeded();
      record.ingredients = [{ ingredientId: 103, unitId: 1, quantityText }];
      const detail = await (await createRecipeMock([record], author.owner)(input('/recipes/201'), author)).json();
      expect(detail.ingredientGroups[0].items[0]).toMatchObject({ quantity: expected, amountText: quantityText });
    },
  );

  it('keeps seed snapshots detached and accepts an empty optional video without a reader crash', async () => {
    const record = seeded();
    record.video = { url: ' ' };
    const respond = createRecipeMock([record], author.owner);
    record.general.title = 'External mutation';
    record.ingredients[0].note = 'External mutation';
    const detail = await (await respond(input('/recipes/201'), author)).json();
    expect(detail).toMatchObject({ title: 'Canh riêng của tác giả', video: null });
    expect(detail.ingredientGroups[1].items[0].note).toBe('Thái nhỏ');
  });

  it.each(['101', '999'])('routes numeric detail %s but leaves search/featured and wrong methods to their owners', id => {
    expect(handlesRecipeMock('GET', `/recipes/${id}`)).toBe(true);
    for (const path of ['/recipes/search', '/recipes/featured', '/recipes/search/options', '/recipes/abc']) expect(handlesRecipeMock('GET', path)).toBe(false);
    expect(handlesRecipeMock('POST', `/recipes/${id}`)).toBe(false);
  });
});

describe('T003 MSW registration', () => {
  it('serves detail through the actual registered handler without catching search', async () => {
    server.use(...recipeEditorHandlers(), http.get('*/api/v1/recipes/search', () => HttpResponse.json({ marker: '020' })));
    const detail = await fetch(input('/recipes/101'));
    expect(detail.status).toBe(200);
    expect(await detail.json()).toMatchObject({ title: 'Gà kho gừng' });
    expect(await (await fetch(input('/recipes/search'))).json()).toEqual({ marker: '020' });
    expect((await fetch(input('/recipes/999'))).status).toBe(404);
  });

  it('registers guest/foreign-owner reads with the same private-record protection', async () => {
    const viewer = { ...other };
    server.use(...recipeEditorHandlers(viewer, [seeded()], author.owner));
    expect((await fetch(input('/recipes/201'))).status).toBe(404);
    viewer.owner = author.owner;
    expect((await fetch(input('/recipes/201'))).status).toBe(200);
    server.use(...recipeEditorHandlers(null, [seeded()], author.owner));
    expect((await fetch(input('/recipes/201'))).status).toBe(404);
    expect((await fetch(input('/recipes/101'))).status).toBe(200);
  });

  it('registers cover/media reads and serves a missing image as a public 404', async () => {
    server.use(...recipeEditorHandlers());
    const created = await (await fetch(input('/recipes', 'POST', { clientDraftId: crypto.randomUUID() }))).json();
    const form = new FormData();
    form.set('file', new File(['synthetic PNG'], 'cover.png', { type: 'image/png' }));
    const upload = await fetch(`http://localhost/api/v1/recipes/${created.id}/cover`, { method: 'POST', body: form });
    expect(upload.status).toBe(200);
    const { coverImageUrl } = await upload.json();
    const image = await fetch(new URL(coverImageUrl, 'http://localhost'));
    expect(image.status).toBe(200);
    expect(image.headers.get('content-type')).toBe('image/png');
    expect(await image.text()).toBe('synthetic PNG');
    expect((await fetch(input('/media/00000000-0000-4000-8000-000000000000.png'))).status).toBe(404);
  });
});
