# Feature Specification: AI Weekly Meal Planner

**Feature Branch**: `feature/SCRUM-xx-ai-weekly-meal-planner` *(TODO: assign Jira key)*

**Created**: 2026-10-08

**Status**: Implemented on main (PRs #45/#62/#65/#79/#145; reconciled 13/12/2026 under SCRUM-126, 109/13 tasks). Open: taste profile of US7 (T085a), live-provider evaluation (T097), security check (T098), dish roles FR-007a (T105–T107) and RC acceptance (T101)

**Input**: User description: "Người dùng đã đăng nhập bấm "Tạo bằng AI" trên trang Meal Planner
(spec 030) để AI xếp thực đơn cho tuần đang xem. Trước khi tạo, hệ thống hiện hộp thoại ràng buộc
điền sẵn từ hồ sơ: dị ứng, nguyên liệu loại trừ, kiểu ăn, khẩu phần (số người trong gia đình), thời
gian nấu tối đa mỗi món, ẩm thực ưa thích; người dùng chọn số ngày (1–7, mặc định cả tuần) và các
bữa (sáng/trưa/tối, mặc định cả 3). Chỉnh ràng buộc ở đây chỉ áp dụng cho lần tạo này, không sửa hồ
sơ. Hồ sơ chưa có thông tin ăn uống thì vẫn tạo được nhưng hiện nhắc hoàn thiện hồ sơ. AI chỉ điền
vào ô trống, giữ nguyên món người dùng đã xếp. AI chỉ chọn trong các công thức đã PUBLISHED của
WikiCook, không tự bịa món, hạn chế lặp món trong tuần, chọn món hợp với bữa (món sáng cho bữa
sáng), ưu tiên dùng lại nguyên liệu giữa các món. Trong lúc tạo hiện trạng thái đang xử lý, quá 60
giây thì báo lỗi. Kết quả hiện trên lịch dạng bản nháp, món do AI chọn có nhãn "AI"; món AI trả về
không tồn tại hoặc vi phạm dị ứng/loại trừ bị bỏ, ô đó để trống và đánh dấu "Chọn món" để người
dùng tự chọn bằng hộp chọn của spec 030. Với bản nháp, người dùng được đổi chỗ, thay, xóa món như
spec 030; "Tạo lại" với ràng buộc khác; "Hủy" bỏ bản nháp; "Xác nhận" lưu vào lịch và tạo shopping
list (spec 040). Rời trang khi bản nháp chưa xác nhận thì hỏi lại trước khi bỏ. Không đủ công thức
phù hợp thì báo và gợi ý nới ràng buộc (bớt thời gian nấu, bỏ ẩm thực ưa thích). Giới hạn 5 lần
tạo/người/giờ, hiện số lượt còn lại và thời điểm được tạo tiếp; lần lỗi do hệ thống không bị tính.
AI lỗi hoặc quá thời gian thì báo lỗi, lịch thủ công vẫn dùng bình thường. Luôn hiện cảnh báo
"Thực đơn do AI tạo dựa trên hồ sơ của bạn, hãy tự kiểm tra dị ứng và cân bằng dinh dưỡng". Công
thức được tìm kiếm ngữ nghĩa khi PUBLISHED, cập nhật khi sửa, bỏ khi ARCHIVED; gọi AI chỉ ở backend
(constitution). Không bao gồm: lịch và thao tác thủ công (spec 030), gộp nguyên liệu và shopping
list (spec 040), phân tích dinh dưỡng (spec 090), quản lý hồ sơ ăn uống (spec 011), AI tạo công thức
mới. Dữ liệu và quy tắc: mục 4 của docs/requirements/project-proposal.md (luồng 4.2, đầu vào 4.3,
kết quả 4.6, xử lý lỗi 4.7); meal_plans, meal_plan_items, recipe_embeddings, ai_usage theo
docs/analysis-and-design/database/README.md."

## Summary

The AI Weekly Meal Planner (proposal section 4) removes the hardest part of home cooking: deciding
up to 21 meals for a week. From the Weekly Meal Planner (spec 030), a signed-in user asks the AI to
fill the empty slots of the week they are viewing. The AI picks only from WikiCook's published
recipes, respects the user's allergies, excluded ingredients and diet type, avoids repeating dishes,
matches dishes to the right meal and reuses ingredients where it can.

The result appears on the same calendar as a **draft**. The user can rearrange, replace or remove
dishes with the normal planner tools, regenerate with different constraints, or discard the draft.
Confirming saves the dishes into the plan and creates the shopping list. Dishes the AI got wrong
(unknown recipe, allergy or exclusion conflict) never reach the user: their slots are left empty
and marked for manual selection.

**In scope**: constraint dialog pre-filled from the profile, choice of days and meals, filling only
empty slots, generation progress and time limit, draft view with "AI" labels, removal and flagging
of invalid AI picks, editing the draft, regenerate, cancel, confirm (save + shopping list),
leave-page warning, "not enough recipes" handling with suggestions, 5 generations per user per
hour with visible remaining count, AI failure handling, AI disclaimer, keeping the set of
recipes the AI can choose from in line with recipe publishing, archiving and editing, swapping a
draft dish in one tap from alternatives ranked at generation, and a "Suggested for you" list of AI
recommendations for a single slot inside the planner's recipe picker.

**Out of scope** (separate specs): the calendar and manual editing tools (spec 030), merging
ingredients and building the shopping list (spec 040), nutrition analysis and nutrition targets
(spec 090), managing the dietary profile (spec 011), AI-created recipes (the AI never invents
dishes).

## Clarifications

### Session 2026-10-08

- Q: Besides generating a whole week, should the AI also recommend dishes when the user searches
  for one slot, ranked for that meal (breakfast dishes for breakfast instead of lunch rice dishes)?
  → A: Yes, in the planner's recipe picker only. The picker shows a "Suggested for you" list chosen
  by the AI for that slot's meal and the user's profile; search results in the picker are ordered
  by meal, then profile (spec 030 FR-007a). The main search page (spec 020) is not changed.

### Session 2026-11-02

- Q: Spec 030 now lets a meal hold up to 4 dishes. What does the AI fill? → A: Whole meals. A
  "slot" in this spec means one meal of one day; an empty slot is a meal with no dish. For each
  selected empty meal the AI plans a full Vietnamese meal: breakfast 1 dish; lunch and dinner a
  soup, a main dish and a vegetable dish (3 dishes). Plain rice is assumed and is never planned.
  Meals that already hold any dish are left untouched (FR-007). How a recipe is classed as soup,
  main or vegetable dish is decided in the plan (proposal: recipe category, e.g. "Món canh" → soup)
  before Phase 10 (decided by Nguyễn Thành Dự, owner of 030 and 031).

### Session 2026-10-18

- Q: Which recipes can the AI choose from? → A: Every PUBLISHED recipe in the WikiCook catalogue,
  including recipes imported from the team's crawled data (cleaned, ingredients and units normalised
  to the catalogue, author set to the system account "WikiCook", source link kept). The AI never picks
  a dish outside this catalogue.
