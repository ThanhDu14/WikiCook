# Implementation Plan: Admin Dashboard & Content Moderation

**Branch**: `feature/100-admin-moderation` | **Date**: 2026-11-28 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/100-admin-moderation/spec.md` (Status: Clarified), [research.md](research.md), [data-model.md](data-model.md), [contracts/integration.md](contracts/integration.md), and [contracts/openapi.yaml](contracts/openapi.yaml).

**Status**: Ready for Implementation (Sprint 05 / PA5).

---

## 1. Summary

The **100-admin-moderation** module delivers WikiCook's centralized content moderation and platform governance control center across backend (`com.wikicook.admin`) and frontend (`src/features/admin`), aligned 100% with the merged `origin/main` baseline (`010`, `011`, `020`, `030`, `031`, `040`, `050`, `070`):

1. **Recipe Moderation Queue (`US1` — `AD02`, `AD03`, `AD04`)**: FIFO queue (`20/page`) of `PENDING` recipes and `PENDING` `recipe_revisions` with full inspection preview, revision diff comparison, single and batch (`<= 20`) Approve / Reject / Request Revision workflows, self-moderation prohibition (`403 SELF_MODERATION_FORBIDDEN`), Optimistic Concurrency Control (`409 MODERATION_CONFLICT`), `recipe_status_history.message` persistence (`V203`), in-transaction `RecipeSearchIndexFacade.reindex(recipeId)` (`020`), and non-blocking post-commit AI event dispatch (`RecipePublishedEvent`, `RecipeRevisionApprovedEvent`).
2. **Community Report Resolution (`US2` — `AD05`, `AD06`)**: Target-grouped queue of `OPEN` reports across all 4 target types (`RECIPE`, `REVIEW`, `COOKSNAP`, `USER`) prioritizing auto-quarantined items (`>= 10` reports), enforcing Staff conflict-of-interest shielding (`403 STAFF_REPORT_RESTRICTED`), batch-resolving concurrent target reports (`409` on race), delegating review/Cooksnap visibility & lock-free rating recalculation through `com.wikicook.review.api.CommunityModerationFacade` (`UC-070-08`, never bumping `recipes.version`), and delegating account suspensions through `010`'s `AccountAdminFacade.suspend(...)`.
3. **Proposed Ingredient Triage (`AD11` — `060 FR-007` & `UC-100-01/04`)**: Moderator-accessible (`@ModeratorOnly`) queue for `ingredients.status = 'PROPOSED'` with `pg_trgm` nearest-match suggestions, supporting Approve, Merge into existing `APPROVED` ingredient (writing `dietary_notices` `INGREDIENT_MERGED` per `V211`), and Reject (transitioning referencing `PENDING` recipes to `REVISION_REQUESTED`).
4. **User Governance & Ban Cascade (`US3` — `AD07`)**: Masked-email (`n***@gmail.com`) user search and infraction dossier for `@ModeratorOnly`, reusing `010`'s `AccountAdminController` for role changes, suspensions (`<= 30` days), permanent bans, and reinstatements, augmented with synchronous `AccountBannedEvent` handling to archive `PUBLISHED` recipes and reject `PENDING` submissions of permanently banned users.
5. **Master Taxonomy CRUD (`US4` — `AD08`)**: `@AdministratorOnly` management across Categories, Cuisines, Tags (`TAG`/`EQUIPMENT`/`METHOD`), and Master Ingredients (`ingredients.is_active`), enforcing `422 TAXONOMY_IN_USE` against hard-deleting referenced items, `409 DUPLICATE_TAXONOMY_NAME`, and `dietary_notices` (`INGREDIENT_REMOVED`, `ALLERGEN_REMOVED`).
6. **Featured Recipe Curation (`US5` — `AD09`)**: `@AdministratorOnly` pin, unpin, and atomic two-step (`NULL`-then-assign) reordering of up to 10 `PUBLISHED` recipes via `recipes.featured_position` (`1..10`) compatible with non-deferrable `uq_recipes_featured` and never incrementing `recipes.version`.
7. **Platform Metrics Dashboard & Append-Only Audit Viewer (`US6` — `AD01`, `AD10` + `090` Slot)**: 8 KPI cards and popular recipes table (`recipes.view_count` added in `V503`), extended `@AdministratorOnly` `/api/v1/admin/audit-logs` filtering (`actorId`, `targetType`) keeping `AuditLogDto` 100% unchanged (`0% PII` per `010 NFR-009`), decoupled actor name lookup via `GET /api/v1/admin/users/actors?ids=...` (`@AdministratorOnly`, rendering `"Hệ thống"` / `"Người dùng đã xóa"` on `AD10`), and `adminSlotRegistry.ts` for Spec `090`'s `/admin/nutrition` screen.

---

## 2. Technical Context

**Language/Version**: Java 21 LTS (Backend); TypeScript 5.9.3 + React 18.3.1 (Frontend).

**Primary Dependencies** *(100% existing in repository — zero new libraries added)*:
- *Backend*: Spring Boot 3.5.16 (`spring-boot-starter-web`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-oauth2-resource-server`), Flyway 11.7.2 (`wikicook-db`), `wikicook-ai` (`AiAsyncConfig`), `springdoc-openapi-starter-webmvc-ui` 2.8.13.
- *Frontend*: Vite 6.4.5, React Router 6.30.6, Tailwind CSS 3.4.19, shared fetch client `src/shared/api/client.ts`.

