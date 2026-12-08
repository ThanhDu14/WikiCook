# SCRUM-100 – Draft pull request descriptions

*Drafts for Mai Văn Hiển (author) and Lê Quốc Hưng (reviewer). **No pull request has been opened and nothing has been pushed.** Every hash below is a local commit of 02–03/12/2026; check them with `git log` before pasting. No description ends with an attribution line (user rule).*

**Merge order.** `feature/SCRUM-100-password-account-deletion` first (it adds the 010 pieces that 011 needs and the endpoints that `e2e/stack-account.spec.ts` calls), then `feature/SCRUM-100-nginx-csp`, then `feature/SCRUM-100-google-reauth`. They touch different files except the task lists, which were merged without conflict on a throwaway branch. All three branches start from the Spec Kit commit `1f2b992` of `docs/SCRUM-100-close-gap-spec-kit`, so that commit arrives with the first PR merged (Git skips it for the others). The documentation branch (`docs/SCRUM-100-close-gap-spec-kit`) is a separate PR; it may be merged first.

---

## PR A – `docs/SCRUM-100-close-gap-spec-kit`

**Title:** `docs(specs): close the Sprint 04 known gaps in the 010 and 011 Spec Kit, with acceptance criteria and report (SCRUM-100)`

**What.** Updates `specs/010-user-authentication-roles` and `specs/011-user-profile-dietary` to what is built and what is still blocked, and adds the evidence documents of `SCRUM-100`.

- Spec Kit (`1f2b992`): `NFR-010` (CSP, `Referrer-Policy`), research R2 (`blob:` for the Cooksnap preview; Google sign-in is a top-level navigation so the CSP needs no Google source), R7 note (T149a is built with a fake Google and does not wait for T149b), tasks `T072a`, `T175a`, quickstart Q47, 011 research on `V501` (`cooksnaps.user_id ON DELETE SET NULL`).
- Documents (`236d5ae` and later): `docs/test/scrum-100-acceptance-criteria.md`, `docs/test/011-traceability.md` (T139), `docs/test/010-user-authentication-roles-acceptance.md` (T183 and the Q24 finding), `docs/management/reports/sprint-05/scrum-100-close-gaps.md`, this file, `tools/openapi-compare`, `tools/traceability`, AI log entry 50.

**Traceability.** Jira `SCRUM-100`; gap list of `docs/management/reports/sprint-04/sprint-04-report.md` Section 4.5; tasks T139, T136, T183 and the notes on T149b, T164.

**Needs a decision (not decided by this PR).** `NFR-010` needs the Product Owner's approval like any spec change. The stand-in for Cooksnap cleanup (🕓 #4 of 011) needs Duy and Chung.

**Not done.** `sprint-05-report.md` is on `origin/docs/SCRUM-91-sprint-05-planning` (unmerged), so the report is a separate file for Hưng to merge into it.

---

## PR B – `feature/SCRUM-100-google-reauth` — **NOT TO BE OPENED (05/12/2026)**

> Duy decided on 05/12/2026 to remove `intent=reauth` (Google returns no `auth_time`; option A, the e-mail link, replaced it and ran in a browser on Compose). This branch never reached `main`; keep it as an archive or delete it, Hiển decides. The text below is history.

**Title:** `feat(auth): re-authenticate a Google-only account with intent=reauth (SCRUM-100)`

**What.** Spec 010 T144 and T149a. `GET /api/v1/auth/oauth2/google?intent=reauth` (any letter case) now starts a re-authentication instead of answering "cancelled": the browser goes to Google with `prompt=login` and `claims={"id_token":{"auth_time":{"essential":true}}}`; the session that asked and the start time travel in the signed `wc_oauth` cookie (`wc_rt` is `SameSite=Strict`, so it is not there at the callback). The callback stamps `user_sessions.reauthenticated_at` of that session only when the session is still open, the Google person is the owner (`google_sub`), and `auth_time` is present and not before the start. It never creates a session or sets `wc_rt`. Any other outcome returns to the page that asked with `?reauth=cancelled`; no open session at the start goes to `/login?redirect=…`; Google not configured keeps answering `?reauth=cancelled`.

**Update 03/12/2026.** T149b ran with the real Google and failed (no `auth_time`); the UI no longer uses this flow (PR F). Commit `b7431ee` `fix(auth): a refused Google re-authentication returns exactly one reauth=cancelled (SCRUM-100)` fixes `?reauth=done&reauth=cancelled`; `GoogleReauthIT` now has 17 tests, `mvn clean verify` 656 unit + 687 integration. Keep or remove the flow: open (010 T197).

