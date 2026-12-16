# Implementation Plan: Recipe Creation Wizard & My Recipes (week 7: F-06 basic)

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: _(pending)_ | Edited by: _(pending)_*

**Branch**: `feat/020-060-plan` *(Jira key pending)* | **Date**: 2026-11-09 | **Spec**: [spec.md](spec.md)

**Input**: `specs/060-recipe-editor/spec.md`, scoped to F-06 basic for Sprint 4 week 7
(`docs/management/w6-w10-weekly-plan.md`); the rest of the spec is planned for week 9
([research.md](research.md), "Week 7 scope").

## Summary

A signed-in user writes a recipe in a six-step wizard (general, ingredients, equipment, steps, video,
review), saves it as a draft at any moment (manually, every 30 s and on step change), never loses typed
text when the network drops, and submits it for review (`DRAFT → PENDING`) or withdraws it. A cover
photo is uploaded and checked on the server. The same module serves the recipe detail page content
(`GET /recipes/{id}`) that every other feature links to.

Technically: `com.wikicook.recipe` with JPA entities on the existing `V202`/`V203` tables, one
"whole document" save endpoint with optimistic locking, a single `RecipeValidator` for save-level and
submit-level checks, local-volume image storage, and the React features `recipe-editor` (wizard) and
`recipe-detail` (page shell).

## Technical Context

**Language/Version**: Java 21; TypeScript 5.9 + React 18.3.

**Primary Dependencies**: Spring Boot 3 (Web, Data JPA, Validation), springdoc; React Router 6,
Tailwind. No new libraries (multipart is built into Spring Web; UUIDs from `crypto.randomUUID()`).

**Storage**: PostgreSQL 16 — `recipes`, `recipe_ingredients`, `recipe_steps`, `recipe_media`,
`recipe_tags`, `recipe_status_history`, `ingredients`, lookups. New: `V205__recipe_client_draft_id.sql`,
`R__seed_recipe_taxonomy.sql` ([data-model.md](data-model.md) §1). Images on the volume
`${WIKICOOK_MEDIA_DIR}`.

**Testing**: JUnit 5 + Mockito (validator, quantity parser, lifecycle, services); `@SpringBootTest` +
Testcontainers `pgvector/pgvector:pg16` for repositories and controllers; Vitest + RTL + MSW.

**Target Platform**: Docker Compose; browsers from 360 px.

**Project Type**: Web application.

**Performance Goals**: draft save p95 < 2 s (NFR-002); ingredient suggestions < 500 ms after typing
stops (debounce 250 ms + query on `idx_ingredients_name_trgm`).

**Constraints**: author-only access to non-published recipes, same 404 for "missing" and "not yours"
(NFR-004); all checks on the server (FR-003); real file type check (NFR-003); 0 characters lost
(NFR-001).

**Scale/Scope**: ≤ 50 ingredients, ≤ 30 steps per recipe; 10 endpoints; wizard (6 steps) + detail page.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|---|:---:|---|
| I. Spec before code | ⚠️ Conditional | Spec exists; week 7 subset recorded in research.md. Jira key pending. |
| II. Test-first | ✅ | Each task in `tasks.md` starts with its failing test; acceptance scenarios in scope mapped below; JaCoCo ≥ 70 % on `com.wikicook.recipe.service`. |
| III. Simple layers | ✅ | Controller → Service → Spring Data JPA → PostgreSQL; DTO records; no new library. |
| IV. Security | ✅ | Bean Validation + `RecipeValidator` on the server; owner check in the service for every draft operation (404 otherwise); magic-byte image check; text stored and rendered as plain text; no secrets. |
| V. Consistent UX | ✅ | 360 px up; ↑ ↓ buttons for reordering (NFR-005); strings in `strings.vi.ts`; shared Button / Field / Toast from `shared/ui`; four states on every step (FR-033). |
| Technical constraints | ✅ | New Flyway files only; `/api/v1`; OpenAPI. |

**Re-check after Phase 1**: ✅ PASS. One column added (`client_draft_id`), justified in research R3.

## Project Structure

### Documentation (this feature)

