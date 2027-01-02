---
description: "Task list for 060 Recipe Editor, F-06 basic (Sprint 4 week 7)"
---

# Tasks: Recipe Creation Wizard (week 7) & Recipe Detail Page

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: _(pending)_ | Edited by: _(pending)_*

**Input**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md), [data-model.md](data-model.md),
[contracts/openapi.yaml](contracts/openapi.yaml), [contracts/integration.md](contracts/integration.md), [quickstart.md](quickstart.md)

**Tests**: Required (constitution II); test task first in every group.

**Scope**: week 7 only (research.md "Week 7 scope"). Week 9 tasks are added to this file later.

**Owners** (Jira keys pending):

- **[BE]** = Claude Code — migrations, seed, `com.wikicook.recipe`, compose volume. Branch `feat/060-recipe-backend`.
- **[FE]** = Gemini (Antigravity) — `src/frontend/src/features/recipe-editor/`, `src/frontend/src/features/recipe-detail/`,
  `src/frontend/src/mocks/handlers/recipe.ts`. Branch `feat/060-recipe-frontend`. Works on MSW mocks from the
  contract `examples`; uses the browser mock mode created by 020 T002.

> **09/12 branch follow-up:** T021 is now on main through PR #166. See the dated T030 follow-up at the end for this branch; earlier reconciliation/handoff tables and the T021 pre-merge note remain historical snapshots. T030 implementation evidence does not close its assigned-review or final release gates.

## Reconciliation snapshot (08/12/2026)

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Mai Văn Hiển (MaiHien3507), PR #154 review 08/12/2026 | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Baseline is `main @ 1608215`. A task is checked only when its source file and its test exist on main. Backend 060 came with PR #129 (drafts, submit that needs a verified email and returns 403 `EMAIL_NOT_VERIFIED`, `PENDING` status, resubmit from `REVISION_REQUESTED`, withdraw, cover upload, `GET /api/v1/recipes/{id}`). PR #128 added the wizard, draft autosave/recovery and My Recipes. PR #147 recorded the acceptance run on merged main (`docs/test/scrum-94-review-response.md`). Earlier ticks (T020, T022–T026, T028, T031, T032, T034) were checked again and kept.

| Tasks | Evidence and remaining work |
| --- | --- |
| T001, T002, T006–T014 | Newly checked. `com.wikicook.recipe` has `controller/domain/dto/repository/service/storage`. `V205__recipe_client_draft_id.sql` and `R__seed_recipe_taxonomy.sql` are tested by `RecipeSchemaMigrationIT`. Entities and repositories are tested by `RecipeRepositoryIT`, plus `RecipeFixtures`. These classes have their own tests: `QuantityParser`, `VideoLinkParser`, `RecipeValidator`, `RecipeExceptionHandler` and `EditorOptionsController` (`EditorOptionsControllerIT`). T002 differs from the plan: the media volume is mounted at `/var/lib/wikicook/media`. |
| T015–T019 | Newly checked. Each task's classes and tests exist: `IngredientSuggestIT`, `ProposedIngredientServiceTest`, `RecipeDraftControllerIT`, `ImageTypeSnifferTest` + `CoverUploadIT` (413/415/replace/cache) and `RecipeLifecycleServiceTest` (submit, 422, idempotent, transitions, draft/submit limits, resubmit from `REVISION_REQUESTED`). `unverifiedAuthorSavesButCannotSubmit` covers the email gate. |
| T029, T033, T035, T036 | Newly checked. `RecipeDraftControllerIT` has `staleVersionConflict`, `sameContentStaleVersionIsOk`, `lastWizardStepRestored` and `cannotEditPending`. `RecipeLifecycleServiceTest` covers withdraw. `RecipeDetailControllerIT` and `MyRecipesControllerIT` cover the detail and My Recipes endpoints. |
| T040 | Newly checked. There is no `CoverUpload.tsx` (actual: `recipe-editor/api.ts` uses `api.upload()`). Real-API e2e passed on main-only backends on 05/12 and 07/12. |
| T003–T005, T021, T027, T030 | Open. These are partial: the MSW surface has no detail mock, there are no `recipe-detail` types and no `strings.vi.ts`, there is no `draftDocument.ts` round-trip test, `RecipeReview.tsx` does not reuse reader components yet, and the local-newer/server recovery comparison is not yet accepted. |
| T037, T038, T041 | Open. There is no public Recipe Detail page on main. It is in open PR #119, and `/recipes/:id` currently shows 070 reviews. |
| T039 | Checked after review of #154. `wikicook-app/pom.xml` has a PACKAGE rule for `com.wikicook.recipe.service` with LINE and BRANCH ≥ 0.70 (`1df1cd2`, 09/11/2026). |
| T042 | Open on 08/12. Done on 25/12/2026, results in `docs/test/scrum-93-t042-2026-12-25.md`. |

Not in this week-7 task list and not built on main: editing a published recipe (revision), archive/restore/delete, step photos (`StepInput` has no image field, and the detail DTO only reads step images), and the full detail page with its blocks from other features. These need week-9 tasks.

Counts after this pass: 10 → 32 checked and 32 → 10 open (42 tasks).

## Format: `[ID] [P?] [Story] [Owner] Description`

---

## Phase 1: Setup

