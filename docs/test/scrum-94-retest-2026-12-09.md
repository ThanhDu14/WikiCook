# SCRUM-94 — Integrated Main Retest, 09 December 2026
*Performed by: Lê Quốc Hưng (LqHung06), using Codex tool automation | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this retest | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

Application under test: **main `4fc9622464831208b423b7f9aecd594978723aa3`** (includes #157 / SCRUM-129). Evidence branch: `test/SCRUM-94-main-retest`. The application source was not modified. The two new browser journeys are test harness additions, not code already merged into main. This is automated browser/API execution authorized by Hưng, not a claim of independent human manual testing or final RC acceptance.

## 1. Environment and Provenance
*Performed by: Lê Quốc Hưng (LqHung06), using Codex tool automation | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

- Date/timezone: 09/12/2026, Asia/Ho_Chi_Minh. Browser batch began at 10:34:57 ICT. A test timestamp is not the AI access time.
- Rebuilt both repository Dockerfiles with the exact source revision label. The frontend ran as a **production Vite bundle behind nginx**, not a Vite mock server; the backend was real Spring Boot with PostgreSQL/pgvector and Mailpit.
- Project `wikicook-s94-retest-20261209` used new database/media volumes and loopback-only ports: web 13094, app 18084, Mailpit 18094. Shared WikiCook services/database were not targets of these commands.
- Fresh migration: **25 successful Flyway history entries: 24 versioned + 1 repeatable; schema version 503**, PostgreSQL 16.15. A synthetic category was created via the Admin API; this was not an imported production catalogue.
- Synthetic Member/Moderator/Administrator accounts; real verification through the isolated Mailpit. AI mode `mock`, no real provider configured. No AI quality/privacy acceptance is inferred.
- Node v22.23.4, Playwright 1.64.1, Chromium 156.0.8078.4. Desktop 1440×1000; phone **CSS viewport 360×800 under Chromium emulation**, not a physical-phone test.
- [Image identities and configuration](evidence/scrum-94-2026-12-09/environment-summary.json), [browser versions](evidence/scrum-94-2026-12-09/browser-summary.json), [migration counts](evidence/scrum-94-2026-12-09/flyway-counts.txt), and [synthetic seed summary](evidence/scrum-94-2026-12-09/seed-summary.json).

## 2. Executed Checks and Actual Results
*Performed by: Lê Quốc Hưng (LqHung06), using Codex tool automation | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| ID | Check / data boundary | Actual result | Evidence |
| --- | --- | --- | --- |
| S94-R01 | Existing `recipe-editor-main.spec.ts`, real API | **Pass.** Unverified Member saves DRAFT, submit returns 403 EMAIL_NOT_VERIFIED; verification succeeds; cover upload/read; invalid serving count corrected; offline edit survives reload and syncs; My Recipes; confirm submit to PENDING; withdraw to DRAFT. | [Browser result ledger](evidence/scrum-94-2026-12-09/browser-results.json) |
| S94-R02 | Existing `recipe-editor-live.spec.ts`, real API | **Pass.** Invalid save/correction; another-device submission makes the editor read-only; withdrawal restores editability; actual revision-request note displayed and resubmitted; rejection note displayed; rejected text copied to a different DRAFT without cloning the cover. | [Revision screen](evidence/scrum-94-2026-12-09/revision-real-api.png), [rejected screen](evidence/scrum-94-2026-12-09/rejected-real-api.png) |
| S94-R03 | New desktop `recipe-editor-handoff.spec.ts`, real API and separate Moderator context | **Pass.** Cover uploaded through the wizard UI; PENDING appears in My Recipes; actual Moderator role confirmed; cover URL has `/api/v1/media/{key}` and returns the exact 176-byte PNG; browser decodes the cover in AD02 and AD03; Moderator publishes; author sees PUBLISHED in My Recipes; recipe read endpoint returns PUBLISHED. | [Handoff ledger](evidence/scrum-94-2026-12-09/handoff-summary.json), [AD02](evidence/scrum-94-2026-12-09/moderation-queue.png), [AD03](evidence/scrum-94-2026-12-09/moderation-detail.png) |
| S94-R04 | New phone journey, real API | **Pass.** UI cover upload; all six wizard steps and My Recipes at 360 CSS px have no horizontal overflow; draft save succeeds. | [Review step](evidence/scrum-94-2026-12-09/real-wizard-6-360.png), [My Recipes](evidence/scrum-94-2026-12-09/real-my-recipes-360.png); all six step PNGs retained alongside them |
| S94-R05 | Existing desktop keyboard and phone `recipe-editor.spec.ts`, per-test fake HTTP API | **2 Pass.** Six-step keyboard navigation, confirmation focus/Escape/submit, wizard/My Recipes responsive checks. These two journeys are not real-backend evidence. | [Browser result ledger](evidence/scrum-94-2026-12-09/browser-results.json) |
| S94-R06 | Existing strengthened `admin_moderation_smoke.py`, real API on the same disposable stack | **39/39 Pass, exit 0**, including F04 `(200, True)`. This is supporting 060→100/RBAC evidence; optional clean-catalogue cases were not run because the category had been seeded for the browser journeys. | [Redacted case results](evidence/scrum-94-2026-12-09/admin-smoke-results.json) |
| S94-R07 | Restart only the isolated app, keep its DB/media volumes | **Pass.** Published recipe remains readable; cover returns 200 image/png through nginx with identical 176-byte body and SHA-256 before/after restart. This is persistence across app restart, not an old-schema upgrade test. | [Restart comparison](evidence/scrum-94-2026-12-09/restart-summary.json) |
| S94-R08 | Repository Docker builds | **Pass.** Backend package built with `-DskipTests`; frontend `npm run build` includes `tsc -b` and Vite production build. No local backend JUnit rerun is claimed by packaging. | [Image/source identities](evidence/scrum-94-2026-12-09/environment-summary.json) |
| S94-R09 | Full ESLint and final changed-harness lint | **Pass: 0 errors; 2 existing Cooking Mode Fast Refresh warnings** on the full run. New handoff test/config lint passed. | [Quality summary](evidence/scrum-94-2026-12-09/quality-summary.json) |
| S94-R10 | Full frontend tests | **Pass on complete serial run: 142/142 files, 1087/1087 tests, exit 0 (468.3 s).** The first concurrent attempt was interrupted, not a completed green run. | [Attempt ledger](evidence/scrum-94-2026-12-09/unit-attempts.json) |

Browser batch total: **6/6 passed, 0 skipped, 0 unexpected, 0 flaky; 106.5 seconds**. Four journeys use the real API, two intercept HTTP per test. Source statuses and actual runs must not be confused with the 14 UC-031 manual cases in #146, which this retest does not change.

The first broad `npm test` attempt ran alongside builds/lint, showed failures/timeouts in several suites including the wizard, and was stopped (exit 143) before final totals. Its observed failures are retained in the attempt ledger. Contention is a possible explanation, not a proven root cause. The application source and test expectations were not changed for the separate one-worker run. Do not erase the first attempt or file an application Bug solely from an unconfirmed harness/timing failure.

## 3. Definition of Done Assessment and Remaining Work
*Performed by: Lê Quốc Hưng (LqHung06), using Codex tool automation | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| SCRUM-94 DoD item | Evidence / assessment | What remains |
| --- | --- | --- |
| Assigned review and merge | Duy approved functional head `1cb1a9d` of implementation [#128](https://github.com/ThanhDu14/WikiCook/pull/128) on 05/12 and earlier acceptance evidence [#147](https://github.com/ThanhDu14/WikiCook/pull/147); both are merged. | Duy has not reviewed this new report/harness. Approval of an older run does not approve this evidence automatically. |
| Code/test/spec traceability and task checklist | Canonical 060 tasks on this baseline: **32 checked / 10 open**. Original history is preserved; this run does not newly prove the original spec-first/test-first chronology. | Resolve remaining scoped criteria with the owner/reviewer; do not tick tasks merely because this smoke passes. |
| Frontend tests, typecheck, build, lint and CI | Production build/typecheck and lint passed. Main baseline [backend CI](https://github.com/ThanhDu14/WikiCook/actions/runs/48201681564) and [frontend CI](https://github.com/ThanhDu14/WikiCook/actions/runs/48201681457) succeeded. Unit attempt details remain separate above. | New branch CI is not claimed; evidence review and stable execution on the accepted RC remain separate. |
| Clean Docker Compose execution | Fresh volumes, production web/app builds, migrations, real-API journeys and restart check passed in this run. | Final accepted RC/tag/package and clean/upgrade confirmation are not established by this pre-RC run. |
| Notify Hiển of components for C4 | Already satisfied by [SCRUM-110 comment 10042](https://wikicook.atlassian.net/browse/SCRUM-110?focusedCommentId=10042): My Recipes, wizard routes/components, API/recovery and account entry points were handed off. | Final architecture/code parity belongs to SCRUM-110. Notification is not proof the latest diagram is merged. |
| AI usage notes | This execution and its limits are recorded in Hưng's AI log as AI-079. Tool-run results are not labelled Hưng's independent testing. | Model/app version/access hour not confirmed for this session stay unknown; no AI screenshot/chat export is fabricated. |

The ten open 060 tasks are **T003/T004/T005/T021/T027/T030/T037/T038/T041/T042**. They span shared 060 work, not ten confirmed editor defects:

- **Independent follow-up:** dedicated draft-document round-trip/reorder acceptance (T021), remaining model/mock/string criteria (T003–T005), complete local-newer/server-copy comparison and expired-auth browser acceptance (T030). Existing component/hook coverage and this successful recovery path do not close every branch.
- **Reader/integration dependency:** T027's shared reader-component reuse and T037/T038's complete public Recipe Detail/blocks remain open. Current `/recipes/:id` is the reviews entry, so a successful published read API is not acceptance of the complete detail page. Confirm the split with SCRUM-101/060 owners instead of reassigning others' work.
- **Partial responsive closure:** this run verifies the wizard and My Recipes, including real API at 360 px. T041 also includes the public detail page and final acceptance; no physical-device, full accessibility/NFR audit or completed public-detail check is claimed.
- **Release gate:** T042 is the complete clean-database quickstart on the accepted RC. This run has no final RC identity and does not replace an upgrade-path test.
- **Not verified by this run:** published-recipe revision authoring, cooking-step photo upload/contract, AD06 visual media rendering, full search/detail/import handoff and all physical devices. The tested REVISION_REQUESTED initial-submission flow is distinct from editing an already published recipe.

**Conclusion:** the tested editor/core 060→100 paths pass on this main snapshot; the old F04 failure is not reproduced here. Keep SCRUM-94 **In Review** pending Duy's review and the applicable remaining acceptance criteria. No Jira status, assignee, dates or Bug state was changed, and no other owner's task is declared Done.

## 4. Reproduction and Evidence Safety
*Performed by: Lê Quốc Hưng (LqHung06), using Codex tool automation | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

1. Use application source matching the baseline above, plus this branch's test harness. Build the two Dockerfiles as `wikicook-s94-retest-app:4fc9622` and `wikicook-s94-retest-web:4fc9622`; retain the source labels/image identities.
2. Use the [Compose reference](evidence/scrum-94-2026-12-09/compose.template.json) with a **private** env file supplying `S94_DATABASE_PASSWORD`, `S94_JWT_SECRET`, `S94_EMAIL_HASH_KEY`, synthetic `S94_ADMIN_EMAIL` and `S94_ADMIN_PASSWORD`. Choose a unique project and free loopback ports; never target shared data. Start fresh DB/media volumes and seed one active category through the Admin API.
3. In `src/frontend`, set `S94_DISPOSABLE=YES`, `RECIPE_EDITOR_MAIN=1`, `RECIPE_EDITOR_LIVE=1`, `RECIPE_EDITOR_HANDOFF=1`, `RECIPE_EDITOR_WEB_URL`, `LIVE_API_URL`, `LIVE_MAIL_URL`, `SMOKE_ADMIN_EMAIL/PASSWORD` and a **private** `RECIPE_EDITOR_EVIDENCE_DIR`. Build images must use the same application revision; the new harness files do not change that application code. Run `npx playwright test -c playwright.recipe-editor-stack.config.ts`. The execution used an equivalent temporary config with the same six test selections, projects, URLs, locale, timezone, workers and no retries; the portable config's `--list` confirms those same six tests.
4. For the supporting API smoke, set `SMOKE_BASE/SMOKE_MAIL` to the private stack and use the private bootstrap credentials, then run `python tools/smoke/admin_moderation_smoke.py <private-output.json>`. Re-run against current source; preserve prior runs and valid failures.
5. Inspect/redact artifacts before copying. Raw request traces are off. Public artifacts contain summaries, synthetic account screens and fixture IDs, not credentials/cookies/provider keys or AI chat exports. After evidence collection, remove **only this disposable project and volumes** plus its private configuration/credentials.

Cleanup outcome: `docker compose down -v` completed successfully; zero project containers and zero project volumes remain. Private credentials/configuration are removed after the final artifact secret scan. Build images remain local as reproducible cache; they contain no runtime credentials. The shared WikiCook project was not stopped/restarted. See the [cleanup read-back](evidence/scrum-94-2026-12-09/cleanup-summary.json).

## 5. Revision History
*Performed by: Lê Quốc Hưng (LqHung06), using Codex tool automation | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

| Date | Version | Change | Review |
| --- | --- | --- | --- |
| 09/12/2026 | 0.1 | Retest main 4fc9622; real API/production nginx, 360 px, Moderator cover/publication, smoke, restart and scoped DoD assessment. | Duy pending |