**Storage**:
- *PostgreSQL 16* (`pgvector/pgvector:pg16`): Schema delta managed exclusively via `V503__admin.sql` (`moderation_actions`, `ingredients.is_active`, `recipes.view_count`, `chk_recipes_featured_position`, and missing unique/lookup indexes on `reports`, `audit_logs`, `user_suspensions`, `ingredients`), building on `V001`–`V501`.

**Testing**:
- *Backend*: JUnit 5, Mockito, AssertJ, Spring MockMvc, `@SpringBootTest` with **Testcontainers PostgreSQL 16** (never H2). JaCoCo `LINE >= 0.70` and `BRANCH >= 0.70` enforced on `com.wikicook.admin.service` in `wikicook-app/pom.xml`.
- *Frontend*: Vitest 3.2.7, React Testing Library 16.3.3, MSW 2.15.0.

**Target Platform**: Linux Docker Compose stack (`db`, `app`, `web`, `mailpit`); desktop ($\ge 1024\text{px}$) and tablet ($\ge 768\text{px}$) browsers (NFR-005).

**Project Type**: Modular Monolith Web Application (Spring Boot REST API under `/api/v1` + React SPA).

**Performance Goals**:
- Moderation queue (`GET /api/v1/admin/moderation/recipes`) and individual approve/reject actions: p95 $< 800\text{ms}$ (NFR-001, SC-001).
- Bulk moderation up to 20 recipes: single atomic transaction $< 1500\text{ms}$ without partial failure (SC-002).
- Filtered audit log queries (`GET /api/v1/admin/audit-logs`): $< 1000\text{ms}$ (NFR-002).

**Constraints**:
- Zero PII (`email`, `displayName`) inside `audit_logs.details` at any depth; `actor_id = NULL` for system actions.
- `audit_logs` strictly append-only at DB trigger (`trg_audit_logs_append_only`) and API levels.
- Zero modifications to `V001`–`V501` and zero modifications to `com.wikicook.recipe.domain.Recipe`.
- Never increment `recipes.version` during rating recalculation or `featured_position` pin/unpin/reorder.

**Scale/Scope**: 11 prototype screens (`AD01`–`AD11`) + 1 sidebar extension slot (`090`), 37 OpenAPI operations (plus 5 reused `010` user endpoints and 2 existing `070` report endpoints), 6 User Stories (`US1`–`US6`).

---

## 3. Constitution Check

*GATE: Verified before Phase 0 research and re-verified after Phase 1 design (`data-model.md`, `contracts/*`).*

| Constitution Principle | Assessment | Verification & Enforcement Details |
|---|:---:|---|
| **I. Spec Before Code** | ✅ PASS | `spec.md`, `research.md`, `data-model.md`, `contracts/integration.md`, `contracts/openapi.yaml`, `quickstart.md`, and `tasks.md` are ratified and mirrored 0-diff to `src/specs/100-admin-moderation/` before writing any production or test source code. *(Branch `feature/100-admin-moderation` & pure Conventional Commits follow Lead directive).* |
| **II. Test-First (Non-Negotiable)** | ✅ PASS | Every phase in `tasks.md` places failing JUnit 5 / Mockito unit tests, Testcontainers PostgreSQL 16 `*IT.java` integration tests, and Vitest component tests strictly **before** implementation tasks. `wikicook-app/pom.xml` enforces JaCoCo `>= 70%` line & branch coverage on `com.wikicook.admin.service`. |
| **III. Simple Layered Architecture** | ✅ PASS | Strict `Controller → Service → Repository → PostgreSQL` flow; immutable Java 21 Record DTOs; zero JPA entity leakage; zero new Maven/npm dependencies; cross-module calls strictly traverse `auth.api`, `review.api`, `search.api`, `common.event`, and `ai.config`. |
| **IV. Security & User Data** | ✅ PASS | `@ModeratorOnly` and `@AdministratorOnly` method security + business-level guards (self-moderation `403`, staff report shield `403`, Moderator 30-day suspension cap); Bean Validation (`@Valid`); parameterized SQL/JPA; masked emails (`n***@gmail.com`); 0% PII in `audit_logs.details`; RFC 7807 `ProblemDetail` with zero stack-trace leakage. |
| **V. Consistent UX** | ✅ PASS | 100% Vietnamese UI strings centralized in `src/features/admin/strings.vi.ts`; sole API client `src/shared/api/client.ts`; Soft Editorial design tokens (`wk-*`); complete loading, empty, error, and populated states across `AD01`–`AD11`; responsive desktop/tablet layout. |

