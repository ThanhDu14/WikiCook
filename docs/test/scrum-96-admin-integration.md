# SCRUM-96: Admin UI and Recipe Contribution Integration Report

## DOCUMENT METADATA & RESPONSIBILITY MATRIX

| Section | Title | Performed by (Author) | Reviewed by | Edited by |
| :---: | :--- | :---: | :---: | :---: |
| **Section 1** | Build under test and environment | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Lê Quốc Hưng (LqHung06), pending** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** |
| **Section 2** | API and RBAC checklist | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Lê Quốc Hưng (LqHung06), pending** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** |
| **Section 3** | Admin UI checklist | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Lê Quốc Hưng (LqHung06), pending** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** |
| **Section 4** | Integration issues | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Lê Quốc Hưng (LqHung06), pending** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** |
| **Section 5** | Search, detail, bookmark and nutrition decisions | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** | **Lê Quốc Hưng (LqHung06), pending** | **Nguyễn Đức Duy (DucDuyNguyen15-IT)** |

Jira: [SCRUM-96](https://wikicook.atlassian.net/browse/SCRUM-96). It covers the admin frontend of PR #123 (spec 100) checked against the real API, with the recipes submitted through 060 (PR #129).

---

## 1. Build under test and environment
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Re-run on main (08/12/2026, this revision).** #123 and #129 are both merged, so the strengthened smoke ran against `origin/main` directly.

| Part | Ref | SHA |
| --- | --- | --- |
| **Build under test** | `origin/main` (contains #123 admin moderation and #129 backend 060) | **`d580fbb`** |
| Smoke script | `tools/smoke/admin_moderation_smoke.py` on this branch | `3f53ee9` |

- **Backend:** `src/backend/docker-compose.yml` from a clean worktree of `d580fbb`, own project name and free ports (`docker compose -p wikicook-main1208 -f docker-compose.yml -f ports.yml up -d --build db mailpit app`; `ports.yml` maps app `18080`, Mailpit `18025`/`11025`, db `15432`). Flyway applied 25 migrations up to `V503` on the empty database. `WIKICOOK_AI_MODE=mock`.
- **Command:** `SMOKE_BASE=http://localhost:18080 SMOKE_MAIL=http://localhost:18025 SMOKE_ADMIN_EMAIL=… SMOKE_ADMIN_PASSWORD=… python -X utf8 tools/smoke/admin_moderation_smoke.py out.json`. Offline regression checks: `python tools/smoke/admin_moderation_smoke.py --self-test` prints `self-test OK`.
- The Admin UI (Section 3) was not re-run on main; its results are from the first run below.

**First run (04/12/2026).** The build was a local merge that was not pushed. Both merges applied cleanly, with no conflicts.

| Part | Ref | SHA |
| --- | --- | --- |
| Base | `origin/main` | `da8ed04` |
| 060 backend | PR #129 `feat/060-recipe-backend` | `e8058d8` |
| 100 admin (backend and `features/admin`) | PR #123 `feature/100-admin-moderation` | `07b10d9` |
| **Build under test** | local `int/SCRUM-96-smoke` (main + #129 + #123) | **`bd85201`** |
| Compared, not merged | PR #119 `feat/media-s3-cloudfront` | `5fd8987` |

- **Run date:** 04/12/2026.
- **Backend:** `src/backend/docker-compose.yml` with its own project name (`docker compose -p wikicook-s96 up -d --build db mailpit app`), so the database and media volume start empty. Flyway applied 23 migrations up to `V503 - admin` on the empty database without errors. `WIKICOOK_AI_MODE=mock`.
- **Accounts:** the bootstrap Administrator from `WIKICOOK_BOOTSTRAP_ADMIN_*`. Each run registers three new users (`mod`, `author`, `reporter`) and verifies them through Mailpit. The Administrator then promotes `mod` to MODERATOR with `PATCH /api/v1/admin/users/{id}/role`.
- **Frontend:** `vite` dev server on port 5196 with the default proxy to `localhost:8080`. The admin UI ran in Microsoft Edge (Playwright, channel `msedge`) at 1366×900.
- **Re-run:** [`tools/smoke/admin_moderation_smoke.py`](../../tools/smoke/admin_moderation_smoke.py) runs every API check in Section 2 against a running stack. It uses the Python standard library only and writes a JSON result file. Since `3f53ee9` it checks a required set of 39 case IDs, records any case that did not run as `BLOCKED`, keeps partial JSON when setup or a request raises, and exits with code 1 when any case is not `PASS`.

---

## 2. API and RBAC checklist
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Result: **41 / 42 PASS, exit code 1** on run `72a9ec` (build `d580fbb`, script `3f53ee9`, empty database, so T01, T02 and R16 ran too). The 39 required cases are 38 PASS and 1 FAIL; no case was `BLOCKED`. The only failure is F04, issue I-01 in Section 4, which still reproduces on main. The first run on `bd85201` gave 38 / 39 with the same F04 failure (run `a4c3ce`; T01, T02 and R16 on run `7395ad`).

### 2.1. RBAC

| ID | Check | Expected | Result |
| --- | --- | --- | --- |
| R01 | Guest opens the moderation queue | 401 | PASS |
| R02 | Administrator promotes a user to MODERATOR (010) | 200 | PASS |
| R03–R08 | Member calls the moderation, reports, dashboard, users, ingredient-proposals and taxonomy endpoints | 403 each | PASS |
| R09 | Moderator approves a recipe they wrote | 403 `self-moderation-forbidden` | PASS |
| R10 | Moderator opens the dashboard | 200 | PASS |
| R11 | Moderator bans a user permanently | 403 | PASS |
| R12 | Moderator opens taxonomy (Administrator only) | 403 | PASS |
| R13 | Moderator opens featured recipes (Administrator only) | 403 | PASS |
| R14 | Moderator opens audit logs | 403 | PASS |
| R15 | Administrator opens audit logs | 200 | PASS |
| R16 | Moderator creates a category | 403 | PASS |

### 2.2. Recipe flow 060 → 100

| ID | Check | Expected | Result |
| --- | --- | --- | --- |
| T01 | Administrator creates a category with the AD08 API on the empty database | 201 | PASS |
| T02 | The 060 editor options list the new category | category present | PASS |
| F01 | Author creates three drafts, uploads covers, saves and submits them with 060 | My Recipes shows each of the three IDs as `PENDING` | PASS |
| F02 | The moderation queue (AD02) lists the three submissions | all three present | PASS |
| F03 | Moderator opens a submission (AD03) | 200, same recipe ID, 2 steps, 1 ingredient, `coverImageUrl` present | PASS |
| F04 | The cover URL returned by AD03 loads | 200 with an image body (PNG/JPEG/WebP/GIF signature); FAIL if AD03 has no cover | **FAIL: 401** (I-01) |
| F05 | Public `GET /recipes/{id}` while `PENDING` | 404 | PASS |
| F06 | Moderator approves | 200, `PUBLISHED` | PASS |
| F07 | Second approve with the old `expectedVersion` | 409 `concurrent-moderation-conflict` | PASS |
| F08 | Public `GET /recipes/{id}` after approval | 200 | PASS |
| F09 | Search (020) finds the approved recipe by title | recipe in results | PASS |
| F10 | Author's My Recipes (060) shows `PUBLISHED` | `PUBLISHED` | PASS |
| F11–F12 | Moderator rejects with `LOW_QUALITY`; My Recipes shows `REJECTED` and the reason | 200; `REJECTED` and `lastMessage` contains the note (`[Chất lượng thấp] Ảnh chưa rõ món`) | PASS |
| F13–F14 | Moderator requests revision; the author's draft is `REVISION_REQUESTED` | 200, `REVISION_REQUESTED` | PASS |
| F15–F16 | Author resubmits (060 FR-023); the recipe is back in the queue | 200, in queue | PASS |
| F17 | Administrator pins the approved recipe on the homepage (AD09) | 200 | PASS |
| F18 | The 020 featured endpoint returns the pinned recipe | recipe present | PASS |

### 2.3. Reports and proposed ingredients

| ID | Check | Expected | Result |
| --- | --- | --- | --- |
| P01 | Member reports a published recipe (070 endpoint) | 201 | PASS |
| P02 | The report queue (AD05) shows it | present | PASS |
| P03 | Moderator opens the report (AD06) | 200 | PASS |
| P04 | Moderator dismisses it, then re-reads the report (AD06) | 200, status `DISMISSED` | PASS |
| I01 | An ingredient typed in the 060 wizard as a proposed name appears in AD11 | present | PASS |
| I02 | Moderator approves it as `PLANT` | 200 | PASS |

### 2.4. Evidence (run `72a9ec`, redacted)

Excerpt of the JSON written by the script for the strengthened checks. The full file holds the other 36 rows in the same shape. It contains no tokens, passwords or real email addresses; the users are the per-run `@smoke.local` fixtures.

```json
{
 "run": "72a9ec",
 "results": [
  ["F01", "PASS", "['PENDING', 'PENDING', 'PENDING'] | ids 1,2,3"],
  ["F03", "PASS", "(200, 1, 2, 1, True)"],
  ["F04", "FAIL", "(401, False) | /api/v1/media/recipes/1bb2acf8-5db7-4f57-bceb-2ea74b2da6e7.png {'type': 'about:blank', 'title': 'Unauthorized', 'status': 401, ...}"],
  ["F12", "PASS", "('REJECTED', True) | \"[Chất lượng thấp] Ảnh chưa rõ món\""],
  ["P04", "PASS", "(200, 'DISMISSED') | {'reportId': 1, 'targetType': 'RECIPE', 'targetId': 1, 'reportStatus': 'DISMISSED', ...}"],
  ["I02", "PASS", "200 | {'id': 1, 'taxonomyKind': 'INGREDIENT', 'name': 'rau smoke 72a9ec', 'subKind': 'PLANT', ...}"]
 ]
}
```

Console summary: `41 / 42 PASS`, process exit code `1`. For the same storage key, `GET /api/v1/media/1bb2acf8-….png` returned 200 with a 176-byte PNG, and `GET /api/v1/media/recipes/1bb2acf8-….png` returned 401.

---

## 3. Admin UI checklist
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

This section is from the first run (04/12/2026, build `bd85201`); it was not repeated on `d580fbb`. Each role signed in through `/login` and opened each page. For every page the run recorded the final URL, API responses with status 400 or higher, and images that failed to load.

| Role | Page | Final URL | API ≥ 400 | Broken images | Result |
| --- | --- | --- | --- | --- | --- |
| Member | `/admin`, `/admin/moderation` | `/access-denied` | none | 0 | PASS |
| Moderator | `/admin` (AD01 dashboard) | `/admin` | none | 0 | PASS |
| Moderator | `/admin/moderation` (AD02) | same | 401 on every cover | all covers | **FAIL** (I-01) |
| Moderator | `/admin/moderation/{id}` (AD03) | same | 401 on the cover | 1 | **FAIL** (I-01) |
| Moderator | `/admin/reports` (AD05) | same | none | 0 | PASS |
| Moderator | `/admin/reports/{id}` (AD06) | same | 401 on the recipe cover | 1 | **FAIL** (I-01) |
| Moderator | `/admin/ingredient-proposals` (AD11) | same | none | 0 | PASS |
| Moderator | `/admin/users` (AD07) | same | none | 0 | PASS |
| Moderator | `/admin/taxonomy`, `/admin/audit-logs` | `/access-denied` | none | 0 | PASS |
| Administrator | `/admin`, moderation, taxonomy (AD08), featured (AD09), nutrition slot, audit logs (AD10), users | same | 401 on queue covers only | queue covers | PASS except I-01 |

UI actions on AD03, checked afterwards in the database and the public API:

| ID | Action | Result |
| --- | --- | --- |
| U01 | Moderator presses **Duyệt và đăng** | `POST …/approve` 200, back to the queue, recipe `PUBLISHED`, public detail 200, search finds it | PASS |
| U02 | Moderator presses **Từ chối**, picks *Chất lượng thấp*, writes a note and confirms | `POST …/reject` 200, recipe `REJECTED`, `recipe_status_history.message` = `[Chất lượng thấp] <note>`, actor = moderator | PASS |
| U03 | AD02 marks the moderator's own recipe *của bạn · không tự duyệt* and disables its checkbox; a resubmitted recipe shows *gửi lại* | as described | PASS |

---

## 4. Integration issues
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| ID | Severity | Issue | Evidence | Owner and fix |
| --- | --- | --- | --- | --- |
| I-01 | High (seen in every demo) | AD02, AD03 and AD06 show every uploaded recipe cover and step photo as broken. 100 builds `'/api/v1/media/recipes/' + storage_key`, but 060 serves uploads at `/api/v1/media/{storageKey}`. The unknown path falls through to the security filter, which returns 401. | `AdminRecipeModerationRepository.java` lines 55, 125 and 199; `AdminReportQueryRepository.java` line 176. `GET /api/v1/media/<key>` returns 200 and `GET /api/v1/media/recipes/<key>` returns 401 for the same key. `AdminFeaturedRecipeRepository.java` line 40 already uses the right prefix. | Chung, PR #123: change the four prefixes to `/api/v1/media/`, and add an IT that loads the returned `coverImageUrl`. **Open:** still reproduces on main `d580fbb` (08/12, F04 of run `72a9ec`; the four prefixes are unchanged). Jira Bug: [SCRUM-129](https://wikicook.atlassian.net/browse/SCRUM-129) (owner Chung, To Do); linked to F04. |
| I-02 | Medium (demo setup) | On an empty Compose database, `categories` and `ingredients` are empty. The 060 wizard requires a category, so no member can submit a recipe until the scraped catalogue is imported or an Administrator creates a category in AD08. | Counts after `V503`: cuisines 6, categories 0, units 7, ingredients 0, tags 20. | Demo script (SCRUM-111): run `tools/angingon-scraper/import.sh` or create the categories in AD08 before the demo. |
| I-03 | Medium | 040 still uses `SeedRecipeDetailAdapter` on main, so "Thêm vào danh sách đi chợ" serves mock data for recipes created in 060. | Startup log: `SeedRecipeDetailAdapter is active: serving mock recipe data`. | Dự: `JdbcRecipeImportAdapter` from #119, with the `status = 'PUBLISHED'` filter that Chung and Hiển asked for. |
| I-04 | Medium (merge conflict) | #129 and #119 both add `RecipeDetailController`, `RecipeDetailDto` and `RecipeDetailService` for `GET /api/v1/recipes/{id}`. | The response of #129 on this build has the same keys and nested shapes as `features/recipe-detail/types.ts` in #119 (`id/slug/name` lookups, `ingredientGroups[].items[]`, `steps[].imageUrls`, `isOwner`). | Dự: keep #129's backend and only the frontend page from #119. In `types.ts`, change `PENDING_REVIEW` to `PENDING` (the 060 contract and `V202` use `PENDING`). |
| I-05 | Low (scope note) | 060 has no "edit a published recipe" flow yet, so no `recipe_revisions` row is created from the UI. The revision branch of AD03 (diff pane, `revisionId`) cannot be tested end to end. The new-submission path is covered above. | No writer of `recipe_revisions` under `com.wikicook.recipe`. | Covered by #123's `AdminModerationControllerIT` until 060 adds revisions. |

The review comments that Hiển left on #123 on 03/12 (`view_count` is never incremented, the two `ReviewReportService` constructors, `ON DELETE CASCADE` on `moderation_actions`, bulk atomicity) are still open. This run neither confirms nor closes them.

---

## 5. Search, detail, bookmark and nutrition decisions
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Search → detail.** `RecipeCard` (search results, homepage rows and featured) links to `/recipes/{id}`. On main that route still renders `RecipeReviewsPage`, which shows only the reviews. The detail page (W-NU01) comes from #119 as `features/recipe-detail/pages/RecipeDetailPage.tsx`, with `/recipes/:id` routed to it. Decision: keep the route `/recipes/:id` and the API `GET /api/v1/recipes/{id}` from #129 (I-04). The reviews keep their place as the `BlockSlot owner="070"` section at the bottom of the detail page. Meal-planner links (`SlotCard`, `SlotMenu`) already use the same route, so they need no change.

**Bookmark (080).** [W-NU01](../analysis-and-design/ui-ux/screens/W-NU01-Detail.dc.html) puts **Lưu** last in the action row: *Bắt đầu nấu · Thêm vào thực đơn · Đi chợ · Lưu*. #119 already has `<BlockSlot owner="080" />` at that position, so 080 mounts its button there. The **Đi chợ** button from the same row is missing in #119; its function is in the side panel (*Thêm vào danh sách đi chợ*). Dự decides whether to add it when splitting.

**Nutrition (090).** W-NU01 puts the nutrition card in the side column under the ingredients panel. It shows per-serving kcal, protein, carbohydrate and fat, the AI badge, the low-confidence note and the *ước tính, chỉ mang tính tham khảo* disclaimer, then the allergens block, which is based on the ingredient catalogue and not on AI. #119 has `<BlockSlot owner="090" />` at that position. The kcal figure in the header meta line also belongs to 090. On the admin side, 090 uses `adminSlotRegistry.ts` and `/admin/nutrition` (`AdminNutritionSlotPage`) from #123. The page rendered for the Administrator in this run and sits behind the Administrator-only route.

**PRs split from #119.** On 04/12 Dự has not opened them yet; #119 is still one draft PR that conflicts with main. They will be reviewed against I-03, I-04 and this section when they are opened.
