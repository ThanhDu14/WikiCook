# Implementation Plan: Recipe Bookmarks & Custom Collections (080)

**Branch**: `feature/SCRUM-99-bookmark-collection` | **Date**: 2026-12-05 | **Spec**: [spec.md](spec.md) | **Jira**: SCRUM-99 (reviewer: Nguyễn Thành Dự)

**Input**: `spec.md` (Draft, clarified 2026-10-18; checklist 16/16). Decisions and open questions: [research.md](research.md).

## Summary

A signed-in user saves a recipe with one tap into the built-in list "Đã lưu", adds it to any number of private collections from one dialog,
creates / renames / deletes collections and browses them. A recipe that is archived or removed stays as a "Không còn khả dụng" item.
Backend `com.wikicook.collection` (Controller → Service → Repository, explicit SQL on `NamedParameterJdbcTemplate`), migration `V502`, frontend
`src/features/collections/`, plus the existing `CollectionRecipePort` of 030 implemented by the new module.

## Technical Context

- **Language/Version**: Java 21, Spring Boot 3.x (Validation, `NamedParameterJdbcTemplate`); TypeScript 5 + React 18 + Vite + Tailwind.
- **Storage**: PostgreSQL 16 (`pgvector/pgvector:pg16` image of the test base), Flyway `V502__collections.sql`; `out-of-order: true` is already on.
- **Testing**: JUnit 5 + Mockito (service), `@WebMvcTest` with `@TestConfiguration` probe controller (web), Testcontainers PostgreSQL via `AbstractPostgresIT` (never H2); Vitest + Testing Library + MSW (FE).
- **Target**: Docker Compose (`docker-compose.yml` at repo root), browsers from 360 px.
- **Performance** (NFR-001): save icon reacts < 100 ms (optimistic UI); 95% of writes < 1 s; list pages < 2 s with lists at their limits — page size 20, one SQL for the page, one for the 4-photo previews (no N+1), covered by `ReadQueryCountIT` using `StatementCounting`.
- **Constraints**: ownership checked on the server for every id (FR-002/003); limits 1,000 / 50 / 500 (FR-011); names are plain text (NFR-003); no data kept on the device (FR-025).

## Constitution Check (`src/constitution.md`)

| Principle | How it is met |
|---|---|
| I Jira key in branch | `feature/SCRUM-99-bookmark-collection`; commits `feat(collection): … (SCRUM-99)` |
| II Test first | tasks list the failing tests before each implementation task; Testcontainers, no H2 |
| III Layering / C4 L3 | Controller → Service → Repository; no import of another module's `service`/`repository`/`domain`; one inward port |
| IV Server-side validation, plain-text output | `@Valid` DTOs + service rules; names returned as JSON strings, React escapes them |
| V Vietnamese strings in one store | `features/collections/strings.vi.ts` |

## Project Structure

```text
specs/080-bookmark-collection/        spec.md plan.md research.md data-model.md quickstart.md tasks.md contracts/openapi.yaml checklists/
src/specs/080-bookmark-collection/    mirror of the folder above (src/README.md)
src/backend/wikicook-db/.../db/migration/V502__collections.sql
src/backend/wikicook-app/src/main/java/com/wikicook/collection/
  controller/  CollectionController, SavedRecipeController, CollectionExceptionHandler
  service/     CollectionService (CRUD, default list, lock), SavedRecipeService (save/unsave/set/restore), CollectionQueryService (pages, previews, status)
  repository/  CollectionRepository, CollectionRecipeRepository, CollectionReadRepository (card read model)
  domain/      CollectionRow, CollectionLimits
  dto/         requests, CollectionSummary, CollectionRecipeItem, CollectionRecipePage, SavedStatus, UnsaveSnapshot, …
  exception/   CollectionException + ProblemCode
  port/        CollectionRecipePortAdapter   (implements com.wikicook.mealplan.port.CollectionRecipePort)
src/backend/wikicook-app/src/test/java/com/wikicook/collection/   unit, web, IT
src/frontend/src/features/collections/
  api/ hooks/ components/ pages/ strings.vi.ts types.ts __tests__/
src/frontend/src/mocks/handlers/collections.ts
```

## Scope boundary (what belongs to US1–US4 and what waits)

| Area | In this delivery | Decided by the TA first (see research §3) |
|---|---|---|
| **US1** save / unsave one tap, saved state on cards and detail, confirmation when in collections, 1,000 limit message, error rollback | **yes** | Undo (TA-5), guest save completion (TA-5), offline message (TA-5) are *planned* in `tasks.md` but their cut-off is the TA's |
| **US2** dialog: tick several collections, inline create, atomic apply, full collection "Đã đầy" | **yes** | — |
| **US3** create / rename / delete, duplicate and 50-limit messages, default list protected | **yes** | — |
| **US4** "Bộ sưu tập của tôi" (Đã lưu first, counts, previews), list of one collection (cards, 20 per page, sort), remove from collection | **yes** (previews: TA-5) | — |
| **US5** unavailable items: name only, no link, remove one, remove all | **yes** (item display and remove one); "remove all" planned (TA-5) | — |
| FR-026 picker | existing port implemented (all saved) | per-collection paging (TA-3) |
| Out of scope in the spec | sharing, public collections, drag-and-drop order, notes, counters, AI preference signal | — |

Nothing in the right column is declared "deferred" by this plan.

## Phases

1. **Spec Kit** (this folder) → sync `src/specs/` → `speckit-analyze`.
2. **Migration** V502 + `CollectionsMigrationIT` (clean install and upgrade from V501).
3. **Backend**: domain/repository → services (TDD) → controllers → port adapter → ITs.
4. **Frontend**: types/api/MSW → hooks → `RecipeSaveButton` + dialog → pages → mount points (cards, detail) → Vitest.
5. **Integration**: Compose from root, scripted smoke (quickstart), restart, screenshots; docs (AI log, PR draft, sprint report, smoke rows).

## Complexity Tracking

| Deviation | Reason |
|---|---|
| `recipe_name` column and 50-char name (schema delta, TA-2) | spec FR-020 / FR-015 |
| `RecipeCard.actions` slot + 2 one-line edits in `features/search` | the only way to put the shared card's save icon without a second card component (research R13) |
| `PUT /saved-recipes/{id}/collections` and `/restore` beyond plain CRUD | FR-013 atomic dialog and FR-008 exact undo |
