# SCRUM-124: Spec Kit reconciliation of 010 and 011, 15/12/2026
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

[SCRUM-124](https://wikicook.atlassian.net/browse/SCRUM-124) is a subtask of [SCRUM-92](https://wikicook.atlassian.net/browse/SCRUM-92). Reviewer: Duy. **Review is pending.** This report does not close the subtask and does not claim release-candidate acceptance.

**15 December follow-up after [#186](https://github.com/ThanhDu14/WikiCook/pull/186) merged at `138b45c`.** The original results, section 5 and appendix below describe `4d97787`. [#187](https://github.com/ThanhDu14/WikiCook/pull/187) addresses both open Cooksnap tasks. The updated 011 count is **133 checked / 24 open** (previously 131 / 26). The 010 count remains **172 / 41**.

In the [Codex-assisted review of `b57f683`](https://github.com/ThanhDu14/WikiCook/pull/187#pullrequestreview-6345057133), the deletion endpoint returned 204. The public photo and thumbnail returned 200 with an anonymous author, and a hidden photo stayed inaccessible (404). T098a covers retention and T098b covers the confirmation screen. The local checks used PostgreSQL and disk storage. Compose Q22, S3 verification and RC acceptance remain pending.

## 1. Result
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

| Feature | Before (checked / open) | After (checked / open) | Open tasks: partial | Not done | Cancelled | Needs people or environment |
|---|---|---|---|---|---|---|
| [010](../../../../specs/010-user-authentication-roles/tasks.md) | 163 / 50 | 172 / 41 | 9 | 25 | 2 | 5 |
| [011](../../../../specs/011-user-profile-dietary/tasks.md) | 123 / 34 | 131 / 26 | 7 | 18 | 0 | 1 |

- 17 tasks were ticked (9 in 010, 8 in 011): the code is on `main` and the related tests passed, or for documentation tasks the document has the content.
- Both `spec.md` `Status` lines no longer say "needs approval before implementation".
- `specs/` and `src/specs/` are byte identical for both features.
- **Code and spec still diverge on Cooksnap retention** (section 5).
- Parts of 010 are not built at all (section 6).

## 2. Baseline and method
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

- Baseline: `main` @ `4d97787`. Branch: `docs/SCRUM-124-reconcile-010-011`. Documentation changes only.
- Every one of the 84 open tasks was placed in one group. Evidence came from the file tree, targeted reading of source and tests, and the test runs in section 4.
- For tasks ticked before this pass, only the existence of the `src/backend` and `src/frontend` files they name was checked. One file is missing: 011 T116 names `ProfileAudit.java`, which does not exist. The adapter `AuditWriterAdapter` and `ProfileAuditIT` do. The tick was left as is.
- A ticked task does not mean its open design questions are approved. 011 T057 and T067 follow the proposal in research row 11, for which no separate approval was found.
- Where the task names a test file that does not exist but the same cases are tested elsewhere, the task was ticked and the note in `tasks.md` names the actual file.

## 3. SCRUM-100 scope and later criteria
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

SCRUM-100 is Done for its recorded scope: password change and set, account deletion and closure, e-mail link re-authentication, suspension expiry and CSP (PRs #135–#139). The Cooksnap retention rule was decided afterwards, on 09/12 (PR #151, specification updated in #163). It is new work (011 T098a, T098b), not a defect of the SCRUM-100 record, and it is not covered by that "Done".

## 4. Tests run on 15/12/2026
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

Run locally on Windows 11 with JDK 21 and Docker 29.9.3, at `4d97787`.

| Suite | Result |
|---|---|
| Backend `mvn clean verify`: DB, AI and app unit tests | 60, 32 (2 skipped) and 1075 tests, no failures |
| Backend `mvn clean verify`: app integration tests | 1029 run, **1 failure** (`SignInTimingIT`), so the build failed and the JaCoCo gate was not evaluated |
| `SignInTimingIT` alone | 3 runs: 1 failed, 2 passed |
| Frontend `npm run lint` | 0 errors, 4 warnings |
| Frontend `npm test` | 164 files, 1326 tests passed |
| Frontend `npm run build` | passed |
| Frontend `npm run e2e` | 57 passed, 10 skipped, **2 failed** |

- `SignInTimingIT` compares response times within 20%. The differences seen were 84.8 ms against 106.6 ms, and 77.1 ms against 100.9 ms. The backend CI run `49227427266` on `4ff7481` passed all 1029 integration tests, including this one, and `src/backend` is unchanged since. It looks unstable on this machine. The cause was not investigated.
- The two e2e failures are in `e2e/meal-planner.spec.ts` (US5 "says how many dishes are left out", US6 "keeps the name, explains the removal"). Both failed again when the file was run alone. They belong to 030, not 010 or 011. `.github/workflows/frontend.yml` does not run Playwright, so CI does not show them.
- Not run: the 10 skipped e2e tests, the Compose stack checks, the 010 and 011 quickstarts, k6, accessibility and user sessions.

## 5. Spec and code divergence: Cooksnaps on account deletion
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

011 FR-035 (and 070 Edge Case 5) keep a deleted user's Cooksnaps, anonymised. The code deletes them:

- `AccountDeletionService.java:106` calls `cooksnaps.deleteAll(userId)`.
- `JdbcCooksnapCleanup.java:25` runs `DELETE FROM cooksnaps WHERE user_id = ?` and removes the files after commit.
- `features/profile/strings.vi.ts:172` lists "Ảnh nấu thử bạn đã đăng" under the items that will be deleted.
- `ReviewCooksnapOnDeletionIT.cooksnapsAreDeleted` asserts the deletion, and it passed in this run.

**Effect:** deleting an account today removes photos that the specification says are kept. This cannot be undone for the user. T098a and T098b stay open (owner Hiển). Chung should confirm with Hiển how 070 FR-019 and Edge Case 5 show a retained Cooksnap of a deleted user.

## 6. Other findings
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

| Finding | Effect | Tasks | Owner |
|---|---|---|---|
| Nothing sends `email_outbox` | Lock, suspension, ban and lift notices are stored but never e-mailed | 010 T152, T153, T160, T161 | Hiển |
| No unverified-account purge or retention job | FR-005 (delete after 7 days) and the retention periods are not met | 010 T154, T156, T162, T163, T165 | Hiển |
| No role change notice in the web app | The backend sends it; the user never sees it | 010 T113, T113a | Hiển |
| Expired session on the meal planner redirects to `/login` | Differs from the 010 session-expired edge case | 010 T026a, T054a | Dự |
| Dev stubs remain (`StubCurrentUser`, `X-Dev-User-Id`) | Should be removed before release | 010 T170–T172 | Hiển, Dự |
| Household default is not 2 | US5-4 of 011 is not met | 011 T106, T109 | Dự |
| No ingredient allergen data for scraped ingredients | Allergy filtering must not be claimed safe on that data | 011 T130b | team |

## 7. Follow-up
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

1. Duy reviews this report, the ticks and the two `Status` lines.
2. Hiển implements 011 T098a and T098b in a separate pull request.
3. The team decides whether the unbuilt 010 items in section 6 are built or recorded as known limitations of the release.
4. Dự checks the two e2e failures.

## 8. AI assistance
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

Claude Code classified the tasks, ran the tests and wrote these edits from Hiển's prompt (see the [AI log](../../../ai_log/ai_log_hien.md), Mục 60). Hiển has not yet checked the classification independently.

## Appendix: the 84 tasks that were open at `4d97787`
*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

### 010

| Task | Group | Evidence or gap |
|---|---|---|
| T026a | Not done | `MealPlannerPage` still redirects an expired session to `/login`; its test asserts the old behaviour. Owner C (Dự). |
| T054a | Not done | `MealPlannerPage.signIn` and `AddToPlanButton` do not branch on `status === 'guest'`. Owner C (Dự). |
| T064 | Done, ticked | `features/auth/__tests__/AppLayout.auth.test.tsx` (describe "spec 010 T064": US1-1, US1-4, back-forward cache) |
| T065 | Partial | Same file covers dialog, kept form, redirect and the offlineFirst route. No test for the `useBlocker` warning in the expired-session flow. |
| T066 | Partial | `e2e/auth-profile.spec.ts` covers sign-in with redirect and sign-out. No assertion that Back shows no member content. |
| T088 | Partial | Banner and resend are tested in `AppLayout.auth.test.tsx`. The `403 EMAIL_NOT_VERIFIED` case is neither handled nor tested. |
| T111 | Not done | No auth `SignInPrompt` test. `features/reviews/components/SignInPrompt.tsx` (070) is a separate, feature-local dialog. |
| T112 | Partial | `features/auth/__tests__/guards.test.tsx` covers US3-2, US3-3. A `403 ACCESS_DENIED` from the API does not lead to `/access-denied`. |
| T113 | Not done | No `RoleChangeNotice` component or test; `e2e/auth-profile.spec.ts` keeps it as `test.fixme`. Backend `RoleNoticeIT` exists. |
| T113a | Not done | `shared/api/client.ts` does not read `X-WikiCook-Role-Notice`. |
| T122 | Not done | No `features/auth/components/SignInPrompt.tsx` (see T111). |
| T131 | Not done | No `e2e/auth-reset.spec.ts` or equivalent reset journey. Unit tests for forgot and reset pages exist. |
| T139 | Done, ticked | `CookieOAuth2AuthorizationRequestRepositoryTest` |
| T140 | Done, ticked | `GoogleSignInServiceTest` (display names); the redirect and R7 table cases are in `GoogleSignInIT` |
| T141 | Done, ticked | `GoogleSignInIT` |
| T142 | Done, ticked | `GoogleTakeoverIT` |
| T143 | Done, ticked | `GoogleUnavailableIT`, `GoogleNotConfiguredIT` |
| T144 | Cancelled | Cancelled 2026-12-05 with T149a. |
| T145 | Done, ticked | `AuthCallbackPage.test.tsx`; button links and `error` messages in `LoginPage.test.tsx` and `RegisterPage.test.tsx` |
| T146 | Partial | `AccountResetEvent` exists and `GoogleSignInService` publishes it in the takeover transaction. `AccountPurgeService` does not exist (needed by T163). |
| T147 | Done, ticked | `CookieOAuth2AuthorizationRequestRepository` |
| T149 | Done, ticked | `GoogleOAuthConfig`, `GoogleOAuthConfigurer`, `GoogleLoginHandlers`, `GoogleAuthorizationRequestResolver` |
| T149a | Cancelled | Cancelled 2026-12-05 (Duy approved removing `intent=reauth`). |
| T152 | Not done | No `OutboxDispatcher` or IT. |
| T153 | Not done | No `NotificationTemplatesTest`. |
| T154 | Not done | No unverified-account purge job: FR-005 (delete after 7 days) is not implemented. |
| T156 | Not done | No retention job or IT. |
| T160 | Not done | `resources/mail/` has only verify-email, reset-password, reauth-email. |
| T161 | Not done | Rows are written to `email_outbox` (`AccountAdminService`, `SignInThrottle`, `SuspensionExpiryJob`) but nothing sends them. |
| T162 | Not done | No `AuthJobsConfig`; `SuspensionExpiryJob` schedules itself. |
| T163 | Not done | No `UnverifiedAccountPurgeJob` or `AccountPurgedEvent`. |
| T165 | Not done | No `AuthRetentionJob`. |
| T169 | Not done | No 060 listener for `AccountResetEvent`; only 011 `AccountResetCleaner` listens. Owner B (Duy). |
| T170 | Not done | `devstub` `StubCurrentUser`, `DevUserProvisioner` and `X-Dev-User-Id` remain. |
| T171 | Partial | `StubDietaryProfile` is gone; `DevStubConfig`, `DevStubProperties` and the package remain (depends on T170). |
| T172 | Not done | `perf/meal-planner.k6.js` still sends `X-Dev-User-Id`. |
| T173 | Not done | No `perf/auth-sign-in.k6.js`. |
| T174 | Needs people or environment | BCrypt and load measurement not run. |
| T176 | Not done | No `NoSecretInLogsIT`. |
| T177 | Not done | No `TransportDefaultsIT`. |
| T178 | Needs people or environment | `TODO(HOSTING)` still open (Hiển, Dự). |
| T179 | Needs people or environment | Needs a TLS environment (T178). |
| T180 | Partial | `e2e/auth-profile.spec.ts` checks 360 px for login, register, account-status; forgot and reset pages are not covered. |
| T181 | Not done | No keyboard/label journey for the auth forms (`account-security.spec.ts` covers password change only). |
| T182 | Needs people or environment | axe and screen-reader pass not recorded for auth screens. |
| T185 | Partial | lint (0 errors), 1326 Vitest tests and build pass; Playwright has 2 failures in `meal-planner.spec.ts` (030, section 4). |
| T186 | Partial | `docs/test/010-user-authentication-roles-acceptance.md` records part of Q1–Q47 only. |
| T187 | Needs people or environment | No user session held. |
| T188 | Not done | No `docs/test/010-user-authentication-roles-traceability.md`. |
| T189 | Not done | The list of documents to fix is not recorded in the acceptance file. |

### 011

| Task | Group | Evidence or gap |
|---|---|---|
| T001 | Done, ticked | Jira keys recorded; PR #84 approved by Hưng (Duy commented, did not approve); feature branches exist; `Status` updated by this task |
| T036 | Not done | No `DietaryProfilePage.session.test.tsx`. |
| T038 | Done, ticked | `DietaryProfilePage.test.tsx` (US1-2, US1-4, US1-5, FR-010a) |
| T057 | Done, ticked | `PublicProfileStatusIT` |
| T067 | Done, ticked | `PublicProfileService`, verified by `PublicProfileIT` and `PublicProfileStatusIT` |
| T098a | Not done | `AccountDeletionService` still calls `cooksnaps.deleteAll`; `JdbcCooksnapCleanup` remains; `ReviewCooksnapOnDeletionIT` asserts deletion (section 5). |
| T098b | Not done | `strings.vi.ts` still lists cooking photos under `deletedItems` (section 5). |
| T103 | Done, ticked | `DietRuleContractIT` |
| T105 | Partial | `PreferencesNeverRemoveIT` covers the 030 picker; the 031 part is missing. |
| T106 | Not done | `ServingsPolicyTest` still expects the recipe servings when household size is empty. Owner C (Dự). |
| T108 | Not done | No `checklists/hard-rules-review.md`. |
| T109 | Not done | `ServingsPolicy` default is unchanged. Owner C (Dự). |
| T111 | Partial | Reset takeover is covered by `GoogleTakeoverIT`; no `AccountPurgedEvent` (010 T163), no `AvatarCleanupListenerIT`. |
| T113 | Not done | No `ProfileLogLeakIT`. |
| T115 | Not done | No `AdminAccountPanel.test.tsx`. |
| T117 | Partial | `AccountResetCleaner` removes the avatar after commit on reset; purge event not handled (010 T163). |
| T120 | Not done | No `AdminAccountPanel`. |
| T121 | Done, ticked | `PasswordField` in both password forms; `TextField` in `NumberField` and `EditProfilePage` |
| T122 | Not done | No `DietaryCatalogChangesIT`. |
| T124 | Partial | `DietaryProfilePage.test.tsx` covers the merged-ingredient notice only. |
| T125 | Not done | No `DietaryCatalogChanges` service. |
| T128 | Not done | No `AuthorDirectoryIT`. |
| T129 | Not done | No `AuthorDirectory`. |
| T130 | Not done | Only 011 pages handle `PROFILE_UNAVAILABLE`; 020, 030, 031 UIs do not. Owners B, C. |
| T130a | Partial | Reviews show "Người dùng đã xóa" (`ReviewCard.test.tsx`); recipe page and `collections` in T086/T091 not shown. |
| T130b | Not done | No `tools/angingon-scraper/mappings/ingredients.csv`; allergy filtering must not be claimed safe on scraped data. |
| T131 | Partial | US1–US4 journeys are in `auth-profile.spec.ts` and `account-security.spec.ts`; no full keyboard pass. |
| T132 | Not done | No record that gaps 011-A…M were checked. |
| T133 | Not done | No record of the string and error-code review. |
| T134 | Not done | No `perf/profile.k6.js`; NFR-001 unmeasured. |
| T135 | Needs people or environment | No user session held (SC-001). |
| T137 | Done, ticked | `full-schema.md` has the V211 tables and columns, the 10–240 check and V211 in migration order |
| T138 | Done, ticked | `use-case-specification.md` has `AF 4.12`; no "Proposed" flow left in the 011 section |
| T140 | Partial | `mvn clean verify` and the frontend suites ran (section 4); the 011 quickstart was not run. |