- Q: In what order does generation work? → A: The system first removes every recipe that breaks a
  hard rule (allergies, excluded ingredients, diet type, maximum cooking time), then retrieves the
  candidate recipes that best fit the request from the remaining ones, and only then gives those
  candidates to the AI to arrange the week. The check of the AI result (FR-013) is kept.
- Q: Does "Suggested for you" for a single slot call the AI language model? → A: No. It only uses the
  retrieval step over the prepared recipe data, so it costs no AI generation and no language-model call.
- Q: Where does the system learn whether a recipe is vegetarian or vegan, for the diet-type hard rule?
  → A: It is derived automatically from the ingredient catalogue: each catalogue ingredient is marked
  with its kind (meat, seafood, egg, dairy, honey…), and a recipe's diet type follows from its
  ingredients. AI-suggested diet labels (spec 090) are never used.
- Q: When the AI fails or takes longer than 60 seconds, does the user only see an error, or does the
  system build a backup draft without the AI? → A: A backup draft is built automatically from the
  filtered candidates (FR-008a) by fixed rules (meal suitability, no repeats, preferences) within
  2 seconds; it carries the notice "Tạo tự động, không dùng AI" and does not count toward the hourly
  limit (matches the fallback criterion in docs/management/project-plan.md).
- Q: Besides 5 generations per user per hour, is there a platform-wide cap tied to the AI provider's
  free-tier quota, and what happens when it is reached? → A: Yes, a configurable daily cap within the
  free-tier quota. When it is reached, "Generate" still works but returns the backup draft (FR-027)
  with the notice "AI đã hết lượt hôm nay", and it does not count toward the user's limit.
- Q: When the profile has no household size, how is servings pre-filled in the constraint dialog? →
  A: "Theo công thức" (per recipe): each dish uses its recipe's own servings, the same as spec 030;
  the user can still enter one number from 1 to 20 to apply to every dish.

### Session 2026-10-29

- Q: When ranking "Suggested for you", should the order of FR-034 be strict (meal suitability →
  preferred cuisines → variety), or should all criteria be weighed together into one overall fit?
  → A: Strict tiers. Every suggestion already suits the slot's meal; dishes of a preferred cuisine
  always come before the others, and within each group dishes are ordered by how well they fit the
  slot and by variety against the week.
- Q: What does "variety against the week's other dishes" cover? → A: A dish of the same kind as a
  dish on the same or an adjacent day, or sharing two or more main ingredients with any dish of the
  week (e.g. "Bún bò Huế" the day after "Phở bò"), is ranked after dishes of a different kind; the
  suggestions shown together prefer different kinds of dish and never share two or more main
  ingredients with each other.
- Q: Should suggestions favour dishes that share main ingredients with the week's other dishes
  (simpler shopping)? → A: Yes, as a secondary criterion only: sharing main ingredients moves a dish
  up only among dishes that are otherwise about equal, and never outweighs variety.
- Q: What happens to "Suggested for you" when the user types a keyword in the picker's search box?
  → A: The list is hidden while a keyword is entered; search results keep the order of spec 030
  (meal, then profile); clearing the keyword shows the suggestions again.
- Q: Should a suggestion's short reason mention main ingredients it shares with the week's other
  dishes? → A: Yes, when there is one: at most one shared main ingredient and the day of the dish it
  is shared with, e.g. "Món sáng · Việt Nam · 20 phút · dùng chung thịt bò với Thứ Hai".
- Q: How does the user replace a draft dish they do not like? → A: Every AI or Auto dish and every
  "Choose a dish" slot of a draft has a "Swap" (↻) button showing 3 alternatives that were ranked when the draft
  was generated, from the suitable recipes the draft did not use. One tap replaces the dish at once,
  with no new generation and no wait; tapping again shows the next ones; "Find another dish" opens
  the recipe picker. Dishes the user placed themselves are replaced with the recipe picker (spec 030).
- Q: Which rules and servings apply to a dish swapped or picked inside a draft? → A: Alternatives and
  "Suggested for you" follow the constraints of that generation (including changes made in the
  dialog only for it); keyword search results in the picker keep the rules of spec 030. Every dish
  swapped or picked inside a draft takes the draft's servings. Outside a draft, the saved profile
  and the rules of spec 030 apply.
- Q: How does "Suggested for you" in the recipe picker know what the user likes? → A: From the
  preferred cuisines of the profile and from dishes the user saved to a collection (spec 080) or
  rated 4 stars or more (spec 070); a user with none of these gets well-rated dishes. Opening the
  picker calls no outside AI service.
