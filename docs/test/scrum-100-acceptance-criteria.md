# SCRUM-100 – Tiêu chí nghiệm thu: đóng known gap Sprint 04 mục 4.5 (010 + 011)

*Người làm: Mai Văn Hiển (`@MaiHien3507`) | Người duyệt: Lê Quốc Hưng (`@LqHung06`) | Hạn: 06/12/2026*
*Trạng thái tài liệu: **bản nháp của giai đoạn A (Spec Kit), 02/12/2026, chờ duyệt**. Cột "Kết quả" để trống tới khi chạy thật ở giai đoạn B; không tick khi chưa chạy.*

Nguồn: `docs/management/reports/sprint-04/sprint-04-report.md` mục 4.5; `specs/010-user-authentication-roles/` (R2, R7, R17, T144, T149a, T149b, T175, T175a); `specs/011-user-profile-dietary/` (US3, US4, FR-027–FR-038, SC-005, SC-006, R10, R11, T072a–T102, T130a). Thư mục `specs/` là bản chính; `src/specs/` là bản chép cũ từ PA2 (chỉ `spec.md` và `checklists`, cũ hơn từ 24/10/2026) nên không sửa.

Quy ước cột **Loại**: `WM` = chạy với WireMock (không chứng minh Google thật); `IT` = integration test Testcontainers; `UT` = unit test; `FE` = Vitest trên `msw`; `E2E` = Playwright; `MAN` = kiểm tay trên Docker Compose; `GOOGLE` = cần Google client thật (T178), đang 🚧 CHẶN.

---

## 1. Xác thực lại bằng Google (`intent=reauth`) – spec 010 T144, T149a, T149b

| # | Tiêu chí | Cách kiểm | Loại | Kết quả |
|---|---|---|---|---|
| R-1 | `GET /auth/oauth2/google?intent=reauth` gửi tới Google tham số `prompt=login` và `claims={"id_token":{"auth_time":{"essential":true}}}` | `GoogleReauthIT` đọc URL chuyển tới từ WireMock/redirect | IT, WM | |
| R-2 | `intent` không phân biệt hoa thường (`reauth`, `REAUTH`) | `GoogleReauthIT` (FR-022b) | IT, WM | |
| R-3 | Bắt đầu: không có `wc_rt` hợp lệ → `/login`; có thì `sid` và thời điểm bắt đầu nằm trong cookie `wc_oauth` có HMAC | `GoogleReauthIT`, `CookieOAuth2AuthorizationRequestRepositoryTest` (mở rộng) | IT, UT | |
| R-4 | Callback không có `wc_rt` (`SameSite=Strict`) vẫn tìm được phiên từ `wc_oauth` | `GoogleReauthIT` | IT, WM | |
| R-5 | ID token **thiếu** `auth_time` → từ chối như hủy: về `redirect` với `?reauth=cancelled`, `reauthenticated_at` không đổi | `GoogleReauthIT` | IT, WM | |
| R-6 | `auth_time` **sớm hơn** thời điểm bắt đầu → `?reauth=cancelled` | `GoogleReauthIT` | IT, WM | |
| R-7 | `google_sub` của Google khác `google_sub` của tài khoản trong phiên → `?reauth=cancelled`, không đổi gì | `GoogleReauthIT` | IT, WM | |
| R-8 | Thành công: đặt `user_sessions.reauthenticated_at` của đúng phiên, chuyển về `redirect`; **không** tạo phiên mới, không đổi cookie `wc_rt`, không ghi `SIGN_IN_SUCCEEDED`, không cập nhật `last_sign_in_at` | `GoogleReauthIT` đếm `user_sessions`, `audit_logs` trước và sau | IT, WM | |
| R-9 | Sau R-8, `ReauthService.requireRecent(sessionId, 5 phút)` qua; quá 5 phút thì `403 REAUTH_REQUIRED` | `GoogleReauthIT` với `Clock` cố định | IT | |
| R-10 | Hủy ở Google, Google lỗi hoặc timeout 5 giây, cookie `wc_oauth` bị sửa → `?reauth=cancelled`, vẫn đăng nhập, không về `/login` | `GoogleReauthIT` | IT, WM | |
| R-11 | Chưa cấu hình `WIKICOOK_GOOGLE_CLIENT_ID` thì `intent=reauth` vẫn về `?reauth=cancelled` (hành vi hiện có giữ nguyên) và ứng dụng khởi động | `GoogleNotConfiguredIT` | IT | |
| R-12 | Đăng nhập Google thường (`intent` vắng hoặc `sign_in`) không đổi: `GoogleSignInIT`, `GoogleTakeoverIT`, `GoogleUnavailableIT` vẫn xanh | `mvn verify` | IT | |
| R-13 | T144 xanh; test được viết trước và đã chạy FAIL trước khi có code (ghi output) | Log chạy Red → Green | IT | |
| R-14 | **Google thật** trả `auth_time` khi gửi `claims` và `prompt=login` ép đăng nhập lại (research R7, mục 40) | T149b, Q42 | GOOGLE | **🚧 CHẶN** (cần T178). Báo cáo ghi "chưa kiểm với Google thật"; WireMock xanh không thay thế |