**Gate Result**: **PASS (0 Violations)**.

---

## 4. Project Structure

### Documentation Layout (`specs/100-admin-moderation/` & `src/specs/100-admin-moderation/`)

```text
specs/100-admin-moderation/
├── spec.md                     # Clarified feature requirements (US1-US6, FR-001..FR-021, SC-001..SC-006)
├── research.md                 # Phase 0/1 technical decisions R1-R7 aligned with origin/main
├── data-model.md               # V503__admin.sql DDL, domain models, Record DTOs, TypeScript types
├── plan.md                     # Implementation plan, Constitution Check & Traceability Matrix
├── quickstart.md               # Runnable Docker, Testcontainers, Vitest & cURL validation guide
├── tasks.md                    # Dependency-ordered TDD task checklist
├── checklists/
│   └── requirements.md         # Specification quality checklist
└── contracts/
    ├── integration.md          # C4 Level 3 Java facades, events & SPA slot contracts
    └── openapi.yaml            # OpenAPI 3.0.3 REST contract (37 operations)
```

### Source Code Layout (`src/`)

```text
src/
├── backend/
│   ├── wikicook-db/src/main/resources/db/migration/
│   │   └── V503__admin.sql
│   └── wikicook-app/
│       ├── pom.xml                                                     # Add JaCoCo >= 0.70 rule for com.wikicook.admin.service
│       └── src/
│           ├── main/java/com/wikicook/
│           │   ├── common/event/
│           │   │   ├── RecipePublishedEvent.java
│           │   │   ├── RecipeRevisionApprovedEvent.java
│           │   │   └── RecipeArchivedEvent.java
│           │   ├── auth/
│           │   │   ├── api/AccountBannedEvent.java
│           │   │   ├── controller/AuditLogController.java              # Add actorId & targetType filter params (AuditLogDto unchanged)
│           │   │   ├── controller/SecurityExceptionAdvice.java         # Handle AuthException across modules
│           │   │   └── service/
│           │   │       ├── AccountAdminService.java                    # Publish AccountBannedEvent in ban()
│           │   │       └── AuditService.java                           # Filter actorId/targetType (0% PII on AuditLogDto)
│           │   ├── review/
│           │   │   ├── api/CommunityModerationFacade.java
│           │   │   ├── controller/ReviewReportController.java          # Add POST /recipes/{id}/reports & /users/{id}/reports
│           │   │   ├── repository/ReportRepository.java                # Add recipe/user duplicate report queries
│           │   │   └── service/
│           │   │       ├── CommunityModerationService.java
│           │   │       └── ReviewReportService.java                    # Audit CONTENT_AUTO_QUARANTINED & recipe/user reports
│           │   ├── aiplanner/embedding/
│           │   │   └── RecipeEmbeddingEventListener.java               # @Async(AI_TASK_EXECUTOR) AFTER_COMMIT listener
│           │   └── admin/
│           │       ├── controller/
│           │       │   ├── AdminExceptionHandler.java
│           │       │   ├── AdminModerationController.java
│           │       │   ├── AdminReportController.java
│           │       │   ├── AdminIngredientProposalController.java
│           │       │   ├── AdminUserController.java
│           │       │   ├── AdminTaxonomyController.java
│           │       │   ├── AdminFeaturedRecipeController.java
│           │       │   └── AdminDashboardController.java
│           │       ├── domain/
│           │       │   ├── ModerationAction.java
│           │       │   ├── ModerationActionType.java
│           │       │   ├── ReportTargetType.java
│           │       │   ├── ReportResolutionType.java
│           │       │   ├── RejectionReasonCategory.java
│           │       │   └── TaxonomyKind.java
│           │       ├── dto/
│           │       │   ├── DashboardMetricsDto.java
│           │       │   ├── PopularRecipeRowDto.java
│           │       │   ├── ModerationQueueItemDto.java
│           │       │   ├── ModerationQueuePageDto.java
│           │       │   ├── RecipeModerationDetailDto.java
│           │       │   ├── ApproveRecipeRequest.java
│           │       │   ├── RejectRecipeRequest.java
│           │       │   ├── RequestRevisionRequest.java
│           │       │   ├── BulkModerationRequest.java
│           │       │   ├── ModerationResultDto.java
│           │       │   ├── BulkModerationResultDto.java
│           │       │   ├── PublishedRecipeItemDto.java
│           │       │   ├── PublishedRecipePageDto.java
│           │       │   ├── ArchivePublishedRecipeRequest.java
│           │       │   ├── ReportQueueItemDto.java
│           │       │   ├── ReportQueuePageDto.java
│           │       │   ├── ReportDetailDto.java
│           │       │   ├── ResolveReportRequest.java
│           │       │   ├── ReportResolutionResultDto.java
│           │       │   ├── AdminUserListItemDto.java
│           │       │   ├── AdminUserPageDto.java
│           │       │   ├── AdminUserDossierDto.java
│           │       │   ├── TaxonomyLookupsDto.java
│           │       │   ├── AllergenChipDto.java
│           │       │   ├── TaxonomyItemDto.java
│           │       │   ├── TaxonomyPageDto.java
│           │       │   ├── UpsertCategoryOrCuisineRequest.java
│           │       │   ├── UpsertTagRequest.java
│           │       │   ├── UpsertIngredientRequest.java
│           │       │   ├── TaxonomyStatusRequest.java
│           │       │   ├── IngredientProposalItemDto.java
│           │       │   ├── IngredientProposalPageDto.java
│           │       │   ├── ApproveIngredientProposalRequest.java
│           │       │   ├── MergeIngredientProposalRequest.java
│           │       │   ├── RejectIngredientProposalRequest.java
│           │       │   ├── FeaturedRecipeAdminItemDto.java
│           │       │   ├── CandidateRecipeDto.java
│           │       │   ├── PinFeaturedRecipeRequest.java
│           │       │   └── ReorderFeaturedRecipesRequest.java
│           │       ├── exception/
│           │       │   ├── AdminErrorCode.java
│           │       │   └── AdminDomainException.java
│           │       ├── listener/
│           │       │   └── AdminAccountBanListener.java
│           │       ├── repository/
│           │       │   ├── ModerationActionRepository.java
│           │       │   ├── AdminRecipeModerationRepository.java
│           │       │   ├── AdminReportQueryRepository.java
│           │       │   ├── AdminIngredientProposalRepository.java
│           │       │   ├── AdminTaxonomyRepository.java
│           │       │   ├── AdminFeaturedRecipeRepository.java
│           │       │   ├── AdminUserQueryRepository.java
│           │       │   ├── AdminDashboardRepository.java
│           │       │   └── DietaryNoticeWriteRepository.java
│           │       └── service/
│           │           ├── RecipeModerationService.java
│           │           ├── ReportModerationService.java
│           │           ├── IngredientProposalService.java
│           │           ├── AdminUserQueryService.java
│           │           ├── AdminTaxonomyService.java
│           │           ├── FeaturedRecipeCurationService.java
│           │           └── AdminDashboardService.java
│           └── test/java/com/wikicook/
│               ├── aiplanner/embedding/
│               │   └── RecipeEmbeddingEventListenerTest.java
│               ├── review/service/
│               │   └── CommunityModerationServiceTest.java
│               └── admin/
│                   ├── repository/
│                   │   └── AdminMigrationAndImmutabilityIT.java
│                   ├── service/
│                   │   ├── RecipeModerationServiceTest.java
│                   │   ├── ReportModerationServiceTest.java
│                   │   ├── IngredientProposalServiceTest.java
│                   │   ├── AdminUserQueryServiceTest.java
│                   │   ├── AdminTaxonomyServiceTest.java
│                   │   ├── FeaturedRecipeCurationServiceTest.java
│                   │   └── AdminDashboardServiceTest.java
│                   └── controller/
│                       ├── AdminModerationControllerIT.java
│                       ├── AdminReportControllerIT.java
│                       ├── AdminIngredientProposalControllerIT.java
│                       ├── AdminUserGovernanceIT.java
│                       ├── AdminTaxonomyControllerIT.java
│                       ├── AdminFeaturedRecipeControllerIT.java
│                       └── AdminDashboardAndAuditIT.java
└── frontend/
    ├── e2e/
    │   ├── fakeAuthApi.ts                                              # Optional role support for E2E isolation tests
    │   └── admin-isolation.spec.ts                                     # Playwright E2E for ADMINISTRATOR admin-only flow
    └── src/
        ├── shared/api/safeRedirect.ts                                  # Add isAdminAreaPath & postSignInPath
        ├── styles/wikicook-web.css                                     # Responsive .admin-layout__logout styles (360px+)
        ├── app/
        │   ├── App.test.tsx                                            # Verify ADMINISTRATOR isolation & MODERATOR parity
        │   ├── AppLayout.tsx                                           # Add "Quản trị" nav link for Moderator/Administrator
        │   └── routes.tsx                                              # Mount /admin/* RequireRole guards, RedirectAdminToDashboard, /admin/* catch-all
        └── features/
            ├── auth/
            │   ├── guards.tsx                                          # Update RedirectIfAuthenticated; add RedirectAdminToDashboard
            │   ├── hooks/useSignOut.ts                                 # Support configurable redirectTo (e.g., '/login')
            │   └── pages/                                              # LoginPage, AuthCallbackPage, ReauthConfirmPage -> /admin for ADMINISTRATOR
            └── admin/
                ├── strings.vi.ts                                       # 100% centralized Vietnamese UI strings (incl. sidebar.signOut)
                ├── types.ts
                ├── api/
                │   └── adminApi.ts                                     # Calls shared/api/client.ts exclusively
                ├── lib/
                │   └── adminSlotRegistry.ts                            # Extension slot for Spec 090 /admin/nutrition
                ├── components/
                │   ├── AdminLayout.tsx                                 # 9-link sidebar, role badges, ADMIN sign-out & hidden public exits
                │   └── RejectOrRevisionDialog.tsx                      # AD04 modal for reject / request-revision
                ├── pages/
                │   ├── AdminDashboardPage.tsx                          # AD01
                │   ├── ModerationQueuePage.tsx                         # AD02
                │   ├── ModerationDetailPage.tsx                        # AD03
                │   ├── ReportsQueuePage.tsx                            # AD05
                │   ├── ReportDetailPage.tsx                            # AD06
                │   ├── IngredientProposalsPage.tsx                     # AD11
                │   ├── AdminUsersPage.tsx                              # AD07
                │   ├── AdminTaxonomyPage.tsx                           # AD08
                │   ├── AdminFeaturedPage.tsx                           # AD09
                │   ├── AdminNutritionSlotPage.tsx                      # 090 Sidebar Slot
                │   └── AdminAuditLogsPage.tsx                          # AD10
                └── __tests__/
                    ├── AdminLayoutAndGuards.test.tsx
                    ├── ModerationQueueAndDetail.test.tsx
                    ├── ReportsAndProposals.test.tsx
                    ├── AdminUsersPage.test.tsx
                    ├── AdminTaxonomyAndFeatured.test.tsx
                    └── AdminDashboardAndAudit.test.tsx
```

