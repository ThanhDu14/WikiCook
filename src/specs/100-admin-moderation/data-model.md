# Data Model: Admin Dashboard & Content Moderation – 100

**Feature**: [spec.md](spec.md) | **Plan**: [plan.md](plan.md) | **Research**: [research.md](research.md) | **Contracts**: [integration.md](contracts/integration.md), [openapi.yaml](contracts/openapi.yaml)

This document specifies the Phase 1 Data Model for the **100-admin-moderation** module, including the relational schema delta in PostgreSQL 16 (`V503__admin.sql`), ownership boundaries against `V010`–`V501`, domain entities, Java 21 Record DTOs, standardized 0%-PII audit payloads, and TypeScript interfaces.

---

## 1. Relational Database Schema (PostgreSQL 16)

The schema adheres strictly to [full-schema.md](../../docs/analysis-and-design/database/full-schema.md) (§1, §4.3–4.5, §4.9–4.10, §6, §7) and [Constitution Principles III & IV](../../.specify/memory/constitution.md), building cleanly on top of `V001`–`V501` without modifying any previously merged migration.

```mermaid
erDiagram
    users |o--o{ recipes : "authors"
    users |o--o{ recipe_status_history : "moderates"
    users |o--o{ reports : "reports / handles"
    users |o--o{ moderation_actions : "executes"
    users ||--o{ moderation_actions : "receives (WARN)"
    users ||--o{ user_suspensions : "sanctioned"
    users ||--o{ dietary_notices : "notified"

    recipes ||--o{ recipe_revisions : "versions"
    recipes ||--o{ recipe_status_history : "trails"
    recipe_revisions |o--o{ recipe_status_history : "references"
    recipes ||--o{ reviews : "has"
    recipes ||--o{ cooksnaps : "shows"
    recipes ||--o{ reports : "reported"

    reviews ||--o{ cooksnaps : "attaches"
    reviews ||--o{ reports : "reported"
    cooksnaps ||--o{ reports : "reported"
    reports |o--o{ moderation_actions : "resolved_by"
    reviews ||--o{ moderation_actions : "moderated"
    cooksnaps ||--o{ moderation_actions : "moderated"

    cuisines ||--o{ recipes : "classifies"
    categories ||--o{ recipes : "classifies"
    tags ||--o{ recipe_tags : "labels"
    recipes ||--o{ recipe_tags : "tagged"
    ingredients ||--o{ recipe_ingredients : "used_in"
    ingredients ||--o{ ingredient_allergens : "contains"
    allergens ||--o{ ingredient_allergens : "defines"
    aisle_categories |o--o{ ingredients : "places"

    moderation_actions {
        bigint id PK
        bigint actor_id FK "SET NULL"
        bigint report_id FK "SET NULL"
        bigint review_id FK "CASCADE"
        bigint cooksnap_id FK "CASCADE"
        bigint target_user_id FK "CASCADE"
        varchar action "HIDE | UNHIDE | DELETE | WARN"
        varchar reason "VARCHAR(500) NULL"
        timestamptz created_at "NOT NULL DEFAULT now()"
    }

    audit_logs {
        bigint id PK
        bigint actor_id "NO FK (NULL = system)"
        varchar action "VARCHAR(50) NOT NULL"
        varchar target_type "VARCHAR(30) NULL"
        bigint target_id "NO FK"
        jsonb details "0% PII"
        inet ip_address "NULL"
        timestamptz created_at "Trigger append-only"
    }
```

---

### 1.1. Schema Provenance Matrix (`V010`–`V501` vs `V503__admin.sql`)