- Q: How is the dish being replaced treated? → A: As a dish the user did not like: suggestions and
  alternatives avoid dishes of the same kind or with the same main ingredients, and it is never used
  as a reason such as "dùng chung … với …".

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Generate a week of meals from my profile (Priority: P1)

As a **busy home cook**, I want the AI to fill my empty week with recipes that fit my family and
my diet so that I do not have to decide up to 21 meals myself.

**Why this priority**: This is the core value of the special AI feature required by the course and
described in proposal section 4. Every other story refines or protects this flow.

**Independent Test**: With a test account whose profile has a peanut allergy and household size 4,
and at least 60 published recipes, open an empty future week, choose "Generate with AI", accept the
pre-filled constraints and confirm that within 60 seconds a draft fills all 21 slots with published
recipes, none containing peanuts, none repeated, each with 4 servings.

**Acceptance Scenarios**:

1. **Given** a signed-in user viewing a current or future week with at least one empty slot,
   **When** they choose "Generate with AI", **Then** a constraint dialog opens pre-filled from their
   profile: allergies, excluded ingredients, diet type, servings (household size), maximum cooking
   time per dish and preferred cuisines.
2. **Given** the constraint dialog, **When** it opens, **Then** all remaining days of the week
   (from today for the current week, Monday → Sunday for a future week) and all three meals are
   selected, and the user can untick any day or meal.
3. **Given** the user changes a constraint in the dialog, **When** they generate, **Then** the change
   applies to this generation only and their saved profile is unchanged.
4. **Given** valid constraints, **When** the user chooses "Generate", **Then** a progress state is
   shown until the draft appears, and the user may cancel the wait.
5. **Given** generation succeeds, **When** the draft appears, **Then** only the selected empty slots
   are filled, every filled dish is a currently published WikiCook recipe, carries an "AI" label and
   uses the chosen servings, and dishes the user had already placed are unchanged.
6. **Given** a successful draft, **When** it is shown, **Then** no recipe appears in more than one
   AI-filled slot of the draft, breakfast slots hold dishes suited to breakfast, and no dish exceeds
   the maximum cooking time.
7. **Given** any draft or constraint dialog, **When** it is shown, **Then** the disclaimer "Thực đơn
   do AI tạo dựa trên hồ sơ của bạn, hãy tự kiểm tra dị ứng và cân bằng dinh dưỡng" is visible.
8. **Given** the user's profile has no dietary information, **When** the dialog opens, **Then**
   generation is still allowed and a notice suggests completing the profile for better results,
   with a link to the profile page.

---

### User Story 2 - Review, adjust and confirm the draft (Priority: P1)

As a **home cook**, I want to check and tweak the AI's suggestions before they become my plan so
that I stay in control of what my family eats.

**Why this priority**: Proposal section 4.2 steps 8–10 require the user to review, adjust and
confirm. Without confirmation the AI result would overwrite the plan unchecked.

**Independent Test**: Generate a draft, move one AI dish, replace another, remove a third, choose
"Confirm" and check that the planner shows exactly the edited dishes, they persist after reload,
and the Shopping List for that week is created.

**Acceptance Scenarios**:

1. **Given** a draft, **When** the user moves, swaps, replaces or removes dishes, **Then** the same
   tools and rules as the manual planner (spec 030) apply, and the changes stay in the draft until
   confirmed.
2. **Given** a draft, **When** the user chooses "Confirm", **Then** all draft dishes are saved into
   the week's plan, keep their "AI" (or "Auto") label, and the Shopping List's meal-plan import flow
   (spec 040: ingredient preview, merge or start a new list) opens for that week.
3. **Given** a draft, **When** the user chooses "Discard", **Then** the draft disappears and the week
   returns to exactly how it was before generation.
4. **Given** an unconfirmed draft, **When** the user tries to leave the planner, change week, reload
   or close the page, **Then** they are asked to confirm before the draft is discarded.
5. **Given** a draft, **When** the user chooses "Regenerate", **Then** the constraint dialog opens
   with the last used constraints, and the new result replaces the current draft (the user's own
   dishes stay unchanged).
6. **Given** a slot was filled on another device while the draft was open, **When** the user
   confirms, **Then** that slot keeps the other device's dish, the AI dish for it is not saved, and
   the user is told how many AI dishes were skipped.

---

### User Story 3 - Never show unsafe or non-existent dishes (Priority: P1)

As a **cook with food allergies in the family**, I want the AI's wrong picks to be removed before I
see them so that I can trust that every suggested recipe is real and respects my restrictions.

**Why this priority**: Showing an allergen or a made-up recipe is the most harmful failure of this
feature (proposal 4.7 and 4.9). It must be prevented before the user sees the draft.

**Independent Test**: Use a test setup where the AI is made to return one unknown recipe, one
archived recipe and one recipe containing an allergen of the user; confirm the draft shows those
three slots empty with a "Choose a dish" marker and none of the three recipes appears anywhere.

**Acceptance Scenarios**:

1. **Given** the AI returns a recipe that does not exist or is not currently published, **When**
   the draft is prepared, **Then** that pick is removed and its slot is left empty and marked
   "Choose a dish".
2. **Given** the AI returns a recipe that contains one of the user's allergens or excluded
   ingredients, or does not fit their diet type, **When** the draft is prepared, **Then** that pick
   is removed and the slot is marked "Choose a dish".
3. **Given** a slot marked "Choose a dish", **When** the user selects it, **Then** the recipe picker
   of the manual planner (spec 030) opens for that slot.
4. **Given** some slots were removed, **When** the draft appears, **Then** a short message says how
   many slots need a manual choice.
5. **Given** the AI returns fewer or more slots than requested, or a result that cannot be read,
   **When** this happens, **Then** the system retries once; if it still fails, the backup draft of
   User Story 6 is shown instead.

---

