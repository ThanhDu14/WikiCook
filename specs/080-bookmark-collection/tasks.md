# Tasks: Recipe Bookmarks & Custom Collections (080-bookmark-collection)

**Input**: `spec.md`, `plan.md`, `research.md`, `data-model.md`, `contracts/openapi.yaml`, `quickstart.md`
**Tests**: test-first (Constitution Principle II): each test task comes before the code it covers.
**Format**: `- [ ] Tnnn [P?] [USn] description with path` — `[P]` = parallel. A task is ticked only after its test ran green.

**Paths**: BE `src/backend/wikicook-app/src/{main,test}/java/com/wikicook/collection/` · DB `src/backend/wikicook-db/src/main/resources/db/migration/` · FE `src/frontend/src/features/collections/`

---

## Phase 1: Spec Kit and database

- [x] T001 Clarify, plan and tasks in `specs/080-bookmark-collection/` (this folder), sync to `src/specs/080-bookmark-collection/`
- [x] T002 Cross-check with PR #123 and `CollectionRecipePort` (research §2, R8) and record the questions for the TA (research §3)
- [x] T003 `CollectionsMigrationIT`: clean install runs V001…V502 (+V503 when present) and upgrade from V501 keeps data; constraints reject duplicate (user, name ignoring case), second default, duplicate (collection, recipe); deleting a collection / user / recipe cascades (`test/.../CollectionsMigrationIT.java`)
- [x] T004 `V502__collections.sql` (data-model.md)
- [x] T005 Update `docs/analysis-and-design/database/full-schema.md` §4.2 / §6.2 with the schema delta (TA-2)

## Phase 2: Backend foundation

- [x] T006 [P] Domain `CollectionRow`, `CollectionLimits` (`domain/`)
- [x] T007 [P] `CollectionException` + `ProblemCode` + `CollectionExceptionHandler` (RFC 7807, scoped, `@Order(HIGHEST)`) (`exception/`, `controller/`)
- [x] T008 Repositories: `CollectionRepository` (incl. `lockDefault`, ensure-default insert), `CollectionRecipeRepository`, `CollectionReadRepository` (page, previews, status, unavailable ids)

## Phase 3: US1 — save with one tap (P1)

- [x] T009 [US1] `SavedRecipeServiceTest` (Mockito): save idempotent, not PUBLISHED refused, 1,001st refused, unsave removes from every collection and returns the snapshot
- [x] T010 [US1] `SaveUnsaveIT` (Testcontainers): save twice = one row, unsave removes from collections, invariant SC-008 — covered by `SavedRecipeIT.saveIsIdempotent/unsaveAndUndo`
- [x] T011 [US1] `SavedRecipeService.save/unsave` + `CollectionService.defaultFor`
- [x] T012 [US1] `SavedRecipeControllerTest` (`@WebMvcTest`, probe as `@TestConfiguration`): PUT/DELETE `/saved-recipes/{id}`, GET `/saved-recipes/status`, 401 for a guest — covered over HTTP by `CollectionApiIT` (no separate `@WebMvcTest`)
- [x] T013 [US1] `SavedRecipeController`
- [x] T014 [US1] `RestoreIT` + `SavedRecipeService.restore` (Undo, archived-meanwhile exception, limit refusal is all-or-nothing) — covered by `SavedRecipeIT.unsaveAndUndo`, `CollectionApiIT.undoOverHttp`

## Phase 4: US2 — several collections (P1)

- [x] T015 [US2] `SetMembershipIT`: ticks/unticks in one step, saves first, empty set keeps Đã lưu, foreign id fails the whole request (nothing stored), full collection refused, rollback on failure (NFR-007) — `SavedRecipeIT.setCollectionsAtomic/foreignCollectionFailsAll`
- [x] T016 [US2] `SavedRecipeService.setCollections` + `PUT /saved-recipes/{id}/collections`
- [x] T017 [US2] `CollectionRecipeController` part: PUT/DELETE `/collections/{id}/recipes/{recipeId}` idempotent (FR-010), `DELETE …/recipes/unavailable` (FR-021) (implemented in `CollectionController`, no separate class)

## Phase 5: US3 / US4 — manage and browse (P2)

