# Research: Admin Dashboard & Content Moderation – 100

**Feature**: [spec.md](spec.md) | **Plan**: [plan.md](plan.md) | **Date**: 2026-11-28 | **Status**: Aligned with `origin/main` (`010`, `011`, `020`, `030`, `031`, `040`, `050`, `070`)

This document records all Phase 0 & Phase 1 technical research decisions for the **100-admin-moderation** module, following the **Decision / Rationale / Alternatives considered** structure. It updates the initial 2026-11-10 draft to match the exact Flyway migrations (`V001`–`V501`), Java facades, and React SPA architecture already merged onto `origin/main`.

---

## R1. Optimistic Concurrency Control (OCC), `recipe_status_history.message` & Race Condition Prevention

- **Decision**:
  1. **Conflict-Free Recipe Moderation Queries (Preserving `com.wikicook.recipe.domain.Recipe`)**:
     - To avoid merge conflicts with feature `060-recipe-editor`, `com.wikicook.recipe.domain.Recipe` on `main` is **kept untouched**.
     - `com.wikicook.admin.repository.AdminRecipeModerationRepository` executes conditional SQL updates checking both `status = 'PENDING'` and `version = :expectedVersion`:
       ```sql
       UPDATE recipes
          SET status = :nextStatus,
              published_at = CASE WHEN :nextStatus = 'PUBLISHED' THEN COALESCE(published_at, now()) ELSE published_at END,
              version = version + 1,
              updated_at = now()
        WHERE id = :recipeId
          AND status = 'PENDING'
          AND version = :expectedVersion;
       ```
     - Similarly, when moderating a pending revision (`recipe_revisions.status = 'PENDING'`) of an already-published recipe (`AD03-ReviewDetail`), the repository checks `recipe_revisions.version = :expectedRevisionVersion` and `recipes.version = :expectedRecipeVersion`, copies the approved JSONB snapshot into `recipes` + child tables, increments `version`, and marks the revision `APPROVED` (`decided_at = now()`).
     - When `0` rows match the conditional update, the service inspects the current row:
       * Missing row → `404 RECIPE_NOT_FOUND`.
       * Status is `DRAFT` or `ARCHIVED` (invalid state transition, FR-017) and `version == expectedVersion` → `422 INVALID_RECIPE_TRANSITION`.
       * `version != expectedVersion` or another moderator already transitioned `PENDING` → `409 MODERATION_CONFLICT` with message *"Nội dung này đã được xử lý bởi Moderator khác. Vui lòng làm mới danh sách."*
  2. **Canonical Column Name on `recipe_status_history` (`V203__recipe_revisions_history.sql`)**:
     - In `V203`, the column storing rejection reasons and revision instructions is named **`message VARCHAR(1000)`** (not `notes`), accompanied by `revision_id BIGINT REFERENCES recipe_revisions ON DELETE CASCADE` and `CONSTRAINT chk_recipe_status_history_message CHECK (to_status NOT IN ('REJECTED', 'REVISION_REQUESTED') OR message IS NOT NULL)`.
     - Every recipe moderation transition inserts into `recipe_status_history(recipe_id, revision_id, from_status, to_status, actor_id, message)` using a formatted `message` (e.g., `"[Chất lượng thấp] Ảnh bìa mờ, các bước thiếu thời gian nấu."` for `REJECTED`, or the mandatory revision guidance for `REVISION_REQUESTED`).
  3. **Target-Level Concurrency Control for Reports Queue (`reports` from `V501__community.sql`)**:
     - Reports reference their subject via 4 mutually exclusive foreign keys (`recipe_id`, `review_id`, `cooksnap_id`, `reported_user_id` with `chk_reports_single_target`).
     - Resolving any report atomically batch-closes all `OPEN` reports targeting the same entity:
       ```sql
       UPDATE reports
          SET status = :resolutionStatus,
              handled_by = :moderatorId,
              handled_at = now()
        WHERE review_id = :targetReviewId
          AND status = 'OPEN';
       ```
     - If `0` rows are updated, another moderator already resolved the target, and the service throws `409 MODERATION_CONFLICT`.
  4. **Scoped RFC 7807 `ProblemDetail` Error Mapping**:
     - `AdminExceptionHandler` maps domain-specific admin exceptions (`ModerationConflictException` → `409`, `SelfModerationForbiddenException` → `403`, `StaffReportRestrictedException` → `403`, `InvalidModerationStateException` → `422`, `TaxonomyInUseException` → `422`, `DuplicateTaxonomyNameException` → `409`, `FeaturedLimitExceededException` → `422`, `AdminResourceNotFoundException` → `404`) with both `type` URI (`https://wikicook.com/errors/...`) and `code` property.
     - `AdminExceptionHandler` **never** catches `AccessDeniedException`, `AuthException`, or generic `Exception`, delegating method-security `403`s to `auth`'s `SecurityExceptionAdvice` and unexpected `500`s to `common`'s `GlobalExceptionHandler`.
  5. **YAGNI Rationale for Deferring WebSocket / Redis Presence (`[OQ-100-03]`)**:
     - Conditional versioned updates and target-level batch report updates guarantee 100% consistency in PostgreSQL without Redis or STOMP brokers.