### User Story 4 - Not enough suitable recipes (Priority: P2)

As a **user with strict constraints**, I want to be told when WikiCook does not have enough recipes
that fit me, and what I can relax, so that I am not left with an empty or broken plan.

**Why this priority**: Likely with strict diets and a small recipe catalogue during the course
(proposal 4.9 items 1 and 7), but it does not block the main flow.

**Independent Test**: With a profile and constraints that match fewer published recipes than the
number of selected slots, generate and confirm the message lists what to relax and no generation
is counted.

**Acceptance Scenarios**:

1. **Given** fewer suitable published recipes exist than the number of slots to fill, **When** the
   user generates, **Then** no draft is produced and a message explains there are not enough
   suitable recipes.
2. **Given** that message, **When** it is shown, **Then** it suggests concrete changes that would
   help: increase the maximum cooking time, remove preferred cuisines, or select fewer days or meals.
3. **Given** that message, **When** it is shown, **Then** the attempt does not count toward the
   hourly limit.

---

### User Story 5 - Fair use limit (Priority: P2)

As the **platform**, I need to limit how often each user can generate so that AI costs stay under
control while normal users are not blocked.

**Why this priority**: Required by proposal section 4.8 (5 requests per user per hour); protects the
team's free AI quota.

**Independent Test**: Generate 5 drafts within an hour, confirm the 6th attempt is refused with the
time when generation becomes available again, then simulate an AI failure and confirm it does not
use up a generation.

**Acceptance Scenarios**:

1. **Given** the constraint dialog, **When** it opens, **Then** it shows how many generations the
   user has left in the current hour.
2. **Given** a user has used 5 generations in the last 60 minutes, **When** they open the dialog,
   **Then** "Generate" is disabled and the time when the next generation becomes available is shown.
3. **Given** a generation ends with an AI draft, **When** the count is updated, **Then** it counts as
   one generation, including "Regenerate"; a backup draft (User Story 6) does not count.
4. **Given** a generation fails because of a system or AI error, times out, is cancelled by the user
   before a draft appears, or ends with "not enough recipes", **When** the count is updated, **Then**
   it does not count.

---

### User Story 6 - AI unavailable: backup draft without AI (Priority: P2)

As a **home cook**, I want to still get a usable week plan when the AI cannot help right now, so
that an AI outage never blocks my week.

**Why this priority**: The AI provider is an outside service that can be slow or down (proposal
4.7); the project plan requires a valid plan within 2 seconds with the AI switched off, which also
protects the live demo.

**Independent Test**: Make the AI service unreachable, generate, and confirm that within 2 seconds of
the failure a draft appears with the notice "Tạo tự động, không dùng AI", every dish passes the hard
rules, no recipe is repeated, and the remaining generation count is unchanged.

**Acceptance Scenarios**:

1. **Given** the AI service fails, is unreachable or returns an unusable result twice (FR-014),
   **When** the user generates, **Then** the system builds a backup draft from the filtered
   candidates (FR-008a) by fixed rules — meal suitability first, no repeated recipe, then preferred
   cuisines — and shows it within 2 seconds of the failure.
2. **Given** no AI result has arrived after 60 seconds, **When** the limit is reached, **Then** the
   wait ends and the backup draft is shown the same way.
3. **Given** a backup draft, **When** it is shown, **Then** it carries the notice "Tạo tự động, không
   dùng AI", its dishes carry an "Auto" label instead of "AI", and it can be edited, confirmed,
   regenerated or discarded like any draft (User Story 2).
4. **Given** a backup draft, **When** the generation count is updated, **Then** it does not count
   toward the hourly limit.
5. **Given** the backup rules cannot fill every selected slot, **When** the draft is shown, **Then**
   the unfilled slots are marked "Choose a dish" as in User Story 3.
6. **Given** the backup draft also cannot be built (e.g. the recipe data is unreachable), **When**
   this happens, **Then** an error message suggests trying again later or planning by hand, the week
   is unchanged and every manual planner action still works.

---

### User Story 7 - Swap a dish and get suggestions for one slot (Priority: P2)

As a **home cook filling my week by hand or fixing a generated draft**, I want the recipe picker to
recommend dishes that fit the meal I am choosing for, my taste and the rest of my week, and a draft
dish I do not like to be swappable in one tap, so that I fix a plan in seconds instead of searching
or scrolling past lunch and dinner dishes.

**Why this priority**: Most users fill or fix a few slots rather than generating a whole week; this
brings the AI's value to every slot. The full-week generation (User Story 1) already delivers the
core feature.

**Independent Test**: Generate a draft and tap "Swap" on Monday breakfast; confirm 3 breakfast
alternatives appear at once, one tap replaces the dish with the draft's servings, and no generation
is used. Then, with a profile allergic to shrimp and preferring Vietnamese food, open the
picker from Tuesday breakfast of a week that already has "Phở bò" on Monday breakfast; confirm
"Suggested for you" shows up to 5 breakfast recipes within 3 seconds, none containing shrimp, not
"Phở bò", Vietnamese dishes listed before any other cuisine, and that opening the picker 10 times
does not use any generation.

**Acceptance Scenarios**:

1. **Given** the user opens the recipe picker from an empty slot, a "Choose a dish" slot or
   "Replace" (spec 030), **When** the picker opens, **Then** a "Suggested for you" list shows up to
   5 published recipes suited to that slot's meal, ranked for the user's profile and the rest of
   the week (FR-034).
2. **Given** the suggestions, **When** they are chosen, **Then** none breaks the user's allergies,
   excluded ingredients, diet type or maximum cooking time, and none is already planned in the same
   week.
3. **Given** the suggestions, **When** they are shown, **Then** each suggested dish has a short
   reason (e.g. "Món sáng · Việt Nam · 20 phút", plus "· dùng chung thịt bò với Thứ Hai" when it
   shares a main ingredient with another dish of the week) and the AI disclaimer is shown in short
   form.
