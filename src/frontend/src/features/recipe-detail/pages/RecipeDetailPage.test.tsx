import { fullscreenAdapter, getAudioSynth } from '@/features/cooking-mode/adapters/browserCapabilities';
import { act, render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { createMemoryRouter, MemoryRouter, Route, RouterProvider, Routes } from 'react-router-dom';
import { AuthContext, type AuthContextValue } from '@/features/auth/authContext';
import { setup as setupSaves, Where } from '@/features/collections/__tests__/helpers';
import { emptyList } from '@/features/reviews/__tests__/fixtures';
import { listHandler } from '@/features/reviews/__tests__/handlers';
import { installMemoryStorage } from '@/shared/api/memoryStorage.testutil';
import { server } from '@/test/server';
import { recipeDetailApi } from '../api';
import type { RecipeDetail } from '../types';
import { RecipeDetailPage } from './RecipeDetailPage';

const DETAIL_URL = '/api/v1/recipes/:id';

const guest: AuthContextValue = {
  status: 'guest',
  account: null,
  restriction: null,
  updateAccount: () => {},
  signIn: () => {},
  signOut: async () => true,
  addSignOutGuard: () => () => {},
};

function makeRecipe(overrides: Partial<RecipeDetail> = {}): RecipeDetail {
  return {
    id: 101,
    status: 'PUBLISHED',
    title: 'Gà kho gừng',
    description: 'Món kho đậm đà cho ngày mưa',
    coverImageUrl: 'https://cdn.example.com/recipes/101.jpg',
    cuisine: { id: 1, slug: 'viet-nam', name: 'Việt Nam' },
    category: { id: 4, slug: 'mon-kho', name: 'Món kho' },
    methods: [],
    tags: [],
    equipment: [],
    difficulty: 'EASY',
    prepTimeMinutes: 10,
    cookTimeMinutes: 15,
    totalTimeMinutes: 25,
    servings: 3,
    ratingAvg: 4.7,
    reviewCount: 88,
    ingredientGroups: [
      {
        name: 'Nguyên liệu (Cho 3 người)',
        items: [
          { ingredientId: 12, name: 'Thịt gà', quantity: 500, unit: { code: 'g', name: 'g' }, amountText: '500', note: null, optional: false },
          { ingredientId: 31, name: 'Gừng', quantity: 1, unit: { code: 'cu', name: 'củ' }, amountText: '1', note: null, optional: false },
          { ingredientId: 40, name: 'Muối', quantity: null, unit: { code: 'to_taste', name: 'vừa đủ' }, amountText: null, note: null, optional: false },
        ],
      },
    ],
    steps: [
      { position: 1, title: 'Ướp gà', content: 'Ướp gà với gừng và nước mắm 15 phút.', timerSeconds: 900, imageUrls: ['https://cdn.example.com/s1.jpg'] },
      { position: 2, title: null, content: 'Kho lửa nhỏ đến khi sệt.', timerSeconds: null, imageUrls: [] },
    ],
    video: { url: 'https://www.youtube.com/watch?v=SW_cdP6LVi0', platform: 'YOUTUBE' },
    author: { id: null, displayName: 'angingon.com' },
    source: { name: 'angingon.com', url: 'https://angingon.com/ga-kho-gung' },
    publishedAt: '2026-10-12T00:00:00Z',
    isOwner: false,
    ...overrides,
  };
}

function renderPage(path = '/recipes/101') {
  return render(
    <AuthContext.Provider value={guest}>
      <MemoryRouter initialEntries={[path]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
        <Routes>
          <Route path="/recipes/:id" element={<RecipeDetailPage />} />
        </Routes>
      </MemoryRouter>
    </AuthContext.Provider>,
  );
}

/** 090: what the nutrition and allergen blocks read. Tests override them with `server.use(...)`. */
function nutritionHandlers(
  nutrition: Record<string, unknown> = {
    state: 'NO_DATA',
    lowConfidence: false,
    dietLabels: [],
    excluded: { toTaste: [], optional: [] },
  },
  allergens: { code: string; name: string; inMyProfile?: boolean }[] = [],
) {
  return [
    http.get('/api/v1/recipes/:id/nutrition', ({ params }) =>
      HttpResponse.json({ recipeId: Number(params.id), ...nutrition }),
    ),
    http.get('/api/v1/recipes/:id/allergens', ({ params }) =>
      HttpResponse.json({ recipeId: Number(params.id), allergens }),
    ),
  ];
}

beforeEach(() => {
  installMemoryStorage();
  server.use(listHandler(emptyList()), ...nutritionHandlers());
});

describe('RecipeDetailPage (060 T037, W-NU01)', () => {
  it('shows a skeleton while loading, then the header with cover, title, times, difficulty, servings and rating', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
    renderPage();

    expect(screen.getByTestId('detail-skeleton')).toBeInTheDocument();
    expect(screen.getByRole('status', { name: 'Đang tải công thức' })).toHaveAttribute('aria-busy', 'true');
    expect(await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' })).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1, name: 'Gà kho gừng' })).not.toHaveFocus();
    expect(screen.getByRole('img', { name: 'Gà kho gừng' })).toHaveAttribute('src', 'https://cdn.example.com/recipes/101.jpg');
    expect(screen.getByText('Món kho · Việt Nam')).toBeInTheDocument();
    expect(screen.getByText('25 phút')).toBeInTheDocument();
    expect(screen.getByText('Dễ')).toBeInTheDocument();
    expect(screen.getByText('3 phần')).toBeInTheDocument();
    expect(screen.getByText('4,7')).toBeInTheDocument();
    expect(screen.getByText('88 đánh giá')).toBeInTheDocument();
    expect(screen.getByText('Sơ chế 10 phút')).toBeInTheDocument();
    expect(screen.getByText('Nấu 15 phút')).toBeInTheDocument();
    // in the hero, and in the bar that stays in reach; CSS shows one of them at a time
    const cook = screen.getAllByRole('link', { name: 'Bắt đầu nấu' });
    expect(cook.map((link) => link.getAttribute('href'))).toEqual(['/cooking/101', '/cooking/101']);
  });

  it.each([null, '', '   '])('uses presentation labels for a draft title %j and null difficulty', async title => {
    const draft = makeRecipe({ status: 'DRAFT', title, difficulty: null, isOwner: true,
      prepTimeMinutes: null, cookTimeMinutes: null, totalTimeMinutes: null, servings: null });
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(draft)));
    renderPage();

    expect(await screen.findByRole('heading', { level: 1, name: 'Công thức chưa đặt tên' })).toBeInTheDocument();
    expect(within(screen.getByRole('navigation', { name: 'Vị trí' })).getByText('Công thức chưa đặt tên')).toHaveAttribute('aria-current', 'page');
    expect(screen.getByRole('img', { name: 'Công thức chưa đặt tên' })).toBeInTheDocument();
    expect(screen.getByTitle('Video: Công thức chưa đặt tên')).toBeInTheDocument();
    expect(screen.getByText('Chưa chọn độ khó')).toBeInTheDocument();
    expect(screen.queryByText('Dễ')).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Bắt đầu nấu' })).not.toBeInTheDocument();
    expect(screen.queryByText('1 phần')).not.toBeInTheDocument();
    expect(draft.title).toBe(title);
    expect(draft.difficulty).toBeNull();
  });

  it('labels a missing cover on an untitled draft', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ status: 'DRAFT', title: null, difficulty: null, coverImageUrl: null }))));
    renderPage();
    expect(await screen.findByRole('img', { name: 'Ảnh Công thức chưa đặt tên' })).toBeInTheDocument();
  });

  it('keeps a named draft title when only difficulty is null', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ status: 'DRAFT', difficulty: null }))));
    renderPage();
    expect(await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' })).toBeInTheDocument();
    expect(screen.getByText('Chưa chọn độ khó')).toBeInTheDocument();
    expect(screen.queryByText('Dễ')).not.toBeInTheDocument();
  });

  it('hides "Bắt đầu nấu" on the author\'s own draft, since Cooking Mode opens only published recipes', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ status: 'DRAFT', isOwner: true }))));
    renderPage();

    expect(await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Bắt đầu nấu' })).toBeNull();
  });

  it('says once, in the reviews, that nobody rated the recipe', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ ratingAvg: null, reviewCount: 0 }))));
    renderPage();

    expect(await screen.findByRole('heading', { name: 'Chưa có đánh giá nào' })).toBeInTheDocument();
    expect(screen.getAllByText(/Chưa có (đánh giá|điểm)/)).toHaveLength(1);
  });

  it('shows the ingredients at once, with the servings they are for', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
    renderPage();

    const panel = (await screen.findByRole('heading', { name: 'Nguyên liệu' })).closest('section')!;
    expect(within(panel).getByText('500 g')).toBeVisible();
    expect(within(panel).getByText('Cho 3 phần')).toBeInTheDocument();
    expect(within(panel).queryByRole('button')).not.toBeInTheDocument();
  });

  it('puts the nutrition after the steps and before the reviews', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
    renderPage();

    const steps = await screen.findByRole('heading', { name: 'Các bước' });
    const nutrition = screen.getByRole('region', { name: 'Dinh dưỡng' });
    expect(steps.compareDocumentPosition(nutrition)).toBe(Node.DOCUMENT_POSITION_FOLLOWING);
    expect(nutrition.compareDocumentPosition(screen.getByRole('heading', { name: 'Đánh giá' }))).toBe(Node.DOCUMENT_POSITION_FOLLOWING);
  });

  it('links each section that the page has, and only those', async () => {
    server.use(http.get(DETAIL_URL, ({ params }) =>
      HttpResponse.json(params.id === '101' ? makeRecipe() : makeRecipe({ id: 102, status: 'DRAFT', isOwner: true, ingredientGroups: [] }))));
    const labels = () => within(screen.getByRole('navigation', { name: 'Các phần của công thức' })).getAllByRole('link').map((link) => {
      expect(document.getElementById(link.getAttribute('href')!.slice(1))).toBeInTheDocument();
      return link.textContent;
    });
    const { unmount } = renderPage();
    await screen.findByRole('heading', { level: 1 });
    expect(labels()).toEqual(['Nguyên liệu', 'Các bước', 'Dinh dưỡng', 'Đánh giá']);
    unmount();

    renderPage('/recipes/102');
    await screen.findByRole('heading', { level: 1 });
    expect(labels()).toEqual(['Các bước', 'Đánh giá']);
  });

  it('lists the ingredients with their amounts and the steps with timer chips and photos', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
    renderPage();

    const ingredients = (await screen.findByRole('heading', { name: 'Nguyên liệu' })).closest('section')!;
    expect(within(ingredients).getByText('Thịt gà').closest('li')).toHaveTextContent('500 g');
    expect(within(ingredients).getByText('Muối').closest('li')).toHaveTextContent('vừa đủ');
    // the imported group name only repeats the panel's title and the servings above
    expect(within(ingredients).queryByText('Nguyên liệu (Cho 3 người)')).not.toBeInTheDocument();

    const steps = screen.getByRole('heading', { name: 'Các bước' }).closest('section')!;
    expect(within(steps).getByRole('heading', { name: 'Ướp gà' })).toBeInTheDocument();
    expect(within(steps).getByText('Kho lửa nhỏ đến khi sệt.')).toBeInTheDocument();
    expect(within(steps).getAllByText('15 phút')[1]).toBeInTheDocument();
    expect(within(steps).getByRole('img', { name: 'Bước 1 – ảnh 1' })).toHaveAttribute('src', 'https://cdn.example.com/s1.jpg');
  });

  it('shows the video player at once, after the steps, with a link for a video that cannot be embedded', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
    renderPage();

    const player = await screen.findByTitle('Video: Gà kho gừng');
    expect(player).toHaveAttribute('src', 'https://www.youtube-nocookie.com/embed/SW_cdP6LVi0');
    expect(player.compareDocumentPosition(screen.getByRole('heading', { name: 'Các bước' }))).toBe(
      Node.DOCUMENT_POSITION_PRECEDING,
    );
    expect(player.compareDocumentPosition(screen.getByRole('heading', { name: 'Đánh giá' }))).toBe(
      Node.DOCUMENT_POSITION_FOLLOWING,
    );
    const link = screen.getByRole('link', { name: 'Xem trên YouTube' });
    expect(link).toHaveAttribute('href', 'https://www.youtube.com/watch?v=SW_cdP6LVi0');
    expect(link).toHaveAttribute('rel', 'noopener noreferrer');
  });

  it('never links a video url it does not recognise', async () => {
    server.use(
      http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ video: { url: 'javascript:alert(1)', platform: 'YOUTUBE' } }))),
    );
    renderPage();

    await screen.findByRole('heading', { level: 1 });
    expect(screen.queryByRole('heading', { name: 'Video' })).not.toBeInTheDocument();
    expect(document.querySelector('a[href^="javascript" i]')).toBeNull();
  });

  it('credits the imported recipe with a safe link', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
    renderPage();

    const link = await screen.findByRole('link', { name: 'angingon.com' });
    expect(link).toHaveAttribute('href', 'https://angingon.com/ga-kho-gung');
    expect(link).toHaveAttribute('rel', 'noopener noreferrer');
    expect(screen.queryByText(/Theo danh mục nguyên liệu/)).not.toBeInTheDocument();
  });

  it.each(['javascript:alert(document.cookie)', ' JavaScript:alert(1)', 'data:text/html,<script>alert(1)</script>', 'not a url'])(
    'credits the source as plain text, never a link, when its url is %j',
    async (url) => {
      server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ source: { name: 'angingon.com', url } }))));
      renderPage();

      expect((await screen.findAllByText('angingon.com')).length).toBeGreaterThan(0);
      expect(screen.queryByRole('link', { name: 'angingon.com' })).toBeNull();
      expect(document.querySelector('a[href^="javascript" i], a[href^="data" i]')).toBeNull();
    },
  );

  it('renders user text as text, never as HTML', async () => {
    server.use(
      http.get(DETAIL_URL, () =>
        HttpResponse.json(makeRecipe({ description: '<img src=x onerror=alert(1)>', source: null, author: { id: 5, displayName: 'Lan' } })),
      ),
    );
    renderPage();

    expect(await screen.findByText('<img src=x onerror=alert(1)>')).toBeInTheDocument();
    expect(document.querySelector('img[src="x"]')).toBeNull();
    expect(screen.getByText('Lan')).toBeInTheDocument();
  });

  it('links the recipe author to /profiles/:id when source is null and author.id is present, and keeps deleted/null author as plain text', async () => {
    server.use(
      http.get(DETAIL_URL, ({ params }) =>
        HttpResponse.json(
          params.id === '101'
            ? makeRecipe({ id: 101, source: null, author: { id: 5, displayName: 'Đầu bếp Lan' } })
            : makeRecipe({ id: 102, source: null, author: { id: null, displayName: 'Người dùng đã xóa' } }),
        ),
      ),
    );

    const { unmount } = renderPage('/recipes/101');
    expect(await screen.findByRole('link', { name: 'Đầu bếp Lan' })).toHaveAttribute('href', '/profiles/5');
    unmount();

    renderPage('/recipes/102');
    expect(await screen.findByText('Người dùng đã xóa')).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Người dùng đã xóa' })).toBeNull();
  });

  it('shows "Công thức này không còn tồn tại" for a 404', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json({ status: 404, code: 'NOT_FOUND' }, { status: 404 })));
    renderPage();

    expect(await screen.findByRole('heading', { name: 'Công thức này không còn tồn tại' })).toBeInTheDocument();
  });

  it('offers "Thử lại" after a failure and loads on retry', async () => {
    let fail = true;
    server.use(
      http.get(DETAIL_URL, () =>
        fail ? HttpResponse.json({ status: 500 }, { status: 500 }) : HttpResponse.json(makeRecipe()),
      ),
    );
    renderPage();

    const retry = await screen.findByRole('button', { name: 'Thử lại' });
    fail = false;
    await userEvent.click(retry);
    expect(await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' })).toBeInTheDocument();
    await waitFor(() => expect(screen.getByRole('heading', { level: 1, name: 'Gà kho gừng' })).toHaveFocus());
  });

  it('returns retry focus to the new error heading if the request fails again', async () => {
    const user = userEvent.setup();
    server.use(http.get(DETAIL_URL, () => HttpResponse.json({ status: 500 }, { status: 500 })));
    renderPage();
    await user.click(await screen.findByRole('button', { name: 'Thử lại' }));
    const heading = await screen.findByRole('heading', { name: 'Không tải được công thức' });
    await waitFor(() => expect(heading).toHaveFocus());
    await user.tab();
    expect(screen.getByRole('button', { name: 'Thử lại' })).toHaveFocus();
  });

  it('places retry focus on the not-found heading if the recipe disappears', async () => {
    let calls = 0;
    server.use(http.get(DETAIL_URL, () => {
      const status = ++calls === 1 ? 500 : 404;
      return HttpResponse.json({ status }, { status });
    }));
    renderPage();
    await userEvent.click(await screen.findByRole('button', { name: 'Thử lại' }));
    const heading = await screen.findByRole('heading', { name: 'Công thức này không còn tồn tại' });
    await waitFor(() => expect(heading).toHaveFocus());
    await userEvent.tab();
    expect(screen.getByRole('link', { name: 'Về Khám phá' })).toHaveFocus();
  });
  it('keeps the route\'s recipe when an older request resolves after a navigation', async () => {
    const pending = new Map<number, (recipe: RecipeDetail) => void>();
    const spy = vi.spyOn(recipeDetailApi, 'get').mockImplementation(
      (id: number) => new Promise<RecipeDetail>((resolve) => pending.set(id, resolve)),
    );
    try {
      const router = createMemoryRouter([{ path: '/recipes/:id', element: <RecipeDetailPage /> }], {
        initialEntries: ['/recipes/101'],
      });
      render(
        <AuthContext.Provider value={guest}>
          <RouterProvider router={router} future={{ v7_startTransition: true }} />
        </AuthContext.Provider>,
      );
      await waitFor(() => expect(pending.has(101)).toBe(true));
      await act(() => router.navigate('/recipes/202'));
      await waitFor(() => expect(pending.has(202)).toBe(true));

      await act(async () => pending.get(202)!(makeRecipe({ id: 202, title: 'Canh chua' })));
      expect(await screen.findByRole('heading', { level: 1, name: 'Canh chua' })).toBeInTheDocument();
      await act(async () => pending.get(101)!(makeRecipe()));

      expect(screen.getByRole('heading', { level: 1, name: 'Canh chua' })).toBeInTheDocument();
      expect(screen.queryByRole('heading', { level: 1, name: 'Gà kho gừng' })).toBeNull();
    } finally {
      spy.mockRestore();
    }
  });

  it('shows every ingredient group under its heading, with row notes and the equipment', async () => {
    server.use(
      http.get(DETAIL_URL, () =>
        HttpResponse.json(
          makeRecipe({
            equipment: [{ id: 3, slug: 'noi-dat', name: 'Nồi đất' }],
            ingredientGroups: [
              {
                name: 'Phần gà',
                items: [
                  { ingredientId: 12, name: 'Thịt gà', quantity: 500, unit: { code: 'g', name: 'g' }, amountText: '500', note: 'chặt miếng vừa ăn', optional: false },
                ],
              },
              {
                name: 'Nước sốt',
                items: [
                  { ingredientId: 50, name: 'Nước mắm', quantity: 2, unit: { code: 'tbsp', name: 'muỗng canh' }, amountText: '2', note: null, optional: false },
                ],
              },
            ],
          }),
        ),
      ),
    );
    renderPage();

    const panel = (await screen.findByRole('heading', { name: 'Nguyên liệu' })).closest('section')!;
    expect(within(panel).getByRole('heading', { name: 'Phần gà' })).toBeInTheDocument();
    expect(within(within(panel).getByRole('list', { name: 'Nước sốt' })).getByText(/Nước mắm/)).toBeInTheDocument();
    expect(within(panel).getByText('chặt miếng vừa ăn')).toBeInTheDocument();
    const equipment = screen.getByRole('heading', { name: 'Dụng cụ' }).closest('section')!;
    expect(within(equipment).getByText('Nồi đất')).toBeInTheDocument();
  });

  it('shows optional ingredients but leaves them out of the import, so the count matches what is added', async () => {
    let body: { excludedIngredientIds: number[] } | null = null;
    server.use(
      http.get(DETAIL_URL, () =>
        HttpResponse.json(
          makeRecipe({
            ingredientGroups: [
              {
                name: null,
                items: [
                  { ingredientId: 12, name: 'Thịt gà', quantity: 500, unit: { code: 'g', name: 'g' }, amountText: '500', note: null, optional: false },
                  { ingredientId: 77, name: 'Ớt', quantity: 1, unit: { code: 'qua', name: 'quả' }, amountText: '1', note: null, optional: true },
                ],
              },
            ],
          }),
        ),
      ),
      http.post('/api/v1/shopping-lists/active/import/recipe', async ({ request }) => {
        body = (await request.json()) as { excludedIngredientIds: number[] };
        return HttpResponse.json({});
      }),
    );
    renderPage();
    const user = userEvent.setup();

    const panel = (await screen.findByRole('heading', { name: 'Nguyên liệu' })).closest('section')!;
    expect(within(panel).getByText(/Ớt/)).toHaveTextContent('(tùy chọn)');
    // the button sits in the action row since the ingredients became a list to read (design 2026-12-16)
    await user.click(screen.getByRole('button', { name: /Thêm vào danh sách đi chợ/ }));
    const sheet = await screen.findByRole('dialog');
    expect(within(sheet).queryByText(/Ớt/)).toBeNull();
    await user.click(within(sheet).getByRole('button', { name: 'Thêm 1 món' }));

    expect(await screen.findByText(/Đã thêm vào danh sách đi chợ/)).toBeInTheDocument();
    expect(body).toMatchObject({ excludedIngredientIds: [] });
  });
});

