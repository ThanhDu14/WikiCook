# 080 Bookmarks & Collections — Test Evidence (SCRUM-99)

*Performed by: Mai Văn Hiển | Reviewer: Nguyễn Thành Dự | For: Trần Nguyễn Công Chung's 080 smoke checklist*

- **Date**: 05/12/2026
- **Branch / commit**: `feature/SCRUM-99-bookmark-collection` @ `929d0c2` (smoke); `7936a72` adds one test fix only (no app code)
- **Environment (smoke)**: Docker Compose from the repo root (`web` Nginx :3000, `app` Spring Boot :8080, `db` PostgreSQL 16, `mailpit`), local media volume, Windows 11, Chromium via Playwright for the browser rows, PowerShell + `Invoke-WebRequest` for the API rows
- **Environment (automated)**: JDK 21, Maven 3.9.11, Testcontainers PostgreSQL 16; Node + Vitest, MSW fake API
- **Test account**: `smoke080@example.com` (registered on the stack by the script), second account `admin@wikicook.test` for the privacy row
- **Restart step**: `docker compose restart app` between phase "before" and phase "after"

## 1. Smoke checklist (Compose, real backend)

| ID | Case | Date | SHA | Environment | Result | Actual result |
|---|---|---|---|---|---|---|
| 080-S1 | Signed-in member saves a recipe with one tap; status comes from the server | 05/12/2026 | `929d0c2` | Compose, API + browser | **Pass** | `PUT /saved-recipes/1` returned `saved=true`; recipe page shows "Đã lưu", `aria-pressed=true` |
| 080-S2 | Open "Đã lưu" and see the saved recipes as cards | 05/12/2026 | `929d0c2` | Compose, browser | **Pass** | `/saved` lists "Đã lưu" first, then "Món Tết"; `/saved/{id}` shows 3 cards (screenshots 03, 04) |
| 080-S3 | Put a recipe in a collection (tick, and create inline in the dialog) | 05/12/2026 | `929d0c2` | Compose, API + browser | **Pass** | Dialog created "Món Tết", Xong → "Đã thêm vào 1 bộ sưu tập", line "Đã lưu · trong 1 bộ sưu tập" (screenshots 01, 02) |
| 080-S4 | Rename a collection; a duplicate name (different case) is refused | 05/12/2026 | `929d0c2` | Compose, API | **Pass** | Rename → "Món chay cuối tuần"; creating "MÓN CHAY CUỐI TUẦN" → `409 COLLECTION_NAME_DUPLICATE` |
| 080-S5 | **Restart the app container, read again** | 05/12/2026 | `929d0c2` | Compose, API | **Pass** | After restart: lists "Đã lưu:3, Tạm:1, Món chay cuối tuần:1"; Đã lưu items "Gỏi cuốn tôm thịt, Bún chả Hà Nội, Canh chua cá lóc"; status of recipes 1–3 all saved |
| 080-S6 | Delete a collection; its recipes stay saved | 05/12/2026 | `929d0c2` | Compose, API | **Pass** | `DELETE /collections/{id}` ok; recipe 3 still saved |
| 080-S7 | Guest taps save → sign-in → back with the recipe saved, no second tap | 05/12/2026 | `929d0c2` | Compose, browser | **Pass** | Redirect `/login?redirect=/recipes/2?saveRecipe=2`; after sign-in back on `/recipes/2`, `aria-pressed=true`, parameter removed |
| 080-S8 | Another account (administrator) cannot read my list | 05/12/2026 | `929d0c2` | Compose, API | **Pass** | `404 COLLECTION_NOT_FOUND` |

Screenshots: `docs/assets/screenshots/080-compose-smoke/` (`01-recipe-saved`, `02-dialog`, `03-collections`, `04-saved-list`).

### Failures seen during the run (not product bugs)

The first run of the script reported three FAIL rows. They were traced to the test script (UTF-8 encoding of the request and of the error body), not to the application; the S3a cause is inferred from the same defect because its first output was not kept:

| Row | First result | Cause | Fix and rerun |
|---|---|---|---|
| S3a create collection | Fail | Script sent the request body in the console code page, not UTF-8 | Body sent as UTF-8 bytes; Pass |
| S4a rename | Fail | Same cause, the name came back as mojibake (`MÃ³n chay…`) | Same fix; Pass |
| S4b duplicate | Fail (409 without `code`) | Script could not read the error body (same encoding) | Same fix; Pass (`409 COLLECTION_NAME_DUPLICATE`) |

No `BUG-nnn` was opened. If the reviewer considers the encoding of a Vietnamese name sent with the wrong charset a product issue, it should be filed from this row.

## 2. Automated tests

| ID | Suite | Date | SHA | Result | Actual result |
|---|---|---|---|---|---|
| 080-A1 | `CollectionsMigrationIT` (clean install V001…V502 and upgrade from V501) | 05/12/2026 | `929d0c2` | **Pass** | 3/3 |
| 080-A2 | `SavedRecipeIT` (save/undo, atomic set, limits, privacy, account deletion, port, random invariant) | 05/12/2026 | `929d0c2` | **Pass** | 16/16 |
| 080-A3 | `CollectionApiIT` (HTTP, error codes, guest 401) | 05/12/2026 | `929d0c2` | **Pass** | 4/4 |
| 080-A4 | `SavedRecipeServiceTest` (Mockito) | 05/12/2026 | `929d0c2` | **Pass** | 6/6 |
| 080-A5 | Full backend `mvn clean verify` | 05/12/2026 | `929d0c2`, then `6f60ab3` | **Fail → fixed → Pass** | 692 integration tests, 1 failure: `WikiCookApplicationIT.appliesAllMigrations` expected last version `501`, found `502` (an old assertion that V502 correctly invalidates). Fixed in `7936a72`. Full `mvn clean verify` re-run at `6f60ab3`: 692 integration tests, 0 failures, BUILD SUCCESS |
| 080-A6 | Frontend Vitest, whole project | 05/12/2026 | `7936a72` | **Pass** | 123 files, 952 tests (includes `features/collections` and the updated `App.test`) |
| 080-A7 | `tsc --noEmit` | 05/12/2026 | `7936a72` | **Pass** | no errors |
| 080-A8 | ESLint `src` | 05/12/2026 | `7936a72` | **4 warnings, 0 errors** | 2 warnings are in `collections/__tests__/helpers.tsx` (react-refresh export rule, mine); 2 are in the existing `CookingRuntimeProvider` files |

## 3. Not measured

- NFR-001 timings (100 ms toggle, 1 s page, 2 s collections) and `ReadQueryCountIT` (≤ 4 SQL per page): not written, no measurement exists.
- Accessibility: only roles, names, `aria-pressed` and Escape-to-close are asserted in Vitest. No axe or screen-reader pass.
- Suspended account, session expiry during a save, collection deleted on another device: no test.