**Structure Decision**: Modular monolith feature package `com.wikicook.admin` on the backend and `src/features/admin/` on the frontend, matching `architecture.md` Sections 5.4 and 6.4.

---

## 5. Step-by-Step Implementation Strategy

1. **Phase 1 — Setup & Build Gates**: Configure JaCoCo `>= 70%` line & branch rule for `com.wikicook.admin.service` in `wikicook-app/pom.xml`; scaffold `com.wikicook.admin` and `src/features/admin` packages, domain enums, error codes (`AdminErrorCode`, `AdminDomainException`), and `AdminExceptionHandler`.
2. **Phase 2 — Foundational Schema (`V503__admin.sql`) & Cross-Module Contracts**: Author `V503__admin.sql`, `ModerationAction` entity/repo, shared events (`RecipePublishedEvent`, `RecipeRevisionApprovedEvent`, `RecipeArchivedEvent`, `AccountBannedEvent`), `CommunityModerationFacade` + `CommunityModerationService`, `RecipeEmbeddingEventListener`, `SecurityExceptionAdvice` `AuthException` handler, and `DietaryNoticeWriteRepository`; verify schema, constraints, and `audit_logs` immutability trigger via `AdminMigrationAndImmutabilityIT` (Testcontainers PostgreSQL 16).
3. **Phase 3 — `US1` Recipe Moderation Queue & Proposed Ingredients (`AD02`–`AD04`, `AD11`, P1 MVP)**: TDD unit + Testcontainers ITs first, then `AdminRecipeModerationRepository`, `RecipeModerationService`, `AdminModerationController`, `AdminIngredientProposalRepository`, `IngredientProposalService`, and `AdminIngredientProposalController`.
4. **Phase 4 — `US2` Community Report Resolution Queue (`AD05`–`AD06`, P1 MVP)**: TDD unit + Testcontainers ITs first, then recipe/user report endpoints + auto-quarantine audit logging in `070`, followed by `AdminReportQueryRepository`, `ReportModerationService`, and `AdminReportController`.
5. **Phase 5 — `US3` User Governance Read-Model & Ban Cascade (`AD07`, P2)**: TDD unit + Testcontainers ITs first, then `AccountAdminService.ban()` `AccountBannedEvent` publication, `AdminAccountBanListener`, `AdminUserQueryRepository`, `AdminUserQueryService`, and `AdminUserController`.
6. **Phase 6 — `US4` Master Taxonomy Management (`AD08`, P2)**: TDD unit + Testcontainers ITs first, then `AdminTaxonomyRepository`, `AdminTaxonomyService` (with `dietary_notices` hooks and FTS reindexing), and `AdminTaxonomyController`.
7. **Phase 7 — `US5` Featured Recipe Curation (`AD09`, P2)**: TDD unit + Testcontainers ITs first, then `AdminFeaturedRecipeRepository`, `FeaturedRecipeCurationService` (`NULL`-then-assign reorder without version bump), and `AdminFeaturedRecipeController`.
8. **Phase 8 — `US6` Analytics Dashboard & Audit Trail (`AD01`, `AD10`, P3)**: TDD unit + Testcontainers ITs first, then `AuditService`/`AuditLogController` filter extensions (`actorId`, `targetType` while preserving `AuditLogDto` 100% unchanged), `GET /api/v1/admin/users/actors?ids=...` (`@AdministratorOnly`) actor lookup, `AdminDashboardRepository`, `AdminDashboardService`, and `AdminDashboardController`.
9. **Phase 9 — Frontend Admin SPA (`AD01`–`AD11` + `090` Slot) & Vitest Suite**: TDD Vitest component/flow suites first, then `strings.vi.ts`, `types.ts`, `adminApi.ts`, `adminSlotRegistry.ts`, `AdminLayout.tsx`, all 11 screens, `AppLayout.tsx` `"Quản trị"` link, and `routes.tsx` guards.
10. **Phase 10 — Full Quality Gate Verification & Mirror Sync**: Run `mvn verify` (Surefire + Failsafe Testcontainers + JaCoCo $\ge 70\%$), `npm run lint`, `npm test`, `npm run build`, and verify 0-diff sync with `src/specs/100-admin-moderation/`.
11. **Follow-up — `ADMINISTRATOR` Admin-Only SPA Isolation (`FR-021`, `010 FR-011`)**: Enforce frontend-only isolation without altering backend RBAC / `RoleHierarchy`: add `isAdminAreaPath` and `postSignInPath` in `safeRedirect.ts`; update `RedirectIfAuthenticated` and add `RedirectAdminToDashboard` in `guards.tsx`; route `LoginPage`, `AuthCallbackPage`, and `ReauthConfirmPage` to `/admin` for `ADMINISTRATOR`; support configurable `redirectTo` in `useSignOut` and add sidebar `"Đăng xuất"` (returning `ADMINISTRATOR` to `/login`), hide `"Về trang công khai"`, and point the logo to `/admin` in `AdminLayout.tsx` (preserving existing behavior for `MODERATOR` and lower roles); wrap public/member/cooking routes with `RedirectAdminToDashboard` and add `/admin/*` catch-all in `routes.tsx`, verified via Vitest TDD and Playwright E2E.
12. **Follow-up — `ADMINISTRATOR` Published Recipe Search & Soft-Archive (`US6`, `AD01`)**: Add `@AdministratorOnly` endpoints `GET /api/v1/admin/moderation/recipes/published` and `POST /api/v1/admin/moderation/recipes/{recipeId}/archive` (refactoring `AdminModerationController` to method-level `@ModeratorOnly` / `@AdministratorOnly`) with OCC `version`, `featured_position = NULL`, pending-revision/open-report closure, `recipe_status_history`, FTS `reindex`, `"RECIPE_ARCHIVED"` 0% PII audit entry, and `RecipeArchivedEvent`; wire `AdminDashboardPage.tsx` (with `overflowX: 'auto'` 360px-safe table wrappers and shared archive modal on both popular & published tables, hidden for `MODERATOR`).