describe('RecipeDetailPage save block (080 on the real route)', () => {
  const routes = [
    {
      path: '/recipes/:id',
      element: (
        <>
          <RecipeDetailPage />
          <Where />
        </>
      ),
    },
    { path: '/login', element: <Where /> },
  ];
  const detail = (status: RecipeDetail['status'] = 'PUBLISHED') =>
    http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ id: 1, status })));

  it('saves and unsaves a published recipe and opens "Lưu vào bộ sưu tập"', async () => {
    const { fake } = setupSaves(routes, '/recipes/1', { extra: [detail()] });
    const user = userEvent.setup();

    const save = await screen.findByRole('button', { name: 'Lưu công thức' });
    await waitFor(() => expect(fake.calls).toContain('GET /api/v1/saved-recipes/status?recipeIds=1'));
    await user.click(save);
    await waitFor(() => expect(fake.status(1).saved).toBe(true));
    expect(screen.getByTestId('saved-line')).toHaveTextContent('Đã lưu');

    await user.click(screen.getByRole('button', { name: 'Lưu vào bộ sưu tập' }));
    expect(await screen.findByRole('dialog')).toBeInTheDocument();
  });

  it('sends a guest to sign-in and saves once when they come back', async () => {
    const guestView = setupSaves(routes, '/recipes/1', { guest: true, extra: [detail()] });
    await userEvent.click(await screen.findByRole('button', { name: 'Lưu công thức' }));
    await waitFor(() => expect(guestView.router.state.location.pathname).toBe('/login'));
    expect(new URLSearchParams(guestView.router.state.location.search).get('redirect')).toBe('/recipes/1?saveRecipe=1');
    guestView.unmount();

    const { fake, router } = setupSaves(routes, '/recipes/1?saveRecipe=1', { extra: [detail()] });
    await waitFor(() => expect(fake.status(1).saved).toBe(true));
    await waitFor(() => expect(router.state.location.search).toBe(''));
    expect(fake.calls.filter((c) => c === 'PUT /api/v1/saved-recipes/1')).toHaveLength(1);
  });

  it('offers no save on a draft', async () => {
    setupSaves(routes, '/recipes/1', { extra: [detail('DRAFT')] });
    expect(await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' })).toBeInTheDocument();
    expect(screen.queryByTestId('recipe-save-control')).toBeNull();
  });

});

