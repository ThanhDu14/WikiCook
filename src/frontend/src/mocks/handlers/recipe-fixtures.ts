import { emptyDraft, statusNames, validDraftKey, validateDraft } from '../../features/recipe-editor/model';
import type { DraftInput, EditorOptions, RecipeDraft, RecipeList, RecipeStatus } from '../../features/recipe-editor/model';

const options: EditorOptions = {
  cuisines: [{ id: 1, slug: 'viet-nam', name: 'Việt Nam' }, { id: 2, slug: 'nhat', name: 'Nhật Bản' }],
  categories: [{ id: 3, slug: 'mon-canh', name: 'Món canh' }, { id: 4, slug: 'mon-kho', name: 'Món kho' }],
  methods: [{ id: 10, slug: 'luoc', name: 'Luộc' }, { id: 11, slug: 'chien', name: 'Chiên' }, { id: 12, slug: 'kho', name: 'Kho' }],
  tags: [{ id: 30, slug: 'mon-nhanh', name: 'Món nhanh' }, { id: 31, slug: 'com-nha', name: 'Cơm nhà' }],
  equipment: [{ id: 20, slug: 'noi', name: 'Nồi' }, { id: 21, slug: 'chao', name: 'Chảo' }],
  units: [{ id: 1, code: 'g', name: 'g', requiresQuantity: true }, { id: 2, code: 'tbsp', name: 'muỗng canh', requiresQuantity: true }, { id: 26, code: 'to_taste', name: 'vừa đủ', requiresQuantity: false }],
};
const initialCatalogue = ['Hành lá', 'Hành tây', 'Tỏi', 'Thịt gà', 'Đậu phụ', 'Gừng', 'Nước mắm', 'Sả'].map((name, index) => ({
  id: 100 + index, name, proposed: false,
}));
const normalize = (value: string) => value.toLowerCase().normalize('NFD').replace(/\p{M}/gu, '').replaceAll('đ', 'd').trim();
const problem = (status: number, code: string, extra: object = {}) =>
  new Response(JSON.stringify({ status, title: code, code, ...extra }), { status, headers: { 'Content-Type': 'application/problem+json' } });
const isBlocking = (issue: { code: string }) => issue.code !== 'DUPLICATE_INGREDIENT';
const MEDIA_PREFIX = '/media/mock-editor-';

export function handlesRecipeMock(method: string, path: string) {
  return path === '/recipes/editor/options' || path === '/me/recipes' || path === '/ingredients/suggest'
    || (method === 'POST' && path === '/recipes') || /^\/recipes\/\d+\/(draft|cover|submit|withdraw)$/.test(path)
    || path.startsWith(MEDIA_PREFIX);
}

