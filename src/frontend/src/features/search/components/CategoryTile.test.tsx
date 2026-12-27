import { fireEvent, render, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import type { RecipeCard } from '../types';
import { CategoryTile } from './CategoryTile';

const recipe = (id: number, coverImageUrl: string | null) => ({ id, coverImageUrl }) as RecipeCard;

describe('CategoryTile', () => {
  it('tries the next cover when one does not load, then keeps its icon', async () => {
    const load = () => Promise.resolve({ items: [recipe(1, 'https://img.test/a.jpg'), recipe(2, null), recipe(3, 'https://img.test/b.jpg')] });
    const { container } = render(
      <MemoryRouter>
        <CategoryTile slug="mon-hap" name="Món hấp" tone="saffron" load={load} />
      </MemoryRouter>,
    );
    const photo = () => container.querySelector('img');
    await waitFor(() => expect(photo()).toHaveAttribute('src', 'https://img.test/a.jpg'));

    fireEvent.error(photo()!);
    expect(photo()).toHaveAttribute('src', 'https://img.test/b.jpg');

    fireEvent.error(photo()!);
    expect(photo()).toBeNull();
    expect(container.querySelector('svg')).toBeInTheDocument();
  });
});