4. **Given** the user picks a suggested dish, **When** it is added, **Then** it is added like any
   picker choice (spec 030) and carries the "AI" label.
5. **Given** the picker is opened, **When** suggestions are produced, **Then** this does not count
   toward the 5 generations per hour.
6. **Given** fewer than 5 suitable recipes exist, **When** the picker opens, **Then** only those are
   shown; if none exist, the list says there is no suggestion and the normal results stay usable.
7. **Given** the recipe data is unavailable or suggestions take longer than 3 seconds, **When** the picker
   opens, **Then** the "Suggested for you" list is hidden and the ordered search results (spec 030
   FR-007a) work as usual; when only the AI language model is down, suggestions still show.
8. **Given** a week (or open draft) with "Phở bò" on Monday breakfast and a profile preferring
   Vietnamese food, **When** the user opens the picker for Tuesday breakfast, **Then** a dish very
   similar to "Phở bò" (e.g. "Bún bò Huế") is ranked after Vietnamese breakfast dishes of a
   different kind, and no two of the suggestions shown are near-duplicates of each other.
9. **Given** the picker shows suggestions, **When** the user types a keyword in its search box,
   **Then** the "Suggested for you" list is hidden and the search results keep the order of spec 030;
   **When** the keyword is cleared, **Then** the suggestions show again.
10. **Given** a draft (AI or backup), **When** the user taps "Swap" on an AI or Auto dish or on a
    "Choose a dish" slot, **Then** up to 3 alternatives for that slot's meal appear without waiting for the server,
    none already in the draft, and choosing one replaces the dish with the draft's servings and the
    "AI" (or "Auto") label; no generation is counted.
11. **Given** the alternatives, **When** the user taps "Swap" again, **Then** the next alternatives
    are shown; when none are left, only "Find another dish" (the recipe picker) is offered.
12. **Given** the user generated with a constraint changed only for that generation (e.g. maximum
    20 minutes), **When** they swap a dish or open the picker from that draft, **Then** every
    alternative and suggestion respects that constraint.
13. **Given** the user has saved dishes to a collection or rated dishes 4 stars or more, **When** the
    picker opens, **Then** suggestions favour dishes close to those within each cuisine group; a
    user with none of these gets well-rated dishes.
14. **Given** the user replaces "Phở bò", **When** alternatives or suggestions are shown, **Then**
    dishes of the same kind or with the same main ingredients as "Phở bò" come after other dishes,
    and no reason says "dùng chung … với" that dish.

---

### User Story 8 - Keep the AI's recipe choices up to date (Priority: P3)

As a **recipe contributor**, I want my newly published recipe to be suggested by the AI, and as a
**moderator**, I want removed recipes never to be suggested, so that AI plans match the current
catalogue.

**Why this priority**: Needed for good results over time, but the validation in User Story 3
already prevents removed recipes from reaching users.

**Independent Test**: Publish a new recipe, wait until the next refresh window, generate with
constraints that only that recipe fits and confirm it can be chosen; archive it and confirm it is
never chosen again.

**Acceptance Scenarios**:

1. **Given** a recipe is published, **When** at most 24 hours have passed, **Then** it can be chosen
   by the AI.
2. **Given** a published recipe is edited, **When** at most 24 hours have passed, **Then** the AI's
   choices use the updated recipe.
3. **Given** a recipe is archived or removed, **When** any later generation runs, **Then** that
   recipe is never shown in a draft.
4. **Given** the AI's recipe data cannot be refreshed for a recipe, **When** that happens, **Then**
   publishing the recipe is not blocked.

---

### Edge Cases

- **Week already full**: "Generate with AI" is disabled with a hint that the week has no empty slot.
- **Past week**: "Generate with AI" is not offered for weeks that have already ended.
- **Current week late on Sunday**: only today's remaining meals can be selected; if none remain the
  button is disabled.
- **All days or all meals unticked**: "Generate" is disabled until at least one day and one meal are
  selected.
- **Servings outside 1–20 or maximum cooking time below 10 minutes**: refused with a message.
- **Allergen in a recipe the user placed by hand**: kept as is (the AI fills empty slots only); the
  AI does not check or change the user's own dishes.
- **Draft open in two tabs**: each tab has its own draft; confirming in one does not change the
  other until it reloads.
- **Connection lost during generation or while a draft is open**: the planner shows the offline
  message of spec 030; the unconfirmed draft is lost and, if no draft appeared, the generation does
  not count.
- **Session expires while a draft is open**: the draft is lost; the user signs in again and returns
  to the same week.
- **Recipe archived between draft and confirm**: on confirm that dish is not saved, its slot is
  marked "Choose a dish" and the user is told.
- **Same recipe chosen by hand and by AI**: allowed; the no-repeat rule applies among AI-filled
  slots only.
- **Suggestions while a draft is open**: the picker opened from a draft slot also shows
  suggestions; dishes already in the draft count as "already planned".
- **Hourly limit reached**: slot suggestions and "Swap" still work, because they do not count
  (FR-036, FR-039).
- **New user with no saved or rated dishes**: suggestions use preferred cuisines and overall rating.
- **Alternative archived after the draft was generated**: it can still be swapped in, but confirm
  skips it and reports it (FR-019).
- **Platform daily cap reached** (FR-025a): every user still gets a backup draft with the notice "AI đã
  hết lượt hôm nay"; slot suggestions are unaffected because they never call the language model.
- **Fewer suitable recipes than slots but more than zero**: treated as "not enough recipes"
  (User Story 4) rather than filling some slots with repeats.

## Requirements *(mandatory)*

### Functional Requirements

**Starting a generation**

- **FR-001**: "Generate with AI" MUST be available only to signed-in users, on the Meal Planner
  (spec 030), for the current week or a future week that has at least one empty slot.