**Commits.** `442a93e` `feat(auth): re-authenticate a Google-only account with intent=reauth (SCRUM-100)`; `e299d12` `feat(auth): log why a Google re-authentication is refused (SCRUM-100)` (the reason only, never a subject or an e-mail, so the first run with the real Google can tell "no `auth_time`" from "another account"; asserted in `GoogleReauthIT`).

**Traceability.** `SCRUM-100`; Sprint 04 report Section 4.5, first item; spec 010 T144, T149a (ticked), FR-022a, FR-022b, research R7. T139 – T143, T147, T149 of 010 are ticked too: their tests already existed and ran green in the same `mvn clean verify`.

**Tests.** `GoogleReauthIT` (new, 16 tests; 15 failed before the code existed), `CookieOAuth2AuthorizationRequestRepositoryTest` (+2), `GoogleNotConfiguredIT` (+1), `GoogleSignInIT` (one test changed to the new behaviour), `FakeGoogle` can sign `auth_time`. `mvn clean verify`: `wikicook-app` 656 unit + 686 integration, JaCoCo met.

**Not shown / risk.** Only a fake Google (WireMock) was used. **T149b stays blocked:** whether the real Google honours `prompt=login` and returns `auth_time` is not checked (needs a Google OAuth client, T178). A real Google that does not return `auth_time` makes every Google re-authentication fail; it can never succeed by mistake. Google and our clocks may differ by a few seconds; the check is strict ("not before the start") as the spec says, so T149b should also watch for that.

---

## PR F – `feature/SCRUM-100-reauth-email-link` (added 03/12/2026; branched from PR C's branch)

**Title:** `feat(auth): Google-only accounts re-authenticate with a one-time e-mail link (SCRUM-100)`

**Why.** T149b ran with the real Google on 03/12/2026: `prompt=login` is honoured but the ID token has no `auth_time`, so re-authentication with Google can never succeed (it is refused, safely). Decision (research 010 R7, option A): the account proves its mailbox instead.

**What.** `POST /auth/reauth/email-link` (bearer; Google-only, `ACTIVE`; `202`; `409 REAUTH_PASSWORD_REQUIRED`; `429 EMAIL_RATE_LIMITED`) mails a 10 minute single-use link tied to the session that asked; `POST /auth/reauth/email-link/confirm` (public, so another browser works) stamps that session only; one generic `410 TOKEN_INVALID`. `V105`, `ReauthEmailLinkService`, `ReauthEmailLinkController`, mail template `reauth-email`, `PublicRoutes`. Front end: `EmailReauthStep` replaces `GoogleReauthStep` on `SecurityPage` and `DeleteAccountPage`; public page `/reauth/confirm`.

**Commits.** `78e3f14` (feature), `417d9fa` (the API client sends the bearer on the request; found by the browser run; `e2e-stack/stack-reauth-email.spec.ts` and `playwright.stack.config.ts`), `a33a229` (removes `GoogleReauthStep`, `googleReauth.ts` and the `?reauth=cancelled` handling, as Duy decided on 05/12/2026); the merges of the docs branch bring the spec.

**Tests.** `ReauthEmailLinkIT` 14 (12 of 12 failed first), `ReauthEmailLinkServiceTest` 5; `mvn clean verify` 678 unit + 758 integration, JaCoCo met; Vitest 124 files / 963 tests, `eslint` 0 errors, `tsc -b` clean, Playwright 45 passed + 2 known failures of `meal-planner.spec.ts` on `main`; `e2e/reauth-email.spec.ts` 4/4. Docker Compose from clean data: checked with `curl` and Mailpit.

**Decision.** Duy approved option A and the removal of `intent=reauth` on 05/12/2026; PR B is dropped.

**Browser check on Compose (05/12/2026).** `e2e-stack/stack-reauth-email.spec.ts` 3/3 on a stack rebuilt from clean data: set the first password and delete the account with the link opened in another browser context, and a reused link refused. The run found one real bug (no bearer on the request, 401), fixed test first.

**Not done.** `NoSecretInLogsIT` (T176) does not exist.

---

## PR C – `feature/SCRUM-100-password-account-deletion`

**Title:** `feat(profile): change and set password, delete and close account, with the 010 pieces they need (SCRUM-100)`

**What.** Spec 011 US3 and US4, back end and front end, and the part of spec 010 that was missing for them.

