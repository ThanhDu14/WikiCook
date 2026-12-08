# Hướng dẫn thử Google thật trên máy (T149b, Q30–Q34, Q42, Q43, nút Google ở CSP)

*Người làm: Mai Văn Hiển. Soạn 03/12/2026 (SCRUM-100). Mục tiêu: dùng một OAuth client **chỉ để thử trên máy** (không cần hosting, không giải quyết T178), chạy các bước còn lại của quickstart 010 và ghi kết quả vào `research.md` R7. Chưa chạy bước nào trong tài liệu này; mọi kết quả phải do người chạy ghi lại.*

## 0. Điều kiện

- Stack Compose đang chạy từ ba nhánh SCRUM-100 đã gộp (nhánh tạm `tmp/scrum-100-integration` hoặc sau khi merge). Nhánh `feature/SCRUM-100-google-reauth` có thêm log lý do từ chối reauth (`Google re-authentication refused: …`); cần nó để biết Google có trả `auth_time` hay không.
- `src/backend/.env` có `WIKICOOK_PUBLIC_BASE_URL=http://localhost:3000`. Luôn mở ứng dụng bằng `http://localhost:3000` (không dùng `127.0.0.1`: cookie và redirect URI phải cùng một origin).
- **Ít nhất hai tài khoản Google** (Q31, Q32, Q42 "chọn tài khoản Google khác"). Ba thì tốt hơn: A (tài khoản chính), B (email trùng tài khoản đã xác minh), C (email trùng tài khoản chưa xác minh).
- Lệnh SQL dùng ở dưới: `docker compose exec -T db psql -U wikicook -d wikicook -c "<câu lệnh>"`, chạy ở thư mục gốc repo.

## 1. Tạo OAuth client (khoảng 10 phút)

1. Vào <https://console.cloud.google.com/>, tạo project mới, ví dụ `wikicook-local-test`.
2. **Google Auth Platform** (hoặc **APIs & Services → OAuth consent screen**): chọn *Get started* hoặc cấu hình màn hình đồng ý:
   - App name: `WikiCook local test`; email hỗ trợ: email của bạn.
   - Audience (User type): **External**; để ở trạng thái **Testing**.
   - **Test users:** thêm email của các tài khoản Google A, B, C. Ở chế độ Testing chỉ các email này đăng nhập được.
   - Scope: để mặc định (`openid`, `email`, `profile` đều là scope không nhạy cảm; ứng dụng chỉ xin ba scope này).
3. **Clients → Create client** (hoặc **Credentials → Create credentials → OAuth client ID**):
   - Application type: **Web application**; tên bất kỳ.
   - **Authorized redirect URIs:** `http://localhost:3000/api/v1/auth/oauth2/callback/google` (đúng từng ký tự, không có dấu `/` cuối). Không cần "Authorized JavaScript origins".
   - Bấm tạo; chép **Client ID** và **Client secret**. Nếu console cho tùy chọn bật `auth_time` hoặc OIDC claims cho client, ghi lại là bạn đã bật hay chưa (đây chính là điều T149b cần biết).
4. Điền vào `src/backend/.env` (file này đã bị git bỏ qua; **không commit, không dán vào chat hay tài liệu**):
   ```text
   WIKICOOK_GOOGLE_CLIENT_ID=<client id>.apps.googleusercontent.com
   WIKICOOK_GOOGLE_CLIENT_SECRET=<client secret>
   ```
5. Tạo lại container backend để nhận biến mới: `docker compose up -d --force-recreate app`. Kiểm tra: `curl.exe -si "http://localhost:3000/api/v1/auth/oauth2/google" | Select-String -Pattern "^Location"` (trong PowerShell phải gõ `curl.exe`, vì `curl` là bí danh của lệnh khác) phải cho `Location: https://accounts.google.com/o/oauth2/v2/auth?...` (có `code_challenge_method=S256`), **không** còn `/login?error=google_unavailable`.

Lúc đăng nhập lần đầu Google có thể báo "Google hasn't verified this app": chọn *Advanced → Go to WikiCook local test (unsafe)*; bình thường với app ở chế độ Testing.

## 2. Các bước theo quickstart 010

