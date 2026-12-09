import { render, screen } from '@testing-library/react';
import { RecipeReview } from '../RecipeReview';
import { emptyDraft, type EditorOptions } from '../model';

const options: EditorOptions = { cuisines: [], categories: [], methods: [], tags: [], equipment: [], units: [] };

it('US1-5: preview keeps the chosen group order, including an unnamed group after a named one', () => {
  render(<RecipeReview options={options} draft={{ ...emptyDraft(), ingredients: [
    { clientKey: 'a', ingredientName: 'Gừng', groupName: 'Nước dùng' },
    { clientKey: 'b', ingredientName: 'Muối', groupName: '' },
    { clientKey: 'c', ingredientName: 'Hành lá', groupName: 'Rau' },
  ] }} />);
  expect(screen.getAllByRole('listitem').map(item => item.textContent)).toEqual(['Gừng', 'Muối', 'Hành lá']);
});