describe('RecipeDetailPage 090 nutrition and allergens (T088, W-NU02)', () => {
  it('shows allergens from the catalogue, the AI estimate per serving and the AI diet labels apart', async () => {
    server.use(
      http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())),
      ...nutritionHandlers(
        {
          state: 'AVAILABLE',
          lowConfidence: false,
          servings: 3,
          kcal: 320,
          proteinG: 28,
          carbsG: 18,
          fatG: 14,
          dietLabels: ['GLUTEN_FREE'],
          excluded: { toTaste: [], optional: [] },
        },
        [{ code: 'FISH', name: 'Cá', inMyProfile: true }],
      ),
    );
    renderPage();

    const allergens = await screen.findByRole('region', { name: 'Chất gây dị ứng' });
    expect(await within(allergens).findByText('Cá')).toBeInTheDocument();
    const nutrition = screen.getByRole('region', { name: 'Dinh dưỡng' });
    expect(await within(nutrition).findByText(/320/)).toBeInTheDocument();
    expect(within(nutrition).getByText('Số liệu dinh dưỡng do AI ước tính, chỉ mang tính tham khảo')).toBeInTheDocument();
    expect(await screen.findByText('Không gluten')).toBeInTheDocument();
    // FR-017: the allergen warning never sits inside the AI block.
    expect(nutrition.contains(allergens)).toBe(false);
    expect(allergens.closest('[data-block-owner="090"]')).not.toBeNull();
  });

  it('says "Chưa có số liệu dinh dưỡng" while there is no estimate, and never blocks the recipe', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
    renderPage();

    expect(await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' })).toBeInTheDocument();
    expect(await screen.findByText('Chưa có số liệu dinh dưỡng')).toBeInTheDocument();
  });

  it('shows no nutrition or allergen block on a draft, which has no estimate', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ status: 'DRAFT', isOwner: true }))));
    renderPage();

    await screen.findByRole('heading', { level: 1 });
    expect(screen.queryByRole('region', { name: 'Dinh dưỡng' })).not.toBeInTheDocument();
    expect(screen.queryByRole('region', { name: 'Chất gây dị ứng' })).not.toBeInTheDocument();
  });
});