- **Rationale**: Resolves `[OQ-100-03]`, aligns with `V202`/`V203`/`V501`, prevents `060` merge conflicts, and satisfies FR-001..FR-007, FR-017, SC-002, SC-006.
- **Alternatives considered**:
  - Modifying `com.wikicook.recipe.domain.Recipe` to map all 30+ columns and child collections in `100`: Rejected because it creates guaranteed merge conflicts with `060-recipe-editor` and risks accidental overwrites of read-only columns.
  - Pessimistic locking while moderators inspect a submission: Rejected because human inspection takes minutes and cannot hold open JDBC transactions.

---

## R2. Append-Only Forensic Audit Trail (`V102`), `AuditWriter` Reuse & 0% PII Guarantee

- **Decision**:
  1. **Schema Provenance in `V102__audit_and_suspensions.sql` & Index Additions in `V503__admin.sql`**:
     - `V102__audit_and_suspensions.sql` already created `audit_logs` (`actor_id BIGINT` and `target_id BIGINT` deliberately without foreign keys), `idx_audit_logs_created`, `idx_audit_logs_target`, `audit_logs_reject_change()`, and trigger `trg_audit_logs_append_only`.
     - `V503__admin.sql` **must not** recreate `audit_logs` or its trigger; it only adds `idx_audit_logs_actor` on `(actor_id) WHERE actor_id IS NOT NULL` and `idx_audit_logs_action` on `(action, created_at DESC)` to satisfy NFR-002 ($< 1\text{s}$ filtered queries on `AD10`).
     - `com.wikicook.admin` does **not** define a duplicate `AuditLog` JPA entity.
  2. **Single Audit Write Path & 0% PII Enforcement**:
     - Every moderation and administrative write calls `com.wikicook.auth.api.AuditWriter#write(String action, Long actorId, String targetType, Long targetId, Map<String, Object> details)` inside the caller's `@Transactional` method.
     - `AuditService.rejectPersonalData` recursively rejects keys `email` and `displayName` at any depth. All `100` audit payloads store **0% PII** (only IDs, status transitions, enum codes, positions, counts, and moderation notes/reasons).
     - Automated system actions (e.g., auto-quarantine at 10 reports) pass `actorId = null` (never `0`).
     - `ROLE_CHANGED` continues to use `010`'s existing JSON keys `{"from": "MEMBER", "to": "CONTRIBUTOR"}` written by `AccountAdminService.changeRole`.
  3. **Extending `AuditLogController` (`GET /api/v1/admin/audit-logs`) & Decoupled Actor Lookup for `AD10-AuditLog`**:
     - Instead of creating a duplicate controller in `admin`, `AuditLogController` and `AuditService.Filter` in `com.wikicook.auth` are extended **only** with optional query parameters `actorId` (`Long`) and `targetType` (`String`, max 30 chars) alongside existing `action`, `targetId`, `from`, `to`, `page`, `size`.
     - **Preserving `010 NFR-009` (`AuditLogIT`)**: `com.wikicook.auth.dto.AuditLogDto` keeps 100% of its existing fields unchanged (`0% PII` — zero `displayName` or `email` anywhere on `/api/v1/admin/audit-logs` responses), guaranteeing zero regression on `AuditLogIT#entriesSurviveDeletionOfTheAccountAnonymized` and `AuditLogIT#signInEntriesHoldNoPersonalData`.
     - Actor display name resolution for `AD10-AuditLog` is decoupled into a dedicated batch lookup endpoint `GET /api/v1/admin/users/actors?ids=...` (`@AdministratorOnly`, returning `Map<Long, String>` of `userId -> displayName` for existing accounts in `users`) on `AdminUserController` (`com.wikicook.admin`):
       * On `AD10` UI, `actorId == null` renders `"Hệ thống"`;
       * `actorId` present in the returned map renders the mapped `displayName`;
       * `actorId != null` absent from the map (account erased via `011` GDPR deletion) renders `"Người dùng đã xóa"`.
