import { fireEvent, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { member, signedInHandler } from '@/features/auth/__tests__/handlers';
import { RequireAuth } from '@/features/auth/guards';
import { recipeEditorHandlers } from '@/mocks/handlers/recipe';
import { server } from '@/test/server';
import { recipeEditorApi } from '../api';
import { nullableDraft } from './dtoFixtures';
import { MyRecipesPage } from '../MyRecipesPage';
import { RecipeWizardPage } from '../RecipeWizardPage';
import { draftInput, emptyDraft, statusNames, type DraftInput, type RecipeDraft } from '../model';
import { checkpoint, pendingCovers, recoverDrafts } from '../recovery';

const owner = `${member.id}:${member.email}`;
const routes = [{
  element: <RequireAuth />,
  children: [
    { path: '/recipes/new', element: <RecipeWizardPage /> },
    { path: '/recipes/:id/edit', element: <RecipeWizardPage /> },
    { path: '/me/recipes', element: <MyRecipesPage /> },
  ],
}, { path: '/login', element: <p>Sign-in page</p> }];

async function mockRequest<T>(path: string, method = 'GET', json?: object): Promise<T> {
  const response = await fetch(new URL('/api/v1' + path, 'http://localhost'), {
    method,
    ...(json && { headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(json) }),
  });
  if (!response.ok) throw new Error(`${method} ${path}: ${response.status}`);
  return response.json() as Promise<T>;
}

async function createDraft(patch: Partial<DraftInput>) {
  const key = crypto.randomUUID();
  const draft = await mockRequest<RecipeDraft>('/recipes', 'POST', { clientDraftId: key });
  const saved = await mockRequest<RecipeDraft>(`/recipes/${draft.id}/draft`, 'PUT', { ...draftInput(draft), ...patch });
  return { draft: saved, key, path: `/recipes/${draft.id}/edit` };
}

const complete: Partial<DraftInput> = {
  lastWizardStep: 6,
  general: {
    title: 'Canh gà gừng', description: 'Canh nóng dùng với cơm.', cuisineId: 1, categoryId: 3,
    difficulty: 'EASY', methodIds: [10], tagIds: [30], prepTimeMinutes: 5, cookTimeMinutes: 15, servings: 2,
  },
  ingredients: [
    { ingredientId: 103, unitId: 1, quantityText: '0,5', groupName: 'Nước dùng', note: 'Thái miếng' },
    { ingredientId: 103, unitId: 1, quantityText: '1/2', groupName: 'Nước dùng' },
    { ingredientId: 105, unitId: 26, groupName: 'Hoàn thiện', optional: true },
  ],
  equipmentIds: [20],
  steps: [{ content: 'Nấu nước dùng.', timerSeconds: 900 }, { content: 'Thêm gừng.' }],
  video: { url: 'https://youtu.be/dQw4w9WgXcQ' },
};

async function uploadMockCover(id: number) {
  const data = new FormData();
  data.set('file', new File(['PNG stub'], 'cover.png', { type: 'image/png' }));
  const response = await fetch(new URL(`/api/v1/recipes/${id}/cover`, 'http://localhost'), { method: 'POST', body: data });
  if (!response.ok) throw new Error(`Mock cover: ${response.status}`);
}

describe('the 060 recipe editor preview', () => {
  beforeEach(() => {
    window.localStorage.clear();
    server.use(signedInHandler(), ...recipeEditorHandlers());
  });

  afterEach(() => vi.restoreAllMocks());

  it('requires a session before showing the recipe editor', async () => {
    server.use(http.post('/api/v1/auth/refresh', () => new HttpResponse(null, { status: 401 })));
    renderWithAuth(routes, '/recipes/new');
    expect(await screen.findByText('Sign-in page')).toBeInTheDocument();
  });

  it('reopens nullable backend draft fields as empty controls and saves null quantity unchanged', async () => {
    const user = userEvent.setup();
    const wire = nullableDraft();
    const saves: DraftInput[] = [];
    server.use(
      http.get('/api/v1/recipes/44004/draft', () => HttpResponse.json(wire)),
      http.put('/api/v1/recipes/44004/draft', async ({ request }) => {
        const input = await request.json() as DraftInput;
        saves.push(input);
        return HttpResponse.json({ ...wire, ...input, version: input.version + 1 });
      }),
    );
    renderWithAuth(routes, '/recipes/44004/edit');
    expect(await screen.findByRole('textbox', { name: 'Lượng' })).toHaveValue('');
    await user.type(screen.getByRole('textbox', { name: 'Ghi chú' }), 'Nêm sau');
    await user.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    await waitFor(() => expect(saves).toHaveLength(1));
    expect(saves[0].ingredients[0].quantityText).toBeNull();
    expect(saves[0].general.title).toBeNull();
    expect(saves[0].general.difficulty).toBeNull();
    expect(saves[0].ingredients[0]).not.toHaveProperty('clientKey');
    await waitFor(() => expect(screen.getByRole('button', { name: /Thông tin chung/ })).toBeEnabled());
    await user.click(screen.getByRole('button', { name: /Thông tin chung/ }));
    expect(await screen.findByRole('textbox', { name: 'Tên công thức' })).toHaveValue('');
    const difficulty = screen.getByRole('group', { name: 'Độ khó' });
    for (const button of within(difficulty).getAllByRole('button')) expect(button).toHaveAttribute('aria-pressed', 'false');
  });

  it('validates forward navigation and can save and reopen an incomplete draft', async () => {
    const user = userEvent.setup();
    const view = renderWithAuth(routes, '/recipes/new');
    const title = await screen.findByRole('textbox', { name: 'Tên công thức' });
    await user.click(screen.getByRole('button', { name: /^Tiếp$/ }));
    expect(await screen.findByText('Nhập tên công thức từ 5 đến 100 ký tự.')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Thông tin chung' })).toBeInTheDocument();
    await user.type(title, 'Canh chua cá lóc');
    await user.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    await waitFor(() => expect(view.router.state.location.pathname).toMatch(/^\/recipes\/\d+\/edit$/));
    const path = view.router.state.location.pathname;
    view.unmount();
    renderWithAuth(routes, path);
    expect(await screen.findByDisplayValue('Canh chua cá lóc')).toBeInTheDocument();
  });

  it('restores edits and the active step from a browser checkpoint and syncs on reconnect', async () => {
    const online = vi.spyOn(window.navigator, 'onLine', 'get').mockReturnValue(false);
    const key = crypto.randomUUID();
    checkpoint(owner, { key, id: null, status: 'DRAFT', dirty: true, issues: [], document: { ...emptyDraft(), lastWizardStep: 5 } });
    const path = `/recipes/new?draft=${key}`;
    const view = renderWithAuth(routes, path);
    const field = await screen.findByRole('textbox', { name: /Video YouTube/ });
    fireEvent.change(field, { target: { value: 'https://youtu.be/dQw4w9WgXcQ' } });
    expect(screen.getByText('Ngoại tuyến — đã lưu trên máy này')).toBeInTheDocument();
    view.unmount();
    const resumed = renderWithAuth(routes, path);
    expect(await screen.findByDisplayValue('https://youtu.be/dQw4w9WgXcQ')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: 'Video' })).toBeInTheDocument();
    online.mockReturnValue(true);
    fireEvent(window, new Event('online'));
    await waitFor(() => expect(resumed.router.state.location.pathname).toMatch(/^\/recipes\/\d+\/edit$/));
  });

  it('lets an unverified account save at review without allowing submission', async () => {
    server.use(signedInHandler({ emailVerified: false }), ...recipeEditorHandlers({ owner: 'unverified', emailVerified: false }));
    const key = crypto.randomUUID();
    checkpoint(owner, { key, id: null, status: 'DRAFT', dirty: false, issues: [], document: { ...emptyDraft(), lastWizardStep: 6 } });
    renderWithAuth(routes, `/recipes/new?draft=${key}`);
    expect(await screen.findByText('Xác minh email trước khi gửi duyệt. Bạn vẫn có thể lưu bản nháp.')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Gửi duyệt' })).toBeDisabled();
    expect(screen.getByRole('button', { name: 'Lưu nháp' })).toBeEnabled();
  });

  it('continues a saved draft from the My Recipes tab', async () => {
    const key = crypto.randomUUID();
    const view = renderWithAuth(routes, `/recipes/new?draft=${key}`);
    const title = await screen.findByRole('textbox', { name: 'Tên công thức' });
    fireEvent.change(title, { target: { value: 'Canh rau củ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    await waitFor(() => expect(view.router.state.location.pathname).toMatch(/^\/recipes\/\d+\/edit$/));
    view.unmount();
    renderWithAuth(routes, '/me/recipes');
    expect(await screen.findByText('Canh rau củ')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Tiếp tục chỉnh sửa' })).toHaveAttribute('href', expect.stringMatching(/^\/recipes\/\d+\/edit$/));
    expect(screen.getByRole('tab', { name: /Chờ duyệt/ })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /Đã xuất bản/ })).toBeInTheDocument();
    expect(screen.getByRole('tab', { name: /Từ chối/ })).toBeInTheDocument();
  });

  it('keeps suggestions attached to the right row and marks a new proposal', async () => {
    const user = userEvent.setup();
    const { path } = await createDraft({ lastWizardStep: 2, ingredients: [] });
    renderWithAuth(routes, path);
    await user.click(await screen.findByRole('button', { name: 'Thêm nguyên liệu' }));
    await user.click(screen.getByRole('button', { name: 'Thêm nguyên liệu' }));
    const first = screen.getByRole('group', { name: 'Nguyên liệu 1' });
    await user.type(within(first).getByRole('textbox', { name: 'Tên nguyên liệu' }), 'hanh la');
    await within(first).findByRole('button', { name: 'Hành lá' });
    await user.click(within(first).getByRole('button', { name: 'Xuống' }));
    const moved = screen.getByRole('group', { name: 'Nguyên liệu 2' });
    expect(moved).toBe(first);
    await user.click(within(moved).getByRole('button', { name: 'Hành lá' }));
    expect(within(moved).getByRole('textbox', { name: 'Tên nguyên liệu' })).toHaveValue('Hành lá');

    const newRow = screen.getByRole('group', { name: 'Nguyên liệu 1' });
    await user.type(within(newRow).getByRole('textbox', { name: 'Tên nguyên liệu' }), 'Lá thơm vườn nhà');
    await user.click(await within(newRow).findByRole('button', { name: /Đề xuất “Lá thơm vườn nhà”/ }));
    expect(within(newRow).getByText('Mới — chờ duyệt')).toBeInTheDocument();
    for (const unit of screen.getAllByRole('combobox', { name: 'Đơn vị' })) await user.selectOptions(unit, '26');
    await user.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    await screen.findByText(/Đã lưu lúc/);
    expect(within(newRow).getByText('Mới — chờ duyệt')).toBeInTheDocument();
  });

  it('renames and reorders ingredient groups, accepts fractions and a unit without a quantity, and reorders steps', async () => {
    const user = userEvent.setup();
    const { draft, path } = await createDraft({
      ...complete, lastWizardStep: 2,
      ingredients: [
        { ingredientId: 103, unitId: 1, quantityText: '0,5', groupName: 'Nước dùng' },
        { ingredientId: 104, unitId: 1, quantityText: '1/2', groupName: 'Nước dùng' },
        { ingredientId: 105, unitId: 26 },
      ],
    });
    renderWithAuth(routes, path);
    const third = await screen.findByRole('group', { name: 'Nguyên liệu 3' });
    fireEvent.change(within(third).getByRole('textbox', { name: 'Nhóm' }), { target: { value: 'Hoàn thiện' } });
    const rename = screen.getByRole('textbox', { name: 'Đổi tên nhóm Hoàn thiện' });
    fireEvent.change(rename, { target: { value: 'Trang trí' } });
    fireEvent.blur(rename);
    await user.click(within(screen.getByRole('group', { name: 'Trang trí' })).getByRole('button', { name: 'Lên' }));
    const first = screen.getByRole('group', { name: 'Nguyên liệu 1' });
    expect(within(first).getByRole('textbox', { name: 'Tên nguyên liệu' })).toHaveValue('Gừng');
    await user.click(within(screen.getByRole('group', { name: 'Nguyên liệu 3' })).getByRole('button', { name: 'Lên' }));
    await user.click(screen.getByRole('button', { name: /^Tiếp$/ }));
    await screen.findByText(/Đã lưu lúc/);
    expect(await screen.findByRole('heading', { name: 'Dụng cụ' })).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /^Tiếp$/ }));
    const step = await screen.findByRole('group', { name: 'Bước 1' });
    await screen.findByText(/Đã lưu lúc/);
    await user.click(within(step).getByRole('button', { name: 'Xuống' }));
    expect(screen.getByRole('group', { name: 'Bước 2' })).toBe(step);
    expect(within(step).getByRole('spinbutton', { name: 'Phút hẹn giờ' })).toHaveValue(15);
    await user.click(screen.getByRole('button', { name: /^Tiếp$/ }));
    await screen.findByText(/Đã lưu lúc/);
    const saved = await mockRequest<RecipeDraft>(`/recipes/${draft.id}/draft`);
    expect(saved.ingredients.map(row => [row.ingredientName, row.groupName, row.quantityText])).toEqual([
      ['Gừng', 'Trang trí', undefined], ['Đậu phụ', 'Nước dùng', '1/2'], ['Thịt gà', 'Nước dùng', '0,5'],
    ]);
    expect(saved.steps.map(step => step.content)).toEqual(['Thêm gừng.', 'Nấu nước dùng.']);
    expect(JSON.stringify(saved)).not.toContain('clientKey');
  });

  it('shows a duplicate ingredient warning without blocking Next', async () => {
    const user = userEvent.setup();
    const { path } = await createDraft({ ...complete, lastWizardStep: 2 });
    renderWithAuth(routes, path);
    const duplicate = await screen.findByRole('group', { name: 'Nguyên liệu 2' });
    expect(within(duplicate).getByText(/Nguyên liệu này đã có trong nhóm/)).toBeInTheDocument();
    expect(within(screen.getByRole('group', { name: 'Nguyên liệu 3' })).queryByText(/đã có trong nhóm/)).not.toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /^Tiếp$/ }));
    expect(await screen.findByRole('heading', { name: 'Dụng cụ' })).toBeInTheDocument();
  });

  it.each([
    ['an invalid MIME type', new File(['text'], 'fake.jpg', { type: 'text/plain' })],
    ['a file over 5 MB', new File([new Uint8Array(5 * 1024 * 1024 + 1)], 'large.png', { type: 'image/png' })],
  ])('rejects %s before uploading a cover', async (_, file) => {
    const { path } = await createDraft({ general: { title: 'Canh rau củ' } });
    const upload = vi.fn();
    server.use(http.post('*/api/v1/recipes/:id/cover', () => { upload(); return HttpResponse.json({}); }));
    renderWithAuth(routes, path);
    fireEvent.change(await screen.findByLabelText(/^Ảnh bìa/), { target: { files: [file] } });
    expect(await screen.findByRole('alert')).toHaveTextContent('Chọn ảnh JPEG, PNG hoặc WebP không quá 5 MB.');
    expect(screen.getByDisplayValue('Canh rau củ')).toBeInTheDocument();
    expect(upload).not.toHaveBeenCalled();
  });

  it('retains a failed cover upload and retries the same file without losing the draft', async () => {
    const { draft, path } = await createDraft({ general: { title: 'Canh giữ nguyên' } });
    const files = new Map<string, File>();
    vi.spyOn(pendingCovers, 'put').mockImplementation(async (key, file) => { files.set(key, file); });
    vi.spyOn(pendingCovers, 'get').mockImplementation(async key => files.get(key));
    vi.spyOn(pendingCovers, 'delete').mockImplementation(async key => { files.delete(key); });
    vi.spyOn(URL, 'createObjectURL').mockReturnValue('blob:cover-preview');
    let attempts = 0;
    const uploads: File[] = [];
    server.use(http.post('*/api/v1/recipes/:id/cover', async ({ request }) => {
      uploads.push((await request.formData()).get('file') as File);
      attempts += 1;
      return attempts === 1 ? new HttpResponse(null, { status: 503 })
        : HttpResponse.json({ coverImageUrl: '/cover-retried.png' });
    }));
    renderWithAuth(routes, path);
    fireEvent.change(await screen.findByLabelText(/^Ảnh bìa/), {
      target: { files: [new File(['cover data'], 'cover.png', { type: 'image/png' })] },
    });
    await waitFor(() => expect(files.size).toBe(1));
    fireEvent.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    const retry = await screen.findByRole('button', { name: 'Thử tải lại ảnh bìa' });
    expect(screen.getByRole('alert')).toHaveTextContent('Tải ảnh bìa thất bại.');
    expect(screen.getByDisplayValue('Canh giữ nguyên')).toBeInTheDocument();
    expect(recoverDrafts(owner)[0].coverPending).toBeTruthy();
    fireEvent.click(retry);
    await waitFor(() => expect(recoverDrafts(owner)[0].coverPending).toBeUndefined());
    expect(attempts).toBe(2);
    expect(uploads.map(file => [file.name, file.type, file.size])).toEqual([
      ['cover.png', 'image/png', 10], ['cover.png', 'image/png', 10],
    ]);
    expect(files.size).toBe(0);
    expect((await mockRequest<RecipeDraft>(`/recipes/${draft.id}/draft`)).general.title).toBe('Canh giữ nguyên');
    expect(screen.queryByRole('button', { name: 'Thử tải lại ảnh bìa' })).not.toBeInTheDocument();
  });

  it('rejects other video links and previews only allowed YouTube and TikTok embeds', async () => {
    const user = userEvent.setup();
    const { path } = await createDraft({ lastWizardStep: 5 });
    renderWithAuth(routes, path);
    const field = await screen.findByRole('textbox', { name: /Video YouTube/ });
    fireEvent.change(field, { target: { value: 'https://youtube.com.example.org/watch?v=dQw4w9WgXcQ' } });
    await user.click(screen.getByRole('button', { name: /^Tiếp$/ }));
    expect(await screen.findByText(/Dùng liên kết video HTTPS từ YouTube hoặc TikTok/)).toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Xem trước video' })).not.toBeInTheDocument();
    fireEvent.change(field, { target: { value: 'https://youtu.be/dQw4w9WgXcQ' } });
    await user.click(screen.getByRole('button', { name: 'Xem trước video' }));
    const youtube = screen.getByTitle('Xem trước video công thức');
    expect(youtube).toHaveAttribute('src', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ');
    expect(youtube).toHaveAttribute('sandbox', 'allow-scripts allow-same-origin allow-presentation');
    expect(youtube).toHaveAttribute('allow', 'encrypted-media; fullscreen; picture-in-picture');
    fireEvent.change(field, { target: { value: 'https://www.tiktok.com/@wikicook/video/1234567' } });
    await user.click(screen.getByRole('button', { name: 'Xem trước video' }));
    expect(screen.getByTitle('Xem trước video công thức')).toHaveAttribute('src', 'https://www.tiktok.com/embed/v2/1234567');
  });

  it('previews recipe data and submits to PENDING only after confirmation', async () => {
    const user = userEvent.setup();
    const { draft, path } = await createDraft(complete);
    await uploadMockCover(draft.id);
    renderWithAuth(routes, path);
    await screen.findByRole('heading', { name: 'Xem lại' });
    for (const text of ['Việt Nam', 'Món canh', 'Dễ', 'Luộc', 'Món nhanh', 'Nồi']) {
      expect(await screen.findByText(text)).toBeInTheDocument();
    }
    expect(screen.getByRole('heading', { name: 'Nước dùng' })).toBeInTheDocument();
    expect(screen.getByText(/Thái miếng/)).toBeInTheDocument();
    expect(screen.getByText('⏱ 15 phút')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Xem trước video' }));
    expect(screen.getByTitle('Xem trước video công thức')).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Gửi duyệt' }));
    const dialog = screen.getByRole('dialog', { name: 'Xác nhận gửi duyệt' });
    await user.click(within(dialog).getByRole('button', { name: 'Tiếp tục chỉnh sửa' }));
    expect((await mockRequest<RecipeDraft>(`/recipes/${draft.id}/draft`)).status).toBe('DRAFT');
    await user.click(screen.getByRole('button', { name: 'Gửi duyệt' }));
    const submit = vi.spyOn(recipeEditorApi, 'submit');
    await user.dblClick(within(screen.getByRole('dialog', { name: 'Xác nhận gửi duyệt' })).getByRole('button', { name: 'Xác nhận gửi duyệt' }));
    expect(await screen.findByText('Công thức đã được gửi duyệt.')).toBeInTheDocument();
    expect(submit).toHaveBeenCalledTimes(1);
    expect(screen.queryByRole('button', { name: 'Lưu nháp' })).not.toBeInTheDocument();
    expect((await mockRequest<RecipeDraft>(`/recipes/${draft.id}/draft`)).status).toBe('PENDING');
    await user.click(screen.getByRole('link', { name: /Công thức của tôi/ }));
    expect(await screen.findByRole('link', { name: 'Xem công thức' })).toHaveAttribute('href', path);
    expect(screen.getByText('Canh gà gừng')).toBeInTheDocument();
  });

  it('renders validation returned by a 422 submission and links to the relevant step', async () => {
    const user = userEvent.setup();
    const { draft, path } = await createDraft(complete);
    await uploadMockCover(draft.id);
    server.use(http.post('*/api/v1/recipes/:id/submit', () => HttpResponse.json({
      code: 'INCOMPLETE', issues: [{ step: 2, field: 'ingredients[0].unitId', code: 'INACTIVE_OPTION' }],
    }, { status: 422 })));
    renderWithAuth(routes, path);
    await user.click(await screen.findByRole('button', { name: 'Gửi duyệt' }));
    await user.click(screen.getByRole('button', { name: 'Xác nhận gửi duyệt' }));
    expect(await screen.findByText(/Cần bổ sung các mục được đánh dấu/)).toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: /Nguyên liệu · Lựa chọn này đã ngừng sử dụng/ }));
    expect(await screen.findByRole('heading', { name: 'Nguyên liệu' })).toBeInTheDocument();
    expect(await screen.findByText(/Lựa chọn này đã ngừng sử dụng/)).toBeInTheDocument();
  });

  it.each([true, false])('compares both drafts after a 409 and applies the user choice (keepLocal=%s)', async (keepLocal) => {
    const user = userEvent.setup();
    const { draft, path } = await createDraft({ general: { title: 'Canh lúc đầu' } });
    renderWithAuth(routes, path);
    await waitFor(() => expect(screen.getByRole('textbox', { name: 'Tên công thức' })).toHaveValue('Canh lúc đầu'));
    fireEvent.change(screen.getByRole('textbox', { name: 'Tên công thức' }), { target: { value: 'Canh chỉnh trên máy' } });
    const editedAt = recoverDrafts(owner)[0].editedAt;
    const serverDraft = await mockRequest<RecipeDraft>(`/recipes/${draft.id}/draft`, 'PUT', {
      ...draftInput(draft), general: { title: 'Canh trên máy chủ' },
    });
    await user.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    const dialog = await screen.findByRole('dialog', { name: 'Xung đột bản nháp' });
    expect(within(dialog).getByText('Canh trên máy chủ')).toBeInTheDocument();
    expect(within(dialog).getByText('Canh chỉnh trên máy')).toBeInTheDocument();
    expect([...dialog.querySelectorAll('time')].map(time => time.dateTime)).toEqual([serverDraft.updatedAt, editedAt]);
    await user.click(within(dialog).getByRole('button', { name: keepLocal ? 'Giữ bản trên máy này' : 'Dùng bản trên máy chủ' }));
    await screen.findByText(/Đã lưu lúc/);
    const expectedTitle = keepLocal ? 'Canh chỉnh trên máy' : 'Canh trên máy chủ';
    expect(screen.getByDisplayValue(expectedTitle)).toBeInTheDocument();
    const saved = await mockRequest<RecipeDraft>(`/recipes/${draft.id}/draft`);
    expect(saved.general.title).toBe(expectedTitle);
    expect(saved.version).toBe(serverDraft.version + Number(keepLocal));
  });

  it.each(['DRAFT', 'REVISION_REQUESTED'] as const)('labels an existing %s draft with unsynced changes after the server list loads', async status => {
    const user = userEvent.setup();
    const { draft, key, path } = await createDraft({ general: { title: 'Bản đã đồng bộ' } });
    if (status === 'REVISION_REQUESTED') server.use(...recipeEditorHandlers({ owner: 'recipe-test', emailVerified: true }, [{ ...draft, status }]));
    checkpoint(owner, { key, id: draft.id, status, dirty: true, issues: [],
      document: { ...draftInput(draft), general: { title: 'Bản chỉnh ngoại tuyến' } } });
    const view = renderWithAuth(routes, `/me/recipes?status=${status}`);
    await screen.findByRole('tab', { name: `${statusNames[status]} (1)` });
    expect(screen.getAllByRole('listitem')).toHaveLength(1);
    expect(screen.getByText('Có thay đổi chưa đồng bộ')).toBeInTheDocument();
    expect(screen.getByText('Bản chỉnh ngoại tuyến')).toBeInTheDocument();
    await user.click(screen.getByRole('link', { name: 'Tiếp tục chỉnh sửa' }));
    expect(view.router.state.location.pathname).toBe(path);
    expect(await screen.findByDisplayValue('Bản chỉnh ngoại tuyến')).toBeInTheDocument();
    await user.click(within(await screen.findByRole('dialog', { name: 'Khôi phục bản nháp' }))
      .getByRole('button', { name: 'Khôi phục bản trên máy này' }));
    await waitFor(() => expect(recoverDrafts(owner)[0].dirty).toBe(false));
  });

  it('guards navigation and closing a tab only while there are unsynced edits', async () => {
    const user = userEvent.setup();
    const { path } = await createDraft({ general: { title: 'Canh rau củ' } });
    const view = renderWithAuth(routes, path);
    const input = await screen.findByRole('textbox', { name: 'Tên công thức' });
    fireEvent.change(input, { target: { value: 'Canh còn đang soạn' } });
    const attempt = new Event('beforeunload', { cancelable: true });
    fireEvent(window, attempt);
    expect(attempt.defaultPrevented).toBe(true);
    await user.click(screen.getByRole('link', { name: /Công thức của tôi/ }));
    const dialog = screen.getByRole('alertdialog');
    await user.click(within(dialog).getByRole('button', { name: 'Ở lại' }));
    expect(view.router.state.location.pathname).toBe(path);
    expect(input).toHaveValue('Canh còn đang soạn');
    await user.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    await screen.findByText(/Đã lưu lúc/);
    const afterSave = new Event('beforeunload', { cancelable: true });
    fireEvent(window, afterSave);
    expect(afterSave.defaultPrevented).toBe(false);
    await user.click(screen.getByRole('link', { name: /Công thức của tôi/ }));
    expect(await screen.findByRole('heading', { name: 'Công thức của tôi' })).toBeInTheDocument();
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();
  });
  it('replaces a hand-edited draft query with a UUID before creating a draft', async () => {
    const create = vi.spyOn(recipeEditorApi, 'create');
    const view = renderWithAuth(routes, '/recipes/new?draft=not-a-uuid');
    await screen.findByLabelText('Tên công thức');
    expect(view.router.state.location.search).toMatch(/draft=[0-9a-f-]{36}/);
    fireEvent.change(screen.getByLabelText('Tên công thức'), { target: { value: 'Bản nháp hợp lệ' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    await waitFor(() => expect(create).toHaveBeenCalled());
    expect(create.mock.calls[0][0]).toMatch(/^[0-9a-f-]{36}$/);
  });

  it('attaches 400 ingredient ID errors once and preserves input while autosave is paused', async () => {
    const { path } = await createDraft({ ...complete, lastWizardStep: 2 });
    server.use(http.put('*/api/v1/recipes/:id/draft', () => HttpResponse.json({ status: 400, code: 'VALIDATION_ERROR',
      issues: [{ step: 2, field: 'ingredients[0].ingredientId', code: 'UNKNOWN_OPTION' }] }, { status: 400 })));
    renderWithAuth(routes, path);
    const row = await screen.findByRole('group', { name: 'Nguyên liệu 1' });
    fireEvent.change(within(row).getByLabelText('Ghi chú'), { target: { value: 'Giữ ghi chú' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu nháp' }));
    expect(await screen.findByText(/Bản nháp được giữ trên máy này/)).toBeInTheDocument();
    expect(within(row).getByLabelText('Tên nguyên liệu')).toHaveAttribute('aria-invalid', 'true');
    expect(within(row).getAllByText(/Lựa chọn này không còn tồn tại/)).toHaveLength(1);
    expect(within(row).getByLabelText('Ghi chú')).toHaveValue('Giữ ghi chú');
  });

  it('shows all six status tabs and withdraws from a pending card', async () => {
    const seed: RecipeDraft = { ...emptyDraft(), id: 81, status: 'PENDING', issues: [], updatedAt: '2026-12-04T00:00:00Z', general: { title: 'Canh chờ duyệt' } };
    server.use(...recipeEditorHandlers({ owner: 'recipe-test', emailVerified: true }, [seed]));
    renderWithAuth(routes, '/me/recipes?status=PENDING');
    expect(await screen.findByText('Canh chờ duyệt')).toBeInTheDocument();
    for (const name of ['Bản nháp', 'Chờ duyệt', 'Đã xuất bản', 'Cần chỉnh sửa', 'Từ chối', 'Đã lưu trữ']) {
      expect(screen.getByRole('tab', { name: new RegExp(name) })).toHaveClass('wk-tab');
    }
    const pendingTab = screen.getByRole('tab', { name: /Chờ duyệt/ });
    pendingTab.focus();
    fireEvent.keyDown(pendingTab, { key: 'End' });
    expect(screen.getByRole('tab', { name: /Đã lưu trữ/ })).toHaveAttribute('aria-selected', 'true');
    fireEvent.keyDown(screen.getByRole('tab', { name: /Đã lưu trữ/ }), { key: 'Home' });
    fireEvent.keyDown(screen.getByRole('tab', { name: /Bản nháp/ }), { key: 'ArrowRight' });
    fireEvent.click(await screen.findByRole('button', { name: 'Rút lại để sửa' }));
    expect(await screen.findByRole('link', { name: 'Tiếp tục chỉnh sửa' })).toHaveAttribute('href', '/recipes/81/edit');
  });

  it.each(['REJECTED', 'REVISION_REQUESTED'] as const)('shows the actual moderation note for %s and its valid action', async status => {
    const seed: RecipeDraft = { ...emptyDraft(), ...complete, id: 82, status, issues: [], updatedAt: '2026-12-04T00:00:00Z', lastMessage: 'Bổ sung hướng dẫn sơ chế.' };
    server.use(...recipeEditorHandlers({ owner: 'recipe-test', emailVerified: true }, [seed]));
    renderWithAuth(routes, '/recipes/82/edit');
    expect(await screen.findByText('Bổ sung hướng dẫn sơ chế.')).toBeInTheDocument();
    if (status === 'REJECTED') {
      expect(screen.queryByRole('button', { name: 'Lưu nháp' })).not.toBeInTheDocument();
      fireEvent.click(screen.getByRole('button', { name: 'Sao chép sang nháp mới' }));
      expect(await screen.findByLabelText('Tên công thức')).toHaveValue('Canh gà gừng');
    } else {
      expect(screen.getByRole('button', { name: 'Gửi lại để duyệt' })).toBeInTheDocument();
    }
  });

});