---

## 6. Complexity Tracking

**Constitution Violations**: **None (0 violations, 0 new third-party dependencies)**.

Key architectural trade-offs documented for reviewer clarity:

| Design Choice | Why Chosen | Simpler / Alternative Option Rejected Because |
|---|---|---|
| **Dedicated `AdminRecipeModerationRepository` (JDBC) instead of expanding `com.wikicook.recipe.domain.Recipe`** | Avoids touching `060`'s JPA entity, guarantees exact conditional `WHERE id = ? AND status = 'PENDING' AND version = ?` SQL, and prevents accidental writes to read-only columns. | Expanding `Recipe.java` in `100` creates guaranteed Git merge conflicts with `060-recipe-editor` and risks Hibernate dirty-checking side effects. |
| **Two-step `NULL`-then-assign SQL in `FeaturedRecipeCurationService.reorder`** | PostgreSQL partial unique index `uq_recipes_featured` (`WHERE featured_position IS NOT NULL`) cannot be declared `DEFERRABLE`. Clearing to `NULL` before assigning `1..N` in one `@Transactional` method avoids transient unique violations without bumping `recipes.version`. | Row-by-row JPA saves fail with `23505 unique_violation` when swapping positions (e.g., `1 ↔ 2`) and increment `recipes.version` unnecessarily. |
| **`CommunityModerationFacade` (`070`) + `AccountBannedEvent` (`010`)** | Preserves strict C4 Level 3 boundaries (`architecture.md` §5.3): `admin` never imports `review.domain`/`repository` or `auth.service`, while reusing `070`'s post-commit file deletion and rating recalculation (`UC-070-08`). | Direct cross-module SQL in `admin` would leak orphan Cooksnap files on disk and duplicate rating aggregation SQL. |

