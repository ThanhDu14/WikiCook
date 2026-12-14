# SCRUM-94 / SCRUM-114 — Independent Browser Demo and UI Audit (11/12/2026)

*Responsible: Lê Quốc Hưng (LqHung06) | Browser operation, source edits and verification: Codex under Hưng's instruction | Reviewer: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending*

**Later follow-up (11/12/2026):** the shopping tick persistence defect below was subsequently repaired and retested. See [new results](shopping-checked-persistence-2026-12-11.md). All original Fail rows and evidence in this audit remain its historical execution record.

**Original audit result: UI fixes verified locally; an independent shopping-list persistence failure remains. This is not full RC acceptance or a Jira completion.** This supplementary run took place after Standup 02. It does not establish that the team ran or observed a demo during the meeting. Hưng's earlier guided manual results remain a separate historical record.

## Run and source

- Branch `fix/SCRUM-94-demo-ui-audit`, based on main `2497a01d0739e9940b9733c7273e7e913a637184`. The final frontend includes an **uncommitted** patch; the baseline SHA alone does not identify that build. [Source patch](evidence/scrum-94-ui-audit-2026-12-11/source.patch) and [source hashes / image IDs](evidence/scrum-94-ui-audit-2026-12-11/run-identity.json) identify it.
- Separate Compose project `wikicook-ui-audit-5aa561`, web/API/Mailpit on loopback **13914 / 18914 / 18924**, with its own PostgreSQL/media volumes. The backend image matches the baseline and was not edited. The user's SU2 stack and synthetic recipe #1 were not changed.
- Production nginx frontend and real Spring API, PostgreSQL and Mailpit; AI provider `mock`. Registration, email delivery/verification, saves, uploads, submission, moderation, bookmarks, collections, planner/import and reviews used real HTTP requests. No MSW interception or fake success response was used.
- Headless Playwright Chromium, Vietnamese locale, Asia/Ho_Chi_Minh timezone. One complete journey driven at **1440 × 1000**, with screenshots additionally at **1024 × 900 / 360 × 800**; a second complete journey driven at **360 × 800** with different synthetic Author/Cook accounts. API/readback checks supplement UI assertions.
- Fixture: 2-serving recipe, 200 g proposed vegetable + 1/2 g proposed salt, two steps, 10-second timer, uploaded valid PNG. The orange PNG is an intentional synthetic cover. No video URL, optional equipment or tag was entered in this run.

## Reproduced layout defects and repairs

| Finding | Baseline evidence | Repair and post-fix evidence |
| --- | --- | --- |
| Header labels wrap into two lines at 1024 px; disabled placeholder search shrinks to an icon-like field. | [Before](evidence/scrum-94-ui-audit-2026-12-11/baseline-02/03-profile-1024.png) | Reduced intermediate header gaps, prevented nav label/icon shrink, hid the disabled search at tablet widths, and kept the write link as an accessible named icon at 901–1100 px. [After](evidence/scrum-94-ui-audit-2026-12-11/after-desktop/03-profile-1024.png). Admin header also passed 901/1024/1100/1101/1200/1201/1440 px checks; Enter opens the writer at every width, including its `?draft=…` URL. |
| Admin fixed 240 px sidebar leaves almost no content width at 360 px; taxonomy document is 455 px wide. | [Before](evidence/scrum-94-ui-audit-2026-12-11/baseline-02/04-admin-taxonomy-360.png) | Scoped responsive Admin layout places a compact, horizontally scrollable nav above the content; existing table scrolling remains inside its container. Document width is now **360 px**. [After](evidence/scrum-94-ui-audit-2026-12-11/layout-probe-table-fix/admin-taxonomy-360.png). Keyboard focus/Enter reaches the last Admin destination. |
| Moderation detail retains a two-column content grid on phones; title/actions/body extend out of view; document width is 503 px. | [Before](evidence/scrum-94-ui-audit-2026-12-11/baseline-02/13-admin-detail-360.png) | A responsive detail grid uses one column at ≤900 px; title/action containers can shrink/wrap. Document width is now **360 px**. [After](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/13-admin-detail-360.png). The mobile-driven run could inspect the cover and publish via the real UI. |

