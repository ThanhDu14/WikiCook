# SCRUM-111 — Final Demo Script and Rehearsal Plan

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06)*

**Date:** 13/12/2026 (UTC+7; initial draft 08/12/2026). **Status:** script refreshed to integrated `main`; team rehearsals 1–3 not yet run. **Baseline:** `main @ d5f3210`.

[SCRUM-111](https://wikicook.atlassian.net/browse/SCRUM-111) asks for the final demo script, presenter assignments and three rehearsals: rehearsal 1 on 10/12, rehearsal 2 on 12/12 on the intended submission package, and rehearsal 3 on the evening before the official demo. The split below is the one all five members agreed at Meeting 1 (01/12/2026, [Sprint 05 report §2.1](sprint-05-report.md), decision 5). The demo date and slot still have to be confirmed with the TA.

## 1. Run Sheet (15:00)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| # | Segment | Presenter(s) | Timebox | Clock at end |
| --- | --- | --- | ---: | ---: |
| 1 | Intro | Hưng | 1:30 | 1:30 |
| 2 | Contribution & Moderation | Hưng / Duy / Chung | 3:30 | 5:00 |
| 3 | Meal Preparation | Hiển / Dự / Duy | 4:00 | 9:00 |
| 4 | Cooking & Feedback | Hưng / Duy / Chung | 3:30 | 12:30 |
| 5 | Technical Overview | Hiển | 2:30 | 15:00 |

Rules: one driver per segment owns the mouse; the others talk. A timekeeper (whoever is not presenting) shows a 30-second warning. If a step fails, switch to its fallback at once; do not debug live.

## 2. Accounts and Fixtures
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06)*

Each account is signed in ahead of time in its **own browser profile** (separate cookies), so switching roles is one window switch, not a sign-in. Use synthetic addresses only (`@pa5-fixture.invalid` or `@review.local`); no real e-mail or live API key appears on screen.

| Alias | Role | State before the demo | Used in |
| --- | --- | --- | --- |
| `author` | MEMBER, e-mail verified (via Mailpit) | One draft recipe already saved; one complete recipe ready to submit | 2 |
| `moderator` | ADMIN (bootstrap via `WIKICOOK_BOOTSTRAP_ADMIN_*`) or MODERATOR promoted in `/admin/users` | Signed in on `/admin/moderation` | 2, 4 |
| `planner` | MEMBER with dietary profile | Fixture catalogue from [`scrum-103-catalog.sql`](../../../test/fixtures/scrum-103-catalog.sql) (`variant=base`, `apply=true` on the demo volume only): vegetarian, peanut allergy, excludes cilantro, one manual Monday lunch in next week | 3 |
| `cook` | MEMBER, not the author of the demo recipe | No review yet on the demo recipe | 4 |
| `backup-recipe` | Published recipe | Already approved, searchable, has one review; used if the live submit/approve chain fails | 2, 4 |

**Dự** prepares a saved week with ingredients and a recipe with a verified nutrition estimate, plus screenshots of both as backup. The default `WIKICOOK_AI_MODE=mock` returns `{}` without calling a provider. It does not supply a valid plan or nutrition figures. Use the saved week if generation fails and identify any screenshots as prerecorded evidence.