| Table / Object | Created In | Status on `origin/main` | Action in `V503__admin.sql` |
|---|---|---|---|
| `categories`, `cuisines`, `tags`, `allergens`, `aisle_categories`, `units` | `V010__shared_lookups.sql` | Complete (`is_active` already on `categories`, `cuisines`, `tags`, `units`) | None (reused via `AdminTaxonomyRepository`) |
| `users`, `user_sessions`, `blocked_emails` | `V101`, `V103` | Complete | None (mutations via `AccountAdminFacade`; read queries via `AdminUserQueryRepository`) |
| `audit_logs` + `trg_audit_logs_append_only` | `V102__audit_and_suspensions.sql` | Table, append-only trigger, `idx_audit_logs_created`, `idx_audit_logs_target` exist | **Add missing indexes only**: `idx_audit_logs_actor`, `idx_audit_logs_action` |
| `user_suspensions` | `V102__audit_and_suspensions.sql` | Table, `lift_reason`, `uq_user_suspensions_running`, `idx_user_suspensions_expiry` exist | **Add history index**: `idx_user_suspensions_user_history (user_id, starts_at DESC)` |
| `ingredients`, `ingredient_allergens` | `V201__ingredients.sql` | `status IN ('APPROVED','PROPOSED','REJECTED')` exists; **missing `is_active`** | **`ALTER TABLE ingredients ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT true`** + `idx_ingredients_proposed` |
| `recipes` | `V202__recipes.sql` | `status`, `version`, `featured_position`, non-deferrable `uq_recipes_featured` exist; **missing `view_count` & 1..10 check** | **`ALTER TABLE recipes ADD COLUMN view_count INTEGER NOT NULL DEFAULT 0 CHECK (view_count >= 0)`** + **`chk_recipes_featured_position`** (`1..10`) |
| `recipe_revisions`, `recipe_status_history` | `V203__recipe_revisions_history.sql` | Complete (**note: column is `message VARCHAR(1000)`**, not `notes`) | None (reused via `AdminRecipeModerationRepository`) |
| `dietary_notices` | `V211__profile_schema_updates.sql` | Complete (`INGREDIENT_MERGED`, `INGREDIENT_REMOVED`, `ALLERGEN_REMOVED`) | None (written by `DietaryNoticeWriteRepository`) |
| `reviews`, `cooksnaps`, `reports` | `V501__community.sql` | `reports` exists with `uq_reports_review_reporter`, `uq_reports_cooksnap_reporter` | **Add remaining unique & open-queue partial indexes** (`uq_reports_recipe_reporter`, `uq_reports_user_reporter`, `idx_reports_open_*`) |
| **`moderation_actions`** | **`V503__admin.sql`** | **Does not exist** | **`CREATE TABLE moderation_actions` + check constraint + lookup indexes** |

---

### 1.2. New Table: `moderation_actions` (`V503__admin.sql`)

Records disciplinary moderation actions targeting community reviews, Cooksnaps, or user accounts (`full-schema.md` §4.10). Recipe lifecycle transitions are recorded in `recipe_status_history` (`V203`), and account suspensions/bans are recorded in `user_suspensions` (`V102`).

| Column | Data Type | Nullable | Constraint / Default | Business Meaning |
|---|---|---|---|---|
| `id` | `BIGINT` | NOT NULL | `GENERATED ALWAYS AS IDENTITY PRIMARY KEY` | Primary key |
| `actor_id` | `BIGINT` | NULL | `REFERENCES users(id) ON DELETE SET NULL` | Moderator or Administrator who took the action |
| `report_id` | `BIGINT` | NULL | `REFERENCES reports(id) ON DELETE SET NULL` | Triggering report ID (representative report when batch-resolving) |
| `review_id` | `BIGINT` | NULL | `REFERENCES reviews(id) ON DELETE CASCADE` | Target review (`HIDE`, `UNHIDE`, `DELETE`) |
| `cooksnap_id` | `BIGINT` | NULL | `REFERENCES cooksnaps(id) ON DELETE CASCADE` | Target Cooksnap (`HIDE`, `UNHIDE`, `DELETE`) |
| `target_user_id` | `BIGINT` | NULL | `REFERENCES users(id) ON DELETE CASCADE` | Target user account (`WARN`, or null when target is review/cooksnap) |
| `action` | `VARCHAR(10)` | NOT NULL | `CHECK (action IN ('HIDE', 'UNHIDE', 'DELETE', 'WARN'))` | Disciplinary action code |
| `reason` | `VARCHAR(500)` | NULL | Default `NULL` | Moderator explanation or warning message |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | `DEFAULT now()` | Action timestamp (no `updated_at`: immutable history) |

**Integrity & Lookup Constraints:**
- `CONSTRAINT chk_moderation_actions_single_target CHECK (num_nonnulls(review_id, cooksnap_id, target_user_id) = 1)`: guarantees polymorphic referential integrity without untyped `target_type + target_id` columns (`full-schema.md` §1). Note: before executing a hard `DELETE` on a review or Cooksnap via `CommunityModerationFacade`, if `action = 'DELETE'` needs to survive row removal for the author's infraction count, it targets `target_user_id` when the author still exists (or records the forensic trail in `audit_logs` where `target_id` has no FK, while `moderation_actions` on `target_user_id` preserves user-level infraction history on `AD06`/`AD07`). Specifically:
  * `HIDE` / `UNHIDE` on a review or Cooksnap sets `review_id` or `cooksnap_id`.
  * `WARN` on a user sets `target_user_id`.
  * `DELETE` on a review or Cooksnap removes the content row (which cascades `ON DELETE CASCADE` on `review_id`/`cooksnap_id`), so when the content owner is a non-null user and the moderator deletes abusive content, `audit_logs` preserves `CONTENT_DELETED` (`target_type = 'REVIEW' | 'COOKSNAP'`) permanently, and if `review_id`/`cooksnap_id` is deleted, `moderation_actions` is written before delete (and cleaned by `CASCADE`) while `audit_logs` retains the permanent record. Warning counts on `AD06`/`AD07` query `moderation_actions WHERE target_user_id = :userId AND action = 'WARN'`.