describe('RecipeDetailPage warns about the allergens of the reader (090 FR-018)', () => {
  const PEANUT = { code: 'PEANUT', name: 'Đậu phộng', inMyProfile: true };
  const session = (id: number | null) =>
    (id === null ? guest : { ...guest, status: 'authenticated', account: { id } }) as AuthContextValue;

  function open(accountId: number | null) {
    server.use(http.get(DETAIL_URL, ({ params }) => HttpResponse.json(makeRecipe({ id: Number(params.id) }))));
    const router = createMemoryRouter(
      [{ path: '/recipes/:id', element: <RecipeDetailPage /> }, { path: '/', element: <p>Trang chủ</p> }],
      { initialEntries: ['/', '/recipes/101'], initialIndex: 1 },
    );
    const ui = (id: number | null) => (
      <AuthContext.Provider value={session(id)}><RouterProvider router={router} /></AuthContext.Provider>
    );
    const view = render(ui(accountId));
    return { router, signInAs: (id: number | null) => view.rerender(ui(id)) };
  }

  it('opens a dialog that names them, once per opening of the recipe', async () => {
    server.use(...nutritionHandlers(undefined, [PEANUT, { code: 'FISH', name: 'Cá', inMyProfile: false }]));
    const { router } = open(1);
    const user = userEvent.setup();

    const dialog = await screen.findByRole('alertdialog', { name: 'Món này có chất bạn dị ứng' });
    expect(dialog).toHaveTextContent('Đậu phộng');
    expect(dialog).not.toHaveTextContent('Cá');
    expect(dialog).toContainElement(document.activeElement as HTMLElement);
    await user.keyboard('{Escape}');
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();

    expect(screen.getByText('Có trong hồ sơ dị ứng của bạn')).toBeVisible();
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();

    await act(() => router.navigate('/recipes/102'));
    await user.click(await screen.findByRole('button', { name: 'Vẫn xem món này' }));
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();
    await act(() => router.navigate('/recipes/101'));
    await user.click(await screen.findByRole('button', { name: 'Quay lại' }));
    expect(router.state.location.pathname).toBe('/recipes/102');
  });

  it('closes for a guest and never keeps the answer of another account', async () => {
    let mine = true;
    server.use(
      http.get('/api/v1/recipes/:id/allergens', () =>
        HttpResponse.json({ recipeId: 101, allergens: [{ ...PEANUT, inMyProfile: mine }] })),
    );
    const { signInAs } = open(1);
    await screen.findByRole('alertdialog');

    mine = false;
    signInAs(null);
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();
    expect(screen.queryByText('Đậu phộng')).not.toBeInTheDocument();
    signInAs(2);
    await new Promise((resolve) => setTimeout(resolve, 50));
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();
  });

  it.each([['a guest', null], ['a signed-in reader without that allergy', 1]])('shows %s nothing about allergens', async (_who, id) => {
    let answered = 0;
    server.use(
      http.get('/api/v1/recipes/:id/allergens', () => {
        answered += 1;
        return HttpResponse.json({ recipeId: 101, allergens: [{ ...PEANUT, inMyProfile: false }] });
      }),
    );
    open(id);
    await screen.findByRole('heading', { name: 'Nguyên liệu' });
    await waitFor(() => expect(answered).toBeGreaterThan(0));
    await new Promise((resolve) => setTimeout(resolve, 50));

    expect(screen.queryByText(/dị ứng/)).not.toBeInTheDocument();
    expect(screen.queryByText('Đậu phộng')).not.toBeInTheDocument();
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();
  });

  it.each([
    ['the request fails', () => HttpResponse.error()],
    // the backend leaves the mark out when it cannot read the profile
    ['the profile could not be read', () => HttpResponse.json({ recipeId: 101, allergens: [{ code: 'PEANUT', name: 'Đậu phộng' }] })],
  ])('tells a signed-in reader that the allergens could not be checked when %s', async (_case, answer) => {
    server.use(http.get('/api/v1/recipes/:id/allergens', answer));
    open(1);

    expect(await screen.findByText(/Không kiểm tra được chất gây dị ứng/)).toBeVisible();
    expect(screen.queryByRole('alertdialog')).not.toBeInTheDocument();
  });
});