---

## 7. Traceability & Verification Matrix

| Requirement / Criterion | Summary | Implementation Location | Automated Verification |
| :---: | :--- | :--- | :--- |
| **FR-001** | FIFO `PENDING` moderation queue (20/page) | `AdminRecipeModerationRepository`, `ModerationQueuePage.tsx` | `AdminModerationControllerIT`, `ModerationQueueAndDetail.test.tsx` |
| **FR-002** | Full recipe preview (steps, ingredients, media, diff) | `RecipeModerationService`, `ModerationDetailPage.tsx` | `AdminModerationControllerIT`, `ModerationQueueAndDetail.test.tsx` |
| **FR-003** | Approve, Reject (reason), Request Revision (notes) | `RecipeModerationService`, `RejectOrRevisionDialog.tsx` | `RecipeModerationServiceTest`, `AdminModerationControllerIT` |
| **FR-004** | Bulk Approve / Bulk Reject ($\le 20$ recipes) | `RecipeModerationService.bulkModerate`, `ModerationQueuePage.tsx` | `RecipeModerationServiceTest`, `AdminModerationControllerIT` |
| **FR-005** | Write `recipe_status_history.message` & `audit_logs` | `AdminRecipeModerationRepository`, `AuditWriter` | `AdminModerationControllerIT` |
| **FR-006** | Self-moderation prevention (`403`) & disabled UI checkbox | `RecipeModerationService`, `ModerationQueuePage.tsx` | `RecipeModerationServiceTest`, `AdminModerationControllerIT`, `ModerationQueueAndDetail.test.tsx` |
| **FR-007** | OCC `version` & target-level report conflict (`409`) | `AdminRecipeModerationRepository`, `ReportModerationService` | `AdminModerationControllerIT`, `AdminReportControllerIT` |
| **FR-008** | Open reports queue filtered by 4 target types & reason | `AdminReportQueryRepository`, `ReportsQueuePage.tsx` | `AdminReportControllerIT`, `ReportsAndProposals.test.tsx` |
| **FR-009** | Report resolutions (`HIDE`, `DELETE`, `WARN`, `SUSPEND`, `DISMISS`) | `ReportModerationService`, `CommunityModerationFacade`, `ReportDetailPage.tsx` | `ReportModerationServiceTest`, `AdminReportControllerIT` |
| **FR-010** | User search, masked email, dossier, sanctions via `010` | `AdminUserQueryService`, `AccountAdminFacade`, `AdminUsersPage.tsx` | `AdminUserQueryServiceTest`, `AdminUserGovernanceIT`, `AdminUsersPage.test.tsx` |
| **FR-011** | Moderator $\le 30$-day cap; Admin-only ban/reinstate/role | `AccountActionPolicy` (`010`), `AdminUsersPage.tsx` | `AdminUserGovernanceIT`, `AdminUsersPage.test.tsx` |
| **FR-012** | Taxonomy CRUD + `is_active = false` deactivation (`422` delete guard) | `AdminTaxonomyService`, `AdminTaxonomyPage.tsx` | `AdminTaxonomyServiceTest`, `AdminTaxonomyControllerIT`, `AdminTaxonomyAndFeatured.test.tsx` |
| **FR-013** | Featured curation `1..10` via `recipes.featured_position` | `FeaturedRecipeCurationService`, `AdminFeaturedPage.tsx` | `FeaturedRecipeCurationServiceTest`, `AdminFeaturedRecipeControllerIT` |
| **FR-014** | 100% actions logged in append-only `audit_logs` (`actorId = null` for system) | `AuditWriter` (`AuditService`), `ReviewReportService` | `AdminMigrationAndImmutabilityIT`, all `*ControllerIT` |
| **FR-015** | Admin-only searchable/filterable audit log viewer (`AD10`) | `AuditLogController`, `AuditService`, `AdminUserController#lookupActors`, `AdminAuditLogsPage.tsx` | `AuditLogIT`, `AdminDashboardAndAuditIT`, `AdminDashboardAndAudit.test.tsx` |
| **FR-016** | Real-time KPI dashboard, popular recipes (`view_count`), & `ADMINISTRATOR` published archive (`AD01`) | `AdminDashboardService`, `RecipeModerationService`, `AdminDashboardPage.tsx` | `AdminDashboardServiceTest`, `RecipeModerationServiceTest`, `AdminModerationControllerIT`, `AdminDashboardAndAuditIT`, `AdminDashboardAndAudit.test.tsx` |
| **FR-017** | Recipe status transition guard (`422` on invalid state) | `RecipeModerationService` | `RecipeModerationServiceTest`, `AdminModerationControllerIT` |
| **FR-018** | Non-blocking `RecipePublishedEvent` on `AI_TASK_EXECUTOR` | `RecipeModerationService`, `RecipeEmbeddingEventListener` | `RecipeEmbeddingEventListenerTest`, `AdminModerationControllerIT` |
| **FR-019** | Forensic `audit_logs` retention + 0% PII + `"Người dùng đã xóa"` | `AuditService` (`AuditLogDto` unchanged), `AdminUserController#lookupActors`, `V102` trigger | `AuditLogIT`, `AdminMigrationAndImmutabilityIT`, `AdminDashboardAndAuditIT` |
| **FR-020** | Auto-quarantined (`>= 10`) priority & restore rating sync (`UC-070-08`) | `ReviewReportService`, `CommunityModerationService`, `ReportModerationService` | `CommunityModerationServiceTest`, `AdminReportControllerIT` |
| **FR-021 / 010 FR-011** | `ADMINISTRATOR` SPA isolation to `/admin/*`, sidebar sign-out, `MODERATOR` & backend RBAC unchanged | `safeRedirect.ts`, `guards.tsx`, `LoginPage.tsx`, `AuthCallbackPage.tsx`, `useSignOut.ts`, `ReauthConfirmPage.tsx`, `AdminLayout.tsx`, `routes.tsx` | `safeRedirect.test.ts`, `guards.test.tsx`, `LoginPage.test.tsx`, `AuthCallbackPage.test.tsx`, `ReauthConfirmPage.test.tsx`, `AdminLayoutAndGuards.test.tsx`, `App.test.tsx`, `admin-isolation.spec.ts` |
| **060 FR-007 / AD11** | Proposed ingredient Approve / Merge (`dietary_notices`) / Reject | `IngredientProposalService`, `IngredientProposalsPage.tsx` | `IngredientProposalServiceTest`, `AdminIngredientProposalControllerIT`, `ReportsAndProposals.test.tsx` |
| **SC-001..SC-006** | Latency $< 800\text{ms}$, batch $\le 20$, 100% audit, RBAC & OCC `409` | Indexed SQL (`V503`), `@ModeratorOnly` / `@AdministratorOnly` | Full `*IT.java` & Vitest suites |