---

### 1.3. Key Invariants on Shared Tables

1. **`recipe_status_history.message` (`V203`)**:
   - Column name is **`message VARCHAR(1000)`** (never `notes`).
   - `CONSTRAINT chk_recipe_status_history_message CHECK (to_status NOT IN ('REJECTED', 'REVISION_REQUESTED') OR message IS NOT NULL)`.
   - For `REJECTED`, the service formats `message` from `RejectionReasonCategory` + optional feedback notes (capped at 1000 chars). For `REVISION_REQUESTED`, `message` is mandatory non-blank author guidance (10–1000 chars).
2. **Non-Deferrable `uq_recipes_featured` & Lock-Free `recipes.version` (`V202` + `V503`)**:
   - `uq_recipes_featured ON recipes (featured_position) WHERE featured_position IS NOT NULL` is non-deferrable in PostgreSQL, and `V503` adds `chk_recipes_featured_position CHECK (featured_position IS NULL OR (featured_position BETWEEN 1 AND 10))`.
   - Reordering featured recipes inside `@Transactional` MUST execute `UPDATE recipes SET featured_position = NULL WHERE featured_position IS NOT NULL` first, then set `featured_position = :pos` (`1..N`, $N \le 10$) for each `PUBLISHED` recipe in the ordered list.
   - Pinning, unpinning, and reordering **MUST NOT increment `recipes.version`**, preventing spurious `409` conflicts for recipe authors/moderators.
3. **`recipes.view_count` (`V503`)**:
   - `INTEGER NOT NULL DEFAULT 0 CHECK (view_count >= 0)` powers the `Lượt xem` column of the *Công thức phổ biến nhất* table on `AD01-Dashboard`.
4. **`ingredients.is_active` & `dietary_notices` (`V201` + `V211` + `V503`)**:
   - `ingredients.is_active BOOLEAN NOT NULL DEFAULT true` allows soft-deactivating `APPROVED` ingredients used in recipes (`422 TAXONOMY_IN_USE` on hard delete).
   - Merging a `PROPOSED` ingredient into an existing `APPROVED` ingredient or deactivating an ingredient/allergen writes rows into `dietary_notices` (`INGREDIENT_MERGED`, `INGREDIENT_REMOVED`, `ALLERGEN_REMOVED`) for affected users (`011 FR-019`).

---

### 1.4. Standardized Audit Action Catalog (`audit_logs`, 0% PII)

Every administrative write calls `AuditWriter.write(action, actorId, targetType, targetId, details)`. Keys `email` and `displayName` are **strictly forbidden** at every nesting level.

| `action` | `actor_id` | `target_type` | `target_id` | `details` JSONB Shape (0% PII) | Owner |
|---|---|---|---|---|---|
| `ROLE_CHANGED` | Admin ID | `USER` | User ID | `{"from": "MEMBER", "to": "CONTRIBUTOR"}` | `010` (`AccountAdminService`) |
| `ACCOUNT_SUSPENDED` | Mod/Admin ID | `USER` | User ID | `{"reason": "...", "endsAt": "2026-..."}` | `010` (`AccountAdminService`) |
| `ACCOUNT_BANNED` | Admin ID | `USER` | User ID | `{"reason": "..."}` | `010` (`AccountAdminService`) |
| `ACCOUNT_REINSTATED` | Admin ID | `USER` | User ID | `{"reason": "..."}` or `{}` | `010` (`AccountAdminService`) |
| `RECIPE_APPROVED` | Mod/Admin ID | `RECIPE` | Recipe ID | `{"beforeStatus": "PENDING", "afterStatus": "PUBLISHED", "revisionId": null}` | `100` |
| `RECIPE_REJECTED` | Mod/Admin ID | `RECIPE` | Recipe ID | `{"beforeStatus": "PENDING", "afterStatus": "REJECTED", "reasonCategory": "LOW_QUALITY", "message": "..."}` | `100` |
| `RECIPE_REVISION_REQUESTED` | Mod/Admin ID | `RECIPE` | Recipe ID | `{"beforeStatus": "PENDING", "afterStatus": "REVISION_REQUESTED", "message": "..."}` | `100` |
| `RECIPE_ARCHIVED` | Mod/Admin ID | `RECIPE` | Recipe ID | `{"beforeStatus": "PUBLISHED", "afterStatus": "ARCHIVED", "reason": "..."}` | `100` |
| `CONTENT_AUTO_QUARANTINED` | **`NULL`** | `REVIEW` / `COOKSNAP` | Target ID | `{"reportCount": 10}` | `070` (`ReviewReportService`) |
| `REPORT_RESOLVED` | Mod/Admin ID | `RECIPE` / `REVIEW` / `COOKSNAP` / `USER` | Target ID | `{"resolution": "HIDE_CONTENT", "resolvedReportCount": 3, "reason": "..."}` | `100` |
| `REPORT_DISMISSED` | Mod/Admin ID | `RECIPE` / `REVIEW` / `COOKSNAP` / `USER` | Target ID | `{"dismissedReportCount": 1, "restoredVisibility": false}` | `100` |
| `CONTENT_RESTORED` | Mod/Admin ID | `REVIEW` / `COOKSNAP` | Target ID | `{"dismissedReportCount": 10}` | `100` |
| `TAXONOMY_CREATED` | Admin ID | `CATEGORY` / `CUISINE` / `TAG` / `INGREDIENT` | Item ID | `{"slug": "...", "kind": "..."}` | `100` |
| `TAXONOMY_UPDATED` | Admin ID | `CATEGORY` / `CUISINE` / `TAG` / `INGREDIENT` | Item ID | `{"isActive": true}` | `100` |
| `TAXONOMY_DEACTIVATED` | Admin ID | `CATEGORY` / `CUISINE` / `TAG` / `INGREDIENT` | Item ID | `{"isActive": false}` | `100` |
| `INGREDIENT_PROPOSAL_APPROVED` | Mod/Admin ID | `INGREDIENT` | Ingredient ID | `{"kind": "PLANT", "aisleCategoryId": 1, "allergenIds": []}` | `100` |
| `INGREDIENT_PROPOSAL_MERGED` | Mod/Admin ID | `INGREDIENT` | Target Ingredient ID | `{"mergedProposalId": 45, "affectedRecipes": 2}` | `100` |
| `INGREDIENT_PROPOSAL_REJECTED` | Mod/Admin ID | `INGREDIENT` | Proposal ID | `{"reason": "...", "affectedPendingRecipes": 1}` | `100` |
| `RECIPE_FEATURED` | Admin ID | `RECIPE` | Recipe ID (or `null` on bulk reorder) | `{"operation": "PIN" \| "UNPIN" \| "REORDER", "position": 1, "previousPosition": null}` | `100` |

