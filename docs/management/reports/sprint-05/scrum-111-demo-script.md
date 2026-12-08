# SCRUM-111 — Final Demo Script and Rehearsal Plan

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

**Date:** 08/12/2026 (UTC+7). **Status:** draft script; rehearsals not yet run. **Baseline:** `main @ d580fbb`.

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
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Each account is signed in ahead of time in its **own browser profile** (separate cookies), so switching roles is one window switch, not a sign-in. Use synthetic addresses only (`@pa5-fixture.invalid` or `@review.local`); no real e-mail or live API key appears on screen.

| Alias | Role | State before the demo | Used in |
| --- | --- | --- | --- |
| `author` | MEMBER, e-mail verified (via Mailpit) | One draft recipe already saved; one complete recipe ready to submit | 2 |
| `moderator` | ADMIN (bootstrap via `WIKICOOK_BOOTSTRAP_ADMIN_*`) or MODERATOR promoted in `/admin/users` | Signed in on `/admin/moderation` | 2, 4 |
| `planner` | MEMBER with dietary profile | Fixture catalogue from [`scrum-103-catalog.sql`](../../../test/fixtures/scrum-103-catalog.sql) (`variant=base`, `apply=true` on the demo volume only): vegetarian, peanut allergy, excludes cilantro, one manual Monday lunch in next week | 3 |
| `cook` | MEMBER, not the author of the demo recipe | No review yet on the demo recipe | 4 |
| `backup-recipe` | Published recipe | Already approved, searchable, has one review; used if the live submit/approve chain fails | 2, 4 |

