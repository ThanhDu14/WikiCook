# SCRUM-100 – Close the known gaps of Sprint 04 (`010` + `011`)

*Performed by: Mai Văn Hiển (MaiHien3507) | Reviewed by: Lê Quốc Hưng (LqHung06, pending) | Edited by: Mai Văn Hiển (MaiHien3507)*

> **Where this goes.** `docs/management/reports/sprint-05/sprint-05-report.md` exists only on the unmerged branch `origin/docs/SCRUM-91-sprint-05-planning` (v0.2, Hưng). To avoid editing an unmerged file of someone else, this part is a separate file. Hưng can paste Section 1 into the Sprint 05 report (Section 4, "Known gaps and limits") when that branch is merged. Sections 2 and 3 are handover notes for the Definition of Done of `SCRUM-100`.
>
> **Status of this file (02/12/2026): draft.** The three branches below are **not pushed and have no PR yet**; the PR numbers and the review of Hưng are left empty on purpose.

## 1. Closing the known gaps of Sprint 04 (`sprint-04-report.md`, Section 4.5)

Source of the gaps: `docs/management/reports/sprint-04/sprint-04-report.md`, Section 4.5, as merged at `main @ da8ed04`. Jira: `SCRUM-100` (due 06/12/2026). Spec Kit changes and the acceptance criteria: `specs/010-user-authentication-roles/`, `specs/011-user-profile-dietary/`, `docs/test/scrum-100-acceptance-criteria.md`.

| Gap (Section 4.5) | Status | Branch / PR | Evidence measured on 02/12/2026 | What remains |
|---|---|---|---|---|
| Google `intent=reauth` (T149a, T144) | **Built and tested with a fake Google (WireMock). Not shown with the real Google.** | `feature/SCRUM-100-google-reauth` (`442a93e`); PR: not opened | `GoogleReauthIT` 16 tests; with the Google, takeover, unavailable and not-configured tests: 54 integration tests green; `mvn clean verify`: `wikicook-app` 656 unit + 686 integration tests, JaCoCo thresholds met | **T149b ran with the real Google on 03/12/2026 and failed** (see Section 1a): Google honours `prompt=login` but its ID token has no `auth_time`. *Status on 02/12/2026, before that run: blocked, not checked.* A token without `auth_time` is refused, so a real Google that does not return it makes every Google re-authentication fail, never succeed by mistake. Quickstart Q42 counts as passed with the fake Google only |
| Password change, first password for a Google account, account deletion, account closure (011 US3, US4), and the "coming soon" menu entries | **Built, back end and front end** | `feature/SCRUM-100-password-account-deletion` (`eaba418`, `e3a896f`, `4e2d376`, `b957767`, `af855d9`); PR: not opened | Back end `mvn clean verify`: `wikicook-app` **672 unit + 744 integration tests**, JaCoCo met. Front end: Vitest **123 files / 955 tests**, `eslint` 0 errors (2 old warnings), `tsc -b` and `vite build` clean; Playwright `account-security.spec.ts` 5/5 on the fake API. On the Docker Compose stack from clean data (`docker compose down -v` then `up -d --build`): wrong current password ×5 → 422, sixth try 429 `PASSWORD_CHECK_LIMITED` with `Retry-After: 900`, sign-in still 200, the counter is shared with `/auth/reauthenticate` (Q41); after a change the second session gets 401 and the first 200; delete → account, draft recipe and meal plan gone, same email registers again (201); a banned account closes itself with the `closureToken` (204, reuse 410, only a hash in `blocked_emails`, register again refused) | `collections` (spec 080, `V502`) do not exist on `main`: **SC-006 and SC-008 of 011 are not closed**, T130a stays open. Showing "Người dùng đã xóa" on the recipe page belongs to spec 060. Google re-authentication for US3-6 and US4-1 is covered with the fake Google only (T149b). Decision pending: stand-in `JdbcCooksnapCleanup` (see Section 3) |
| `Content-Security-Policy` (T175) | **Done and checked in a real browser** | `feature/SCRUM-100-nginx-csp` (`e3d8224`, `0413ea5`); PR: not opened | `curl -I` on `/`, `/shopping-list`, `/assets/<hashed file>`, a 404 asset, `/api/…` and `/actuator/health`: all carry the CSP and `Referrer-Policy: no-referrer`. Playwright against the nginx of the Compose stack: `csp.spec.ts` 12/12 and `stack-account.spec.ts` 3/3 (US3/US4 in a real browser) in the last run; `csp.spec.ts` was also run twice before the second spec existed. A real recipe photo from `cdn.angingon.com` loads under `no-referrer` (800 px wide, no CSP violation) | Google Sign-In is a top-level navigation (research R7), so the CSP lists no Google source; with no real Google client the button was checked only up to `/login?error=google_unavailable`. A real Cooksnap (a PNG copied into the `media` volume, with a seeded recipe and review) is shown on the recipe page without a CSP violation (`csp.spec.ts` 13/13 on 03/12/2026); the `blob:` preview is covered by a probe. `meal-planner.spec.ts` has two failures that are on `main` already (see Section 4) |
| Report to Duy (`SCRUM-109`): `UC-011-03`, `UC-011-04`, `[OQ-011-09]` | **Draft ready, not sent** | Section 2 below | – | Hiển sends it |

