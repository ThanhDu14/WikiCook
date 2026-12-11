# SCRUM-99 — `080` Bookmarks & Custom Collections: scope decisions and open items

*Performed by: Mai Văn Hiển | Reviewer: Nguyễn Thành Dự | Written as notes to paste into `sprint-05-report.md` (that file lives on the SCRUM-91 branch and is not edited here)*

- **Date**: 05/12/2026 (due 08/12/2026 23:59)
- **Branch**: `feature/SCRUM-99-bookmark-collection`, from `main @ da8ed04`
- **Spec Kit**: `specs/080-bookmark-collection/` (spec, plan, research, data-model, `contracts/openapi.yaml`, quickstart, tasks), synced to `src/specs/080-bookmark-collection/`
- **Test evidence**: [`docs/test/080-bookmark-smoke.md`](../../../test/080-bookmark-smoke.md)

## 1. What is done

| Area | Result |
|---|---|
| Database | `V502__collections.sql` (`collections`, `collection_recipes`); clean install and upgrade from V501 tested (`CollectionsMigrationIT`, 3/3) |
| Backend | `com.wikicook.collection`: Controller → Service → Repository on explicit SQL; owner-only (other users and administrators get the same 404); default list "Đã lưu"; idempotent save, add and remove; unsave returns a snapshot and `POST /saved-recipes/{id}/restore` is Undo; one atomic `PUT /saved-recipes/{id}/collections`; limits 1000 / 50 / 500; unavailable items; RFC 7807 problems with a `code` |
| Port | `CollectionRecipePortAdapter` implements the existing `mealplan.port.CollectionRecipePort` (030). `DefaultPortsConfig` backs off, nothing is duplicated (`SavedRecipeIT.portIsImplemented`) |
| Frontend | `features/collections`: save button on cards (search results, home) and on the recipe page, collection dialog, "Bộ sưu tập" and detail pages, loading / empty / error / offline states, Vitest with an in-memory MSW fake API |
| Compose smoke | sign in → save → open Đã lưu → restart `app` → read again; 8 rows Pass, screenshots committed |
| Cross-check with PR #123 | table in `research.md` §2; `080` does not touch moderation tables. The one risk is TA-6 (below) |

## 2. Scope decisions

1. **Default list name is "Đã lưu"** (the spec), while `full-schema.md` and the assignment text say "Yêu thích" in places. The constant is one line (`CollectionService.DEFAULT_NAME`). → TA-1.
2. **Schema delta** against `full-schema.md` §4.2: `name VARCHAR(50)`, a unique index on `lower(btrim(name))` per user, and `recipe_name` on `collection_recipes` so an unavailable item still shows the name it was saved with. `full-schema.md` was updated in the same branch. → TA-2.
3. **Every collection item is also in Đã lưu** (invariant SC-008), enforced in the service under a per-user lock on the default row (`FOR UPDATE`), and checked by a random-operation test.
4. **Availability** means `recipes.status = 'PUBLISHED'`. Anything else is shown as "Không còn khả dụng", with no link.
5. **Detail-page mount point**: the recipe detail page is `RecipeReviewsPage` today. `RecipeSaveControl` is mounted there as a stop-gap, in one place, so it moves with one line when the real detail page lands. → TA-4.
6. **Port**: the adapter returns the recipe ids of the default list. The "From my collections" picker per collection (FR-026) needs the port to take a collection id; not done. → TA-3.
7. **Backend repositories use JDBC**, not JPA, like the neighbouring modules; `plan.md` and `research.md` R7 say so.

## 3. Not done or not proven (stated as a gap, not as a decision)

| ID | Item | Spec | State |
|---|---|---|---|
| E1 | "Bỏ tất cả món không còn khả dụng" confirmation does not state **how many collections** are affected | FR-021 | Not met. The API does not return the number |
| E2 | Undo after "Bỏ khỏi bộ sưu tập" re-adds the item with a new time and position | FR-008, US4-5 | Not met. Undo of **unsave** is exact (snapshot) |
| E3 | `ReadQueryCountIT` (≤ 4 SQL per page) and any timing for NFR-001 | NFR-001 | Not written, no measurement |
| E4 | Tests for suspended account, session expiry during a save, collection deleted on another device; the detail page shows "not found" and does not go back to the list by itself | FR-001, edge cases | Not written |
| E5 | Tool-based accessibility check | NFR-006 | Not done; only roles, names, `aria-pressed`, Escape are asserted |
| E6 | Full `mvn clean verify` after the last test fix | — | Done: first run had 1 failure (old assertion on V501), fixed in `7936a72`; rerun at `6f60ab3` 692 tests, 0 failures |
| E7 | `tasks.md` tasks T020 and T037 are only partly done and stay unticked | — | See `tasks.md` |

## 4. Questions for the TA (research §3)

| ID | Question | Why it matters |
|---|---|---|
| TA-1 | Default list name: "Yêu thích" or "Đã lưu"? | Text on every screen and in tests |
| TA-2 | Accept the schema delta in §2.2 above? | Changes `full-schema.md` §4.2 |
| TA-3 | Extend `CollectionRecipePort` with a collection id for FR-026? | The 030 picker cannot choose one collection otherwise |
| TA-4 | Which page owns the recipe detail (mount point of the save control)? | Moves one line; blocks nothing |
| TA-5 | If time runs out, which of these may be cut: Undo of removal, bulk removal of unavailable items, guest completion after sign-in, collection previews, offline state? | We have not cut any; this is a question, not a decision |
| TA-6 | Does moderation (`100`) ever hard-delete a published recipe? | `collection_recipes.recipe_id` cascades on delete, which would silently drop saves |
| TA-7 | What should a suspended account see on save? | Handled by `010` (403); no screen text agreed |

## 5. Points for the reviewer

- `CollectionService.lockDefault` and `SavedRecipeService.setCollections` (lock order, atomicity).
- `V502__collections.sql` constraints against data-model.md.
- That `WikiCookApplicationIT` now expects `502` as the last migration. Any later migration (e.g. V503 from another branch) changes this line again.
- SCRUM-100 notes said `011` SC-006 / SC-008 were blocked on `080`; they are covered by `SavedRecipeIT.accountDeletion` and the invariant tests, but the `011` tests were not changed here.
