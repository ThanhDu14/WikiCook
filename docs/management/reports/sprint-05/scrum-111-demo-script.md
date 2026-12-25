# SCRUM-111 — Final Demo Script and Rehearsal Plan

*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06)*

**25/12/2026 (UTC+7)** · [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101?focusedCommentId=10176) records the untagged candidate `f9ed936c7d8432be5c350d7b4ce7acf8ed57d3de`. Use this SHA for both timed runs. [Two automated checks](../../../test/scrum-101-rc1-d1-d10-check-2026-12-25.md) each passed 9/10 steps on one machine. D9 lacked nutrition figures. Team rehearsals, presentation assignments and sign-off remain open.

[SCRUM-111](https://wikicook.atlassian.net/browse/SCRUM-111) asks for the final demo script, presenter assignments and three rehearsals. The demo is a **live demo on the product** (no slides required). All five members (Hưng, Duy, Chung, Hiển, Dự) must present at least one part. The demo date and slot still have to be confirmed with the TA.

## 1. Run Sheet (15:00)
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

| # | Segment | Steps | Content | Presenter(s) | Driver (mouse) | Timebox | Clock at end |
| --- | --- | --- | --- | --- | --- | ---: | ---: |
| 1 | Giới thiệu và tài khoản | D1 | Problem, users, solution; register, access control, lockout, dietary profile | TBD | TBD | 2:15 | 2:15 |
| 2 | Đăng và duyệt công thức | D6, D10 | Prepared draft + cover, submit (`PENDING`); moderator approves; guest finds it | TBD | TBD | 2:45 | 5:00 |
| 3 | Tìm món, lên thực đơn và đi chợ | D2, D9, D8, D3, D4 | Ingredient search with filters, allergen warning + nutrition, collection, 7-day plan with one swap, shopping list scaled and ticked | TBD | TBD | 4:15 | 9:15 |
| 4 | Nấu ăn và phản hồi | D5, D7, D10 | Cooking Mode by keyboard and voice, two timers, review with Cooksnap, report, moderator hides | TBD | TBD | 3:15 | 12:30 |
| 5 | Tổng quan kỹ thuật | — | Stack, C4 flow UI → backend → DB, one requirement traced spec → implementation → test | TBD | TBD | 2:30 | 15:00 |

The timeboxes changed on 25/12 to make room for D1, D2, D3 and D5 (before: 1:30, 3:30, 4:00, 3:30, 2:30). **The team has to confirm them**; see §1.1.

**Recorder / timekeeper:** TBD (someone not presenting in the current segment; shows a 30-second warning).

Rules:
- Every member presents at least one segment; check the five names off before rehearsal 1: Hưng ☐ Duy ☐ Chung ☐ Hiển ☐ Dự ☐.
- One driver per segment owns the mouse; the others talk.
- If a step fails, switch to its fallback at once; do not debug live.

### 1.1. D1–D10 coverage and the time clash

D1–D10 are defined in [Project Plan §4.4.5](../../project-plan.md). The times are **planning estimates, not measurements**; replace them after rehearsal 1.

| Step | Where | Everything live | In the 15:00 script | Shortened or moved to backup |
| --- | --- | ---: | ---: | --- |
| Introduction | §3.1 | 1:30 | 1:00 | Shorter talk |
| D1 Account, access, lockout | §3.1 | 2:00 | 1:15 | Profile is shown, not filled in live |
| D6 Write and submit | §3.2 steps 1–4 | 2:45 | 1:45 | Text is prepared in a draft; cover, save and submit are live |
| D10 Approve, then guest opens it | §3.2 steps 5–6 | 1:00 | 1:00 | — |
| D2 Search and filter | §3.3 step 1 | 0:45 | 0:35 | Only `planner` searches |
| D9 Allergens and nutrition | §3.3 step 2 | 0:25 | 0:25 | — |
| D8 Collection | §3.3 step 3 | 0:25 | 0:25 | — |
| D3 7-day plan, swap, offline | §3.3 steps 5–6 | 2:30 | 1:10 | Switching the AI mode on stage (it recreates the `app` container) |
| D4 Shopping list | §3.3 steps 4, 7–8 | 1:40 | 1:40 | — |
| D5 Cooking Mode | §3.4 step 1 | 1:30 | 1:15 | Read-aloud, font size, ingredient drawer |
| D7 Review and Cooksnap | §3.4 step 2 | 0:45 | 0:45 | — |
| D10 Report and hide | §3.4 steps 3–5 | 1:15 | 1:15 | — |
| Technical overview | §3.5 | 2:30 | 2:30 | — |
| **Total** | | **19:00** | **15:00** | **4:00 over if nothing is cut; no reserve in the 15:00 version** |

**Questions for the team** (decide before rehearsal 1):

1. Accept the shortened version above? The recommendation is yes.
2. D3 `offline`: recommended is to run rehearsal 2 fully with `WIKICOOK_AI_MODE=offline` and record it as the backup video, and only say on stage that the mode exists. If the demo itself runs in `offline`, D3 is covered without extra time.
3. Reserve: Hưng suggested 1:00. If rehearsal 1 passes 14:30, the first cuts are D8 (−0:25, use a screenshot) and the live registration in D1 (−0:30, start from the verified page).
4. D1 wording: the plan says a guest gets HTTP `403`. The app returns **`401`** to a guest and `403` to a signed-in member without the role. Correct the plan, or keep it and explain?
5. D1 wording: the plan has a "≤ 600 kcal" profile. The dietary profile has no calorie limit; calories are only a search filter.

**Proposed presenters — a proposal only, not agreed.** Based on who wrote most of each part in the Git history: D1 and segment 5 Hiển; introduction, D2, D4, D7 Duy; D6, D5 Hưng; D10 Chung; D9, D8, D3 Dự. The run sheet stays TBD until the team decides.

## 2. Environment, Accounts and Data
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

### 2.1. Stack and data

1. `src/backend/.env` from `.env.example`: set `POSTGRES_PASSWORD`, `WIKICOOK_JWT_SECRET`, `WIKICOOK_EMAIL_HASH_KEY`, `WIKICOOK_BOOTSTRAP_ADMIN_EMAIL` / `_PASSWORD` (synthetic address).
2. AI mode (`WIKICOOK_AI_MODE`):
   - `live` + `WIKICOOK_AI_API_KEY` (Gemini, model `gemini-3.5-flash-lite`) is needed to generate a **real AI meal plan** or a new provider estimate (090). The nutrition panel reads stored estimates. Check remaining provider quota the day before; keep the key off screen.
   - **No key or no quota:** set `WIKICOOK_AI_MODE=offline`. The planner then always returns an automatic draft with the notice “Tạo tự động, không dùng AI” (`AUTO_NO_AI`, `GenerationService`). Check each dish against the profile before saving. In `live`, a provider error or timeout falls back to the same notice; the daily cap shows “AI đã hết lượt hôm nay”. The default `mock` sends no provider call; its empty answer also ends in the automatic draft. Nutrition shows “Chưa có số liệu dinh dưỡng” if there is no visible estimate; allergens do **not** need AI (they come from the ingredient catalogue).
   - Each member may generate at most 5 AI plans per 60 minutes (“Còn n/5 lượt tạo trong 60 phút.”); automatic drafts do not count. Do not use the `planner` account for practice runs in the hour before the demo.
   - Changing the mode needs `docker compose up -d app` after editing `.env`. Do it before the demo, never on stage.
3. `docker compose up -d --build` from the repo root (db, app, web, mailpit). Web: `http://localhost:3000`, Mailpit: `http://localhost:8025`.
4. Recipe catalogue: put the team's scraped file (not in git, `data/` is git-ignored) at `tools/angingon-scraper/data/recipes.jsonl`, then `bash tools/angingon-scraper/import.sh` (after the app started once so Flyway applied all migrations). Then **rebuild the search index** with step 4 of the [standby machine guide](../../../test/standby-machine-guide.md); without it every search returns 0 results.
5. For a fresh catalogue, load embeddings with `bash tools/angingon-scraper/import-embeddings.sh [embeddings.csv.gz]` on main. When using a restored copy, check counts first and skip both imports if the data is present.
6. Allergen mapping: check the copied catalogue first. If the mapping is missing, work only on the disposable copy. Map every name that contains đậu phộng with step 5 of the [standby machine guide](../../../test/standby-machine-guide.md); mapping only “Đậu phộng” in `/admin/taxonomy` leaves dishes with “Đậu phộng rang” visible. Pick one published recipe containing đậu phộng as the **allergen recipe** and note its id.
7. Aisles: imported ingredients have no aisle and fall under “Đồ dùng khác”. As `admin`, open `/admin/taxonomy` → tab “Nguyên liệu” → “Sửa” → “Quầy siêu thị” for at least Cà rốt and Gạo, with two different aisles, so D4 has something to show.
8. Optional, isolated **empty** volume only (it refuses to run when any recipe is `PUBLISHED`, so run it before creating `backup-recipe`, never with the team catalogue): [`scrum-103-catalog.sql`](../../../test/fixtures/scrum-103-catalog.sql) (`confirm_disposable=YES`, `fixture_user_id=<planner id>`, `variant=base`, `apply=true`) creates synthetic recipes, a peanut allergy and a manual Monday lunch for `planner`. Do not run it on a database with real data.
9. Save a clean copy of the database and restore it before every run: step 7 of the [standby machine guide](../../../test/standby-machine-guide.md).

### 2.2. Accounts (synthetic only)

Each account is signed in ahead of time in its **own browser profile**. Use only `@review.local` addresses; no real e-mail or key appears on screen. Verify every member account through Mailpit (submitting a recipe, writing a review and uploading Cooksnap need a verified e-mail).

| Alias | Suggested address | Role | State before the demo | Used in |
| --- | --- | --- | --- | --- |
| `admin` | `admin@review.local` | ADMIN (bootstrap) | Used only for setup (taxonomy, role change; the role change asks for the admin password again) | prep |
| `newcomer` | `moi@review.local` | none yet | **Must not exist.** Registered live; `/register` open | 1 |
| `locked` | `khoa@review.local` | MEMBER, verified | Signed out, no failed sign-in in the last 15 minutes; used only for the lockout | 1 |
| `moderator` | `mod@review.local` | MODERATOR (promoted in `/admin/users`) | Signed in; `/admin/moderation` open | 2, 4 |
| `author` | `author@review.local` | MEMBER, verified | Nothing pending; one complete draft without a cover (§3.2); one JPEG/PNG cover (≤ 5 MB) on the desktop | 2 |
| `guest` | — | not signed in | Private window on `/` | 1, 2 |
| `planner` | `planner@review.local` | MEMBER, verified | Dietary profile: “Dị ứng” Đậu phộng, “Nguyên liệu không ăn” ngò, “Số người ăn” 3, “Chế độ ăn” Không ràng buộc; next week empty; no shopping list | 1, 3, 4 (reporter) |
| `cook` | `cook@review.local` | MEMBER, verified, not the author | No review on the demo recipe; one food photo on the desktop | 1, 4 |
| `backup-recipe` | — | Published recipe with a step timer and one existing review | Fallback for 2 and 4; note its id | 2, 4 |
| `pending-recipe` | — | Recipe of another member, already `PENDING` | Fallback when submitting fails | 2 |

“Chế độ ăn” is no longer vegetarian: the imported catalogue has almost no classified ingredients, so “Món chay” leaves only 4 dishes and a 7-day plan ends in “Chỉ tìm được n món phù hợp”.

### 2.3. Windows, in the order they are used

The driver of the segment changes windows. One browser profile per account; Chrome, because voice control needs its speech recognition.

| # | Window | Open tabs, left to right |
| --- | --- | --- |
| 1 | `guest` (private) | `/`, `/register`, Mailpit |
| 2 | `locked` (second private browser or profile) | `/login` with the e-mail filled in |
| 3 | `cook` | `/` |
| 4 | `planner` | `/profile/dietary`, `/`, allergen recipe |
| 5 | `author` | `/me/recipes` |
| 6 | `moderator` | `/admin/moderation`, `/admin/reports` |
| 7 | IDE and terminal | Files of §3.5, `docker compose ps` |

## 3. Segments
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

The [18 December check](scrum-111-pre-rc-2026-12-18.md) covered an earlier version of §§3.2–3.4 in Chromium on `775b976`. The steps below were checked in code on the candidate and still need a run on it. The time column is a target, not a measurement.

### 3.1. Giới thiệu và tài khoản (2:15) — presenter(s) TBD

- **Talk (1:00), `guest` window on `/`:** the problem (Vietnamese home cooks find recipes in one place, plan meals in another, write shopping lists on paper, and cannot tell which recipes are safe for their allergies); the users (guest, member/home cook, recipe author, moderator/admin); how WikiCook solves it: one flow from *contribute → moderate → find → plan → shop → cook → review*, with profile warnings based on catalogue data. Name the five members and which part each presents.

| Step | Time | Account | Click path | Expected result |
| --- | ---: | --- | --- | --- |
| 1 (D1) | 0:30 | `newcomer` | `/register` → Tên hiển thị, Email, Mật khẩu, Nhập lại mật khẩu → “Tạo tài khoản” → Mailpit → open the link in the mail | “Kiểm tra hộp thư”, then “Email đã được xác minh” |
| 2 (D1) | 0:15 | `guest`, then `cook` | `guest`: “Viết công thức”. `cook`: open `/admin` | Guest lands on the sign-in page with “Đăng nhập để tiếp tục”. Member sees “Bạn không có quyền xem trang này” |
| 3 (D1) | 0:20 | `locked` | `/login` → wrong password five times (the field empties after each try) | Tries 1–4: “Email hoặc mật khẩu không đúng” and “Sai 5 lần liên tiếp, tài khoản sẽ tạm khóa 15 phút.” Try 5: “Không thể đăng nhập”, “Đăng nhập tạm khóa đến …” |
| 4 (D1) | 0:10 | `planner` | `/profile/dietary` (show, do not edit) | “Dị ứng” Đậu phộng, “Nguyên liệu không ăn” ngò |

- **Use cases:** UC-010-01 Register Account & Verify Email; UC-010-02 Sign In (AF 2.3 lockout); UC-011-01 Set Up Dietary Profile.
- **Say it correctly:** a guest is unauthenticated, so the API answers `401`; `403` (`ACCESS_DENIED`) is for a signed-in member without the role. The lock is `423 ACCOUNT_LOCKED`: five failures in a row within 15 minutes, for 15 minutes, and a locked member also gets an e-mail. To show the guest code: `curl -s -o /dev/null -w "%{http_code}" -X POST http://localhost:3000/api/v1/recipes` prints `401`.
- **Fallback:** mail does not arrive → continue with the accounts that are already verified. “Email này đã được đăng ký.” → the database was not restored; use another `@review.local` name. Lockout does not appear → show the hint on the sign-in page and go on. Stack down → start segment 5 while it restarts.

### 3.2. Đăng và duyệt công thức (2:45) — presenter(s) TBD

**Prepared draft of `author`:** a unique title containing “cơm cà rốt”, Mô tả ngắn, Ẩm thực, Danh mục, Độ khó Dễ, Khẩu phần 2, Sơ chế 5 and Nấu 15 minutes; existing Cà rốt 100 g and Gạo 150 g; two steps, “Phút hẹn giờ” 1 on step 2; no cover, no video.

| Step | Time | Account | Click path | Expected result |
| --- | ---: | --- | --- | --- |
| 1 (D6) | 0:25 | `author` | “Công thức của tôi” (`/me/recipes`, opens on “Bản nháp”) → “Tiếp tục chỉnh sửa” → “Thông tin chung” → “Thêm ảnh bìa” | Cover preview shown |
| 2 (D6) | 0:15 | `author` | “Lưu nháp” → reload | “Đã lưu lúc …”; the draft and cover are still there at `/recipes/:id/edit` |
| 3 (D6) | 0:40 | `author` | “Tiếp” through “Nguyên liệu”, “Dụng cụ”, “Các bước” (point at the timer), “Video” to “Xem lại” | Two ingredients, two steps, one timer; nothing listed under “Thông tin cần kiểm tra” |
| 4 (D6) | 0:25 | `author` | “Gửi duyệt” → “Xác nhận gửi duyệt” → “Công thức của tôi” → tab “Chờ duyệt” (`/me/recipes?status=PENDING`) | “Công thức đã được gửi duyệt.”; read-only, listed as “Chờ duyệt” |
| 5 (D10) | 0:30 | `moderator` | `/admin` → sidebar “Hàng đợi duyệt” (`/admin/moderation`) → row → “Xem chi tiết” (`/admin/moderation/:id`) → “Duyệt và đăng” | Item leaves the queue; recipe is `PUBLISHED` |
| 6 | 0:30 | `guest` | `/` → Home search box → type the recipe title → Enter (`/search?q=…`) → open the card (`/recipes/:id`) | Full detail: cover, ingredients, steps, reviews section |

- **Use cases:** UC-060-01 Create Recipe with Wizard & Submit; UC-060-02 Save & Resume Draft; UC-100-01 Moderate Recipe Submission; UC-020-01 Search Recipes by Keyword; UC-020-06 View Recipe Detail.
- **Talking points:** drafts autosave and survive going offline (“Ngoại tuyến — đã lưu trên máy này”); submitting needs a verified e-mail; only MODERATOR+ reaches `/admin` (`RequireRole`); a moderator cannot approve their own recipe; approval publishes and reindexes search, so the guest sees it at once.
- **Fallback:** cover upload fails → “Thử tải lại ảnh bìa”, then the spare photo (a recipe without a cover cannot be submitted); submit fails → approve `pending-recipe` instead; approval or search fails → open `backup-recipe` by its id.

### 3.3. Tìm món, lên thực đơn và đi chợ (4:15) — presenter(s) TBD

All steps as `planner`.

| Step | Time | Click path | Expected result |
| --- | ---: | --- | --- |
| 1 (D2) | 0:35 | `/` → type “trứng, cà chua” → Enter → “Bộ lọc”: “Thời gian” = “Dưới 30 phút”, “Độ khó” = “Dễ” | “n công thức cho “trứng, cà chua””; both filters appear as chips; every card shows ≤ 30 phút. With a conflicting result: “Đã ẩn n món theo hồ sơ ăn uống” |
| 2 (D9) | 0:25 | Allergen recipe tab (`/recipes/:id`) | “Chất gây dị ứng” lists Đậu phộng with “Có trong hồ sơ dị ứng của bạn”. In the nutrition panel verify kcal, Đạm, Tinh bột and Chất béo **per serving** and the AI badge. Record a missing or pending estimate as an incomplete D9 step. |
| 3 (D8) | 0:25 | Recipe of §3.2 → “Lưu công thức” → “Lưu vào bộ sưu tập” → “Tạo bộ sưu tập mới” (“Thử cuối tuần”) → “Tạo” → “Xong” → top bar “Đã lưu” (`/saved`) → the collection (`/saved/:id`) → reload | Recipe is still in the new collection |
| 4 (D4) | 0:25 | “Thực đơn” → “Tuần sau” → T2, Sáng → “Thêm món” → search the recipe of §3.2 → “Chọn” | Saved at once; the card shows “20 phút · 3 phần” |
| 5 (D3) | 0:50 | “Tạo bằng AI” → keep T2–CN, keep only “Tối”, 3 người, “Không giới hạn” → “Tạo thực đơn” | “7 món mới” and the title “Bản nháp AI · chưa lưu” or “Tạo tự động, không dùng AI”. Say which one it is |
| 6 (D3) | 0:20 | Click one draft dish → “Đổi món” → “Chọn” on another dish → “Lưu thực đơn” | The dish changes, the plan is saved and “Nhập từ thực đơn tuần” opens by itself |
| 7 (D4) | 0:45 | In the dialog: check the week, “8 món trong tuần” and the serving counts → press “+” of the §3.2 recipe six times (+0.5 each), 3 to 6 người → “Nhập nguyên liệu” | In the preview Cà rốt grows by 150 g (150 → 300 g for this dish) and Gạo by 225 g (225 → 450 g). Other dishes may add to the same rows |
| 8 (D4) | 0:30 | “Theo món”: tick one item → wait until “Đang lưu trạng thái đã mua…” disappears → “Đi chợ (gộp theo quầy)” → tick one more → reload | “Đã mua 2/n món” after the reload; the dish still says “6 người”; the weekly plan still says 3 phần |

- **Use cases:** UC-020-01 Search by Keyword; UC-020-02 Filter Search Results; UC-020-03 Hide Recipes Conflicting with Dietary Profile; UC-011-05 Apply Dietary Hard Rules; UC-090-01 Nutrition per Serving; UC-090-04 Allergen Warnings; UC-080-01 Save Recipe; UC-080-02 Add Recipe to Collections; UC-080-04 Browse Collections; UC-031-01 Generate AI Weekly Meal Plan; UC-031-02 Review, Adjust & Confirm (BF7) → UC-040-02 AF 2.1 Import from Meal Plan; UC-031-04 Backup Draft without AI; UC-040-01 Manage Active Shopping List; UC-040-03 Checklist & Aisle Organization.
- **Say it correctly:**
  - D2 is a keyword search over names, ingredients and descriptions. It returns recipes with **any** of the words, best match first; it is not a “what is in my fridge” filter (UC-020-05 is planned only).
  - D3 `offline`: there is no error message. The app returns an automatic draft with “Tạo tự động, không dùng AI”, and adding dishes by hand still works. Pulling the network cable is different: the calendar is replaced by “Cần kết nối mạng”.
  - D4: the list can be ticked **by dish** (“Theo món”, the default) and **by aisle** (“Đi chợ (gộp theo quầy)”). Aisles are only as good as the catalogue (§2.1 item 7).
  - A tick needs the server: when saving fails the tick is undone. Do not promise an offline shopping list.
  - Allergen warnings come from ingredient mappings, not from AI. The nutrition figures are AI estimates.
- **Fallback:**
  - “Chỉ tìm được n món phù hợp” → “Nới điều kiện” → raise or untick “Tối đa”, or select fewer days. Any other generation error → “Hủy”, continue with the manual dish of step 4 and click “Đi chợ”.
  - A draft dish conflicts with the profile → say so, “Đổi món” or “Bỏ nháp”. Never present an unsuitable draft as a match.
  - Some dishes skipped on saving → the bar “Đã lưu n món vào thực đơn tuần · n món bị bỏ qua” appears instead of the dialog → “Xem danh sách đi chợ” (visible for 10 seconds) or the week’s “Đi chợ” button.
  - “Danh sách hiện tại đã có món” in the dialog → the database was not restored; choose “Lưu danh sách cũ vào lịch sử và bắt đầu danh sách mới”.

### 3.4. Nấu ăn và phản hồi (3:15) — presenter(s) TBD

| Step | Time | Account | Click path | Expected result |
| --- | ---: | --- | --- | --- |
| 1 (D5) | 1:15 | `cook` | Follow the list below the table | Two countdowns run at the same time; finishing returns to `/recipes/:id` with “Chúc mừng bạn đã hoàn thành món ăn!” |
| 2 (D7) | 0:45 | `cook` | Dialog “Bạn vừa nấu xong …” → “Viết đánh giá & Chụp Cooksnap” → stars, “Nhận xét” (≥ 10 ký tự), “Ảnh Cooksnap” → “Thêm ảnh” → “Gửi đánh giá” | “Đã gửi đánh giá. Cảm ơn bạn đã chia sẻ!”; count and average change |
| 3 (D10) | 0:20 | `planner` (another account) | Same recipe → another member’s review card → “Báo cáo” → dialog “Báo cáo đánh giá”: “Lý do báo cáo” = Spam / quảng cáo → “Gửi báo cáo” | “Cảm ơn bạn đã báo cáo. Chúng tôi sẽ xem xét.” One report does not change the rating |
| 4 (D10) | 0:35 | `moderator` | `/admin` → “Xử lý báo cáo” (`/admin/reports`) → row → “Xem” (`/admin/reports/:id`) → “Xử lý” = “Ẩn nội dung”, “Ghi chú xử lý / lý do” → “Xác nhận xử lý” | The app returns to `/admin/reports`. The resolved report leaves the open queue. With no other reports, “Không có báo cáo mở” appears. Check the public result in step 5. |
| 5 (D10) | 0:20 | `guest` or `cook` | Reload `/recipes/:id` | The review is no longer listed and the average/count are recomputed (hidden reviews are excluded: `ReviewStatus.HIDDEN`) |

**Step 1 in detail (D5):**

1. Open the recipe of §3.2 → “Bắt đầu nấu”. The browser goes full screen.
2. **Keyboard first:** → moves to “Bước 2 / 2”, ← goes back, Space goes forward. The keys do nothing while a button or field has the focus; click an empty area if they stop working.
3. On step 2 press “1 phút (Theo công thức)”. The first timer starts at once.
4. **Voice:** press 🎤 (“Bật nhận diện giọng nói”) and say “hẹn giờ hai mươi giây”. The dialog “Thêm bộ đếm giờ mới” opens with the time filled in → “Bắt đầu”. The second timer now runs next to the first.
5. **Voice navigation:** press 🎤 again (it switches off when the dialog opens) and say “bước trước”, then “tiếp theo”.
6. When the short timer rings, click once anywhere: that click only stops the alarm. Then “Xóa” the one-minute timer → “Hoàn thành nấu ăn”.

- **Use cases:** UC-050-01 Launch Cooking Mode; UC-050-02 Step Navigation; UC-050-03 Concurrent Timers; UC-050-04 Voice Navigation; UC-070-06 Post-Cooking Review Prompt; UC-070-01 Rate & Review Recipe; UC-070-02 Upload Cooksnap Photos; UC-070-05 Report Review; UC-100-02 Process Content Reports.
- **Talking points:** cooking mode keeps progress and timers if you leave the page (“Tiếp tục phiên nấu ăn?”); authors cannot review their own recipe; reports go to a moderation queue and every action is audited (`/admin/audit-logs` opens for an administrator only, not for `moderator`).
- **Voice needs** Chrome, the microphone permission (allow it for `localhost:3000` beforehand) and the Internet; it stops by itself after 30 seconds of silence.
- **Fallback:** “Không rõ khẩu lệnh” twice, or the 🎤 button is disabled → use the arrow keys, and “+ Thêm hẹn giờ” → Giây 20 → “Bắt đầu” for the second timer. Finished while a timer still runs → “Hủy tất cả và thoát” goes back to the recipe **without** the invitation; use “Viết đánh giá” in “Đánh giá và Cooksnap”. Cooking Mode does not open → `/cooking/<id of backup-recipe>`. Photo upload fails → submit without photo; report/hide fails → show `/admin/reports` and the existing review of `backup-recipe`.

### 3.5. Tổng quan kỹ thuật (2:30) — presenter TBD

- **Spoken text and tab order:** [architecture talk](scrum-111-architecture-talk.md) by Hiển (2:30, not timed yet).
- **Screens:** [`architecture.md`](../../../analysis-and-design/architecture.md) §3 (stack) and §4 (C4 Level 2), or [`architecture-diagram.html`](../../../analysis-and-design/architecture-diagram.html); one terminal with `docker compose ps`; the files below open in the IDE.
- **Stack (≈ 40 s):** React 18 + Vite + TypeScript; Spring Boot 3.5 on Java 21, modular backend (`wikicook-app`, `wikicook-ai`, `wikicook-db`); PostgreSQL 16 + pgvector, Flyway migrations; Gemini via `wikicook-ai`; Docker Compose (db, app, web, mailpit).
- **C4 flow (≈ 40 s):** browser → `web` (SPA, port 3000) → REST `/api/v1/**` → `app` (Spring Boot, port 8080, feature modules) → PostgreSQL; `app` → Gemini for AI planner and nutrition; `app` → SMTP (Mailpit) for verification mail.
- **One requirement traced (≈ 70 s), the hide action just shown in 3.4:**
  1. Spec: [`specs/100-admin-moderation/spec.md`](../../../../specs/100-admin-moderation/spec.md) **FR-009** (Hide Content / Delete Content / Warn User / Dismiss).
  2. Plan/tasks: [`specs/100-admin-moderation/tasks.md`](../../../../specs/100-admin-moderation/tasks.md) T033.
  3. Implementation: UI `ReportDetailPage` → `POST /api/v1/admin/reports/{reportId}/resolve` (`AdminReportController`) → `ReportModerationService.executeHideContent` → `CommunityModerationFacade.hideReview`; listing excludes hidden reviews (`ReviewRepository`, `status = VISIBLE`).
  4. Test: `ReportModerationServiceTest.hideContentOnReviewDelegatesToFacadeAndBatchCloses` (`src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/`), plus `AdminReportControllerIT`; CI runs them on every PR.
  5. Commit history, spec before code: `git log --oneline --reverse -- specs/100-admin-moderation`, with `455ae85e` (plan), `305ab4e9` (tasks) and `dc59b258` (code).
- **Fallback:** projector issue → PDF export of the architecture document.

## 4. Pre-Demo Checklist
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

Owner: TBD. Finish at least 30 minutes before the slot.

- [ ] Final build checked out; `git rev-parse HEAD` equals the SHA on [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101); recorded here: `________`.
- [ ] `src/backend/.env` complete (§2.1); `WIKICOOK_AI_MODE` decided: `live` with key and quota checked, or `offline` with the fallback wording rehearsed.
- [ ] `docker compose ps`: `db`, `app`, `web` healthy, `mailpit` up; `http://localhost:3000` and `http://localhost:8025` open.
- [ ] Database restored from the clean copy (§2.1 item 9); catalogue and embedding counts checked; “pho bo” returns results, so the search index exists.
- [ ] Record the peanut recipe ID `____` on the isolated demo copy. Check the profile warning and all four stored D9 figures before starting. Identify any synthetic data in the record. Cà rốt and Gạo have different aisles.
- [ ] “trứng, cà chua” + Dưới 30 phút + Dễ returns results for `planner`; a 7-dinner draft was generated once on a copy and its dishes checked.
- [ ] All accounts in §2.2 created, verified in Mailpit, `moderator` promoted; `newcomer` does not exist; `locked` has no recent failures; windows open in the order of §2.3.
- [ ] `planner` profile filled; next week empty; no active shopping list; generation quota not used in the last hour.
- [ ] `author` has the prepared draft and nothing pending; cover photo and Cooksnap photo on the desktop, plus one spare of each.
- [ ] `backup-recipe` published, has a step timer and one review; `pending-recipe` waiting; ids noted: `____`, `____`.
- [ ] Moderation queue contains only `pending-recipe`; report queue is empty.
- [ ] Chrome: microphone allowed for `localhost:3000`, “trước/tiếp theo” understood in the room; sound on; Internet available (voice, recipe photos, live AI).
- [ ] Smoke run of §3.1–3.4 on a disposable copy, then restore the clean copy.
- [ ] Backup machine runs the same SHA and data ([guide](../../../test/standby-machine-guide.md)); the video of rehearsal 2 and screenshots of every step are on both machines, offline.
- [ ] Notifications off, zoom 125 %, autofill cleared of real data, IDE open on the §3.5 files.

## 5. Rehearsal Log
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT)*

