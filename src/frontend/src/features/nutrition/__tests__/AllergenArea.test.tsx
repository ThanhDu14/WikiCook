import { render, screen, waitFor, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { AuthContext, type AuthContextValue } from '@/features/auth/authContext';
import { setAccessToken } from '@/shared/api/session';
import { server } from '@/test/server';
import { AllergenArea } from '../components/AllergenArea';
import { NutritionBlock } from '../components/NutritionBlock';
import { vi as text } from '../strings.vi';
import type { RecipeAllergen } from '../types';

const RECIPE = 7;

function serve(allergens: RecipeAllergen[] | 'error') {
  server.use(
    http.get('/api/v1/recipes/:id/allergens', () =>
      allergens === 'error' ? HttpResponse.error() : HttpResponse.json({ recipeId: RECIPE, allergens }),
    ),
    http.get('/api/v1/recipes/:id/nutrition', () =>
      HttpResponse.json({
        recipeId: RECIPE,
        state: 'NO_DATA',
        lowConfidence: false,
        dietLabels: [],
        excluded: { toTaste: [], optional: [] },
      }),
    ),
  );
}

describe('AllergenArea (090 US4, T045)', () => {
  it('lists every allergen name once (US4-1)', async () => {
    serve([
      { code: 'PEANUT', name: 'Đậu phộng' },
      { code: 'MILK', name: 'Sữa' },
      { code: 'PEANUT', name: 'Đậu phộng' },
    ]);
    render(<AllergenArea recipeId={RECIPE} />);

    expect(await screen.findByText('Đậu phộng')).toBeInTheDocument();
    expect(screen.getAllByText('Đậu phộng')).toHaveLength(1);
    expect(screen.getAllByText('Sữa')).toHaveLength(1);
    expect(screen.getByRole('heading', { name: text.allergenTitle })).toBeInTheDocument();
    expect(screen.getByText(text.allergenSource)).toBeInTheDocument();
  });

  it('words an empty list carefully, never "allergen-free" (US4-2)', async () => {
    serve([]);
    render(<AllergenArea recipeId={RECIPE} />);

    expect(
      await screen.findByText('Không có chất gây dị ứng nào được ghi trong danh mục nguyên liệu'),
    ).toBeInTheDocument();
    expect(screen.queryByText(/không chứa chất gây dị ứng/i)).not.toBeInTheDocument();
  });

  it('marks an allergen of my profile with an icon and words, not only a colour (US4-4, NFR-008)', async () => {
    serve([
      { code: 'PEANUT', name: 'Đậu phộng', inMyProfile: true },
      { code: 'MILK', name: 'Sữa', inMyProfile: false },
    ]);
    render(<AllergenArea recipeId={RECIPE} />);

    const peanut = (await screen.findByText('Đậu phộng')).closest('li') as HTMLElement;
    expect(within(peanut).getByText(text.inMyProfile)).toBeInTheDocument();
    expect(peanut.querySelector('svg')).not.toBeNull();
    const milk = screen.getByText('Sữa').closest('li') as HTMLElement;
    expect(within(milk).queryByText(text.inMyProfile)).not.toBeInTheDocument();
  });

  it('never claims there are no allergens when they could not be loaded', async () => {
    serve('error');
    render(<AllergenArea recipeId={RECIPE} />);

    expect(await screen.findByRole('heading', { name: text.allergenTitle })).toBeInTheDocument();
    await new Promise((resolve) => setTimeout(resolve, 50));
    expect(screen.queryByText(text.noAllergens)).not.toBeInTheDocument();
  });

  it('is its own region, outside the nutrition block (FR-017)', async () => {
    serve([{ code: 'MILK', name: 'Sữa' }]);
    const { container } = render(
      <>
        <NutritionBlock recipeId={RECIPE} />
        <AllergenArea recipeId={RECIPE} />
      </>,
    );

    const allergens = await screen.findByRole('region', { name: text.allergenTitle });
    // The region renders before the API answers: wait for the data-backed label (review of PR #143).
    expect(await within(allergens).findByText('Sữa')).toBeInTheDocument();
    const block = container.querySelector('.wk-nutrition') as HTMLElement;
    expect(block).not.toBeNull();
    expect(block.contains(allergens)).toBe(false);
    expect(allergens.contains(block)).toBe(false);
  });
});

/** The session as `AuthProvider` hands it out: nobody while it is being restored, then the signed-in account. */
function session(accountId: number | null) {
  return { account: accountId === null ? null : { id: accountId } } as AuthContextValue;
}

function page(accountId: number | null) {
  return (
    <AuthContext.Provider value={session(accountId)}>
      <AllergenArea recipeId={RECIPE} />
    </AuthContext.Provider>
  );
}

/** Like the backend: `inMyProfile` only for a request that carries the token; `broken` fails the next requests. */
function servePersonal() {
  const backend = { broken: false, requests: 0 };
  server.use(
    http.get('/api/v1/recipes/:id/allergens', ({ request }) => {
      backend.requests += 1;
      if (backend.broken) return HttpResponse.error();
      const mine = request.headers.has('authorization');
      return HttpResponse.json({ recipeId: RECIPE, allergens: [{ code: 'PEANUT', name: 'Đậu phộng', inMyProfile: mine }] });
    }),
  );
  return backend;
}

describe('AllergenArea follows the session (FR-018)', () => {
  afterEach(() => setAccessToken(null));

  it('marks my allergen when the session is restored after the page was opened', async () => {
    servePersonal();
    const view = render(page(null));
    expect(await screen.findByText('Đậu phộng')).toBeInTheDocument();
    expect(screen.queryByText(text.inMyProfile)).not.toBeInTheDocument();

    setAccessToken('restored');
    view.rerender(page(1));

    expect(await screen.findByText(text.inMyProfile)).toBeInTheDocument();
  });

  it('drops the mark at once on sign-out, and keeps the list when asking again fails', async () => {
    const backend = servePersonal();
    setAccessToken('mine');
    const view = render(page(1));
    expect(await screen.findByText(text.inMyProfile)).toBeInTheDocument();

    backend.broken = true;
    setAccessToken(null);
    view.rerender(page(null));

    expect(screen.queryByText(text.inMyProfile)).not.toBeInTheDocument();
    await waitFor(() => expect(backend.requests).toBe(2));
    await new Promise((resolve) => setTimeout(resolve, 50));
    expect(screen.getByText('Đậu phộng')).toBeInTheDocument();
  });
});
