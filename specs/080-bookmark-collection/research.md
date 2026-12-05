# Research & Decisions: Recipe Bookmarks & Custom Collections (080)

**Feature**: [spec.md](spec.md) | **Plan**: [plan.md](plan.md) | **Date**: 2026-12-05 | **Jira**: SCRUM-99

Each decision lists what was checked in the repository on `origin/main` (`da8ed04`) and in PR #123 (`feature/100-admin-moderation`)
on 2026-12-05. Anything that needs a ruling from the TA is collected in section 3 and is **not** decided here.

---

## 1. Decisions

### R1 — Default list: one row in `collections` with `is_default = true`
- **Decision**: "Đã lưu" is a normal `collections` row per user with `is_default = true`; a recipe is *saved* exactly when it has a
  `collection_recipes` row in that list. Every other collection holds a subset (spec FR-005).
- **Why**: `full-schema.md` §4.2 already defines `collections.is_default` and `UNIQUE (user_id) WHERE is_default`. No second table.
- **Alternative rejected**: a separate `bookmarks` table — it would break "Yêu thích = bookmark" in the schema doc and double the code.

### R2 — The default list is created lazily
- **Decision**: created the first time the user lists collections or saves something (`CollectionService.defaultFor(userId)`:
  `INSERT … ON CONFLICT DO NOTHING` on `uq_collections_default`, then `SELECT`). Nothing is added to registration.
- **Why**: spec Assumptions already say existing accounts get it on first use, so lazy creation is needed anyway; a second path at
  registration would touch `com.wikicook.auth` (owned by 010) for no benefit, and the seed/dev users would still need the lazy path.
- **Alternative rejected**: create at registration + backfill in V502 — two code paths, and `INSERT … SELECT FROM users` in a migration
  would write rows for suspended/deleted users.

### R3 — Per-user serialisation by locking the default row
- **Decision**: every mutating operation calls `defaultFor(userId)` and then `SELECT … FOR UPDATE` on that row
  (`CollectionRepository.lockDefault`) at the start of its transaction.