---

## 2. Flyway Migration DDL (`V503__admin.sql`)

Located at `src/backend/wikicook-db/src/main/resources/db/migration/V503__admin.sql`:

```sql
-- ============================================================================
-- Migration: V503__admin.sql
-- Module: 100-admin-moderation
-- Standards: PostgreSQL 16, full-schema.md §4.3-4.5, §4.10, Constitution III & IV
-- Note: audit_logs & user_suspensions already exist in V102; reports in V501.
-- ============================================================================

-- 1. Table: moderation_actions (disciplinary records on reviews, cooksnaps, users)
CREATE TABLE moderation_actions (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    actor_id       BIGINT       NULL REFERENCES users(id) ON DELETE SET NULL,
    report_id      BIGINT       NULL REFERENCES reports(id) ON DELETE SET NULL,
    review_id      BIGINT       NULL REFERENCES reviews(id) ON DELETE CASCADE,
    cooksnap_id    BIGINT       NULL REFERENCES cooksnaps(id) ON DELETE CASCADE,
    target_user_id BIGINT       NULL REFERENCES users(id) ON DELETE CASCADE,
    action         VARCHAR(10)  NOT NULL CHECK (action IN ('HIDE', 'UNHIDE', 'DELETE', 'WARN')),
    reason         VARCHAR(500) NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_moderation_actions_single_target
        CHECK (num_nonnulls(review_id, cooksnap_id, target_user_id) = 1)
);

CREATE INDEX idx_moderation_actions_target_user
    ON moderation_actions (target_user_id, created_at DESC)
    WHERE target_user_id IS NOT NULL;

CREATE INDEX idx_moderation_actions_review
    ON moderation_actions (review_id, created_at DESC)
    WHERE review_id IS NOT NULL;

CREATE INDEX idx_moderation_actions_cooksnap
    ON moderation_actions (cooksnap_id, created_at DESC)
    WHERE cooksnap_id IS NOT NULL;

CREATE INDEX idx_moderation_actions_report
    ON moderation_actions (report_id)
    WHERE report_id IS NOT NULL;

-- 2. Master ingredients soft-deactivation flag & proposed queue index (FR-012, AD08, AD11)
ALTER TABLE ingredients
    ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT true;

CREATE INDEX idx_ingredients_proposed
    ON ingredients (created_at ASC)
    WHERE status = 'PROPOSED';

-- 3. Recipes view counter (AD01 top popular widget) & featured position range check (1..10, FR-013)
ALTER TABLE recipes
    ADD COLUMN view_count INTEGER NOT NULL DEFAULT 0 CHECK (view_count >= 0);

ALTER TABLE recipes
    ADD CONSTRAINT chk_recipes_featured_position
        CHECK (featured_position IS NULL OR (featured_position BETWEEN 1 AND 10));

-- 4. Complete duplicate-report guards & open-report target indexes on reports (V501)
CREATE UNIQUE INDEX IF NOT EXISTS uq_reports_recipe_reporter
    ON reports (recipe_id, reporter_id)
    WHERE recipe_id IS NOT NULL AND reporter_id IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_reports_user_reporter
    ON reports (reported_user_id, reporter_id)
    WHERE reported_user_id IS NOT NULL AND reporter_id IS NOT NULL;

CREATE INDEX idx_reports_open_recipe
    ON reports (recipe_id, created_at ASC)
    WHERE status = 'OPEN' AND recipe_id IS NOT NULL;

CREATE INDEX idx_reports_open_review
    ON reports (review_id, created_at ASC)
    WHERE status = 'OPEN' AND review_id IS NOT NULL;

CREATE INDEX idx_reports_open_cooksnap
    ON reports (cooksnap_id, created_at ASC)
    WHERE status = 'OPEN' AND cooksnap_id IS NOT NULL;

CREATE INDEX idx_reports_open_user
    ON reports (reported_user_id, created_at ASC)
    WHERE status = 'OPEN' AND reported_user_id IS NOT NULL;

-- 5. Governance & forensic query indexes on audit_logs & user_suspensions (V102, NFR-002)
CREATE INDEX idx_audit_logs_actor
    ON audit_logs (actor_id, created_at DESC)
    WHERE actor_id IS NOT NULL;

CREATE INDEX idx_audit_logs_action
    ON audit_logs (action, created_at DESC);

CREATE INDEX idx_user_suspensions_user_history
    ON user_suspensions (user_id, starts_at DESC);

COMMENT ON TABLE moderation_actions IS 'Disciplinary moderation actions on reviews, cooksnaps, and user accounts';
COMMENT ON COLUMN ingredients.is_active IS 'Soft deactivation flag for master taxonomy management (FR-012)';
COMMENT ON COLUMN recipes.view_count IS 'Cumulative public view count displayed in AD01 popular recipes';
```

