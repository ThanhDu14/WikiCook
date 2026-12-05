## feat: `080` Bookmarks & Custom Collections (SCRUM-99)

Reviewer: @ThanhDu14 — draft, not yet opened as a PR.

### What this adds
- Spec Kit for `080` in `specs/080-bookmark-collection/` (synced to `src/specs/`): plan, research (with the PR #123 cross-check and the questions for the TA), data model, OpenAPI, quickstart, tasks.
- `V502__collections.sql`: `collections` and `collection_recipes`.
- Backend `com.wikicook.collection`: save / unsave / Undo, one atomic "set collections" call, collection CRUD, paged items, owner-only access, limits 1000 / 50 / 500, unavailable items. `CollectionRecipePortAdapter` implements the existing 030 port.
- Frontend `features/collections`: save button on cards and on the recipe page, collection dialog, `/saved` and `/saved/:id`, all states, Vitest with an MSW fake API.

### Changes outside the feature folders (please look at these)
- `shared/ui/RecipeCard.tsx`: optional `actions` slot. `features/search/.../ResultsList.tsx` and `pages/HomePage.tsx`: one line each.
- `app/routes.tsx` (`/saved`, `/saved/:id` under `RequireAuth`), `app/AppLayout.tsx` (nav "Đã lưu" now links to `/saved`), `app/App.test.tsx` (expects the link).
- `features/reviews/RecipeReviewsPage.tsx`: mounts `RecipeSaveControl` as a stop-gap, because the real detail page is not on main (TA-4).
- `docs/analysis-and-design/database/full-schema.md` §4.2: schema delta.
- `WikiCookApplicationIT`: last migration is now `502`.

### Tests
| What | Result |
|---|---|
| `CollectionsMigrationIT`, `SavedRecipeIT`, `CollectionApiIT`, `SavedRecipeServiceTest` | 3 + 16 + 4 + 6, all pass |
| Full `mvn clean verify` | 692 integration tests, 1 failure (old V501 assertion in `WikiCookApplicationIT`), fixed; only that class re-run (4/4). **Full suite not re-run after the fix** |
| Vitest, whole frontend | 123 files, 952 tests pass; `tsc` clean; ESLint 0 errors, 4 warnings (2 mine, in a test helper) |
| Compose smoke (sign in → save → open Đã lưu → restart app → read again) | 8 rows Pass at `929d0c2` |

Evidence with ID, date, SHA and actual results: `docs/test/080-bookmark-smoke.md`. Screenshots: `docs/assets/screenshots/080-compose-smoke/`.

### Not done (see `docs/management/reports/sprint-05/scrum-99-bookmarks-collections.md`)
- FR-021: the bulk-removal confirmation does not state the number of affected collections.
- FR-008: Undo of "remove from this collection" is not position-exact (Undo of unsave is).
- FR-026: per-collection picker for 030 needs a port extension (TA-3).
- NFR-001 measurement and `ReadQueryCountIT`; accessibility tool check; tests for suspended account, session expiry while saving, collection deleted elsewhere.
- Open questions TA-1 … TA-7 (default list name, schema delta, detail-page owner, moderation hard-delete, and so on).

### For the reviewer
- `CollectionService.lockDefault` and `SavedRecipeService.setCollections` (lock order, atomicity, the invariant that every collection item is also in Đã lưu).
- `V502__collections.sql` against `data-model.md`.
- The default list name ("Đã lưu" vs "Yêu thích").
