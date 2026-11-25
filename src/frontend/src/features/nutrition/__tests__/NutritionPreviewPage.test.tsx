import { render, screen } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { server } from '@/test/server';
import * as nutrition from '..';
import { NutritionPreviewPage } from '../pages/NutritionPreviewPage';
import { vi as text } from '../strings.vi';

describe('nutrition module entry (090 T043, contracts/integration.md 3.3)', () => {
  it('exports the components the recipe page, the planner and search embed', () => {
    expect(nutrition.NutritionBlock).toBeTypeOf('function');
    expect(nutrition.AllergenArea).toBeTypeOf('function');
    expect(nutrition.AiDietLabels).toBeTypeOf('function');
    expect(nutrition.CalorieValue).toBeTypeOf('function');
  });

  it('CalorieValue shows the calories with the short AI disclaimer, or the full one', () => {
    const { rerender } = render(<nutrition.CalorieValue kcal={520} compact />);
    expect(screen.getByText(/520/)).toHaveTextContent(`520 ${text.kcal}`);
    expect(screen.getByText(text.disclaimerShort, { exact: false })).toBeInTheDocument();

    rerender(<nutrition.CalorieValue kcal={520} />);
    expect(screen.getByText(text.disclaimer, { exact: false })).toBeInTheDocument();
  });
});

describe('NutritionPreviewPage (dev only, until the 060 recipe page has the blocks)', () => {
  const renderAt = (path: string) =>
    render(
      <MemoryRouter initialEntries={[path]}>
        <Routes>
          <Route path="/dev/nutrition/:recipeId" element={<NutritionPreviewPage />} />
        </Routes>
      </MemoryRouter>,
    );

  it('shows the allergens, the nutrition block and the AI labels of the recipe', async () => {
    const asked: string[] = [];
    server.use(
      http.get('/api/v1/recipes/:id/nutrition', ({ params }) => {
        asked.push(`nutrition ${String(params.id)}`);
        return HttpResponse.json({
          recipeId: 12,
          state: 'AVAILABLE',
          lowConfidence: false,
          servings: 4,
          kcal: 320,
          proteinG: 28,
          carbsG: 18,
          fatG: 14,
          dietLabels: ['GLUTEN_FREE'],
          excluded: { toTaste: [], optional: [] },
        });
      }),
      http.get('/api/v1/recipes/:id/allergens', ({ params }) => {
        asked.push(`allergens ${String(params.id)}`);
        return HttpResponse.json({ recipeId: 12, allergens: [{ code: 'FISH', name: 'Cá' }] });
      }),
    );
    renderAt('/dev/nutrition/12');

    expect(await screen.findByText('320')).toBeInTheDocument();
    expect(await screen.findByText('Cá')).toBeInTheDocument();
    expect(await screen.findByText(text.dietLabel.GLUTEN_FREE)).toBeInTheDocument();
    expect(asked.sort()).toEqual(['allergens 12', 'nutrition 12']);
  });

  it('asks nothing for an id that is not a positive number', () => {
    let asked = 0;
    server.use(
      http.get('/api/v1/recipes/:id/nutrition', () => {
        asked += 1;
        return HttpResponse.json({});
      }),
    );
    renderAt('/dev/nutrition/abc');

    expect(screen.getByText(text.devPreviewInvalid)).toBeInTheDocument();
    expect(asked).toBe(0);
  });
});