---

## 3. Backend Domain Models (`com.wikicook.admin.domain`)

Only `moderation_actions` requires a JPA entity inside `com.wikicook.admin.domain`. Tables owned by other features (`audit_logs`, `user_suspensions`, `reports`, `recipes`) are accessed through their owning module facades or dedicated read/write JDBC repositories in `com.wikicook.admin.repository` to maintain clean C4 Level 3 boundaries.

### 3.1. Domain Enums
```java
package com.wikicook.admin.domain;

public enum ModerationActionType {
    HIDE, UNHIDE, DELETE, WARN
}

public enum ReportTargetType {
    RECIPE, REVIEW, COOKSNAP, USER
}

public enum ReportResolutionType {
    HIDE_CONTENT,
    DELETE_CONTENT,
    WARN_USER,
    SUSPEND_USER,
    DISMISS
}

public enum RejectionReasonCategory {
    COPYRIGHT("Vi phạm bản quyền"),
    INAPPROPRIATE("Nội dung không phù hợp"),
    LOW_QUALITY("Chất lượng thấp"),
    DUPLICATE("Trùng lặp"),
    OTHER("Khác");

    private final String labelVi;
    RejectionReasonCategory(String labelVi) { this.labelVi = labelVi; }
    public String labelVi() { return labelVi; }
}

public enum TaxonomyKind {
    CATEGORY, CUISINE, TAG, INGREDIENT
}
```

### 3.2. `ModerationAction` Entity
```java
package com.wikicook.admin.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "moderation_actions")
public class ModerationAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "actor_id")
    private Long actorId;

    @Column(name = "report_id")
    private Long reportId;

    @Column(name = "review_id")
    private Long reviewId;

    @Column(name = "cooksnap_id")
    private Long cooksnapId;

    @Column(name = "target_user_id")
    private Long targetUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "action", nullable = false, length = 10)
    private ModerationActionType action;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    // Constructors & getters
}
```

---

## 4. Java 21 Record DTOs (`com.wikicook.admin.dto` & `auth.dto`)

All REST payloads use immutable Java 21 Records with Jakarta Bean Validation (`@Valid`).

### 4.1. Recipe Moderation Queue (`US1` — `AD02`, `AD03`, `AD04`)
- `ModerationQueueItemDto(long id, String title, Long authorId, String authorDisplayName, String cuisineName, String categoryName, String coverImageUrl, Instant submittedAt, int version, Long pendingRevisionId, Integer pendingRevisionVersion, boolean resubmitted, boolean ownSubmission)`
- `ModerationQueuePageDto(List<ModerationQueueItemDto> items, long totalElements, int totalPages, int page, int size)`
- `RecipeModerationDetailDto(long id, String title, String description, Long authorId, String authorDisplayName, String cuisineName, String categoryName, String difficulty, Integer prepTimeMinutes, Integer cookTimeMinutes, Integer servings, String videoUrl, String coverImageUrl, List<IngredientLineDto> ingredients, List<StepDetailDto> steps, List<String> tags, int version, Instant submittedAt, int submissionCount, String previousModeratorMessage, Long pendingRevisionId, Integer pendingRevisionVersion, List<RevisionDiffItemDto> revisionDiffs, boolean ownSubmission)`
  * `IngredientLineDto(long ingredientId, String ingredientName, String ingredientStatus, String groupName, String quantityText, String unitName, String note, boolean optional)`
  * `StepDetailDto(int position, String title, String content, Integer timerSeconds, List<String> imageUrls)`
  * `RevisionDiffItemDto(String changeType, String summary)` (`ADD`, `MODIFY`, `REMOVE`)