- **Rationale**: Resolves `[OQ-100-02]`, preserves C4 Level 3 single ownership of `audit_logs` in `auth`, and satisfies FR-014, FR-015, FR-019, NFR-002, NFR-004, SC-003.
- **Alternatives considered**:
  - Creating `AdminAuditLogController` at `/api/v1/admin/audit` alongside `/api/v1/admin/audit-logs`: Rejected to eliminate duplicate routes and entity mappings.

---

## R3. Community Reports, Auto-Quarantine (`>= 10`) & `CommunityModerationFacade` (`070` Integration)

- **Decision**:
  1. **Completing `reports` Constraints in `V503__admin.sql` & Full 4-Target Reporting**:
     - `V501__community.sql` created `reports` with `chk_reports_single_target`, `uq_reports_review_reporter`, `uq_reports_cooksnap_reporter`, and `idx_reports_status_created`.
     - `V503__admin.sql` adds the remaining two partial unique indexes (`uq_reports_recipe_reporter` and `uq_reports_user_reporter`) plus partial indexes on `status = 'OPEN'` per target column.
     - `com.wikicook.review` adds authenticated member endpoints `POST /api/v1/recipes/{recipeId}/reports` and `POST /api/v1/users/{userId}/reports` (enforcing self-report guard `403`, duplicate guard `409`, and target existence `404`, excluding `is_system` accounts) so all 4 filter chips on `AD05-Reports` (`Công thức`, `Đánh giá`, `Cooksnap`, `Người dùng`) are backed by real submission paths.
  2. **`com.wikicook.review.api.CommunityModerationFacade` (`[OQ-070-18]`, `UC-100-02 «include» UC-070-08`)**:
     - Implemented in `com.wikicook.review.service` so `com.wikicook.admin` never imports `review.domain` or `review.repository`.
     - Provides `hideReview(long reviewId)`, `restoreReview(long reviewId)`, `deleteReviewByModeration(long reviewId)`, `hideCooksnap(long cooksnapId)`, `restoreCooksnap(long cooksnapId)`, `deleteCooksnapByModeration(long cooksnapId)`, and read snapshots for `AD06-ReportDetail`.
     - Every review visibility change or deletion locks the parent `recipes` row (`SELECT id FROM recipes WHERE id = ? FOR UPDATE`) and invokes `ReviewRepository.updateRecipeRatingStats(recipeId)` via native SQL **without incrementing `recipes.version`**. Moderation hard-deletion removes stored WebP/thumbnail files after transaction commit via `TransactionSynchronization`.
     - `ReviewReportService` is wired with `AuditWriter` to write `action = "CONTENT_AUTO_QUARANTINED"` (`actorId = null`, `details = {"reportCount": openCount}`) whenever `openCount >= 10` transitions a visible review or Cooksnap to `HIDDEN`.
  3. **Staff Conflict-of-Interest Shield (Edge Case 8, `UC-100-02` AF 2.2)**:
     - Reports where the target recipe author, review author, Cooksnap uploader, or `reported_user_id` currently holds `MODERATOR` or `ADMINISTRATOR` role are excluded from queue listings for `ROLE_MODERATOR` and rejected with `HTTP 403` (`STAFF_REPORT_RESTRICTED`) if a Moderator fetches or attempts to resolve them directly; only `ROLE_ADMINISTRATOR` can view and resolve them.
  4. **`moderation_actions` Table (`V503__admin.sql`)**:
     - Records `HIDE`, `UNHIDE`, `DELETE`, and `WARN` actions against `review_id`, `cooksnap_id`, or `target_user_id` (`CHECK (num_nonnulls(review_id, cooksnap_id, target_user_id) = 1)`). Recipe report resolutions that archive/take down a recipe transition `recipes.status = 'ARCHIVED'`, write `recipe_status_history`, clear `featured_position`, emit `RecipeArchivedEvent`, and write `audit_logs`.
