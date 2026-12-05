import { useLocation } from 'react-router-dom';
import type { RouteObject } from 'react-router-dom';
import type { RequestHandler } from 'msw';
import { server } from '@/test/server';
import { signedInHandler } from '@/features/auth/__tests__/handlers';
import { renderWithAuth } from '@/features/auth/__tests__/helpers';
import { createCollectionsFake, type FakeRecipe } from '@/mocks/handlers/collections';
import { clearSavedStore } from '../lib/savedStore';

export const RECIPES: FakeRecipe[] = [
  { id: 1, title: 'Canh chua cá', status: 'PUBLISHED', cover: 'http://img/1.jpg' },
  { id: 2, title: 'Bún chả', status: 'PUBLISHED', cover: 'http://img/2.jpg' },
  { id: 3, title: 'Gỏi cuốn', status: 'PUBLISHED' },
];

/** Shows where the router is, so a test can see a redirect to sign-in. */
export function Where() {
  const location = useLocation();
  return <p data-testid="where">{location.pathname + location.search}</p>;
}

/** The fake 080 API on the test server, a signed-in member (or a guest) and the screen at `path`. */
export function setup(
  routes: RouteObject[],
  path: string,
  options: { recipes?: FakeRecipe[]; seed?: { name: string; recipeIds?: number[] }[]; guest?: boolean; extra?: RequestHandler[] } = {},
) {
  clearSavedStore();
  const fake = createCollectionsFake(options.recipes ?? RECIPES, options.seed);
  server.use(...fake.handlers);
  if (options.extra) server.use(...options.extra);
  if (!options.guest) server.use(signedInHandler());
  const view = renderWithAuth(routes, path);
  return { fake, ...view };
}