it.each([['hero', 0], ['bar', 1]])('requests audio and fullscreen during the launch click in the %s and still enters if refused', async (_where, index) => {
  server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
  const audio = vi.spyOn(getAudioSynth(), 'unlock').mockResolvedValue(false);
  const fullscreen = vi.spyOn(fullscreenAdapter, 'request').mockResolvedValue(false);
  const router = createMemoryRouter([
    { path: '/recipes/:id', element: <RecipeDetailPage /> },
    { path: '/cooking/:id', element: <p>Cooking</p> },
  ], { initialEntries: ['/recipes/101'] });
  render(<AuthContext.Provider value={guest}><RouterProvider router={router} /></AuthContext.Provider>);
  await userEvent.click((await screen.findAllByRole('link', { name: 'Bắt đầu nấu' }))[index]);
  expect(audio).toHaveBeenCalledOnce();
  expect(fullscreen).toHaveBeenCalledOnce();
  expect(router.state.location.pathname).toBe('/cooking/101');
  vi.restoreAllMocks();
});

it('consumes completion state once and shows a banner without asking a guest to review', async () => {
  server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe())));
  const router = createMemoryRouter([{ path: '/recipes/:id', element: <RecipeDetailPage /> }], {
    initialEntries: [{ pathname: '/recipes/101', state: { cookedRecipeId: '101' } }],
  });
  render(<AuthContext.Provider value={guest}><RouterProvider router={router} /></AuthContext.Provider>);
  expect(await screen.findByText('Chúc mừng bạn đã hoàn thành món ăn!')).toBeInTheDocument();
  expect(router.state.location.state?.cookedRecipeId).toBeUndefined();
  expect(screen.queryByText('Để sau')).not.toBeInTheDocument();
});

