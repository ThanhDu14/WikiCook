import { render, screen, waitFor, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { AuthContext, type AuthContextValue } from '@/features/auth/authContext';
import { setAccessToken } from '@/shared/api/session';
import { server } from '@/test/server';
import { AllergenArea } from '../components/AllergenArea';
import { NutritionBlock } from '../components/NutritionBlock';
import { useRecipeAllergens } from '../hooks/useRecipeAllergens';
import { vi as text } from '../strings.vi';
import type { RecipeAllergen } from '../types';

const RECIPE = 7;

/** The list as the recipe page shows it: one request, asked by the hook. */
function Area() {
  return <AllergenArea answer={useRecipeAllergens(RECIPE)} />;
}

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
  it('lists every allergen of my profile once (US4-1)', async () => {
    serve([
      { code: 'PEANUT', name: 'Đậu phộng', inMyProfile: true },
      { code: 'MILK', name: 'Sữa', inMyProfile: true },
      { code: 'PEANUT', name: 'Đậu phộng', inMyProfile: true },
    ]);
    render(<Area />);

    expect(await screen.findByText('Đậu phộng')).toBeInTheDocument();
    expect(screen.getAllByText('Đậu phộng')).toHaveLength(1);
    expect(screen.getAllByText('Sữa')).toHaveLength(1);
    expect(screen.getByRole('heading', { name: text.allergenTitle })).toBeInTheDocument();
    expect(screen.queryByText(/Theo danh mục nguyên liệu/)).not.toBeInTheDocument();
  });

  it('shows only the allergens of my profile, with an icon and words, not only a colour (US4-4, NFR-008)', async () => {
    serve([
      { code: 'PEANUT', name: 'Đậu phộng', inMyProfile: true },
      { code: 'MILK', name: 'Sữa', inMyProfile: false },
    ]);
    render(<Area />);

    const peanut = (await screen.findByText('Đậu phộng')).closest('li') as HTMLElement;
    expect(within(peanut).getByText(text.inMyProfile)).toBeInTheDocument();
    expect(peanut.querySelector('svg')).not.toBeNull();
    expect(screen.queryByText('Sữa')).not.toBeInTheDocument();
  });

  it.each([['none is recorded', []], ['none is mine', [{ code: 'MILK', name: 'Sữa', inMyProfile: false }]], ['a guest cannot load them', 'error']] as const)(
    'shows nothing when %s (US4-2)',
    async (_case, answer) => {
      serve(answer === 'error' ? answer : [...answer]);
      const { container } = render(<Area />);
      await new Promise((resolve) => setTimeout(resolve, 100));
      expect(container).toBeEmptyDOMElement();
    },
  );

  it('is its own region, outside the nutrition block (FR-017)', async () => {
    serve([{ code: 'MILK', name: 'Sữa', inMyProfile: true }]);
    render(
      <>
        <NutritionBlock recipeId={RECIPE} />
        <Area />
      </>,
    );

    const allergens = await screen.findByRole('region', { name: text.allergenTitle });
    // The region renders before the API answers: wait for the data-backed label (review of PR #143).
    expect(await within(allergens).findByText('Sữa')).toBeInTheDocument();
    const block = screen.getByRole('region', { name: text.blockTitle });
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
      <Area />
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
    const backend = servePersonal();
    const view = render(page(null));
    await waitFor(() => expect(backend.requests).toBe(1));
    expect(screen.queryByText(text.inMyProfile)).not.toBeInTheDocument();

    setAccessToken('restored');
    view.rerender(page(1));

    expect(await screen.findByText(text.inMyProfile)).toBeInTheDocument();
  });

  it('shows nothing at once on sign-out, also when asking again fails', async () => {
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
    expect(view.container).toBeEmptyDOMElement();
  });
});