Not Run means no team rehearsal has happened. Single-operator stack checks (e.g. [`scrum-114-demo-results-2026-12-11.md`](scrum-114-demo-results-2026-12-11.md)) and code checks are not team rehearsals.

**Rule:** runs 1 and 2 are full D1–D10 runs, one after the other, on the **same SHA** as recorded on [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101). If a run fails a step, or the SHA changes, both runs start again: keep the old rows and add new ones. Run 3 is on the demo machine the evening before the demo.

| Run | Status | Date, start time | SHA (full) | Machine, AI mode | Participants | Timekeeper | Total time |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Not Run | | | | | | |
| 2 (consecutive, video recorded) | Not Run | | | | | | |
| 3 (eve of the demo) | Not Run | | | | | | |

Per step: Pass, Fail or Not Run. A step done through its fallback is Fail for this log; write the fallback in the issue table.

| Step | Script | Run 1 | Run 2 | Run 3 |
| --- | --- | --- | --- | --- |
| D1 Register, access control, lockout, profile | §3.1 | Not Run | Not Run | Not Run |
| D2 Search and filter | §3.3 step 1 | Not Run | Not Run | Not Run |
| D3 7-day plan, swap, `offline` | §3.3 steps 5–6 | Not Run | Not Run | Not Run |
| D4 Shopping list, scale, tick | §3.3 steps 4, 7–8 | Not Run | Not Run | Not Run |
| D5 Keyboard, voice, two timers | §3.4 step 1 | Not Run | Not Run | Not Run |
| D6 Write and submit | §3.2 steps 1–4 | Not Run | Not Run | Not Run |
| D7 Review and Cooksnap | §3.4 step 2 | Not Run | Not Run | Not Run |
| D8 Collection | §3.3 step 3 | Not Run | Not Run | Not Run |
| D9 Allergens and nutrition | §3.3 step 2 | Not Run | Not Run | Not Run |
| D10 Approve, resolve a report | §3.2 step 5, §3.4 steps 3–5 | Not Run | Not Run | Not Run |