- **010 (T158, T158a, T168, T168a):** `AccountGuard`, `SessionControl`, `PasswordService` in `auth.api`; `PasswordCheckLimiter` (5 wrong passwords in 15 minutes, one counter shared by `POST /auth/reauthenticate` and the password change, never locking sign-in); `ReauthServiceImpl` goes through `PasswordService.checkCurrent`.
- **011 back end:** `POST /me/password`, `POST /me/password/initial`, `POST /me/deletion`, `POST /account-closure` (public route, `closureToken` instead of a bearer); `PasswordChangeService` (no transaction around BCrypt, one winner for two clicks at once), `AccountDeletionService` (one `@Transactional`, steps of research R11, avatar deleted after commit, audit `ACCOUNT_DELETED`); stand-ins `JdbcAuthoredRecipeCleanup` and `JdbcCooksnapCleanup`; `AuditWriterAdapter` (T116) as the default `ProfileAuditPort`; `AuthException` handled in the profile advice.
- **011 front end:** `SecurityPage`, `DeleteAccountPage`, `AccountClosurePage`, `GoodbyePage`, the routes, the account menu entries that said "Sắp có", the closure link of `AccountStatusPage` (010 T159, T167), `e2e/account-security.spec.ts`.

**Commits.** `eaba418` (010 pieces), `e3a896f` (011 back end), `4e2d376` (front end), `b957767` (ticks), `af855d9` (e2e typing fix).

**Traceability.** `SCRUM-100`; Sprint 04 report Section 4.5, second item; spec 011 T072a – T102, T110, T114, T116, T118, T136, T139; spec 010 T158, T158a, T168, T168a, T159, T167, T148; acceptance criteria P-1 – P-12, D-1 – D-16 in `docs/test/scrum-100-acceptance-criteria.md`.

**Tests.** Back end `mvn clean verify`: `wikicook-app` 672 unit + 744 integration (including a test that forces each step of the deletion to fail and checks that nothing changed), JaCoCo met. Front end: Vitest 123 files / 955 tests, `eslint` 0 errors, `tsc -b` and `vite build` clean, Playwright `account-security.spec.ts` 5/5. On Docker Compose from clean data: wrong passwords ×5 → 422 then 429 with `Retry-After`, other session ends after a change, full deletion of an account with avatar, recipes, review, Cooksnap file, meal plan and shopping list, banned account closing itself. Two existing structure tests (`DataBoundaryIT`, `PrivateDataStructureIT`) now allow `/account-closure` as the one write route that is not under `/me`.

**Needs a decision.** `JdbcCooksnapCleanup` deletes the user's Cooksnap rows and files. It exists because `V501` made `cooksnaps.user_id` `ON DELETE SET NULL`; without it the pictures would outlive the account. Spec 070 may replace it with its own `CooksnapCleanupPort` bean.

**Not done.** `collections` (spec 080, `V502`) do not exist, so SC-006 and SC-008 of 011 are **not closed** (T130a). "Người dùng đã xóa" on the recipe page is spec 060. Google re-authentication for US3-6 and US4-1 is covered with the fake Google only (T149b). **Found here, fixed in PR E:** an ended suspension still blocked e-mail sign-in and deletion (010 T164, see `docs/test/010-user-authentication-roles-acceptance.md`). Without PR E, "an account whose suspension has ended can delete itself" (011 FR-037a) does not hold on the real stack, so merge E together with C.

---

## PR D – `feature/SCRUM-100-nginx-csp`

**Title:** `feat(web): add Content-Security-Policy and Referrer-Policy to nginx (SCRUM-100)`

**What.** Spec 010 T175, T175a, NFR-010, research R2. `src/frontend/nginx-security-headers.conf` holds the two headers (with `always`, so 404 pages have them) and is included at `server` level (which covers `/api/` and `/actuator/`) and again in `/` and `/assets/`, because nginx does not inherit `add_header` into a location that has its own; the `Dockerfile` copies it. Policy: `default-src 'self'; img-src 'self' https: data: blob:; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'; base-uri 'self'; object-src 'none'`; `Referrer-Policy: no-referrer`. `blob:` is for the Cooksnap preview (`URL.createObjectURL`). No Google source is listed: sign-in is a top-level navigation. `playwright.config.ts` runs `e2e/csp.spec.ts` and `e2e/stack-account.spec.ts` only when `E2E_BASE_URL` is set (they need the nginx of the Compose stack; the default `npm run e2e` runs Vite).

