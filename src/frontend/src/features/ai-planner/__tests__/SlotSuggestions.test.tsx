import { act, render, renderHook, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { delay, http, HttpResponse } from 'msw';
import { MemoryRouter } from 'react-router-dom';
import { server } from '@/test/server';
import { RecipePicker } from '@/features/meal-planner/components/RecipePicker';
import type { PickerResult } from '@/features/meal-planner/types';
import { DraftLayer } from '../components/DraftLayer';
import { SlotSuggestions } from '../components/SlotSuggestions';
import { clearAllAiDrafts, useAiDraft } from '../hooks/useAiDraft';
import type { GenerateRequest, Suggestion } from '../types';
import { draftResponse, WEEK } from './fixtures';

const SUGGESTIONS = `/api/v1/ai-planner/weeks/${WEEK}/suggestions`;

const suggestion = (overrides: Partial<Suggestion> = {}): Suggestion => ({
  recipeId: 41,
  title: 'Bánh mì trứng',
  coverImageUrl: null,
  totalTimeMinutes: 15,
  cuisineName: 'Việt Nam',
  reason: 'Món sáng · Việt Nam · 15 phút',
  sharedIngredientName: null,
  sharedWithDay: null,
  ...overrides,
});

/** Serves `items` and records every query string. */
function suggestionsApi(reply: () => Promise<Response> | Response) {
  const calls: URL[] = [];
  server.use(
    http.get(SUGGESTIONS, async ({ request }) => {
      calls.push(new URL(request.url));
      return reply();
    }),
  );
  return calls;
}

function pickerApi(results: PickerResult[] = []) {
  server.use(
    http.get('/api/v1/meal-plans/picker/recipes', () => HttpResponse.json({ content: results, page: 0, size: 20, hasNext: false })),
  );
}

afterEach(() => clearAllAiDrafts());

describe('SlotSuggestions (T086, US7)', () => {
  it('lists each dish with its short reason and the short disclaimer, and picks it (US7-1, US7-3, US7-4)', async () => {
    suggestionsApi(() =>
      HttpResponse.json({
        items: [
          suggestion(),
          suggestion({ recipeId: 42, title: 'Bánh mì bò', reason: 'Món sáng · Việt Nam · 20 phút · dùng chung thịt bò với Thứ Hai', sharedIngredientName: 'thịt bò', sharedWithDay: 'MONDAY' }),
        ],
      }),
    );
    const onPick = vi.fn();
    render(<SlotSuggestions weekStart={WEEK} day="TUESDAY" meal="BREAKFAST" onPick={onPick} />);

    const list = await screen.findByRole('region', { name: 'Gợi ý cho bạn' });
    expect(within(list).getByText('Bánh mì trứng')).toBeInTheDocument();
    expect(within(list).getByText('Món sáng · Việt Nam · 20 phút · dùng chung thịt bò với Thứ Hai')).toBeInTheDocument();
    expect(within(list).getByText('Gợi ý do AI tạo, hãy tự kiểm tra')).toBeInTheDocument();

    await userEvent.click(within(list).getAllByRole('button', { name: 'Chọn' })[1]);
    expect(onPick).toHaveBeenCalledWith(expect.objectContaining({ recipeId: 42, title: 'Bánh mì bò' }));
  });

  it('sends day, meal and, from a draft, exclude, requestId and replacing (US7-12, FR-040)', async () => {
    const calls = suggestionsApi(() => HttpResponse.json({ items: [suggestion()] }));
    render(
      <SlotSuggestions weekStart={WEEK} day="TUESDAY" meal="BREAKFAST" exclude={[7, 8]} requestId="r-1" replacing={7} onPick={vi.fn()} />,
    );

    await screen.findByText('Bánh mì trứng');
    const query = calls[0].searchParams;
    expect(query.get('day')).toBe('TUESDAY');
    expect(query.get('meal')).toBe('BREAKFAST');
    expect(query.get('exclude')).toBe('7,8');
    expect(query.get('requestId')).toBe('r-1');
    expect(query.get('replacing')).toBe('7');
  });

  it('says so when there is nothing suitable (US7-6)', async () => {
    suggestionsApi(() => HttpResponse.json({ items: [] }));
    render(<SlotSuggestions weekStart={WEEK} day="TUESDAY" meal="BREAKFAST" onPick={vi.fn()} />);

    expect(await screen.findByText('Chưa có gợi ý phù hợp')).toBeInTheDocument();
  });

  it('hides without an error on 503 (US7-7)', async () => {
    const calls = suggestionsApi(() =>
      HttpResponse.json({ code: 'SUGGESTIONS_UNAVAILABLE', status: 503, title: 'x', type: 'about:blank' }, { status: 503 }),
    );
    const { container } = render(<SlotSuggestions weekStart={WEEK} day="TUESDAY" meal="BREAKFAST" onPick={vi.fn()} />);

    await waitFor(() => expect(calls).toHaveLength(1));
    await waitFor(() => expect(container).toBeEmptyDOMElement());
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  });

  it('hides without an error when slower than the time allowed (US7-7)', async () => {
    suggestionsApi(async () => {
      await delay('infinite');
      return HttpResponse.json({ items: [] });
    });
    const { container } = render(<SlotSuggestions weekStart={WEEK} day="TUESDAY" meal="BREAKFAST" timeoutMs={50} onPick={vi.fn()} />);

    await waitFor(() => expect(container).toBeEmptyDOMElement());
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  });

  it('in the picker: hidden and not asked while a keyword is typed, back when it is cleared (US7-9, FR-037)', async () => {
    pickerApi();
    const calls = suggestionsApi(() => HttpResponse.json({ items: [suggestion()] }));
    render(
      <RecipePicker
        day="TUESDAY"
        meal="BREAKFAST"
        onPick={vi.fn()}
        onClose={vi.fn()}
        suggestionsSlot={() => <SlotSuggestions weekStart={WEEK} day="TUESDAY" meal="BREAKFAST" onPick={vi.fn()} />}
      />,
    );
    await screen.findByText('Bánh mì trứng');
    expect(calls).toHaveLength(1);

    const search = screen.getByRole('searchbox', { name: 'Tìm kiếm' });
    await userEvent.type(search, 'gà');
    expect(screen.queryByRole('region', { name: 'Gợi ý cho bạn' })).not.toBeInTheDocument();
    expect(calls).toHaveLength(1);

    await userEvent.clear(search);
    expect(await screen.findByRole('region', { name: 'Gợi ý cho bạn' })).toBeInTheDocument();
  });

  it('opened from a draft: asks with the draft, and the dish picked gets the draft servings and the label AI (US7-4, FR-040)', async () => {
    pickerApi();
    const calls = suggestionsApi(() => HttpResponse.json({ items: [suggestion()] }));
    const request: GenerateRequest = {
      requestId: draftResponse().requestId,
      days: ['MONDAY'],
      meals: ['BREAKFAST', 'LUNCH'],
      constraints: { allergenIds: [], excludedIngredientIds: [], dietType: 'NONE', servings: 4, maxCookTimeMinutes: null, preferredCuisineIds: [] },
    };
    const draft = renderHook(() => useAiDraft(WEEK));
    act(() => draft.result.current.setDraft(draftResponse(), request));
    const onPickingDone = vi.fn();

    render(
      <MemoryRouter>
        <DraftLayer weekStart={WEEK} picking={{ key: 'MONDAY:BREAKFAST', day: 'MONDAY', meal: 'BREAKFAST' }} onPickingDone={onPickingDone} onSkipped={vi.fn()} />
      </MemoryRouter>,
    );
    const list = await screen.findByRole('region', { name: 'Gợi ý cho bạn' });
    const query = calls[0].searchParams;
    expect(query.get('requestId')).toBe(draftResponse().requestId);
    expect(query.get('replacing')).toBe('7');
    expect(query.get('exclude')).toBe('7,8');

    await userEvent.click(within(list).getByRole('button', { name: 'Chọn' }));

    const placed = draft.result.current.draft?.items.find((i) => i.day === 'MONDAY' && i.meal === 'BREAKFAST');
    expect(placed).toMatchObject({ recipeId: 41, recipeName: 'Bánh mì trứng', servings: 4, source: 'AI' });
    expect(onPickingDone).toHaveBeenCalled();
  });
});