Fallback AI/nutrition fixtures are prepared by **Dự**: the stack runs with `WIKICOOK_AI_MODE=mock` by default, so AI planning returns deterministic output without a key. Dự keeps screenshots of a successful AI plan (and of the 090 nutrition panel if PR #143 is merged) as the last-resort fallback.

## 3. Segments
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Routes below were checked against `src/frontend/src/app/routes.tsx` on `main @ d580fbb`. Items marked **[if merged]** depend on an open PR; if it is not on the demo build, skip the step and use the stated fallback.

### 3.1. Intro — Hưng (1:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

- **Screens:** `/` (Home, guest window) → type a keyword → `/search?…`.
- **Talking points:** the problem (Vietnamese home cooks: find, plan, shop, cook in one place); the team and roles; the story the demo follows: *a recipe is contributed, moderated, planned into a week, shopped for, cooked and reviewed*.
- **Fixture:** guest window; catalogue has published recipes.
- **Fallback:** if search returns nothing, say so and move on; the segment is narrative.

### 3.2. Contribution & Moderation — Hưng / Duy / Chung (3:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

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
| 4 | UC-020-01 Search Recipes by Keyword, BF 2, 7, 9 | Current build; full detail page (UC-020-06) only if PR #119 merged |

- **Talking points:** drafts autosave for any active member; submission requires a verified e-mail; only MODERATOR+ reaches `/admin` (role guard); approval publishes and reindexes search (`RecipePublishedEvent`).
- **Fallback:** submit fails or e-mail not verified → show the pre-verified `author` and the already pending item; approval or search reindex fails → open `backup-recipe` from search. Mailpit down → skip the verification remark.
- **Risk:** on `main`, `/recipes/:id` is the 070 reviews page (title + reviews), **not** a full recipe detail page; the detail page is in draft PR #119. Do not promise ingredients/steps on that page.

### 3.3. Meal Preparation — Hiển / Dự / Duy (4:00)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Driver: **Dự** (`planner`). Hiển and Duy narrate.

1. `/profile/dietary` → show vegetarian, peanut allergy, excluded cilantro (10 s).
2. `/meal-planner` → next week → show the manual Monday lunch (030).
3. Open the AI planner → Mon–Wed breakfast, 30 min, 3 servings → generate → review suggestions/swaps → save (031 US1–US7).
4. `/shopping-list` → show the checklist, add a custom item, tick items (040, works offline).
5. **[if merged — PR #143, 090]** nutrition per serving and allergen warning on a planned recipe.

| Demo step | Use case and basic-flow steps shown | Coverage |
| --- | --- | --- |
| 1 | UC-011-05 Apply Dietary Hard Rules (the profile it reads), narrated | Current build |
| 2 | UC-030-01 Fill Meal Plan Slots, BF 1–3, 11 (slot filled in advance) | Current build |
| 3 | UC-031-01 Generate AI Weekly Meal Plan, BF 1–5, 8, 14; UC-031-02 Review, Adjust & Confirm, BF 1–2, 4, 6 | Current build (`mock` AI); fallback-only if the AI errors |
| — | UC-031-02 BF 7 (hand to shopping list) → UC-040-02 | Only if PR #119 merged; otherwise omitted |
| 4 | UC-040-01 Manage Active Shopping List, BF 1–6 | Current build |
| 5 | 090 nutrition (UC-090-01) | Conditional on PR #143; fallback-only (screenshot) otherwise |

- **Talking points:** dietary constraints are enforced before the LLM is called; AI has a daily cap and a mock/offline mode; the shopping list is offline-first.
- **Fallback:** AI timeout or error → say "the planner degrades gracefully", show the error state for 5 s, then switch to `WIKICOOK_AI_MODE=mock` stack or Dự's screenshot; network down → the shopping list still works offline, show that instead.
- **Risks:** the "Đi chợ" button in the planner targets `/shopping-list/import`, which on `main` only **redirects to `/shopping-list`** (import page is in PR #119). Do not claim "import from plan" unless #119 is merged; say the list is shared with the plan's dishes later. 090 nutrition is **not on main** (PR #143 open): skip step 5 and, if asked, show Dự's screenshot.

### 3.4. Cooking & Feedback — Hưng / Duy / Chung (3:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Driver: **Hưng** (`cook`), then **Chung** (`moderator`). Duy narrates.

1. `/recipes/:id` of the recipe approved in 3.2 → "Bắt đầu nấu" → `/cooking/:id` → step through the steps and start a timer (050). **[if merged — PR #150]**; without it, open `/cooking/101` by URL.
2. `/recipes/:id` of the demo recipe → write a review with a Cooksnap photo (070).
3. As a second member, report the review → `moderator`: `/admin/reports` → `/admin/reports/:id` → resolve; rating summary updates.
4. **[if merged — PR #134, 080]** bookmark the recipe and add it to a collection; "Đã lưu" in the nav has no route on `main`.

| Demo step | Use case and basic-flow steps shown | Coverage |
| --- | --- | --- |
| 1 | UC-050-01 Launch Cooking Mode, BF 1, 5 (BF 2–4 full screen / wake lock depend on the browser, narrated) | BF 1 from the recipe page only if PR #150 merged; otherwise BF 5 by URL on bundled data |
| 2 | UC-070-01 Rate & Review Recipe, BF 1–6, 11; UC-070-02 Upload Cooksnap Photos, BF 1, 4–5, 7 | Current build; review without photo is the fallback |
| 3 | UC-070-05 Report Review, BF 1–4, 9; UC-100-02 Process Content Reports, BF 1, 3–6, 8 | Current build |
| 4 | 080 bookmarks (UC-080-01) | Conditional on PR #134; omitted otherwise |

- **Talking points:** cooking mode keeps timers and progress if you leave the page; reviews are public, writing needs sign-in, authors cannot review their own recipe; reports flow back to moderation and recompute the rating.
- **Fallback:** photo upload fails → submit the review without a photo; report resolution fails → show `/admin/reports` list and `backup-recipe`'s existing review.
- **Risks:** on `main`, Cooking Mode has **no entry button** from a recipe and reads recipes from a bundled frontend list (IDs `6`, `7`, `9`, `101`), not from the API, so a recipe approved in 3.2 cannot be cooked. PR #150 fixes both; until it merges, open it by URL. Bookmarks/collections are **not on main** (PR #134 open): skip step 4.

### 3.5. Technical Overview — Hiển (2:30)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

- **Screens:** slides or [`architecture.md`](../../../analysis-and-design/architecture.md) C4 diagrams; one terminal showing `docker compose ps`.
- **Talking points:** React + Vite frontend, Spring Boot modular backend (`wikicook-app`, `wikicook-ai`, `wikicook-db`), PostgreSQL 16 + pgvector, Flyway; Compose stack (db, app, web, Mailpit); Spec Kit flow (spec → plan → tasks → implement) and traceability; tests and CI.
- **Fallback:** projector issue → PDF export of the architecture document.

## 4. Pre-Demo Checklist
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Owner: Dự (stack), Duy (accounts/script). Finish at least 30 minutes before the slot.

- [ ] Check out the demo tag/commit; record its SHA here: `________`. Note which of PR #119 / #134 / #143 are merged and strike the matching **[if merged]** steps.
- [ ] `src/backend/.env` from `.env.example`; `WIKICOOK_EMAIL_HASH_KEY` and bootstrap admin set; `WIKICOOK_AI_MODE=mock` (or `live` with the key loaded from a local file, never shown on screen).
- [ ] `docker compose up -d --build` from the repo root; `docker compose ps` shows `db`, `app`, `web` healthy and `mailpit` up.
- [ ] Web on `http://localhost:3000`, Mailpit on `http://localhost:8025`.
- [ ] Accounts in §2 created, e-mails verified through Mailpit, `moderator` role set, each signed in in its own browser profile.
- [ ] Fixture catalogue applied for `planner`; `backup-recipe` published and reviewed; one draft and one ready recipe for `author`.
- [ ] Smoke the path once: search, `/admin/moderation`, AI plan (mock), `/shopping-list`, `/cooking/101`, review submit.
- [ ] Dự's fallback screenshots open in a separate window.
- [ ] Notifications off, zoom 125 %, browser autofill cleared of real data.

## 5. Rehearsal Log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Planned dates follow the SCRUM-111 plan. The official demo date is still awaiting TA confirmation, so rehearsal 3 has no fixed date yet. Fill each row after the rehearsal; leave it blank until then.

| # | Planned date | Actual date | Build (SHA/tag) | Duration | Issues found | Owner / fix | Present |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | 10/12/2026 | | | | | | |
| 2 | 12/12/2026 (intended submission package) | | | | | | |
| 3 | Evening before the official demo (date TBC with TA) | | | | | | |
