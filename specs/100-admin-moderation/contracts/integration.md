# Cross-Module Integration Contracts: Admin Dashboard & Content Moderation (100)

**Feature**: [spec.md](../spec.md) | **Plan**: [plan.md](../plan.md) | **Data Model**: [data-model.md](../data-model.md) | **OpenAPI**: [openapi.yaml](openapi.yaml)

This document defines the internal Java interfaces, Spring application events, database ownership boundaries, and React SPA extension points connecting **100-admin-moderation** (`com.wikicook.admin` / `src/features/admin`) with features `010`, `011`, `020`, `031`, `060`, `070`, and `090`, strictly enforcing the C4 Level 3 Dependency Rules of [architecture.md](../../../docs/analysis-and-design/architecture.md) (§5.3 & §6.3).

---

## 1. C4 Level 3 Component Boundary Diagram

Every cross-feature call goes exclusively through an `api` package, a shared contract in `common`, or a Spring event. `com.wikicook.admin` **never** imports `service`, `repository`, `controller`, or `domain` classes of another feature.

```mermaid
flowchart LR
    ADMIN["<b>admin</b><br/>[com.wikicook.admin]<br/>Moderation queue, reports,<br/>proposals, taxonomy, featured,<br/>user read-model, dashboard"]

    COMMON["<b>common</b><br/>[com.wikicook.common]<br/>CurrentAccount, @ModeratorOnly,<br/>@AdministratorOnly, common.event.*"]
    AUTH_API["<b>auth.api</b><br/>[com.wikicook.auth.api]<br/>AccountAdminFacade, AuditWriter,<br/>AccountBannedEvent"]
    REVIEW_API["<b>review.api</b><br/>[com.wikicook.review.api]<br/>CommunityModerationFacade"]
    SEARCH_API["<b>search.api</b><br/>[com.wikicook.search.api]<br/>RecipeSearchIndexFacade"]
    AI_CFG["<b>ai.config</b><br/>[com.wikicook.ai.config]<br/>AiAsyncConfig.AI_TASK_EXECUTOR"]
    AIPLANNER["<b>aiplanner.embedding</b><br/>[com.wikicook.aiplanner]<br/>RecipeEmbeddingEventListener"]

    ADMIN -->|"CurrentAccount, roles,<br/>publishes Recipe*Event"| COMMON
    ADMIN -->|"suspend(), AuditWriter.write(),<br/>listens to AccountBannedEvent"| AUTH_API
    ADMIN -->|"hide / restore / delete<br/>Review & Cooksnap"| REVIEW_API
    ADMIN -->|"reindex(recipeId)"| SEARCH_API
    AIPLANNER -->|"listens AFTER_COMMIT"| COMMON
    AIPLANNER -->|"@Async(AI_TASK_EXECUTOR)"| AI_CFG
```

---

## 2. Integration with `010-user-authentication-roles` (`com.wikicook.auth`)

### 2.1. Reused Contracts & Endpoints (Zero Duplication)
- **Method Security & Principal (`com.wikicook.common.security`)**:
  - `@ModeratorOnly`: permits `ROLE_MODERATOR` and `ROLE_ADMINISTRATOR` (`RoleHierarchy` in `SecurityConfig`).
  - `@AdministratorOnly`: permits `ROLE_ADMINISTRATOR` only.
  - `CurrentAccount`: supplies `id()`, `role()`, `emailVerified()`, `sessionId()`.
- **Account Sanctions & Role REST Endpoints (`com.wikicook.auth.controller.AccountAdminController`)**:
  - `100` **does not** re-declare these routes; the `AD07-Users` frontend calls `010` directly for mutations:
    * `GET /api/v1/admin/users/{id}` (`@AdministratorOnly`)
    * `PATCH /api/v1/admin/users/{id}/role` (`@AdministratorOnly`)
    * `POST /api/v1/admin/users/{id}/suspension` (`@ModeratorOnly`, $\le 30$ days)
    * `POST /api/v1/admin/users/{id}/ban` (`@AdministratorOnly`)
    * `POST /api/v1/admin/users/{id}/reinstatement` (`@AdministratorOnly`)
- **Java Facades (`com.wikicook.auth.api`)**:
  - `AccountAdminFacade#suspend(long actorId, long targetId, String reason, Instant endsAt)`: invoked by `ReportModerationService` when a moderator resolves a report on `AD06-ReportDetail` with action `SUSPEND_USER` (`1`, `7`, or `30` days).
  - `AuditWriter#write(String action, Long actorId, String targetType, Long targetId, Map<String, Object> details)`: single write entry point to `audit_logs` (`V102`).
    * **0% PII Rule**: `details` must never contain `email` or `displayName` at any nesting depth; `actorId` is `null` for automated system actions; `ROLE_CHANGED` retains `{"from": ..., "to": ...}`.