Với mỗi bước ghi **Đạt / Không đạt**, ngày giờ và ghi chú. Câu lệnh kiểm trạng thái dùng bảng `users`:
`SELECT id, email, role, status, google_sub IS NOT NULL AS google, password_hash IS NOT NULL AS has_password, email_verified_at IS NOT NULL AS verified FROM users WHERE email = '<email>'`

| Bước | Làm gì | Kết quả đúng |
|---|---|---|
| **Q30** (US5-1) | Mở `/login`, bấm "Tiếp tục với Google" bằng tài khoản **A** (chưa có tài khoản WikiCook). Đăng xuất, lặp lại. | Lần 1 tạo Member đã xác minh, vào `/auth/callback` rồi về trang chủ; `google = true`, `has_password = false`, `verified = true`. Lần 2 vào đúng tài khoản đó (`SELECT count(*)` vẫn 1). |
| **Q31** (US5-2) | Đăng ký bằng email mật khẩu với email của tài khoản Google **B**, xác minh (qua Mailpit <http://localhost:8025> hoặc `UPDATE users SET email_verified_at = now() WHERE email = '<B>'`), tạo vài dữ liệu (đổi tên, thêm dị ứng). Đăng nhập bằng Google B. | Vào tài khoản cũ (cùng `id`), giữ dữ liệu và vai trò, `google_sub` được ghi, mật khẩu cũ vẫn dùng được. |
| **Q32** (US5-2, FR-019) | Đăng ký bằng email của tài khoản Google **C** nhưng **không xác minh**; đăng nhập, thêm dữ liệu (meal plan hoặc dị ứng). Đăng nhập bằng Google C. | Tài khoản được tiếp quản: `id` mới, tên theo Google, đã xác minh, dữ liệu cũ mất, mật khẩu cũ không dùng được (`401`), phiên cũ hết, có audit `ACCOUNT_RESET` (`SELECT action, details FROM audit_logs WHERE action = 'ACCOUNT_RESET' ORDER BY id DESC LIMIT 1`). |
| **Q33** (US5-3, NFR-005) | (a) Ở màn Google bấm Hủy hoặc đóng, quay lại. (b) Sửa `WIKICOOK_GOOGLE_CLIENT_SECRET` thành giá trị sai, `docker compose up -d --force-recreate app`, bấm nút Google. Trả secret đúng sau khi thử. | (a) `/login?error=google_cancelled`, không tạo tài khoản. (b) `/login?error=google_unavailable`. Đăng nhập email trong cả hai trường hợp vẫn hoạt động. |
| **Q34** (FR-026) | Đăng ký email mật khẩu bằng email Google **B hoặc C** chưa dùng cho việc khác; `UPDATE users SET email_verified_at = now(), status = 'BANNED' WHERE email = '<email>'` rồi `INSERT INTO user_suspensions (user_id, kind, reason, starts_at) SELECT id, 'BAN', 'Spam', now() FROM users WHERE email = '<email>'`. Đăng nhập email mật khẩu: nhận 403 `ACCOUNT_BANNED` kèm link đóng tài khoản (`/account-status` → "Đóng tài khoản"), gõ `DELETE`. Rồi bấm "Tiếp tục với Google" bằng đúng Google đó. | Tài khoản đã đóng, `blocked_emails` có hash (không có email rõ). Google: `/login?error=registration_refused`, không tạo tài khoản, không nêu lý do. |
| **Q43** (FR-019, FR-013) | Tạo tài khoản chưa xác minh trùng email Google, đình chỉ nó (`status = 'SUSPENDED'` kèm dòng `user_suspensions` có `ends_at` trong tương lai), rồi bấm Google; lặp lại sau khi chuyển sang cấm. | Về `/account-status` có lý do, ngày kết thúc (đình chỉ) hoặc link đóng tài khoản (cấm); địa chỉ không còn `#…`; tài khoản, án và dữ liệu không đổi; không có audit `ACCOUNT_RESET`. |

## 3. T149b và Q42: xác thực lại bằng Google (bước quan trọng nhất)

Dùng tài khoản Google-only tạo ở Q30 (có `has_password = false`).

1. Đăng nhập bằng Google. Mở `http://localhost:3000/profile/security`: thấy "Đặt mật khẩu" với nút **Xác thực lại với Google**.
2. Mở cửa sổ log song song: `docker compose logs -f app` (lọc: `docker compose logs -f app | Select-String -Pattern "re-authentication"`| findstr /i "re-authentication"`).
3. Bấm nút. **Quan sát:** Google phải **bắt đăng nhập lại** (màn chọn tài khoản hoặc nhập mật khẩu) dù trình duyệt đang đăng nhập Google. Nếu nó đi thẳng qua không hỏi, ghi lại: nghĩa là `prompt=login` không được tôn trọng.
4. Đăng nhập lại đúng tài khoản A. Kết quả mong đợi: về `/profile/security?reauth=done`, hiện form đặt mật khẩu; log có `Google re-authentication accepted for a session`.
5. Điền mật khẩu mới, gửi: thành công; sau đó trang đổi thành "Đổi mật khẩu"; đăng nhập email mật khẩu được.
6. Lặp lại ba trường hợp lỗi và đọc **dòng log**:

| Trường hợp | Kết quả đúng | Dòng log |
|---|---|---|
| Ở Google bấm Hủy | Về `/profile/security?reauth=cancelled`, vẫn đăng nhập | (không có; Google báo `access_denied`) |
| Chọn tài khoản Google **khác** (B) | `?reauth=cancelled`, vẫn đăng nhập, không có phiên mới | `…the session is no longer open or the Google account is not the owner` |
| (nếu xảy ra) Google không trả `auth_time` | `?reauth=cancelled` mỗi lần, kể cả khi đúng tài khoản | **`…the ID token has no auth_time`** |

7. Lặp lại bước 3–4 ở `/profile/delete` (US4-1, US4-2): sau khi xác thực lại, trang hiện ô gõ `DELETE` không có ô mật khẩu. **Chỉ xóa bằng một tài khoản thử.**

**Cách đọc kết quả T149b.**

- *Đạt:* log có `accepted` ở bước 4, Google bắt đăng nhập lại ở bước 3. Ghi vào `specs/010-user-authentication-roles/research.md` R7 ngày kiểm, loại client (Testing, Web), và rằng `auth_time` có trả; tick T149b, sửa dòng "chặn" ở bảng cuối mục 40 và 011 🕓 #20; đổi Q42 và US3-6, US4-1 thành "đã kiểm với Google thật".
- *Không đạt, dòng log `no auth_time`:* **dừng**, không sửa tiếp code. Theo mục 40 của research: nhóm chọn cách khác cho tài khoản chỉ Google (ví dụ xác nhận qua link email) và sửa spec 010, 011 (FR-029, FR-031) trước. Việc từ chối đã an toàn (không bao giờ chấp nhận nhầm).
- *Không đạt, dòng log `auth_time is before the start of the flow` dù vừa đăng nhập lại:* có thể do lệch đồng hồ giữa Google và máy bạn (so sánh `(Get-Date).ToUniversalTime()` với giờ chuẩn) hoặc Google không ép đăng nhập lại (bước 3). Ghi lại cả hai quan sát; đây là rủi ro đã nêu trong mô tả PR.

## 4. Nút Google ở CSP (C-8)

Vừa làm Q30 vừa kiểm: mở `http://localhost:3000/login`, bật DevTools (F12) tab **Console** và **Network**, bấm "Tiếp tục với Google", đăng nhập, quay về.

- Console **không có** dòng nào chứa "Content Security Policy" hay "Refused to …" ở các trang `/login`, `/auth/callback` và trang sau đó.
- Network: `GET /api/v1/auth/oauth2/google` → 302 tới `accounts.google.com`; callback → 302 về `/auth/callback`.
- Test Playwright C-8 (`csp.spec.ts`) được viết cho trường hợp Google **chưa** cấu hình (chờ `/login?error=google_unavailable`); khi đã có client thật nó dẫn tới `accounts.google.com`, nên chạy lại `csp.spec.ts` với `.env` đang trống Google hoặc bỏ qua test C-8.

## 5. Ghi lại và dọn dẹp

- Ghi kết quả từng bước vào `docs/test/scrum-100-acceptance-criteria.md` (mục 6, cột Kết quả) và `specs/010-user-authentication-roles/research.md` R7. Không dán client secret hay token vào đó.
- Xong thì xóa hai dòng Google khỏi `.env` (hoặc để trống) và `docker compose up -d --force-recreate app`. Xóa client trên Google Cloud nếu không dùng nữa. Nếu secret từng bị lộ ra ngoài máy, tạo secret mới ở Credentials.