### 1a. Real Google results (03/12/2026) and the decision for Google-only accounts

Run by Hiển by hand against the real Google (steps in `docs/test/google-real-client-guide.md`). Only what was reported is recorded here.

| Check | Result on 03/12/2026 |
|---|---|
| Quickstart 010 Q30, Q31, Q32, Q33, Q34, Q43 | **Passed** with the real Google |
| CSP, button "Tiếp tục với Google" (C-8) | **Passed** with the real Google |
| T149b: does the real Google return `auth_time`? | **Failed.** Google forced the password to be typed again (`prompt=login` is honoured) but the ID token has **no `auth_time`**. Backend log: "Google re-authentication refused: the ID token has no auth_time" |
| Quickstart 010 Q42 (Google-only account re-authenticates with Google) | **Failed by the current design**: every Google re-authentication is refused. The design is closed on failure, so nothing was accepted by mistake |

**Decision (research 010 R7, item 40, option A).** A Google-only account re-authenticates with a **one-time link sent to the e-mail of the account**, instead of re-authenticating with Google. The specs 010 (FR-022b, R7, R10) and 011 (FR-029, FR-031, US3-6, US4-1, R10, R11) were changed first and are **approved by Duy on 05/12/2026**. The new acceptance criteria are E-1 … E-12 in `docs/test/scrum-100-acceptance-criteria.md`, Section 1b. `intent=reauth` (T149a) stays in the code, unused by the UI, until the team decides to keep or remove it (proposal in 010 `tasks.md`, T149a).

### 1b. Built after the decision (03/12/2026)

| Item | Status | Branch | Evidence |
|---|---|---|---|
| `?reauth=done&reauth=cancelled` bug in `GoogleLoginHandlers.reauthTarget` | **Fixed**, test first | `feature/SCRUM-100-google-reauth` (`b7431ee`) | `GoogleReauthIT` 17 tests (the new one failed before the fix); `mvn clean verify` 656 unit + 687 integration, JaCoCo met |
| E-mail link re-authentication for Google-only accounts | **Built, back end and front end** | `feature/SCRUM-100-reauth-email-link` (`78e3f14`, from the password/deletion branch) | `ReauthEmailLinkIT` 14 (12 of 12 failed before the code), `ReauthEmailLinkServiceTest` 5; `mvn clean verify` 678 unit + 758 integration, JaCoCo met; Vitest 124 files / 963 tests, `eslint` 0 errors, `tsc -b` clean, Playwright 45 passed (2 failures of `meal-planner.spec.ts` already on `main`); `e2e/reauth-email.spec.ts` 4/4 on the fake API |
| Same flow on Docker Compose from clean data | **Checked with `curl` and Mailpit, not in a browser** | same | link mailed to the account address, confirm without bearer 204, reuse 410, hash only in the database, 4th request 429, password account 409, set password 204 and delete 204 after the link |