| Clock at the end of | Target | Run 1 | Run 2 | Run 3 |
| --- | ---: | --- | --- | --- |
| Segment 1 | 2:15 | | | |
| Segment 2 | 5:00 | | | |
| Segment 3 | 9:15 | | | |
| Segment 4 | 12:30 | | | |
| Segment 5 | 15:00 | | | |

| Run | Step | Problem, fallback used | Jira ticket | Owner |
| --- | --- | --- | --- | --- |
| | | | | |

## 6. Baseline gaps and checks for the RC
*Performed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Nguyễn Đức Duy (DucDuyNguyen15-IT), Lê Quốc Hưng (LqHung06, Codex-assisted)*

- **SCRUM-140** and **SCRUM-141** passed the fresh install and PA4 upgrade checks on [f9ed936c](https://wikicook.atlassian.net/browse/SCRUM-101?focusedCommentId=10176). Previously truncated half servings cannot be recovered from an old shopping list.
- The draft can show the badge “Auto” and the generic note about AI at the same time. Read the title of the bar.
- The wrong profile link on the search page (`/profile/diet`) and the peanut dishes after F5 on Home and search are fixed in the candidate (#213, #214).
- Not confirmed on the candidate: a live AI plan (`TC-UC-031-01-02`, `-14` are Blocked), nutrition figures on the demo recipes, voice recognition on the demo machine, and the number of dinners that fit the `planner` profile.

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
| 25/12/2026 | Nguyễn Đức Duy | Checked against the candidate code (`1479de9a`). Added the missing parts of D1, D2, D3 and D5, the aisle view for D4, the time clash, window order, fallbacks and a log for two consecutive D1–D10 runs. New timeboxes await team approval. |
| 25/12/2026 | Codex for Lê Quốc Hưng | [PR #228](https://github.com/ThanhDu14/WikiCook/pull/228) records the SHA on SCRUM-101, the D9 nutrition check and the return to the open report queue in D10. The team log remains open. |