```text
specs/060-recipe-editor/
├── spec.md
├── plan.md            # this file
├── research.md        # week 7 scope, R1–R13
├── data-model.md
├── quickstart.md
├── contracts/
│   ├── openapi.yaml   # 10 endpoints
│   └── integration.md
└── tasks.md           # /speckit-tasks
```

### Source Code

```text
src/backend/
├── docker-compose.yml                          # + media volume, WIKICOOK_MEDIA_DIR
├── wikicook-db/src/main/resources/db/migration/
│   ├── V205__recipe_client_draft_id.sql
│   └── R__seed_recipe_taxonomy.sql
└── wikicook-app/src/
    ├── main/java/com/wikicook/recipe/
    │   ├── controller/{RecipeDraftController,RecipeDetailController,MyRecipesController,IngredientSuggestController,EditorOptionsController,MediaController,RecipeExceptionHandler}.java
    │   ├── domain/{Recipe,RecipeIngredient,RecipeStep,RecipeMedia,RecipeTag,RecipeStatusHistory,RecipeStatus,Difficulty,VideoPlatform,WizardStep}.java
    │   ├── dto/{RecipeDraftInput,RecipeDraftDto,IngredientRowDto,StepDto,IssueDto,RecipeDetailDto,MyRecipeCardDto,EditorOptionsDto,IngredientSuggestionDto}.java
    │   ├── repository/{RecipeRepository,RecipeIngredientRepository,RecipeStepRepository,RecipeMediaRepository,RecipeTagRepository,RecipeStatusHistoryRepository,IngredientCatalogRepository,LookupQueryRepository}.java
    │   ├── service/{RecipeDraftService,RecipeLifecycleService,RecipeValidator,QuantityParser,VideoLinkParser,ProposedIngredientService,CoverImageService,RecipeDetailService,MyRecipesService}.java
    │   └── storage/{MediaStorage,LocalMediaStorage,ImageTypeSniffer}.java
    └── test/java/com/wikicook/recipe/…          # mirrors main + support/RecipeFixtures

src/frontend/src/
├── app/routes.tsx                              # /recipes/new, /recipes/:id/edit, /recipes/:id
└── features/
    ├── recipe-editor/
    │   ├── api/recipeEditorApi.ts
    │   ├── lib/{draftDocument.ts,quantity.ts,videoLink.ts,localDraftStore.ts}
    │   ├── hooks/{useDraft.ts,useAutosave.ts,useLeaveGuard.ts}
    │   ├── components/{WizardProgress,SaveIndicator,StepGeneral,StepIngredients,IngredientRow,IngredientSearch,StepEquipment,StepSteps,StepVideo,StepReview,CoverUpload,ConflictDialog}.tsx
    │   ├── pages/RecipeWizardPage.tsx
    │   ├── strings.vi.ts
    │   └── __tests__/
    └── recipe-detail/
        ├── api/recipeDetailApi.ts
        ├── components/{RecipeHeader,IngredientList,StepList,VideoEmbed,SourceCredit,BlockSlot}.tsx
        ├── pages/RecipeDetailPage.tsx
        ├── strings.vi.ts
        └── __tests__/
```

**Structure Decision**: Feature package `recipe` (backend) and two front-end features, one per page
family. `MediaController` lives in `recipe` until a media module exists (week 9 decides).

## Complexity Tracking

| Choice | Why needed | Simpler alternative rejected because |
|---|---|---|
| `client_draft_id` column (V205) | Server-side guarantee against double create (FR-022, SC-004) | Front-end-only guard fails on retries after a timeout; a generic idempotency table is more code |
| Local-volume media storage | Cover photo required for submit; no object storage exists | `bytea` bloats the DB; external URLs only do not meet "upload" |
| Whole-document save | One autosave call, one conflict check (R1) | Per-step PATCH endpoints multiply ordering and offline-replay cases |

## Traceability Matrix (week 7)