**Not done.** `e2e/stack-account.spec.ts` (browser on Compose) is on the nginx-csp branch, so the browser check of the link flow on Compose was not run. `intent=reauth` (T149a) is kept, unused by the UI; keep or remove is open (010 T197, 011 T148). The Spec changes of Section 1a wait for Duy's approval.

### 1c. Duy's answers (05/12/2026) and what was done

| Question | Duy's answer | Done |
|---|---|---|
| Option A (e-mail link) for Google-only accounts | **Approved** | Specs 010, 011 now say "approved by Duy on 2026-12-05" |
| Remove `intent=reauth`? | **Yes, after option A runs in a browser on Compose** | Option A ran in a real browser on Docker Compose from clean data: `e2e-stack/stack-reauth-email.spec.ts` 3/3 (`feature/SCRUM-100-reauth-email-link`, `417d9fa`). The browser run found a real bug (the API client did not send the bearer on the request; the fake API had hidden it), fixed test first. UI part removed (`a33a229`). The back end part was never in `main`: PR B (`feature/SCRUM-100-google-reauth`) is not to be opened; its fate is Hiển's choice. C4 flow to draw: link e-mail (Section 3 below) |
| `NFR-010` (CSP, `Referrer-Policy`) | **Approved** | Spec 010 `NFR-010` is approved; no change needed |
| `JdbcCooksnapCleanup` | **Accepted for now; Chung (owner of 070) must confirm** that deleting a user deletes the Cooksnaps, and fix edge case 5 of spec 070 (it says `SET NULL`) | **Open, waits for Chung.** Later: move the clean-up into the review module to drop the `profile` → `review.service.StorageService` dependency |
| Line AF 3.6, 3.7 in the note to Duy was out of date | Fix it | Fixed in Section 2 |

**Q22 in full, after the T164 fix (05/12/2026): passed, 25 of 25** (`docs/test/q22-compose.sh`, twice from `docker compose down -v`, on a throwaway merge of the e-mail link, suspension-expiry and nginx-csp branches). Published and archived recipes stay with no author; drafts, pending recipes and the open revision go; the review stays anonymous and the recipe's 5.00 / 2 does not move; the user's Cooksnap row and file and the avatar file go, another person's Cooksnap stays and loads; allergens, meal plan and shopping list go; one `ACCOUNT_DELETED` audit row with no e-mail or name; the same e-mail registers again. Data was seeded with SQL, not through the recipe, review and Cooksnap screens. `collections` (spec 080) are still missing, so SC-006 and SC-008 stay open.

**Gap not in this issue.** Moderator hide/restore of reviews (spec 100), the post-cooking review prompt, and the meal planner expired-session handling (T026a, T054a) were not part of `SCRUM-100` and are unchanged.

## 2. Draft note for Duy (`SCRUM-109`) – to be sent by Hiển *(Vietnamese, for the team chat)*

