# Kiểm chứng nghiệm thu 010 (User Authentication & Roles)

*Người làm: Mai Văn Hiển. Tài liệu này mới có phần của **T183** (03/12/2026, SCRUM-100). Các phần khác mà `specs/010-user-authentication-roles/tasks.md` hẹn ghi vào đây (T179, T186 kết quả Q1–Q47, T189) chưa được viết.*

## T183: đối chiếu `/v3/api-docs` với `contracts/openapi.yaml`

**Cách làm.** Script `tools/openapi-compare/compare.mjs` đọc hợp đồng và `GET /v3/api-docs` của backend đang chạy (Docker Compose, ba nhánh SCRUM-100 đã gộp), rồi so từng đường dẫn và method: có mặt, `operationId`, mã trạng thái thành công, các field của request body (một cấp, đã nối `allOf`), và liệt kê route của code (khớp mẫu đường dẫn) mà hợp đồng không biết.

```text
node tools/openapi-compare/compare.mjs specs/010-user-authentication-roles/contracts/openapi.yaml http://localhost:8080/v3/api-docs "^/(auth|admin)"
```

**Kết quả: 19 thao tác của hợp đồng đều có trong code; 16 chênh lệch, không có thao tác nào thiếu về chức năng.**

| Nhóm | Chênh lệch | Đánh giá |
|---|---|---|
| `operationId` | 13 thao tác: hợp đồng ghi `getCurrentAccount`, `confirmVerification`, `resendVerification`, `forgotPassword`, `validateResetToken`, `resetPassword`, `startGoogleSignIn`, `getAccountAdmin`, `suspendAccount`, `banAccount`, `reinstateAccount`, `listAuditLogs`; code dùng tên phương thức (`me`, `confirm`, `resend`, `forgot`, `validate`, `reset`, `start`, `view`, `suspend`, `ban`, `reinstate`, `list`) vì controller của 010 chưa có `@Operation(operationId=…)` (controller của 011 có, nên 011 khớp 14/14) | Chỉ ảnh hưởng tên hàm của client sinh tự động; sửa bằng cách thêm `@Operation` |
| Mã thành công | `POST /auth/register`: hợp đồng 201, `api-docs` khai báo 200; `POST /auth/logout`: hợp đồng 204, `api-docs` khai báo 200 | Hành vi thật là 201 (đã kiểm trên stack: `register 201`); chỉ tài liệu sinh tự động chưa phản ánh mã trả về |
| Request body | `POST /auth/verification/resend`: schema trong code có thêm thuộc tính `exactlyOneIdentifier` | Là phương thức kiểm tra của record bị springdoc coi là thuộc tính; nên ẩn bằng `@Schema(hidden = true)` |
| Route do filter xử lý | `GET /auth/oauth2/callback/google` có trong hợp đồng, không có trong code | Đúng thiết kế: callback do bộ lọc OAuth2 của Spring Security xử lý (research R7), không phải controller |

**Chưa sửa:** không đổi code của 010 trong SCRUM-100. Các mục trên là việc nhỏ về tài liệu API; nếu muốn hai bên khớp tuyệt đối thì thêm `@Operation`, `@ResponseStatus` hoặc `@ApiResponse` ở `AuthController`, `VerificationController`, `PasswordResetController`, `GoogleStartController`, `AccountAdminController`, `AuditLogController`.

## Phát hiện khi chạy Q24 (ngày 03/12/2026): kỳ đình chỉ đã hết nhưng tài khoản vẫn bị chặn (đã sửa, T164)

**Trạng thái: đã sửa ngày 03/12/2026** trên nhánh `feature/SCRUM-100-suspension-expiry` (commit `fc9a792`), T155 và T164 đã tick. Bảng dưới là kết quả **trước khi sửa**.

Chạy trên Docker Compose: đặt `ends_at` của một đình chỉ về quá khứ (Q24) rồi thử đăng nhập, gọi API bằng bearer cũ và xóa tài khoản.

| Bước | Kết quả thực tế | Kết quả theo spec |
|---|---|---|
| `POST /auth/login` sau khi hết hạn | 403 `ACCOUNT_SUSPENDED` | Đăng nhập được, `status = ACTIVE` (FR-013, R9) |
| `GET /auth/me` với bearer cũ | 403 | 200 |
| `POST /me/deletion` với bearer cũ | 403 `ACCOUNT_SUSPENDED` (`endsAt` ở quá khứ) | 204 (011 FR-037a: hết hạn thì xóa được) |
| `users.status`, `user_suspensions.lift_reason` sau đó | `SUSPENDED`, trống | `ACTIVE`, `EXPIRED` |

