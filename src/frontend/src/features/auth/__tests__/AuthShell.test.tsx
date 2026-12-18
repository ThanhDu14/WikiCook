import { fireEvent, render, screen } from '@testing-library/react';
import { http, HttpResponse } from 'msw';
import { MemoryRouter } from 'react-router-dom';
import { server } from '@/test/server';
import { AuthShell } from '../components/AuthShell';
import { strings } from '../strings.vi';

function renderShell() {
  return render(
    <MemoryRouter>
      <AuthShell>
        <p>form</p>
      </AuthShell>
    </MemoryRouter>,
  );
}

describe('AuthShell', () => {
  it('shows three hand-picked dish photos without asking the API', () => {
    let asked = false;
    server.use(
      http.get('/api/v1/recipes/featured', () => {
        asked = true;
        return HttpResponse.json({ items: [] });
      }),
    );
    renderShell();

    const photos = screen.getAllByRole('img', { name: /Phở bò|Bún chả|Cá kho/ });
    expect(photos).toHaveLength(3);
    photos.forEach((img) => expect(img.getAttribute('src')).toMatch(/^https:\/\//));
    expect(asked).toBe(false);
    expect(screen.getByText('form')).toBeInTheDocument();
  });

  it('falls back to a drawn tile when a photo does not load', () => {
    renderShell();

    fireEvent.error(screen.getAllByRole('img', { name: /Phở bò/ })[0]);

    expect(screen.getAllByRole('img', { name: strings.brand.photoAlt })).toHaveLength(1);
  });
});
