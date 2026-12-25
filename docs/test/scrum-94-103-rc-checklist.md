# WikiCook PA5 — RC acceptance checklist for SCRUM-94 and SCRUM-103
*Performed by: Codex at the request of Lê Quốc Hưng (checklist preparation only) | Reviewed by: Nguyễn Đức Duy (94) and Nguyễn Thành Dự (103), pending | Edited by: Codex*

**Prepared 18 December 2026. No RC run recorded, except the T042 row (25 December 2026).** Copy this sheet for each candidate. Start each row afresh. Use Pass, Fail, Blocked or Not Run. For each row record the observation, redacted evidence link and Bug or blocker. Split mixed outcomes into separate rows.

## 1. Identify and isolate the build
*Performed by: Codex at the request of Lê Quốc Hưng (checklist preparation only) | Reviewed by: Nguyễn Đức Duy (94) and Nguyễn Thành Dự (103), pending | Edited by: Codex*

| Run detail | Record before testing |
| --- | --- |
| Candidate from [SCRUM-101](https://wikicook.atlassian.net/browse/SCRUM-101) | Tag, full SHA, CI URL, frontend and backend image digests, included fixes |
| Execution | Run ID, ICT date and time, operator, manual or automated, browser, viewport, OS |
| Data | Compose project, ports, volume IDs, fixture version, week, baseline and final Flyway versions |
| Provider | Mock by default. Record approved live scope, model, available quota and observer before live use. |
| Evidence | Private run folder, redacted report link, reviewer and review date |

- [ ] Fetch the published tag. Compare `git rev-parse "${RC_TAG:?}^{commit}"` with Dự’s SHA, the clean checkout HEAD and the CI build. Stop on mismatch. Confirm whether [#196](https://github.com/ThanhDu14/WikiCook/pull/196) and [#197](https://github.com/ThanhDu14/WikiCook/pull/197) are included. Main at `0975879` had V506. Verify V507 and V508 against the actual candidate if included.
- [ ] Use separate loopback-only Compose projects, ports and disposable volumes for each data path. Inspect resolved mounts before startup. Keep the existing database and dataset untouched. Disable dev identity stubs. Check db, app, web and Mailpit. Use synthetic accounts and real sign-in.
- [ ] Record each migration result separately. Keep secrets, raw traces, cookies and personal data out of published artifacts.

| Data path | Required observation | Status | Actual / evidence |
| --- | --- | --- | --- |
| Fresh install | Empty volume migrates to candidate schema, services ready, registration and sign-in work | Not Run | — |
| PA4 upgrade | Isolated PA4 fixture migrates without errors, sample records, ownership and counts survive, sign-in works | Not Run | — |

## 2. [SCRUM-94](https://wikicook.atlassian.net/browse/SCRUM-94) — Recipe Editor
*Performed by: Codex at the request of Lê Quốc Hưng (checklist preparation only) | Reviewed by: Nguyễn Đức Duy (94) and Nguyễn Thành Dự (103), pending | Edited by: Codex*

Use the [test plan](test-plan.md) §§5.1–5.2 and [060 quickstart](../../specs/060-recipe-editor/quickstart.md). Prepare a category if none exists, a verified author, an unverified author, another Member and a separate Moderator. Use separate submissions for withdrawal, revision and rejection.

From the candidate root after installing locked dependencies, set WEB to the isolated web origin proxying the API and MAILPIT to its local mail UI. Save each command’s output separately. Run the two explicit Playwright configurations even when the default suite passes.

```bash
set -e
cd src/frontend
export S94_DISPOSABLE=YES RECIPE_EDITOR_MAIN=1 RECIPE_EDITOR_RECOVERY=1
export RECIPE_EDITOR_WEB_URL="${WEB:?}" LIVE_API_URL="$WEB" LIVE_UI_URL="$WEB" LIVE_MAIL_URL="${MAILPIT:?}"
node -e 'for (const x of [process.env.LIVE_UI_URL,process.env.LIVE_MAIL_URL]) if (!["localhost","127.0.0.1"].includes(new URL(x).hostname)) process.exit(1)'
npm test -- src/features/recipe-editor src/features/recipe-detail
npx tsc -b
npm run lint
npm run build
# Set disposable bootstrap admin variables locally for the handoff and revision suites.
: "${SMOKE_ADMIN_EMAIL:?}" "${SMOKE_ADMIN_PASSWORD:?}"
export SMOKE_ADMIN_EMAIL SMOKE_ADMIN_PASSWORD RECIPE_EDITOR_HANDOFF=1 RECIPE_EDITOR_LIVE=1
npx playwright test --config playwright.recipe-editor-stack.config.ts --workers 1 recipe-editor-main.spec.ts recipe-editor-handoff.spec.ts recipe-editor-live.spec.ts
npx playwright test --config playwright.recipe-recovery.config.ts --project desktop
```

| Check | Action and expected result | Status | Actual / evidence / Bug |
| --- | --- | --- | --- |
| SMK-060-01 | Save incomplete input, inspect validation, correct it, use unaccented ingredient search, add steps and PNG/JPEG cover. Reload and verify one restored draft with cover and all fields. | Not Run | — |
| SMK-060-02 | Unverified author saves a complete draft (200/201). Verify guidance, disabled Submit and no UI request. Direct submit with current version returns 403 EMAIL_NOT_VERIFIED. Reload shows DRAFT. | Not Run | — |
| SMK-060-03 | Verified submit appears under Pending in My Recipes. Guest GET returns 404. Withdraw a separate pending item and verify it returns to drafts. | Not Run | — |
| SMK-060-04 | Request revision with note. Author sees note, edits and resubmits. Check PENDING and resubmitted=true in queue. | Not Run | — |
| SMK-060-05 | Reject with reason. After reload verify visible reason, read-only REJECTED original and no resubmit. Check any copy creates a separate draft. | Not Run | — |
| Save and access | With controlled time check no timed save at 29 s and one at 30 s. Private draft GET as guest, owner and second Member returns 401, 200 and 404 respectively. | Not Run | — |
| Recovery | Edit offline, reconnect, wait for successful PUT before reload. Check local and server recovery choices separately on conflict. Preserve initial failures and distinguish a test timing error from data loss. | Not Run | — |
| Session | Force PUT and refresh 401, sign in again and check recovery. Log out and switch accounts. No other author’s local draft is exposed. | Not Run | — |
| Frontend | Record counts and failures for unit tests, typecheck, lint, build and both browser suites. Record the phone project at 360 px separately from physical-device checks. Verify that the Moderator can see the cover in the queue and detail, then approve and check public discovery. | Not Run | — |
| T042 dependency | Collect Duy’s 12 API results from quickstart §§1–3 and coverage for this SHA. Use authenticated users in place of legacy dev headers. Track separately from frontend results. | Pass | 25/12/2026, `1479de9a` (same code as `89d5e8ed`): 12/12 API calls with signed-in users. `com.wikicook.recipe.service` line 98.85% (604/611), branch 92.96% (317/341). [T042 record](scrum-93-t042-2026-12-25.md). Repeat if the RC code changes. |

## 3. [SCRUM-103](https://wikicook.atlassian.net/browse/SCRUM-103) — AI weekly planner
*Performed by: Codex at the request of Lê Quốc Hưng (checklist preparation only) | Reviewed by: Nguyễn Đức Duy (94) and Nguyễn Thành Dự (103), pending | Edited by: Codex*

Follow [case steps §4](test-cases.md), [fixture preparation](scrum-103-execution-preparation.md) and [031 quickstart](../../specs/031-ai-weekly-meal-planner/quickstart.md). Use a clean catalog and a verified active synthetic Member under @pa5-fixture.invalid or @review.local. Run the [fixture](fixtures/scrum-103-catalog.sql) with psql variables `confirm_disposable=YES`, `fixture_user_id` and `variant=base`. Inspect the rollback first, then repeat with `apply=true` only on that disposable database. Use a separate fresh database for `variant=small`.

- [ ] Verify the base manifest of 13 recipes (three safe breakfasts, three lunches and seven negative controls), future week, manual Monday lunch, vegetarian profile, peanut allergy, cilantro exclusion, preferred cuisine, four servings and 45 minutes.
- [ ] Restore independent starting conditions between cases. Record mode, slot IDs, before/after allowances, provider calls and persisted changes. Use controlled stubs for errors and quota limits. Keep 02 and 14 blocked until live use is authorized and observable.

| Case | Action and expected result | Status | Actual / evidence / Bug |
| --- | --- | --- | --- |
| TC-UC-031-01-01 | Open future week. Compare profile defaults and eligible empty slots. Exclude occupied lunch. | Not Run | — |
| TC-UC-031-01-02 | Live Mon–Wed breakfasts only, three servings, ≤30 min. Require AI mode and ≥1 accepted pick. Verify dates, distinct published IDs, diet and exclusions, no snack, manual lunch intact, profile still 4/45. Record unfilled roles and reasons. | Blocked | Await approved live run |
| TC-UC-031-01-03 | Clear days or meals, then try servings 0 and 21 and time 9 separately. Check feedback, no request or usage. | Not Run | — |
| TC-UC-031-01-04 | Set ICT clock between cutoffs after Monday. Exclude elapsed meals and past days, allow later slots, hide generation for previous week. | Not Run | — |
| TC-UC-031-01-05 | Small catalog, three breakfasts return 422 NOT_ENOUGH_RECIPES, no LLM, draft or charge. Nới điều kiện restores selection. Retry two distinct picks. | Not Run | — |
| TC-UC-031-01-06 | Provider error yields safe automatic backup and notice. Plan and allowance unchanged. | Not Run | — |
| TC-UC-031-01-07 | Delay beyond 60 s. Record elapsed time, AUTO and AUTO_NO_AI. Late result cannot replace draft. No hourly charge. | Not Run | — |
| TC-UC-031-01-08 | Return two invalid answers. Check retry, backup, no invalid picks and no charge. | Not Run | — |
| TC-UC-031-01-09 | Mix valid, unknown, forbidden and duplicate IDs. Only valid picks may survive. Check Chọn món for unresolved roles and unchanged existing items. | Not Run | — |
| TC-UC-031-01-10 | Exhaust daily budget only. Expect AI_DAILY_CAP, AUTO, no LLM call or hourly charge. | Not Run | — |
| TC-UC-031-01-11 | Five counted drafts in 60 min. Verify rolling reset and disabled AI until capacity returns. Manual edit persists without charge. | Not Run | — |
| TC-UC-031-01-12 | Reload before confirmation and verify no committed draft. Generate again, save and reload. Confirm saved plan and unchanged manual dish and servings. | Not Run | — |
| TC-UC-031-01-13 | Publish only eligible breakfast, wait for candidate refresh, select via stub. Confirm availability and exclusion of unpublished counterpart. | Not Run | — |
| TC-UC-031-01-14 | Live privacy review on production assets. Complete every observation below. | Blocked | Await live traffic and authorized observer |
| SCRUM-140 regression | Compare vegetarian and unrestricted controls for OTHER recipes containing pigeon, fish or oyster. Exclude incompatible dishes for vegetarian users and retain eligible controls. | Not Run | — |

**Case 14 evidence.** Record each finding separately. Any missing observation stays Blocked. Retain only field names, counts and boolean findings.

- [ ] Browser sends generation only to WikiCook. Authorized maintainer confirms zero exact provider key matches in served assets, browser traffic and errors.
- [ ] Only server authenticates to provider. Inspect redacted generation and query-embedding bodies separately. Each contains only necessary recipe data or planning constraints.
- [ ] Check both bodies, payload logs and persisted `ai_requests.constraints` for synthetic name, email and identifiers. Require zero matches. Evaluate the internal quota owner field separately.

## 4. Review and handoff
*Performed by: Codex at the request of Lê Quốc Hưng (checklist preparation only) | Reviewed by: Nguyễn Đức Duy (94) and Nguyễn Thành Dự (103), pending | Edited by: Codex*

- [ ] Total Pass / Fail / Blocked / Not Run separately for five smoke cases and 14 planner cases. List extra checks separately. Preserve the first failure, Bug, fix SHA, retest date, result and evidence.
- [ ] Record Duy’s review for 94 and Dự’s for 103 with date, decision and link. Send the reviewed results to Chung for [SCRUM-108](https://wikicook.atlassian.net/browse/SCRUM-108) and update the [management audit](../management/reports/sprint-05/scrum-115-management-audit.md). Record any unresolved conditions before requesting closure.

**Historical evidence only.** The [editor pre-run](https://github.com/ThanhDu14/WikiCook/blob/7e3c315/docs/test/scrum-94-pre-rc-2026-12-18.md) recorded 3/4 then 4/4 after the sync wait. The earlier planner work covered 12/14 including [case 04](scrum-103-case04-2026-12-09.md). The [mock preflight](https://github.com/ThanhDu14/WikiCook/blob/7e3c315/docs/test/scrum-103-live-preflight-2026-12-18.md) cannot establish live generation or privacy.