- **Why**: limits (1,000 / 500 / 50), "item in a collection ⇒ item in Đã lưu" and idempotent double taps are all read-then-write checks.
  A per-user lock makes them safe with 1 simple rule and costs nothing at 100 concurrent users (one user's requests are serial anyway).
- **Alternative rejected**: optimistic versioning or `SERIALIZABLE` — retries leak into the API and the tests.

### R4 — The invariant lives in the service, proven by tests
- **Decision**: no trigger. `SavedRecipeService` is the only writer of `collection_recipes`; adding to a collection first adds to the
  default list, removing from the default list deletes the recipe from all of the user's collections in the same transaction.
  `InvariantIT` asserts SC-008 after every operation of a random sequence.
- **Why**: a trigger would hide the rule from the Java code and make `restore` (R9) awkward.

### R5 — Name snapshot `collection_recipes.recipe_name`
- **Decision**: V502 adds `recipe_name VARCHAR(100) NOT NULL` (copied from `recipes.title` when the item is created) — spec Key Entity
  "Collection Item" and FR-020 ("name as it was when saved"). Unavailable items show this column and never join to the live title/photo.
- **Why**: `full-schema.md` lists no such column. It is a **schema delta** (see TA-2).

### R6 — Availability = `recipes.status = 'PUBLISHED'`
- **Decision**: an item is *available* iff its recipe is `PUBLISHED`; anything else (ARCHIVED, and defensively every other status) is
  *unavailable* and returned as `{available:false, recipeName}` with no photo and no link.
- **Why**: #123 never deletes a recipe: `AdminAccountBanListener` and the moderation use cases move recipes to `ARCHIVED` / `REJECTED`
  (`integration.md` §2.2), and only reviews / cooksnaps are hard-deleted (`CommunityModerationFacade`). `collection_recipes.recipe_id`
  is `ON DELETE CASCADE`, so a hard delete would remove the item — see TA-6.
- Restored recipes (`PUBLISHED` again) show normally with no action, because nothing is copied.

### R7 — Explicit SQL for the whole module
- **Decision**: all three repositories use `NamedParameterJdbcTemplate` (row locks `FOR UPDATE`, `ON CONFLICT DO NOTHING`, `DELETE … RETURNING` and
  bulk deletes are the substance of R3/R4/R10, and `recipes` has no entity beyond the 070 stub). Card data for a page of items is one query (`CollectionReadRepository`) joining `recipes` and the `COVER` row of `recipe_media`, the same
  expression `JdbcRecipeSummaryAdapter` already uses (`COALESCE(storage_key, external_url)`), so the module does **not** import another
  module's `repository` or `domain` (C4 L3 rule used by #123).
- **Why**: the `recipe` module on `main` has only the `Recipe` entity (060 is PR #129, not merged), so there is no facade to call yet.

### R8 — `CollectionRecipePort` is implemented, not duplicated
- **Found**: `com.wikicook.mealplan.port.CollectionRecipePort#savedRecipeIds(long userId)`, default no-op bean in `DefaultPortsConfig`
  (`@ConditionalOnMissingBean`), used by `PickerService` for scope `COLLECTIONS`.
- **Decision**: `com.wikicook.collection.port.CollectionRecipePortAdapter` implements it with the items of the user's default list
  (every saved recipe, FR-005); `PickerService` already filters to published recipes, so unavailable items are never offered (FR-026).
  The adapter is a normal `@Component`; `DefaultPortsConfig` backs off by itself. `CollectionPortWiringIT` proves it.
  No new port, no second interface.
- **Gap**: FR-026 also asks for *per-collection*, paged, searchable access. The existing port returns one set for the whole user
  → TA-3 (it is a 030 contract change, not decided here).

### R9 — Undo is a server-side restore
- **Decision**: `DELETE /saved-recipes/{recipeId}` returns a **snapshot** (`savedAt` and, for each collection, `collectionId` + `addedAt`);
  `POST /saved-recipes/{recipeId}/restore` takes the same body and puts the rows back with those timestamps, so positions are the
  original ones (FR-008). It bypasses the PUBLISHED check (FR-009 exception) but not the limits (Edge Case "Undo would exceed a limit").
- **Alternative rejected**: client re-sends PUT calls — loses `added_at` order and is not atomic.

### R10 — Atomic membership change for the dialog
- **Decision**: `PUT /saved-recipes/{recipeId}/collections {collectionIds:[…]}` sets the full set for one recipe in one transaction
  (FR-013). Unknown / foreign ids → 404 for the whole request. Empty set keeps the recipe in Đã lưu.

### R11 — Errors
- RFC 7807 `ProblemDetail` with `code` property, advice scoped to `com.wikicook.collection` with `@Order(HIGHEST_PRECEDENCE)` — the same
  shape as `AdminExceptionHandler` (#123) and `GlobalExceptionHandler` (`code`). Codes in [contracts/openapi.yaml](contracts/openapi.yaml):
  `COLLECTION_NOT_FOUND` 404 (also for another user's collection, FR-003), `RECIPE_NOT_FOUND` 404, `RECIPE_UNAVAILABLE` 422,
  `COLLECTION_NAME_DUPLICATE` 409, `COLLECTION_NAME_INVALID` 400, `DEFAULT_COLLECTION_IMMUTABLE` 409, `COLLECTION_LIMIT_REACHED` 422,
  `SAVED_LIST_FULL` 422, `COLLECTION_FULL` 422, `VALIDATION_ERROR` 400. Auth errors (401/403) come from 010 untouched.
- Method security: `@PreAuthorize`-free; every endpoint needs an authenticated, **active** Member+ (FR-001) which the existing security
  chain already enforces for `/api/v1/**` non-public routes. No route is added to `PublicRoutes`.

### R12 — Naming rules
- Trim, 1–50 characters, unique per user ignoring case (`lower(btrim(name))`), "Đã lưu" is reserved (the default row is in the same
  index so no special case is needed). `<`, `>`, emoji accepted and returned as plain text (NFR-003): the API never renders HTML.

### R13 — Frontend integration
- **Cards**: `shared/ui/RecipeCard.tsx` gets one optional prop `actions?: ReactNode` rendered top-right of the photo. `features/search`
  passes `<RecipeSaveButton recipeId>` in 2 places (`ResultsList`, `HomePage`): a 1-line change each, no search flow touched.
  Saved state for a page of cards comes from **one** `GET /saved-recipes/status?recipeIds=…` call (no N+1).
- **Detail page**: `/recipes/:id` on `main` renders `RecipeReviewsPage`; the real detail page is split from #119 (draft, not merged). The
  feature exports `RecipeSaveControl` (button + "Đã lưu · trong N bộ sưu tập" line + dialog) so the page owner mounts it in one line → TA-4.
- **Guest**: button → `/login?redirect=<current path>?saveRecipe=<id>`; on return the control sees `saveRecipe` while signed in, saves once, and
  removes the parameter (FR-004 / US1-6). No change to 010.
- **Offline**: `navigator.onLine === false` fails at once with the offline string kept in `strings.vi.ts` (FR-024; same wording as the meal planner, not a shared component); list pages show it with "Thử lại".
- **Tests**: Vitest + Testing Library + MSW handlers in `src/mocks/handlers/collections.ts` (used by tests and by `npm run dev` when the API is absent).

### R14 — Migration number
- `V502__collections.sql` is free on `origin/main` (V501 is the last) and PR #123 added `V503__admin.sql` only. `application.yml` has
  `spring.flyway.out-of-order: true`, so a database that already ran V503 still applies V502. Clean install (V001…V503) and upgrade
  from V501 are both covered by `CollectionsMigrationIT`. If #123 merges first nothing changes; V502 must **not** be renumbered.

---

## 2. Cross-check with PR #123 (admin / publish events)

| Topic | #123 | 080 |
|---|---|---|
| Package layout | `com.wikicook.admin.{controller,service,repository,domain,dto,exception,listener}` | `com.wikicook.collection.{controller,service,repository,domain,dto,exception,port}` |
| Cross-module calls | only through `*.api` facades / events / `common` | none outward; one inward port (`mealplan.port.CollectionRecipePort`) |
| Route prefix | `/api/v1/admin/**` | `/api/v1/collections/**`, `/api/v1/saved-recipes/**` (no overlap with `/api/v1/recipes/**` of 060/#129) |
| Error body | `ProblemDetail` + `code` | same; codes do not collide (`COLLECTION_*`, `SAVED_*`, `RECIPE_*`) |
| Recipe lifecycle | moderation/ban → `ARCHIVED`/`REJECTED`, `RecipeArchivedEvent` | read the status; **no listener needed**, items stay (FR-020) |
| Migration | `V503__admin.sql` | `V502__collections.sql`; no table or column in common |
| Account deletion | cascade from `users` | `collections.user_id ON DELETE CASCADE` |

`RecipeArchivedEvent` is deliberately **not** consumed: nothing has to be updated when a recipe is archived, which is what keeps the
saved lists consistent without a listener.

---

## 3. Questions for the TA (not decided here)

| ID | Question | Assumption used until answered |
|---|---|---|
| TA-1 | The assignment and `full-schema.md` call the default list **"Yêu thích"**; the spec (Clarifications 2026-10-18, FR-005) names it **"Đã lưu"** and makes it hold *every* saved recipe. Which name does the demo use? | "Đã lưu" (spec). It is one constant (`CollectionService.DEFAULT_NAME`, `strings.vi.ts`) — switching is a 2-line change. |
| TA-2 | Approve the schema delta against `full-schema.md` §4.2: `collections.name VARCHAR(50)` (was 60), case-insensitive unique index on `(user_id, lower(btrim(name)))`, new `collection_recipes.recipe_name`. | Applied in V502 and in `full-schema.md` (same PR). |
| TA-3 | FR-026 wants the picker to page/search **inside one collection**, but `CollectionRecipePort` returns one id set for the whole user. Should 030 add `collectionId` to the port (030 owner), or is "all saved" enough for Sprint 5? | Port unchanged: scope "From my collections" = every saved recipe. |
| TA-4 | Where does the save control mount on the detail page? `/recipes/:id` is still `RecipeReviewsPage` on `main`; the real page comes from #119. | `RecipeSaveControl` is exported; mounted in the header of `RecipeReviewsPage` only as a stop-gap (1 line) and moved by the page owner. |
| TA-5 | Which of these may be cut if the 08/12 freeze is at risk (the team may not decide this silently): Undo/restore (FR-008), "Bỏ tất cả món không còn khả dụng" (FR-021), guest save completion (FR-004), 4-photo previews (FR-017), offline message (FR-024/025)? | All are in `tasks.md`; the ones not finished are listed in `sprint-05-report.md` as not done. |
| TA-6 | Confirm with 100/060: a moderator or an author never **hard-deletes** a PUBLISHED recipe (only DRAFT/REJECTED), otherwise `ON DELETE CASCADE` silently removes saved items. | Confirmed for #123 by reading `integration.md`/`AdminAccountBanListener`; 060 (#129) not re-checked. |
| TA-7 | `users.status` SUSPENDED: should the saved list endpoints answer 403 (010 chain) — assumed yes, no 080 code. | Handled by 010. |
