import { cleanup, render, screen, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { server } from '@/test/server';
import { item, week, WEEK } from '@/features/meal-planner/__tests__/fixtures';
import { registerAiPlannerDraft, registerAiPlannerEntry } from '@/features/meal-planner/lib/aiPlannerEntry';
import { MealPlannerPage } from '@/features/meal-planner/pages/MealPlannerPage';
import { SwapPopover } from '../components/SwapPopover';
import { clearAllAiDrafts } from '../hooks/useAiDraft';
import { registerAiPlanner } from '../register';
import type { AlternativeOption, DraftResponse } from '../types';
import { draftResponse, options } from './fixtures';

const option = (recipeId: number, recipeName = `Món ${recipeId}`): AlternativeOption => ({
  recipeId,
  recipeName,
  coverImageUrl: null,
  totalTimeMinutes: 20,
  cuisineName: 'Việt Nam',
  dietType: 'NONE',
});

const FIVE = [option(31, 'Cháo gà'), option(32, 'Bánh mì trứng'), option(33, 'Xôi xéo'), option(34, 'Bún riêu'), option(35, 'Bánh cuốn')];

function renderPopover(props: Partial<Parameters<typeof SwapPopover>[0]> = {}) {
  const onSwap = vi.fn();
  const onFindMore = vi.fn();
  render(
    <SwapPopover title="Đổi món · Sáng Thứ Hai" options={FIVE} taken={[]} onSwap={onSwap} onFindMore={onFindMore} onClose={vi.fn()} {...props} />,
  );
  return { onSwap, onFindMore };
}

const names = () =>
  within(screen.getByRole('dialog'))
    .queryAllByRole('listitem')
    .map((li) => within(li).getByTestId('swap-name').textContent);

describe('SwapPopover (T086a, US7-10, US7-11, FR-039)', () => {
  it('shows the first three not already in the draft, with the short disclaimer', () => {
    renderPopover({ taken: [32] });

    expect(names()).toEqual(['Cháo gà', 'Xôi xéo', 'Bún riêu']);
    expect(screen.getByText('Gợi ý do AI tạo, hãy tự kiểm tra')).toBeInTheDocument();
  });

  it('"Gợi ý khác" shows the next ones; at the end only "Tìm món khác…" is left, which opens the picker', async () => {
    const { onFindMore } = renderPopover();
    expect(names()).toEqual(['Cháo gà', 'Bánh mì trứng', 'Xôi xéo']);

    await userEvent.click(screen.getByRole('button', { name: 'Gợi ý khác' }));
    expect(names()).toEqual(['Bún riêu', 'Bánh cuốn']);

    await userEvent.click(screen.getByRole('button', { name: 'Gợi ý khác' }));
    expect(names()).toEqual([]);
    expect(screen.queryByRole('button', { name: 'Gợi ý khác' })).not.toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: 'Tìm món khác…' }));
    expect(onFindMore).toHaveBeenCalled();
  });

  it('choosing gives the option', async () => {
    const { onSwap } = renderPopover();

    await userEvent.click(within(screen.getAllByRole('listitem')[1]).getByRole('button', { name: 'Chọn' }));

    expect(onSwap).toHaveBeenCalledWith(FIVE[1]);
  });
});

