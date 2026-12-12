import { http } from 'msw';
import type { RecipeDraft } from '../../features/recipe-editor/model';
import { createRecipeMock, type RecipeMockAccount } from './recipe-fixtures';

export function recipeEditorHandlers(account: RecipeMockAccount | null = { owner: 'recipe-test', emailVerified: true },
  initialDrafts: RecipeDraft[] = [], initialOwner = account?.owner ?? 'recipe-test') {
  const respond = createRecipeMock(initialDrafts, initialOwner);
  return [
    http.get('*/api/v1/recipes/editor/options', ({ request }) => respond(request, account)),
    http.get('*/api/v1/ingredients/suggest', ({ request }) => respond(request, account)),
    http.post('*/api/v1/recipes', ({ request }) => respond(request, account)),
    http.get('*/api/v1/recipes/:id/draft', ({ request }) => respond(request, account)),
    http.put('*/api/v1/recipes/:id/draft', ({ request }) => respond(request, account)),
    http.post('*/api/v1/recipes/:id/cover', ({ request }) => respond(request, account)),
    http.post('*/api/v1/recipes/:id/withdraw', ({ request }) => respond(request, account)),
    http.post('*/api/v1/recipes/:id/submit', ({ request }) => respond(request, account)),
    // Numeric-only detail: return undefined for 020 search/featured routes so their own handlers run.
    http.get('*/api/v1/recipes/:id', ({ request, params }) => /^\d+$/.test(String(params.id)) ? respond(request, account) : undefined),
    http.get('*/api/v1/media/:storageKey', ({ request }) => respond(request, account)),
    http.get('*/api/v1/me/recipes', ({ request }) => respond(request, account)),
  ];
}