| Requirement / scenario | Implementation | Test |
|---|---|---|
| AS 1.1, FR-004 | `WizardProgress`, `RecipeWizardPage` | `RecipeWizardPage.test.tsx` |
| AS 1.2, FR-005, FR-013 | `RecipeValidator` (submit level) + step validation on "Tiếp" | `RecipeValidatorTest.generalRequiredFields`; `StepGeneral.test.tsx` |
| AS 1.3, FR-007 | `IngredientCatalogRepository.suggest` | `IngredientSuggestIT.ignoresDiacritics` |
| AS 1.4, edge "matches existing" | `ProposedIngredientService` | `ProposedIngredientServiceTest` |
| AS 1.5, FR-008 | array order → `position`, `groupName` | `RecipeDraftServiceIT.keepsGroupsAndOrder`; `StepIngredients.test.tsx` |
| AS 1.6, FR-010 | `steps[]`, `timerSeconds` 10..86400 | `RecipeValidatorTest.stepLimits` |
| AS 1.7, FR-011 | `VideoLinkParser` (server + client copy) | `VideoLinkParserTest`; `videoLink.test.ts` |
| AS 1.8, FR-012 | `issues[]` in `RecipeDraftDto` | `RecipeDraftControllerIT.getDraftReturnsIssues`; `StepReview.test.tsx` |
| AS 1.9, FR-025 | `RecipeLifecycleService.submit` | `RecipeLifecycleServiceTest.submitCompleteMovesToPending`, `.submitIncompleteReturnsIssues` |
| AS 2.1, FR-015 | save level validation only | `RecipeDraftControllerIT.saveIncompleteDraft` |
| AS 2.2, FR-016 | `useAutosave` (30 s, step change) | `useAutosave.test.ts` |
| AS 2.3, FR-017, NFR-001 | `localDraftStore`, `online` retry | `useDraft.test.ts` (network error → local copy → retry) |
| AS 2.5, FR-019 | `useLeaveGuard` (`beforeunload` + router blocker) | `useLeaveGuard.test.ts` |
| AS 2.6, FR-020 | `lastWizardStep` | `RecipeWizardPage.test.tsx` (opens on saved step) |
| AS 2.7, FR-021 | `@Version` → 409 + `current` | `RecipeDraftControllerIT.staleVersionConflict`; `ConflictDialog.test.tsx` |
| FR-022, SC-004 | `client_draft_id`, idempotent submit | `RecipeDraftControllerIT.createTwiceSameId`, `RecipeLifecycleServiceTest.submitTwice` |
| AS 3.4, AS 3.5, FR-026 | `withdraw`, `NOT_EDITABLE` | `RecipeLifecycleServiceTest.withdraw`, `RecipeDraftControllerIT.cannotEditPending` |
| FR-002, NFR-004 | owner check, 404 | `RecipeDetailControllerIT.draftHiddenFromOthers` |
| FR-014, NFR-003, SC-003 | `ImageTypeSniffer`, 5 MB | `ImageTypeSnifferTest`; `CoverUploadIT`; `CoverUpload.test.tsx` (client pre-check) |
| FR-023 (week 7 part), SC-005 | `RecipeLifecycleService` transition table | `RecipeLifecycleServiceTest.refusesOtherTransitions` |
| FR-029 | `recipe_status_history` rows | `RecipeLifecycleServiceTest.writesHistory` |
| FR-030 | draft and submit limits | `RecipeLifecycleServiceTest.draftLimit`, `.submitLimit` |
| Quantity edge cases | `QuantityParser` | `QuantityParserTest` ("1/2", "0,5", "1 1/2", "0", "-1", "abc") |
| Detail page | `RecipeDetailService` | `RecipeDetailControllerIT.publishedForGuest`, `.groupsIngredients`; `RecipeDetailPage.test.tsx` |

## Known Gaps (accepted for week 7)

- Email-verified gate (AS 1.10) waits for spec 010.
- Session-expiry re-login in place (AS 2.4) waits for spec 010.
- Step photos, US3 (except withdraw), US4 UI, US5, US6 → week 9.
- Media reads are not owner-checked (random keys); week 9 together with step photos.

## SCRUM-94 T021 implementation follow-up — 09/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

This dated implementation note supplements the original plan; its historical scope/ownership records are retained. Branch `test/SCRUM-94-draft-document` starts from main `4fc9622`. No contract, schema, dependency, route, authentication or autosave policy changes are introduced.