- **Rationale**: Satisfies FR-008, FR-009, FR-020, Edge Case 8, Edge Case 12, SC-004, and C4 Level 3 Dependency Rule 2.
- **Alternatives considered**:
  - Having `com.wikicook.admin` directly mutate `reviews`/`cooksnaps` tables via SQL: Rejected because it bypasses `070`'s post-commit Cooksnap file cleanup and violates `UC-100-02 «include» UC-070-08` encapsulation.

---

## R4. RBAC Boundaries, `AccountAdminFacade` Reuse & Permanent Ban Cascade (`AccountBannedEvent`)

- **Decision**:
  1. **Strict Reuse of `010` Account Sanction Endpoints & `AccountAdminFacade`**:
     - `100` reuses `AccountAdminController` (`PATCH /api/v1/admin/users/{id}/role`, `POST /api/v1/admin/users/{id}/suspension`, `POST /api/v1/admin/users/{id}/ban`, `POST /api/v1/admin/users/{id}/reinstatement`) for direct user actions on `AD07-Users`, and calls `AccountAdminFacade.suspend(...)` from `ReportModerationService` when a moderator chooses `"Đình chỉ tài khoản"` (`1`, `7`, or `30` days) inside `AD06-ReportDetail`.
     - `com.wikicook.admin` does **not** create a `UserSuspension` entity.
  2. **User Governance Read Model for `AD07-Users`**:
     - `AdminUserController` adds two read-only endpoints under `@ModeratorOnly` (avoiding collision with `010`'s `@AdministratorOnly` `GET /api/v1/admin/users/{id}`):
       * `GET /api/v1/admin/users`: paginated search (`query` matching `display_name` or email local-part prefix, optional `role` and `status` filters), returning masked email (`maskEmail`: first visible character + `***@` + domain, e.g. `n***@gmail.com`), role, status, active sanction end timestamp, and published recipe count; excludes `is_system = true` accounts.
       * `GET /api/v1/admin/users/{id}/dossier`: returns user summary (masked email), join timestamp, published recipe count, visible review count, open report count against the user/their content, warning count, and chronological infraction timeline combining `moderation_actions` (`WARN`/`HIDE`/`DELETE`) and `user_suspensions` (`SUSPENSION`/`BAN`).
  3. **Permanent Ban Content Cascade via `AccountBannedEvent` (`UC-100-03` AF 3.1, Edge Case 5)**:
     - `com.wikicook.auth.api.AccountBannedEvent(long userId, long actorId, String reason)` is published synchronously (`ApplicationEventPublisher.publishEvent`) inside `AccountAdminService.ban(...)`.
     - `AdminAccountBanListener` (`@EventListener`, joining the same transaction) transitions all `PUBLISHED` recipes of `userId` to `ARCHIVED` (`archived_at = now()`, `featured_position = NULL`, recording `recipe_status_history` and publishing `RecipeArchivedEvent` for each) and all `PENDING` recipes (and `PENDING` `recipe_revisions`) of `userId` to `REJECTED` (recording `recipe_status_history.message`).
- **Rationale**: Resolves `[OQ-100-01]`, preserves `010`'s `REAUTH_REQUIRED` and `LAST_ADMINISTRATOR` invariants, and satisfies FR-010, FR-011, Edge Cases 4–5, SC-005.
- **Alternatives considered**:
  - Having `AccountAdminService` directly update `recipes`: Rejected because `auth` has zero dependency on recipe tables (`architecture.md` §5.2).

---

## R5. Search Index Sync (`020`) & Non-Blocking AI Event Integration (`031`, `090`, `wikicook-ai`)

- **Decision**:
  1. **In-Transaction Full-Text Search Reindexing (`020`)**:
     - Whenever `100` transitions a recipe to `PUBLISHED`, approves a `recipe_revisions` update, merges an ingredient, or renames an active `ingredients`/`tags` entry used by published recipes, the service invokes `RecipeSearchIndexFacade.reindex(recipeId)` within the same transaction (`Propagation.REQUIRED`).
  2. **Canonical Cross-Module Events in `com.wikicook.common.event`**:
     - Placed in `com.wikicook.common.event` (`common` depends on no feature, `architecture.md` §5.3 Rule 4):
       ```java
       public record RecipePublishedEvent(long recipeId) {}
       public record RecipeRevisionApprovedEvent(long recipeId, boolean ingredientsOrServingsChanged) {}
       public record RecipeArchivedEvent(long recipeId) {}
       ```
  3. **Asynchronous Non-Blocking Listeners on `AiAsyncConfig.AI_TASK_EXECUTOR`**:
     - `com.wikicook.ai.config.AiAsyncConfig` (`wikicook-ai`) already declares `@EnableAsync` and `@Bean("aiTaskExecutor")` backed by Java 21 Virtual Threads (`SimpleAsyncTaskExecutor("ai-")`).
     - `RecipeEmbeddingEventListener` in `com.wikicook.aiplanner.embedding` listens with `@Async(AiAsyncConfig.AI_TASK_EXECUTOR)` + `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`:
       * On `RecipePublishedEvent` / `RecipeRevisionApprovedEvent`: builds embedding text, computes SHA-256 `content_hash`, calls `EmbeddingClient`, and upserts `recipe_embeddings` if changed.
       * On `RecipeArchivedEvent`: calls `RecipeEmbeddingRepository.deleteByRecipeId(event.recipeId())`.
       * All listener bodies catch `AiUnavailableException` and `RuntimeException`, logging warnings without throwing, so AI failures never affect moderation commits (FR-018, Edge Case 9, SC-001). Spec `090` subscribes to the exact same events for nutrition estimation.
- **Rationale**: Satisfies `020/contracts/integration.md` §1, `031/contracts/integration.md` §2, `090/contracts/integration.md` §2, FR-018, and NFR-001.
- **Alternatives considered**:
  - Waiting until the 03:00 nightly `EmbeddingReconcileJob`: Rejected because newly approved recipes should become semantically retrievable immediately when AI is available, while `EmbeddingReconcileJob` remains the durable catch-up safety net if the live call failed.

---

## R6. Taxonomy CRUD (`AD08`), Proposed Ingredients (`AD11` + `dietary_notices`), Featured Curation (`AD09`) & Dashboard (`AD01`)

- **Decision**:
  1. **Role Split Between Master Taxonomy (`AD08`, `@AdministratorOnly`) and Proposed Ingredients (`AD11`, `@ModeratorOnly`)**:
     - Master taxonomy CRUD (`/api/v1/admin/taxonomies/{categories|cuisines|tags|ingredients}`) is restricted to `@AdministratorOnly` (`FR-012`, `US4`).
     - `V503__admin.sql` adds `ingredients.is_active BOOLEAN NOT NULL DEFAULT true`. Deleting any taxonomy/ingredient item referenced by recipes is blocked with `422 TAXONOMY_IN_USE`; administrators deactivate it (`is_active = false`) instead. Case-insensitive/normalized name collisions return `409 DUPLICATE_TAXONOMY_NAME`.
     - Proposed ingredients queue (`/api/v1/admin/ingredient-proposals`, `AD11-IngredientProposals.dc.html`, `060 FR-007`) is open to `@ModeratorOnly` so Moderators can resolve `PROPOSED` ingredients alongside pending recipe submissions (`UC-100-01`):
       * Lists `ingredients WHERE status = 'PROPOSED'` FIFO with nearest `APPROVED` match via `pg_trgm` similarity on `name_normalized`, referencing recipes, and proposer.
       * **Approve**: sets `status = 'APPROVED'`, `is_active = true`, updates `name`/`name_normalized`, `kind`, `aisle_category_id`, replaces `ingredient_allergens`, and writes `audit_logs` (`INGREDIENT_PROPOSAL_APPROVED`).
       * **Merge (`Gộp vào có sẵn`)**: repoints `recipe_ingredients` (avoiding duplicate `(recipe_id, ingredient_id)` conflicts), `shopping_list_items`, and `user_aisle_preferences` to target `APPROVED` ingredient; for users in `user_excluded_ingredients` referencing the source ingredient, inserts target ingredient (`ON CONFLICT DO NOTHING`), removes source link, and writes `dietary_notices(user_id, kind = 'INGREDIENT_MERGED', subject_name, replacement_name)` (`V211`); deletes the merged proposal row and writes `audit_logs` (`INGREDIENT_PROPOSAL_MERGED`).
       * **Reject**: sets `status = 'REJECTED'`, `is_active = false`, transitions any `PENDING` recipes using it to `REVISION_REQUESTED` (recording `recipe_status_history.message`), inserts `dietary_notices` (`INGREDIENT_REMOVED`) if referenced in `user_excluded_ingredients`, and writes `audit_logs` (`INGREDIENT_PROPOSAL_REJECTED`).
     - Deactivating an ingredient on `AD08` writes `dietary_notices` (`INGREDIENT_REMOVED`) for users excluding it; removing an allergen link from an active ingredient writes `dietary_notices` (`ALLERGEN_REMOVED`) for users with that allergen.
  2. **Featured Recipe Curation (`AD09`, `@AdministratorOnly`) Without Version Bump or Unique Index Collision**:
     - `V503__admin.sql` adds `CONSTRAINT chk_recipes_featured_position CHECK (featured_position IS NULL OR featured_position BETWEEN 1 AND 10)` on `recipes`.
     - Because `uq_recipes_featured` (`V202`) is a **non-deferrable** partial unique index, `FeaturedRecipeCurationService.reorder(...)` executes inside one `@Transactional` method in two SQL steps:
       1. `UPDATE recipes SET featured_position = NULL WHERE featured_position IS NOT NULL` (or for the affected set);
       2. Batch-updates each selected `PUBLISHED` recipe to its target position `1..N` ($N \le 10$).
     - Pin, unpin, and reorder queries **never** modify `recipes.version`, and every change writes `audit_logs` (`action = "RECIPE_FEATURED"`).
  3. **Dashboard Metrics & `recipes.view_count` (`AD01`, `@ModeratorOnly`)**:
     - `V503__admin.sql` adds `ALTER TABLE recipes ADD COLUMN view_count INTEGER NOT NULL DEFAULT 0 CHECK (view_count >= 0);` so `AD01-Dashboard.dc.html`'s *Công thức phổ biến nhất* table (`Công thức`, `Đánh giá`, `Điểm`, `Lượt xem`) has a real schema column alongside `review_count` and `rating_avg`.
     - `GET /api/v1/admin/dashboard` aggregates all 8 KPI cards shown in `AD01` plus badge counts (`pendingRecipes`, `openReports`, `proposedIngredients`) used by the admin sidebar.
- **Rationale**: Satisfies FR-012, FR-013, FR-016, `060 FR-007`, `011 FR-019` (`dietary_notices`), and `AD01`/`AD08`/`AD09`/`AD11` visual parity.
- **Alternatives considered**:
  - Swapping `featured_position` row-by-row with JPA entities: Rejected because Hibernate flush order violates non-deferrable `uq_recipes_featured` and unnecessarily increments `recipes.version`.

---

## R7. Layered Package Structure, Frontend C4 Level 3 Boundaries & Quality Gates

- **Decision**:
  1. **Backend (`com.wikicook.admin`)**:
     - `controller/`: `AdminDashboardController`, `AdminModerationController`, `AdminReportController`, `AdminIngredientProposalController`, `AdminUserController`, `AdminTaxonomyController`, `AdminFeaturedRecipeController`, `AdminExceptionHandler`.
     - `service/`: `AdminDashboardService`, `RecipeModerationService`, `ReportModerationService`, `IngredientProposalService`, `AdminUserQueryService`, `AdminTaxonomyService`, `FeaturedRecipeCurationService`.
     - `repository/`: `AdminRecipeModerationRepository`, `AdminReportQueryRepository`, `ModerationActionRepository`, `AdminTaxonomyRepository`, `AdminIngredientProposalRepository`, `AdminUserQueryRepository`, `AdminDashboardRepository`, `DietaryNoticeWriteRepository`.
     - `domain/`: `ModerationAction`, `ModerationActionType`, `ReportResolutionAction`, `TaxonomyKind`.
     - `dto/`: Immutable Java 21 Records only (zero entity exposure).
     - `listener/`: `AdminAccountBanListener`.
     - `exception/`: Typed domain exceptions mapped to RFC 7807 `ProblemDetail`.
  2. **Frontend (`src/frontend/src/features/admin/`)**:
     - Every HTTP request goes exclusively through `src/frontend/src/shared/api/client.ts` (`api.*`).
     - 100% of Vietnamese labels, banners, validation messages, and empty/error states reside in `src/features/admin/strings.vi.ts`.
     - `AdminLayout.tsx` renders the 9-item sidebar matching `AD01`–`AD11`, hiding `@AdministratorOnly` links (`Danh mục`, `Nổi bật`, `Ước tính dinh dưỡng`, `Nhật ký kiểm toán`) when `account.role === 'MODERATOR'`.
     - Routes under `/admin` are guarded by `<RequireRole minRole="MODERATOR">`, with Admin-only child routes (`/admin/taxonomy`, `/admin/featured`, `/admin/nutrition`, `/admin/audit-logs`) further wrapped in `<RequireRole minRole="ADMINISTRATOR">`.
     - `AppLayout.tsx` renders a `"Quản trị"` navigation link in the header when the signed-in user has role `MODERATOR` or `ADMINISTRATOR`.
     - `src/features/admin/lib/adminSlotRegistry.ts` provides a clean extension point (modeled on `meal-planner/lib/aiPlannerEntry.ts`) so Spec `090` can register `NutritionAdminPage` into `/admin/nutrition` without touching `admin` internals.
  3. **Testing & JaCoCo Gate**:
     - Zero new Maven or npm libraries added (`Complexity Tracking` = 0 violations).
     - `wikicook-app/pom.xml` adds a JaCoCo `PACKAGE` rule enforcing `LINE >= 0.70` and `BRANCH >= 0.70` on `com.wikicook.admin.service`.
     - All backend services are unit-tested first (JUnit 5 + Mockito) and integration-tested on real **PostgreSQL 16 via Testcontainers** (`*IT.java`); frontend flows are tested with **Vitest + React Testing Library**.
- **Rationale**: Complies 100% with Constitution Principles I–V and `architecture.md` Sections 5.3 & 6.3.

---

## R8. PR #123 Review Decisions & Follow-up Scope (`SCRUM-95`, `SCRUM-129`)

- **Decision**:
  1. **Retain `moderation_actions.target_user_id ON DELETE CASCADE` (no schema change to `V503__admin.sql`)**:
     - `V503__admin.sql` (lines 15, 19–20) defines `target_user_id BIGINT NULL REFERENCES users(id) ON DELETE CASCADE` together with `CONSTRAINT chk_moderation_actions_single_target CHECK (num_nonnulls(review_id, cooksnap_id, target_user_id) = 1)`, matching `docs/analysis-and-design/database/full-schema.md` (`moderation_actions`, lines 842 & 846).
     - Changing `target_user_id` to `ON DELETE SET NULL` would clear the only non-null target column when a user account is permanently deleted under GDPR (`UC-011-04`), causing PostgreSQL to reject the `DELETE FROM users` with a `CHECK` constraint violation (`num_nonnulls(...) = 0`).
     - Immutable forensic audit evidence is preserved in `audit_logs` (`full-schema.md`, lines 864–875), where `actor_id` uses `ON DELETE SET NULL` (line 869) and `target_type`/`target_id` deliberately have no foreign key (line 871) so audit records survive target or user deletion.
  2. **Defer `recipes.view_count` increment to a Module `060` follow-up (no change to `RecipeDetailService`)**:
     - `RecipeDetailService.detail(long, Optional<Long>)` (`com.wikicook.recipe.service`, lines 44–45) belongs to Feature `060` and runs under `@Transactional(readOnly = true)`.
     - Module `100` (`com.wikicook.admin`) provides the `recipes.view_count` column (`V503__admin.sql`, lines 48–49) and reads it for the `AD01` popular recipes widget, but deliberately does not alter `060` read paths inside this feature's scope to preserve C4 Level 3 ownership boundaries. Incrementing `recipes.view_count` on public recipe views is tracked as a follow-up in Module `060`.
- **Rationale**: Keeps `V503__admin.sql` aligned with the ratified database schema and GDPR deletion invariants, preserves forensic immutability via `audit_logs`, and maintains strict module ownership boundaries between `060` and `100`.
