import { describe, expect, it } from 'vitest';
import home from './home.js';

async function render(response) {
  let html;
  await home.featured({
    async subrequest() { return response; },
    return(status, body) {
      expect(status).toBe(200);
      html = body;
    },
  });
  return html;
}

const recipe = { id: 9, title: 'Cơm "ngon" <mới>', totalTimeMinutes: 15, difficulty: 'EASY', coverImageUrl: '/api/v1/media/9.jpg' };
const feed = (card) => ({ status: 200, responseText: JSON.stringify({ items: [card] }) });

describe('home HTML hint', () => {
  it('preloads the first local cover and encodes only the public display fields', async () => {
    const html = await render(feed({ ...recipe, extra: 'unused' }));
    expect(html).toContain('as="image" fetchpriority="high" href="/api/v1/media/9.jpg"');
    expect(html).not.toContain(recipe.title);
    expect(JSON.parse(decodeURIComponent(html.match(/content="([^"]+)"/)[1]))).toEqual(recipe);
  });

  it.each([null, 'https://example.org/a.jpg', '/api/v1/media/x.jpg"><b>'])('does not inject a link for %s', async (coverImageUrl) => {
    const html = await render(feed({ ...recipe, coverImageUrl }));
    expect(html).toMatch(/^<meta name="featured-recipe"/);
    expect(html).not.toContain('<b>');
  });

  it.each([{ status: 503 }, { status: 200, responseText: '<html>' }, feed(null), feed({ id: 2 })])(
    'leaves the browser fallback available when the feed fails or is incomplete',
    async (response) => expect(await render(response)).toBe(''),
  );
});