- **FR-002**: The constraint dialog MUST be pre-filled from the user's profile: allergies, excluded
  ingredients, diet type, servings, maximum cooking time per dish and preferred cuisines. Servings is
  the household size; when it is missing, servings is "Theo công thức" (each dish uses its recipe's
  own servings, as in spec 030) unless the user enters one number from 1 to 20 for all dishes.
- **FR-003**: The user MUST be able to choose which days (1–7 within the viewed week, not in the
  past) and which meals (breakfast, lunch, dinner) to fill; by default all remaining days and all
  three meals are selected.
- **FR-004**: Changes made in the dialog MUST apply only to that generation and MUST NOT change the
  saved profile.
- **FR-005**: The system MUST validate constraints before generating: at least one day and one
  meal, servings 1–20, maximum cooking time empty or at least 10 minutes.
- **FR-006**: When the profile has no dietary information, generation MUST still be allowed and the
  dialog MUST show a notice suggesting completing the profile.

**Choosing recipes**

- **FR-007**: The AI MUST fill only the selected meals that have no dish; dishes already in the plan
  MUST NOT be moved, replaced or removed.
- **FR-007a**: Each filled meal MUST be a full meal: breakfast 1 dish; lunch and dinner a soup, a
  main dish and a vegetable dish, in that order (spec 030 FR-004, at most 4 dishes per meal). Plain
  rice is assumed and not planned. When no suitable recipe of a role is left after the hard rules,
  that role is left out and the meal is marked "Choose a dish" as in User Story 3.
- **FR-008**: The AI MUST choose only from recipes that are published at the time of generation,
  including recipes imported into the catalogue from crawled data; it MUST NOT create or describe
  recipes of its own.
- **FR-008a**: Before the AI is asked, the system MUST remove every recipe that breaks a hard rule
  (FR-009) and retrieve, from the remaining recipes, a set of candidates suited to the requested
  meals and preferences; the AI MUST receive only these candidates. The result check of FR-013 still
  applies.
- **FR-009**: Allergies, excluded ingredients, diet type and maximum cooking time MUST be treated as
  hard rules: a recipe breaking any of them MUST never appear in a draft.
- **FR-009a**: A recipe's diet type (e.g. vegetarian, vegan) MUST be derived from the kinds of its
  catalogue ingredients (meat, seafood, egg, dairy, honey…); AI-suggested diet labels (spec 090) MUST
  NOT be used for any hard rule.
- **FR-010**: Preferred cuisines, meal suitability (breakfast dishes for breakfast), variety and
  ingredient reuse MUST be treated as preferences that guide the choice.
- **FR-010a**: Within a draft, the dishes of one meal MUST repeat a kind of dish (recipe category) as
  little as the candidates allow, and the same kind on two consecutive days of that meal MUST be
  avoided when possible. Variety outweighs ingredient reuse but never gives up a dish of a preferred
  cuisine. The system MAY move or exchange the AI's dishes for this; an exchanged dish passes the
  same check (FR-013), keeps the label of the draft and is not a removed pick.
- **FR-011**: A recipe MUST NOT appear in more than one AI-filled slot of the same draft.
- **FR-012**: When fewer suitable published recipes exist than slots to fill, the system MUST NOT
  produce a draft and MUST show a message suggesting which constraints to relax (FR-024).

**Checking the result**

- **FR-013**: Before the draft is shown, every AI pick MUST be checked; picks that do not exist, are
  not published, or break a hard rule (FR-009) MUST be removed and their slots marked "Choose a
  dish".
- **FR-014**: If the AI result has the wrong number of slots or cannot be read, the system MUST retry
  once and, if it fails again, fall back to the backup draft of FR-027.
- **FR-015**: The draft MUST show how many slots need a manual choice; selecting such a slot MUST open
  the recipe picker of spec 030.

**Draft**

- **FR-016**: The result MUST be shown on the planner calendar as a draft that is not saved until
  the user confirms; AI-filled dishes MUST carry an "AI" label (dishes of a backup draft carry "Auto",
  FR-027).
- **FR-017**: In a draft the user MUST be able to move, swap, replace and remove dishes with the same
  rules as spec 030.
- **FR-018**: "Confirm" MUST save the draft dishes into the week's plan (keeping their "AI" or "Auto"
  label and servings) and then open the meal-plan import flow of the Shopping List (spec 040: ingredient
  preview, then "merge into current list" or "archive and start a new list").
- **FR-019**: On confirm, the AI dishes of a meal that was filled elsewhere, or whose recipe is no longer
  published, MUST NOT be saved; the user MUST be told how many dishes were skipped.
- **FR-020**: "Discard" MUST remove the draft and leave the plan exactly as before generation.
- **FR-021**: "Regenerate" MUST reopen the constraint dialog with the last used constraints and
  replace the current draft with the new result.
- **FR-022**: Leaving the planner, changing week, reloading or closing the page with an unconfirmed
  draft MUST ask the user to confirm before the draft is lost.

**Progress, limits and failures**

- **FR-023**: While generating, the planner MUST show a progress state and allow cancelling; if no AI
  result is ready within 60 seconds the AI attempt MUST end and the backup draft of FR-027 MUST be
  used.
- **FR-024**: The "not enough recipes" message MUST suggest increasing the maximum cooking time,
  removing preferred cuisines, or selecting fewer days or meals.
- **FR-025**: Each user MUST be limited to 5 counted generations in any rolling 60-minute window;
  the dialog MUST show the remaining count and, when none remain, the time the next one becomes
  available.
- **FR-025a**: The platform MUST cap the number of AI planner requests per day across all users; the
  cap is the single platform-wide daily AI quota shared with nutrition estimation (spec 090 FR-020),
  set within the free-tier quota of the chosen AI provider, and the planner's share MUST be
  configurable. When the cap is reached, generation MUST NOT call the AI and
  MUST return the backup draft of FR-027 with the notice "AI đã hết lượt hôm nay".
