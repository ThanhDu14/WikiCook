import { http } from 'msw';
import { createRecipeMock } from './recipe-fixtures';

export function recipeEditorHandlers(account = { owner: 'recipe-test', emailVerified: true }) {
  const respond = createRecipeMock();
  return [
    http.get('*/api/v1/recipes/editor/options', ({ request }) => respond(request, account)),
    http.get('*/api/v1/ingredients/suggest', ({ request }) => respond(request, account)),
    http.post('*/api/v1/recipes', ({ request }) => respond(request, account)),
    http.get('*/api/v1/recipes/:id/draft', ({ request }) => respond(request, account)),
    http.put('*/api/v1/recipes/:id/draft', ({ request }) => respond(request, account)),
    http.post('*/api/v1/recipes/:id/cover', ({ request }) => respond(request, account)),
    http.post('*/api/v1/recipes/:id/submit', ({ request }) => respond(request, account)),
    http.get('*/api/v1/me/recipes', ({ request }) => respond(request, account)),
  ];
}