**Commits.** `e3d8224` (nginx, `csp.spec.ts`), `0413ea5` (`stack-account.spec.ts`), `9580ea6` (real Cooksnap check), `a9b5721` (Google button check works with and without a Google client).

**Traceability.** `SCRUM-100`; Sprint 04 report Section 4.5, third item; spec 010 T175, T175a, NFR-010, Q47.

**Tests.** `curl -I` on `/`, `/shopping-list`, a hashed `/assets/` file, a 404 asset, `/api/…`, `/actuator/health`. `E2E_BASE_URL=http://localhost:3000 npx playwright test --project=desktop`: `csp.spec.ts` 13/13 and `stack-account.spec.ts` 3/3 in the last run (16 together; headers on every location; no violation on the sign-in page, for `https:`, `data:`, `blob:` and same-origin pictures; a real avatar and a real Cooksnap are shown; a plain `http:` picture and a foreign script are blocked; the page cannot be framed) and `stack-account.spec.ts` 3/3. A real recipe photo from `cdn.angingon.com` loads under `no-referrer`. Written first and failing (8 of 12) before the nginx change.

**Not shown.** The Google button was checked only up to `/login?error=google_unavailable` (no Google client). `stack-account.spec.ts` needs the endpoints of PR C, so merge C first. `e2e/meal-planner.spec.ts` has two failures that exist on `main` (checked with the original Playwright config); they are not caused by this PR.

---

## PR E – `feature/SCRUM-100-suspension-expiry`

**Title:** `fix(auth): close ended suspensions on a schedule, at sign-in and at the bearer check (SCRUM-100)`

**What.** Spec 010 T155 and T164. Found by quickstart Q24 on the Compose stack: after `ends_at`, e-mail sign-in, `GET /auth/me` and `POST /me/deletion` still answered 403 `ACCOUNT_SUSPENDED`, because `SuspensionExpiryJob` had no `@Scheduled` and neither `SignInService` nor `SessionJwtAuthenticationConverter` called `finishExpired`. Now:

- `SuspensionExpiryJob.run()` sweeps the due suspensions in batches of 100, one short `REQUIRES_NEW` transaction per account (`TransactionTemplate`, so it also works when called from `run()` itself), idempotent, so several instances send one `SUSPENSION_ENDED` e-mail. `scheduled()` is `@Scheduled(cron = "0 */5 * * * *", zone = "Asia/Ho_Chi_Minh")` and only runs when `wikicook.auth.jobs.enabled` is true (R9).
- `SignInService` closes an ended suspension after the password was right and before the status is read; no transaction is held during BCrypt; a wrong password never reaches it (FR-013).
- `SessionJwtAuthenticationConverter` closes a suspension that has ended and reads the session again. A ban is never lifted there.
- Spec 010 T155 and T164 ticked. No spec text changed.

**Commit.** `fc9a792` `fix(auth): close ended suspensions on a schedule, at sign-in and at the bearer check (SCRUM-100)`. Branched from `feature/SCRUM-100-password-account-deletion` (it needs the deletion endpoint), so merge C first.

**Traceability.** `SCRUM-100`; finding recorded in `docs/test/010-user-authentication-roles-acceptance.md`; spec 010 FR-013, FR-024a, research R1 and R9; spec 011 FR-037a, quickstart Q24.

**Tests.** `SuspensionExpiryJobIT` (new, 12 tests; 9 failed before the code): the sweep closes every ended suspension and only those, is idempotent, handles more than one batch, two sweeps at once give one e-mail and one audit row per account; e-mail sign-in, the old bearer and `POST /me/deletion` after `ends_at` work without the job; a running suspension and a ban still block as before; a wrong password stays 401. `SignInServiceTest` only got the new constructor arguments. `mvn clean verify`: `wikicook-app` 672 unit + 756 integration, JaCoCo met. On Docker Compose from clean data (script: suspend, move `ends_at` to the past, sign in, delete): all as expected; the 5-minute schedule closed an untouched account after 253 s; Q23 still 409.

**Needs a decision.** Suspending through the admin API revokes every session of the user, so their old bearer is 401 `UNAUTHENTICATED` after the end (the account is ACTIVE and they can sign in). The old bearer is accepted again only when the session was not revoked. The spec only requires that the account can sign in and delete itself after the end (FR-013, FR-037a), so this was left as is. **Not done:** the full Q22 data set (recipes, review, Cooksnap file) was not re-run on Compose in this round; `AccountDeletionIT` and the other deletion ITs are green.

