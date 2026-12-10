# SCRUM-94 — Response to PR #128 review

*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) — pending re-review | Edited by: Lê Quốc Hưng (LqHung06)*

Date: 04/12/2026. The changes respond to Duy's review of frontend `c92f028`. Backend references are PR #129 `e8058d8` and PR #123 `07b10d9`; neither is merged into this frontend branch. This revision contains the implementation, tests and response matrix for re-review; reviewer approval and merge remain pending.

## Review response matrix

*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) — pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Request | Implementation and evidence |
|---|---|
| Contract issue codes and ingredient paths | `validateDraft` uses contract codes and save/submit levels; `issueMessage` selects messages by field and code. Ingredient errors use `ingredientId`/`proposedName`; server findings override client findings on the same field. Labels remain stable when errors are displayed, with errors attached through `aria-describedby`. Contract/component tests cover these cases. |
| 400 VALIDATION_ERROR | Keep the local document, show server issues inline and pause automatic saves/reconnect retries until the next edit. Manual save remains available. Hook tests check the paused interval and the first retry after correction; the live API journey exercises servings=0 and correction to 2. |
| Timer limit | Minute/second input caps the combined duration at 86,400 seconds, including 1440 minutes + 59 seconds. Model validation still rejects out-of-range values restored from storage/server input. |
| Video parser | Matches #129's HTTPS hosts/path shapes, mobile TikTok, `/watch/`, username and numeric-ID limits, explicit-port refusal and raw YouTube query validation. Quantity parsing also follows the backend's numeric bounds and rounding. |
| Domain errors | Specific messages for NOT_EDITABLE, INVALID_TRANSITION, DRAFT_LIMIT, SUBMIT_LIMIT (retryAt), FILE_TOO_LARGE, UNSUPPORTED_MEDIA_TYPE, NOT_FOUND and EMAIL_NOT_VERIFIED. Non-transient client errors pause autosave. |
| Withdraw | `POST /recipes/{id}/withdraw` from the pending view and card; return to DRAFT, remove stale recovery checkpoints and make the editor usable again. Covered by mock contract/component tests and the real API journey. |
| All My Recipes states | Six status tabs, counts, revision edit links and read-only rejected/archived links. Shared `wk-tabs`/`wk-tab` semantics and selected styling, including ArrowLeft/Right/Home/End keyboard navigation. |
| Mock drift | Save returns 400 for invalid limits/formats/options, proposed ingredients acquire stable IDs with proposed=true/proposedName=null, submit uses EMAIL_NOT_VERIFIED, and withdraw/status transitions follow the backend. Mock tests verify that rejected saves leave the stored version unchanged. |
| Rejected cover files | 413/415 discards the pending file reference/blob and stops retrying it. Network/5xx keeps the file and offers retry. Changes made during upload remain dirty instead of being discarded. |
| Remote status changes | NOT_EDITABLE refetches the server draft, switches to read-only and offers withdraw when PENDING. If refetch fails the form stays locked with an explicit reload action. The real API journey submits from another device before the local PUT. |
| Private recovery cleanup | Remove text and pending covers on submit/withdraw success and 404. The app layout observes logout/account changes and clears that account's text and all its cover blobs, including orphans; expired sessions retain recoverable work. Privacy tests preserve a second account's data. Late server responses cannot rewrite checkpoints after editor unmount. |
| Invalid draft query | Repair an invalid `?draft=` to a generated UUID before the wizard mounts or creates a server draft. |
| Shared UI / RE08 / RE09 | Form controls, fields, cards, tabs, badges, panels, banners and links use existing wk-/wx- primitives. Remaining CSS handles wizard-specific layout/media/focus behavior. Revision and rejection notes come from My Recipes (the current draft DTO has no note field); rejected recipes are read-only and can copy text into a new draft, with cover re-upload explicitly required. The live API journey displays the actual moderation messages. |

## Verification and reproducibility

*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) — pending | Edited by: Lê Quốc Hưng (LqHung06)*

