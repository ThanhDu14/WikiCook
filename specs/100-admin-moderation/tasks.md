# Tasks: Admin Dashboard & Content Moderation (100-admin-moderation)

**Input**: Design documents from `specs/100-admin-moderation/` (`spec.md`, `research.md`, `data-model.md`, `plan.md`, `quickstart.md`, `contracts/integration.md`, `contracts/openapi.yaml`, `.specify/memory/constitution.md`)

**Prerequisites**: `plan.md` (ratified), `spec.md` (clarified), `data-model.md` (aligned with `V010`–`V501`), `contracts/integration.md` & `contracts/openapi.yaml` (validated)

**Tests**: Test-First (TDD: Red → Green → Refactor) is **MANDATORY** per Constitution Principle II. Within every foundational and user-story phase, test tasks MUST be authored and verified to fail before writing implementation code. `com.wikicook.admin.service` MUST achieve $\ge 70\%$ line and branch coverage via JaCoCo, and integration tests MUST run against real PostgreSQL 16 via Testcontainers (never H2).

**Organization**: Tasks are grouped by foundational infrastructure and user stories (`US1`–`US6`, including `AD11` Proposed Ingredient Triage alongside `US1` moderation) to enable independent implementation, verification, and incremental delivery.

---

## Format: `- [ ] T### [P?] [US?] Description with exact file path`

- **[P]**: Parallelizable (touches independent files with no dependency on incomplete tasks in the same stage).
- **[US?]**: User Story label (`[US1]` through `[US6]`) required on all User Story phase tasks; omitted on Setup, Foundational, and Polish phases.

## Path Conventions

- **Flyway Migration**: `src/backend/wikicook-db/src/main/resources/db/migration/V503__admin.sql`
- **Backend Admin Package**: `src/backend/wikicook-app/src/main/java/com/wikicook/admin/`
- **Backend Cross-Module Packages**: `com.wikicook.common.event`, `com.wikicook.auth`, `com.wikicook.review`, `com.wikicook.aiplanner.embedding`
- **Backend Tests**: `src/backend/wikicook-app/src/test/java/com/wikicook/`
- **Frontend Admin Feature**: `src/frontend/src/features/admin/`
- **Frontend App Shell**: `src/frontend/src/app/`

---

## Phase 1: Setup & Quality Gate Infrastructure

**Purpose**: Register JaCoCo quality gates, domain enums, RFC 7807 error infrastructure, and centralized Vietnamese UI contracts without adding any external dependencies.

