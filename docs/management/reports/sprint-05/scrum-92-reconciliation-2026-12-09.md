# SCRUM-92 — Reconciliation follow-up, 09/12/2026
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

- **Baseline:** [main @ 6146583b0918fae218059b4788d0b0e94fee694d](https://github.com/ThanhDu14/WikiCook/commit/6146583b0918fae218059b4788d0b0e94fee694d).
- **Branch:** `docs/SCRUM-92-reconciliation-2026-12-09`, created independently from that main commit.
- **Purpose:** Refresh the evidence and owner handoff after subsequent merges. This dated follow-up supplements the [03–04/12 audit](sprint-05-report.md#3-work-done-outside-jira-and-spec-kit-reconciliation-scrum-92); it does not replace its attribution, historical Jira states, meeting record or test results.
- **Acceptance:** Pending Duy's review and the owners' remaining reconciliation. No Jira transition, task creation, reassignment, due-date change or message to another member was performed.

## 1. Sources and limits
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

The audit compared tracked `specs/` artifacts with `src/specs/`, checked the constitution/templates required by `src/README.md`, inspected selected source paths and read Jira/GitHub metadata on 09/12/2026 (ICT). File equality and checkbox counts describe this source snapshot; they do not prove behavioral acceptance, grading coverage or release readiness. Task counts use lines matching `^\s*-\s+\[([ xX])\]\s+(T\d+[a-z]?)\b`; checked means x/X, open means a blank checkbox. File equality uses raw SHA-256, with CRLF/CR normalization checked separately for unequal files. Different features have different task granularity. Counts cover the whole feature, including work assigned to multiple members.

| Evidence | Scope and interpretation |
| --- | --- |
| [Spec Kit inventory](evidence/scrum-92-2026-12-09/spec-kit-inventory.json) | Baseline SHA, exact status line, task IDs/counts, per-file SHA-256 and mirror differences for all 12 features; 6 shared artifacts included separately. |
| [Jira snapshot](evidence/scrum-92-2026-12-09/jira-snapshot.json) | Two bounded, fully returned JQL queries. Child statuses, owners, due dates and reviewers declared in their descriptions; no global duplicate search claimed. |
| [PR snapshot](evidence/scrum-92-2026-12-09/pr-snapshot.json) | Selected PR heads, merge commits, reviews and requested reviewers at observation time. A submitted approval can precede the final head; merged does not mean every assigned reviewer accepted every remaining criterion. |

No application tests, browser journeys, live AI-provider calls or RC acceptance were executed in this documentation audit. Earlier test results remain evidence of their original builds only. Source findings below are static observations, not new runtime failures. No actual Standup 02 or 11/12 Review/Retrospective result is supplied here.

## 2. Jira reconciliation handoff
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

[SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92) remains **In Progress**. Its five children have **1 Done / 4 To Do**, all with the existing target date **05/12/2026**. This is a workflow count, not a feature completion percentage. Existing targets are retained; no new deadline or meeting agreement is invented.

| Subtask / owner / assigned reviewer | Jira state | Evidence now on main | Remaining reconciliation and handoff |
| --- | --- | --- | --- |
| [SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124) — Hiển; reviewer Duy | To Do | 010/011 mirrors match. #135/#136 (re-auth/password/account closure), #137/#138 (CSP/suspension) and #163 (retention design) merged. | Refresh dated implementation status and outdated approval/blocker wording. Separate original SCRUM-100 completion from new 011 T098a/T098b retention work; provide mapped checks and Duy review before requesting child closure. |
| [SCRUM-125](https://wikicook.atlassian.net/browse/SCRUM-125) — Duy; reviewer Hiển | To Do | #131 reconciliation merged; 020 and 040/070 mirrors match. Hiển approved #131 at `899c50b`; final head was `1214854`. | Preserve the BE/FE ownership split for 040/070. Review 020's 5 open tasks and the remaining FE/integration criteria rather than using #131 merge as full child acceptance. Obtain owner completion/Hiển review evidence. |
| [SCRUM-126](https://wikicook.atlassian.net/browse/SCRUM-126) — Dự; reviewer Duy | To Do | #145 merged offline/cancel and swap/suggestion work. Canonical 030/031 have 115/107 checked tasks. | Reconcile 16 substantive mirror differences and stale dependency notes; map remaining tasks to current source/tests, synchronize reviewed artifacts, then obtain Duy review. Live-provider and RC checks remain separate. |
| [SCRUM-127](https://wikicook.atlassian.net/browse/SCRUM-127) — Hưng; reviewer Duy | Done | #125 approved by Duy and merged; Jira completion was recorded on 07/12. All 18 files for 040/050 match their mirrors. #150 subsequently changed Cooking Mode to the API reader. | Retain Done for the accepted reconciliation scope. Track later integration/device/RC gaps under their existing implementation/testing work; do not reopen or reinterpret the 03/12 source snapshot. |
| [SCRUM-128](https://wikicook.atlassian.net/browse/SCRUM-128) — Chung; reviewer Duy | To Do | #123/#157 merged moderation/media integration; 070 mirrors match, canonical 74 checked / 6 open. | Review T066–T071 (performance, EXIF, mobile, own-recipe restriction, mirror and execution/video). T070 has matching files but still needs the owner's explicit checklist/review decision. #160 is open, not main evidence. |

The four To Do children currently have no comments in the returned Jira snapshot. This means no completion comment was observed there; it does not prove the members have done no work. No child was closed on their behalf.

The six historical tasks [SCRUM-118](https://wikicook.atlassian.net/browse/SCRUM-118)–[SCRUM-123](https://wikicook.atlassian.net/browse/SCRUM-123) remain **Done**. Keep their original retrospective recording/attribution from §3.2–3.4 of the Sprint Report. The later merges below are follow-up increments mapped to existing issues, not a reason to recreate or backdate the historical tickets.

## 3. Complete Spec Kit and mirror inventory
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

There are **106 tracked feature artifacts** in each tree: **0 missing, 0 mirror-only, 16 different**, all differences in 030/031. The 16 differing files remain different after line-ending normalization. The 6 shared constitution/template artifacts match byte for byte. All task IDs are unique within each feature; task IDs are not globally unique across features.

| Feature | Canonical checked / open | Mirror checked / open | Files per tree | Different | Declared spec status / owner follow-up |
| --- | --- | --- | --- | --- | --- |
| [010](../../../../specs/010-user-authentication-roles/tasks.md) | 163 / 50 | 163 / 50 | 9 | 0 | In Review (old approval-before-implementation wording) |
| [011](../../../../specs/011-user-profile-dietary/tasks.md) | 123 / 34 | 123 / 34 | 9 | 0 | In Review (old approval-before-implementation wording) |
| [020](../../../../specs/020-recipe-search-filter/tasks.md) | 39 / 5 | 39 / 5 | 9 | 0 | Implemented on main; RC acceptance pending |
| [030](../../../../specs/030-meal-planner/tasks.md) | 115 / 5 | 0 / 109 | 9 | 8 | Draft; refresh after reconciliation |
| [031](../../../../specs/031-ai-weekly-meal-planner/tasks.md) | 107 / 15 | 0 / 104 | 9 | 8 | Draft; refresh after reconciliation |
| [040](../../../../specs/040-shopping-list/tasks.md) | 37 / 44 | 37 / 44 | 9 | 0 | Partially implemented; retain scope boundaries |
| [050](../../../../specs/050-cooking-mode/tasks.md) | 54 / 0 | 54 / 0 | 9 | 0 | Independent FE merged; live integration/device acceptance open |
| [060](../../../../specs/060-recipe-editor/tasks.md) | 33 / 9 | 33 / 9 | 9 | 0 | Partially implemented; dated 32/10 metadata needs refresh |
| [070](../../../../specs/070-review-cooksnap/tasks.md) | 74 / 6 | 74 / 6 | 8 | 0 | Clarified; add dated implementation state |
| [080](../../../../specs/080-bookmark-collection/tasks.md) | 38 / 2 | 38 / 2 | 8 | 0 | Draft; implementation now merged |
| [090](../../../../specs/090-nutrition-analysis/tasks.md) | 0 / 82 | 0 / 82 | 9 | 0 | Draft; implementation still in open PR |
| [100](../../../../specs/100-admin-moderation/tasks.md) | 85 / 0 | 85 / 0 | 9 | 0 | Clarified; existing checklist fully ticked, broader QA separate |

`Draft`, `Clarified` and the old “approval before implementation” phrases are literal metadata, not assertions that the implementation is absent. Owners should record a dated implementation/review status supported by the merged scope. Likewise, 050's 54/0 and 100's 85/0 only describe their existing task lists; they do not certify cross-feature integration, physical-device checks, bug-bash results or final RC acceptance.

### 3.1. The 030/031 differences need content reconciliation
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

Both features differ in the same eight paths: `contracts/integration.md`, `contracts/openapi.yaml`, `data-model.md`, `plan.md`, `quickstart.md`, `research.md`, `spec.md`, `tasks.md`. Their `checklists/requirements.md` files match. Exact hashes are retained in the inventory.

- 030 canonical artifacts clarify menu-based movement, up to four dishes per meal and current multi-module source paths. The mirror still contains earlier drag/drop, single-slot assumptions and task paths. Its task list is 0/109 versus canonical 115/5; these are different task definitions, not simply missing ticks.
- 031 canonical artifacts include subsequent multi-dish/whole-meal, swap and source-path clarifications; its mirror task list is 0/104 versus canonical 107/15.
- Dự should validate canonical content against current code and remaining criteria before synchronizing all eight files per feature. This coordination change intentionally leaves both owners' source artifacts and checkboxes untouched.

### 3.2. Source findings and stale dependency notes
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

The following findings justify reconciliation actions; they are not substitute approvals or new runtime test results. Source links are pinned to the audited main commit.

| Area | Static evidence on main | Required follow-up / owner |
| --- | --- | --- |
| 010/011 retention | `AccountDeletionService` still calls `cooksnaps.deleteAll(userId)` and `JdbcCooksnapCleanup` exists. #163 merged the revised design; 011 T098a/T098b are still unchecked. | Hiển/Duy: implement and verify the new retention/pseudonymization criteria separately. Keep Jira SCRUM-100 Done as its recorded scope, not proof the later criteria are complete. |
| 030 T024 | Spring security is present at `auth/security/SecurityConfig.java`; the task's “010 not available” dependency wording is stale. | Dự/Duy: reassess the actual protected-flow checks; do not tick T024 solely because SecurityConfig exists. |
| 031 T085a / taste profile | V501, V502 and V503 migrations exist. `JdbcTasteProfileQuery` exists but has no component annotation; the component implementation read here is `EmptyTasteProfileQuery`, returning empty. | Dự: update “tables absent” wording, establish intended bean wiring and verify personalization; migration presence does not establish live JDBC wiring. |
| 031 embedding synchronization | `RecipeEmbeddingEventListener` handles published, revision-approved and archived events after commit. Listener/reconcile/repository tests exist. The listener does not handle `RecipesImportedEvent`; T095 remains unchecked. | Dự: map existing tests to each event criterion, finish or explicitly reconcile the remaining import-event requirement. Avoid keeping a blanket “listener absent” dependency or claiming all four event paths complete. |
| 040 API/integration | `ShoppingListController` has title update, archive/restore, item creation/deletion and recipe import; item PATCH, clear/undo, offline sync and meal-plan import are not exposed there. `MealPlanHandoffPort` remains a port; the recipe detail adapter remains seeded. | Duy/Dự under existing 040/SCRUM-101 scope: reconcile adapters and remaining FE/BE handoffs. The 37/44 whole-feature count must not be attributed wholly to Hưng's completed BE reconciliation. |
| 050 current reader | `ApiRecipeReader` is now used by `CookingPage` after #150. Completion/close still routes to `/shopping-list`; no review handoff callback is wired in that page. | Chung/Dự with 050/070 owners: verify detail → cooking → review integration and physical-device/browser fallbacks. Preserve the old MockRecipeReader observation as a dated 03/12 fact. |
| 060 metadata | `spec.md` records 32 completed / 10 open at its 08/12 baseline, while current `tasks.md` is 33/9 after #166. T030 is still open on main; #168 remains a separate branch. | Duy/Hưng: refresh the numeric status after reconciliation and review the recovery policy; do not copy pending branch acceptance into main. |
| 080 / 090 | 080 #134 merged, with T020/T037 still open; its status remains Draft. 090 is 0/82 with Draft status and no nutrition package on main; #143 is open. | Hiển: complete query-count and 030 picker follow-up; Dự: reconcile 090 after its implementation is reviewed/merged. Distinguish metadata drift from genuinely unmerged code. |

Source roots: [backend app](https://github.com/ThanhDu14/WikiCook/tree/6146583b0918fae218059b4788d0b0e94fee694d/src/backend/wikicook-app/src/main/java/com/wikicook), [DB migrations](https://github.com/ThanhDu14/WikiCook/tree/6146583b0918fae218059b4788d0b0e94fee694d/src/backend/wikicook-db/src/main/resources/db/migration), [CookingPage](https://github.com/ThanhDu14/WikiCook/blob/6146583b0918fae218059b4788d0b0e94fee694d/src/frontend/src/features/cooking-mode/pages/CookingPage.tsx), [canonical specs](https://github.com/ThanhDu14/WikiCook/tree/6146583b0918fae218059b4788d0b0e94fee694d/specs).

## 4. Merge evidence, assigned reviews and pending work
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

The JSON snapshot preserves complete observed review records, including the review commit. The table below avoids treating an old approval, a different member's approval or a merged implementation as automatic assigned acceptance.

| Evidence | State at observation | Reconciliation interpretation |
| --- | --- | --- |
| #125 / SCRUM-92 initial audit | Merged; Duy approved its head `ae79683` | Accepted historical audit and Hưng child scope; does not close the four other children. |
| #131 / Duy reconciliation | Merged; Hiển approval precedes final head | Retain approval history and source evidence; owner/reviewer still reconcile the complete SCRUM-125 handoff. |
| #154 then #156 / 060 | #154 has a post-merge Changes requested record about unchecked T039; #156 merged with Hiển approval and T039 is now checked | Preserve #154's review chronology. T039 is already resolved by #156; do not list it as a current unresolved blocker. |
| #166 / T021 | Merged; observed approval by Dự, while SCRUM-94 assigns Duy | Count the merged source/tests; Duy's acceptance or an explicit delegation is not established by the review records inspected here. |
| #149/#153 / AI usage report | Merged with Dự approval; SCRUM-113 assigns Chung as reviewer and remains To Do | Report existence is evidence, not certification of five-member compliance or assigned-review completion. |
| #146 / SCRUM-103 | Open `7ee9ece`; requested reviewer Dự | Controlled-clock case 04 is branch evidence. Keep the earlier results and live-provider/RC limits; it is not a new result for main. |
| #164 / SCRUM-94 retest | Open `8c973d7`; requested reviewer Duy | Earlier retest evidence remains tied to its baseline. No fresh runtime execution in this audit. |
| #165 / SCRUM-115; #167 / SCRUM-112 | Open `e1d10bb` / `d1d4a8d`; requested reviewers Chung / Duy | Management/individual-contribution drafts remain branch evidence. No actual 11/12 outcome or final team acceptance inferred. |
| #168 / T030 | Open `cd3d225`; requested reviewer Duy | Recovery/session results belong to that branch, with the clean-checkpoint policy clarification and remaining RC acceptance retained. Only its already-written AI log history is reused here. |
| #159 / SCRUM-106 | New open head `cdc4bb0`; aggregate Changes requested remains from an earlier review | The new fixture revision needs a separate re-review. Do not repeat earlier fixture findings as verified defects of the new head or approve it during this audit. |
| #160 / 070; #143 / 090; draft #119 / integration | Open, not part of audited main | Track against existing SCRUM-95/97/98/101/107 assignments. Draft #119 is now conflict-free at `1774260` in the refreshed metadata, but remains Draft and unapproved; its scope and reviews still need resolution, with no whole-PR merge implied. |

Related Jira states also lag or differ from source delivery: SCRUM-93 and SCRUM-96 remain To Do; SCRUM-94/95/97/99/103 are In Review; SCRUM-98/101/113 are To Do; SCRUM-100 is Done; SCRUM-110 is In Progress. Record those observations without changing workflows or declaring every difference an error. The relevant assignee/reviewer should reconcile their actual acceptance scope.

## 5. Closure gates and next actions
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

| Owner / reviewer | Concrete next evidence | Current gate |
| --- | --- | --- |
| Hiển / Duy | SCRUM-124 mapping, dated 010/011 status, retention follow-up and explicit review outcome | Child remains To Do. |
| Duy / Hiển | SCRUM-125 FE/search mapping and remaining criteria; preserve BE040 ownership attribution | Child remains To Do. |
| Dự / Duy | SCRUM-126 reviewed 030/031 mirror sync, status refresh, current dependency/wiring/test matrix | Child remains To Do; 16 content differences remain. |
| Hưng / Duy | This dated audit, unchanged historical sections, reproducible inventory and assigned review | SCRUM-127 stays Done; parent SCRUM-92 stays In Progress. |
| Chung / Duy | SCRUM-128 checked evidence for 070 T066–T071, including explicit mirror acceptance and execution gaps | Child remains To Do; open #160 not counted as main. |

SCRUM-92 closure still requires the four owners' evidence, matching reviewed mirrors, honest current task/status metadata and Duy's acceptance of the parent handoff. Later live-provider, cross-feature, physical-device and final RC criteria stay in their existing work streams; they are not silently converted into “done” by this audit. Do not create duplicate historical tickets or change deadlines to hide outstanding work.

## 6. Verification and AI assistance
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Lê Quốc Hưng (LqHung06)*

Codex performed the source/Jira/GitHub reads, inventory comparison and documentation edits at Hưng's request. Hưng has not declared an independent rerun for this session. [AI-086](../../../ai_log/ai_log_hung.md#ai-086) records the prompt, contributions and unknown model/app-version/access-hour fields. AI-001–085 are carried forward from `cd3d225` to keep the shared chronology continuous; this does not import feature code or claim their pending PRs were merged. Historical local links to pending reports can be followed in the [published log at cd3d225](https://github.com/ThanhDu14/WikiCook/blob/cd3d22572d2136466265b0c838105c181989ddb9/docs/ai_log/ai_log_hung.md); those reports are not copied into this main-based audit.

Documentation validation passed for the stored hashes/counts against the baseline files, JSON parsing, new local evidence links, historical-report preservation, AI log continuity and `git diff --check`. No runtime test result is added. Review, commit/push and PR publication are subsequent handoff steps, not completed by this audit.