### 2.2. Coordinated Extensions in `com.wikicook.auth`
1. **Permanent Ban Content Cascade (`com.wikicook.auth.api.AccountBannedEvent`)**:
   ```java
   package com.wikicook.auth.api;

   /** Published synchronously inside AccountAdminService.ban() transaction (UC-100-03 AF 3.1, Edge Case 5). */
   public record AccountBannedEvent(long userId, long actorId, String reason) {}
   ```
   - `AccountAdminService.ban(...)` publishes `AccountBannedEvent` via `ApplicationEventPublisher`.
   - `com.wikicook.admin.listener.AdminAccountBanListener` handles it synchronously (`@EventListener`, same transaction):
     * Transitions all `PUBLISHED` recipes of `userId` to `ARCHIVED` (`archived_at = now()`, `featured_position = NULL`), writes `recipe_status_history`, and publishes `RecipeArchivedEvent(recipeId)` (which cleans embeddings after commit).
     * Transitions all `PENDING` recipes and `PENDING` `recipe_revisions` of `userId` to `REJECTED`, writing `recipe_status_history` with non-null `message`.
2. **Audit Log Filtering (`AuditLogController` / `AuditService` — Preserving `010 NFR-009`)**:
   - `GET /api/v1/admin/audit-logs` (`@AdministratorOnly`) adds optional query params `actorId` (`Long`) and `targetType` (`String`, max 30 chars) alongside existing `action`, `targetId`, `from`, `to`, `page`, `size`.
   - `com.wikicook.auth.dto.AuditLogDto` keeps 100% of its existing fields unchanged (`0% PII` — zero `displayName` or `email` on `/api/v1/admin/audit-logs` payloads, preserving `AuditLogIT` lines 208 & 225).
3. **Cross-Module `AuthException` Translation (`SecurityExceptionAdvice`)**:
   - Moving/sharing `@ExceptionHandler(AuthException.class)` into the global `SecurityExceptionAdvice` (inside `com.wikicook.auth.controller`) ensures that when `AdminReportController` delegates a suspension to `AccountAdminFacade.suspend(...)`, any `AuthException` (`SELF_ACTION_FORBIDDEN`, `ACCESS_DENIED`, `SUSPENSION_LIMIT_EXCEEDED`, `ACCOUNT_NOT_ACTIVE`) renders as `010`'s exact RFC 7807 `ProblemDetail` without `com.wikicook.admin` importing `com.wikicook.auth.service`.
4. **User Governance & Audit Actor Lookup Endpoints Owned by `com.wikicook.admin` (`AD07` & `AD10`)**:
   - `GET /api/v1/admin/users` (`@ModeratorOnly`): paginated user search with masked email (`n***@gmail.com`).
   - `GET /api/v1/admin/users/{id}/dossier` (`@ModeratorOnly`): violation & sanction dossier for `AD07` right-hand panel.
   - `GET /api/v1/admin/users/actors?ids=...` (`@AdministratorOnly`): batch actor display-name lookup returning `Map<Long, String>` (`userId -> displayName` for existing accounts in `users`, up to 100 IDs) for `AD10-AuditLog` (`actorId == null` renders `"Hệ thống"`, IDs found in map render `displayName`, and IDs absent from `users` render `"Người dùng đã xóa"` per `[OQ-100-02]`).

---

## 3. Integration with `070-review-cooksnap` (`com.wikicook.review`)

### 3.1. `CommunityModerationFacade` (`UC-100-02 «include» UC-070-08`, `[OQ-070-18]`)
Implemented by `com.wikicook.review.service.CommunityModerationService` so `admin` never touches `review.domain` or `review.repository`:

```java
package com.wikicook.review.api;

import java.time.Instant;
import java.util.Optional;

public interface CommunityModerationFacade {

    Optional<ReviewSnapshot> findReviewSnapshot(long reviewId);

    Optional<CooksnapSnapshot> findCooksnapSnapshot(long cooksnapId);

    /** Sets status = HIDDEN (and child cooksnaps HIDDEN), locks recipe row FOR UPDATE, recalculates stats without bumping recipes.version. */
    void hideReview(long reviewId);

    /** Sets status = VISIBLE (and child cooksnaps VISIBLE), locks recipe row FOR UPDATE, recalculates stats without bumping recipes.version. */
    void restoreReview(long reviewId);

    /** Hard-deletes review, locks recipe row FOR UPDATE, recalculates stats without bumping recipes.version, deletes image files after commit. */
    void deleteReviewByModeration(long reviewId);

    /** Sets cooksnap status = HIDDEN; media endpoint immediately returns 404. */
    void hideCooksnap(long cooksnapId);

    /** Sets cooksnap status = VISIBLE. */
    void restoreCooksnap(long cooksnapId);

    /** Hard-deletes cooksnap row and deletes stored WebP + thumbnail files after commit. */
    void deleteCooksnapByModeration(long cooksnapId);

    record ReviewSnapshot(
        long id,
        long recipeId,
        Long authorId,
        short rating,
        String comment,
        String substitutionTip,
        String status,
        Instant createdAt
    ) {}

    record CooksnapSnapshot(
        long id,
        long recipeId,
        long reviewId,
        Long authorId,
        String storageKey,
        String caption,
        String status,
        Instant createdAt
    ) {}
}
```

### 3.2. Auto-Quarantine Audit Trail & 4-Target Report Submission
1. **Auto-Quarantine Audit Entry**: `ReviewReportService` injects `AuditWriter` and writes `AuditWriter.write("CONTENT_AUTO_QUARANTINED", null, "REVIEW" | "COOKSNAP", targetId, Map.of("reportCount", openCount))` whenever `openCount >= 10` hides a visible review or Cooksnap.
2. **Recipe & User Report Endpoints (`ReviewReportController`)**:
   - Adds `POST /api/v1/recipes/{recipeId}/reports` (`targetType = "RECIPE"`) and `POST /api/v1/users/{userId}/reports` (`targetType = "USER"`), reusing `CreateReportRequest` (`reason`, `details`) and `ReportResponse`, enforcing self-report guard (`403 SELF_REPORT_FORBIDDEN`), duplicate guard (`409 REPORT_ALREADY_EXISTS` backed by `V503` unique indexes), and `404` for missing/non-reportable targets (e.g., `is_system` accounts or non-published recipes).
3. **Staff Conflict-of-Interest Shield (`Edge Case 8`)**:
   - In `ReportModerationService`, any report whose target owner/subject has role `MODERATOR` or `ADMINISTRATOR` is hidden from `ROLE_MODERATOR` list queries and throws `403 STAFF_REPORT_RESTRICTED` if accessed by a non-Administrator.

---

## 4. Integration with `020-recipe-search-filter` (`com.wikicook.search`)

- **Full-Text Search Vector Synchronization**:
  - `com.wikicook.search.api.RecipeSearchIndexFacade#reindex(long recipeId)` is already a `@Service` on `main` (`Propagation.REQUIRED`).
  - `100` calls `reindex(recipeId)` inside the same transaction whenever:
    1. A `PENDING` recipe is approved to `PUBLISHED`;
    2. A `PENDING` `recipe_revisions` row on a `PUBLISHED` recipe is approved;
    3. A `PUBLISHED` recipe is archived by an `ADMINISTRATOR` (`POST /api/v1/admin/moderation/recipes/{recipeId}/archive`) or banned/resolved;
    4. A proposed ingredient is merged or an active ingredient / `TAG` / `METHOD` tag is renamed, reindexing affected `PUBLISHED` recipes.
- **Featured Homepage Feed**:
  - `GET /api/v1/recipes/featured` in `RecipeSearchController` already queries `recipes WHERE status = 'PUBLISHED' AND featured_position IS NOT NULL ORDER BY featured_position ASC`.
  - `100` manages `recipes.featured_position` (`1..10` or `NULL`) via `/api/v1/admin/featured-recipes` without touching `recipes.version`.

---

## 5. Integration with `031`, `090` & `wikicook-ai`

### 5.1. Shared Lifecycle Events (`com.wikicook.common.event`)
```java
package com.wikicook.common.event;

/** Fired when a recipe transitions to PUBLISHED (initial approval). */
public record RecipePublishedEvent(long recipeId) {}

/** Fired when a pending revision on a PUBLISHED recipe is approved. */
public record RecipeRevisionApprovedEvent(long recipeId, boolean ingredientsOrServingsChanged) {}

/** Fired when a PUBLISHED recipe transitions to ARCHIVED (report takedown or author ban). */
public record RecipeArchivedEvent(long recipeId) {}
```