**Nguyên nhân (đọc code):** `SuspensionExpiryJob.finishExpired` chỉ được gọi từ `AccountAdminService` (thao tác của quản trị viên) và `GoogleSignInService`. `SignInService` (đăng nhập bằng email) và bộ chuyển đổi JWT **không** gọi, và lớp job **không có `@Scheduled`** nên không có gì chạy mỗi 5 phút như R9 mô tả. Hậu quả: một tài khoản email và mật khẩu bị đình chỉ sẽ bị chặn mãi sau khi hết hạn, cho tới khi quản trị viên đụng tới nó hoặc chính người đó đăng nhập bằng Google. Đây là **task T164** của 010 (chưa tick), ngoài danh sách của SCRUM-100. Test hiện có (`AccountDeletionGuardIT`, `AuthApiContractIT`) vẫn xanh vì chúng đặt trạng thái hoặc gọi `finishExpired` trực tiếp. `AccountGuard` của 011 **có** gọi `finishExpired`, nhưng người dùng không tới được đó vì bị chặn trước ở bước bearer.

**Đã sửa (T164), test viết trước:**

- `SuspensionExpiryJob`: thêm `run()` (quét hàng loạt, mỗi lô 100, mỗi tài khoản một transaction `REQUIRES_NEW` ngắn, lỗi một người không chặn người khác, idempotent nên nhiều instance chỉ gửi một email) và `scheduled()` có `@Scheduled(cron = "0 */5 * * * *", zone = "Asia/Ho_Chi_Minh")`, chỉ chạy khi `wikicook.auth.jobs.enabled = true` (R9). `finishExpired` dùng `TransactionTemplate` thay `@Transactional` để lời gọi từ `run()` trong cùng lớp vẫn có transaction riêng.
- `SignInService`: sau khi mật khẩu đúng và trước khi xét trạng thái, tài khoản `SUSPENDED` gọi `finishExpired` rồi đọc lại; không giữ transaction khi chạy BCrypt; mật khẩu sai không chạm tới bước này nên không lộ trạng thái (FR-013).
- `SessionJwtAuthenticationConverter`: `SUSPENDED` với án `SUSPENSION` đã quá `ends_at` thì `finishExpired` rồi đọc lại snapshot. Tài khoản bị cấm giữ nguyên.
- `SuspensionExpiryJobIT` (12 test): chạy trước khi cài và **đỏ 9/12** (3 test còn lại là hành vi không đổi: đình chỉ chưa hết, cấm, mật khẩu sai). Sau khi cài: 12/12 xanh; `mvn clean verify` 672 unit + 756 IT, JaCoCo đạt.

**Kiểm chứng trên Compose từ dữ liệu sạch (03/12/2026):**

| Bước | Kết quả sau khi sửa |
|---|---|
| Đăng nhập email sau `ends_at` (đình chỉ qua API quản trị) | 200; `ACTIVE`, `lift_reason = EXPIRED`, outbox `SUSPENSION_ENDED` = 1, audit `SUSPENSION_EXPIRED` = 1; đăng nhập lần hai không thêm email |
| Bearer của phiên không bị thu hồi, sau `ends_at` | `GET /auth/me` 200 (trước đó, khi còn đình chỉ, 403) |
| `POST /me/deletion` sau `ends_at` | 204, tài khoản mất; đăng nhập lại 401 |
| `POST /me/deletion` là lời gọi đầu tiên sau `ends_at` | 204 |
| Cấm; đình chỉ chưa hết | `ACCOUNT_BANNED` / `ACCOUNT_SUSPENDED` như cũ, cấm không bị gỡ |
| Không ai chạm tới tài khoản | lịch 5 phút tự đóng (đo được 253 s): `ACTIVE`, `EXPIRED`, một email, một audit |
| Q23 (quản trị viên cuối cùng) | 409 `LAST_ADMINISTRATOR` |

**Lưu ý:** đình chỉ qua API thu hồi mọi phiên của người đó, nên bearer cũ của họ sau khi hết hạn là 401 `UNAUTHENTICATED` (tài khoản đã `ACTIVE`, họ đăng nhập lại được). Bearer được chấp nhận lại chỉ khi phiên không bị thu hồi (ví dụ đình chỉ ghi thẳng bằng SQL như Q24 ban đầu). Spec 011 FR-037a không đòi bearer cũ còn dùng được, chỉ đòi tài khoản xóa được sau khi hết hạn.