Quickstart: Q42 đạt với `WM` ở T149a; chỉ tính là đạt với Google thật sau R-14. Ràng buộc an toàn: nếu R-14 thất bại thì R-5 làm mọi lần xác thực lại Google bị từ chối, không có đường chấp nhận nhầm.

---

## 2. Đổi, đặt mật khẩu và xóa, đóng tài khoản – spec 011 US3, US4

### 2.1. US3 – đổi mật khẩu, đặt mật khẩu đầu tiên

| # | Tiêu chí | Cách kiểm | Loại | Kết quả |
|---|---|---|---|---|
| P-1 | **US3-1** Tài khoản có mật khẩu thấy "Đổi mật khẩu" (mật khẩu hiện tại, mật khẩu mới, xác nhận); `POST /me/password` thành công → `204` | `PasswordChangeIT`; `SecurityPage.test.tsx` | IT, FE | |
| P-2 | **US3-2** Mật khẩu hiện tại sai → `422 INVALID_CURRENT_PASSWORD`, thông báo chung, không đổi `password_hash`; không dùng 401 (client tự refresh và gửi lại 401) | `PasswordChangeServiceTest`, `PasswordChangeIT` | UT, IT | |
| P-3 | **US3-2 / FR-030** Lần sai thứ 5 trong 15 phút vẫn `422`; lần kế tiếp `429 PASSWORD_CHECK_LIMITED` kèm `retryAfterSeconds`; **đăng nhập không bị khóa**; hết 15 phút thử lại được | `PasswordCheckLimitIT` | IT | |
| P-4 | **US3-3** Mật khẩu mới vi phạm quy tắc của 010 → `400 VALIDATION_ERROR` theo trường; trùng mật khẩu hiện tại sau NFC → `422 PASSWORD_SAME_AS_CURRENT`, `checkCurrent` gọi đúng một lần (không tính lỗi giả) | `PasswordChangeServiceTest`, `PasswordChangeIT` | UT, IT | |
| P-5 | **US3-4 / SC-005 / FR-028** Hai phiên JWT thật, đổi ở phiên A: 100% phiên khác bị từ chối ở request kế tiếp, phiên A tiếp tục | `PasswordSessionRevocationIT` | IT | |
| P-6 | **US3-5** Tài khoản chỉ Google (`password_hash` NULL): `/me/password` → `409 PASSWORD_NOT_SET`; màn hiện "Đặt mật khẩu" không có ô mật khẩu hiện tại; `POST /me/password/initial` → `204`, sau đó đăng nhập email được, màn đổi thành "Đổi mật khẩu"; phiên khác bị đăng xuất | `PasswordChangeIT`, `PasswordSessionRevocationIT`, `SecurityPage.test.tsx` | IT, FE | |
| P-7 | **US3-6** Đặt mật khẩu cần xác thực lại trong 5 phút: thiếu → `403 REAUTH_REQUIRED`, giao diện chuyển tới `GET /auth/oauth2/google?intent=reauth`; `?reauth=cancelled` hiện lý do | `PasswordChangeIT` (`ReauthService` thật + WireMock), `SecurityPage.test.tsx` | IT, FE, WM | |
| P-8 | Tab cũ: đã có mật khẩu mà gọi `/initial` → `409 PASSWORD_ALREADY_SET`; hai request đồng thời chỉ một thắng (`UPDATE … WHERE password_hash = :hashCũ`) | `PasswordChangeIT` | IT | |
| P-9 | FR-042: audit `PASSWORD_CHANGED`, `PASSWORD_SET` không có `details`; không có mật khẩu trong log | `PasswordAuditIT`, `ProfileLogLeakIT` | IT | |
| P-10 | Không giữ transaction trong lúc chạy BCrypt (R10) | `PasswordChangeServiceTest` | UT | |
| P-11 | Tài khoản `SUSPENDED`, `BANNED` nhận 403 ở `POST /me/password`, `/me/password/initial` | `RestrictedAccountWriteIT` | IT | |
| P-12 | Menu "Mật khẩu và bảo mật" (`AccountLayout`) và thẻ `securityCard` (`MyAccountPage`) là link tới `/profile/security`, không còn "Sắp có" | `SecurityPage.test.tsx`, `MyAccountPage.test.tsx` | FE | |
| P-13 | **Google thật** cho US3-6 | T149b | GOOGLE | **🚧 CHẶN** |