- Broad frontend Vitest run: **126 files / 999 tests passed** (`npm test -- --maxWorkers=2`), including the previously unstable AuthProvider suite. Follow-up focused editor run after the final refinements and one additional revision-draft case: **6 files / 82 tests passed**.
- Chromium mock journeys passed (2/2): keyboard traversal/submission and all wizard steps/My Recipes at 360 px. Screenshots are generated under Playwright's output folder (git-ignored).
- Opt-in real API test: `e2e/recipe-editor-live.spec.ts` ran against a disposable Compose merge of #129 + #123 with PostgreSQL, Mailpit and AI mode mock. API was on 18080, Mailpit 18025 and database 15432. No shared WikiCook data or running containers were modified.
- Real API journey passed (1/1): create a verified synthetic author, create a category if needed, save an incomplete draft, canonicalize a proposed ingredient, upload a real PNG, reject an invalid save, correct it, submit from another device before local PUT, refetch read-only, withdraw, submit, request revision, display its note, resubmit, reject, display its reason and copy to a new draft. This is one integrated browser journey, not an assertion that all RC acceptance criteria are complete.

From `src/frontend`, run:

```sh
npm test -- --maxWorkers=2
npm run lint
npm run build
npx playwright test e2e/recipe-editor.spec.ts --workers=1
```

For the opt-in live test, start a disposable #129 + #123 Compose stack with separate ports/volumes and bootstrap Administrator, then export `RECIPE_EDITOR_LIVE=1`, `LIVE_API_URL`, `LIVE_MAIL_URL`, `SMOKE_ADMIN_EMAIL`, `SMOKE_ADMIN_PASSWORD` and `VITE_API_PROXY_TARGET` pointing at that API. Start Playwright with no already-running Vite instance using another proxy target:

```sh
npx playwright test e2e/recipe-editor-live.spec.ts --project desktop --workers=1
```

The test registers disposable users, creates recipes and may create a category; it must only run against a disposable database. It is skipped by default. Local runs reused installed Chromium 156 through a temporary launch configuration; other machines should install their Playwright browser normally.

## Remaining gates

*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) — pending | Edited by: Lê Quốc Hưng (LqHung06)*

- Duy re-reviews the final changes; CI and backend integration/merge coordination remain required. The confirmed status is PENDING; PENDING_REVIEW is obsolete Jira wording.
- The public Recipe Detail page, published-recipe revision authoring, step-photo contract extension and final RC/device acceptance remain outside the verified scope. Rejected-copy intentionally requires a fresh cover upload because the create/save API does not provide a cover-clone operation.
- The upstream admin media-prefix defect in #123 remains open and is recorded in the #132 review. Successful author-cover upload does not establish that admin cover URLs are correct.


## Revision History

*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT) — pending | Edited by: Lê Quốc Hưng (LqHung06)*

| Version | Date | Change | Author |
|---|---|---|---|
| 0.1 | 04/12/2026 | Response to PR #128 review, mock/real API evidence and remaining gates. | Lê Quốc Hưng |


## Main-only backend smoke — 05/12/2026
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending review of this evidence | Edited by: Lê Quốc Hưng (LqHung06)*

Frontend: PR #128 merge-resolution commit `2a960e4`; backend: unmodified application source from `main @ bfd930f` (includes #129). Built image `wikicook-s94-main-smoke:20261205`, then started a fresh, separate Compose project `wikicook-s94-main05` with PostgreSQL, app and Mailpit, private volumes, API port 18080 and Mailpit port 18025. Frontend uses Vite on 15175 and real API proxy; no MSW/page.route interception. AI mode is mock, with no live provider credentials. No admin/100 code from #123 was merged. One synthetic category was inserted directly because clean migrations do not seed categories; this is explicit test setup, not an admin UI or importer acceptance result.

