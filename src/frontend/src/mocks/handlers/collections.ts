import { http, HttpResponse } from 'msw';
import type {
  CollectionList,
  CollectionRecipeItem,
  CollectionSummary,
  SavedStatus,
  UnsaveSnapshot,
} from '@/features/collections/types';

/**
 * A small in-memory 080 API (same shapes as specs/080-bookmark-collection/contracts/openapi.yaml) for Vitest and for
 * working on the screens before the backend runs. `calls` lists every request as "METHOD /path" for assertions.
 */
export interface FakeRecipe {
  id: number;
  title: string;
  status: 'PUBLISHED' | 'ARCHIVED';
  cover?: string | null;
}

interface FakeItem {
  recipeId: number;
  name: string;
  addedAt: string;
}

interface FakeCollection {
  id: number;
  name: string;
  isDefault: boolean;
  items: FakeItem[];
}

const problem = (status: number, code: string) =>
  HttpResponse.json(
    { type: 'about:blank', title: code, status, code },
    { status, headers: { 'Content-Type': 'application/problem+json' } },
  );

export function createCollectionsFake(recipes: FakeRecipe[], seed: { name: string; recipeIds?: number[] }[] = []) {
  const calls: string[] = [];
  let nextId = 100;
  let clock = 0;
  const now = () => new Date(Date.UTC(2026, 11, 5, 10, 0, clock++)).toISOString();
  const byId = new Map(recipes.map((r) => [r.id, { ...r }])); // copies: a test that archives a recipe must not leak into the next
  const collections: FakeCollection[] = [{ id: 1, name: 'Đã lưu', isDefault: true, items: [] }];
  const def = collections[0];

  const addItem = (c: FakeCollection, recipeId: number, at = now()) => {
    if (!c.items.some((i) => i.recipeId === recipeId)) {
      c.items.push({ recipeId, name: byId.get(recipeId)?.title ?? '', addedAt: at });
    }
  };
  for (const s of seed) {
    const c: FakeCollection = { id: nextId++, name: s.name, isDefault: false, items: [] };
    collections.push(c);
    for (const id of s.recipeIds ?? []) {
      addItem(c, id);
      addItem(def, id);
    }
  }

  const status = (recipeId: number): SavedStatus => ({
    recipeId,
    saved: def.items.some((i) => i.recipeId === recipeId),
    collectionIds: collections.filter((c) => !c.isDefault && c.items.some((i) => i.recipeId === recipeId)).map((c) => c.id),
  });
  const unavailable = (i: FakeItem) => byId.get(i.recipeId)?.status !== 'PUBLISHED';
  const summary = (c: FakeCollection, recipeId?: number): CollectionSummary => ({
    id: c.id,
    name: c.name,
    isDefault: c.isDefault,
    recipeCount: c.items.length,
    unavailableCount: c.items.filter(unavailable).length,
    full: c.items.length >= (c.isDefault ? 1000 : 500),
    updatedAt: '2026-12-05T10:00:00Z',
    previewImageUrls: c.items.filter((i) => !unavailable(i)).slice(0, 4).map((i) => byId.get(i.recipeId)?.cover ?? '').filter(Boolean),
    ...(recipeId ? { containsRecipe: c.items.some((i) => i.recipeId === recipeId) } : {}),
  });
  const find = (id: string | readonly string[] | undefined) => collections.find((c) => c.id === Number(id));
  const nameTaken = (name: string, except?: number) =>
    collections.some((c) => c.id !== except && c.name.trim().toLowerCase() === name.trim().toLowerCase());
  const record = (method: string, request: Request) => calls.push(`${method} ${new URL(request.url).pathname}${new URL(request.url).search}`);

  const handlers = [
    http.get('/api/v1/collections', ({ request }) => {
      record('GET', request);
      const recipeId = Number(new URL(request.url).searchParams.get('recipeId')) || undefined;
      const items = [def, ...collections.filter((c) => !c.isDefault).reverse()].map((c) => summary(c, recipeId));
      const body: CollectionList = { items, limits: { maxCollections: 50, maxPerCollection: 500, maxSaved: 1000 } };
      return HttpResponse.json(body);
    }),
    http.post('/api/v1/collections', async ({ request }) => {
      record('POST', request);
      const { name } = (await request.json()) as { name?: string };
      if (!name || name.trim() === '' || name.trim().length > 50) return problem(400, 'COLLECTION_NAME_INVALID');
      if (nameTaken(name)) return problem(409, 'COLLECTION_NAME_DUPLICATE');
      if (collections.length > 50) return problem(422, 'COLLECTION_LIMIT_REACHED');
      const made: FakeCollection = { id: nextId++, name: name.trim(), isDefault: false, items: [] };
      collections.push(made);
      return HttpResponse.json(summary(made), { status: 201 });
    }),
    http.patch('/api/v1/collections/:id', async ({ request, params }) => {
      record('PATCH', request);
      const c = find(params.id);
      if (!c) return problem(404, 'COLLECTION_NOT_FOUND');
      if (c.isDefault) return problem(409, 'DEFAULT_COLLECTION_IMMUTABLE');
      const { name } = (await request.json()) as { name: string };
      if (nameTaken(name, c.id)) return problem(409, 'COLLECTION_NAME_DUPLICATE');
      c.name = name.trim();
      return HttpResponse.json(summary(c));
    }),
    http.delete('/api/v1/collections/:id', ({ request, params }) => {
      record('DELETE', request);
      const c = find(params.id);
      if (!c) return problem(404, 'COLLECTION_NOT_FOUND');
      if (c.isDefault) return problem(409, 'DEFAULT_COLLECTION_IMMUTABLE');
      collections.splice(collections.indexOf(c), 1);
      return new HttpResponse(null, { status: 204 });
    }),
    http.get('/api/v1/collections/:id/recipes', ({ request, params }) => {
      record('GET', request);
      const c = find(params.id);
      if (!c) return problem(404, 'COLLECTION_NOT_FOUND');
      const url = new URL(request.url);
      const size = Number(url.searchParams.get('size') ?? 20);
      const page = Number(url.searchParams.get('page') ?? 1);
      const sorted = [...c.items].sort((a, b) =>
        url.searchParams.get('sort') === 'NAME' ? a.name.localeCompare(b.name, 'vi') : b.addedAt.localeCompare(a.addedAt),
      );
      const items: CollectionRecipeItem[] = sorted.slice((page - 1) * size, page * size).map((i) => {
        const r = byId.get(i.recipeId);
        if (!r || r.status !== 'PUBLISHED') {
          return { recipeId: i.recipeId, available: false, title: i.name, addedAt: i.addedAt, coverImageUrl: null,
            totalTimeMinutes: null, difficulty: null, ratingAvg: null, reviewCount: null };
        }
        return { recipeId: i.recipeId, available: true, title: r.title, addedAt: i.addedAt, coverImageUrl: r.cover ?? null,
          totalTimeMinutes: 30, difficulty: 'EASY', ratingAvg: null, reviewCount: 0 };
      });
      return HttpResponse.json({ collection: summary(c), items, page, size, totalItems: c.items.length,
        totalPages: Math.max(1, Math.ceil(c.items.length / size)) });
    }),
    http.delete('/api/v1/collections/:id/recipes/unavailable', ({ request, params }) => {
      record('DELETE', request);
      const c = find(params.id);
      if (!c) return problem(404, 'COLLECTION_NOT_FOUND');
      const gone = c.items.filter(unavailable).map((i) => i.recipeId);
      const targets = c.isDefault ? collections : [c];
      for (const t of targets) t.items = t.items.filter((i) => !gone.includes(i.recipeId));
      return HttpResponse.json({ removed: gone.length });
    }),
    http.put('/api/v1/collections/:id/recipes/:rid', ({ request, params }) => {
      record('PUT', request);
      const c = find(params.id);
      if (!c) return problem(404, 'COLLECTION_NOT_FOUND');
      addItem(def, Number(params.rid));
      addItem(c, Number(params.rid));
      return new HttpResponse(null, { status: 204 });
    }),
    http.delete('/api/v1/collections/:id/recipes/:rid', ({ request, params }) => {
      record('DELETE', request);
      const c = find(params.id);
      if (!c) return problem(404, 'COLLECTION_NOT_FOUND');
      const rid = Number(params.rid);
      for (const t of c.isDefault ? collections : [c]) t.items = t.items.filter((i) => i.recipeId !== rid);
      return new HttpResponse(null, { status: 204 });
    }),
    http.get('/api/v1/saved-recipes/status', ({ request }) => {
      record('GET', request);
      const ids = (new URL(request.url).searchParams.get('recipeIds') ?? '').split(',').map(Number).filter(Boolean);
      return HttpResponse.json(ids.map(status));
    }),
    http.put('/api/v1/saved-recipes/:rid', ({ request, params }) => {
      record('PUT', request);
      const r = byId.get(Number(params.rid));
      if (!r) return problem(404, 'RECIPE_NOT_FOUND');
      if (r.status !== 'PUBLISHED' && !status(r.id).saved) return problem(422, 'RECIPE_UNAVAILABLE');
      addItem(def, r.id);
      return HttpResponse.json(status(r.id));
    }),
    http.delete('/api/v1/saved-recipes/:rid', ({ request, params }) => {
      record('DELETE', request);
      const rid = Number(params.rid);
      const saved = def.items.find((i) => i.recipeId === rid);
      const snapshot: UnsaveSnapshot = {
        recipeId: rid,
        savedAt: saved?.addedAt ?? null,
        memberships: collections.filter((c) => !c.isDefault).flatMap((c) =>
          c.items.filter((i) => i.recipeId === rid).map((i) => ({ collectionId: c.id, addedAt: i.addedAt }))),
      };
      for (const c of collections) c.items = c.items.filter((i) => i.recipeId !== rid);
      return HttpResponse.json(snapshot);
    }),
    http.put('/api/v1/saved-recipes/:rid/collections', async ({ request, params }) => {
      record('PUT', request);
      const rid = Number(params.rid);
      const { collectionIds } = (await request.json()) as { collectionIds: number[] };
      if (collectionIds.some((id) => !collections.some((c) => c.id === id))) return problem(404, 'COLLECTION_NOT_FOUND');
      if (collectionIds.length > 0) addItem(def, rid);
      for (const c of collections.filter((x) => !x.isDefault)) {
        if (collectionIds.includes(c.id)) addItem(c, rid);
        else c.items = c.items.filter((i) => i.recipeId !== rid);
      }
      return HttpResponse.json(status(rid));
    }),
    http.post('/api/v1/saved-recipes/:rid/restore', async ({ request, params }) => {
      record('POST', request);
      const snapshot = (await request.json()) as UnsaveSnapshot;
      const rid = Number(params.rid);
      if (snapshot.savedAt) addItem(def, rid, snapshot.savedAt);
      for (const m of snapshot.memberships) {
        const c = collections.find((x) => x.id === m.collectionId);
        if (c) addItem(c, rid, m.addedAt);
      }
      return HttpResponse.json(status(rid));
    }),
  ];

  return { handlers, calls, collections, status, archive: (id: number) => { const r = byId.get(id); if (r) r.status = 'ARCHIVED'; } };
}