T021's document operations live in `src/frontend/src/features/recipe-editor/lib/draftDocument.ts`, with 19 dedicated tests in `__tests__/draftDocument.test.ts`. The API-facing names in the actual editor model remain `RecipeDraft` / `DraftInput` rather than adding parallel DTO types solely to match the original filename plan. `fromRecipeDraft` copies the editable fields, `draftInput` projects the allowed wire payload, and `withRowKeys` keeps UI identity across an ordered save response using the saved snapshot. Neither API metadata nor client keys/display-only row fields are sent back in the payload.

Row/step moves, moving an ingredient to a group and moving an entire group share immutable helpers with the wizard. Group identity uses the existing trimmed/NFC/case-normalized names; group order follows first appearance and each group's rows retain their order. Invalid/boundary moves are no-ops for contents. `RecipeReview` uses that same group order; a regression test protects an unnamed group after a named one (US1 AS5, FR-008). `model.ts` re-exports its previous document helpers for compatibility, while the server-loading/saving hook uses the shared module.

The conversion round-trip is a JSON response simulation and unit/component check; it does not establish new backend acceptance, T030 recovery/auth behavior or final RC readiness. Validation and pending assigned review are recorded in [tasks.md](tasks.md#scrum-94-t021-follow-up--09122026). Canonical and submission-mirror plan/tasks are synchronized byte-for-byte.

## SCRUM-94 T030 follow-up — 09/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Baseline: main `6146583` (includes T021/#166). Planned on branch `feature/SCRUM-94-draft-recovery-t030` before this follow-up implementation. Scope is US2 AS3/AS4/AS6/AS7 and the open T030 recovery/session criteria; no new API or shared auth-client contract.

- Test first: reopening an account-scoped dirty checkpoint must fetch the server copy before any save. Show both titles and timestamps; require an explicit local/server choice even if the local edit clock is older or unavailable. A device clock is not authority to discard work. Use the chosen server version for a local save; a subsequent remote change must still use the existing 409 conflict path.
- Keep text/step/pending cover on comparison network failure and expiry; block automatic/manual writes until comparison succeeds. Retry comparison on reconnect or an explicit retry. A server terminal status or 404 follows existing read-only/privacy handling, rather than restoring private stale edits into an uneditable/missing recipe.
- Exercise actual auth-provider/client refresh failure, shared expiry dialog and sign-in/redirect recovery. Preserve the current shared 010 login flow; do not introduce a second feature-specific sign-in implementation. Test same-account recovery and account isolation. A disposable real-backend browser run is planned if the local runtime is available; simulated HTTP evidence must be labeled separately.
- Preserve prior reports and build SHAs. T030 stays open until the new checks have evidence and assigned review; no final RC/device/upgrade acceptance is implied.

Implementation evidence: [T030 verification report](../../docs/test/scrum-94-t030-2026-12-09.md). The final branch passed 13 Vitest files / 161 tests and 6 real-API browser checks on desktop/360 px; production Docker build and lint passed (4 existing warnings). The shared leave-confirmation layer was raised above the expiry prompt after the real-browser check exposed blocked navigation. Existing clean checkpoint retention is preserved and explicitly distinguished from the original T030 removal wording; Duy's review/merge and clarification remain pending. This is not final RC/device/TTL-duration acceptance.

## SCRUM-94 T027 implementation follow-up — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

The branch `feature/SCRUM-94-review-preview-t027` starts from main `2497a01` after #119 removed the public-reader dependency. This is a dated implementation note, not a rewrite of the original planned filenames/owners or a claim that the original wizard was developed test-first. Eight new StepReview cases were run before this refactor (five failed, three passed); the final suite adds further edge/regression cases. See the [T027 report](../../docs/test/scrum-94-t027-2026-12-11.md) for all results and limitations.

- Reuse the reader's `StepList`; extract `IngredientGroups` from `RecipeIngredientsPanel` so public quantities/serving selection/import remain owned by 040, while the wizard has display-only groups. Draft adaptation maps labels/options without inventing recipe/catalog IDs or mutating the document. Positive amount parsing retains the existing three-decimal validation rounding; display applies the reader's scale/format rules at base servings.
- Share a single strict HTTPS YouTube/TikTok parser and sandboxed `VideoPlayer`. Preserve explicit activation in wizard previews and lazy rendering on the public reader. Changing to another preview source resets activation. Text is rendered through React text nodes.
- Preserve the wizard's existing all-issue navigation, confirmation/cancellation, one-request double-click guard, read-only `PENDING`, 422 and unverified-email gate. New StepReview checks compare actual preview and public-detail content; existing wizard/detail/shopping-panel suites guard integrations. Keyboard submission and 360 px wizard/My Recipes journeys use isolated mocked HTTP, not a real backend or accepted RC.
- Share no public reader actions with the editable preview: no shopping import, bookmark, rating, meal plan or cooking side effects. No backend/contract/schema/dependency/auth/storage-policy change. Review/merge, physical devices, live playback and final RC remain separate acceptance gates; T003/T005/T030/T041/T042 are not closed here.

## SCRUM-94 T003 implementation plan — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Branch `test/SCRUM-94-recipe-detail-mock-t003` starts from main `2497a01` independently of T027/#171. This note is added before the mock implementation. Scope: complete the existing 060 mock surface and verify access against OpenAPI `getRecipeDetail`, `RecipeDetailService.detail`, `RecipeDetailControllerIT` and existing editor tests; do not introduce a parallel runtime/handler registry.

- Add failing tests first for public example 101, missing/hidden 404, every non-public lifecycle status visible only to its author, dynamic draft reads after save, and isolation of initial drafts between accounts/factories. Seeded drafts must have one explicit owner rather than being cloned into every visitor's account.
- Share the existing `createRecipeMock` store between editor/detail/media responders. Preserve authenticated draft operations and 409/422 behavior; allow guest detail reads before the editor authentication guard. Keep numeric detail matching separate from 020 search/featured routes. Reserve the public example ID when allocating new drafts.
- Adapt saved draft data into the actual read DTO, with group ordering, quantity/units, options, steps/video and ownership; do not expose editor-only recovery/version/issues metadata. The default published example follows the contract example. Incomplete private records follow backend nullable fields, without inventing a complete recipe; any pre-existing schema/type gaps are documented separately.
- Register detail/media in actual `recipeEditorHandlers`, which tests opt into via `server.use`, and route the same responder from the existing Vite mock middleware. Test MSW integration plus Vite mock mode in a real Chromium browser with synthetic sessions; this is not a backend-security or RC acceptance run.
- Update canonical/mirror plan/tasks, a dated evidence report and the seven-field AI log. Keep existing dated snapshots, runtime evidence and other owners' tasks. Duy review/merge, remaining 060 criteria and final RC remain separate gates.

T003 implementation follow-up: nineteen initial direct/MSW cases ran before code (eighteen failed, one passed). The final suite adds rounding/seed-snapshot coverage. See the [T003 evidence report](../../docs/test/scrum-94-t003-2026-12-11.md) for final counts, commands and retained attempts. The mapper lives in `mocks/handlers/recipe-detail-fixtures.ts`, not the production reader/editor, keeping this branch independent of T027. Initial seeds are owner-bound, generated IDs reserve 101, detail responses omit editor envelopes, and media URLs use UUID/extensions. All contract operations are registered through the existing factory/plugin; broader backend parity, private nullable-type alignment (T004), assigned approval, final RC and public-detail device/keyboard criteria remain open.

## SCRUM-94 T041 verification plan — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this change | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Branch `test/SCRUM-94-recipe-detail-accessibility-t041` starts from main `2497a01`, independently of T027/#171 and T003/#172. This note precedes production edits. T041 extends the 360 px/keyboard quality gate to the public Recipe Detail already merged through #119; NFR-005/006 expressly describe the wizard, while T041 additionally names the detail page.

- Add browser checks first for normal and maximum-length text at 360 CSS px, intrinsic image/video sizing, overflow inside the import dialog, visible keyboard focus, servings/checklist/save/import controls, dialog Tab/Shift+Tab/Escape/return focus, loading, error/retry and 404 navigation. Use local per-test HTTP fixtures, not the unmerged mock implementation.
- Capture the baseline failures/layouts and fix only reproduced page/layout/focus defects. Prefer scoped detail styles, real wrapping and semantic status/focus handling; do not hide document overflow or relax expected behavior to obtain a pass.
- Run the new detail browser suite and existing wizard keyboard/360 px journeys, relevant component suites, lint and production build. Preserve failed attempts separately. This is Chromium emulation with controlled responses, not physical-device, screen-reader or final RC acceptance.
- Update canonical/mirror plan/tasks, dated evidence and seven-field AI log; keep history and unrelated criteria. No backend/API/auth/recipe-editor implementation change is planned, and assigned review/merge remain separate gates.

Implementation follow-up: browser baseline measured 10,072 px document width on the 360 px stress fixture and overflowing import content; unit/browser checks identified missing loading semantics and retry focus. Fixes are scoped to `RecipeDetailPage.tsx` and `.wx-detail` CSS: wrap intrinsic text/content, preserve control/header room, size the modal table, label busy state and focus the result heading only after an explicit retry. `RecipeDetailPage.test.tsx` extends loading/success assertions and adds repeated-error/404 retry outcomes. [T041 report](../../docs/test/scrum-94-t041-2026-12-11.md) contains exact counts/results, images and limitations. Interrupted runs and the Strict Mode fixture correction are kept separately; no full-page capture of pathological overflow is required for width assertions. No contract/backend/product workflow or dependency change; review/merge and RC remain pending.

## SCRUM-94 T004 DTO alignment follow-up — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Planned before implementation on `fix/SCRUM-94-recipe-dto-types-t004`, from main `2497a01d0739e9940b9733c7273e7e913a637184`. This supplements the original plan and preserves its dated scope records. Pending PRs #171–173 are not implementation dependencies.

- Add regression tests first for private Recipe Detail responses with null/blank title and null difficulty; render explicit display labels without mutating the DTO or inventing an EASY value. Preserve published content, image/video labels and integrations.
- Put API types in `recipe-editor/types.ts`, sharing closed status/difficulty/video enums with `recipe-detail/types.ts`. Keep compatibility names in `model.ts`; distinguish client row keys and the My Recipes moderation-note enrichment from backend DTO fields. Cover nullable quantities in save/load projection and check the types with TypeScript as well as Vitest.
- Compare Java DTOs/services and the OpenAPI document. Correct documented private-draft nullability where the backend already permits it; synchronize the submission mirror. No backend runtime, security, endpoint or moderation policy changes are planned.
- Run editor/detail regressions, lint, production type-check/build and a task-specific browser check if available. Record exact commands/results and limitations in a new report, preserving previous reports. Update the T004 checklist and AI log only for work actually verified; assigned review, merge and final RC acceptance remain pending.

## SCRUM-94 real-web demo and layout audit — 11/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), with Codex execution assistance | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Planned before fixes on `fix/SCRUM-94-demo-ui-audit`, baseline main `2497a01`. Preserve the uncommitted SCRUM-114 report and the user's separate stack/results. Use a new isolated real backend/DB/Mailpit and production frontend; AI remains mock. Exercise the actual browser flow with synthetic Author/Admin/Cook identities, including review POST/persistence, and capture viewport-only screenshots plus layout measurements at desktop, intermediate and 360 px widths. Retain baseline failures before applying bounded fixes and retest changed screens/flows. Existing pending #173/#174 changes are not counted as merged or independently rediscovered contributions. No commit/push/PR or Jira closure is authorized by this audit request.

Audit outcome: source/image hashes and before/after screenshots are recorded in `docs/test/scrum-94-ui-audit-2026-12-11.md`; bounded header/Admin repairs passed the independent browser retest. Shopping tick persistence remains failed; pending reader PR/device/RC gates remain open.

**13/12/2026 — T030 policy decision.** Hưng confirmed the team accepted option A after Duy's implementation review and the merge of [#168](https://github.com/ThanhDu14/WikiCook/pull/168). Keep a clean checkpoint for the current account after the latest save. Only unsynced drafts require a recovery decision on reopen. See the [T030 acceptance record](tasks.md#t030-acceptance) for scope, tests and remaining RC work. Earlier entries retain the status at the time of each run.
