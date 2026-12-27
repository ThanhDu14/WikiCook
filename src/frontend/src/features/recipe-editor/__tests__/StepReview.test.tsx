import { render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { AuthContext, type AuthContextValue } from '@/features/auth/authContext';
import { RecipeDetailPage } from '@/features/recipe-detail/pages/RecipeDetailPage';
import type { RecipeDetail } from '@/features/recipe-detail/types';
import { emptyList } from '@/features/reviews/__tests__/fixtures';
import { listHandler } from '@/features/reviews/__tests__/handlers';
import { server } from '@/test/server';
import { RecipeReview } from '../RecipeReview';
import type { DraftInput, EditorOptions, Issue } from '../model';

const options: EditorOptions = {
  cuisines: [{ id: 1, slug: 'viet-nam', name: 'Việt Nam' }],
  categories: [{ id: 2, slug: 'canh', name: 'Món canh' }],
  methods: [{ id: 3, slug: 'luoc', name: 'Luộc' }],
  tags: [{ id: 4, slug: 'nhanh', name: 'Món nhanh' }],
  equipment: [{ id: 5, slug: 'noi', name: 'Nồi' }],
  units: [
    { id: 1, code: 'g', name: 'g', requiresQuantity: true },
    { id: 2, code: 'to_taste', name: 'vừa đủ', requiresQuantity: false },
  ],
};

function draft(): DraftInput {
  return {
    version: 1, lastWizardStep: 6,
    general: { title: 'Canh rau', description: 'Canh nóng.', difficulty: 'EASY', servings: 2,
      prepTimeMinutes: 5, cookTimeMinutes: 15, cuisineId: 1, categoryId: 2, methodIds: [3], tagIds: [4] },
    ingredients: [
      { clientKey: 'a', ingredientId: 11, ingredientName: 'Rau', quantityText: '1/2', unitId: 1, groupName: 'Nước dùng', note: 'Thái nhỏ' },
      { clientKey: 'b', proposedName: 'Lá vườn', unitId: 2, groupName: 'Trang trí', optional: true },
      { clientKey: 'c', ingredientId: 11, ingredientName: 'Rau', quantityText: '0,5', unitId: 1, groupName: 'Nước dùng' },
    ],
    equipmentIds: [5],
    steps: [{ clientKey: 's1', content: 'Đun nước.\nCho rau vào.', timerSeconds: 900 },
      { clientKey: 's2', content: '<img src=x onerror=alert(1)>', timerSeconds: null }],
    video: { url: 'https://youtu.be/dQw4w9WgXcQ' },
  };
}

function reader(video = draft().video): RecipeDetail {
  return {
    id: 101, status: 'PUBLISHED', title: 'Canh rau', description: 'Canh nóng.', coverImageUrl: null,
    cuisine: options.cuisines[0], category: options.categories[0], methods: options.methods, tags: options.tags,
    equipment: options.equipment, difficulty: 'EASY', servings: 2, prepTimeMinutes: 5, cookTimeMinutes: 15,
    totalTimeMinutes: 20, ratingAvg: null, reviewCount: 0, author: { id: 1, displayName: 'Hưng' },
    source: null, publishedAt: null, isOwner: false,
    ingredientGroups: [
      { name: 'Nước dùng', items: [
        { ingredientId: 11, name: 'Rau', quantity: 0.5, unit: { code: 'g', name: 'g' }, amountText: '1/2', note: 'Thái nhỏ', optional: false },
        { ingredientId: 11, name: 'Rau', quantity: 0.5, unit: { code: 'g', name: 'g' }, amountText: '0,5', note: null, optional: false },
      ] },
      { name: 'Trang trí', items: [
        { ingredientId: 12, name: 'Lá vườn', quantity: null, unit: { code: 'to_taste', name: 'vừa đủ' }, amountText: null, note: null, optional: true },
      ] },
    ],
    steps: draft().steps.map((step, index) => ({ position: index + 1, title: null, content: step.content ?? null,
      timerSeconds: step.timerSeconds ?? null, imageUrls: [] })),
    video: video ? { ...video, platform: video.url.includes('tiktok') ? 'TIKTOK' : 'YOUTUBE' } : null,
  };
}

const guest: AuthContextValue = {
  status: 'guest', account: null, restriction: null, updateAccount: () => {}, signIn: () => {},
  signOut: async () => true, addSignOutGuard: () => () => {},
};

function renderReader(recipe = reader()) {
  server.use(http.get('/api/v1/recipes/101', () => HttpResponse.json(recipe)), listHandler(emptyList()));
  return render(<AuthContext.Provider value={guest}>
    <MemoryRouter initialEntries={['/recipes/101']} future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <Routes><Route path="/recipes/:id" element={<RecipeDetailPage />} /></Routes>
    </MemoryRouter>
  </AuthContext.Provider>);
}

describe('T027 review and reader content', () => {
  it('shows metadata, cover and grouped reader amounts without mutating the editable document', async () => {
    const document = draft();
    const before = JSON.stringify(document);
    const view = render(<RecipeReview draft={document} options={options} cover="blob:local-cover" />);
    expect(screen.getByRole('img', { name: 'Ảnh bìa công thức' })).toHaveAttribute('src', 'blob:local-cover');
    for (const label of ['Việt Nam', 'Món canh', 'Dễ', 'Luộc', 'Món nhanh', 'Nồi']) expect(screen.getByText(label)).toBeInTheDocument();
    const groups = () => ['Nước dùng', 'Trang trí'].map(name => {
      const list = screen.getByRole('list', { name });
      return within(list).getAllByRole('listitem').map(item => item.textContent);
    });
    const previewGroups = groups();
    expect(previewGroups[0]).toEqual(['Rau Thái nhỏ 0,5 g', 'Rau 0,5 g']);
    expect(previewGroups[1]).toEqual(['Lá vườn (tùy chọn) vừa đủ']);
    expect(screen.queryByRole('checkbox')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Thêm vào danh sách đi chợ' })).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Thêm khẩu phần' })).not.toBeInTheDocument();
    expect(JSON.stringify(document)).toBe(before);
    view.unmount();
    renderReader();
    await screen.findByRole('heading', { name: 'Canh rau', level: 1 });
    await userEvent.click(screen.getByRole('button', { name: /Xem nguyên liệu/ }));
    expect(groups()).toEqual(previewGroups);
    expect(screen.getByRole('button', { name: 'Thêm vào danh sách đi chợ' })).toBeInTheDocument();
  });

  it('uses the reader step order, timer chips and plain text rendering', async () => {
    const view = render(<RecipeReview draft={draft()} options={options} />);
    expect(screen.getByText('15 phút')).toBeInTheDocument();
    const steps = screen.getByText('<img src=x onerror=alert(1)>').closest('ol')!;
    const preview = steps.innerHTML;
    expect(within(steps).getAllByRole('listitem')).toHaveLength(2);
    expect(document.querySelector('img[src="x"]')).toBeNull();
    view.unmount();
    renderReader();
    await screen.findByRole('heading', { name: 'Canh rau', level: 1 });
    expect(screen.getByText('<img src=x onerror=alert(1)>').closest('ol')!.innerHTML).toBe(preview);
  });

  it.each([
    ['https://youtu.be/dQw4w9WgXcQ', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ'],
    ['https://www.tiktok.com/@wikicook/video/1234567', 'https://www.tiktok.com/embed/v2/1234567'],
  ])('uses the same protected video player in preview and reader for %s', async (url, src) => {
    const user = userEvent.setup();
    const document = { ...draft(), video: { url } };
    const view = render(<RecipeReview draft={document} options={options} />);
    expect(screen.queryByTitle('Xem trước video công thức')).not.toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Xem trước video' }));
    const frame = screen.getByTitle('Xem trước video công thức');
    const sandbox = frame.getAttribute('sandbox');
    expect(frame).toHaveAttribute('src', src);
    view.unmount();
    renderReader(reader({ url }));
    const published = await screen.findByTitle('Video: Canh rau');
    expect(published).toHaveAttribute('src', src);
    expect(published).toHaveAttribute('sandbox', sandbox);
    expect(published).toHaveAttribute('referrerpolicy', 'strict-origin-when-cross-origin');
  });

  it.each(['https://youtube.com.evil.test/watch?v=dQw4w9WgXcQ', 'javascript:alert(1)', 'http://youtu.be/dQw4w9WgXcQ'])(
    'omits an invalid video in both views: %s', async url => {
      const view = render(<RecipeReview draft={{ ...draft(), video: { url } }} options={options} />);
      expect(screen.queryByRole('button', { name: 'Xem trước video' })).not.toBeInTheDocument();
      view.unmount();
      renderReader(reader({ url }));
      await screen.findByRole('heading', { name: 'Canh rau', level: 1 });
      expect(screen.queryByTitle('Video: Canh rau')).not.toBeInTheDocument();
    },
  );

  it('links every issue to its original step, including a duplicate ingredient warning', async () => {
    const issues: Issue[] = [
      { step: 1, field: 'general.title', code: 'REQUIRED' },
      { step: 2, field: 'ingredients[1]', code: 'DUPLICATE_INGREDIENT' },
      { step: 4, field: 'steps[0].content', code: 'REQUIRED' },
      { step: 5, field: 'video.url', code: 'INVALID_VIDEO_URL' },
    ];
    const jump = vi.fn();
    const user = userEvent.setup();
    render(<RecipeReview draft={draft()} options={options} issues={issues} jump={jump} />);
    const links = within(screen.getByRole('region', { name: 'Thông tin cần kiểm tra' })).getAllByRole('button');
    expect(links).toHaveLength(issues.length);
    for (const [index, link] of links.entries()) {
      await user.click(link);
      expect(jump).toHaveBeenNthCalledWith(index + 1, issues[index]);
    }
  });

  it('keeps invalid amounts visible, ignores amounts for qualitative units and handles an incomplete draft', () => {
    const document = draft();
    document.ingredients = [
      { clientKey: 'invalid', ingredientName: 'Rau', quantityText: '1/0', unitId: 1 },
      { clientKey: 'taste', proposedName: 'Lá vườn', quantityText: '999', unitId: 2 },
    ];
    const view = render(<RecipeReview draft={document} options={options} />);
    expect(screen.getByText('Rau').closest('li')).toHaveTextContent(/^Rau 1\/0 g$/);
    expect(screen.getByText('Lá vườn').closest('li')).toHaveTextContent(/^Lá vườn vừa đủ$/);
    expect(screen.queryByText(/999/)).not.toBeInTheDocument();
    view.rerender(<RecipeReview draft={{ ...document, general: {}, ingredients: [], steps: [], video: null }} options={options} />);
    expect(screen.getByRole('heading', { name: 'Công thức chưa đặt tên' })).toBeInTheDocument();
    expect(screen.queryByRole('img')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Xem trước video' })).not.toBeInTheDocument();
  });

  it('updates the reader step order and timers after a backward edit', () => {
    const document = draft();
    const view = render(<RecipeReview draft={document} options={options} />);
    view.rerender(<RecipeReview draft={{ ...document, steps: [document.steps[1], { ...document.steps[0], timerSeconds: 165 }] }} options={options} />);
    const list = screen.getByText('<img src=x onerror=alert(1)>').closest('ol')!;
    const rows = within(list).getAllByRole('listitem');
    expect(rows[0]).toHaveTextContent('1<img src=x onerror=alert(1)>');
    expect(rows[1]).toHaveTextContent('2Đun nước.Cho rau vào.2 phút 45 giây');
    expect(screen.queryByText('15 phút')).not.toBeInTheDocument();
  });

  it('requires activation again after changing the preview video', async () => {
    const user = userEvent.setup();
    const document = draft();
    const view = render(<RecipeReview draft={document} options={options} />);
    await user.click(screen.getByRole('button', { name: 'Xem trước video' }));
    expect(screen.getByTitle('Xem trước video công thức')).toBeInTheDocument();
    view.rerender(<RecipeReview draft={{ ...document, video: { url: 'https://www.tiktok.com/@wikicook/video/1234567' } }} options={options} />);
    expect(screen.queryByTitle('Xem trước video công thức')).not.toBeInTheDocument();
    await user.click(screen.getByRole('button', { name: 'Xem trước video' }));
    expect(screen.getByTitle('Xem trước video công thức')).toHaveAttribute('src', 'https://www.tiktok.com/embed/v2/1234567');
  });

  it.each([
    ['1/2', '0,5 g'], ['0,5', '0,5 g'], ['1 1/2', '1,5 g'], ['1000', '1 kg'],
  ])('previews %s using the same base-serving quantity format as the reader', (quantityText, expected) => {
    const document = draft();
    document.ingredients = [{ clientKey: 'amount', ingredientName: 'Rau', quantityText, unitId: 1 }];
    render(<RecipeReview draft={document} options={options} />);
    expect(screen.getByText(expected)).toBeInTheDocument();
    expect(document.ingredients[0].quantityText).toBe(quantityText);
  });
});