export function createRecipeMock(initialDrafts: RecipeDraft[] = []) {
  const catalogue = initialCatalogue.map(row => ({ ...row }));
  const submissions = new Map<string, number[]>();
  const authors = new Map<string, Map<number, RecipeDraft>>();
  const created = new Map<string, number>();
  const media = new Map<string, Blob>();
  let nextId = 1;

  function draftsFor(owner: string) {
    let drafts = authors.get(owner);
    if (!drafts) {
      drafts = new Map(initialDrafts.map(draft => [draft.id, structuredClone(draft)]));
      nextId = Math.max(nextId, ...initialDrafts.map(draft => draft.id + 1));
      authors.set(owner, drafts);
    }
    return drafts;
  }

  return async function respond(request: Request, account: { owner: string; emailVerified: boolean } | null) {
    const url = new URL(request.url);
    const path = url.pathname.replace(/^\/api\/v1/, '');
    if (path.startsWith(MEDIA_PREFIX)) {
      const file = media.get(path);
      return file ? new Response(file, { headers: { 'Content-Type': file.type } }) : problem(404, 'NOT_FOUND');
    }
    if (!account) return problem(401, 'UNAUTHENTICATED');
    const drafts = draftsFor(account.owner);
    if (path === '/recipes/editor/options') return Response.json(options);
    if (path === '/ingredients/suggest') {
      const query = normalize(url.searchParams.get('q') ?? '');
      return Response.json({ items: query ? catalogue.filter(row => normalize(row.name).includes(query)).slice(0, 10) : [] });
    }
    if (path === '/me/recipes') {
      const all = [...drafts.values()].sort((a, b) => b.updatedAt.localeCompare(a.updatedAt));
      const counts = Object.fromEntries(Object.keys(statusNames).map(status => [status, all.filter(x => x.status === status).length])) as RecipeList['counts'];
      const status = url.searchParams.get('status');
      const page = Math.max(1, Number(url.searchParams.get('page')) || 1);
      const visible = status ? all.filter(x => x.status === status) : all;
      const items = visible.slice((page - 1) * 20, page * 20)
        .map(({ id, general, status, updatedAt, lastWizardStep, coverImageUrl, lastMessage }) => ({ id, title: general.title, status, updatedAt, lastWizardStep, coverImageUrl, lastMessage }));
      return Response.json({ items, counts, page, totalPages: Math.ceil(visible.length / 20) } satisfies RecipeList);
    }
    if (path === '/recipes' && request.method === 'POST') {
      const { clientDraftId } = await request.json() as { clientDraftId: string };
      if (!validDraftKey(clientDraftId ?? '')) return problem(400, 'VALIDATION_ERROR');
      const key = JSON.stringify([account.owner, clientDraftId]);
      const prior = created.get(key);
      if (prior != null) return Response.json(drafts.get(prior));
      if ([...drafts.values()].filter(x => x.status === 'DRAFT').length >= 20) return problem(409, 'DRAFT_LIMIT');
      const input = emptyDraft();
      const draft: RecipeDraft = { ...input, id: nextId++, status: 'DRAFT', issues: validateDraft(input, null, options), updatedAt: new Date().toISOString() };
      drafts.set(draft.id, draft);
      created.set(key, draft.id);
      return Response.json(draft, { status: 201 });
    }
    const match = /^\/recipes\/(\d+)\/(draft|cover|submit|withdraw)$/.exec(path);
    const draft = drafts.get(Number(match?.[1]));
    if (!draft) return problem(404, 'NOT_FOUND');
    const operation = match?.[2];
    if (request.method === 'GET' && operation === 'draft') return Response.json(draft);
    if (operation === 'submit' && draft.status === 'PENDING') return Response.json(draft);
    if (operation === 'withdraw' && request.method === 'POST') {
      if (draft.status === 'DRAFT') return Response.json(draft);
      if (draft.status !== 'PENDING') return problem(409, 'INVALID_TRANSITION');
      const next = { ...draft, status: 'DRAFT' as const, version: draft.version + 1, updatedAt: new Date().toISOString() };
      drafts.set(draft.id, next); return Response.json(next);
    }
    if (draft.status !== 'DRAFT' && draft.status !== 'REVISION_REQUESTED') return problem(409, operation === 'submit' ? 'INVALID_TRANSITION' : 'NOT_EDITABLE');

    const save = (input: DraftInput, status: RecipeStatus = draft.status, cover = draft.coverImageUrl, bump = true) => {
      const next: RecipeDraft = {
        ...draft, ...input, status, coverImageUrl: cover,
        ingredients: input.ingredients.map(row => {
          let found = catalogue.find(x => x.id === row.ingredientId || (row.proposedName && normalize(row.proposedName) === normalize(x.name)));
          if (!found && row.proposedName?.trim()) {
            found = { id: Math.max(1000, ...catalogue.map(item => item.id + 1)), name: row.proposedName.trim(), proposed: true };
            catalogue.push(found);
          }
          return found ? { ...row, ingredientId: found.id, ingredientName: found.name, proposedName: null, proposed: found.proposed } : row;
        }),
        version: draft.version + (bump ? 1 : 0), issues: validateDraft(input, cover, options), updatedAt: new Date().toISOString(),
      };
      next.issues = validateDraft(next, cover, options);
      drafts.set(draft.id, next);
      return Response.json(next);
    };
    if (operation === 'cover' && request.method === 'POST') {
      const file = (await request.formData()).get('file');
      if (!(file instanceof Blob) || !['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) return problem(415, 'UNSUPPORTED_MEDIA_TYPE');
      if (file.size > 5 * 1024 * 1024) return problem(413, 'FILE_TOO_LARGE');
      const key = `${MEDIA_PREFIX}${crypto.randomUUID()}`;
      media.set(key, file);
      const coverImageUrl = '/api/v1' + key;
      save(draft, draft.status, coverImageUrl, false);
      return Response.json({ coverImageUrl });
    }
    if (operation === 'draft' && request.method === 'PUT') {
      const input = await request.json() as DraftInput;
      const errors = validateDraft(input, draft.coverImageUrl, options, 'save');
      for (const [index, row] of input.ingredients.entries()) {
        if (row.ingredientId != null && !catalogue.some(item => item.id === row.ingredientId)) errors.push({ step: 2, field: `ingredients[${index}].ingredientId`, code: 'UNKNOWN_OPTION' });
      }
      if (errors.length) return problem(400, 'VALIDATION_ERROR', { issues: errors });
      if (input.version !== draft.version) return problem(409, 'VERSION_CONFLICT', { current: draft });
      return save(input);
    }
    if (operation === 'submit' && request.method === 'POST') {
      if (!account.emailVerified) return problem(403, 'EMAIL_NOT_VERIFIED');
      const { version } = await request.json() as { version: number };
      if (version !== draft.version) return problem(409, 'VERSION_CONFLICT', { current: draft });
      if (draft.issues.some(isBlocking)) return problem(422, 'INCOMPLETE', { issues: draft.issues });
      const recent = (submissions.get(account.owner) ?? []).filter(time => time > Date.now() - 86400000);
      if (recent.length >= 10) return problem(429, 'SUBMIT_LIMIT', { retryAt: new Date(recent[0] + 86400000).toISOString() });
      submissions.set(account.owner, [...recent, Date.now()]);
      return save(draft, 'PENDING');
    }
    return problem(405, 'METHOD_NOT_ALLOWED');
  };
}