### 2.2. US4 – xóa và đóng tài khoản

| # | Tiêu chí | Cách kiểm | Loại | Kết quả |
|---|---|---|---|---|
| D-1 | **US4-1** Màn xóa liệt kê dữ liệu bị xóa và dữ liệu giữ ẩn danh (có "đã lưu trữ"); nút tắt tới khi gõ đúng `DELETE` (phân biệt hoa thường) | `DeleteAccountPage.test.tsx` | FE | |
| D-2 | **US4-2** Sai chữ (`delete`) → `422 CONFIRMATION_MISMATCH`, kiểm trước mọi việc khác; thiếu xác thực lại → `403 REAUTH_REQUIRED`; Google hủy → `?reauth=cancelled`; không xóa gì | `AccountDeletionServiceTest`, `AccountDeletionGuardIT`, `DeleteAccountPage.test.tsx` | UT, IT, FE | |
| D-3 | **US4-3 / FR-032** Xóa thành công → `204`, mọi phiên kết thúc, đăng nhập lại thất bại, giao diện về `/goodbye`; phiên khác nhận 401 (`Edge: Other session`) | `AccountDeletionIT` | IT, FE | |
| D-4 | **US4-4 / FR-033** `PUBLISHED` ở lại, `recipes.author_id` NULL | `AccountDeletionIT` | IT | Phần hiển thị "Người dùng đã xóa" ở trang công thức thuộc 060 (T130a), chưa tính ở đây |
| D-5 | **US4-5 / FR-034** `DRAFT`, `PENDING`, `REVISION_REQUESTED`, `REJECTED` và revision mở của công thức được giữ bị xóa; `ARCHIVED` ở lại, tác giả NULL, vẫn ẩn; review và `collection_recipes` của người khác còn | `ArchivedRecipesOnDeletionIT` (stand-in `JdbcAuthoredRecipeCleanup`) | IT | |
| D-6 | **US4-6 / FR-035** Review ở lại ẩn danh (`reviews.user_id` NULL), `rating_avg`, `review_count` của công thức không đổi; cooksnap của người xóa mất cả dòng lẫn file, của người khác còn (`V501` thật) | `ReviewCooksnapOnDeletionIT` | IT | Cần quyết định T098 (🕓 #4): `V501` đặt `cooksnaps.user_id` là `SET NULL` |
| D-7 | **US4-7 / FR-036** Hồ sơ ăn uống, meal plan, shopping list bị xóa theo `CASCADE`; file avatar mất sau commit | `AccountDeletionIT` | IT | `collections` chờ `V502` của 080 (SCRUM-99): **chưa kiểm** tới khi `V502` vào `main` |
| D-8 | **US4-8 / FR-037** Administrator cuối cùng → `409 LAST_ADMINISTRATOR`, không đổi gì; hai Administrator tự xóa đồng thời không deadlock | `AccountDeletionGuardIT`, `AccountDeletionRepeatIT` | IT | |
| D-9 | **US4-9 / SC-006** Buộc lần lượt `AuthoredRecipeCleanupPort`, `CooksnapCleanupPort`, `BlockedEmails`, `DELETE users` ném lỗi: mọi dòng còn nguyên, `closureToken` chưa tiêu thụ, file avatar còn, thử lại xóa được | `AccountDeletionFailureIT` | IT | Chạy lại ở T130a khi có `collections` |
| D-10 | **US4-10 / FR-037a** Tài khoản đình chỉ → `403 ACCOUNT_SUSPENDED` kèm `endsAt`, không xóa; hết hạn thì xóa được; bị đình chỉ giữa lúc xóa → từ chối | `AccountDeletionGuardIT` | IT | |
| D-11 | **US4-11 / FR-037b** Tài khoản bị cấm: `POST /account-closure` với `closureToken` (route công khai, không bearer); hash email vào `blocked_emails`, không có email rõ, đăng ký lại và Google bị từ chối; token dùng lại → `410 TOKEN_INVALID`; được gỡ cấm khi token còn hạn → `409 ACCOUNT_STATE_CHANGED`; bị đình chỉ khi token còn hạn → `403 ACCOUNT_SUSPENDED` | `AccountClosureIT`, `RouteProtectionIT`, `AccountClosurePage.test.tsx` (đọc `#token=`, xóa bằng `history.replaceState`) | IT, FE | |
| D-12 | **US4-12 / FR-038** Tài khoản không bị cấm: email đăng ký lại ngay, không có hash nào được giữ | `AccountDeletionIT` | IT | |
| D-13 | **US4-13 / FR-030** Sai mật khẩu ở `POST /auth/reauthenticate` cộng chung bộ đếm với đổi mật khẩu: lần kế tiếp `429 PASSWORD_CHECK_LIMITED`, không xóa gì, đăng nhập không bị khóa | `DeletionReauthLimitIT` | IT | |
| D-14 | Hai request xóa đồng thời chỉ xóa một lần, một dòng audit `ACCOUNT_DELETED` (`{"banned": true/false}`) | `AccountDeletionRepeatIT`, `ProfileAuditIT` | IT | |
| D-15 | Thứ tự `InOrder` đúng bảng R11: `confirmation` → xác thực lại hoặc `consume` → `AccountGuard` → khóa dòng → `BlockedEmails` (chỉ khi `BANNED`) → audit → hai port → `DELETE users` → `afterCommit` xóa avatar | `AccountDeletionServiceTest` | UT | |
| D-16 | Menu "Xóa tài khoản" là link tới `/profile/delete`; `/goodbye`, `/account-closure` truy cập được khi không có phiên | `DeleteAccountPage.test.tsx`, `AccountClosurePage.test.tsx` | FE | |
| D-17 | **SC-006 đầy đủ** (gồm `collections`) và **SC-008** của 011 | T130a | IT | **Chưa đóng** khi `V502` (080) chưa vào `main`; báo cáo ghi rõ phần còn lại |

### 2.3. Điều kiện chung

| # | Tiêu chí | Cách kiểm | Loại | Kết quả |
|---|---|---|---|---|
| G-1 | 010 T158, T158a, T168, T168a, T116, phần `account-closure` của T118 xong trước US3, US4; `AuthApiContractIT` xanh | `mvn verify` | IT | |
| G-2 | JaCoCo `com.wikicook.profile.service` và `com.wikicook.auth.service` line, branch ≥ 70% | `mvn verify` | – | |
| G-3 | Mỗi acceptance scenario US3-1..6, US4-1..13 có ≥ 1 test mang mã scenario trong tên (SC-008, phần đã kiểm được) | Ma trận T139 | – | |
| G-4 | Mã lỗi đều có chuỗi tiếng Việt: `REAUTH_REQUIRED`, `PASSWORD_CHECK_LIMITED`, `LAST_ADMINISTRATOR`, `ACCOUNT_SUSPENDED`, `INVALID_CURRENT_PASSWORD`, `PASSWORD_SAME_AS_CURRENT`, `PASSWORD_NOT_SET`, `PASSWORD_ALREADY_SET`, `CONFIRMATION_MISMATCH`, `ACCOUNT_STATE_CHANGED`, `TOKEN_INVALID` | T133, `strings.vi.ts` | FE | |
| G-5 | Quickstart 011 Q18–Q26 chạy được ở mức môi trường cho phép; mục nào không chạy thì ghi vì sao | Q18–Q26 | MAN | |

---

## 3. Content-Security-Policy và Referrer-Policy – spec 010 T175, T175a (NFR-010, R2)

CSP đề xuất: `default-src 'self'; img-src 'self' https: data: blob:; style-src 'self' 'unsafe-inline'; frame-ancestors 'none'; base-uri 'self'; object-src 'none'`, kèm `Referrer-Policy: no-referrer`, cả hai với `always`.

| # | Tiêu chí | Cách kiểm | Loại | Kết quả |
|---|---|---|---|---|
| C-1 | Có `Content-Security-Policy` và `Referrer-Policy: no-referrer` ở **từng** `location` có `add_header` riêng (`/`, `/assets/`) hoặc qua file `include`; nginx không kế thừa `add_header` từ `server` | `curl -I` trên `/`, `/shopping-list`, một file `/assets/…` trên nginx thật (Compose, cổng 3000); `csp.spec.ts` | MAN, E2E | |
| C-2 | `/api/…` và `/actuator/…` cũng nhận header (đặt ở cấp `server`, vì hai `location` này không có `add_header`) | `curl -I` | MAN, E2E | |
| C-3 | Trang 404 (`always`) cũng có header | `curl -I` địa chỉ 404 | MAN, E2E | |
| C-4 | Trang vẫn tải: SPA chạy, font `be-vietnam-pro` tải từ `/assets/`, không có vi phạm CSP ở Console | Trình duyệt thật (Playwright); `securitypolicyviolation` | E2E | |
| C-5 | Ảnh công thức `https://cdn.angingon.com/…` hiển thị được khi có `Referrer-Policy: no-referrer` | Trình duyệt thật (cần Internet) | E2E, MAN | Nếu không có Internet: ghi "chưa kiểm" |
| C-6 | **Ảnh Cooksnap**: xem trước khi chọn tệp (`blob:` ở `CooksnapUploader`) và ảnh đã lưu `/api/v1/media/cooksnaps/…` hiển thị, Console không có lỗi CSP | `csp.spec.ts` | E2E | Cần stack có backend (Compose) |
| C-7 | **Avatar** `/api/v1/media/avatars/…` hiển thị ở trang tài khoản và hồ sơ công khai; ảnh xem trước khi chọn avatar | `csp.spec.ts` | E2E | |
| C-8 | **Google Sign-In**: nút "Tiếp tục với Google" là điều hướng cấp cao nhất (R7), CSP không cần `accounts.google.com` ở `script-src`, `frame-src`, `style-src`; bấm nút không sinh lỗi CSP. Chưa có client thật thì chỉ kiểm tới `/login?error=google_unavailable` | `csp.spec.ts` | E2E | **Chưa kiểm với Google thật** (T178). Phần "tới Google" chỉ kiểm khi có client |
| C-9 | `frame-ancestors 'none'`: trang không nhúng được trong `<iframe>` | `csp.spec.ts` | E2E | |
| C-10 | Test viết trước và FAIL khi chưa có header (Red → Green) | Log chạy trước và sau T175 | E2E | |
| C-11 | Quickstart 010 Q47 đạt | Q47 | MAN | |

---

## 4. Bản nháp báo Duy (SCRUM-109): `UC-011-03`, `UC-011-04`, `[OQ-011-09]` trong `docs/requirements/use-case-specification.md`

*Chưa gửi. Số liệu, tên PR và mã lỗi điền lại sau giai đoạn B; mọi dòng dưới đây chỉ được ghi "đã triển khai" khi test tương ứng ở mục 1–2 đã chạy xanh.*

| Mục | Hiện ở v2.0 (18/11/2026) | Thay đổi dự kiến sau SCRUM-100 | Kèm |
|---|---|---|---|
| `UC-011-03`, dòng "Implementation status" | "`POST /me/password`, `/me/password/initial` chưa có trên `main` (T073–T084)" | Đã có; `204` khi thành công; mã lỗi `INVALID_CURRENT_PASSWORD` (422), `PASSWORD_SAME_AS_CURRENT` (422), `PASSWORD_NOT_SET` và `PASSWORD_ALREADY_SET` (409), `REAUTH_REQUIRED` (403), `PASSWORD_CHECK_LIMITED` (429, `retryAfterSeconds`), `VALIDATION_ERROR` (400) | PR của US3+US4 |
| `UC-011-03` AF 3.6, AF 3.7 (xác thực lại Google) | "`intent=reauth` chưa có, trả `?reauth=cancelled`" | Backend xử lý `intent=reauth` theo R7 (`prompt=login`, `claims` xin `auth_time`, từ chối khi thiếu `auth_time`); **mới kiểm với WireMock**, chưa kiểm với Google thật (T149b chờ T178). Giữ câu này, không ghi "đã chạy với Google" | PR reauth |
| `UC-011-03` AF 3.2 | `429 PASSWORD_CHECK_LIMITED` chưa trả | Trả khi lần thử kế tiếp sau 5 lần sai trong 15 phút (bộ đếm `password_check_failures`, không khóa đăng nhập) | 010 T168a |
| `UC-011-04`, dòng "Implementation status" | "`POST /me/deletion`, `POST /account-closure` chưa có (T085–T102); `/auth/reauthenticate` chưa đếm sai" | Đã có `POST /api/v1/me/deletion` (bearer) và `POST /api/v1/account-closure` (`closureToken`, route công khai) → `204`; mã lỗi `CONFIRMATION_MISMATCH` (422), `REAUTH_REQUIRED` (403), `ACCOUNT_SUSPENDED` (403, `endsAt`), `LAST_ADMINISTRATOR` (409), `ACCOUNT_STATE_CHANGED` (409), `TOKEN_INVALID` (410), `PASSWORD_CHECK_LIMITED` (429); `/auth/reauthenticate` đếm sai và trả 429 | PR US3+US4 |
| `UC-011-04`, `[OQ-011-07]` (cooksnap) | Mâu thuẫn với spec 070 | Cooksnap bị xóa cùng tài khoản, cả file; V501 đặt `user_id` là `SET NULL` nên cần port/stand-in (chờ quyết định T098, 🕓 #4) | Chung (070) |
| Collections (US4-7) | – | **Chưa kiểm**: `collections` chờ `V502` của 080 (SCRUM-99); SC-006, SC-008 của 011 chưa đóng hẳn | Duy, Hiển |
| `[OQ-011-09]` mục 1 | Bốn endpoint chưa có | **Đóng** (khi D-3, P-1 xanh) | |
| `[OQ-011-09]` mục 2 | `/auth/reauthenticate` chưa đếm sai | **Đóng** (khi P-3, D-13 xanh) | |
| `[OQ-011-09]` mục 3 | `intent=reauth` chưa có | **Đổi, còn mở một phần**: code có (WireMock); điều kiện Google thật (T149b) còn mở | |
| `[OQ-011-09]` mục 4, 5 | Người đọc hồ sơ thêm là 040; comment "not approved yet" | **Không đổi** (ngoài phạm vi SCRUM-100) | |
| `[OQ-011-09]` Status | Open | Chuyển **Open (một phần)** nếu mục 3 còn mở; **Closed** khi T149b xong | |
| Phụ: `UC-010` về CSP | – | Không có use case; ghi ở NFR-010 (spec 010) để Duy duyệt cùng PR spec | Duy |

---

## 5. Kết quả chạy thật (02/12/2026)

*Cột "Kết quả" ở các bảng trên được giữ trống; kết quả theo nhóm tiêu chí nằm ở đây. "Đạt" nghĩa là test hoặc bước kiểm tương ứng đã chạy xanh; không có chữ "Đạt" cho điều chưa chạy.*

| Nhóm | Kết quả | Bằng chứng | Chưa kiểm / chặn |
|---|---|---|---|
| Reauth R-1 … R-13 | **Đạt với Google giả (WireMock)** | `GoogleReauthIT` 16 test; `CookieOAuth2AuthorizationRequestRepositoryTest` 12; `GoogleSignInIT`, `GoogleTakeoverIT`, `GoogleUnavailableIT`, `GoogleNotConfiguredIT` vẫn xanh; Red: 15/16 FAIL trước khi có code. R-9 (hết 5 phút) dùng chung cột `reauthenticated_at` với `ReauthenticationIT` (đã có); `GoogleReauthIT` kiểm `isRecent` ngay sau khi đóng dấu | **R-14 Google thật: 🚧 chặn** (T149b, cần client của T178) |
| US3 P-1 … P-12 | **Đạt** | `PasswordChangeServiceTest` 10, `PasswordChangeIT` 11, `PasswordCheckLimitIT` 2, `PasswordSessionRevocationIT` 3, `PasswordAuditIT` 2, `RestrictedAccountWriteIT`; `SecurityPage.test.tsx` 14; `account-security.spec.ts` 5/5; Docker Compose từ dữ liệu sạch: P-1, P-2, P-3 (429 + `Retry-After: 900`), P-5 (phiên 2 → 401) | P-7 và P-13 với Google thật |
| US4 D-1 … D-16 | **Đạt** (D-4 chỉ phần dữ liệu) | `AccountDeletionServiceTest` 8, `AccountDeletionIT` 6, `ArchivedRecipesOnDeletionIT` 3, `ReviewCooksnapOnDeletionIT` 3 (bảng thật của `V501`), `AccountDeletionGuardIT` 6, `AccountClosureIT` 7, `AccountDeletionFailureIT` 5 (buộc từng bước ném lỗi), `AccountDeletionRepeatIT` 2, `DeletionReauthLimitIT` 3; `DeleteAccountPage.test.tsx` 13, `AccountClosurePage.test.tsx` 7; Docker Compose: xóa → hết tài khoản, bản nháp, meal plan; đăng ký lại 201; tài khoản bị cấm đóng bằng token (204, dùng lại 410, chỉ có hash, đăng ký lại bị từ chối) | **D-17 (SC-006, SC-008 đầy đủ): chưa đóng**, thiếu `collections` (`V502`, spec 080) và "Người dùng đã xóa" ở trang công thức (060). D-6 dùng stand-in `JdbcCooksnapCleanup`, **chờ duyệt** (🕓 #4) |
| Điều kiện chung G-1 … G-5 | G-1, G-2 **đạt**; G-3, G-5 một phần | `AuthApiContractIT` 10, `PasswordCheckLimiterIT` 8; `mvn clean verify` ba cấu hình: nhánh reauth 656 + 686; nhánh US3/US4 672 + 744; nhánh gộp 674 + 761 (JaCoCo đạt) | G-3: ma trận truy vết (T139) chưa viết; G-4: T133 chưa rà hết chuỗi; G-5: Q18–Q26 chỉ chạy phần API/giao diện ở trên, Q22 chưa có công thức/review/cooksnap thật trên stack sạch |
| CSP C-1 … C-11 | **Đạt**, trừ phần ghi bên cạnh | `curl -I` và `csp.spec.ts` 12/12 trên nginx của Compose; `blob:`/`data:`/`https:` không vi phạm; một ảnh thật từ `cdn.angingon.com` tải được dưới `no-referrer`; avatar thật hiển thị; chặn iframe | C-6: ảnh Cooksnap đã lưu thật chưa kiểm (stack sạch không có công thức), chỉ kiểm xem trước `blob:` và đường dẫn cùng origin; C-8: nút Google chỉ kiểm tới `/login?error=google_unavailable`, **chưa kiểm với Google thật** |

## 6. Cập nhật ngày 03/12/2026

| Mục | Kết quả | Bằng chứng |
|---|---|---|
| **C-6** ảnh Cooksnap đã lưu thật | **Đạt** | Seed công thức, review và cooksnap bằng SQL, copy một PNG (320×240) vào volume `media`; `/api/v1/media/cooksnaps/cs_seed_real.png` trả 200 `image/png`; `csp.spec.ts` có thêm test chạy khi đặt `E2E_COOKSNAP_RECIPE_ID`: ảnh hiện trên `/recipes/:id`, `naturalWidth > 0`, không có vi phạm CSP. 13/13 trên stack Compose |
| **D-1 … D-13 trên Compose (Q22)** | **Đạt** | Tài khoản có avatar thật, công thức `PUBLISHED`, `ARCHIVED`, `DRAFT`, `PENDING`, revision mở, review kèm cooksnap (file thật), hồ sơ dị ứng, meal plan, shopping list: sau `POST /me/deletion` 204 → công thức đã xuất bản và lưu trữ còn, tác giả NULL; bản nháp, chờ duyệt và revision mở mất; review còn ẩn danh với điểm 4; `rating_avg`/`review_count` của công thức giữ nguyên (5.00 / 2); dòng và file cooksnap mất (`ls` trong container), file avatar mất; cooksnap của người khác vẫn tải được (200) |
| **D-8** (Q23, Quản trị viên cuối cùng) | **Đạt** | `LAST_ADMINISTRATOR`, quản trị viên còn nguyên |
| **D-10** (Q24, đang đình chỉ) | **Đạt** | `ACCOUNT_SUSPENDED` kèm `endsAt` (2026-12-08), tài khoản còn nguyên |
| **Q24, phần "hết hạn thì xóa được"** | **Đạt sau khi sửa T164** (nhánh `feature/SCRUM-100-suspension-expiry`, `fc9a792`) | Lần chạy đầu (trước khi sửa) không đạt: đình chỉ đã hết hạn vẫn chặn đăng nhập, bearer và xóa, vì không có `@Scheduled` và `SignInService` không gọi `finishExpired`. Sau khi sửa, trên Compose từ dữ liệu sạch: đăng nhập sau `ends_at` 200 (`ACTIVE`, `EXPIRED`, một email, một audit); `GET /auth/me` 200 với phiên không bị thu hồi; `POST /me/deletion` 204 (cả khi là lời gọi đầu tiên); cấm và đình chỉ chưa hết vẫn bị chặn; lịch 5 phút tự đóng sau 253 s; Q23 vẫn 409. Test `SuspensionExpiryJobIT` đỏ 9/12 trước khi cài, xanh sau đó. Chi tiết ở `docs/test/010-user-authentication-roles-acceptance.md` |
| **T136** (011: `/v3/api-docs` so với `openapi.yaml`) | **Đạt**, không chênh lệch | `tools/openapi-compare/compare.mjs`: 14 thao tác của hợp đồng đều có, `operationId`, mã thành công và field của body khớp, không có route thừa |
| **T183** (010, cùng cách) | 16 chênh lệch về tài liệu API, không có thao tác nào thiếu | `docs/test/010-user-authentication-roles-acceptance.md` |
| **G-3** ma trận truy vết | **Có ma trận** (T139) | `docs/test/011-traceability.md`: 40/40 scenario, 46/46 FR, 8/8 NFR, 13/17 edge case, 6/8 SC có test mang mã; các mã thiếu và lý do ở đầu file |
| **Red của ba trang frontend** | Đã có | Gỡ tạm `SecurityPage`, `DeleteAccountPage`, `AccountClosurePage`, `GoodbyePage`: `SecurityPage.test`, `DeleteAccountPage.test`, `AccountClosurePage.test` đều FAIL ("Failed to resolve import"), rồi khôi phục |