> **Gửi Duy (SCRUM-109)** – SCRUM-100 đổi gì với `UC-011-03`, `UC-011-04` và `[OQ-011-09]` trong `use-case-specification.md`. *Chỉ ghi "đã chạy" cho điều đã có test xanh ngày 02/12/2026; PR chưa mở nên chưa có số PR.*
>
> **UC-011-03 – Đổi hoặc đặt mật khẩu**
> - Dòng "Implementation status" nay đã sai (ghi chưa có endpoint). Thực tế có `POST /api/v1/me/password` và `POST /api/v1/me/password/initial`, trả `204`.
> - Mã lỗi thật: `INVALID_CURRENT_PASSWORD` (422), `PASSWORD_SAME_AS_CURRENT` (422), `PASSWORD_NOT_SET` và `PASSWORD_ALREADY_SET` (409), `REAUTH_REQUIRED` (403), `VALIDATION_ERROR` (400, `errors[]` theo trường `newPassword`, `confirmPassword`), `PASSWORD_CHECK_LIMITED` (429, có `retryAfterSeconds` và header `Retry-After`).
> - AF 3.2 (429) nay chạy thật: 5 lần sai trong 15 phút, lần thứ 6 bị chặn 15 phút, không khóa đăng nhập, bộ đếm dùng chung với `POST /auth/reauthenticate` (bảng `password_check_failures`).
> - AF 3.6, 3.7 (xác thực lại của tài khoản chỉ Google): **đã đổi (03/12/2026)**. Google thật ép nhập lại mật khẩu nhưng ID token không có `auth_time` (T149b không đạt), nên tài khoản chỉ Google xác thực lại bằng link một lần gửi tới email của tài khoản (spec 010 FR-022b). Backend `intent=reauth` không vào `main`. Câu "chưa kiểm với Google thật" cũ không còn đúng.
>
> **UC-011-04 – Xóa tài khoản**
> - Nay có `POST /api/v1/me/deletion` (bearer, cần xác thực lại trong 5 phút) và `POST /api/v1/account-closure` (route công khai, thay bearer bằng `closureToken`), cùng trả `204`.
> - Mã lỗi thật: `CONFIRMATION_MISMATCH` (422), `REAUTH_REQUIRED` (403), `ACCOUNT_SUSPENDED` (403, có `endsAt`), `LAST_ADMINISTRATOR` (409), `ACCOUNT_STATE_CHANGED` (409), `TOKEN_INVALID` (410), `PASSWORD_CHECK_LIMITED` (429), `USER_NOT_FOUND` (404).
> - `POST /auth/reauthenticate` nay đếm mật khẩu sai và trả 429 (AF 4.12).
> - Một transaction duy nhất; lỗi giữa chừng thì tài khoản và `closureToken` còn nguyên (kiểm bằng test buộc từng bước ném lỗi). Công thức đã xuất bản và đã lưu trữ ở lại, tác giả NULL; bản nháp, chờ duyệt, cần sửa, bị từ chối và revision đang mở bị xóa; review ở lại ẩn danh, điểm công thức không đổi; cooksnap bị xóa cả file; hồ sơ ăn uống, meal plan, shopping list xóa theo `CASCADE`. Tài khoản bị cấm chỉ để lại hash email trong `blocked_emails`.
> - **Chưa kiểm:** bộ sưu tập (spec 080, `V502` chưa có) nên SC-006 và SC-008 của 011 chưa đóng hẳn; hiển thị "Người dùng đã xóa" ở trang công thức thuộc spec 060.
> - `[OQ-011-07]` (cooksnap): `V501` đặt `cooksnaps.user_id` là `SET NULL`, không phải `CASCADE`. Hiển đề xuất stand-in xóa dòng và file trong 011 cho tới khi 070 có bean riêng – **cần Duy và Chung xác nhận** (🕓 #4 của 011).
>
> **`[OQ-011-09]`**
> - Mục 1 (4 endpoint chưa có): **đóng**.
> - Mục 2 (`/auth/reauthenticate` chưa đếm sai): **đóng**.
> - Mục 3 (`intent=reauth`): **đổi** – code đã có, còn mở một phần vì chưa kiểm với Google thật (T149b).
> - Mục 4, 5: không đổi (ngoài phạm vi SCRUM-100).
> - Status: giữ **Open (một phần)** cho tới khi T149b xong.
>
> **Cập nhật 03/12/2026 – thay đổi spec cần Duy duyệt (xác thực lại của tài khoản chỉ Google).** Google thật trả `auth_time` không có (T149b không đạt), nên AF 3.6, 3.7 của `UC-011-03` và bước xác thực lại của `UC-011-04` đổi từ "xác thực lại với Google" sang "link một lần gửi tới email của tài khoản". Danh sách thay đổi spec đã làm trước, chờ duyệt:
> 1. 010 `spec.md`: Clarification mới; FR-022a (Administrator không có mật khẩu); FR-022b (link email: hiệu lực 10 phút, dùng một lần, chỉ lưu hash, gắn với phiên đã xin, giới hạn 3 lần/15 phút, thông báo trung tính, một lỗi chung).
> 2. 010 `research.md`: R7 (kết quả T149b và quyết định, bảng luồng), R10, bảng cuối mục 40.
> 3. 010 `data-model.md`: `one_time_tokens.session_id`, purpose `REAUTH_EMAIL`, `email_send_requests` purpose `REAUTH_EMAIL` (`V105`); `contracts/openapi.yaml`: `POST /auth/reauth/email-link` (202, 409 `REAUTH_PASSWORD_REQUIRED`, 429), `POST /auth/reauth/email-link/confirm` (công khai, 204, 410); `contracts/integration.md`; `quickstart.md` Q42; `plan.md` giai đoạn 11; `tasks.md` T149a, T149b, T190–T199.
> 4. 011 `spec.md`: Clarification, FR-029, FR-030, FR-031, US3-6, US4-1, US4-2, Assumptions; `research.md` R10, R11, mục 20; `contracts/integration.md`, `openapi.yaml`; `quickstart.md` Q20, Q21; `plan.md` giai đoạn 10; `tasks.md` 🕓 #20, T141–T148.
> 5. ~~Cần Duy nói: giữ hay gỡ `intent=reauth`~~ **Duy trả lời 05/12/2026: gỡ**, sau khi cách A chạy bằng trình duyệt trên Compose (đã chạy, 3/3). Nhớ vẽ lại luồng C4 theo link email.
> 6. `UC-011-03` AF 3.6, 3.7 và `[OQ-011-09]` mục 3: nên sửa theo cách A; mục 3 có thể **đóng** khi cách A chạy trên Compose bằng trình duyệt (hiện mới kiểm bằng `curl` và Mailpit).
>
> **NFR mới của spec 010:** Hiển thêm `NFR-010` (CSP và `Referrer-Policy` ở nginx). Spec này cần Duy duyệt cùng các thay đổi còn chờ.

## 3. Handover note for the C4 model (`SCRUM-110`, "báo Hiển") *(Vietnamese)*

Component mới sau SCRUM-100, để vẽ vào C4 Level 3 (Backend) và Level 2 (Frontend, hạ tầng):

**Backend – module `auth` (010)**
- `auth.api`: `AccountGuard`, `SessionControl`, `PasswordService` (interface mới cho 011).
- `auth.service`: `AccountGuardImpl`, `SessionControlImpl`, `PasswordServiceImpl`, `PasswordCheckLimiter` (bảng `password_check_failures`), `GoogleReauthService` (đóng dấu `user_sessions.reauthenticated_at`); `ReauthServiceImpl` nay gọi `PasswordService.checkCurrent`.
- `auth.security`: `GoogleAuthorizationRequestResolver` (nhánh `intent=reauth`: `prompt=login`, `claims` xin `auth_time`), `CookieOAuth2AuthorizationRequestRepository` (lưu `sid` và thời điểm bắt đầu trong cookie `wc_oauth` ký HMAC), `GoogleLoginHandlers` (kết thúc reauth: không tạo phiên), `PublicRoutes` (thêm `POST /api/v1/account-closure`); `GoogleStartController`.

**Backend – module `profile` (011)**
- `controller`: `PasswordController` (`/me/password`, `/me/password/initial`), `AccountDeletionController` (`/me/deletion`), `AccountClosureController` (`/account-closure`).
- `service`: `PasswordChangeService`, `AccountDeletionService` (một `@Transactional`, thứ tự theo research R11).
- `port`: `AuthoredRecipeCleanupPort` + `JdbcAuthoredRecipeCleanup`, `CooksnapCleanupPort` + `JdbcCooksnapCleanup` (stand-in, chờ 060 và 070), `AuditWriterAdapter` (`ProfileAuditPort` → `AuditWriter`).
- `repository`: `UserCredentialRepository`, `AccountRowRepository`.
- Phụ thuộc mới: `profile` → `auth.api` (`AccountGuard`, `SessionControl`, `PasswordService`, `ReauthService`, `ClosureTokens`, `BlockedEmails`, `AuditWriter`) và → `review.service.StorageService` (xóa file cooksnap, tạm thời).

**Frontend**
- `features/profile`: `SecurityPage`, `DeleteAccountPage`, `AccountClosurePage`, `GoodbyePage`; component `ChangePasswordForm`, `SetPasswordForm`, `GoogleReauthStep`, `DeletionSummary`, `ConfirmDeletionForm`; `api/accountApi.ts`; route `profile/security`, `profile/delete` (cần đăng nhập), `account-closure`, `goodbye` (công khai); `AccountStatusPage` thêm link đóng tài khoản.

**Hạ tầng**
- `src/frontend/nginx.conf` + `nginx-security-headers.conf` (CSP và `Referrer-Policy: no-referrer`, một file `include` ở cấp `server` và ở `/`, `/assets/`; `Dockerfile` copy file này).
- Luồng mới cần vẽ: SPA → `GET /api/v1/auth/oauth2/google?intent=reauth` → Google → callback → `reauthenticated_at` (không tạo phiên).

## 3b. Finding while checking US4 on the Compose stack (03/12/2026) – fixed (T164)

**Fixed the same day** on `feature/SCRUM-100-suspension-expiry` (`fc9a792`, see PR E in `scrum-100-pr-descriptions.md`): a scheduled sweep every 5 minutes, `finishExpired` at e-mail sign-in and at the bearer check, test first (`SuspensionExpiryJobIT`, 9 of 12 red before the code), Q24 re-run green on a clean Compose stack. The text below describes the state before the fix.

Quickstart Q24 ("an account whose suspension has ended can delete itself", 011 FR-037a) **does not hold on the real stack**: after `ends_at` has passed, e-mail sign-in, the old bearer and `POST /me/deletion` all still answer 403 `ACCOUNT_SUSPENDED`, because `SuspensionExpiryJob` has no `@Scheduled` and `SignInService` never calls `finishExpired` (spec 010 task T164, not built). The integration tests are green only because they set the state directly. This is not part of the `SCRUM-100` list; details and a proposal are in `docs/test/010-user-authentication-roles-acceptance.md`. Decision needed: fix it inside `SCRUM-100` or open a separate issue.

## 4. Test state not caused by this work

- `e2e/meal-planner.spec.ts` has two failing tests on `main` (checked by running them with the original Playwright config): "says how many dishes are left out, then opens the import" (known: `routes.tsx` redirects `shopping-list/import`) and "keeps the name, explains the removal and offers Thay món / Xóa" (US6-1, US6-2). The second one is **not** in the list that was recorded before; it fails without any change of this work. Neither is counted against `SCRUM-100`.
- `mvn clean verify` on the merged state of the three branches: `wikicook-app` **674 unit + 761 integration tests**, `BUILD SUCCESS`, JaCoCo met (`wikicook-ai` 60 unit + 27 integration, 2 skipped, as before).
- The Compose stack was started from clean data (`docker compose down -v`) and all three branches were merged on a throwaway local branch (`tmp/scrum-100-integration`, not pushed) for the checks above. Each branch alone builds and passes its own tests; the stack checks need the three together.