- `ApproveRecipeRequest(@NotNull Integer expectedVersion, Long revisionId, Integer expectedRevisionVersion)`
- `RejectRecipeRequest(@NotNull Integer expectedVersion, Long revisionId, Integer expectedRevisionVersion, @NotNull RejectionReasonCategory reasonCategory, @Size(max = 950) String notes)`
- `RequestRevisionRequest(@NotNull Integer expectedVersion, Long revisionId, Integer expectedRevisionVersion, @NotBlank @Size(min = 10, max = 1000) String message)`
- `BulkModerationRequest(@NotEmpty @Size(max = 20) List<@Valid BulkRecipeVersionItem> items, @NotNull BulkModerationAction action, RejectionReasonCategory reasonCategory, @Size(max = 950) String notes)`
  * `BulkRecipeVersionItem(@NotNull Long recipeId, @NotNull Integer expectedVersion)`
  * `enum BulkModerationAction { APPROVE, REJECT }`
- `ModerationResultDto(long recipeId, String newStatus, int newVersion, Instant decidedAt)`
- `BulkModerationResultDto(int processedCount, List<ModerationResultDto> results)`

### 4.2. Report Processing Queue (`US2` — `AD05`, `AD06`)
- `ReportQueueItemDto(long reportId, ReportTargetType targetType, long targetId, String targetSnippet, String reason, String reporterDisplayName, Instant createdAt, long openReportCount, boolean autoQuarantined)`
- `ReportQueuePageDto(List<ReportQueueItemDto> items, long totalElements, int totalPages, int page, int size)`
- `ReportDetailDto(long reportId, ReportTargetType targetType, long targetId, String status, String reason, String reporterDetails, String reporterDisplayName, Instant createdAt, long openReportCount, boolean autoQuarantined, ReportedTargetContextDto targetContext, SubjectViolationSummaryDto subjectHistory)`
  * `ReportedTargetContextDto(Long authorId, String authorDisplayName, Long recipeId, String recipeTitle, Short rating, String contentText, String mediaUrl, String currentVisibility)`
  * `SubjectViolationSummaryDto(long warningCount, long suspensionCount, long openReportCount)`
- `ResolveReportRequest(@NotNull ReportResolutionType action, @Size(max = 500) String reason, @Min(1) @Max(30) Integer suspensionDays)`
- `ReportResolutionResultDto(long reportId, ReportTargetType targetType, long targetId, String reportStatus, int batchResolvedCount, Instant handledAt)`