The first responsive repair removed document overflow but a subsequent screenshot inspection found taxonomy headings still compressed into vertical letters. A follow-up gives the table a readable 760 px minimum width, prevents heading word splitting, and makes its named scroll region keyboard-focusable. [Left columns](evidence/scrum-94-ui-audit-2026-12-11/layout-probe-table-fix/admin-taxonomy-360.png), [action columns](evidence/scrum-94-ui-audit-2026-12-11/layout-probe-table-fix/admin-taxonomy-actions-360.png), [desktop](evidence/scrum-94-ui-audit-2026-12-11/layout-probe-table-fix/admin-taxonomy-1440.png). The earlier compressed-table capture remains in the initial run; it is not presented as a satisfactory final table.

No global `overflow-x:hidden` was added to disguise content overflow. Access control and API contracts were retained. No code from pending T041 PR #173 was imported; its reader long-text/focus changes remain a separate review item. This audit does not close that PR's acceptance criteria.

## Browser execution results

The first patch was exercised by both complete journeys below. After the table correction, [another complete 360 px journey](evidence/scrum-94-ui-audit-2026-12-11/after-table-mobile/results.json) and the [updated breakpoint/keyboard/table probe](evidence/scrum-94-ui-audit-2026-12-11/layout-probe-table-fix/results.json) passed the same scoped checks with the shopping tick still **Fail**. This final build and the preceding full-journey build have separate image IDs in run-identity.json. The final served frontend was also compared byte-for-byte with the production output built from the final local source.

Machine records: [desktop](evidence/scrum-94-ui-audit-2026-12-11/after-desktop/results.json), [mobile](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/results.json), [breakpoints / keyboard](evidence/scrum-94-ui-audit-2026-12-11/layout-probe/results.json). The collectors continue after the known tick failure to capture the rest of the demo; process completion is **not** an all-pass result. Use the individual check results.

| Check | Desktop / mobile | Evidence / limit |
| --- | --- | --- |
| Author and Cook register, receive and confirm email, sign in; separate Admin creates category | Pass / Pass | Synthetic accounts, real Mailpit verification POST; no credentials or verification tokens published. |
| Wizard: image/general fields, ingredient groups/notes, fraction quantity, steps/timer; save/reload | Pass / Pass | [Review desktop](evidence/scrum-94-ui-audit-2026-12-11/after-desktop/09-wizard-review-1440.png), [mobile](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/09-wizard-review-360.png). Optional video/equipment/tag omitted. |
| Offline edit, reconnect/save, description retained after reload | Pass / Pass | Actual context offline switch and subsequent successful save/readback. No 409 or expired-session path claimed. |
| Confirm submission → PENDING; Admin cover decodes → actual publish | Pass / Pass | Admin and Author are separate accounts; guest API returns PUBLISHED. |
| Unauthenticated search → public detail | Pass / Pass | Real search result link and title assertion. |
| Bookmark and new collection persist; confirm unsave removes bookmark | Pass / Pass | Save/reload, saved collection UI and unsave/reload verified. Does not independently prove every collection-management scenario. |
| Planner uses 4 servings; week import scales 200 g → **400 g**, 1/2 g → **1 g** | Pass / Pass | Fresh accounts in final runs avoid duplicate imports; exact resulting quantities asserted. [Mobile list](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/22-shopping-360.png). |
| Shopping checkbox survives F5 | **Fail / Fail** | Tick immediately works; after reload the same named item is unchecked. [Reload](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/22b-shopping-reload-360.png). See defect below. |
| Cooking Mode two steps, real 10-second expiry, silence, finish | Pass / Pass, scoped | Waited for the actual alarm banner before silence and “Đã hoàn thành 2 bước nấu.” [Expired timer](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/24b-cooking-expired-360.png). Headless audio was not heard/measured; physical Wake Lock support not accepted. |
| Cook posts review 4 stars; reload and guest API show it | Pass / Pass | Verified successful POST and public review author/rating. [Review form](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/25-review-form-360.png), [rating summary](evidence/scrum-94-ui-audit-2026-12-11/after-mobile/26-posted-review-360.png). Different stack/recipe from the earlier SU2 review discrepancy. |
| Horizontal bounds, header labels, dialog rectangles | Pass / Pass | **84 + 28 viewport screenshots**, followed by 28 more in the final mobile rerun, no document horizontal overflow and no browser page errors in final runs. Dialog rectangles also checked against actual PNG width/height in run-identity.json. This is sampled layout coverage, not proof for all content lengths, devices or browser engines. |

