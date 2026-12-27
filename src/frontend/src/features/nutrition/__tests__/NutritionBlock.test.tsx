import { act, render, screen } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { NutritionBlock } from '../components/NutritionBlock';
import { vi as text } from '../strings.vi';
import type { RecipeNutrition } from '../types';

const RECIPE = 7;

const available: RecipeNutrition = {
  recipeId: RECIPE,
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

const empty = (state: RecipeNutrition['state']): RecipeNutrition => ({
  recipeId: RECIPE,
  state,
  lowConfidence: false,
  servings: 4,
  dietLabels: [],
  excluded: { toTaste: [], optional: [] },
});

/** Serves the given answers in turn (the last one repeats) and counts the calls. */
function serve(...answers: Array<RecipeNutrition | 'error'>) {
  const calls = { count: 0, hosts: new Set<string>() };
  server.use(
    http.get('/api/v1/recipes/:id/nutrition', ({ request }) => {
      calls.hosts.add(new URL(request.url).host);
      const answer = answers[Math.min(calls.count, answers.length - 1)];
      calls.count += 1;
      return answer === 'error' ? HttpResponse.error() : HttpResponse.json(answer);
    }),
  );
  return calls;
}

const disclaimer = () => screen.getByText(text.disclaimer);

describe('NutritionBlock (090 US1, T039)', () => {
  afterEach(() => {
    vi.useRealTimers();
  });

  it('shows the four numbers per serving with units and the servings (US1-1)', async () => {
    serve(available);
    render(<NutritionBlock recipeId={RECIPE} />);

    expect(await screen.findByText('520')).toBeInTheDocument();
    expect(screen.getByText(text.kcal)).toBeInTheDocument();
    expect(screen.getByText('30 g')).toBeInTheDocument();
    expect(screen.getByText('60 g')).toBeInTheDocument();
    expect(screen.getByText('15 g')).toBeInTheDocument();
    expect(screen.getByText(text.protein)).toBeInTheDocument();
    expect(screen.getByText(text.carbs)).toBeInTheDocument();
    expect(screen.getByText(text.fat)).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: text.perServing })).toBeInTheDocument();
    expect(screen.getByText(text.servings(4))).toBeInTheDocument();
    expect(disclaimer()).toBeVisible();
  });

  it.each(['AVAILABLE', 'CALCULATING', 'NO_DATA'] as const)(
    'shows the disclaimer without expanding anything in state %s (US1-2, FR-016)',
    async (state) => {
      serve(state === 'AVAILABLE' ? available : empty(state));
      render(<NutritionBlock recipeId={RECIPE} />);

      expect(disclaimer()).toBeVisible();
      await screen.findByText(state === 'AVAILABLE' ? '520' : state === 'CALCULATING' ? /Đang tính/ : text.noData);
      expect(disclaimer()).toBeVisible();
    },
  );

  it('says "no data" without numbers or errors when there is no estimate (US1-4)', async () => {
    serve(empty('NO_DATA'));
    render(<NutritionBlock recipeId={RECIPE} />);

    expect(await screen.findByText(text.noData)).toBeInTheDocument();
    expect(screen.queryByText(text.kcal)).not.toBeInTheDocument();
    expect(screen.queryByText(/lỗi|error/i)).not.toBeInTheDocument();
  });

  it('marks a low-confidence estimate and names the to-taste ingredients (US1-5)', async () => {
    serve({ ...available, lowConfidence: true, excluded: { toTaste: ['Muối', 'Nước mắm'], optional: [] } });
    render(<NutritionBlock recipeId={RECIPE} />);

    expect(await screen.findByText(text.lowConfidence, { exact: false })).toBeInTheDocument();
    expect(screen.getByText(/Muối, Nước mắm/)).toBeInTheDocument();
  });

  it('says optional ingredients were left out (FR-013)', async () => {
    serve({ ...available, excluded: { toTaste: [], optional: ['Ngò'] } });
    render(<NutritionBlock recipeId={RECIPE} />);

    expect(await screen.findByText(new RegExp(text.optionalExcluded))).toHaveTextContent('Ngò');
  });

  it('announces its state politely to screen readers (NFR-008)', async () => {
    serve(available);
    const { container } = render(<NutritionBlock recipeId={RECIPE} />);

    await screen.findByText('520');
    const live = container.querySelector('[aria-live="polite"]');
    expect(live).not.toBeNull();
    expect(live).toHaveTextContent('520');
  });

  it('takes no servings prop, so changing servings on the page cannot change the numbers (US1-6)', async () => {
    serve(available);
    // @ts-expect-error: NutritionBlock has no servings prop on purpose
    render(<NutritionBlock recipeId={RECIPE} servings={8} />);

    expect(await screen.findByText('520')).toBeInTheDocument();
    expect(screen.getByRole('heading', { name: text.perServing })).toBeInTheDocument();
    expect(screen.getByText(text.servings(4))).toBeInTheDocument();
  });

  describe('while calculating (US1-3)', () => {
    beforeEach(() => {
      vi.useFakeTimers({ shouldAdvanceTime: true });
    });

    it('asks again every 15 s and shows the numbers when they arrive', async () => {
      const calls = serve(empty('CALCULATING'), empty('CALCULATING'), available);
      render(<NutritionBlock recipeId={RECIPE} />);

      expect(await screen.findByText(/Đang tính/)).toBeInTheDocument();
      expect(calls.count).toBe(1);

      await act(() => vi.advanceTimersByTimeAsync(15_000));
      expect(calls.count).toBe(2);
      await act(() => vi.advanceTimersByTimeAsync(15_000));
      expect(calls.count).toBe(3);
      expect(await screen.findByText('520')).toBeInTheDocument();

      await act(() => vi.advanceTimersByTimeAsync(60_000));
      expect(calls.count).toBe(3);
    });

    it('stops asking after 5 minutes', async () => {
      const calls = serve(empty('CALCULATING'));
      render(<NutritionBlock recipeId={RECIPE} />);
      await screen.findByText(/Đang tính/);

      await act(() => vi.advanceTimersByTimeAsync(5 * 60_000));
      const afterFive = calls.count;
      expect(afterFive).toBeLessThanOrEqual(21);
      expect(afterFive).toBeGreaterThan(15);

      await act(() => vi.advanceTimersByTimeAsync(2 * 60_000));
      expect(calls.count).toBe(afterFive);
      expect(screen.getByText(/Đang tính/)).toBeInTheDocument();
    });

    it('stops asking when the page is left', async () => {
      const calls = serve(empty('CALCULATING'));
      const { unmount } = render(<NutritionBlock recipeId={RECIPE} />);
      await screen.findByText(/Đang tính/);

      unmount();
      await act(() => vi.advanceTimersByTimeAsync(60_000));
      expect(calls.count).toBe(1);
    });

    it('keeps what it showed when a later request fails, without a technical error', async () => {
      const calls = serve(empty('CALCULATING'), 'error', available);
      render(<NutritionBlock recipeId={RECIPE} />);
      await screen.findByText(/Đang tính/);

      await act(() => vi.advanceTimersByTimeAsync(15_000));
      expect(calls.count).toBe(2);
      expect(screen.getByText(/Đang tính/)).toBeInTheDocument();
      expect(disclaimer()).toBeVisible();
      expect(screen.queryByText(/lỗi|error|failed/i)).not.toBeInTheDocument();
    });
  });

  it('keeps the loaded numbers when the network drops (edge case "offline")', async () => {
    vi.useFakeTimers({ shouldAdvanceTime: true });
    serve(empty('CALCULATING'));
    render(<NutritionBlock recipeId={RECIPE} />);
    await screen.findByText(/Đang tính/);
    // the estimate arrives, then the connection drops
    serve(available, 'error');
    await act(() => vi.advanceTimersByTimeAsync(15_000));
    expect(await screen.findByText('520')).toBeInTheDocument();

    await act(() => vi.advanceTimersByTimeAsync(15_000));
    expect(screen.getByText('520')).toBeInTheDocument();
    expect(disclaimer()).toBeVisible();
  });

  it('shows no numbers, only "no data" and the disclaimer, when the first load fails', async () => {
    serve('error');
    render(<NutritionBlock recipeId={RECIPE} />);

    expect(await screen.findByText(text.noData)).toBeInTheDocument();
    expect(screen.queryByText(text.kcal)).not.toBeInTheDocument();
    expect(disclaimer()).toBeVisible();
    expect(screen.queryByText(/lỗi|error|failed/i)).not.toBeInTheDocument();
  });

  it('only calls our own backend, never an AI provider (FR-003)', async () => {
    const calls = serve(available);
    render(<NutritionBlock recipeId={RECIPE} />);
    await screen.findByText('520');

    expect([...calls.hosts]).toEqual([window.location.host]);
  });
});