- [x] T001 Configure JaCoCo `PACKAGE` coverage gate enforcing `LINE >= 0.70` and `BRANCH >= 0.70` on `com.wikicook.admin.service` in `src/backend/wikicook-app/pom.xml`
- [x] T002 [P] Create domain enums (`ModerationActionType`: `HIDE|UNHIDE|DELETE|WARN`; `ReportTargetType`: `RECIPE|REVIEW|COOKSNAP|USER`; `ReportResolutionType`: `HIDE_CONTENT|DELETE_CONTENT|WARN_USER|SUSPEND_USER|DISMISS`; `RejectionReasonCategory`: `COPYRIGHT|INAPPROPRIATE|LOW_QUALITY|DUPLICATE|OTHER`; `TaxonomyKind`: `CATEGORY|CUISINE|TAG|INGREDIENT`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/domain/`
- [x] T003 [P] Create `AdminErrorCode` (`VALIDATION_ERROR`, `SELF_MODERATION_FORBIDDEN`, `STAFF_REPORT_RESTRICTED`, `RESOURCE_NOT_FOUND`, `MODERATION_CONFLICT`, `DUPLICATE_TAXONOMY_NAME`, `INVALID_RECIPE_TRANSITION`, `TAXONOMY_IN_USE`, `FEATURED_LIMIT_EXCEEDED`) and `AdminDomainException` in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/exception/`
- [x] T004 Create `AdminExceptionHandler` (`@RestControllerAdvice(basePackages = "com.wikicook.admin")`) translating `AdminDomainException` and validation errors into RFC 7807 `ProblemDetail` (`type` URI + `code` property, zero stack trace, never catching `AccessDeniedException` or generic `Exception`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminExceptionHandler.java`
- [x] T005 [P] Create centralized Vietnamese copy dictionary `strings.vi.ts` (100% of labels, dialogs, badges, empty/error states for `AD01`–`AD11`) and TypeScript API interfaces `types.ts` in `src/frontend/src/features/admin/strings.vi.ts` and `src/frontend/src/features/admin/types.ts`

---

## Phase 2: Foundational — Schema `V503__admin.sql` & Cross-Module Contracts

**Purpose**: Establish database schema additions (`V503__admin.sql`), `ModerationAction` persistence, shared lifecycle events, `CommunityModerationFacade` (`070`), `RecipeEmbeddingEventListener` (`031`), and SPA slot/API wiring.

**⚠️ CRITICAL**: Must complete before any user story phase begins.

### Tests for Foundational Phase (Write FIRST, confirm FAIL) ⚠️

- [x] T006 [P] Create Testcontainers PostgreSQL 16 integration test `AdminMigrationAndImmutabilityIT.java` verifying `V503__admin.sql` execution, `moderation_actions` single-target constraint (`num_nonnulls(review_id, cooksnap_id, target_user_id) = 1`), `ingredients.is_active`, `recipes.view_count >= 0`, `chk_recipes_featured_position` (`1..10`), `reports` unique indexes, and asserting `UPDATE`/`DELETE` on `audit_logs` raises `'audit_logs is append-only and cannot be updated or deleted'` (`FR-014`, `FR-019`, `NFR-004`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/repository/AdminMigrationAndImmutabilityIT.java`
- [x] T007 [P] Create unit test `CommunityModerationServiceTest.java` verifying `hideReview`, `restoreReview`, `deleteReviewByModeration`, `hideCooksnap`, `restoreCooksnap`, and `deleteCooksnapByModeration` lock the recipe row, recalculate `rating_avg`/`review_count` without incrementing `recipes.version`, and clean up Cooksnap files (`UC-070-08`, `FR-020`) in `src/backend/wikicook-app/src/test/java/com/wikicook/review/service/CommunityModerationServiceTest.java`
- [x] T008 [P] Create unit test `RecipeEmbeddingEventListenerTest.java` verifying post-commit handling of `RecipePublishedEvent`, `RecipeRevisionApprovedEvent`, and `RecipeArchivedEvent` and confirming `AiUnavailableException` is isolated without propagating (`FR-018`, `Edge Case 9`) in `src/backend/wikicook-app/src/test/java/com/wikicook/aiplanner/embedding/RecipeEmbeddingEventListenerTest.java`

### Implementation for Foundational Phase

- [x] T009 Create Flyway migration `V503__admin.sql` defining `moderation_actions` (`action IN ('HIDE','UNHIDE','DELETE','WARN')`, `reason VARCHAR(500)`, `chk_moderation_actions_single_target`), `ALTER TABLE ingredients ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT true`, `ALTER TABLE recipes ADD COLUMN view_count INTEGER NOT NULL DEFAULT 0 CHECK (view_count >= 0)`, `chk_recipes_featured_position` (`BETWEEN 1 AND 10`), `uq_reports_recipe_reporter`, `uq_reports_user_reporter`, and lookup indexes on `reports`, `audit_logs`, `user_suspensions`, and `ingredients` in `src/backend/wikicook-db/src/main/resources/db/migration/V503__admin.sql`
- [x] T010 [P] Create `ModerationAction` JPA entity (`action` non-null max 10 chars, `reason` nullable max 500 chars) and `ModerationActionRepository` in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/domain/ModerationAction.java` and `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/ModerationActionRepository.java`
- [x] T011 [P] Create cross-module lifecycle event records `RecipePublishedEvent(long recipeId)`, `RecipeRevisionApprovedEvent(long recipeId, boolean ingredientsOrServingsChanged)`, and `RecipeArchivedEvent(long recipeId)` in `src/backend/wikicook-app/src/main/java/com/wikicook/common/event/`
- [x] T012 [P] Create `AccountBannedEvent(long userId, long actorId, String reason)` in `src/backend/wikicook-app/src/main/java/com/wikicook/auth/api/AccountBannedEvent.java` and extend `SecurityExceptionAdvice.java` to handle `AuthException` across modules in `src/backend/wikicook-app/src/main/java/com/wikicook/auth/controller/SecurityExceptionAdvice.java`
- [x] T047a [P] Publish `AccountBannedEvent` synchronously inside `AccountAdminService.ban(...)` in `src/backend/wikicook-app/src/main/java/com/wikicook/auth/service/AccountAdminService.java`
- [x] T013 [P] Create `CommunityModerationFacade` in `src/backend/wikicook-app/src/main/java/com/wikicook/review/api/CommunityModerationFacade.java` and implement `CommunityModerationService` (locking `recipes FOR UPDATE`, invoking `ReviewRepository.updateRecipeRatingStats` via native SQL without bumping `recipes.version`, removing files post-commit) in `src/backend/wikicook-app/src/main/java/com/wikicook/review/service/CommunityModerationService.java`
- [x] T014 [P] Implement `RecipeEmbeddingEventListener` (`@Async(AiAsyncConfig.AI_TASK_EXECUTOR)` + `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`) upserting or deleting `recipe_embeddings` with fault isolation in `src/backend/wikicook-app/src/main/java/com/wikicook/aiplanner/embedding/RecipeEmbeddingEventListener.java`
- [x] T015 [P] Implement `DietaryNoticeWriteRepository` writing `INGREDIENT_MERGED`, `INGREDIENT_REMOVED`, and `ALLERGEN_REMOVED` notifications (`subject_name` max 100 chars, `replacement_name` max 100 chars) into `dietary_notices` (`V211`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/DietaryNoticeWriteRepository.java`
- [x] T016 [P] Implement `adminSlotRegistry.ts` (registering Spec `090` `NutritionAdminPage` for `/admin/nutrition`) and `adminApi.ts` (calling `src/shared/api/client.ts` exclusively) in `src/frontend/src/features/admin/lib/adminSlotRegistry.ts` and `src/frontend/src/features/admin/api/adminApi.ts`
- [x] T017 Run foundational backend tests (`AdminMigrationAndImmutabilityIT`, `CommunityModerationServiceTest`, `RecipeEmbeddingEventListenerTest`) and confirm green status

**Checkpoint**: `V503__admin.sql`, cross-module facades/events, and frontend client/slot primitives are verified.

---

## Phase 3: User Story 1 — Recipe Moderation Queue & Proposed Ingredients (Priority: P1) 🎯 MVP

**Goal**: Deliver the FIFO `PENDING` recipe & revision moderation queue (`AD02`–`AD04`: preview, diff, approve, reject, request-revision, bulk up to 20, self-moderation guard `403`, OCC `409`, invalid transition `422`, `recipe_status_history.message`, FTS reindex, async AI events) alongside the `@ModeratorOnly` proposed-ingredient triage queue (`AD11`, `060 FR-007`).

**Independent Test**: Sign in as Moderator, view FIFO `PENDING` recipes on `/admin/queue`, inspect a resubmitted recipe's diff, approve it (verifying `PUBLISHED`, `recipe_status_history`, `audit_logs`, `search_vector` reindexed, `RecipePublishedEvent` fired), reject/request-revision on others, verify self-moderation returns `403` and concurrent stale version returns `409`, and approve/merge/reject proposed ingredients on `/admin/ingredient-proposals`.

### Tests for User Story 1 (Write FIRST, confirm FAIL) ⚠️

- [x] T018 [P] [US1] Create unit tests in `RecipeModerationServiceTest.java` covering FIFO queue pagination, full detail + diff, approve (`PUBLISHED` + `RecipeSearchIndexFacade.reindex` + `RecipePublishedEvent`), reject (`RejectionReasonCategory` + `notes <= 950`), request-revision (mandatory `message` `10..1000` chars), bulk approve/reject (`1..20` items), self-moderation `403` (`FR-006`), OCC conflict `409` (`FR-007`), invalid transition `422` (`FR-017`), and 0%-PII `AuditWriter.write` (`FR-001`–`FR-005`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/RecipeModerationServiceTest.java`
- [x] T019 [P] [US1] Create Testcontainers PostgreSQL 16 integration tests in `AdminModerationControllerIT.java` verifying `@ModeratorOnly` security, FIFO ordering (`20/page`, `< 800ms` `NFR-001`, `SC-001`), `recipe_status_history.message` persistence, bulk batch rollback on version mismatch (`SC-002`), two-thread concurrent moderation returning `409 MODERATION_CONFLICT` (`SC-006`), and self-moderation `403` in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminModerationControllerIT.java`
- [x] T020 [P] [US1] Create unit tests in `IngredientProposalServiceTest.java` covering `PROPOSED` ingredient approval (`canonicalName <= 100`, `kind`, `aisleCategoryId`, `allergenIds`), merge into `APPROVED` ingredient writing `dietary_notices` (`INGREDIENT_MERGED`), and rejection (`reason` `5..500` chars) transitioning referencing `PENDING` recipes to `REVISION_REQUESTED` (`AD11`, `060 FR-007`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/IngredientProposalServiceTest.java`
- [x] T021 [P] [US1] Create Testcontainers PostgreSQL 16 integration tests in `AdminIngredientProposalControllerIT.java` verifying `@ModeratorOnly` access, `pg_trgm` nearest-match lookup, approve/merge/reject persistence, `dietary_notices` rows, and `audit_logs` entries in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminIngredientProposalControllerIT.java`
- [x] T022 [P] [US1] Create Vitest component tests in `ModerationQueueAndDetail.test.tsx` verifying `AD02`–`AD04` FIFO rendering, disabled checkbox with `"của bạn · không tự duyệt"` badge, bulk approve/reject modal, revision diff view, `409` conflict banner with queue reload, and empty queue state (`Edge Case 10`) in `src/frontend/src/features/admin/__tests__/ModerationQueueAndDetail.test.tsx`

### Implementation for User Story 1

- [x] T023 [P] [US1] Create Java 21 Record DTOs (`ModerationQueueItemDto`, `ModerationQueuePageDto`, `RecipeModerationDetailDto`, `ApproveRecipeRequest`, `RejectRecipeRequest` with `notes` max 950 chars, `RequestRevisionRequest` with `@NotBlank @Size(min = 10, max = 1000) String message`, `BulkModerationRequest` with `@Size(max = 20)`, `ModerationResultDto`, `BulkModerationResultDto`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/dto/`
- [x] T024 [P] [US1] Create Java 21 Record DTOs (`IngredientProposalItemDto`, `IngredientProposalPageDto`, `ApproveIngredientProposalRequest` with `canonicalName` max 100 chars, `MergeIngredientProposalRequest`, `RejectIngredientProposalRequest` with `@NotBlank @Size(min = 5, max = 500) String reason`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/dto/`
- [x] T025 [US1] Implement `AdminRecipeModerationRepository` (FIFO `PENDING` recipe & `recipe_revisions` query, full preview + diff reader, conditional OCC `UPDATE recipes ... WHERE id = ? AND status = 'PENDING' AND version = ?`, `recipe_status_history` insert using column `message` without modifying `com.wikicook.recipe.domain.Recipe`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/AdminRecipeModerationRepository.java`
- [x] T026 [US1] Implement `RecipeModerationService` enforcing self-moderation guard (`403`), state transition & OCC checks (`422` / `409`), atomic batch `<= 20` processing, `RecipeSearchIndexFacade.reindex(recipeId)`, `AuditWriter.write`, and `RecipePublishedEvent` / `RecipeRevisionApprovedEvent` publication in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/RecipeModerationService.java`
- [x] T027 [US1] Implement `AdminModerationController` (`GET /api/v1/admin/moderation/recipes`, `GET .../{recipeId}`, `POST .../{recipeId}/approve`, `POST .../{recipeId}/reject`, `POST .../{recipeId}/request-revision`, `POST .../bulk` annotated `@ModeratorOnly`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminModerationController.java`
- [x] T028 [US1] Implement `AdminIngredientProposalRepository` and `IngredientProposalService` (`pg_trgm` nearest match, approve, merge repointing references + `DietaryNoticeWriteRepository`, reject transitioning `PENDING` recipes to `REVISION_REQUESTED`, `AuditWriter.write`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/AdminIngredientProposalRepository.java` and `src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/IngredientProposalService.java`
- [x] T029 [US1] Implement `AdminIngredientProposalController` (`GET /api/v1/admin/ingredient-proposals`, `POST .../{proposalId}/approve`, `POST .../{proposalId}/merge`, `POST .../{proposalId}/reject` annotated `@ModeratorOnly`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminIngredientProposalController.java`
- [x] T030 [P] [US1] Implement `RejectOrRevisionDialog.tsx` (`AD04`), `ModerationQueuePage.tsx` (`AD02`), and `ModerationDetailPage.tsx` (`AD03`) using `strings.vi.ts` and `adminApi.ts` in `src/frontend/src/features/admin/components/RejectOrRevisionDialog.tsx` and `src/frontend/src/features/admin/pages/`
- [x] T031 [P] [US1] Implement `IngredientProposalsPage.tsx` (`AD11`) supporting Approve (aisle + allergens), Merge into existing, and Reject actions in `src/frontend/src/features/admin/pages/IngredientProposalsPage.tsx`
- [x] T032 [US1] Execute `US1` & `AD11` backend and frontend tests (`RecipeModerationServiceTest`, `AdminModerationControllerIT`, `IngredientProposalServiceTest`, `AdminIngredientProposalControllerIT`, `ModerationQueueAndDetail.test.tsx`) and confirm green status

**Checkpoint**: `US1` Recipe Moderation Queue and `AD11` Proposed Ingredient Triage are complete and independently verified.

---

## Phase 4: User Story 2 — Community Report Processing Queue (Priority: P1) 🎯 MVP

**Goal**: Deliver 4-target community report submission (`RECIPE`, `REVIEW`, `COOKSNAP`, `USER`), auto-quarantine forensic logging (`CONTENT_AUTO_QUARANTINED` at `>= 10` open reports), Staff conflict-of-interest shielding (`403` for Moderators), and target-level batch report resolution (`AD05`–`AD06`: Hide, Delete, Warn, Suspend `1..30` days, Dismiss/Restore with lock-free rating sync).

**Independent Test**: Submit reports against a review/recipe/user, verify 10th report auto-quarantines a review with `CONTENT_AUTO_QUARANTINED` (`actorId = null`), log in as Moderator on `/admin/reports`, resolve or dismiss reports within 3 clicks (`SC-004`), verify rating recalculates without bumping `recipes.version`, and verify reports on Staff content return `403` for Moderators.

### Tests for User Story 2 (Write FIRST, confirm FAIL) ⚠️

- [x] T033 [P] [US2] Create unit tests in `ReportModerationServiceTest.java` covering target-level batch resolution (`HIDE_CONTENT`, `DELETE_CONTENT`, `WARN_USER`, `SUSPEND_USER` `1..30` days via `AccountAdminFacade.suspend`, `DISMISS` restoring auto-quarantined items via `CommunityModerationFacade`), Staff target shield (`403 STAFF_REPORT_RESTRICTED`, `Edge Case 8`), and `409 MODERATION_CONFLICT` when already resolved (`FR-008`, `FR-009`, `FR-020`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/ReportModerationServiceTest.java`
- [x] T034 [P] [US2] Create Testcontainers PostgreSQL 16 integration tests in `AdminReportControllerIT.java` verifying `POST /api/v1/recipes/{id}/reports` & `POST /api/v1/users/{id}/reports` (`201`, duplicate `409`, self-report `403`), auto-quarantine at 10 reports writing `CONTENT_AUTO_QUARANTINED` (`actor_id IS NULL`), `DISMISS` restoring `VISIBLE` & recalculating `rating_avg` without bumping `recipes.version` (`Edge Case 12`), Staff shield `403`, and concurrent resolution `409` in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminReportControllerIT.java`
- [x] T035 [P] [US2] Create Vitest component tests in `ReportsAndProposals.test.tsx` verifying `AD05` target filter chips & empty queue state (`Edge Case 10`), `AD06` violation history & resolution radio controls (`1/7/30` day chips), and `AD11` proposal interactions in `src/frontend/src/features/admin/__tests__/ReportsAndProposals.test.tsx`

### Implementation for User Story 2

- [x] T036 [P] [US2] Extend `ReportRepository.java` (`existsByRecipeIdAndReporterId`, `existsByReportedUserIdAndReporterId`), `ReviewReportService.java` (inject `AuditWriter` to log `CONTENT_AUTO_QUARANTINED` with `actorId = null` at `>= 10` open reports + implement `reportRecipe` & `reportUser` with `details` max 1000 chars), and `ReviewReportController.java` (`POST /api/v1/recipes/{recipeId}/reports`, `POST /api/v1/users/{userId}/reports`) in `src/backend/wikicook-app/src/main/java/com/wikicook/review/`
- [x] T037 [P] [US2] Create Java 21 Record DTOs (`ReportQueueItemDto`, `ReportQueuePageDto`, `ReportDetailDto`, `ResolveReportRequest` with `reason` max 500 chars and `suspensionDays` `1..30`, `ReportResolutionResultDto`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/dto/`
- [x] T038 [US2] Implement `AdminReportQueryRepository` (open reports ordered by `autoQuarantined DESC, created_at ASC`, filtering out `MODERATOR`/`ADMINISTRATOR` targets for non-Admin callers, atomic target-level `UPDATE reports SET status = ?, handled_by = ?, handled_at = now() WHERE ... AND status = 'OPEN'`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/AdminReportQueryRepository.java`
- [x] T039 [US2] Implement `ReportModerationService` enforcing Staff shield (`403`), invoking `CommunityModerationFacade` (`hide`/`restore`/`delete`), `AccountAdminFacade.suspend`, recipe takedown (`ARCHIVED` + `RecipeArchivedEvent`), `ModerationActionRepository.save`, and `AuditWriter.write` (`REPORT_RESOLVED`, `REPORT_DISMISSED`, `CONTENT_RESTORED`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/ReportModerationService.java`
- [x] T040 [US2] Implement `AdminReportController` (`GET /api/v1/admin/reports`, `GET .../{reportId}`, `POST .../{reportId}/resolve` annotated `@ModeratorOnly`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminReportController.java`
- [x] T041 [P] [US2] Implement `ReportsQueuePage.tsx` (`AD05`) and `ReportDetailPage.tsx` (`AD06`) in `src/frontend/src/features/admin/pages/`
- [x] T042 [US2] Execute `US2` backend and frontend tests (`ReportModerationServiceTest`, `AdminReportControllerIT`, `ReportsAndProposals.test.tsx`) and confirm green status

**Checkpoint**: `US2` Report Resolution Queue and full 4-target reporting are complete and verified.

---

## Phase 5: User Story 3 — User Account Governance & Ban Cascade (Priority: P2)

**Goal**: Deliver `@ModeratorOnly` masked-email user search and violation dossier (`AD07`), reusing `010`'s `AccountAdminController` for role/sanction mutations (`<= 30`-day Moderator cap, Admin-only ban/reinstatement/role change, Last-Admin & 5-min reauth rules) and cascading permanent bans (`AccountBannedEvent`) to archive `PUBLISHED` recipes and reject `PENDING` submissions.

**Independent Test**: Search users by name/email prefix on `/admin/users` (verifying `n***@gmail.com` masking), view a user's dossier, verify Moderator can suspend `<= 30` days but receives `403` on ban/role/reinstatement, and ban a user as Administrator to verify their `PUBLISHED` recipes become `ARCHIVED` and `PENDING` recipes become `REJECTED`.

### Tests for User Story 3 (Write FIRST, confirm FAIL) ⚠️

- [x] T043 [P] [US3] Create unit tests in `AdminUserQueryServiceTest.java` verifying email masking (`n***@gmail.com`), search by `display_name` and email prefix, exclusion of `is_system = true` accounts, and combined `moderation_actions` + `user_suspensions` dossier ordering (`FR-010`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/AdminUserQueryServiceTest.java`
- [x] T044 [P] [US3] Create Testcontainers PostgreSQL 16 integration tests in `AdminUserGovernanceIT.java` verifying `GET /api/v1/admin/users` & `/{id}/dossier`, Moderator `<= 30`-day suspension vs `403` on ban/role/reinstatement (`FR-011`, `Edge Case 7`, `SC-005`), existing content preserved on suspension (`Edge Case 4`), and `AccountBannedEvent` archiving `PUBLISHED` recipes (`featured_position = NULL`) and rejecting `PENDING` recipes on permanent ban (`Edge Case 5`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminUserGovernanceIT.java`
- [x] T045 [P] [US3] Create Vitest component tests in `AdminUsersPage.test.tsx` verifying 300ms debounced search, masked email display, Moderator hiding role selector / permanent ban / reinstate controls, and Administrator double-confirmation ban dialog in `src/frontend/src/features/admin/__tests__/AdminUsersPage.test.tsx`

### Implementation for User Story 3

- [x] T046 [P] [US3] Create Java 21 Record DTOs (`AdminUserListItemDto`, `AdminUserPageDto`, `AdminUserDossierDto`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/dto/`
- [x] T047 [US3] Implement `AdminAccountBanListener` (`PUBLISHED -> ARCHIVED` with `archived_at = now()`, `featured_position = NULL`, `RecipeArchivedEvent`; `PENDING -> REJECTED` with `recipe_status_history.message`) handling `AccountBannedEvent` synchronously in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/listener/AdminAccountBanListener.java`
- [x] T048 [US3] Implement `AdminUserQueryRepository` and `AdminUserQueryService` (masked email formatting, paginated search, combined infraction dossier, and batch `findActorDisplayNamesByIds` lookup) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/AdminUserQueryRepository.java` and `src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/AdminUserQueryService.java`
- [x] T049 [US3] Implement `AdminUserController` (`GET /api/v1/admin/users` and `GET /api/v1/admin/users/{id}/dossier` annotated `@ModeratorOnly`; `GET /api/v1/admin/users/actors?ids=...` returning `Map<Long, String>` annotated `@AdministratorOnly`, preserving `010`'s `/api/v1/admin/users/{id}/*` endpoints) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminUserController.java`
- [x] T050 [P] [US3] Implement `AdminUsersPage.tsx` (`AD07`) integrating list/dossier read APIs with `010`'s role, suspension (`1/7/14/30` days), permanent ban, and reinstatement endpoints in `src/frontend/src/features/admin/pages/AdminUsersPage.tsx`
- [x] T051 [US3] Execute `US3` backend and frontend tests (`AdminUserQueryServiceTest`, `AdminUserGovernanceIT`, `AdminUsersPage.test.tsx`) and confirm green status

**Checkpoint**: `US3` User Account Governance and permanent ban recipe cascade are complete and verified.

---

## Phase 6: User Story 4 — Master Category & Taxonomy Management (Priority: P2)

**Goal**: Deliver `@AdministratorOnly` CRUD and soft deactivation (`is_active = false`) across Categories, Cuisines, Tags (`TAG|EQUIPMENT|METHOD`), and Master Ingredients (`AD08`), blocking hard deletes on referenced items (`422 TAXONOMY_IN_USE`), rejecting case-insensitive duplicate names (`409`), writing `dietary_notices`, and reindexing affected `PUBLISHED` recipes.

**Independent Test**: As Administrator on `/admin/taxonomy`, create, rename, and deactivate Categories, Cuisines, Tags, and Ingredients; verify duplicate name returns `409`, deleting an in-use item returns `422 TAXONOMY_IN_USE`, deactivating an ingredient writes `dietary_notices` (`INGREDIENT_REMOVED`), and Moderator receives `403`.

### Tests for User Story 4 (Write FIRST, confirm FAIL) ⚠️

- [x] T052 [P] [US4] Create unit tests in `AdminTaxonomyServiceTest.java` covering create/update/status-change across all 4 tabs (`name` max `60` for category/cuisine/tag, max `100` for ingredient), slug generation, case-insensitive duplicate `409` (`US4 AC5`), hard-delete guard `422 TAXONOMY_IN_USE` (`Edge Case 6`), `dietary_notices` (`INGREDIENT_REMOVED`, `ALLERGEN_REMOVED`), FTS reindex, and `AuditWriter.write` (`FR-012`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/AdminTaxonomyServiceTest.java`
- [x] T053 [P] [US4] Create Testcontainers PostgreSQL 16 integration tests in `AdminTaxonomyControllerIT.java` verifying `@AdministratorOnly` (`403` for Moderator on CRUD; `200` on `/lookups`), 4-tab pagination & recipe usage counts, `409` duplicate check, `422` in-use delete vs `204` unused delete, and `is_active = false` persistence in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminTaxonomyControllerIT.java`

### Implementation for User Story 4

- [x] T054 [P] [US4] Create Java 21 Record DTOs (`TaxonomyLookupsDto`, `AllergenChipDto`, `TaxonomyItemDto`, `TaxonomyPageDto`, `UpsertCategoryOrCuisineRequest` with `@NotBlank @Size(max = 60) String name`, `UpsertTagRequest` with `@NotBlank @Size(max = 60) String name` and `kind` `TAG|EQUIPMENT|METHOD`, `UpsertIngredientRequest` with `@NotBlank @Size(max = 100) String name` and `kind` `MEAT|SEAFOOD|EGG|DAIRY|HONEY|PLANT|OTHER`, `TaxonomyStatusRequest`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/dto/`
- [x] T055 [US4] Implement `AdminTaxonomyRepository` (paginated queries with published & total reference counts, case-insensitive/normalized uniqueness checks, `ingredient_allergens` replacement, lookup queries) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/AdminTaxonomyRepository.java`
- [x] T056 [US4] Implement `AdminTaxonomyService` enforcing uniqueness (`409`), `422 TAXONOMY_IN_USE` hard-delete guard, soft deactivation (`is_active = false`), `DietaryNoticeWriteRepository` notifications, `RecipeSearchIndexFacade.reindex`, and `AuditWriter.write` (`TAXONOMY_CREATED`, `TAXONOMY_UPDATED`, `TAXONOMY_DEACTIVATED`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/AdminTaxonomyService.java`
- [x] T057 [US4] Implement `AdminTaxonomyController` (`GET /api/v1/admin/taxonomies/lookups` `@ModeratorOnly`; `GET /api/v1/admin/taxonomies/{taxonomyType}`, `POST/PUT` for `categories|cuisines|tags|ingredients`, `PATCH .../{id}/status`, `DELETE .../{id}` annotated `@AdministratorOnly`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminTaxonomyController.java`
- [x] T058 [P] [US4] Implement `AdminTaxonomyPage.tsx` (`AD08` 4-tab view, allergen chips, aisle selector, create/edit modal, deactivation toggle & warning banner) in `src/frontend/src/features/admin/pages/AdminTaxonomyPage.tsx`
- [x] T059 [US4] Execute `US4` backend tests (`AdminTaxonomyServiceTest`, `AdminTaxonomyControllerIT`) and confirm green status

**Checkpoint**: `US4` Master Taxonomy Management is complete and verified.

---

## Phase 7: User Story 5 — Featured Recipe Curation (Priority: P2)

**Goal**: Deliver `@AdministratorOnly` homepage featured recipe curation (`AD09`: pin, unpin, search `PUBLISHED` candidates, and atomic `NULL`-then-assign reordering for positions `1..10`) compatible with non-deferrable `uq_recipes_featured` and never incrementing `recipes.version`.

**Independent Test**: As Administrator on `/admin/featured`, search a `PUBLISHED` recipe, pin it to position 1, pin a second to position 2, swap their order to `[2, 1]` (verifying `recipes.version` is unchanged and `GET /api/v1/recipes/featured` reflects the new order), verify an 11th pin returns `422 FEATURED_LIMIT_EXCEEDED`, and unpin.

### Tests for User Story 5 (Write FIRST, confirm FAIL) ⚠️

- [x] T060 [P] [US5] Create unit tests in `FeaturedRecipeCurationServiceTest.java` covering pin (`position` `1..10`), non-`PUBLISHED` rejection (`422`), 10-recipe cap (`422 FEATURED_LIMIT_EXCEEDED`), unpin (`NULL`), reorder validation, and `AuditWriter.write` (`RECIPE_FEATURED`, `FR-013`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/FeaturedRecipeCurationServiceTest.java`
- [x] T061 [P] [US5] Create Testcontainers PostgreSQL 16 integration tests in `AdminFeaturedRecipeControllerIT.java` verifying `@AdministratorOnly` (`403` for Moderator), candidate search, pin/unpin, atomic swap `[recipeB, recipeA]` via `PUT /api/v1/admin/featured-recipes/order` succeeding on non-deferrable `uq_recipes_featured` **without incrementing `recipes.version`**, 11th pin `422`, and parity with `GET /api/v1/recipes/featured` (`NFR-006`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminFeaturedRecipeControllerIT.java`
- [x] T062 [P] [US5] Create Vitest component tests in `AdminTaxonomyAndFeatured.test.tsx` verifying `AD08` 4-tab CRUD UI and `AD09` `X / 10` slot counter, candidate search, pin/unpin/reorder interactions, and 10-slot limit warning in `src/frontend/src/features/admin/__tests__/AdminTaxonomyAndFeatured.test.tsx`

### Implementation for User Story 5

- [x] T063 [P] [US5] Create Java 21 Record DTOs (`FeaturedRecipeAdminItemDto`, `CandidateRecipeDto`, `PinFeaturedRecipeRequest` with `@Min(1) @Max(10) Integer position`, `ReorderFeaturedRecipesRequest` with `@NotEmpty @Size(max = 10) List<@NotNull Long> orderedRecipeIds`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/dto/`
- [x] T064 [US5] Implement `AdminFeaturedRecipeRepository` executing native modifying SQL on `recipes.featured_position` without touching `recipes.version`, clearing `featured_position = NULL` before assigning `1..N` on reorder in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/AdminFeaturedRecipeRepository.java`
- [x] T065 [US5] Implement `FeaturedRecipeCurationService` enforcing `PUBLISHED` status, `1..10` slot limit (`422`), atomic reorder, and `AuditWriter.write` (`RECIPE_FEATURED`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/FeaturedRecipeCurationService.java`
- [x] T066 [US5] Implement `AdminFeaturedRecipeController` (`GET /api/v1/admin/featured-recipes`, `GET .../candidates`, `POST /api/v1/admin/featured-recipes`, `PUT .../order`, `DELETE .../{recipeId}` annotated `@AdministratorOnly`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminFeaturedRecipeController.java`
- [x] T067 [P] [US5] Implement `AdminFeaturedPage.tsx` (`AD09`) in `src/frontend/src/features/admin/pages/AdminFeaturedPage.tsx`
- [x] T068 [US5] Execute `US5` backend and `AD08`/`AD09` frontend tests (`FeaturedRecipeCurationServiceTest`, `AdminFeaturedRecipeControllerIT`, `AdminTaxonomyAndFeatured.test.tsx`) and confirm green status

**Checkpoint**: `US5` Featured Recipe Curation is complete and verified.

---

## Phase 8: User Story 6 — Platform Analytics Dashboard, Audit Trail & Admin Shell (Priority: P3)

**Goal**: Deliver the 8-KPI platform health dashboard with `view_count` popular recipes (`AD01`, `@ModeratorOnly`), extend `010`'s read-only `/api/v1/admin/audit-logs` (`AD10`, `@AdministratorOnly`) with `actorId`/`targetType` filters while keeping `AuditLogDto` 100% unchanged (`0% PII` per `010 NFR-009`, resolving actor names via `GET /api/v1/admin/users/actors?ids=...`: `"Hệ thống"` / `"Người dùng đã xóa"`), and wire the complete `AdminLayout`, Spec `090` `/admin/nutrition` slot, `AppLayout` `"Quản trị"` header link, and `routes.tsx` `RequireRole` guards.

**Independent Test**: Open `/admin` as Moderator to verify 8 KPI cards, sidebar queue badges, and popular recipes; verify `/admin/audit-logs` redirects Moderator to `/access-denied` (`403` on API); open `/admin/audit-logs` as Administrator to filter by actor/action/targetType/date and verify `/api/v1/admin/audit-logs` carries 0% PII while `/api/v1/admin/users/actors?ids=...` maps existing actors and UI renders `"Người dùng đã xóa"` for deleted accounts and `"Hệ thống"` for `actorId == null`.

### Tests for User Story 6 & Admin Shell (Write FIRST, confirm FAIL) ⚠️

- [x] T069 [P] [US6] Create unit tests in `AdminDashboardServiceTest.java` verifying 8 KPI aggregations, 7-day active session count, platform average rating, and top 5 popular recipes (`review_count DESC, rating_avg DESC, view_count DESC`, `FR-016`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/AdminDashboardServiceTest.java`
- [x] T070 [P] [US6] Create Testcontainers PostgreSQL 16 integration tests in `AdminDashboardAndAuditIT.java` verifying `GET /api/v1/admin/dashboard` (`@ModeratorOnly`), `GET /api/v1/admin/audit-logs` (`@AdministratorOnly`, `403` for Moderator, `NFR-002` `< 1s`, `0% PII` on `AuditLogDto`), `actorId` & `targetType` filters, and `GET /api/v1/admin/users/actors?ids=...` (`@AdministratorOnly`) returning existing display names while omitting deleted `users` rows (`FR-015`, `FR-019`, `Edge Case 11`) in `src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminDashboardAndAuditIT.java`
- [x] T071 [P] [US6] Create Vitest component tests in `AdminDashboardAndAudit.test.tsx` verifying `AD01` 8 KPI cards & popular recipes table (`Lượt xem`) and `AD10` read-only notice, filter controls, actor lookup (`"Người dùng đã xóa"` / `"Hệ thống"`), and JSON `details` inspection modal in `src/frontend/src/features/admin/__tests__/AdminDashboardAndAudit.test.tsx`
- [x] T072 [P] [US6] Create Vitest shell & RBAC tests in `AdminLayoutAndGuards.test.tsx` verifying `"Quản trị"` link visibility in `AppLayout.tsx`, `/admin/*` `RequireRole` protection (`NFR-003`, `NFR-005`), sidebar hiding `Danh mục`/`Nổi bật`/`Ước tính dinh dưỡng`/`Nhật ký kiểm toán` for Moderators, and `adminSlotRegistry` rendering `/admin/nutrition` for Spec `090` in `src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx`

### Implementation for User Story 6 & Admin Shell

- [x] T073 [P] [US6] Create Java 21 Record DTOs (`DashboardMetricsDto`, `PopularRecipeRowDto`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/dto/` (keeping `com.wikicook.auth.dto.AuditLogDto` 100% unchanged to preserve `010 NFR-009`)
- [x] T074 [US6] Extend `AuditService.java` (`Filter` adding optional `Long actorId` and `String targetType` while preserving backward-compatible constructor and keeping `AuditLogDto` untouched) and `AuditLogController.java` (`@RequestParam(required = false) Long actorId`, `@RequestParam(required = false) @Size(max = 30) String targetType`) in `src/backend/wikicook-app/src/main/java/com/wikicook/auth/`
- [x] T075 [US6] Implement `AdminDashboardRepository`, `AdminDashboardService`, and `AdminDashboardController` (`GET /api/v1/admin/dashboard` annotated `@ModeratorOnly`) in `src/backend/wikicook-app/src/main/java/com/wikicook/admin/`
- [x] T076 [P] [US6] Implement `AdminDashboardPage.tsx` (`AD01`), `AdminAuditLogsPage.tsx` (`AD10`), and `AdminNutritionSlotPage.tsx` (Spec `090` `/admin/nutrition` slot host) in `src/frontend/src/features/admin/pages/`
- [x] T077 [US6] Implement `AdminLayout.tsx` rendering the 9-link admin sidebar (`AD01`–`AD11` + `090` slot) with live queue badges (`pendingRecipes`, `openReports`, `proposedIngredients`) and role-gated link visibility in `src/frontend/src/features/admin/components/AdminLayout.tsx`
- [x] T078 [US6] Add `"Quản trị"` navigation link for `MODERATOR`/`ADMINISTRATOR` in `src/frontend/src/app/AppLayout.tsx` and mount `/admin/*` routes (`<RequireRole minRole="MODERATOR">` around `AdminLayout` and `<RequireRole minRole="ADMINISTRATOR">` around `/admin/taxonomy`, `/admin/featured`, `/admin/nutrition`, `/admin/audit-logs`) in `src/frontend/src/app/routes.tsx`
- [x] T079 [US6] Execute `US6` and shell/guard test suites (`AdminDashboardServiceTest`, `AdminDashboardAndAuditIT`, `AdminDashboardAndAudit.test.tsx`, `AdminLayoutAndGuards.test.tsx`) and confirm green status

**Checkpoint**: All 6 user stories (`US1`–`US6`), all 11 screens (`AD01`–`AD11`), and the Spec `090` sidebar slot are complete and independently verified.

---

## Phase 9: Polish, Full Quality Gates & Mirror Synchronization

**Purpose**: End-to-end verification across backend, frontend, C4 Level 3 boundaries, 0% PII compliance, and Spec Kit mirror parity.

- [x] T080 Execute full backend verification (`mvn -B verify` in `src/backend`) confirming 100% unit + Testcontainers PostgreSQL 16 integration test pass rate and JaCoCo `LINE >= 70%` & `BRANCH >= 70%` on `com.wikicook.admin.service` (`SC-001`–`SC-006`)
- [x] T081 [P] Execute full frontend verification (`npm run lint`, `npm test -- --run`, `npm run build` in `src/frontend`) confirming 0 ESLint errors, 100% Vitest pass rate, and clean production build
- [x] T082 Audit C4 Level 3 import boundaries across `src/backend/wikicook-app/src/main/java/com/wikicook/admin/` and `src/frontend/src/features/admin/` confirming zero unauthorized cross-feature imports, zero new dependencies in `pom.xml`/`package.json`, and 100% Vietnamese UI strings in `src/frontend/src/features/admin/strings.vi.ts`
- [x] T083 Validate end-to-end workflows and manual scenarios (`TC-MAN-100-01`..`03` and 0% PII in `audit_logs.details`) against `specs/100-admin-moderation/quickstart.md`
- [x] T084 Synchronize `specs/100-admin-moderation/` to `src/specs/100-admin-moderation/` and assert zero differences (`git diff --no-index specs/100-admin-moderation src/specs/100-admin-moderation`)

### Post-Merge QA Follow-up Fixes (`SCRUM-138`, `SCRUM-139`)

- [x] T085 (`SCRUM-138`) Scope `GET /api/v1/admin/dashboard` `openReports` to the caller's viewable report queue via `AdminReportQueryRepository.countOpenReportQueue(null, null, callerRole == Role.ADMINISTRATOR)` in `AdminDashboardService.getMetrics(Role)` and `AdminDashboardController` (removing the unscoped `open_reports` subquery from `AdminDashboardRepository.ScalarKpiSnapshot`, keeping `DashboardMetricsDto` contract unchanged); verified with `AdminDashboardServiceTest` (4/4) and `ReportModerationServiceTest` (10/10) plus `AdminDashboardAndAuditIT` integration test coverage.
- [x] T086 (`SCRUM-139`) Wrap `AdminAuditLogsPage.tsx` and `AdminUsersPage.tsx` tables in `.admin-table-scroll` (`overflowX: 'auto'`, `min-width` on `.sx-table`, `white-space: nowrap` on `th`, `overflow-wrap: normal` on `td`) and switch `AdminUsersPage.tsx` to `.admin-users-grid` (stacking below `900px`) in `src/frontend/src/styles/wikicook-web.css` so narrow viewports (`360px`–`1024px`) scroll horizontally instead of breaking headers/cells into single characters; verified with `npm run lint` (0 errors), `npx vitest run src/features/admin` (16/16), and `npm run build`.

### Post-Merge Feature Enhancement — `ADMINISTRATOR` Admin-Only SPA Isolation (`FR-021`, `010 FR-011`)

> **Constraint**: Enforce isolation strictly at the frontend router/UI layer (`MODERATOR` and lower roles retain existing behavior; backend RBAC / `RoleHierarchy` MUST remain unchanged).

- [ ] T087 [P] Add failing TDD unit/guard tests for `isAdminAreaPath`, `postSignInPath`, `RedirectIfAuthenticated`, and `RedirectAdminToDashboard` (verifying `MODERATOR`, `MEMBER`, `guest`, and `offline` still render non-admin pages) in `src/frontend/src/shared/api/safeRedirect.test.ts` and `src/frontend/src/features/auth/__tests__/guards.test.tsx`
- [ ] T088 Implement `isAdminAreaPath`, `postSignInPath` (keep `?redirect=/admin/...` for `ADMINISTRATOR`, ignore redirects outside `/admin`), role-aware `RedirectIfAuthenticated`, and `RedirectAdminToDashboard` (wait during `loading`, redirect `ADMINISTRATOR` to `/admin`) in `src/frontend/src/shared/api/safeRedirect.ts` and `src/frontend/src/features/auth/guards.tsx`
- [ ] T089 [P] Add failing TDD tests for `ADMINISTRATOR` redirects on `LoginPage`, `AuthCallbackPage`, and `ReauthConfirmPage` (preserving `?redirect=/admin/...`, keeping `<ReauthConfirmPage />` compatible without `<AuthProvider>`) in `src/frontend/src/features/auth/__tests__/LoginPage.test.tsx`, `src/frontend/src/features/auth/__tests__/AuthCallbackPage.test.tsx`, and `src/frontend/src/features/auth/__tests__/ReauthConfirmPage.test.tsx`
- [ ] T090 Route `ADMINISTRATOR` via `postSignInPath` after email/password login and Google OAuth callback, add configurable `redirectTo = '/'` to `useSignOut`, and route `ReauthConfirmPage` back-link to `/admin` for `ADMINISTRATOR` (reading optional `AuthContext`) in `src/frontend/src/features/auth/pages/LoginPage.tsx`, `src/frontend/src/features/auth/pages/AuthCallbackPage.tsx`, `src/frontend/src/features/auth/hooks/useSignOut.ts`, `src/frontend/src/features/auth/pages/ReauthConfirmPage.tsx`, and `src/frontend/src/features/auth/strings.vi.ts`
- [ ] T091 [P] Add failing TDD tests for `AdminLayout` sidebar `"Đăng xuất"` button, hidden `"Về trang công khai"`, and `/admin` logo link for `ADMINISTRATOR` (while `MODERATOR` retains `/` logo and `"Về trang công khai"`) in `src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx`
- [ ] T092 Add `sidebar.signOut` (`'Đăng xuất'`) to `src/frontend/src/features/admin/strings.vi.ts`, update `AdminLayout.tsx` with sign-out (`useSignOut(isAdministrator ? '/login' : '/')`), hidden `"Về trang công khai"`, and `/admin` logo for `ADMINISTRATOR`, and add responsive `.admin-layout__logout` CSS in `src/frontend/src/styles/wikicook-web.css`
- [ ] T093 [P] Add failing router isolation tests in `src/frontend/src/app/App.test.tsx` verifying `ADMINISTRATOR` accessing `/`, `/search`, `/meal-planner`, `/shopping-list`, `/saved`, `/recipes/*`, `/profiles/*`, `/profile/*`, `/cooking/*`, `/access-denied`, and unknown URLs (including `/admin/*` unknown paths) redirects to `/admin` while `MODERATOR` retains public/member access
- [ ] T094 Wrap `cooking/:recipeId` and `AppLayout` routes with `<RedirectAdminToDashboard />` and add catch-all `*` redirect inside `/admin` in `src/frontend/src/app/routes.tsx` (without modifying backend RBAC / `RoleHierarchy`)
- [ ] T095 Add Playwright E2E tests in `src/frontend/e2e/admin-isolation.spec.ts` (and role option in `src/frontend/e2e/fakeAuthApi.ts`) verifying full `ADMINISTRATOR` isolation, sidebar sign-out to `/login`, `360px` viewport layout, and `MODERATOR` parity, then verify `npm run lint`, `npm test`, `npm run build`, and Playwright E2E pass in `src/frontend` and confirm 0-diff sync with `src/specs/`

### Post-Merge Feature Enhancement — `ADMINISTRATOR` Published Recipe Search & Soft-Archive (`US6`, `AD01`)

- [x] T096 Add `@AdministratorOnly` backend endpoints `GET /api/v1/admin/moderation/recipes/published` and `POST /api/v1/admin/moderation/recipes/{recipeId}/archive` (switching `AdminModerationController` to method-level `@ModeratorOnly` / `@AdministratorOnly`), `PublishedRecipeItemDto`, `PublishedRecipePageDto`, `ArchivePublishedRecipeRequest`, repository/service logic (OCC `409`, `featured_position = NULL`, close pending revisions/open reports, `recipe_status_history`, FTS `reindex`, `"RECIPE_ARCHIVED"` 0% PII audit, `RecipeArchivedEvent`), verified with `RecipeModerationServiceTest` and `AdminModerationControllerIT`.
- [x] T097 Add `ADMINISTRATOR`-only "Công thức đã xuất bản" section (search + pagination), "Xóa công thức" actions on both Popular & Published tables (`overflowX: 'auto'` 360px-safe), shared confirmation modal (reason ≤ 500 chars), and `200`/`409` KPI+table refresh in `AdminDashboardPage.tsx`, `adminApi.ts`, `types.ts`, `strings.vi.ts`, verified with `AdminDashboardAndAudit.test.tsx`.

---

## Dependencies & Execution Order

```mermaid
flowchart TD
    P1["Phase 1: Setup & Quality Gate Infrastructure (T001-T005)"] --> P2["Phase 2: Foundational V503 & Cross-Module Contracts (T006-T017)"]
    P2 --> US1["Phase 3: US1 Recipe Queue & AD11 Proposals - P1 MVP (T018-T032)"]
    P2 --> US2["Phase 4: US2 Community Report Resolution - P1 MVP (T033-T042)"]
    P2 --> US3["Phase 5: US3 User Governance & Ban Cascade - P2 (T043-T051)"]
    P2 --> US4["Phase 6: US4 Master Taxonomy CRUD - P2 (T052-T059)"]
    P2 --> US5["Phase 7: US5 Featured Recipe Curation - P2 (T060-T068)"]
    US1 & US2 & US3 & US4 & US5 --> US6["Phase 8: US6 Dashboard, Audit Trail & Admin Shell - P3 (T069-T079)"]
    US6 --> P9["Phase 9: Polish, Quality Gates & Mirror Sync (T080-T084)"]
```

### Parallel Execution Examples

- **Foundational (Phase 2)**: Test suites `T006`, `T007`, `T008` run in parallel; contract implementations `T010`–`T016` touch separate packages and can be authored concurrently once `T009` (`V503__admin.sql`) is in place.
- **MVP Stories (`US1` & `US2`)**: Test tasks `T018`–`T022` (`US1`) and `T033`–`T035` (`US2`) are independent; frontend pages (`T030`, `T031`, `T041`) can be built against `types.ts` + MSW mocks in parallel with backend services.
- **Governance & Curation (`US3`, `US4`, `US5`)**: Operate on distinct controllers, services, repositories, and React pages after Phase 2 completes.

## Implementation Strategy

1. **MVP First (`Phase 1` + `Phase 2` + `US1` + `US2`)**: Delivers daily operational moderation (recipe queue, proposed ingredients, and community report resolution) with full Testcontainers & Vitest coverage.
2. **Governance & Curation (`US3` + `US4` + `US5`)**: Adds user directory/dossier & ban cascade, 4-tab master taxonomy management, and homepage featured curation (`1..10`).
3. **Observability & Shell Polish (`US6` + `Phase 9`)**: Completes KPI dashboard, extended forensic audit viewer, full admin shell/router integration, and `mvn verify` + `npm run build` sign-off.