### 4.3. User Governance Read Model & Audit Actor Lookup (`US3` & `US6` — `AD07`, `AD10`)
*(Mutations reuse `010`'s `ChangeRoleRequest`, `SuspendRequest`, `BanRequest`, `ReinstateRequest`, `AccountAdminDto`)*
- `AdminUserListItemDto(long id, String displayName, String maskedEmail, String role, String status, Instant activeSanctionEndsAt, Instant createdAt, long publishedRecipeCount)`
- `AdminUserPageDto(List<AdminUserListItemDto> items, long totalElements, int totalPages, int page, int size)`
- `AdminUserDossierDto(long id, String displayName, String maskedEmail, String role, String status, boolean emailVerified, Instant createdAt, long publishedRecipeCount, long reviewCount, long openReportCount, long warningCount, List<InfractionHistoryItemDto> history)`
  * `InfractionHistoryItemDto(String entryType, String kindOrAction, String reason, Instant occurredAt, Instant endsAt, Instant liftedAt, String liftReason)`
- `GET /api/v1/admin/users/actors?ids=...` (`@AdministratorOnly`): returns `Map<Long, String>` (`userId -> displayName` for existing rows in `users`, up to 100 IDs) so `AD10-AuditLog` resolves actor names client-side without embedding PII into `AuditLogDto`.

### 4.4. Taxonomy CRUD & Ingredient Proposals (`US4` & `AD11` — `AD08`, `AD11`)
- `TaxonomyItemDto(long id, TaxonomyKind taxonomyKind, String name, String slug, String subKind, Long aisleCategoryId, String aisleCategoryName, List<AllergenChipDto> allergens, long publishedRecipeCount, long totalReferenceCount, boolean active, int position, Instant updatedAt)`
  * `AllergenChipDto(long id, String code, String nameVi)`
- `TaxonomyPageDto(List<TaxonomyItemDto> items, long totalElements, int totalPages, int page, int size)`
- `UpsertCategoryOrCuisineRequest(@NotBlank @Size(max = 60) String name, @Min(0) @Max(32767) Integer position, Boolean active)`
- `UpsertTagRequest(@NotBlank @Size(max = 60) String name, @NotBlank String kind, @Min(0) @Max(32767) Integer position, Boolean active)` (`kind` in `TAG`, `EQUIPMENT`, `METHOD`)
- `UpsertIngredientRequest(@NotBlank @Size(max = 100) String name, @NotBlank String kind, Long aisleCategoryId, List<Long> allergenIds, Boolean active)` (`kind` in `MEAT`, `SEAFOOD`, `EGG`, `DAIRY`, `HONEY`, `PLANT`, `OTHER`)
- `IngredientProposalItemDto(long id, String proposedName, NearestIngredientMatchDto nearestMatch, List<ReferencingRecipeDto> recipes, Long proposerId, String proposerDisplayName, Instant createdAt)`
  * `NearestIngredientMatchDto(long id, String name, double similarity)`
  * `ReferencingRecipeDto(long id, String title, String status)`
- `IngredientProposalPageDto(List<IngredientProposalItemDto> items, long totalElements, int totalPages, int page, int size)`
- `ApproveIngredientProposalRequest(@Size(max = 100) String canonicalName, @NotBlank String kind, Long aisleCategoryId, List<Long> allergenIds)`
- `MergeIngredientProposalRequest(@NotNull Long targetIngredientId)`
- `RejectIngredientProposalRequest(@NotBlank @Size(min = 5, max = 500) String reason)`

### 4.5. Featured Recipe Curation (`US5` — `AD09`)
- `FeaturedRecipeAdminItemDto(long recipeId, int position, String title, String authorDisplayName, String coverImageUrl, BigDecimal ratingAvg, int reviewCount, Instant publishedAt)`
- `CandidateRecipeDto(long recipeId, String title, String authorDisplayName, BigDecimal ratingAvg, int reviewCount, Instant publishedAt)`
- `PinFeaturedRecipeRequest(@NotNull Long recipeId, @NotNull @Min(1) @Max(10) Integer position)`
- `ReorderFeaturedRecipesRequest(@NotEmpty @Size(max = 10) List<@NotNull Long> orderedRecipeIds)`

### 4.6. Dashboard Metrics & PII-Free Audit Log Contract (`US6` — `AD01`, `AD10`)
- `DashboardMetricsDto(long publishedRecipes, long publishedRecipesThisWeek, long pendingRecipes, Instant oldestPendingSubmittedAt, long totalUsers, long newUsersThisWeek, long openReports, long activeUsers7d, long totalReviewsAndCooksnaps, BigDecimal platformAverageRating, long proposedIngredients, List<PopularRecipeRowDto> popularRecipes)`
  * `PopularRecipeRowDto(long recipeId, String title, int reviewCount, BigDecimal ratingAvg, int viewCount)`
- Unchanged `com.wikicook.auth.dto.AuditLogDto` (100% preserved for `010 NFR-009` — 0% PII on `/api/v1/admin/audit-logs`):
  ```java
  public record AuditLogDto(
      long id,
      Long actorId,
      String action,
      String targetType,
      Long targetId,
      Map<String, Object> details,
      String ipAddress,
      Instant createdAt
  ) {
      public record Page(List<AuditLogDto> content, int page, int size, boolean hasNext) {}
  }
  ```
  * `AuditService.Filter(Long actorId, String action, String targetType, Long targetId, Instant from, Instant to)` adds optional `actorId` and `targetType` filter predicates.
  * `AD10` resolves actor display labels via `GET /api/v1/admin/users/actors?ids=...` (`Map<Long, String>`): `actorId == null` → `"Hệ thống"`, found in map → mapped `displayName`, absent from map → `"Người dùng đã xóa"`.

### 4.7. RFC 7807 Error Codes (`com.wikicook.admin.controller.AdminExceptionHandler`)

| HTTP Status | `code` Property | `type` URI | Trigger Condition |
|---|---|---|---|
| `400` | `VALIDATION_ERROR` | `https://wikicook.com/errors/validation-error` | Missing mandatory notes/reason, batch size $> 20$, invalid enum/range |
| `403` | `SELF_MODERATION_FORBIDDEN` | `https://wikicook.com/errors/self-moderation-forbidden` | Moderator/Admin attempts to moderate their own recipe (`FR-006`) |
| `403` | `STAFF_REPORT_RESTRICTED` | `https://wikicook.com/errors/staff-report-restricted` | Moderator views/resolves a report targeting a Moderator/Admin (`Edge Case 8`) |
| `404` | `RESOURCE_NOT_FOUND` | `https://wikicook.com/errors/resource-not-found` | Target recipe, report, proposal, taxonomy item, or user does not exist |
| `409` | `MODERATION_CONFLICT` | `https://wikicook.com/errors/concurrent-moderation-conflict` | Stale `version` on recipe/revision or target's `OPEN` reports already resolved (`FR-007`) |
| `409` | `DUPLICATE_TAXONOMY_NAME` | `https://wikicook.com/errors/duplicate-taxonomy-name` | Case-insensitive/normalized taxonomy or ingredient name collision (`US4 AC5`) |
| `422` | `INVALID_RECIPE_TRANSITION` | `https://wikicook.com/errors/invalid-recipe-transition` | Moderating a recipe not in `PENDING` state (`FR-017`) |
| `422` | `TAXONOMY_IN_USE` | `https://wikicook.com/errors/taxonomy-in-use` | Hard-deleting a taxonomy item referenced by recipes (`Edge Case 6`) |
| `422` | `FEATURED_LIMIT_EXCEEDED` | `https://wikicook.com/errors/featured-limit-exceeded` | Pinning when all 10 featured positions are occupied or recipe is not `PUBLISHED` (`US5 AC5`) |

---

## 5. TypeScript Interfaces (`src/frontend/src/features/admin/types.ts`)

```typescript
export type RejectionReasonCategory =
  | 'COPYRIGHT'
  | 'INAPPROPRIATE'
  | 'LOW_QUALITY'
  | 'DUPLICATE'
  | 'OTHER';

export type ReportTargetType = 'RECIPE' | 'REVIEW' | 'COOKSNAP' | 'USER';

export type ReportResolutionType =
  | 'HIDE_CONTENT'
  | 'DELETE_CONTENT'
  | 'WARN_USER'
  | 'SUSPEND_USER'
  | 'DISMISS';

export type TaxonomyKind = 'CATEGORY' | 'CUISINE' | 'TAG' | 'INGREDIENT';

export interface DashboardMetrics {
  publishedRecipes: number;
  publishedRecipesThisWeek: number;
  pendingRecipes: number;
  oldestPendingSubmittedAt: string | null;
  totalUsers: number;
  newUsersThisWeek: number;
  openReports: number;
  activeUsers7d: number;
  totalReviewsAndCooksnaps: number;
  platformAverageRating: number;
  proposedIngredients: number;
  popularRecipes: Array<{
    recipeId: number;
    title: string;
    reviewCount: number;
    ratingAvg: number;
    viewCount: number;
  }>;
}

export interface ModerationQueueItem {
  id: number;
  title: string;
  authorId: number | null;
  authorDisplayName: string;
  cuisineName: string;
  categoryName: string;
  coverImageUrl: string | null;
  submittedAt: string;
  version: number;
  pendingRevisionId: number | null;
  pendingRevisionVersion: number | null;
  resubmitted: boolean;
  ownSubmission: boolean;
}

export interface ReportQueueItem {
  reportId: number;
  targetType: ReportTargetType;
  targetId: number;
  targetSnippet: string;
  reason: string;
  reporterDisplayName: string;
  createdAt: string;
  openReportCount: number;
  autoQuarantined: boolean;
}

export interface AdminUserListItem {
  id: number;
  displayName: string;
  maskedEmail: string;
  role: 'MEMBER' | 'CONTRIBUTOR' | 'MODERATOR' | 'ADMINISTRATOR';
  status: 'ACTIVE' | 'SUSPENDED' | 'BANNED';
  activeSanctionEndsAt: string | null;
  createdAt: string;
  publishedRecipeCount: number;
}

export interface TaxonomyItem {
  id: number;
  taxonomyKind: TaxonomyKind;
  name: string;
  slug: string | null;
  subKind: string | null;
  aisleCategoryId: number | null;
  aisleCategoryName: string | null;
  allergens: Array<{ id: number; code: string; nameVi: string }>;
  publishedRecipeCount: number;
  totalReferenceCount: number;
  active: boolean;
  position: number;
  updatedAt: string;
}

export interface IngredientProposalItem {
  id: number;
  proposedName: string;
  nearestMatch: { id: number; name: string; similarity: number } | null;
  recipes: Array<{ id: number; title: string; status: string }>;
  proposerId: number | null;
  proposerDisplayName: string;
  createdAt: string;
}

export interface FeaturedRecipeAdminItem {
  recipeId: number;
  position: number;
  title: string;
  authorDisplayName: string;
  coverImageUrl: string | null;
  ratingAvg: number;
  reviewCount: number;
  publishedAt: string;
}

export interface AuditLogEntry {
  id: number;
  actorId: number | null;
  action: string;
  targetType: string | null;
  targetId: number | null;
  details: Record<string, unknown> | null;
  ipAddress: string | null;
  createdAt: string;
}

export type ActorDisplayNameMap = Record<string, string>;
```
