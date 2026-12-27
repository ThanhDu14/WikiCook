import { render, screen, waitFor } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { server } from '@/test/server';
import { AllergenCheck } from '../components/AllergenCheck';
import { vi as text } from '../strings.vi';

const serve = (allergens: unknown[]) =>
  server.use(http.get('/api/v1/recipes/:id/allergens', () => HttpResponse.json({ recipeId: 690, allergens })));

describe('AllergenCheck', () => {
  it('shows nothing when no allergen of the profile is recorded', async () => {
    let answered = false;
    server.use(
      http.get('/api/v1/recipes/:id/allergens', () => {
        answered = true;
        return HttpResponse.json({ recipeId: 690, allergens: [{ code: 'GLUTEN', name: 'Gluten', inMyProfile: false }] });
      }),
    );
    const { container } = render(<AllergenCheck recipeId={690} ingredients={['Bánh phở']} />);
    await waitFor(() => expect(answered).toBe(true));
    await new Promise((resolve) => setTimeout(resolve, 50));

    expect(container).toBeEmptyDOMElement();
  });

  it('names the allergens of the profile', async () => {
    serve([{ code: 'PEANUT', name: 'Đậu phộng', inMyProfile: true }]);
    render(<AllergenCheck recipeId={1} ingredients={['Đậu phộng']} />);

    expect(await screen.findByRole('alert')).toHaveTextContent(text.allergenCheck.conflict('Đậu phộng'));
  });
});