- [x] T001 [BE] Create package skeleton `com.wikicook.recipe` (`controller`, `domain`, `dto`, `repository`, `service`, `storage`) in `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/`
- [x] T002 [BE] Add volume `media` mounted at `/data/media` and env `WIKICOOK_MEDIA_DIR=/data/media` to the `app` service in `src/backend/docker-compose.yml`; property `wikicook.media.dir` (default `${java.io.tmpdir}/wikicook-media`) in `src/backend/wikicook-app/src/main/resources/application.yml`; `spring.servlet.multipart.max-file-size=5MB`, `max-request-size=6MB` *(actual: the compose volume is mounted at `/var/lib/wikicook/media` with `WIKICOOK_MEDIA_DIR=/var/lib/wikicook/media`, shared with 011 avatars; `wikicook.media.dir` and the 5MB/6MB multipart limits are in `application.yml`.)*
- [x] T003 [P] [FE] Complete the 060 mock surface in actual `src/frontend/src/mocks/handlers/recipe.ts`, shared `recipe-fixtures.ts` and `recipe-detail-fixtures.ts`. All 10 contract paths / 11 operations are registered, including numeric `GET /recipes/{id}` (public example 101, hidden/missing 404) and public media GET. Seeded drafts belong to one explicit owner; draft/save/submit/409/422 remain on the shared store. `__tests__/recipe-detail.test.ts` covers access, DTO conversion, MSW registration and 020 route boundaries. **11/12 branch implementation/verification only**; see the dated follow-up and [T003 report](../../docs/test/scrum-94-t003-2026-12-11.md). Existing tests use `server.use(...recipeEditorHandlers(...))`; browser mock uses `vite.mock-api.ts`, so no unused `handlers/index.ts` is added. Duy review/merge and RC acceptance remain pending.
- [x] T004 [P] [FE] Create TypeScript types for `RecipeDraft`, `RecipeDraftInput`, `IngredientRow`, `StepInput`, `Issue`, `EditorOptions`, `IngredientSuggestion`, `RecipeDetail`, `MyRecipeCard` in `src/frontend/src/features/recipe-editor/types.ts` and `src/frontend/src/features/recipe-detail/types.ts` *(Implemented/verified on `fix/SCRUM-94-recipe-dto-types-t004`, 11/12/2026: shared API types, compatibility UI aliases and nullable draft/detail rendering; see the dated T004 evidence below. Duy review, merge and RC acceptance remain pending.)*
- [x] T005 [P] [FE] Create string stores (step names "Thông tin chung", "Nguyên liệu", "Dụng cụ", "Các bước", "Video", "Xem lại"; "Lưu nháp", "Tiếp", "Quay lại", "Gửi duyệt", "Đã lưu lúc {hh:mm}", "Đang lưu…", "Ngoại tuyến — đã lưu trên máy này", "Mới — chờ duyệt", one message per `Issue.code`) in `src/frontend/src/features/recipe-editor/strings.vi.ts` and `src/frontend/src/features/recipe-detail/strings.vi.ts` *(Implemented on 13/12/2026. See the T005 verification below.)*

---

## Phase 2: Foundational

- [x] T006 [BE] Write `RecipeSchemaMigrationIT`: `V205` adds `recipes.client_draft_id` with unique `(author_id, client_draft_id)`; `R__seed_recipe_taxonomy` creates `METHOD`, `EQUIPMENT`, `TAG` rows and the cuisines of data-model §1, and running it twice changes nothing, in `src/backend/wikicook-app/src/test/java/com/wikicook/recipe/repository/RecipeSchemaMigrationIT.java`
- [x] T007 [BE] Create `V205__recipe_client_draft_id.sql` and `R__seed_recipe_taxonomy.sql` (all inserts `ON CONFLICT DO NOTHING`) in `src/backend/wikicook-db/src/main/resources/db/migration/`
- [x] T008 [BE] Create JPA entities and enums of data-model §2 (`Recipe` with `@Version version`, `totalTimeMinutes` `insertable = false, updatable = false`, no mapping of `search_vector`; children by `recipeId`) and Spring Data repositories in `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/domain/` and `…/recipe/repository/`
- [x] T009 [P] [BE] Write `RecipeFixtures` (lookups, ingredients, a PUBLISHED imported recipe with `source_name`, a DRAFT of user 1) in `src/backend/wikicook-app/src/test/java/com/wikicook/recipe/support/RecipeFixtures.java`
- [x] T010 [P] [BE] Write `QuantityParserTest` ("1/2" → 0.5, "0,5" → 0.5, "0.5", "1 1/2" → 1.5, "2" → 2; "0", "-1", "abc", "1/0" → invalid; empty → null, valid only when the unit has `requires_quantity = false`), then implement `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/service/QuantityParser.java`
- [x] T011 [P] [BE] Write `VideoLinkParserTest` (accepts `youtube.com/watch?v=`, `m.youtube.com`, `youtu.be/`, `youtube.com/shorts/`, `tiktok.com/@user/video/<digits>`; returns normalized URL + platform; refuses vimeo, facebook, `javascript:`, http-only lookalike hosts), then implement `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/service/VideoLinkParser.java`
- [x] T012 [BE] Write `RecipeValidatorTest` — save level: lengths (title ≤ 100, description ≤ 500, note ≤ 100, step content ≤ 1000, group ≤ 60), ranges (times 0..1440, servings 1..50, timer 10..86400), ≤ 50 ingredients, ≤ 30 steps, ≤ 10 tags, ids must exist with the right `tags.kind` and be active, exactly one of `ingredientId`/`proposedName`; submit level: title 5..100, cover, cuisine, category, ≥ 1 method, difficulty, prep and cook time, total > 0, servings, ≥ 1 ingredient with unit and valid quantity, ≥ 1 step with content; `DUPLICATE_INGREDIENT` (same ingredient twice in one group) is a warning; each issue has the wizard `step` that fixes it — then implement `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/service/RecipeValidator.java`
- [x] T013 [BE] Implement `RecipeExceptionHandler` (ProblemDetail with `code`: `NOT_FOUND`, `VALIDATION_ERROR` + `issues`, `VERSION_CONFLICT` + `current`, `NOT_EDITABLE`, `INVALID_TRANSITION`, `INCOMPLETE` + `issues`, `DRAFT_LIMIT`, `SUBMIT_LIMIT` + `retryAt`, `FILE_TOO_LARGE`, `UNSUPPORTED_MEDIA_TYPE`; never a stack trace) scoped to `com.wikicook.recipe` controllers, in `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/controller/RecipeExceptionHandler.java`
- [x] T014 [P] [BE] Write `EditorOptionsControllerIT`, then implement `LookupQueryRepository` and `GET /api/v1/recipes/editor/options` (active rows, `position, name` order, units with `requiresQuantity`)

---

## Phase 3: User Story 1 — Wizard and submit (P1) 🎯 MVP

**Independent test**: quickstart §3 checks 1, 2, 4–8; UI walkthrough steps 1–5.