---

## 8. Manual Test Scenarios

1. **`TC-MAN-100-01` (Concurrent Moderation OCC Conflict — `AD03`)**: Open the same `PENDING` recipe in two browser profiles signed in as Moderator A and Moderator B. Approve in Moderator A's window, then click Reject in Moderator B's window → verify non-blocking `409` banner (*"Nội dung này đã được xử lý bởi Moderator khác..."*) and automatic queue refresh.
2. **`TC-MAN-100-02` (Append-Only Audit Immutability & GDPR Deletion)**: Run `UPDATE audit_logs SET action = 'TAMPER'` in `psql` → verify PostgreSQL trigger raises `'audit_logs is append-only and cannot be updated or deleted'`. Delete a user row and open `/admin/audit-logs` as Administrator → verify historical rows render `"Người dùng đã xóa"` with zero email/displayName in `details`.
3. **`TC-MAN-100-03` (Moderator vs Administrator Defense-in-Depth)**: Sign in as Moderator → verify sidebar hides `Danh mục`, `Nổi bật`, `Ước tính dinh dưỡng`, `Nhật ký kiểm toán`; verify `AD11` (`Nguyên liệu đề xuất`) is accessible; verify `AD07` hides role dropdown, permanent ban, and reinstatement buttons; verify direct URL `/admin/taxonomy` redirects to `/access-denied`.
4. **`TC-MAN-100-04` (`ADMINISTRATOR` Admin-Only SPA Isolation & `MODERATOR` Parity)**: Sign in as `ADMINISTRATOR` (email/password or Google OAuth) → verify auto-redirect to `/admin` (ignoring `?redirect=/meal-planner`, preserving `?redirect=/admin/users`); verify sidebar hides `"Về trang công khai"`, logo points to `/admin`, and `"Đăng xuất"` returns to `/login`; verify navigating to `/`, `/search`, `/meal-planner`, `/profile`, `/cooking/1`, `/access-denied`, or unknown paths redirects back to `/admin`; verify `MODERATOR` retains public/member access and `"Về trang công khai"`.