### Remaining defect: purchased-item state is not persisted (`040`)

1. Import the recipe into the active shopping list.
2. Tick the named vegetable item; it becomes checked.
3. Reload; the same item is unchecked.

Expected: purchased state is preserved (040 spec US3 / offline persistence requirements). Actual: `ChecklistScreen.tsx` `onToggle` only updates `localChecked` React state. The current frontend service and backend controller have no checked-state update/sync endpoint wired into this screen. Reproduced before the UI patch and on both final fixtures; it is not caused by the header/Admin CSS changes. Integration owner/team should address the persistence contract and implementation; **this UI patch leaves that functional defect open** instead of adding a local-only substitute for the required synchronization. No Jira Bug has been created or closed by this audit.

Hưng's earlier SU2-SM09 “tick survives F5” remains his report for his session. This different-stack reproduction is additional evidence; it does not rewrite his historical statement. Final RC acceptance needs a retest against an identified build that includes the persistence repair.

## Validation and remaining acceptance gates

- Affected Vitest suites: App, AdminLayoutAndGuards, AdminTaxonomyAndFeatured, ModerationQueueAndDetail — **4 files / 24 tests passed**. App suite emits an existing unhandled MSW dietary-profile request warning; do not characterize it as warning-free testing.
- ESLint: **0 errors, 4 existing fast-refresh warnings**. TypeScript/Vite production build passed, including after the table follow-up (2 taxonomy tests repeated, lint 0 errors/4 warnings); existing >500 kB chunk advisory remains. [Validation logs](evidence/scrum-94-ui-audit-2026-12-11/validation/).
- The separate breakpoint probe passed 7 widths with the extra Admin header item, keyboard activation of the compact/full write control, and mobile navigation to Audit Logs. [Probe](evidence/scrum-94-ui-audit-2026-12-11/layout-probe/results.json).
- Remaining gates: shopping tick persistence; assigned review of these local changes and pending reader PRs; real-device/audio/Wake Lock and cross-browser checks; any unexecuted RC scenarios, live-provider `031` checks and `090` coverage. Mock mode and this demo do not satisfy them.
- No commit, push, PR, merge, Jira transition or peer notification was performed. The isolated preview stack remains available locally at http://127.0.0.1:13914 for inspection.

## Collection history and replay

`src/frontend/e2e-stack/demo-ui-audit.mjs` drives the real isolated stack; `demo-ui-layout-probe.mjs` checks breakpoints/keyboard. They read only the audit's private state/config and do not target the user's SU2 stack. Run with Node 22 from `src/frontend`, after starting the audit stack; `UI_AUDIT_PHASE=<new-name>` chooses a fresh evidence directory and `UI_AUDIT_MOBILE=1` drives the mobile journey. They create synthetic fixtures. A known functional failure remains in their JSON even when collection completes.

Baseline attempts are retained as history: first collector used case-sensitive confirm-button wording, then a post-navigation locator matched stale detail elements; subsequent continuations isolated the real shopping tick failure and completed Cooking/review. Repeated baseline continuations imported the same recipe more than once, so their 800 g/2 g and similar totals are **not** the clean 4-serving assertion. Final fresh-account runs assert 400 g/1 g. Breakpoint-probe collector retries corrected the taxonomy heading and URL matching for `/recipes/new?draft=…`; these were harness failures, not product defects. Original result JSONs remain; selected screenshots are listed in retained-screenshots.json and complete raw captures are preserved in the private local audit archive. No previous PA5/PR test evidence was modified.

Publication note: Hưng subsequently authorized commit/push and a PR to main with Duy as reviewer. “Uncommitted/no PR” statements above describe the execution snapshot before that handoff; current delivery status belongs to Git/PR history. No new runtime test or peer acceptance is implied by publication.