- [x] T015 [US1] [BE] Write `IngredientSuggestIT` (`hanh la` → "Hành lá" first; prefix matches before trigram matches; at most 10; other users' PROPOSED rows hidden, own PROPOSED rows shown with `proposed = true`), then implement `IngredientCatalogRepository.suggest` and `IngredientSuggestController` (`GET /api/v1/ingredients/suggest`)
- [x] T016 [US1] [BE] Write `ProposedIngredientServiceTest` (name matching an APPROVED ingredient after `f_unaccent(lower(trim()))` → that ingredient; author's existing PROPOSED row reused; else new row `status = 'PROPOSED'`, `kind = 'OTHER'`, `proposed_by = author`), then implement `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/service/ProposedIngredientService.java`
- [x] T017 [US1] [BE] Write `RecipeDraftControllerIT`: `createTwiceSameId` (201 then 200, same id); `saveIncompleteDraft` (200, `issues` non-empty); `keepsGroupsAndOrder`; `getDraftReturnsIssues`; `otherUserGets404` — then implement `RecipeDraftService` (create, load, save replacing children in one transaction, positions from array order, quantity parsed into `quantity` + `amount_text`) and `RecipeDraftController` (`POST /api/v1/recipes`, `GET`/`PUT /api/v1/recipes/{id}/draft`), DTOs in `…/recipe/dto/`
- [x] T018 [US1] [BE] Write `ImageTypeSnifferTest` (JPEG `FF D8 FF`, PNG `89 50 4E 47 0D 0A 1A 0A`, WebP `RIFF????WEBP`; a text file named `.jpg` refused) and `CoverUploadIT` (> 5 MB → 413, wrong type → 415, valid → 200 and one `COVER` row with `storage_key`, replacing deletes the old file), then implement `storage/ImageTypeSniffer`, `storage/MediaStorage`, `storage/LocalMediaStorage`, `service/CoverImageService`, `POST /api/v1/recipes/{id}/cover` and `MediaController` (`GET /api/v1/media/{storageKey}`, key pattern `^[0-9a-f-]{36}\.(jpg|png|webp)$`, `Cache-Control: public, max-age=31536000, immutable`)
- [x] T019 [US1] [BE] Write `RecipeLifecycleServiceTest`: `submitCompleteMovesToPending` (sets `submitted_at`, history row `DRAFT → PENDING` with `actor_id`); `submitIncompleteReturnsIssues` (422); `submitTwice` (second call 200, no second history row); `refusesOtherTransitions` (409 `INVALID_TRANSITION`); `draftLimit` (21st draft → 409); `submitLimit` (11th in 24 h → 429 with `retryAt`) — then implement `RecipeLifecycleService` and `POST /api/v1/recipes/{id}/submit`
- [x] T020 [P] [US1] [FE] Validate quantity and YouTube/TikTok links in `recipe-editor/model.ts`. `__tests__/model.test.ts` covers fractions, decimal commas, unit-dependent quantities, accepted links, lookalikes, unsafe schemes, and the two canonical embed URLs.
- [x] T021 [P] [US1] [FE] Write `draftDocument.test.ts` first (empty document; move row up/down; move row to a group; reorder groups; positions are array order; convert between `RecipeDraft` and `RecipeDraftInput`), then implement `src/frontend/src/features/recipe-editor/lib/draftDocument.ts` *(09/12/2026: implemented/tested on branch `test/SCRUM-94-draft-document`, based on main `4fc9622`; 19 document tests plus a preview-order regression. Actual API input type is `DraftInput` in `model.ts`. Assigned review/merge pending; this tick describes this branch, not a main or Jira completion claim.)*
- [x] T022 [US1] [FE] Implement the six-step wizard in `recipe-editor/RecipeWizardPage.tsx`. Use a UUID for creation, replace the URL with `/recipes/:id/edit` after saving, show field-level validation when moving forward, and allow backward navigation through the progress bar. Verified against the mock API.
- [x] T023 [US1] [FE] General fields/options and 100/500-character counters in `WizardFields.tsx`; cover MIME/5 MB validation, retained-file retry for network/5xx and discarded rejected files for 413/415. Evidence: `WizardFields.test.tsx`, `RecipeWizardPage.test.tsx`, `useRecipeDraft.test.ts` and the live API journey. The originally planned per-component files were consolidated; this status records verified behavior, not a rewritten test-first history.
- [x] T024 [US1] [FE] Implement ingredient search, explicit proposals with a pending badge, editable groups and group/row reordering in `recipe-editor/WizardFields.tsx`. Keep duplicate warnings non-blocking. `RecipeWizardPage.test.tsx` verifies accent-insensitive suggestions, proposals, grouping, quantities and order.
- [x] T025 [P] [US1] [FE] Equipment multi-select and ordered/deletable cooking steps in `WizardFields.tsx`, 1000-character counter, 1–30 step limit and minute/second timer bounded to 10 s–24 h. Evidence: `WizardFields.test.tsx`, `RecipeWizardPage.test.tsx`, contract validation and browser flows. Step photos remain a separate contract/implementation gap.
- [x] T026 [P] [US1] [FE] Implement video validation and sandboxed, playback-only YouTube/TikTok embeds in `recipe-editor/WizardFields.tsx`. `RecipeWizardPage.test.tsx` and `model.test.ts` cover valid and invalid links and the iframe attributes.
- [x] T027 [US1] [FE] Implement the review step in actual `recipe-editor/RecipeReview.tsx`, reusing reader `IngredientGroups`, `StepList` and `VideoPlayer`. `__tests__/StepReview.test.tsx` was added before this refactor and compares preview/reader ingredients, quantities, steps, safe video and issue links. Existing `RecipeWizardPage.test.tsx` keeps confirmation/cancel, one submit on double click, read-only `PENDING` and returned 422 coverage. **11/12 branch implementation/verification only**: see the dated follow-up and [T027 report](../../docs/test/scrum-94-t027-2026-12-11.md); Duy review/merge and final RC acceptance remain pending. The originally planned `components/StepReview.tsx` filename is not introduced as a duplicate.
- [x] T028 [US1] [FE] Register protected routes `/recipes/new`, `/recipes/:id/edit` and `/me/recipes` in `src/frontend/src/app/routes.tsx`. Link the header and both account entry points to 060 in mock, dev and production builds.

**Checkpoint**: create → fill → submit works on mocks (FE) and through Swagger (BE).

---

## Phase 4: User Story 2 — Never lose work (P1)

**Independent test**: quickstart §3 check 3; UI walkthrough steps 6–7.

- [x] T029 [US2] [BE] Extend `RecipeDraftControllerIT` with `staleVersionConflict` (409 `VERSION_CONFLICT` with `current`), `sameContentStaleVersionIsOk` (200, research R3), `lastWizardStepRestored`
- [x] T030 [US2] [FE] Verify manual save, step-change save and autosave after 30 seconds of unsaved changes. Show “Đang lưu…” then “Đã lưu lúc hh:mm”. Keep unsynced changes locally on network failure (“Ngoại tuyến — đã lưu trên máy này”) and retry on reconnect or after reauthentication. On success, keep a clean checkpoint for this account. Clear the dirty flag only when no newer edits or pending cover remain. When reopening a dirty draft with a server ID, compare both copies and let the user choose before writing. See `useRecipeDraft.ts`, `recovery.ts` and the [13/12 acceptance record](#t030-acceptance).
- [x] T031 [P] [US2] [FE] Reuse the auth `useUnsavedChangesBlocker` and `UnsavedChangesDialog` in the editor. `RecipeWizardPage.test.tsx` checks both the browser unload warning and the router guard before and after save.
- [x] T032 [P] [US2] [FE] Show both titles and update times after a 409 `VERSION_CONFLICT`. Keeping local edits retries with the server version. Choosing the server copy restores it. Both branches are covered in `RecipeWizardPage.test.tsx`.

---

## Phase 5: User Story 3 (week 7 part) — Withdraw, no editing while pending

- [x] T033 [US3] [BE] Extend `RecipeLifecycleServiceTest` with `withdraw` (PENDING → DRAFT, history row, idempotent when already DRAFT) and `RecipeDraftControllerIT.cannotEditPending` (409 `NOT_EDITABLE`), then implement `POST /api/v1/recipes/{id}/withdraw`
- [x] T034 [US3] [FE] PENDING is read-only with "Rút lại để sửa" on the editor and card. `api.withdraw()` returns DRAFT and re-enables editing; contract/component tests and `e2e/recipe-editor-live.spec.ts` verify it against backend #129 + #123.

---

## Phase 6: Recipe detail page (supports 020, 030, 040, 050, 070, 080, 090)

**Independent test**: quickstart §3 checks 10, 12; UI walkthrough step 8.

- [x] T035 [BE] Write `RecipeDetailControllerIT`: `publishedForGuest` (no header → 200, `isOwner = false`, `source` present for imported recipes); `draftHiddenFromOthers` (404, same body as a missing id); `draftVisibleToAuthor`; `groupsIngredients` (ungrouped first as `name = null`, then groups in first-appearance order); `ratingNullWithoutReviews` — then implement `RecipeDetailService`, `RecipeDetailDto`, `RecipeDetailController` (`GET /api/v1/recipes/{id}`; viewer through `SearchViewerPort` of 020 so guests are allowed)
- [x] T036 [BE] Write `MyRecipesControllerIT` (only the caller's recipes; `updated_at DESC`; 20 per page; `counts` has every status key, 0 when empty; `lastMessage` = latest history message), then implement `MyRecipesService` and `GET /api/v1/me/recipes`
- [x] T037 [FE] Write `RecipeDetailPage.test.tsx` first (loading / error with "Thử lại" / 404 "Công thức này không còn tồn tại" / data; header with cover, title, times, difficulty, servings, rating or "Chưa có đánh giá"; ingredient groups; steps with timer chips; video embed; `SourceCredit` "Nguồn: angingon.com" linking `source.url` with `rel="noopener noreferrer"`; all user text rendered as text), then implement `src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.tsx` and its components following `NU01-Detail.dc.html` (mobile) and `W-NU01-Detail.dc.html` (desktop)
- [x] T038 [FE] Add `BlockSlot` placeholders on the detail page for blocks owned by others (nutrition 090, reviews 070, save 080, add-to-plan 030, shopping list 040 — mount the existing `RecipeIngredientsPanel` from `features/shopping-list`, cooking mode 050) with a short comment naming the owner; register route `/recipes/:id`
  - Note (2026-11-24): 070 reviews, 030 add-to-plan, 040 ingredients panel and the 050 "Bắt đầu nấu" link are mounted; 080 save and 090 nutrition slots render nothing until those blocks exist.
  - Note (2026-12-09, PR #119 review): the 080 slot now mounts `RecipeSaveControl` for published recipes (save/unsave, collections, guest sign-in return) and the `RecipeReviewsPage` stop-gap is deleted. The page ignores a response for a recipe the user already left. T037's reader renders each ingredient group under its heading with row notes, and the equipment. `RecipeReviewsPage` is no longer routed. 060 also provides `JdbcRecipeImportAdapter` (the real 040 `RecipeDetailPort`), so the seed adapter backs off.

---

## Phase 7: Polish & Integration

- [x] T039 [P] [BE] Add JaCoCo ≥ 70 % line and branch for `com.wikicook.recipe.service` in `src/backend/wikicook-app/pom.xml` *(Done in `1df1cd2`, 09/11/2026: PACKAGE rule with LINE and BRANCH minimum 0.70, comment "060 T039".)*
- [x] T040 [FE] After `[BE]` is merged: replace the direct `fetch` with hard-coded `X-User-Id: 1` in `components/CoverUpload.tsx` by `api.upload()` from `shared/api/client.ts` (added with 020 T015 / ACT-01, sends `X-Dev-User-Id` and `Authorization`); then run quickstart §4 with `VITE_API_MOCK` unset; report contract mismatches instead of changing the contract *(actual: there is no `CoverUpload.tsx`; `recipe-editor/api.ts` uploads through `api.upload()` from `shared/api/client.ts`. Real-API runs `e2e/recipe-editor-main.spec.ts` and `e2e/recipe-editor-live.spec.ts` are recorded in `docs/test/scrum-94-review-response.md` (05/12 and 07/12).)*
- [x] T041 [P] [FE] Verify responsive 360 CSS px and keyboard operation for the wizard and Recipe Detail. `e2e/recipe-detail.spec.ts` adds seven reader checks (normal/long text and media, import-dialog bounds/focus, keyboard actions, loading, retry and 404), alongside the existing two wizard/My Recipes journeys. Scoped detail CSS fixes long-content/dialog overflow; `RecipeDetailPage.tsx` labels loading and restores focus after retry without stealing initial-load focus. **11/12 branch implementation/verification only**: see the dated follow-up and [T041 report](../../docs/test/scrum-94-t041-2026-12-11.md). Assigned review/merge, physical-device/screen-reader and final RC acceptance remain separate; lint has no new findings.
- [x] T042 [BE] Run quickstart §1–§3 on a clean database and record results in the PR description *(Done 25/12/2026 on `1479de9a`, same code as RC candidate `89d5e8ed`: 12/12 API calls, results in `docs/test/scrum-93-t042-2026-12-25.md`.)*

---

## PA5 frontend handoff (SCRUM-94)

The checked FE tasks above are complete for the mock-backed implementation. The notes below
record progress on the remaining work.

| Tasks | Verified work and remaining acceptance criteria |
| --- | --- |
| T003–T005 | Wizard and My Recipes use the contract types in `model.ts` and dedicated MSW test handlers plus the Vite browser mock. The full 060 mock surface, public Recipe Detail, and centralized Vietnamese strings remain open. |
| T021, T023, T025 | Tests cover ordered payloads, group edits, cover type/size rejection, reordered steps, accessible live counters (100/500/1000/100 characters), minute/second timer entry, and retrying the retained cover after an upload failure. Dedicated round-trip unit tests remain open. Step photos require a contract extension because `StepInput` currently has no image field. Implementation is consolidated in `WizardFields.tsx` and tested in `WizardFields.test.tsx` / `RecipeWizardPage.test.tsx`, rather than the originally planned per-step files. |
| T027 | Review shows recipe metadata, grouped ingredients with notes, step timers, video preview and validation links. Tests verify cancel/confirm, a single submit, the read-only `PENDING` state, and a returned 422. Shared reader components depend on the public Recipe Detail implementation. |
| T030 | Manual save, step-change save, 30-second autosave, and account-scoped recovery are wired. `useRecipeDraft.test.ts` checks the 29/30-second boundary, latest edits, stopping clean/unmounted timers, keeping changes without authentication and retrying after authentication returns. `RecipeWizardPage.test.tsx` covers offline reopen/reconnect and the unsynced badge. Hook/component evidence is complemented by a real API draft/moderation journey; end-to-end expired-session verification with SCRUM-93 remains open. The implementation uses `useRecipeDraft.ts` / `recovery.ts`, retains a clean account-scoped checkpoint after draft synchronization and clears private recovery on terminal/lifecycle events and logout, and still needs the complete local-newer/server comparison acceptance before T030 is closed. |
| T034, T037–T038, T040–T041 | `e2e/recipe-editor.spec.ts` traverses all six wizard steps using the keyboard, checks confirmation focus containment (Tab/Shift+Tab), Escape/restore focus and submit to read-only PENDING. It checks all wizard steps and My Recipes at 360 px against a per-test mock. Withdrawal and an opt-in real API journey now pass against #129 + #123; see `docs/test/scrum-94-review-response.md`. Public Recipe Detail and its integrations/device checks, backend merge coordination and final RC acceptance remain open. The confirmed submit status is `PENDING`; the old Jira wording `PENDING_REVIEW` is obsolete. |

### Independent frontend follow-up — 03/12/2026

- Local `npx vitest run src/features/auth/__tests__/AuthProvider.test.tsx src/features/recipe-editor`: 5 files / 58 tests passed (46 editor tests plus 12 auth tests).
- `npx playwright test e2e/recipe-editor.spec.ts --workers=1`: desktop keyboard and 360 px phone journeys passed with per-test fake APIs. The local run reused installed Chromium 156 through a temporary launch configuration; no backend was exercised.
- Production build passed; full ESLint had zero errors and the two existing Cooking Mode Fast Refresh warnings. ESLint on changed frontend files also passed.
- The broad `npm test` run had 963/964 passing tests; one existing AuthProvider online-recovery expectation failed, then the entire AuthProvider suite passed on the focused rerun above. CI/full-suite stability remains a release gate.
- No backend contract change or RC acceptance is claimed by these results.

## Dependencies & Execution Order

- 020 Phase 2 (T015 ACT-01, T002 mock mode, T013 `SearchViewerPort`) comes before this file's FE / detail tasks.
- BE: T001–T014 → US1 (T015–T019) → US2 (T029) → US3 (T033) → detail (T035–T036) → polish.
- FE: T003–T005 → T020–T021 (pure functions) → T022 → T023–T027 in parallel → T028 → US2 → US3 → detail → T040 after merge.
- Shared files: `src/frontend/src/app/routes.tsx` (020 T027, 060 T028, T038) — FE adds routes in one commit per feature to avoid conflicts; `[FE]` never edits `shared/api/client.ts`.

## Parallel Example

```text
[BE] T006–T014                 ‖ [FE] T003–T005, T020, T021
[BE] T015–T019 (US1 API)       ‖ [FE] T022–T028 (wizard on mocks)
[BE] T029, T033, T035–T036     ‖ [FE] T030–T032, T034, T037–T038
```

## Implementation Strategy

1. MVP = US1: create → fill six steps → submit (T001–T028).
2. US2 data safety (T029–T032) — required before the demo.
3. Detail page (T035–T038) — needed by the CN 15/11 flow "tìm món → xem chi tiết → tạo shopping list".
4. Withdraw (T033–T034), then polish.

### PR #128 requested changes — 04/12/2026

See `docs/test/scrum-94-review-response.md` for the response matrix, backend source SHAs, tests and live-run instructions. Contract codes/field paths, strict mock save validation, domain errors, paused autosave, cover rejection cleanup, remote status refresh, UUID repair, all six tabs, withdraw, privacy cleanup and shared UI primitives have been addressed. RE08/RE09 show real moderation notes; rejected text can be copied to a fresh draft. Remaining unchecked criteria are not claimed complete by this response.

## SCRUM-94 T021 follow-up — 09/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Baseline: main `4fc9622464831208b423b7f9aecd594978723aa3`. Implementation branch: `test/SCRUM-94-draft-document`; no dependency on pending evidence PR #164 or management PR #165. This records source/unit/component/browser-mock verification, not a new real-API run, final RC acceptance or Jira transition.

| Criterion | Implementation and verification |
| --- | --- |
| Empty document / mutable independence | `lib/draftDocument.ts` owns `emptyDraft`, `fromRecipeDraft` and `draftInput`; dedicated tests exercise blank/incomplete data and independent copies of nested arrays/objects. |
| Move row / group / cooking step | Shared `moveRow`, `moveIngredientToGroup`, `moveIngredientGroup` and `ingredientGroups` are used by `WizardFields.tsx`. Tests cover up/down/boundary moves, named/unnamed groups, normalized group names, interleaved groups, stable client keys and preserved quantity/note/timer fields without source mutation. |
| API document round-trip | Actual types remain `RecipeDraft` and `DraftInput` (`model.ts`); no OpenAPI change. Tests serialize through JSON, rebuild an editable document from a response and project it back to the same editable fields/order (allowing the returned version). Server/display/client-only metadata is excluded from the outgoing row/envelope payload; labels remain available for UI rendering. Array order is the position contract. |
| Runtime consumers | `useRecipeDraft.ts` uses the document conversions at the server boundary; existing `model.ts` exports remain compatible. `RecipeReview.tsx` now honors first-appearance group order, including unnamed groups after named ones, instead of sorting unnamed groups first. |
| Test-first evidence | First run: new module import was unresolved before implementation; preview regression failed with Muối before Gừng instead of the selected Gừng/Muối order. After implementation: all 8 recipe-editor suites pass, 102/102 tests (19 new document tests + 1 new preview regression). Existing inline/component behavior is also exercised by the editor suites. |


Validation from `src/frontend`: `npx vitest run src/features/recipe-editor --maxWorkers=2` passed 8 files / 102 tests; `npm run build` passed TypeScript and Vite (20.92 s Vite build, existing large-chunk warning); `npm run lint` returned 0 errors / 2 existing CookingRuntimeProvider warnings. Existing Playwright `e2e/recipe-editor.spec.ts` passed 2/2 desktop/360 px checks in 22.2 s using per-test fake HTTP, not a real API or physical phone. A temporary isolated-port Vite/Playwright config was used because dependencies were linked from the existing cache; its corrected filesystem allowlist served the linked fonts. The first browser run also passed 2/2 but reported font-allowlist warnings; the final rerun is the browser result used here. No complete frontend/backend suite or RC acceptance is claimed.

T021 is implemented on this branch only, awaiting Duy's review/merge. T003–T005, T027, T030, T037–T038, T041–T042 and all unrelated backend/reader/device/live/RC criteria remain unchanged and open as recorded. In particular, T030 local-newer/server comparison and expired-session acceptance are not closed by these conversion tests. No student-independent verification is inferred from Codex tool execution.

## SCRUM-94 T030 follow-up — 09/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Baseline: main `6146583` (T021/#166 already merged). [Dated evidence](../../docs/test/scrum-94-t030-2026-12-09.md) and the source/image manifest identify this uncommitted branch; the old tables above retain their date and do not describe the new run.

| Criterion / actual source | New evidence | Acceptance boundary |
| --- | --- | --- |
| Reopen dirty checkpoint; compare local/server; block writes until choice — `useRecipeDraft.ts`, `RecipeWizardPage.tsx` | 16 new `draftRecovery.test.ts` cases: local/server choice, older/equal/unknown clocks, GET failure/retry after edits, reconnect, clean copy, terminal/404 handling, another 409, in-flight edits and a server ID at the new-draft URL. | No silent PUT or timestamp-based discard. Local choice uses the compared version; a later remote edit still requires 409 resolution. |
| Full shared expiry/client/login return | 4 `RecipeRecovery.test.tsx` HTTP/component cases, including real AuthProvider/shared-client 401 + failed refresh and return from LoginPage. | HTTP is simulated in these four cases; they are not backend execution evidence. |
| Real UI/API recovery and session return | 6/6 Playwright checks (three journeys × desktop/360 px) on production nginx + unchanged main backend/PostgreSQL; server version and clean/dirty state asserted. `UnsavedChangesDialog` stacks above the expiry prompt so navigation confirmation is reachable. | Server session was deliberately revoked, not aged for the full TTL. 360 px is emulation. Synthetic users, no live provider, no final RC/device acceptance. |
| Regression/build | 13 Vitest files / 161 tests passed; production Docker frontend TypeScript/Vite build passed; lint 0 errors / 4 existing warnings. | Targeted frontend checks; no new backend/full-suite/coverage or p95 claim. |

T030 stays **open for Duy's review/merge and storage wording clarification**, despite completed branch code/tests. Successful sync retains the existing clean account-scoped checkpoint; only dirty state is cleared, not the whole copy described in the original task sentence. Pending local covers are discarded on choosing server; existing terminal/logout/account-switch privacy cleanup is preserved. The final RC quickstart remains T042; other FE/backend/reader criteria are unchanged. No Jira status or due date changed.

## SCRUM-94 T027 follow-up — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex implementation/verification assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Baseline main `2497a01d0739e9940b9733c7273e7e913a637184` already includes Recipe Detail from #119, T021/#166 and T030/#168. The 08/12 reconciliation and previous handoff tables above remain dated history, including their former reader dependency; they do not describe current main. This branch is `feature/SCRUM-94-review-preview-t027`.

| Criterion | Actual implementation / verification |
| --- | --- |
| US1 AS8 / FR-012: reader preview | `RecipeReview.tsx` shares `recipe-detail/components/IngredientGroups.tsx`, existing `StepList.tsx` and new `VideoPlayer.tsx`. The reader uses IngredientGroups through its existing shopping-list panel. Group order, duplicate rows, notes, optional flags, proposed names, plain text, step order and timer chips are retained. Preview has no shopping-list/serving controls or public review/bookmark/cooking actions. |
| Reader amounts and editable input | `lib/reviewContent.ts` uses the existing quantity parser rounding and the reader's base-serving scale/format functions. Fractions/comma decimals display as reader amounts without rewriting the original `quantityText`; invalid typed amounts stay visible for correction. Qualitative units have no numeric amount. |
| US1 AS7 / FR-011: video | `recipe-detail/lib/video.ts` is the former strict editor parser, shared by the public detail and editor. Both use one sandboxed player for HTTPS YouTube/TikTok. Preview requires explicit activation and resets activation when URL changes; public reader preserves its lazy iframe. No external playback/provider availability is asserted. |
| Validation and submit | StepReview tests invoke every issue's original step callback, including nonblocking duplicate warnings. Existing wizard tests cover cancelled confirmation, successful `PENDING`, read-only view, a single request after double click and 422 issue navigation. These submit/auth/state implementations are unchanged. |
| Branch completion boundary | T027 is checked for implementation and verification on this branch, not as a claim this source has already merged or Duy accepted it. [Verification report](../../docs/test/scrum-94-t027-2026-12-11.md) identifies the tested source and initial/final runs. |

No API, schema, route, dependency, authentication, draft-recovery policy or backend change. T003–T005, the unresolved T030 storage-policy wording, T041's full public-detail/device acceptance and T042's RC clean-database quickstart are not closed by this change. T004's historical claim that detail types are absent is superseded by #119, but no unrelated checkbox is changed. Component handoff for Hiển/C4 is recorded in the report; no external notification is implied. Canonical plan/tasks and `src/specs/060-recipe-editor/` mirrors are synchronized.

## SCRUM-94 T003 follow-up — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex implementation/verification assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Branch `test/SCRUM-94-recipe-detail-mock-t003` starts from main `2497a01`, independently of T027/#171. Old reconciliation/handoff tables above retain their dates; claims there that Recipe Detail/types are absent have been superseded by #119. No T027 code or unmerged execution report is imported.

| Criterion | Actual implementation / evidence |
| --- | --- |
| Mock paths / registration | `recipeEditorHandlers` registers all 11 operations in the ten-path 060 OpenAPI. Tests explicitly install the factory using `server.use`; the existing Vite plugin uses `handlesRecipeMock`/`createRecipeMock` for browser mock mode. Detail matches digits only and leaves 020 search/featured routes to their own handlers. No additional registry or runtime dependency. |
| Public / private read | Published example 101 equals the entire OpenAPI example. Guest and other-member reads work for PUBLISHED records. Every other RecipeStatus is owner-only; other viewers receive the same 404 problem as a missing record. Authenticated editor APIs still use 401 for guests and 404 for foreign records. |
| One shared owned store | Initial draft fixtures belong only to `initialOwner` (factory default `recipe-test`); MSW passes its configured actor unless an explicit seed owner is supplied. Additional accounts start empty. Generated IDs start above 101 and seeded IDs. Detail reads reflect saved content and current PENDING state without exposing editor envelope fields. |
| DTO / media | Read DTO maps options, numeric quantities/units and typed amountText, ungrouped-first ingredients, notes/optional flags, ordered steps/timers and video platform. Incomplete private records preserve backend nulls. Uploaded cover URLs now use UUID + MIME extension and GET media is public with the contract cache header. Media bytes remain accessible by known key as on the current backend. |
| Verification boundary | New direct/MSW tests and existing editor/detail regressions, actual Vite mock HTTP + Chromium, and existing wizard keyboard/360 px tests are recorded in the [T003 report](../../docs/test/scrum-94-t003-2026-12-11.md). T003's tick describes this branch implementation/verification, not assigned approval or merge. |

This closes the mock-surface implementation gap only. Scenario identity/session and author metadata are synthetic; this does not implement JWT/role enforcement, production magic-byte checks, moderation, reviews or every backend edge behavior. Nullable private title/difficulty expose an existing schema/frontend-type gap, left to T004. Public example/seeded records do not constitute a real release dataset. T004/T005, T027/#171, T030 storage-policy wording, T041 and T042 remain separate. No API contract/backend/product UI/auth/storage policy or Jira dates/status changed. The earlier reports and all other owners' tasks are preserved; plan/tasks mirrors remain byte-identical.

## SCRUM-94 T041 follow-up — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex implementation/verification assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Baseline main `2497a01` includes Recipe Detail through #119. The old dated claim that the detail page is not built is superseded; the older snapshots above remain historical. Branch `test/SCRUM-94-recipe-detail-accessibility-t041` does not import unmerged code from T027/#171 or T003/#172.

| Criterion | Actual implementation / verification |
| --- | --- |
| Reader at 360 px | Normal cover, step image and video bounds; maximum-length unbroken title/description/group/ingredient/note/step/equipment/source strings; document and inner content bounds. Scoped `.wx-detail` wrapping/min-width and modal table/header rules fix the reproduced overflow, without hiding horizontal overflow. |
| Keyboard | Actual Tab/Shift+Tab/Enter/Space reach servings, checklist, save, shopping import and plan controls. Import/plan dialogs trap focus, close with Escape and restore opener focus; importing selected rows uses the chosen servings in the asserted request. |
| Loading / error / 404 | Loading has a named busy status. Retry moves focus to the resulting data/error/not-found heading; initial successful load does not force heading focus. Reader 404 home navigation is exercised by keyboard. |
| Evidence | Seven new Chromium reader cases plus the existing two wizard desktop/360 px cases; relevant unit suites include two new retry-outcome cases and stronger loading/success-focus assertions. [Dated report](../../docs/test/scrum-94-t041-2026-12-11.md) retains interrupted attempts, a complete failing baseline, the corrected Strict Mode retry fixture and final runs. |

T041 is checked for this branch's implementation/verification, not as proof this source already merged, Duy approved it, or a release candidate passed. Fixtures emulate HTTP/media/other feature blocks and an existing fixed browser clock; 360 px is emulation rather than a physical device or assistive-technology audit. No backend/API/owner policy, auth client, wizard or other feature business logic changed. T003/#172, T004/T005, T027/#171, T030 policy and T042 remain separate gates. Canonical/mirror plan/tasks are synchronized, old reports are unchanged and AI-092 records Codex execution rather than a student-independent rerun.

## SCRUM-94 T004 DTO alignment — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Baseline main `2497a01d0739e9940b9733c7273e7e913a637184`; branch `fix/SCRUM-94-recipe-dto-types-t004`. Earlier dated tables are historical snapshots (including their pre-#119 detail-page wording), not the current T004 state.

- `recipe-editor/types.ts` now supplies wire DTO names, shared closed status/difficulty/video unions, options, ingredient/step inputs, issues, draft response and My Recipes card/list. `model.ts` preserves existing UI imports, adds client row identity only to UI state, and keeps the moderation-note enrichment separate from `RecipeDraftDto`. The API boundary uses wire request/response types; existing local state remains compatible.
- `recipe-detail/types.ts` shares those unions; `title` and `difficulty` can be null on a private incomplete draft. The page uses presentation-only title/difficulty labels in the heading, breadcrumb, cover, video and integration props. It does not overwrite API data or assign EASY. Editor controls and save projection preserve null general fields and qualitative quantity.
- Canonical/mirrored OpenAPI nullability now follows existing Java DTO/service behavior for detail title/difficulty/times/servings, ingredient quantity/name and nullable input optional flag (response flag is boolean). No backend runtime or visibility rule changed.
- Verification: 12 Vitest files / 150 tests passed; 6 isolated HTTP-fixture Chromium cases passed across desktop and 360 px; production TypeScript/build and lint are recorded in [the T004 report](../../docs/test/scrum-94-t004-2026-12-11.md). The 5 initial regression failures, intermediate collector/type errors and the initial incorrect review fixture are retained separately.

T004 is checked for branch implementation/verification only. Duy's assigned review/merge and real-backend/RC acceptance remain pending. This does not close T005, T027/#171, T003/#172, T041/#173, the T030 checkpoint-policy clarification or T042. No prior evidence, member subtask or Jira state is overwritten/closed by this follow-up. No independent test execution by Hưng is inferred from Codex's commands.

## Supplementary real-web audit — 11/12/2026 (SCRUM-94 / SCRUM-114)

On `fix/SCRUM-94-demo-ui-audit`, based on main `2497a01`, Codex independently ran the real Compose/API journey on desktop and 360 px, with viewport screenshots and geometric assertions. Header wrapping/search compression at tablet widths and mobile Admin sidebar/moderation-grid overflow were repaired and verified locally. See `docs/test/scrum-94-ui-audit-2026-12-11.md` for source/image identity, before/after screenshots, exact check results and remaining gates.

The shopping-list checkbox fails persistence after reload in both final runs; it remains an open 040 integration defect. Headless audio/physical-device acceptance, pending #173/#174 and final RC gates are not closed. Historical task status above is retained as its original snapshot; no extra implementation task, new PR, Jira completion or all-green DoD claim is introduced. Changes await assigned review. AI usage is declared in AI-095, with Hưng's earlier guided manual run kept separate.

## SCRUM-94 T005 — Vietnamese recipe text (13/12/2026)

Branch `refactor/SCRUM-94-vietnamese-strings-t005` from main `d23df10`. Earlier handoff tables describe their respective dates.

- `recipe-editor/strings.vi.ts` supplies the six wizard steps, actions, draft and moderation states, recovery dialogs, My Recipes, preview and validation messages. The offline label now matches the quickstart wording “Ngoại tuyến — đã lưu trên máy này”. The storage error still takes precedence over that label.
- `recipe-detail/strings.vi.ts` supplies reader labels, accessible image descriptions, empty states, durations and the difficulty labels shared with the editor. The change leaves API payloads, validation rules, draft storage and permissions unchanged.
- Codex compared the 11 issue codes in OpenAPI, `RecipeValidator.java`, the Vietnamese messages and the test table. The sets match. Tests also cover field-specific hints, an unknown code, local save time and reader durations.
- Frontend on Node 22.23.4: `npm test -- --maxWorkers=3` passed 1272 tests across 158 files. `npm run lint` reported 0 errors and 4 warnings. The first build flagged an incorrect relative type import. After correction, `npm run build` passed TypeScript and Vite with a chunk-size warning.

T005 is checked for local implementation and automated verification. Duy’s review, release-candidate acceptance, T030 storage policy and T042 clean-database verification remain separate. No manual retest by Hưng is claimed.

<a id="t030-acceptance"></a>

## SCRUM-94 T030 acceptance — 13/12/2026

*Performed by: Lê Quốc Hưng (LqHung06) with Codex assistance | Reviewed by: Nguyễn Đức Duy (implementation in [#168](https://github.com/ThanhDu14/WikiCook/pull/168)) | Edited by: Lê Quốc Hưng with Codex assistance*

Hưng confirmed the team's choice of option A on 13/12. This supersedes the original instruction to remove the local copy after sync and resolves the wording question left open in the 09/12 notes. [#168](https://github.com/ThanhDu14/WikiCook/pull/168) merged at `8b72c68`. The team also accepted Dự's review of [#177](https://github.com/ThanhDu14/WikiCook/pull/177) for T005.

- A successful save of the latest editable draft keeps a per-account offline copy with `dirty = false`. A clean copy refreshes from the server without a recovery prompt. Edits or a pending cover made during the request must survive. A dirty copy requires comparison on reopen regardless of device clock. Existing sign-out, account isolation and terminal-state cleanup remain in force.
- [09/12 recovery and expiry checks](../../docs/test/scrum-94-t030-2026-12-09.md) include six real-API browser passes. On main `b2d4c4d`, Codex reran Vitest for Recipe Editor (156/156) and Recipe Detail (25/25), including the recovery, autosave and session tests. These are separate runs.
- **14/12/2026 re-verification on `main @ 4ff7481`** (Antigravity CLI, Node 22.23.4): `npm test -- --maxWorkers=3 src/features/recipe-editor/ src/features/recipe-detail/ src/features/reviews/` passed **269/269 tests across 25 files**; `npm run lint` reported 0 errors and 4 pre-existing `react-refresh/only-export-components` warnings; `npm run build` (`tsc -b && vite build`) passed with Vite's chunk-size warning. No new browser or RC run is claimed here.
- **41/42 tasks checked.** T042 (backend) remains open. Record the accepted RC tag/SHA, clean database setup, backend verification with coverage, frontend results and the 12 API outcomes from [quickstart §§1–3](quickstart.md). For SCRUM-94, retain the RC browser results for the wizard, reconnect, session recovery, submission and My Recipes. Preserve the distinction between fresh installation and upgrade verification. This entry records a policy decision and local tests only.

## Reader integration follow-up (070 / 011, `fix/admin-2`)

- Mounted 070 `"Báo cáo công thức"` (`RecipeDetailPage.tsx`, visible on `PUBLISHED` recipes when `!isOwner`, opening `SignInPrompt` for guests or `ReportDialog` → `reviewApi.reportRecipe` for signed-in users) and author `/profiles/:id` link when `recipe.source === null && recipe.author.id != null`; verified with `src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.test.tsx`.
