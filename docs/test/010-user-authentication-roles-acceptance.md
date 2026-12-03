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

## Phát hiện khi chạy Q24 (ngày 03/12/2026): kỳ đình chỉ đã hết nhưng tài khoản vẫn bị chặn

Chạy trên Docker Compose: đặt `ends_at` của một đình chỉ về quá khứ (Q24) rồi thử đăng nhập, gọi API bằng bearer cũ và xóa tài khoản.

| Bước | Kết quả thực tế | Kết quả theo spec |
|---|---|---|
| `POST /auth/login` sau khi hết hạn | 403 `ACCOUNT_SUSPENDED` | Đăng nhập được, `status = ACTIVE` (FR-013, R9) |
| `GET /auth/me` với bearer cũ | 403 | 200 |
| `POST /me/deletion` với bearer cũ | 403 `ACCOUNT_SUSPENDED` (`endsAt` ở quá khứ) | 204 (011 FR-037a: hết hạn thì xóa được) |
| `users.status`, `user_suspensions.lift_reason` sau đó | `SUSPENDED`, trống | `ACTIVE`, `EXPIRED` |

**Nguyên nhân (đọc code):** `SuspensionExpiryJob.finishExpired` chỉ được gọi từ `AccountAdminService` (thao tác của quản trị viên) và `GoogleSignInService`. `SignInService` (đăng nhập bằng email) và bộ chuyển đổi JWT **không** gọi, và lớp job **không có `@Scheduled`** nên không có gì chạy mỗi 5 phút như R9 mô tả. Hậu quả: một tài khoản email và mật khẩu bị đình chỉ sẽ bị chặn mãi sau khi hết hạn, cho tới khi quản trị viên đụng tới nó hoặc chính người đó đăng nhập bằng Google. Đây là **task T164** của 010 (chưa tick), ngoài danh sách của SCRUM-100. Test hiện có (`AccountDeletionGuardIT`, `AuthApiContractIT`) vẫn xanh vì chúng đặt trạng thái hoặc gọi `finishExpired` trực tiếp. `AccountGuard` của 011 **có** gọi `finishExpired`, nhưng người dùng không tới được đó vì bị chặn trước ở bước bearer.

**Đề xuất:** làm T164 (gọi `finishExpired` ở `SignInService` và trước khi từ chối bearer, thêm `@Scheduled` mỗi 5 phút), kèm test chạy trước; Hiển quyết định có làm trong SCRUM-100 hay tách issue.