- **FR-026**: Only generations that end with an AI draft MUST count toward the limit; failures,
  timeouts, backup drafts (FR-027), cancellations and "not enough recipes" results MUST NOT count.
- **FR-027**: When the AI service fails, times out or returns an unusable result twice, the system
  MUST build a backup draft without the AI from the filtered candidates (FR-008a), using fixed rules
  (meal suitability, no repeated recipe, preferred cuisines), within 2 seconds; the draft MUST show
  the notice "Tạo tự động, không dùng AI" and label its dishes "Auto". If the backup draft cannot be
  built either, the user MUST see a message suggesting trying later or planning by hand, and the
  manual planner MUST keep working.
- **FR-028**: The disclaimer "Thực đơn do AI tạo dựa trên hồ sơ của bạn, hãy tự kiểm tra dị ứng và
  cân bằng dinh dưỡng" MUST be shown in the constraint dialog and on every draft.

**Recipe knowledge for the AI**

- **FR-029**: A newly published or edited recipe MUST become available to the AI within 24 hours.
- **FR-030**: An archived or removed recipe MUST never appear in a draft from the moment it is
  archived or removed (guaranteed by FR-008 and FR-013 even before the AI's data is refreshed).
- **FR-031**: Failure to refresh the AI's recipe data MUST NOT block publishing or editing a recipe.

**Slot suggestions**

- **FR-033**: The planner's recipe picker, when opened for a slot, MUST show a "Suggested for you"
  list of up to 5 published recipes suited to that slot's meal. Suggestions MUST be built only from
  data WikiCook already holds (the prepared recipe data, the user's profile, saved and rated dishes)
  after the hard-rule filter of FR-008a, and opening the picker MUST NOT call any outside AI service.
- **FR-034**: Suggestions MUST follow the hard rules of FR-009 and MUST NOT include recipes already
  planned in the same week (including an open draft). Every suggestion MUST suit the slot's meal;
  dishes of a preferred cuisine MUST come before all other dishes, and within each of these two
  groups dishes MUST be ordered by how close they are to the user's taste (dishes they saved to a
  collection or rated 4 stars or more; overall rating when they have none) and by variety against
  the week's other dishes. Variety means that a dish of the same kind as a dish on the same or an
  adjacent day, or sharing two or more main ingredients with any dish of the week, MUST rank after
  dishes of a different kind; the suggestions shown together SHOULD be of different kinds and MUST
  NOT share two or more main ingredients with each other.
  Sharing main ingredients with the week's other dishes MAY move a dish up only among dishes that
  are otherwise about equal, and MUST NOT outweigh variety.
- **FR-034a**: Among dishes about equally good, suggestions MUST rotate: for one meal of a week, two
  days MUST NOT show the same dish while enough dishes are suitable, and another week or another user
  SHOULD get other dishes. A slot opened again on the same day MUST show the same list if nothing it
  depends on changed; from the next day it MAY change. Rotation MUST NOT put a dish before a clearly
  better rated one, nor bring in dishes far from the user's taste.
- **FR-035**: Each suggestion MUST show a short reason (meal, cuisine, cooking time) and, when the
  dish shares a main ingredient with another dish of the week, at most one such ingredient and the
  day of that dish (e.g. "dùng chung thịt bò với Thứ Hai"); the list MUST show the AI disclaimer in
  short form.
- **FR-036**: Slot suggestions MUST NOT count toward the generation limit of FR-025.
- **FR-037**: If suggestions are not ready within 3 seconds or the recipe data is unavailable, the
  list MUST be hidden without an error, and the picker MUST keep working with ordered search results.
  An outage of the AI language model alone MUST NOT hide suggestions. While the user has a keyword in
  the picker's search box, the list MUST be hidden and search results MUST keep the order of spec 030
  (FR-007a); clearing the keyword MUST show the suggestions again.
- **FR-038**: A dish added from the suggestions MUST carry the "AI" label like other AI dishes.
- **FR-039**: Every draft (AI or backup) MUST come with, for each filled or "Choose a dish" slot, up
  to 5 alternatives ranked at generation time from the suitable recipes the draft did not use, with
  the ordering of FR-034 and avoiding dishes of the same kind or with the same main ingredients as
  the dish in that slot. Alternatives MUST rotate between days as in FR-034a, and a new generation
  SHOULD bring other ones. "Swap" MUST show 3 of them at a time, skip dishes already in the draft, and
  work without a new server request and without counting toward FR-025; the swap list MUST show
  the AI disclaimer in short form. Only AI or Auto dishes and "Choose a dish" slots have "Swap".
- **FR-040**: Inside a draft, alternatives and suggestions MUST apply the constraints of that
  generation (FR-004), while keyword search results in the recipe picker keep the rules of spec 030;
  every dish swapped or picked inside a draft (from alternatives, suggestions or search results)
  MUST take the draft's servings. Outside a draft the saved profile and the rules of spec 030 apply.
- **FR-041**: The dish being replaced MUST be treated as not liked: dishes of the same kind or with
  the same main ingredients MUST rank after other dishes, and it MUST NOT be used as the shared dish
  in a reason (FR-035).

**Records**

- **FR-032**: Every generation attempt MUST be recorded with user, time, requested slot count,
  outcome (draft, not enough recipes, failure, timeout, cancelled), number of removed picks and
  whether it counted toward the limit.

### Non-Functional Requirements

- **NFR-001 (Performance)**: 90% of successful generations MUST show a draft within 30 seconds; no
  generation may wait longer than 60 seconds.
- **NFR-002 (Security)**: Requests to the AI service MUST be made only by WikiCook's servers, never
  directly from the user's browser, and the AI service key MUST never reach the browser
  (constitution, technical constraints).
- **NFR-003 (Privacy)**: Only the planning constraints and recipe data needed for planning MAY be sent
  to the AI service; the user's name, email or other account details MUST NOT be sent.
- **NFR-004 (Safety)**: 0 drafts may contain a recipe that breaks a hard rule (FR-009), regardless of
  what the AI returns.
- **NFR-005 (Usability)**: The constraint dialog and draft MUST be fully usable on screens from 360 px
  wide, in Vietnamese, with the progress state understandable without reading technical text.
- **NFR-006 (Availability)**: An AI outage MUST NOT affect any other WikiCook feature.

### Key Entities

- **Generation Request**: one attempt by a user — the week, selected days and meals, constraints
  used (allergies, exclusions, diet type, servings, maximum cooking time, preferred cuisines), time,
  outcome, number of removed picks, whether it counted toward the hourly limit.
- **Draft Plan**: the unsaved result of a generation shown on the calendar — the week, AI-filled
  slots (recipe, servings), slots marked "Choose a dish", the constraints used and the ranked
  alternatives of each slot (FR-039). Exists only until confirmed or
  discarded.
- **Meal Plan / Meal Plan Item** *(defined in spec 030)*: where confirmed dishes are saved; items
  from the AI carry source "AI planner".
- **Recipe Knowledge Entry**: the searchable description of one published recipe that the AI chooses
  from — recipe, last refreshed time. Created on publish, refreshed on edit, removed on archive.
- **Recipe** *(defined in spec 060)*: provides ingredients, cooking time, cuisine, meal suitability
  and published state; its diet type is derived from the kinds of its catalogue ingredients
  (FR-009a).
- **Dietary Profile** *(defined in spec 011)*: provides allergies, excluded ingredients, diet type,
  household size, maximum cooking time and preferred cuisines.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can go from an empty week to a confirmed 21-dish plan in under 3 minutes.
- **SC-002**: 90% of successful generations show a draft within 30 seconds.
- **SC-002a**: With the AI switched off, 100% of generations with enough suitable recipes show a
  backup draft within 2 seconds of the failure, with 0 hard-rule violations and 0 repeated recipes.
- **SC-003**: In acceptance tests, 0 drafts contain a non-existent, unpublished or rule-breaking
  recipe (100% of injected bad AI picks are removed).
- **SC-004**: When enough suitable recipes exist, at least 90% of requested slots are filled in a
  draft on average across 20 test generations.
- **SC-005**: 0 drafts contain the same recipe in two AI-filled slots.
- **SC-006**: At least 80% of test participants confirm a generated plan after changing no more than
  5 dishes.
- **SC-007**: The 6th counted generation within an hour is refused in 100% of tests, and failed
  generations never reduce the remaining count.
- **SC-008**: 90% of picker openings show "Suggested for you" within 3 seconds, and in 100% of tests
  every suggestion for a breakfast slot is a breakfast recipe that breaks no hard rule (same for
  lunch and dinner).
- **SC-009**: Every acceptance scenario in this spec has at least one passing automated test.
- **SC-010**: In 100% of tests, "Swap" shows alternatives without a server request, and no
  alternative breaks a hard rule or the constraints of its generation.

## Assumptions

- The planner calendar, slots, recipe picker, draft editing tools and offline behavior come from
  spec 030; this spec only adds what is specific to AI generation.
- Days are chosen as individual days of the viewed week (proposal "days" 1–7); past days of the
  current week cannot be selected.
- When the profile has no household size, servings default to each recipe's own servings, the same
  rule as manual dishes in spec 030, so the shopping list (spec 040) follows one rule
  (Clarifications 2026-10-18).
- A meal holds up to 4 dishes (spec 030 FR-004, 2026-11-02); the AI uses 1 (breakfast) or 3
  (lunch, dinner) of them, so the user can still add one more dish by hand.
- The draft lives only in the current page; it is not saved on the server or across devices.
- "Not enough recipes" means fewer suitable published recipes than slots to fill, so the no-repeat
  rule can always be met; partial plans with repeats are not offered.
- Recipes have information about which meals they suit (breakfast / lunch / dinner, possibly
  several) and their cooking time and ingredients; a recipe with no meal information counts as
  suited to lunch and dinner. This must be agreed with B (spec 060).
- Every catalogue ingredient carries a kind (meat, seafood, egg, dairy, honey, plant…) used to derive
  diet type (FR-009a); marking the catalogue, including ingredients of imported recipes, must be
  agreed with B (spec 060 / catalogue owner).
- Saved dishes (spec 080 collections) and ratings (spec 070 reviews) are read to understand the
  user's taste; until those specs ship, suggestions use preferred cuisines and overall rating.
- Slot suggestions and draft alternatives are ranked from data WikiCook already holds, without
  calling any outside AI service; this is why they are fast and not counted toward the hourly limit
  (Clarifications 2026-10-18, 2026-10-29).
- The catalogue is filled partly by importing the team's crawled recipe data as PUBLISHED recipes of
  the system account "WikiCook", with the source link kept; how the import is done belongs to the
  plan, and spec 090 treats each import as one approval for nutrition estimation.
- Ranking on the main search page (spec 020) is out of scope for this spec.
- The rule for matching allergies to recipes is shared with search (spec 020) and the profile
  (spec 011), as listed in the assignment's interface table.
- Confirm hands the whole week to the Shopping List, including dishes the user placed by hand, the
  same as "Create shopping list" in spec 030; the preview and merge choice belong to spec 040.
- The AI provider and the model for recipe search are chosen at the mid-week meeting on 14/10; this
  spec does not depend on which one is chosen as long as a free tier is available.
- Jira key for this feature is not yet assigned; it must be added to the branch name per the
  constitution (Principle I).