`e2e/recipe-editor-main.spec.ts` passed **1/1 Chromium journey** (16.7 seconds test time, 30.3 seconds including startup): unverified author creates/saves a draft, submit is refused with 403 EMAIL_NOT_VERIFIED, Mailpit verification succeeds, a real PNG uploads and its returned image URL serves nonempty image content, invalid save is corrected, offline edits survive a reload/reconnect and synchronize, My Recipes reopens the draft, confirmation submits to PENDING, and withdraw returns to editable DRAFT. No publication/revision/rejection/080/090/100 or final RC acceptance is claimed. Earlier combined #123 results above remain historical.

Reproduction: use only a disposable database and Mailpit; apply the migrations and insert a synthetic category. Set RECIPE_EDITOR_MAIN=1, LIVE_API_URL, LIVE_MAIL_URL and VITE_API_PROXY_TARGET to the isolated API. Run `npx playwright test e2e/recipe-editor-main.spec.ts --project desktop --workers=1` with a separate Vite instance/config using the same proxy. This run used a temporary config with installed Chromium at /snap/bin/chromium. Never point this opt-in test at shared/demo data; it registers a synthetic account and writes a recipe. Stack cleanup is recorded in the session AI log.

## Current-main acceptance follow-up — 07/12/2026
*Performed by: Lê Quốc Hưng (LqHung06) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending | Edited by: Lê Quốc Hưng (LqHung06)*

Baseline: main `209e376` after #123, #128, #127 and #145 merged. Used the separate `wikicook-s103-07` Compose project with a newly built `wikicook-s103-main:209e376` backend image, PostgreSQL/pgvector, Mailpit, private media/data volumes and the matching frontend via Vite at 15175. Shared WikiCook containers were not modified. AI transport points only to a deterministic local Gemini-shaped stub using a dummy credential; no live provider was contacted. The editor journey itself does not require AI. This is a suitable-build check, not a release-candidate or production-nginx acceptance claim.

`recipe-editor-main.spec.ts` passed **1/1 desktop Chromium journey** (10.3 s test, 13.4 s total): an unverified account saves a draft and is denied submission, verifies through Mailpit, uploads/reads a PNG, corrects invalid save input, restores offline edits across reload/reconnect, reopens My Recipes, confirms submission to `PENDING` and withdraws to `DRAFT`. The account and recipe are synthetic and confined to the disposable stack. The same main source now includes Admin 100; no private branch combination was used.

SCRUM-103 separately exercised the real author submission → Admin approval → publication event/embedding → eligible AI candidate path with role-separated synthetic accounts and a local stub; its detailed ledger is under `docs/test/evidence/scrum-103-2026-12-07/` on the execution handoff branch. This API evidence does not verify the visual Admin cover URL, recipe-detail page, revision/step-photo work or physical-device behavior. #119 and the remaining #132 integration findings stay open. Final clean/upgrade RC verification and the assigned review are still required before closing SCRUM-94.

Reproduction reused the existing opt-in test with `RECIPE_EDITOR_MAIN=1`, isolated LIVE_API_URL/LIVE_MAIL_URL, base URL 15175 and installed Chromium. The temporary Playwright config used no trace/token recording and was removed afterward. See the dedicated execution handoff for isolated-stack setup and cleanup; do not point the opt-in journey at shared/demo data.


## Integrated-main retest — 09/12/2026
*Performed by: Lê Quốc Hưng (LqHung06), using Codex tool automation | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), pending this retest | Edited by: Lê Quốc Hưng (LqHung06), with Codex assistance*

The [dated main retest report](scrum-94-retest-2026-12-09.md) supersedes current-readiness statements above while preserving their historical dates. On main `4fc9622` (including #157), an isolated production nginx/Compose stack passed six browser journeys (four real API, two per-test fake API), the 39 required supporting moderation smoke cases and app-restart cover persistence. F04 returned 200 with image bytes; real Moderator queue/detail images decoded successfully. See the report for unit-attempt history, full results, artifacts and cleanup.

The confirmed REVISION_REQUESTED/rejected-copy flow is distinct from published-recipe revision authoring. Public Recipe Detail/shared-reader, step-photo contract, unverified recovery branches, physical-device and accepted-RC/upgrade evidence remain separate. Duy must review the new evidence before final SCRUM-94 closure; no Jira status was changed.
