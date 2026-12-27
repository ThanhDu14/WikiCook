import { render, screen, within } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { AiDietLabels } from '../components/AiDietLabels';
import { AllergenArea } from '../components/AllergenArea';
import { NutritionBlock } from '../components/NutritionBlock';
import { vi as text } from '../strings.vi';
import type { RecipeNutrition } from '../types';

const RECIPE = 7;

const nutrition = (patch: Partial<RecipeNutrition>): RecipeNutrition => ({
  recipeId: RECIPE,
  state: 'AVAILABLE',
  lowConfidence: false,
  servings: 2,
  kcal: 400,
  proteinG: 10,
  carbsG: 60,
  fatG: 12,
  dietLabels: ['VEGAN', 'GLUTEN_FREE'],
  excluded: { toTaste: [], optional: [] },
  ...patch,
});

function serve(answer: RecipeNutrition) {
  const calls = { count: 0 };
  server.use(
    http.get('/api/v1/recipes/:id/nutrition', () => {
      calls.count += 1;
      return HttpResponse.json(answer);
    }),
    http.get('/api/v1/recipes/:id/allergens', () =>
      HttpResponse.json({ recipeId: RECIPE, allergens: [{ code: 'PEANUT', name: 'Đậu phộng' }] }),
    ),
  );
  return calls;
}

describe('AiDietLabels (090 US4, T046)', () => {
  it('says in its title that the AI suggests them for reference only, in Vietnamese words (US4-3, NFR-005)', async () => {
    serve(nutrition({}));
    render(<AiDietLabels recipeId={RECIPE} />);

    const region = await screen.findByRole('region', { name: text.aiLabelsTitle });
    expect(text.aiLabelsTitle).toMatch(/AI gợi ý, chỉ tham khảo/);
    expect(within(region).getByText(text.dietLabel.VEGAN)).toBeInTheDocument();
    expect(within(region).getByText(text.dietLabel.GLUTEN_FREE)).toBeInTheDocument();
    expect(within(region).queryByText('VEGAN')).not.toBeInTheDocument();
    expect(within(region).queryByText('GLUTEN_FREE')).not.toBeInTheDocument();
  });

  it('looks different from the allergen warnings (US4-3)', async () => {
    serve(nutrition({}));
    render(
      <>
        <AllergenArea answer={{ status: 'ok', accountId: 1, allergens: [{ code: 'PEANUT', name: 'Đậu phộng', inMyProfile: true }] }} />
        <AiDietLabels recipeId={RECIPE} />
      </>,
    );

    const label = (await screen.findByText(text.dietLabel.VEGAN)).closest('.wk-chip') as HTMLElement;
    const allergen = (await screen.findByText('Đậu phộng')).closest('.wk-chip') as HTMLElement;
    expect(label).toHaveClass('wk-chip--diet');
    expect(label).not.toHaveClass('wk-chip--allergen');
    expect(allergen).toHaveClass('wk-chip--allergen');
    expect(allergen).not.toHaveClass('wk-chip--diet');
  });

  it('ignores a label it has no Vietnamese name for, instead of showing raw text (NFR-005)', async () => {
    serve(nutrition({ dietLabels: ['VEGAN', '<b>KETO</b>' as never] }));
    render(<AiDietLabels recipeId={RECIPE} />);

    expect(await screen.findByText(text.dietLabel.VEGAN)).toBeInTheDocument();
    expect(screen.queryByText(/KETO/)).not.toBeInTheDocument();
  });

  it.each([
    ['there are no labels', nutrition({ dietLabels: [] })],
    ['there is no estimate or it is hidden', nutrition({ state: 'NO_DATA', dietLabels: [] })],
    ['the estimate is being calculated', nutrition({ state: 'CALCULATING', dietLabels: [] })],
  ])('renders nothing when %s', async (_, answer) => {
    const calls = serve(answer);
    const { container } = render(<AiDietLabels recipeId={RECIPE} />);

    await vi.waitFor(() => expect(calls.count).toBe(1));
    await new Promise((resolve) => setTimeout(resolve, 20));
    expect(container).toBeEmptyDOMElement();
  });

  it('shares one request with the nutrition block of the same recipe', async () => {
    const calls = serve(nutrition({}));
    render(
      <>
        <NutritionBlock recipeId={RECIPE} />
        <AiDietLabels recipeId={RECIPE} />
      </>,
    );

    expect(await screen.findByText(text.dietLabel.VEGAN)).toBeInTheDocument();
    expect(screen.getByText('400')).toBeInTheDocument();
    expect(calls.count).toBe(1);
  });
});