## 3. Segments
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Routes below were checked against `src/frontend/src/app/routes.tsx` on `main @ d5f3210`. All ten functional groups (`010`–`100`) are now merged on `main` (including PR #119 Recipe Detail & Shopping Import, PR #134 Bookmarks & Collections, PR #143 Nutrition & Allergens, PR #150 Cooking Mode API, and PR #175 Shopping Checklist persistence).

### 3.1. Intro — Hưng (1:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

- **Screens:** `/` (Home, guest window) → type a keyword → `/search?…`.
- **Talking points:** the problem (Vietnamese home cooks: find, plan, shop, cook in one place); the team and roles; the story the demo follows: *a recipe is contributed, moderated, planned into a week, shopped for, cooked and reviewed*.
- **Fixture:** guest window; catalogue has published recipes.
- **Fallback:** if search returns nothing, say so and move on; the segment is narrative.

### 3.2. Contribution & Moderation — Hưng / Duy / Chung (3:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06)*

Driver: **Duy** (`author`), then **Chung** (`moderator`). Hưng narrates.

1. `author`: `/me/recipes` → open the saved draft ("Tiếp tục chỉnh sửa") → `/recipes/:id/edit`; show draft recovery (060).
2. `author`: `/recipes/new` (or finish the open draft) → fill the wizard → submit. Status becomes `PENDING` on `/me/recipes`.
3. `moderator`: `/admin/moderation` → open the item → `/admin/moderation/:id` → approve.
4. Guest window: `/search?…` with the recipe title → card opens `/recipes/:id`.

| Demo step | Use case and basic-flow steps shown | Coverage |
| --- | --- | --- |
| 1 | UC-060-02 Save & Resume Draft, BF 4–5 (reopen, restore) | Current build |
| 2 | UC-060-01 Create Recipe with Wizard & Submit, BF 1–3, 9–13 (BF 4–8 filled in advance, shown only by scrolling) | Current build |
| 3 | UC-100-01 Moderate Recipe Submission, BF 1–5, 9 (BF 6–8 server-side, narrated) | Current build |
| 4 | UC-020-01 Search Recipes by Keyword, BF 2, 7, 9; UC-020-06 View Recipe Detail | Current build (`RecipeDetailPage` merged in PR #119) |

- **Talking points:** drafts autosave for any active member; submission requires a verified e-mail; only MODERATOR+ reaches `/admin` (role guard); approval publishes and reindexes search (`RecipePublishedEvent`), and the guest immediately sees the full recipe detail page (cover, ingredients, steps and reviews). Nutrition may still be calculating or unavailable (see §3.3).
- **Fallback:** submit fails or e-mail not verified → show the pre-verified `author` and the already pending item; approval or search reindex fails → open `backup-recipe` from search. Mailpit down → skip the verification remark.

### 3.3. Meal Preparation — Hiển / Dự / Duy (4:00)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06)*

Driver: **Dự** (`planner`). Hiển and Duy narrate.

1. `/profile/dietary` → show vegetarian, peanut allergy, excluded cilantro (10 s).
2. `/meal-planner` → next week → show the manual Monday lunch (030).
3. Open the AI planner → Mon–Wed breakfast, 30 min, 3 servings → generate. If “Tạo tự động, không dùng AI” appears (`AUTO_NO_AI`), explain that the planner used its fallback algorithm. Review suggestions and swaps, then choose “Lưu thực đơn”.
4. If no dishes were skipped, saving opens `/shopping-list/import?weekStart=…` automatically. If any were skipped, read the summary and choose “Xem danh sách đi chợ”. In the preview on `/shopping-list`, check the week and scaled quantities, then select “Nhập nguyên liệu”. Show the list by dish, add a custom item and tick it online. Wait for the save to finish, then reload to verify the tick.
5. Open a planned recipe (`/recipes/:id`). If the panel shows “Đang tính số liệu dinh dưỡng…” or “Chưa có số liệu dinh dưỡng”, explain the state and switch to the prepared recipe to show per-serving figures and AI diet labels. Show profile-based allergen warnings separately when applicable.

| Demo step | Use case and basic-flow steps shown | Coverage |
| --- | --- | --- |
| 1 | UC-011-05 Apply Dietary Hard Rules (the profile it reads), narrated | Current build |
| 2 | UC-030-01 Fill Meal Plan Slots, BF 1–3, 11 (slot filled in advance) | Current build |
| 3 | UC-031-01 Generate AI Weekly Meal Plan, BF 1–5, 8, 14; UC-031-02 Review, Adjust & Confirm, BF 1–2, 4, 6 | Identify the active mode and distinguish a live result from an automatic fallback |
| 4 | UC-031-02 BF 7 (hand to shopping list) → UC-040-02 AF 2.1 (import from meal plan); UC-040-01 Manage Active Shopping List, BF 1–6 | Current build (import preview merged in PR #119; online tick persistence fixed in PR #175) |
| 5 | UC-090-01 Nutrition & Allergen Display | Use a verified estimate for numeric values and labels, or show the no-data state |

- **Talking points:** the planner applies dietary constraints before calling the provider. Shopping quantities scale with servings. Profile allergen warnings are independent of AI diet labels.
- **Fallback:** if the provider times out or quota is exhausted, show the fallback notice or open the saved week and select “Đi chợ” to start its import. If a checklist save fails, the UI rolls back the tick and displays an error. Reconnect, retry and reload. For an offline demonstration, use a preloaded 060 recipe draft instead.

### 3.4. Cooking & Feedback — Hưng / Duy / Chung (3:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Driver: **Hưng** (`cook`), then **Chung** (`moderator`). Duy narrates.

1. `/recipes/:id` of the recipe approved in 3.2 → click "Bắt đầu nấu" → `/cooking/:id` → step through the steps and start a timer (050, reading live data from the 060 API, merged in PR #150).
2. `/recipes/:id` of the demo recipe → write a review with a Cooksnap photo (070).
3. As a second member, report the review → `moderator`: `/admin/reports` → `/admin/reports/:id` → resolve; rating summary updates.
4. Bookmark the recipe and add it to a collection from `/recipes/:id`, then open `/saved` and `/saved/:id` ("Đã lưu", 080, merged in PR #134).

| Demo step | Use case and basic-flow steps shown | Coverage |
| --- | --- | --- |
| 1 | UC-050-01 Launch Cooking Mode, BF 1, 5 (BF 2–4 full screen / wake lock depend on the browser, narrated) | Current build (PR #150 merged; "Bắt đầu nấu" shown on published recipes) |
| 2 | UC-070-01 Rate & Review Recipe, BF 1–6, 11; UC-070-02 Upload Cooksnap Photos, BF 1, 4–5, 7 | Current build; review without photo is the fallback |
| 3 | UC-070-05 Report Review, BF 1–4, 9; UC-100-02 Process Content Reports, BF 1, 3–6, 8 | Current build |
| 4 | UC-080-01 Save Recipe & Manage Collections (`/saved`, `/saved/:id`) | Current build (merged in PR #134) |

- **Talking points:** cooking mode reads the published recipe directly from the API and keeps timers and progress if you leave the page; reviews are public, writing needs sign-in, authors cannot review their own recipe; reports flow back to moderation and recompute the rating; saved recipes and custom collections stay accessible under `/saved`.
- **Fallback:** photo upload fails → submit the review without a photo; report resolution fails → show `/admin/reports` list and `backup-recipe`'s existing review.

### 3.5. Technical Overview — Hiển (2:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

- **Screens:** slides or [`architecture.md`](../../../analysis-and-design/architecture.md) C4 diagrams; one terminal showing `docker compose ps`.
- **Talking points:** React + Vite frontend, Spring Boot modular backend (`wikicook-app`, `wikicook-ai`, `wikicook-db`), PostgreSQL 16 + pgvector, Flyway; Compose stack (db, app, web, Mailpit); Spec Kit flow (spec → plan → tasks → implement) and traceability; tests and CI.
- **Fallback:** projector issue → PDF export of the architecture document.

## 4. Pre-Demo Checklist
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06)*

Owner: Dự (stack), Duy (accounts/script). Finish at least 30 minutes before the slot.

- [ ] Check out the final RC tag/commit (integrated baseline `main @ d5f3210` includes PRs #119, #134, #143, #150, #175); record the exact demo SHA here: `________`.
- [ ] Prepare `src/backend/.env` from `.env.example` with `WIKICOOK_EMAIL_HASH_KEY` and bootstrap admin settings. Confirm `WIKICOOK_AI_MODE`. For `live`, check provider access and remaining quota before the demo, keeping the key off screen. For `mock` or `offline`, prepare the fallback flow in §3.3.
- [ ] `docker compose up -d --build` from the repo root; `docker compose ps` shows `db`, `app`, `web` healthy and `mailpit` up.
- [ ] Web on `http://localhost:3000`, Mailpit on `http://localhost:8025`.
- [ ] Accounts in §2 created, e-mails verified through Mailpit, `moderator` role set, each signed in in its own browser profile.
- [ ] Fixture catalogue applied for `planner`; `backup-recipe` published and reviewed; one draft and one ready recipe for `author`.
- [ ] Smoke the path once: search, `/recipes/:id` (090 panel state, allergens and 080 bookmark), `/admin/moderation`, planner result or fallback, weekly import preview, online tick and reload, `/saved`, “Bắt đầu nấu” → `/cooking/:id`, and review submission.
- [ ] Dự's fallback screenshots open in a separate window.
- [ ] Notifications off, zoom 125 %, browser autofill cleared of real data.

## 5. Rehearsal Log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Planned dates follow the SCRUM-111 plan. The official demo date is still awaiting TA confirmation, so rehearsal 3 has no fixed date yet. Fill each row after the team runs the rehearsal; leave it blank until then.

*Note on supporting stack checks (not team rehearsals):* single-operator Compose walkthroughs exist on `main` — Hưng's post-Standup 02 manual walkthrough on `2497a01` ([`scrum-114-demo-results-2026-12-11.md`](scrum-114-demo-results-2026-12-11.md)) and Dự's RC Compose smoke/media retest on `d23df10` ([`scrum-101-rc-compose-2026-12-13.md`](../../../test/scrum-101-rc-compose-2026-12-13.md)). They verify stack readiness but do not replace the three timed team rehearsals below.

| # | Planned date | Actual date | Build (SHA/tag) | Duration | Issues found | Owner / fix | Present |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | 10/12/2026 | | | | | | |
| 2 | 12/12/2026 (intended submission package) | | | | | | |
| 3 | Evening before the official demo (date TBC with TA) | | | | | | |