### 5.2. Non-Blocking Listener Execution
- Listeners execute after database commit on `wikicook-ai`'s virtual-thread executor (`com.wikicook.ai.config.AiAsyncConfig.AI_TASK_EXECUTOR`):
  ```java
  @Async(AiAsyncConfig.AI_TASK_EXECUTOR)
  @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
  ```
- `com.wikicook.aiplanner.embedding.RecipeEmbeddingEventListener` upserts `recipe_embeddings` on `RecipePublishedEvent` / `RecipeRevisionApprovedEvent` and calls `RecipeEmbeddingRepository.deleteByRecipeId(recipeId)` on `RecipeArchivedEvent`. All exceptions (`AiUnavailableException`, runtime failures) are caught and logged without propagating, keeping moderation p95 $< 800\text{ms}$ (NFR-001, FR-018).
- Spec `090` (`NutritionAnalysis`) subscribes to `RecipePublishedEvent` and `RecipeRevisionApprovedEvent` (`ingredientsOrServingsChanged == true`) with the identical `@TransactionalEventListener(AFTER_COMMIT)` contract.

---

## 6. Integration with `060-recipe-editor` & `011-user-profile-dietary`

1. **Zero-Conflict Recipe Persistence**:
   - `com.wikicook.recipe.domain.Recipe` on `main` is **not modified**.
   - `AdminRecipeModerationRepository` reads full recipe previews (`recipes`, `recipe_ingredients`, `recipe_steps`, `recipe_media`, `recipe_tags`, `recipe_revisions`, `recipe_status_history`) and performs OCC-guarded transitions (`version = version + 1` on content/status moderation only), writing mandatory `message` into `recipe_status_history`.
2. **Proposed Ingredients (`AD11`, `@ModeratorOnly`) & `dietary_notices` (`V211`)**:
   - `060` inserts user-entered unknown ingredients with `status = 'PROPOSED'`, `kind = 'OTHER'`, `proposed_by = userId`.
   - `100` exposes `/api/v1/admin/ingredient-proposals` to `@ModeratorOnly` (approve, merge into existing `APPROVED`, or reject — rejecting transitions referencing `PENDING` recipes to `REVISION_REQUESTED` with `recipe_status_history.message`).
   - Whenever an ingredient is merged (`INGREDIENT_MERGED`), rejected/deactivated (`INGREDIENT_REMOVED`), or has an allergen removed (`ALLERGEN_REMOVED`), `DietaryNoticeWriteRepository` inserts rows into `dietary_notices` (`V211`) for affected users in `user_excluded_ingredients` / `user_allergens`.

---

## 7. Frontend SPA Integration (`src/frontend/src/`)

| Touchpoint | Owner | Contract |
|---|---|---|
| `src/shared/api/client.ts` | `010` → `100` | Sole HTTP gateway (`api.get`, `api.post`, `api.put`, `api.patch`, `api.delete`). `features/admin` never calls `fetch` or `axios` directly. |
| `src/features/admin/strings.vi.ts` | `100` | Single centralized Vietnamese copy dictionary for all `AD01`–`AD11` screens, dialogs, badges, and error/empty states. |
| `src/app/AppLayout.tsx` | App Shell | Renders `"Quản trị"` link to `/admin` in the header when `hasRole(account, 'MODERATOR')` is true. |
| `src/app/routes.tsx` | App Shell | Mounts `/admin` under `<RequireRole minRole="MODERATOR">` with `AdminLayout`; wraps `/admin/taxonomy`, `/admin/featured`, `/admin/nutrition`, `/admin/audit-logs` in `<RequireRole minRole="ADMINISTRATOR">`. |
| `src/features/admin/lib/adminSlotRegistry.ts` | `100` → `090` | Exports `registerNutritionAdminPage(component: ComponentType)` and `getNutritionAdminPage(): ComponentType \| null` (mirrors `meal-planner/lib/aiPlannerEntry.ts`). Until `090` registers its page, `/admin/nutrition` renders a clean Vietnamese placeholder state inside `AdminLayout`. |
| `src/features/admin/pages/AdminDashboardPage.tsx` | `100` | Consumes `GET /api/v1/admin/dashboard`, and for `ADMINISTRATOR` only also exposes `GET /api/v1/admin/moderation/recipes/published` + `POST /api/v1/admin/moderation/recipes/{recipeId}/archive` with OCC `409` refresh on both Popular Recipes and Published Recipes tables (`overflowX: 'auto'` 360px-safe). |