- [x] T018 [US3] `CollectionServiceTest` + `CollectionCrudIT`: name rules (trim, 1–50, case-insensitive duplicate, "Đã lưu" reserved, `<>`/emoji accepted), 51st refused, default list not renamed/deleted, delete keeps recipes saved — `SavedRecipeIT.nameRules/renameDeleteDefault`
- [x] T019 [US3] `CollectionService.create/rename/delete` + `CollectionController` (POST/PATCH/DELETE `/collections`)
- [ ] T020 [US4] `CollectionQueryIT`: Đã lưu first then by updated, counts include unavailable, previews ≤ 4 available only, page of 20, sort ADDED/NAME, unavailable item = name only, restored recipe shows again, `ReadQueryCountIT` (≤ 4 statements per page) — **partly**: `SavedRecipeIT.sortAndPaging/unavailableItems` pass; `ReadQueryCountIT` (≤4 SQL per page, NFR-001) NOT written
- [x] T021 [US4] `CollectionQueryService` + GET `/collections`, `/collections/{id}/recipes`
- [x] T022 [US4] `PrivacyIT` (SC-005): another user and an administrator get the same 404 for list, rename, delete, items, add, remove; account deletion removes everything — `SavedRecipeIT.privacy/accountDeletion`
- [x] T023 `LimitsIT` (SC-007) and `InvariantIT` (random sequence keeps SC-008) — `SavedRecipeIT.collectionLimit/itemLimits/invariantUnderRandomOperations`

## Phase 6: Integration with 030

- [x] T024 `CollectionPortWiringIT`: with 080 present, `CollectionRecipePort` is the adapter (not the `DefaultPortsConfig` no-op), returns the user's saved ids only; the picker scope COLLECTIONS offers only published ones — `SavedRecipeIT.portIsImplemented`
- [x] T025 `CollectionRecipePortAdapter`

## Phase 7: Frontend (prototype BM01–BM05, MSW first)

- [x] T026 [P] `types.ts`, `strings.vi.ts` (all labels/messages, offline string shared), `api/collectionsApi.ts`
- [x] T027 [P] `mocks/handlers/collections.ts` (MSW, same shapes as openapi.yaml, includes error codes)
- [x] T028 [US1] Vitest `useSavedStatus` / `useSaveToggle`: optimistic flip < 100 ms, rollback + message on failure, offline fails at once without a request, double tap = one request
- [x] T029 [US1] `RecipeSaveButton` (card), `RecipeSaveControl` (detail: button + "Đã lưu · trong N bộ sưu tập" + dialog), confirm-when-in-collections dialog, Undo toast 5 s, full-list message; guest → `/login?redirect=…saveRecipe=` and one save after return
- [x] T030 [US2] Vitest + `SaveToCollectionDialog` (BM03): list with checkboxes, "Đã đầy", inline create, keep choices on error, bottom sheet < 600 px, keyboard operable
- [x] T031 [US3] Vitest + `CollectionFormDialog`, `DeleteCollectionDialog` (BM04)
- [x] T032 [US4] Vitest + `CollectionsPage` (BM01): loading / empty / error / offline "Thử lại" / data
- [x] T033 [US4][US5] Vitest + `CollectionDetailPage` (BM02/BM05): cards, 20 per page, sort, remove from collection, unavailable item (no link, message, remove), bar with "Bỏ tất cả món không còn khả dụng"
- [x] T034 `shared/ui/RecipeCard.tsx` `actions` slot + one line each in `features/search` `ResultsList` and `HomePage`; existing RecipeCard / search tests stay green
- [x] T035 Routes `/saved`, `/saved/:id` under `RequireAuth` in `app/routes.tsx` + menu entry; mount `RecipeSaveControl` on `/recipes/:id` (TA-4)

## Phase 8: Integration, evidence, docs

- [x] T036 Compose smoke from the root (`quickstart.md` S1–S7): sign in → save → open Đã lưu → restart app → read again; screenshots
- [ ] T037 Check the link with 030 (picker "From my collections"), 031/040 unaffected (existing suites green) — **partly**: existing suites green (full `mvn verify`, Vitest 952); the picker "From my collections" needs the port extension (TA-3), not done
- [x] T038 `speckit-analyze` on spec/plan/tasks; fix findings
- [x] T039 Test evidence table (ID, date, SHA, environment, result) + bugs (BUG-nnn) → `docs/test/` smoke rows for 080
- [x] T040 AI log entry (Hiển), PR description draft, `sprint-05-report.md` scope decisions and not-done list
