# SCRUM-111 — Final Demo Script and Rehearsal Plan

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06)*

**18/12/2026 (UTC+7)** · Initial draft 08/12/2026. [Pre-RC browser check](scrum-111-pre-rc-2026-12-18.md) on `main @ 775b976`. The initial vegetarian draft failed. Both fixes passed the local browser retest. Check the target catalogue before rehearsal. Presenters remain TBD and all three timed rehearsals are pending.

[SCRUM-111](https://wikicook.atlassian.net/browse/SCRUM-111) asks for the final demo script, presenter assignments and three rehearsals. The demo is a **live demo on the product** (no slides required). All five members (Hưng, Duy, Chung, Hiển, Dự) must present at least one part. The demo date and slot still have to be confirmed with the TA.

## 1. Run Sheet (15:00)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| # | Segment | Content | Presenter(s) | Driver (mouse) | Timebox | Clock at end |
| --- | --- | --- | --- | --- | ---: | ---: |
| 1 | Giới thiệu | Problem, users, how WikiCook solves it | TBD | TBD | 1:30 | 1:30 |
| 2 | Đăng và duyệt công thức | Create recipe with photo, save draft, submit (`PENDING`); moderator approves; guest searches and opens detail | TBD | TBD | 3:30 | 5:00 |
| 3 | Lên thực đơn và đi chợ | Dietary profile, allergen warning + nutrition, save to collection, meal plan with a manual fallback, import ingredients to shopping list, quantities vs servings | TBD | TBD | 4:00 | 9:00 |
| 4 | Nấu ăn và phản hồi | Cooking Mode steps + timer, review with Cooksnap, another account reports, moderator hides, review is gone | TBD | TBD | 3:30 | 12:30 |
| 5 | Tổng quan kỹ thuật | Stack, C4 flow UI → backend → DB, one requirement traced spec → implementation → test | TBD | TBD | 2:30 | 15:00 |

**Recorder / timekeeper:** TBD (someone not presenting in the current segment; shows a 30-second warning).

Rules:
- Every member presents at least one segment; check the five names off before rehearsal 1: Hưng ☐ Duy ☐ Chung ☐ Hiển ☐ Dự ☐.
- One driver per segment owns the mouse; the others talk.
- If a step fails, switch to its fallback at once; do not debug live.

## 2. Environment, Accounts and Data
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

### 2.1. Stack and data

1. `src/backend/.env` from `.env.example`: set `POSTGRES_PASSWORD`, `WIKICOOK_JWT_SECRET`, `WIKICOOK_EMAIL_HASH_KEY`, `WIKICOOK_BOOTSTRAP_ADMIN_EMAIL` / `_PASSWORD` (synthetic address).
2. AI mode (`WIKICOOK_AI_MODE`):
   - `live` + `WIKICOOK_AI_API_KEY` (Gemini, model `gemini-3.5-flash-lite`) is needed for a **real AI meal plan** and for **nutrition figures / AI diet labels** (090). Check remaining provider quota the day before; keep the key off screen.
   - **No key or no quota:** set `WIKICOOK_AI_MODE=offline`. The planner then always returns an automatic draft with the notice “Tạo tự động, không dùng AI” (`AUTO_NO_AI`, `GenerationService`). Check each dish against the profile before saving. In `live`, a provider error or timeout falls back to the same notice; the daily cap shows “AI đã hết lượt hôm nay”. The default `mock` sends no provider call; its empty answer also ends in the automatic draft. Nutrition shows “Chưa có số liệu dinh dưỡng” without a provider; allergens do **not** need AI (they come from the ingredient catalogue).
   - Each member may generate at most 5 plans per 60 minutes (“Còn n/5 lượt tạo”): do not use the `planner` account for practice runs in the hour before the demo.
3. `docker compose up -d --build` from the repo root (db, app, web, mailpit). Web: `http://localhost:3000`, Mailpit: `http://localhost:8025`.
4. Recipe catalogue: put the team's scraped file (not in git, `data/` is git-ignored) at `tools/angingon-scraper/data/recipes.jsonl`, then `bash tools/angingon-scraper/import.sh` (after the app started once so Flyway applied all migrations).
5. For a fresh catalogue, load embeddings with `bash tools/angingon-scraper/import-embeddings.sh [embeddings.csv.gz]` on main. When using a restored copy, check counts first and skip both imports if the data is present.
6. Allergen mapping: check the copied catalogue first. If the mapping is missing, work only on the disposable copy. As `admin`, open `/admin/taxonomy` → tab “Nguyên liệu” → find “Đậu phộng” → “Sửa” → “Chất gây dị ứng” = Đậu phộng → “Lưu”. Pick one published recipe containing đậu phộng as the **allergen recipe** and note its id.
7. Optional, isolated volume only: [`scrum-103-catalog.sql`](../../../test/fixtures/scrum-103-catalog.sql) (`confirm_disposable=YES`, `fixture_user_id=<planner id>`, `apply=true`) creates synthetic recipes, a peanut allergy and a manual Monday lunch for `planner`. Do not run it on a database with real data.

### 2.2. Accounts (synthetic only)

Each account is signed in ahead of time in its **own browser profile**. Use only `@review.local` addresses; no real e-mail or key appears on screen. Verify every member account through Mailpit (submitting a recipe, writing a review and uploading Cooksnap need a verified e-mail).

| Alias | Suggested address | Role | State before the demo | Used in |
| --- | --- | --- | --- | --- |
| `admin` | `admin@review.local` | ADMIN (bootstrap) | Used only for setup (taxonomy, role change) | prep |
| `moderator` | `mod@review.local` | MODERATOR (promoted in `/admin/users`) | Signed in; `/admin/moderation` open | 2, 4 |
| `author` | `author@review.local` | MEMBER, verified | Nothing pending; one JPEG/PNG cover (< 5 MB) on the desktop | 2 |
| `guest` | — | not signed in | Private window on `/` | 1, 2 |
| `planner` | `planner@review.local` | MEMBER, verified | Dietary profile filled (vegetarian, allergy Đậu phộng, excluded ngò); next week has free Mon–Wed breakfast slots; no shopping list | 3, 4 (reporter) |
| `cook` | `cook@review.local` | MEMBER, verified, not the author | No review on the demo recipe; one food photo on the desktop | 4 |
| `backup-recipe` | — | Published recipe with a step timer and one existing review | Fallback for 2 and 4 | 2, 4 |

## 3. Segments
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

The [18 December check](scrum-111-pre-rc-2026-12-18.md) covered §§3.2–3.4 in Chromium. Use Home search and press Enter. Recheck on the final build.

### 3.1. Giới thiệu (1:30) — presenter TBD

- **Screen:** `guest` window on `/` (Home).
- **Talking points:** the problem (Vietnamese home cooks find recipes in one place, plan meals in another, write shopping lists on paper, and cannot tell which recipes are safe for their allergies); the users (guest, member/home cook, recipe author, moderator/admin); how WikiCook solves it: one flow from *contribute → moderate → find → plan → shop → cook → review*, with profile warnings based on catalogue data. Name the five members and which part each presents.
- **Fallback:** narrative only; if the stack is down, start segment 5 first while it restarts.

### 3.2. Đăng và duyệt công thức (3:30) — presenter(s) TBD

| Step | Account | Click path | Expected result |
| --- | --- | --- | --- |
| 1 | `author` | Top bar “Viết công thức” → `/recipes/new` → tab “Thông tin chung”: Tên công thức, Mô tả ngắn, Ảnh bìa (choose the prepared photo), Ẩm thực, Danh mục, Độ khó, Khẩu phần (2), preparation and cooking times (5 and 15 minutes) | Cover preview shown |
| 2 | `author` | “Lưu nháp” | Reload to confirm the saved draft at `/recipes/:id/edit` |
| 3 | `author` | Select existing Cà rốt (100 g) and Gạo (150 g). Skip “Dụng cụ”. Add two steps (wash and chop, then cook and rest). Set “Phút hẹn giờ” to 1 on step 2. Skip “Video” → “Xem lại” | Two steps and one timer ready for §3.4. |
| 4 | `author` | “Gửi duyệt” → “Xác nhận gửi duyệt” → “Công thức của tôi” (`/me/recipes`) → tab “Chờ duyệt” | Recipe shows status `PENDING` (“Chờ duyệt”), read-only |
| 5 | `moderator` | `/admin` → sidebar “Hàng đợi duyệt” (`/admin/moderation`) → row → “Xem chi tiết” (`/admin/moderation/:id`) → “Duyệt và đăng” | Item leaves the queue; recipe is `PUBLISHED` |
| 6 | `guest` | `/` → Home search box → type the recipe title → Enter (`/search?q=…`) → open the card (`/recipes/:id`) | Full detail: cover, ingredients, steps, reviews section |

- **Use cases:** UC-060-01 Create Recipe with Wizard & Submit; UC-060-02 Save & Resume Draft; UC-100-01 Moderate Recipe Submission; UC-020-01 Search Recipes by Keyword; UC-020-06 View Recipe Detail.
- **Talking points:** drafts autosave and survive going offline; submitting needs a verified e-mail; only MODERATOR+ reaches `/admin` (`RequireRole`); a moderator cannot approve their own recipe; approval publishes and reindexes search, so the guest sees it at once.
- **Fallback:** submit fails → show the already pending item; approval or search fails → open `backup-recipe` from search.

### 3.3. Lên thực đơn và đi chợ (4:00) — presenter(s) TBD

All steps as `planner`.

| Step | Click path | Expected result |
| --- | --- | --- |
| 1 | `/profile` → card “Hồ sơ ăn uống” (`/profile/dietary`) | Vegetarian, “Dị ứng” Đậu phộng, “Nguyên liệu không ăn” ngò (show, do not edit; 15 s) |
| 2 | Open the **allergen recipe** by URL `/recipes/:id` | Panel “Chất gây dị ứng” lists Đậu phộng with “Có trong hồ sơ dị ứng của bạn”; panel “Dinh dưỡng” shows per-serving kcal/Đạm/Tinh bột/Chất béo with “AI ước tính”, or “Chưa có số liệu dinh dưỡng” / “Đang tính số liệu dinh dưỡng…” when no provider ran |
| 3 | Same page → “Lưu công thức” → “Lưu vào bộ sưu tập” → “Tạo bộ sưu tập mới” (e.g. “Thử cuối tuần”) → “Tạo” → “Xong”; top bar “Đã lưu” (`/saved` → `/saved/:id`) | Recipe is in the new collection |
| 4 | “Thực đơn” → “Tuần sau” → “Tạo bằng AI”. Keep only T2, T3, T4 and Sáng. Deselect T5–CN, Trưa and Tối. Check 3 people, Ăn chay and 30 minutes → “Tạo thực đơn” | Check the source badge and all three dishes. Read “Auto · Tạo tự động, không dùng AI” as automatic generation even if the generic note mentions AI. |
| 5 | If any dish conflicts with the profile or cannot be verified, say so and click “Bỏ nháp”. In Monday breakfast click “Thêm món”, search for the rice and carrot recipe from §3.2 and click “Chọn”. Only use “Lưu thực đơn” for a verified draft. | Manual selection saves immediately. Check “3 phần” on the card or continue to the import preview after confirming the draft. |
| 6 | Click the week’s “Đi chợ” button if the import preview did not open automatically. | “Nhập từ thực đơn tuần” opens on `/shopping-list`. Verify week, dish and serving count. |
| 7 | Press “Thêm khẩu phần …” six times (+0.5 each) from 3 to 6. Compare quantities → “Nhập nguyên liệu” → tick one item and reload. | For the manual dish, Cà rốt goes from 150 to 300 g and Gạo from 225 to 450 g. Verify 1/2 checked. The group heading should show 6 people after reload. The weekly plan should still show 3. |

- **Use cases:** UC-011-05 Apply Dietary Hard Rules; UC-090-01 Nutrition & Allergen Display; UC-080-01 Save Recipe & Manage Collections; UC-031-01 Generate AI Weekly Meal Plan; UC-031-02 Review, Adjust & Confirm; UC-040-02 AF 2.1 Import from Meal Plan; UC-040-01 Manage Active Shopping List.
- **Talking points** — Ingredient mappings drive warnings and filtering. The patched build excludes unclassified dishes from restricted drafts. Incomplete ingredient lists and missing allergen links still require manual checks. Show the mapped peanut warning and distinguish estimated nutrition from missing data.
- **Fallback** — On generation failure use the manual path in step 5 or a pre-checked saved week. Never present an unsuitable draft as a successful dietary match.

### 3.4. Nấu ăn và phản hồi (3:30) — presenter(s) TBD

| Step | Account | Click path | Expected result |
| --- | --- | --- | --- |
| 1 | `cook` | Open the published recipe → “Bắt đầu nấu” → “Bước tiếp theo” → “1 phút (Theo công thức)” (starts immediately) → “Tạm dừng” → “Tiếp tục” → “+1 phút” | Countdown resumes. Press “Hoàn thành nấu ăn” → “Hủy tất cả và thoát” while the timer runs. Reopen the bookmarked recipe if redirected to shopping. |
| 2 | `cook` | Back on `/recipes/:id` → section “Đánh giá và Cooksnap” → “Viết đánh giá”: stars, “Nhận xét” (≥ 10 ký tự), “Ảnh Cooksnap” → “Thêm ảnh” → “Gửi đánh giá” | “Đã gửi đánh giá. Cảm ơn bạn đã chia sẻ!”; rating summary updates |
| 3 | `planner` (another account) | Same recipe → another member’s review card → “Báo cáo” → dialog “Báo cáo đánh giá”: “Lý do báo cáo” = Spam / quảng cáo → “Gửi báo cáo” | “Cảm ơn bạn đã báo cáo. Chúng tôi sẽ xem xét.” |
| 4 | `moderator` | `/admin` → “Xử lý báo cáo” (`/admin/reports`) → row → “Xem” (`/admin/reports/:id`) → “Xử lý” = “Ẩn nội dung”, “Ghi chú xử lý / lý do” → “Xác nhận xử lý” | “Đã xử lý xong …” |
| 5 | `guest` or `cook` | Reload `/recipes/:id` | The review is no longer listed and the average/count are recomputed (hidden reviews are excluded: `ReviewStatus.HIDDEN`) |

- **Use cases:** UC-050-01 Launch Cooking Mode; UC-070-01 Rate & Review Recipe; UC-070-02 Upload Cooksnap Photos; UC-070-05 Report Review; UC-100-02 Process Content Reports.
- **Talking points:** cooking mode keeps progress and timers if you leave the page (“Tiếp tục phiên nấu ăn?”); authors cannot review their own recipe; reports go to a moderation queue and every action is audited (`/admin/audit-logs`).
- **Fallback:** photo upload fails → submit without photo; report/hide fails → show `/admin/reports` and the existing review of `backup-recipe`.

### 3.5. Tổng quan kỹ thuật (2:30) — presenter TBD

- **Screens:** [`architecture.md`](../../../analysis-and-design/architecture.md) §3 (stack) and §4 (C4 Level 2), or [`architecture-diagram.html`](../../../analysis-and-design/architecture-diagram.html); one terminal with `docker compose ps`; the files below open in the IDE.
- **Stack (≈ 40 s):** React 18 + Vite + TypeScript; Spring Boot 3.5 on Java 21, modular backend (`wikicook-app`, `wikicook-ai`, `wikicook-db`); PostgreSQL 16 + pgvector, Flyway migrations; Gemini via `wikicook-ai`; Docker Compose (db, app, web, mailpit).
- **C4 flow (≈ 40 s):** browser → `web` (SPA, port 3000) → REST `/api/v1/**` → `app` (Spring Boot, port 8080, feature modules) → PostgreSQL; `app` → Gemini for AI planner and nutrition; `app` → SMTP (Mailpit) for verification mail.
- **One requirement traced (≈ 70 s), the hide action just shown in 3.4:**
  1. Spec: [`specs/100-admin-moderation/spec.md`](../../../../specs/100-admin-moderation/spec.md) **FR-009** (Hide Content / Delete Content / Warn User / Dismiss).
  2. Plan/tasks: [`specs/100-admin-moderation/tasks.md`](../../../../specs/100-admin-moderation/tasks.md) T033.
  3. Implementation: UI `ReportDetailPage` → `POST /api/v1/admin/reports/{reportId}/resolve` (`AdminReportController`) → `ReportModerationService.executeHideContent` → `CommunityModerationFacade.hideReview`; listing excludes hidden reviews (`ReviewRepository`, `status = VISIBLE`).
  4. Test: `ReportModerationServiceTest.hideContentOnReviewDelegatesToFacadeAndBatchCloses` (`src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/`), plus `AdminReportControllerIT`; CI runs them on every PR.
- **Fallback:** projector issue → PDF export of the architecture document.

## 4. Pre-Demo Checklist
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

Owner: TBD. Finish at least 30 minutes before the slot.

- [ ] Final build checked out; demo SHA/tag recorded here: `________`.
- [ ] `src/backend/.env` complete (§2.1); `WIKICOOK_AI_MODE` decided: `live` with key and quota checked, or `offline` with the fallback wording rehearsed.
- [ ] `docker compose ps`: `db`, `app`, `web` healthy, `mailpit` up; `http://localhost:3000` and `http://localhost:8025` open.
- [ ] Check catalogue and embedding counts on the isolated copy. Check every ingredient of the manual dish and reserve an empty Monday breakfast slot.
- [ ] Đậu phộng mapped to the allergen in `/admin/taxonomy`; allergen recipe id noted.
- [ ] All accounts in §2.2 created, verified in Mailpit, `moderator` promoted; each signed in in its own browser profile; `guest` in a private window.
- [ ] `planner` profile filled; next week's Mon–Wed breakfast slots free; no active shopping list; generation quota not used in the last hour.
- [ ] `author` has nothing pending; cover photo and Cooksnap photo on the desktop.
- [ ] `backup-recipe` published, has a step timer and one review; a saved week ready for the planner fallback.
- [ ] Moderation queue and report queue contain only demo items.
- [ ] Smoke run of §3.2–3.4 on a throw-away recipe, then switch to a fresh disposable copy.
- [ ] Notifications off, zoom 125 %, autofill cleared of real data, IDE open on the §3.5 files.

## 5. Rehearsal Log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Fill one row after each timed team rehearsal; leave rows blank until a rehearsal has actually happened. Single-operator stack checks (e.g. [`scrum-114-demo-results-2026-12-11.md`](scrum-114-demo-results-2026-12-11.md)) are not team rehearsals.

| # | Date | Build (SHA/tag) | Duration | Issues found |
| --- | --- | --- | --- | --- |
| 1 | | | | |
| 2 | | | | |
| 3 | | | | |

## 6. Baseline gaps and checks for the RC
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

- **SCRUM-140** failed on the restored catalogue at `775b976`. Pigeon, fish and oysters were classified as `OTHER`. Check ingredient kinds and retest before relying on the draft.
- **SCRUM-141** retained the planned label at `775b976`. After upgrading, import into a fresh list. Previously truncated half servings cannot be recovered from the old snapshot.
- In mock mode the draft can show both an Auto badge and generic AI wording. No live model or nutrition estimates were tested.
- `SearchResultsPage` links “edit profile” to `/profile/diet`, which is not a route (`/profile/dietary` is); avoid that link in the demo.

## 7. Revision History
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

| Date | Author | Change |
| --- | --- | --- |
| 08/12/2026 | Nguyễn Đức Duy | Initial demo script, presenter split and rehearsal plan; live steps mapped to use cases |
| 13/12/2026 | Nguyễn Đức Duy | Refreshed to integrated `main @ d5f3210` (PRs #119, #134, #143, #150, #175) |
| 13/12/2026 | Lê Quốc Hưng | Corrected shopping sync, weekly import and AI demo fallbacks |
| 16/12/2026 | Nguyễn Đức Duy | Rewritten to the agreed 15-minute structure (5 segments, live demo, no slides); presenters reset to TBD; click paths verified on `main @ 9153e21`; data preparation (import, embeddings, allergen mapping, AI key/fallback) added; rehearsal log reset to three empty rows; known gaps listed |
| 18/12/2026 | Lê Quốc Hưng with Codex | Pre-RC browser check on 775b976. Updated wizard, diet fallback, shopping, timer and report steps. |
| 18/12/2026 | Codex at Lê Quốc Hưng’s request | Verified the preset timer and direct report buttons on the isolated build. Corrected §3.4 steps 1 and 3. Team rehearsal log unchanged. |