describe('swap on the meal planner page (T086a, SC-010)', () => {
  vi.mock('@/features/meal-planner/lib/week', async (importOriginal) => {
    const actual = await importOriginal<typeof import('@/features/meal-planner/lib/week')>();
    return { ...actual, currentWeekStart: () => '2026-10-19' };
  });

  let requests: string[];

  afterEach(() => {
    cleanup();
    registerAiPlannerEntry(null);
    registerAiPlannerDraft(null);
    clearAllAiDrafts();
  });

  async function openDraft(draft: DraftResponse) {
    registerAiPlanner();
    server.use(
      http.get(`/api/v1/meal-plans/${WEEK}`, () => HttpResponse.json(week({ 'WEDNESDAY/LUNCH': item() }))),
      http.get(`/api/v1/ai-planner/weeks/${WEEK}/options`, () => HttpResponse.json(options({ weekStart: WEEK }))),
      http.post(`/api/v1/ai-planner/weeks/${WEEK}/generations`, () => HttpResponse.json(draft)),
    );
    const router = createMemoryRouter([{ path: '/meal-planner', element: <MealPlannerPage /> }], { initialEntries: ['/meal-planner'] });
    render(<RouterProvider router={router} />);
    await userEvent.click(await screen.findByRole('button', { name: 'Tạo bằng AI' }));
    await userEvent.click(await screen.findByRole('button', { name: 'Tạo thực đơn' }));
    await screen.findByText(draft.mode === 'AI' ? 'Bản nháp AI · chưa lưu' : 'Tạo tự động, không dùng AI');
    // from here on no request may go out (SC-010): msw fails on any request it does not handle
    requests = [];
    server.events.on('request:start', ({ request }) => requests.push(request.url));
  }

  const withAlternatives = (overrides: Partial<DraftResponse> = {}) =>
    draftResponse({
      weekStart: WEEK,
      items: [
        { day: 'MONDAY', meal: 'BREAKFAST', recipeId: 7, recipeName: 'Xôi gấc', coverImageUrl: null, totalTimeMinutes: 30, servings: 4, source: 'AI', dietType: 'VEGETARIAN' },
        { day: 'TUESDAY', meal: 'DINNER', recipeId: 8, recipeName: 'Đậu hũ sốt cà', coverImageUrl: null, totalTimeMinutes: 25, servings: 4, source: 'AI', dietType: 'VEGAN' },
      ],
      alternatives: [
        { day: 'MONDAY', meal: 'BREAKFAST', options: [option(8, 'Đậu hũ sốt cà'), ...FIVE] },
        { day: 'MONDAY', meal: 'LUNCH', options: [option(51, 'Canh chua cá'), option(52, 'Cơm gà')] },
      ],
      ...overrides,
    });

  it('"Đổi món" of an AI dish opens the alternatives without a request, and choosing keeps the servings and the label', async () => {
    await openDraft(withAlternatives());

    await userEvent.click(screen.getAllByRole('button', { name: 'Tùy chọn: Xôi gấc' })[0]);
    await userEvent.click(screen.getByRole('button', { name: 'Đổi món' }));
    const popover = await screen.findByRole('dialog', { name: /Đổi món/ });
    // the alternative already in the draft (Đậu hũ sốt cà) is left out
    expect(within(popover).queryByText('Đậu hũ sốt cà')).not.toBeInTheDocument();
    await userEvent.click(within(within(popover).getAllByRole('listitem')[0]).getByRole('button', { name: 'Chọn' }));

    expect(screen.queryByRole('dialog', { name: /Đổi món/ })).not.toBeInTheDocument();
    expect(screen.getAllByText('Cháo gà').length).toBeGreaterThan(0);
    expect(screen.queryAllByText('Xôi gấc')).toHaveLength(0);
    expect(requests).toEqual([]);
  });

  it('"Chọn món" of an empty meal opens its alternatives too', async () => {
    await openDraft(withAlternatives());

    await userEvent.click(screen.getAllByRole('button', { name: 'Chọn món: Thứ Hai, bữa trưa' })[0]);

    const popover = await screen.findByRole('dialog', { name: /Đổi món/ });
    expect(within(popover).getByText('Canh chua cá')).toBeInTheDocument();
    expect(requests).toEqual([]);
  });

  it('a meal without alternatives goes straight to the picker', async () => {
    server.use(http.get('/api/v1/meal-plans/picker/recipes', () => HttpResponse.json({ content: [], page: 0, size: 20, hasNext: false })));
    await openDraft(withAlternatives({ alternatives: [] }));
    server.use(http.get(`/api/v1/ai-planner/weeks/${WEEK}/suggestions`, () => HttpResponse.json({ items: [] })));

    await userEvent.click(screen.getAllByRole('button', { name: 'Tùy chọn: Xôi gấc' })[0]);
    await userEvent.click(screen.getByRole('button', { name: 'Đổi món' }));

    expect(await screen.findByRole('dialog', { name: /Chọn món ·/ })).toBeInTheDocument();
    expect(screen.queryByRole('dialog', { name: /^Đổi món/ })).not.toBeInTheDocument();
  });
});
