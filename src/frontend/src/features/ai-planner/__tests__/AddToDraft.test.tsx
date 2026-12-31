import { act, cleanup, render, renderHook, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { server } from '@/test/server';
import { item, week, WEEK } from '@/features/meal-planner/__tests__/fixtures';
import { registerAiPlannerDraft, registerAiPlannerEntry } from '@/features/meal-planner/lib/aiPlannerEntry';
import { MealPlannerPage } from '@/features/meal-planner/pages/MealPlannerPage';
import type { PickerResult } from '@/features/meal-planner/types';
import { clearAllAiDrafts, toConfirmRequest, useAiDraft } from '../hooks/useAiDraft';
import { registerAiPlanner } from '../register';
import type { ConfirmRequest } from '../types';
import { draftResponse, options } from './fixtures';

vi.mock('@/features/meal-planner/lib/week', async (importOriginal) => {
  const actual = await importOriginal<typeof import('@/features/meal-planner/lib/week')>();
  return { ...actual, currentWeekStart: () => '2026-10-19' };
});

const picked = (recipeId = 42, title = 'Canh chua cá lóc'): PickerResult => ({
  recipeId,
  title,
  coverImageUrl: null,
  totalTimeMinutes: 40,
  cuisineName: 'Việt Nam',
  mealSuited: true,
  conflicts: [],
});

afterEach(() => {
  cleanup(); // unmount the page before taking its hooks away
  registerAiPlannerEntry(null);
  registerAiPlannerDraft(null);
  clearAllAiDrafts();
});

describe('"Thêm món" while a draft is open (US2-1, US2-2)', () => {
  let confirmed: ConfirmRequest[] = [];
  let savedAtOnce: string[] = [];

  async function renderWithDraft(saved = week()) {
    confirmed = [];
    savedAtOnce = [];
    server.use(
      http.get(`/api/v1/meal-plans/${WEEK}`, () => HttpResponse.json(saved)),
      http.get(`/api/v1/ai-planner/weeks/${WEEK}/options`, () => HttpResponse.json(options({ weekStart: WEEK }))),
      http.post(`/api/v1/ai-planner/weeks/${WEEK}/generations`, () => HttpResponse.json(draftResponse({ weekStart: WEEK }))),
      http.get('/api/v1/meal-plans/picker/recipes', () => HttpResponse.json({ content: [picked()], page: 0, size: 20, hasNext: false })),
      http.post(`/api/v1/meal-plans/${WEEK}/meals/:day/:meal/items`, ({ params }) => {
        savedAtOnce.push(`${String(params.day)}/${String(params.meal)}`);
        return HttpResponse.json(
          { day: params.day, meal: params.meal, item: { ...item({ id: 9, recipeId: 42, recipeName: 'Canh chua cá lóc' }), position: 1 } },
          { status: 201 },
        );
      }),
      http.post(`/api/v1/ai-planner/weeks/${WEEK}/confirm`, async ({ request }) => {
        confirmed.push((await request.json()) as ConfirmRequest);
        return HttpResponse.json({ saved: 3, skippedOccupied: 0, skippedUnavailable: 0 });
      }),
    );
    registerAiPlanner();
    const router = createMemoryRouter(
      [
        { path: '/meal-planner', element: <MealPlannerPage /> },
        { path: '/shopping-list/import', element: <p>Nhập danh sách</p> },
      ],
      { initialEntries: [`/meal-planner?week=${WEEK}`] },
    );
    render(<RouterProvider router={router} />);
    await userEvent.click(await screen.findByRole('button', { name: 'Tạo bằng AI' }));
    const dialog = await screen.findByRole('dialog', { name: 'Tạo thực đơn bằng AI' });
    await userEvent.click(within(dialog).getByRole('button', { name: 'Tạo thực đơn' }));
    await screen.findByText('Bản nháp AI · chưa lưu');
  }

  async function add(label: string) {
    await userEvent.click(screen.getByRole('button', { name: label }));
    const picker = await screen.findByRole('dialog', { name: /Chọn món · / });
    await userEvent.click(await within(picker).findByRole('button', { name: 'Chọn' }));
  }

  it('keeps the dish in the draft and saves it with the AI dish of the same meal', async () => {
    await renderWithDraft();

    await add('Thêm món: Thứ Hai, bữa sáng');

    expect(await screen.findByText('Canh chua cá lóc')).toBeInTheDocument();
    expect(screen.getByText('Xôi gấc')).toBeInTheDocument();
    expect(savedAtOnce).toEqual([]);

    await userEvent.click(screen.getByRole('button', { name: 'Lưu thực đơn' }));
    await waitFor(() => expect(confirmed).toHaveLength(1));
    expect(confirmed[0].items.filter((i) => i.day === 'MONDAY' && i.meal === 'BREAKFAST')).toEqual([
      expect.objectContaining({ recipeId: 7, source: 'AI' }),
      expect.objectContaining({ recipeId: 42, source: 'MANUAL' }),
    ]);
  });

  it('still saves at once in a meal that already has a saved dish, which confirming would skip', async () => {
    await renderWithDraft(week({ 'MONDAY/DINNER': item() }));

    await add('Thêm món: Thứ Hai, bữa tối');

    await waitFor(() => expect(savedAtOnce).toEqual(['MONDAY/DINNER']));
  });

  it('"Bỏ nháp" drops the added dish too (US2-3)', async () => {
    await renderWithDraft();
    await add('Thêm món: Thứ Hai, bữa sáng');

    await userEvent.click(screen.getByRole('button', { name: 'Bỏ nháp' }));

    expect(screen.queryByText('Canh chua cá lóc')).not.toBeInTheDocument();
    expect(savedAtOnce).toEqual([]);
  });
});

describe('useAiDraft with several dishes in a meal', () => {
  const at = (day: 'MONDAY' | 'TUESDAY', meal: 'BREAKFAST' | 'LUNCH' | 'DINNER') => ({ day, meal });

  function setup() {
    const hook = renderHook(() => useAiDraft(WEEK));
    act(() => hook.result.current.setDraft(draftResponse()));
    act(() => hook.result.current.add(at('MONDAY', 'BREAKFAST'), picked(50, 'Một')));
    act(() => hook.result.current.add(at('MONDAY', 'BREAKFAST'), picked(51, 'Hai')));
    return hook.result;
  }
  const ids = (result: ReturnType<typeof setup>, day: string, meal: string) =>
    toConfirmRequest(result.current.draft!).items.filter((i) => i.day === day && i.meal === meal).map((i) => i.recipeId);
  const keyOf = (result: ReturnType<typeof setup>, recipeId: number) => result.current.draftItems.find((i) => i.recipeId === recipeId)!.key;

  it('gives every dish its own key, and changes only the dish asked for', () => {
    const result = setup();
    expect(new Set(result.current.draftItems.map((i) => i.key)).size).toBe(result.current.draftItems.length);

    act(() => result.current.place(keyOf(result, 50), picked(60, 'Ba')));
    expect(ids(result, 'MONDAY', 'BREAKFAST')).toEqual([7, 60, 51]);

    act(() => result.current.change({ type: 'remove', key: keyOf(result, 7) }));
    expect(ids(result, 'MONDAY', 'BREAKFAST')).toEqual([60, 51]);
  });

  it('moves an added dish alone, to the end of the other meal', () => {
    const result = setup();
    act(() => result.current.change({ type: 'move', key: keyOf(result, 50), to: at('TUESDAY', 'DINNER') }));

    expect(ids(result, 'MONDAY', 'BREAKFAST')).toEqual([7, 51]);
    expect(ids(result, 'TUESDAY', 'DINNER')).toEqual([8, 50]);
  });

  it('adding to a "Chọn món" meal fills it', () => {
    const result = setup();
    act(() => result.current.add(at('MONDAY', 'LUNCH'), picked(70, 'Bốn')));

    expect(ids(result, 'MONDAY', 'LUNCH')).toEqual([70]);
    expect(result.current.draft?.chooseSlots).toEqual([]);
  });

  it('takes no more than 4 dishes in a meal', () => {
    const result = setup();
    act(() => result.current.add(at('MONDAY', 'BREAKFAST'), picked(52, 'Ba')));
    act(() => result.current.add(at('MONDAY', 'BREAKFAST'), picked(53, 'Bốn')));

    expect(ids(result, 'MONDAY', 'BREAKFAST')).toEqual([7, 50, 51, 52]);
  });
});
