# SCRUM-105 — UC-020-01 Search Recipes by Keyword and Integrated 090 Nutrition Verification
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) for 020 and Nguyễn Thành Dự (ThanhDu14) for 090, both pending | Edited by: Mai Văn Hiển (MaiHien3507)*

Date: 09/12/2026, branch `test/SCRUM-105-search-nutrition`, base `main @ 4fc9622`. The 020 cases were executed on a Compose stack built from that commit (§5.1). The 090 cases are **not executed** (§1). Results are by the author only; Duy's review is pending, and nothing here claims RC acceptance. Jira: [SCRUM-105](https://wikicook.atlassian.net/browse/SCRUM-105), due 11/12/2026.

## 1. Scope, Build Gate and Findings Before Execution
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

| Item | Finding (checked in the repository on 09/12/2026) | Consequence |
| --- | --- | --- |
| 020 on `main` | `com.wikicook.search`, `V204__recipe_search_vector.sql` (`f_recipe_search_vector`) and the frontend `features/search` are on `main`. The 020 quickstart (§2–§5) is the execution source. | Part A can run on `main @ 4fc9622` once the stack starts. |
| Publication handoff | `RecipeModerationService` publishes `RecipePublishedEvent` (PR #123 is on `main`). | `TC-UC-020-01-11` can run on `main`. |
| 090 on `main` | Only `V303__recipe_nutrition.sql`, a nutrition slot page in the admin UI and the planner `DayNutritionBadge` exist. **There is no `com.wikicook.nutrition` package on `main`.** | 090 cases cannot run on `main`. |
| 090 implementation | The implementation is on `origin/feature/SCRUM-97-nutrition-analysis` (78 nutrition files; not merged into `main`). | 090 cases run only on an integrated build that contains it. Until then record `Not Run — prerequisite missing`. Do not mark `Pass` from unit tests. |
| Docker | Docker Desktop was started on 09/12/2026 and the root `docker-compose.yml` was built from `main @ 4fc9622` as project `wikicook-s105` (fresh volumes). | 020 executed. See §5.3. |
| AI fault injection | `WIKICOOK_AI_MODE` supports `live`, `mock` and `offline`. Mock alone may not produce malformed JSON, negative values, 3,500 kcal or the 30 s / 70 s delays. | Cases 090-05 to 090-10 need a deliberate stub (design evidence: `FakeLlmClient` and the 090 tests). Otherwise record `Blocked` with owner and reason. Do not edit production thresholds. |
| Test ID convention | The repository uses `TC-UC-<NNN>-<NN>-<NN>` (see `test-cases.md` §4–§5). | This draft uses `TC-UC-020-01-NN` and `TC-090-NN`. |

## 2. Environment and Data
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

Record for every run: date (ICT), tag/SHA (`git rev-parse --short HEAD`), backend and frontend build, migration inventory, browser, AI mode, fixture alias and Compose project name. Use a separate Compose project and volumes. No live key and no real personal data go into fixtures or evidence. Use addresses under `@pa5-fixture.invalid`.

- **020:** at least five `PUBLISHED` recipes, including a Vietnamese title with diacritics (for example "Phở bò"), a recipe whose ingredient list contains a keyword absent from its title, a vegetarian recipe, a meat recipe and one peanut recipe. Run the V204 sanity query from the 020 quickstart §2; expected `missing = 0`.
- **090:** seed recipes A–E and the accounts from the [090 quickstart](../../specs/090-nutrition-analysis/quickstart.md) §1. Fixture SQL for this task is not written yet. When written it must refuse non-disposable databases and roll back by default, like [scrum-103-catalog.sql](fixtures/scrum-103-catalog.sql).
- **Reuse:** [scrum-103-catalog.sql](fixtures/scrum-103-catalog.sql) can supply a 13-recipe catalogue, but it needs a disposable acknowledgement and does not seed nutrition data.

## 3. UC-020-01 Manual Cases (Part A)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Mai Văn Hiển (MaiHien3507)*

Source: [020 spec](../../specs/020-recipe-search-filter/spec.md) US1–US4 and [quickstart](../../specs/020-recipe-search-filter/quickstart.md) §4–§5. API base `/api/v1/recipes/search`.

| Test ID | Preconditions and inputs | Steps | Expected result | Traceability |
| --- | --- | --- | --- | --- |
| TC-UC-020-01-01 | 020 fixture, guest | Search `q=pho bo`. | "Phở bò" is in `items`; `sort = RELEVANCE`; total count shown. | US1; quickstart §4 #1 |
| TC-UC-020-01-02 | Same data | Search `q=PHỞ BÒ`, then `q=pho bo`. | Same recipe ids in both; case and diacritics ignored. | US1; §4 #2 |
| TC-UC-020-01-03 | Recipe whose ingredient contains the keyword but the title does not | Search that ingredient word. | The recipe is returned. | US1 |
| TC-UC-020-01-04 | Recipes matching all, some and one of three words | Search `q=canh chua ca`. | Recipes matching all three words come before those matching some. | §4 #3 |
| TC-UC-020-01-05 | Any data | Search a term with no match, for example `q=zzzxqj`. | 200, empty `items`, an empty-state message and no error. | US1 edge case |
| TC-UC-020-01-06 | Any data | Search `q=` (empty), then a 300-character string. | Empty keyword behaves as browse or is rejected as the spec says; the long string is handled without a 500. Record the actual rule against the spec. | spec edge cases |
| TC-UC-020-01-07 | Any data | Search `q=%*<script>` through UI and API. | 200; keyword echoed as plain text; no script runs; no SQL error. | §4 #6 |
| TC-UC-020-01-08 | More published recipes than one page | Page through results and change the sort. | `page` is clamped to the last page for `page=999`; order matches the sort; the URL keeps state. | US4; §4 #5 |
| TC-UC-020-01-09 | Any data | Combine `cuisine=viet-nam`, `difficulty=EASY`, `time=LE30`, then remove one chip and use "Xóa tất cả". | Every item matches all filters; other chips stay when one is removed; "Xóa tất cả" keeps the keyword. | US2; §4 #4, §5 #3 |
| TC-UC-020-01-10 | Any result list | Open a result card. | The recipe detail page opens for that recipe; back returns to the same search. | US1 |
| TC-UC-020-01-11 | Integrated build with moderation (PR #123) and a pending recipe whose title is unique | Approve it as an admin or moderator, then search its title as a guest. | The recipe appears without a manual reindex; before approval it did not. | `RecipePublishedEvent`; V204 |
| TC-UC-020-01-12 | Member with a peanut-allergy profile (`X-Dev-User-Id` stub or a real profile) and a peanut recipe | Search as that Member, then use "Hiện cho lần tìm này". As guest, search the same term. | Peanut recipes are hidden with `dietary.hiddenCount > 0` and a notice; showing them adds `conflicts[]`; guest sees nothing hidden. | US3; §4 #7–#8 |

### 3.1. Vegetarian filter regression (separate from the 12 cases)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

The options endpoint lists `VEGETARIAN`, `VEGAN` and `PESCATARIAN`. Per spec FR-022 a vegetarian profile alone **must not** hide recipes; only the explicit diet filter does. The quickstart has no vegetarian check, so these cases are new.

| Test ID | Preconditions and inputs | Steps | Expected result |
| --- | --- | --- | --- |
| TC-UC-020-01-V1 | Vegetarian and meat recipes published | Use the home quick filter "Vegetarian" (or the diet filter) with no keyword. | Only recipes whose ingredient kinds fit the vegetarian rule (`DietRuleSql`, no MEAT or SEAFOOD) are returned; chip visible. |
| TC-UC-020-01-V2 | Same data | Combine the vegetarian filter with `q=` for a meat dish. | The meat dish is absent; result count and URL are consistent. |
| TC-UC-020-01-V3 | Member with a vegetarian diet in the profile, no allergens | Search without the diet filter. | No recipe is hidden by the profile diet (FR-022); the dietary notice does not appear. |

### 3.2. Accessibility and offline (T043)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

| Test ID | Steps | Expected result |
| --- | --- | --- |
| TC-UC-020-01-A1 | Keyboard only: tab to the search box, type, submit, tab through filters, results and pagination. | Visible focus at each step, logical order, every control reachable and operable. |
| TC-UC-020-01-A2 | Open the filter sheet at < 768 px and close without applying. | Focus moves into the sheet and returns on close; results unchanged. |
| TC-UC-020-01-A3 | Inspect the search input, filter controls and result count with a screen reader or the accessibility tree. | Controls have accessible names; the result count and the dietary notice are announced. |
| TC-UC-020-01-A4 | Stop the backend, search, then start it and use "Thử lại". | The error state SR-07 appears; retry restores the same search. |

## 4. Integrated 090 Verification (V303)
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Thành Dự (ThanhDu14), pending | Edited by: Mai Văn Hiển (MaiHien3507)*

Source: [090 spec](../../specs/090-nutrition-analysis/spec.md) US1–US4 and [quickstart](../../specs/090-nutrition-analysis/quickstart.md) §4–§5. **Status: Not Run.** **Prerequisite:** an integrated build containing the 090 implementation (see §1). Publication must stay independent of AI failures.

| Test ID | Group | Preconditions and inputs | Steps | Expected result | Quickstart / spec |
| --- | --- | --- | --- | --- | --- |
| TC-090-01 | Valid result | Recipe A "Phở bò", 4 servings, `mock` mode | Approve A; read its page at once, then after the worker finishes, as a guest. | Publish returns at once with "Đang tính…"; afterwards four integer values per serving, "4 khẩu phần" and the disclaimer. | N1–N2; US1, US2 |
| TC-090-02 | Valid result | Recipe A already calculated | Open A ten times, search, open a planner week containing A; compare `ai_requests`. | No new `ai_requests` row. | N3; SC-005 |
| TC-090-03 | Valid result | Recipe B with "Muối – vừa ăn" and optional "Ngò" | Approve B. | `low_confidence`; salt is marked low confidence; the optional herb is not counted. | N4; FR-012/013 |
| TC-090-04 | Valid result | Recipe E with `servings` NULL, recipe D with only "vừa ăn" ingredients | Approve D and E. | No AI call; D shows "Chưa có số liệu dinh dưỡng" (`NOTHING_TO_ESTIMATE`); E is `FAILED` / `NO_SERVINGS`. | N5–N6 |
| TC-090-05 | Invalid or implausible | Stub returns, one per run: broken JSON, missing fat, negative value, 3,500 kcal, macros off by 25% | Approve a recipe for each. | Each run is `FAILED` with the matching reason; the page shows "Chưa có số liệu"; no automatic retry; publication succeeded. | N7; US3, SC-003 |
| TC-090-06 | Failure and fallback | `WIKICOOK_AI_MODE=offline` | Approve a recipe and time the publish; then search and open the planner. | Publish time is as in `mock`; `FAILED` / `AI_ERROR`; search and planner keep working. | N16; US2, NFR-002 |
| TC-090-07 | Failure and fallback | Stub sleeps 70 s | Approve a recipe and wait. | After 60 s: `FAILED` / `TIMEOUT`; the recipe stays published. | N17 |
| TC-090-08 | Quota | `daily-cap.total=1`, import or approve three recipes | Approve three recipes. | One gets values; two are `FAILED` / `USAGE_CAP`; all three are published. | N18; FR-020 |
| TC-090-09 | Restart | Backend stopped while a recipe is `CALCULATING` | Restart the backend. | That row becomes `FAILED` / `INTERRUPTED` without an AI call. | N19 |
| TC-090-10 | AI labels | Recipe C (peanut, milk); stub returns "Dairy-Free", "Nut-Free", "Keto" | Approve C and open it. | The saved labels contain none of the three; the allergen area shows "Đậu phộng, Sữa" separately from the AI labels. | N8; US3, US4, SC-004 |
| TC-090-11 | Allergen match | Member `allergy@wikicook.test` (peanut) | Open recipe C signed in. | "Đậu phộng" is highlighted with an icon and text, not colour alone. | N9; US4-4 |
| TC-090-12 | Allergen match | Recipe without allergens; moderator adds an allergen to an ingredient of A | Open the recipe; add the allergen; reopen A. | The empty recipe shows the "no allergen recorded" text; A's allergen area updates at once with no `ai_requests` row. | N10–N11; US4 |
| TC-090-13 | Safety | Stub returns the label `<img src=x onerror=alert(1)>` | Approve and open the recipe. | The label is dropped; no HTML is rendered. | quickstart §5; NFR-005 |
| TC-090-14 | Safety | Production frontend build, DevTools | Check Network for provider domains; run the `grep` for the API key pattern in `dist`; inspect the server log. | No browser request to the AI provider; no key in `dist` or logs. | quickstart §5; FR-003, NFR-003 |

The remaining quickstart scenarios (N12–N15, N20–N29: revisions, archive, admin recalculate/hide, calorie filter, planner totals, 360 px, offline) are outside the SCRUM-105 minimum. Run them if time allows and add rows to §5.2.

## 5. Execution Log
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

Fill one row per execution per build. Use `Pass` or `Fail` only for completed runs, `Blocked` with owner and reason, otherwise `Not Run`. Every `Fail` needs a Jira `Bug` key (`SCRUM-…`) and a `BUG-<NNN>` report; do not invent keys. Write `TBC` until the issue exists.

### 5.1. UC-020-01

| Test case ID | Date | Build SHA | Environment / fixture | Status | Actual result | Evidence | Jira Bug key | Retest of |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| TC-UC-020-01-01 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | HTTP 200; `q=pho bo` returns only "Phở bò S105" (id 36); `sort=RELEVANCE`; `totalItems=1`. | API run `kw` | none | |
| TC-UC-020-01-02 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `PHỞ BÒ`, `phở bò` and `pho bo` return the same id 36. | API run `kw` | none | |
| TC-UC-020-01-03 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `q=sả` and `q=sa` both return "Gà rang gừng S105" (id 39), whose title lacks the word; the match comes from the ingredient. | API run `kw` | none | |
| TC-UC-020-01-04 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `q=canh chua ca`: 3 hits; "Canh chua cá" (all three words) first. "Đậu hũ sốt cà chua" ranks above "Canh chua tôm" because `cà` folds to `ca`. Consistent with the accent-insensitive rule; see note N5. | API run `kw` | none | |
| TC-UC-020-01-05 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `q=zzzxqj`: HTTP 200, `totalItems=0`, empty `items`. The empty-state text was not read in the UI. | API run `kw` | none | |
| TC-UC-020-01-06 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | API only. Blank and absent `q`: 200, browse all (33), `sort=NEWEST` (FR-006). 300-character `q`: 200, keyword cut to 100 characters, `keywordTruncated=true`. The UI notice about truncation was not checked. | API run `kw` | none | |
| TC-UC-020-01-07 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `%*<script>` and `'; DROP TABLE recipes;--`: 200, echoed as plain text, no SQL error, table intact. In the browser, `<img src=x onerror=alert(1)>%*` injected no `img` and raised no dialog. | API run `kw`; browser run `ui020d` | none | |
| TC-UC-020-01-08 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | 25 matches: 2 pages (20 + 5). `page=999` is clamped to page 2/2. `NEWEST` puts the most recently published first; `QUICKEST` and `TOP_RATED` return 200 with the requested sort; unknown sort value falls back to `RELEVANCE`. In the UI, Enter on "Trang sau" goes to `page=2`. The order of `TOP_RATED` was not checked against ratings (all 0). | API run `page`; browser run `tabs` | none | |
| TC-UC-020-01-09 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `cuisine=viet-nam&difficulty=EASY&time=LE30`: 31 items, none MEDIUM or over 30 min (id 36 and 39 excluded). Unknown cuisine with `page=999`: 200, `appliedFilters.cuisines=[]`, `page=2/2`. UI: removing the first chip keeps `q` and the other chip; "Xóa tất cả" keeps `q=canh chua`. Home quick filter "Dưới 30 phút" goes to `/search?time=LE30`. | API run `filter`; browser run `ui` | none | |
| TC-UC-020-01-10 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Blocked | Partly verified. The card link opens `/recipes/36` and Back returns to `/search?q=pho%20bo` with the keyword kept. But on `main` that route is the reviews page (title, "Bắt đầu nấu", "Chưa có đánh giá nào"): there is no ingredient list or steps. Full recipe detail (060) is not integrated, so the expected result cannot be met yet. Not logged as a Bug; see N1. | browser run `probe` (`detail.png`) | none | |
| TC-UC-020-01-11 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | Recipe 45 (PENDING): `q=xeo` returned 0. Admin `POST /admin/moderation/recipes/45/approve` with `expectedVersion=0` returned 200 `PUBLISHED`. `q=xeo` then returned id 45 and `q=BÁNH XÈO` returned it first; `search_vector` is set. No manual reindex. | API run `moderate` | none | |
| TC-UC-020-01-12 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | Member with PEANUT allergen (real profile, JWT; no dev stub): `q=dau phong` hides "Gỏi đậu phộng" (`hiddenCount=1`, `applied=true`); `showHidden=true` returns it with `conflicts=[{ALLERGEN, Đậu phộng}]`; guest sees both and `profileAvailable=false`. The "Đã ẩn N món" notice was not observed in the UI. See N4. | API run `profile` | none | |
| TC-UC-020-01-V1 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `diet=VEGETARIAN`: 29 of 33 (excludes beef, fish and shrimp soups, chicken; keeps egg). `VEGAN`: 28 (also excludes egg). UI quick filter "Món chay" goes to `/search?diet=VEGETARIAN` and shows none of the meat or seafood titles. | API run `filter`; browser run `ui020d` | none | |
| TC-UC-020-01-V2 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | `diet=VEGETARIAN` with `q=pho bo` and with `q=ga rang`: 0 results each. | API run `filter` | none | |
| TC-UC-020-01-V3 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | Member profile `VEGETARIAN`, no allergens: `q=ga rang` still returns "Gà rang gừng"; browse total 33; `applied=false`, `hiddenCount=0` (FR-022). | API run `profile` | none | |
| TC-UC-020-01-A1 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | Tab order is logical: header links, search box, "Bộ lọc", filter buttons, sort select, 20 result links, pagination ("1", "2", "Trang sau"), then back to the header. A result link has a visible focus ring on its card (`:focus-within`, 2 px outline; `focus-card.png`). The first script flagged the links as having no indicator; that was my check looking at the link only, not a defect. Enter on "Trang sau" works. | browser runs `a11y`, `tabs`, `focus` | none | |
| TC-UC-020-01-A2 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | At 600 px the filter sheet opens from "Bộ lọc" (`role=dialog`, name "Bộ lọc"), focus moves inside, Esc closes it, URL unchanged, focus returns to "Bộ lọc". "Đóng bộ lọc" backdrop control exists. | browser run `a11y` | none | |
| TC-UC-020-01-A3 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | DOM and accessibility-name inspection only; no screen reader was run. Search box name "Tìm kiếm"; 0 buttons, inputs, selects or links without a name; a live region announces "3 công thức cho “canh chua”". | browser run `a11y` | none | |
| TC-UC-020-01-A4 | 09/12/2026 | `4fc9622` | Compose `wikicook-s105`, fixture `scrum-105-search-catalog.sql`, AI `mock` | Pass | With `app` stopped, the page shows "Không tải được kết quả — Từ khóa và bộ lọc vẫn được giữ nguyên" with "Thử lại". After the app was healthy again, "Thử lại" restored the same search (3 results). The error state appeared only after about 39 s; see N2. | browser run `retry` (`sr07.png`) | none | |

Evidence is the output of local scripts (HTTP calls and a headless Chromium) run against the stack in §5.3. Scripts are not committed; screenshots were kept locally. No `Fail`, so no Bug key.

### 5.2. 090

| Test case ID | Date | Build SHA | Environment / fixture / AI mode | Status | Actual result | Evidence | Jira Bug key | Retest of |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| TC-090-01 | | | | Not Run — build gate | | | | |
| TC-090-02 | | | | Not Run — build gate | | | | |
| TC-090-03 | | | | Not Run — build gate | | | | |
| TC-090-04 | | | | Not Run — build gate | | | | |
| TC-090-05 | | | | Not Run — build gate, fault stub | | | | |
| TC-090-06 | | | | Not Run — build gate | | | | |
| TC-090-07 | | | | Not Run — build gate, fault stub | | | | |
| TC-090-08 | | | | Not Run — build gate | | | | |
| TC-090-09 | | | | Not Run — build gate | | | | |
| TC-090-10 | | | | Not Run — build gate, fault stub | | | | |
| TC-090-11 | | | | Not Run — build gate | | | | |
| TC-090-12 | | | | Not Run — build gate | | | | |
| TC-090-13 | | | | Not Run — build gate, fault stub | | | | |
| TC-090-14 | | | | Not Run — build gate | | | | |

### 5.3. Environment of the run and notes
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

- **Stack:** root `docker-compose.yml`, project `wikicook-s105`, built from `main @ 4fc9622`: `pgvector/pgvector:pg16`, Spring app, nginx web on port 3000, Mailpit. `WIKICOOK_AI_MODE=mock`, dev stubs off. Docker 29.9.3 on Windows 11; headless Chromium via `@playwright/test` 1.64; locale `vi-VN`.
- **Data:** [scrum-105-search-catalog.sql](fixtures/scrum-105-search-catalog.sql): 33 PUBLISHED recipes (8 named dishes, 25 "Cơm trộn" fillers), one DRAFT and one PENDING (id 45, approved in case 11). Member `s105-member@pa5-fixture.invalid` was registered through the API; its e-mail was marked verified by an SQL `UPDATE` instead of the Mailpit link, which does not affect search.
- **N1.** On `main` the card links to `/recipes/:id`, which is the reviews page. The recipe detail page (060, PR #119 extraction) is not integrated. Case `-10` stays Blocked until it is.
- **N2.** With the backend down, the SR-07 error state took about 39 s to appear. Request timeout or retry behaviour is not specified in the 020 quickstart; Duy should say whether that is acceptable.
- **N3.** `POST /auth/refresh` returns 401 for a guest on every page load. This is the silent session check and not a search defect.
- **N4.** 020 quickstart §4 check 7 and §5 step 6 describe a dev-stub profile with the `X-Dev-User-Id` header. `AuthSearchViewer` now reads only the JWT, so with a real build use a signed-in Member with a real dietary profile (done here). The quickstart text is out of date.
- **N5.** Keyword matching is OR over words with accent folding: `canh chua ca` also matches "cà chua". Case `-04` records this as the observed ranking.
- **N6.** The first fixture run created a second peanut allergen (`S105_PEANUT`) next to the seeded `PEANUT`. It was corrected before case `-12` (fixture now uses `PEANUT`); the disposable database was patched the same way.
- **Automated checks:** `npx vitest run src/features/search`: 11 files, 75 tests passed. The backend search tests (`mvn verify`, quickstart §3) were **not** run in this session.
- **Cleanup:** the Compose project `wikicook-s105` is still running with its volumes. Destroy it with `docker compose -p wikicook-s105 down -v` after review.

## 6. Summary per Feature
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

| Feature | Cases | Pass | Fail | Blocked | Not Run |
| --- | --- | --- | --- | --- | --- |
| 020 keyword search (main) | 12 | 11 | 0 | 1 | 0 |
| 020 vegetarian regression | 3 | 3 | 0 | 0 | 0 |
| 020 accessibility and offline | 4 | 4 | 0 | 0 | 0 |
| 090 nutrition (integrated) | 14 | 0 | 0 | 0 | 14 |

Counts come from §5. Bugs raised: none. Fixed defects and retests: none. The one Blocked case (`-10`) waits for the 060 recipe detail page.

## 7. Open 020 Tasks and Evidence Needed
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

| Task | Needs | Status |
| --- | --- | --- |
| T040 | 020 quickstart §5 UI walkthrough on the real API | Walkthrough steps 1–5 and 7 observed in the browser on Compose (cases 08, 09, A2, A4). Step 6 (hidden-dishes notice) was checked through the API only. Awaiting Duy's review before the box is ticked. |
| T041 | `import.sql` refresh line for the search vector | Open; separate PR, not part of this test document. |
| T043 | Accessibility pass | Keyboard, focus, sheet and accessible-name checks done (A1–A3). No screen reader and no contrast tool were used, so the pass is partial. |
| T044 | Quickstart on a clean database | §2 done on a fresh volume: 25 Flyway migrations applied, `missing = 0` of 34 published recipes (after approving recipe 45). Awaiting Duy's review. |

`tasks.md` of 020 and 090 are **not** changed by this draft; Duy decides after review. Checked items keep their historical implementation meaning.

## 8. Existing PA3/PA4 Test Mapping
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: pending | Edited by: Mai Văn Hiển (MaiHien3507)*

Existing 020 automated tests (backend: `KeywordTest`, `SearchCriteriaParserTest`, `RecipeSearchServiceTest`, `DevHeaderSearchViewerTest`, `RecipeSearchQueryRepositoryIT`, `RecipeSearchControllerIT`, `RecipeSearchVectorMigrationIT`, `RecipeSearchIndexFacadeIT`; frontend: `features/search` Vitest suites). Fill the "Kept / Refined / Extended" decision after reading each test. Not decided yet.

| Existing test | What it checks | Decision | Related case |
| --- | --- | --- | --- |
| `KeywordTest`, `SearchCriteriaParserTest` | Keyword normalisation and parameter parsing | TBC | 02, 05–08 |
| `RecipeSearchControllerIT`, `RecipeSearchQueryRepositoryIT` | API and query results on a database | TBC | 01–04, 09 |
| `RecipeSearchVectorMigrationIT`, `RecipeSearchIndexFacadeIT` | V204 back-fill and index update | TBC | 11 |
| `RecipeSearchServiceTest`, `DevHeaderSearchViewerTest` | Dietary hiding, viewer resolution | TBC | 12, V3 |
| `features/search` Vitest suites | Chips, filter panel and sheet, pagination, sort, dietary notice | TBC | 09, A1–A4 |

The 090 automated tests live on `origin/feature/SCRUM-97-nutrition-analysis` and are mapped after that branch is integrated.