it('does not repeat the completion banner after moving to another recipe and back', async () => {
  server.use(http.get(DETAIL_URL, ({ params }) => HttpResponse.json(makeRecipe({ id: Number(params.id) }))));
  const router = createMemoryRouter([{ path: '/recipes/:id', element: <RecipeDetailPage /> }], {
    initialEntries: [{ pathname: '/recipes/101', state: { cookedRecipeId: '101' } }],
  });
  render(<AuthContext.Provider value={guest}><RouterProvider router={router} /></AuthContext.Provider>);
  expect(await screen.findByText('Chúc mừng bạn đã hoàn thành món ăn!')).toBeInTheDocument();
  await act(() => router.navigate('/recipes/102'));
  await waitFor(() => expect(screen.queryByText('Chúc mừng bạn đã hoàn thành món ăn!')).not.toBeInTheDocument());
  await act(() => router.navigate('/recipes/101'));
  await screen.findAllByRole('link', { name: 'Bắt đầu nấu' });
  expect(screen.queryByText('Chúc mừng bạn đã hoàn thành món ăn!')).not.toBeInTheDocument();
});

describe('RecipeDetailPage recipe reporting (070 FR-015)', () => {
  beforeEach(() => {
    server.use(
      http.get('/api/v1/saved-recipes/status', () =>
        HttpResponse.json([{ recipeId: 101, saved: false, collectionIds: [] }]),
      ),
    );
  });

  const memberSession: AuthContextValue = {
    status: 'authenticated',
    account: { id: 77, displayName: 'Thành viên A', email: 'member@example.com', role: 'MEMBER', emailVerified: true },
    restriction: null,
    updateAccount: () => {},
    signIn: () => {},
    signOut: async () => true,
    addSignOutGuard: () => () => {},
  };

  function renderWithAuthValue(authValue: AuthContextValue, path = '/recipes/101') {
    return render(
      <AuthContext.Provider value={authValue}>
        <MemoryRouter initialEntries={[path]} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
          <Routes>
            <Route path="/recipes/:id" element={<RecipeDetailPage />} />
          </Routes>
        </MemoryRouter>
      </AuthContext.Provider>,
    );
  }

  it('shows "Báo cáo công thức" to guests on PUBLISHED recipes and opens SignInPrompt on click', async () => {
    server.use(http.get(DETAIL_URL, () => HttpResponse.json(makeRecipe({ status: 'PUBLISHED', isOwner: false }))));
    renderWithAuthValue(guest);

    const reportBtn = await screen.findByRole('button', { name: 'Báo cáo công thức' });
    await userEvent.click(reportBtn);

    const dialog = await screen.findByRole('dialog', { name: 'Mời đăng nhập' });
    expect(within(dialog).getByRole('heading', { name: 'Báo cáo nội dung này?' })).toBeInTheDocument();
    expect(within(dialog).getByRole('button', { name: 'Đăng nhập' })).toBeInTheDocument();
  });

  it('hides "Báo cáo công thức" for the recipe owner or unpublished recipes', async () => {
    server.use(
      http.get(DETAIL_URL, ({ params }) =>
        HttpResponse.json(
          params.id === '101'
            ? makeRecipe({ id: 101, status: 'PUBLISHED', isOwner: true })
            : makeRecipe({ id: 102, status: 'DRAFT', isOwner: false }),
        ),
      ),
    );

    const view = renderWithAuthValue(memberSession, '/recipes/101');
    await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' });
    expect(screen.queryByRole('button', { name: 'Báo cáo công thức' })).toBeNull();
    view.unmount();

    renderWithAuthValue(memberSession, '/recipes/102');
    await screen.findByRole('heading', { level: 1, name: 'Gà kho gừng' });
    expect(screen.queryByRole('button', { name: 'Báo cáo công thức' })).toBeNull();
  });

  it('submits POST /api/v1/recipes/:id/reports for a member, shows confirmation banner, and keeps dialog open on 409', async () => {
    let attempts = 0;
    const payloads: unknown[] = [];
    server.use(
      http.get(DETAIL_URL, () =>
        HttpResponse.json(makeRecipe({ status: 'PUBLISHED', isOwner: false, source: null, author: { id: 5, displayName: 'Đầu bếp Lan' } })),
      ),
      http.post('/api/v1/recipes/:id/reports', async ({ request }) => {
        attempts += 1;
        payloads.push(await request.json());
        if (attempts === 1) {
          return HttpResponse.json(
            { type: 'https://wikicook.com/errors/report-already-exists', title: 'Conflict', status: 409, detail: 'Duplicate' },
            { status: 409 },
          );
        }
        return HttpResponse.json(
          { reportId: 99, targetType: 'RECIPE', targetId: 101, status: 'OPEN', createdAt: '2027-01-02T14:00:00Z' },
          { status: 201 },
        );
      }),
    );

    renderWithAuthValue(memberSession);

    await userEvent.click(await screen.findByRole('button', { name: 'Báo cáo công thức' }));
    const dialog = await screen.findByRole('dialog', { name: 'Báo cáo công thức' });
    expect(within(dialog).getByText('Công thức “Gà kho gừng” · Đầu bếp Lan')).toBeInTheDocument();

    await userEvent.click(within(dialog).getByRole('radio', { name: 'Vi phạm bản quyền' }));
    await userEvent.type(within(dialog).getByRole('textbox', { name: 'Mô tả thêm' }), 'Sao chép công thức');
    await userEvent.click(within(dialog).getByRole('button', { name: 'Gửi báo cáo' }));

    // First attempt -> 409 keeps dialog open with duplicate error
    expect(await within(dialog).findByRole('alert')).toHaveTextContent(
      'Bạn đã báo cáo nội dung này rồi. Chúng tôi đang xem xét.',
    );
    expect(screen.getByRole('dialog', { name: 'Báo cáo công thức' })).toBeInTheDocument();

    // Second attempt -> 201 closes dialog and renders status banner
    await userEvent.click(within(dialog).getByRole('button', { name: 'Gửi báo cáo' }));
    await waitFor(() => expect(screen.queryByRole('dialog')).toBeNull());
    expect(screen.getByRole('status')).toHaveTextContent(/Cảm ơn bạn đã báo cáo/i);
    expect(payloads).toEqual([
      { reason: 'COPYRIGHT', details: 'Sao chép công thức' },
      { reason: 'COPYRIGHT', details: 'Sao chép công thức' },
    ]);
  });
});
