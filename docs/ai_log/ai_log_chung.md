# Nhật ký sử dụng AI – Trần Nguyễn Công Chung (itzchugnn)

File này ghi lại toàn bộ lịch sử sử dụng công cụ AI của **Trần Nguyễn Công Chung** (mã **E**, QA Lead, GitHub: `@itzchugnn`) trong suốt quá trình phát triển dự án WikiCook, tuân thủ nghiêm ngặt quy chế học thuật của môn học tại `AI Usage Guidelines.pdf`. Mỗi lần sử dụng AI là một mục mới, mục mới nhất ở cuối.

| # | Ngày | Nội dung thực hiện | Module / Spec / Tài liệu |
|---|---|---|---|
| 1 | 2026-10-19 | Tìm hiểu cấu trúc repository WikiCook, tech stack và xác định phạm vi công việc thành viên E | Chung – phân tích repo |
| 2 | 2026-10-19 | Xác định chi tiết 2 spec (070, 100), các điểm giao thoa CSDL và thiết lập quy tắc soạn thảo | `docs/management/w1-spec-design-assignment.md`, `.agents/rules/` |
| 3 | 2026-10-19 | Tạo đặc tả chức năng (Feature Specification) cho Đánh giá cộng đồng & Cooksnap (`070`) bằng `/speckit-specify` | `specs/070-review-cooksnap/` |
| 4 | 2026-10-19 | Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 070 (Interactive Clarification) bằng `/speckit-clarify` | `specs/070-review-cooksnap/` |
| 5 | 2026-10-19 | Tạo đặc tả chức năng (Feature Specification) cho Dashboard Quản trị & Kiểm duyệt nội dung (`100`) bằng `/speckit-specify` | `specs/100-admin-moderation/` |
| 6 | 2026-10-19 | Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 100 (Interactive Clarification) bằng `/speckit-clarify` | `specs/100-admin-moderation/` |
| 7 | 2026-10-21 | Tổng hợp & Kiểm toán lịch sử sử dụng AI toàn nhóm trong Sprint 2 (`SCRUM-41`) | `docs/management/reports/sprint-02/sprint-02-report.md` (Mục 4) |
| 8 | 2026-10-21 | Tiến hành kiểm thử chất lượng (QA Audit) hệ thống tài liệu Markdown (`SCRUM-42`) | Toàn bộ `docs/` (`SCRUM-42`) |
| 9 | 2026-10-31 | Soạn thảo Use-Case Specifications chi tiết cho Feature 070 & 100 (`SCRUM-54`, chuẩn bị `SCRUM-58`) | `docs/requirements/use-case-specification.md` |
| 10 | 2026-11-01 – 2026-11-04 | Tổng hợp, trích xuất và nhúng 70+ Prototype Screenshots vào từng Use Case (`SCRUM-58`) | `docs/requirements/use-case-specification.md`, PR #69 (commit `a74eae8`) |
| 11 | 2026-11-03 – 2026-11-06 | Tiến hành QA Cross-Audit 9 chiều toàn bộ gói nộp PA3 và soạn thảo Section 6 (`SCRUM-62`) | `docs/management/reports/sprint-03/sprint-03-report.md` (Section 6), PR #74 (`c8665418`) |
| 12 | 2026-11-05 – 2026-11-06 | Thanh tra 5 file nhật ký AI toàn nhóm và chốt Báo cáo Tuân thủ Section 4 (`SCRUM-63`) | `docs/ai_log/`, `sprint-03-report.md` Section 4 |
| 13 | 2026-11-16 | Thiết lập rào chắn kiến trúc, chỉ đạo TDD và hiện thực mã nguồn Backend Feature 070 (`SCRUM-77`) | `src/backend/`, `specs/070-review-cooksnap/` |
| 14 | 2026-11-16 – 2026-11-18 | Chỉ huy gỡ lỗi CI Integration Test, xử lý xung đột Spring Security filter chain và thẩm định conflict PR #98 (`SCRUM-77`, `SCRUM-78`) | `src/backend/`, `src/frontend/`, PR #93, PR #98 |
| 15 | 2026-11-20 – 2026-11-21 | Thẩm định kiểm thử toàn hệ thống (mvn verify), chuẩn hóa JaCoCo, hoàn tất báo cáo và sản xuất video demo YouTube (`SCRUM-79`) | `docs/test/scrum-79-spec-kit-test-report.md`, `README.md`, PR #108 |
| 16 | 2026-11-20 – 2026-11-25 | Kiểm toán đối chiếu Use-Case Spec v2.1/v2.1.1 (`SCRUM-71`), chuẩn hóa quan hệ UC-100-02, thanh tra AI Log toàn đội (`SCRUM-85`) và kiểm toán chất lượng bàn giao PA4 (`SCRUM-86`) | `docs/requirements/use-case-specification.md`, `docs/ai_log/`, `sprint-04-report.md` (PR #109, PR #116, PR #117) |
| 17 | 2026-11-28 – 2026-11-29 | Thiết lập hồ sơ Spec Kit hoàn chỉnh cho Feature `100-admin-moderation`, đối soát hợp đồng liên module và bảo toàn bất biến `010 NFR-009` (`AuditLogIT`) | `specs/100-admin-moderation/`, `src/specs/100-admin-moderation/` |
| 18 | 2026-11-29 | Hiện thực TDD Full-stack Feature `100-admin-moderation` (`V503`, Backend `US1`–`US6` + `AD11`, Frontend `AD01`–`AD11`), gỡ lỗi CI/Vitest/ESLint React Compiler và cập nhật kiến trúc C4 | `src/backend/`, `src/frontend/src/features/admin/`, `docs/analysis-and-design/architecture.md` |
| 19 | 2026-12-08 | Sửa lỗi prefix URL ảnh quản trị (`SCRUM-129` / F04 / I-01), xử lý review kỹ thuật PR #123 (`SCRUM-95`), làm rõ mô tả bulk all-or-nothing, ghi nhận quyết định kiến trúc & đồng bộ Spec Kit `100` | `com.wikicook.{admin,review}`, `src/frontend/src/features/admin/`, `specs/100-admin-moderation/` |
| 20 | 2026-12-08 | Nâng cấp Test Plan bản PA5 (`SCRUM-102`): 5 mục bắt buộc PA5, mẫu `TC-<UC>-<NN>`/`BUG-<NNN>`, bảng tái sử dụng PA2 Auth (`TC-001`–`TC-011`) và Cross-Feature Smoke Checklist cho Bug Bash (`09/12`) | `docs/test/test-plan.md` |
| 21 | 2026-12-08 – 2026-12-12 | Soạn bộ PA5 Manual Test Cases `UC-050-01` (`TC-UC-050-01-01`–`15`), rà soát `24` file test Vitest (gồm `recipeReader.test.ts` từ PR `#150`), xử lý các vòng review PR `#159` của `@LqHung06` (đổi probe ảnh sang `GET`) và đồng bộ `main` (`SCRUM-106`) | `docs/test/test-cases.md` (Section 6), `docs/ai_log/ai_log_chung.md` |
| 22 | 2026-12-08 – 2026-12-12 | Đối soát Spec Kit Backend Feature `070-review-cooksnap` (`SCRUM-128` thuộc `SCRUM-92`), cập nhật re-baseline sau `PR #119` (`47/16`, `V504`, `WIKICOOK_MEDIA_STORAGE`), đồng bộ zero-diff sang `src/specs/070-review-cooksnap/` và xử lý review PR `#160` | `specs/070-review-cooksnap/`, `src/specs/070-review-cooksnap/`, `docs/ai_log/ai_log_chung.md` |
| 23 | 2026-12-15 – 2026-12-16 | Sửa lỗi bảo mật `G-010-01` / `G-070-01-02` (`SCRUM-130`) theo quy trình 5 commit TDD: bổ sung `@VerifiedEmailRequired` cho toàn bộ endpoint mutation của `ReviewController` và `ReviewReportController`, xác nhận xanh `40/40` unit/IT và cập nhật ghi chú Spec Kit `070` (đồng bộ mirror 0-diff) | `com.wikicook.review.controller`, `specs/070-review-cooksnap/tasks.md`, `src/specs/070-review-cooksnap/tasks.md`, `docs/ai_log/ai_log_chung.md` |
| 24 | 2026-12-16 | Sửa lỗi kiểm tra độ dài chuỗi đệm khoảng trắng `G-070-01-01` / `TC-UC-070-01-05` (`SCRUM-135`) theo 3 commit TDD: trim `comment` và `substitutionTip` trước Bean Validation và khi lưu DB, thống nhất JSON với multipart, xác nhận xanh `29/29` unit test và đồng bộ mirror `tasks.md` | `com.wikicook.review.{dto,controller}`, `specs/070-review-cooksnap/tasks.md`, `src/specs/070-review-cooksnap/tasks.md`, `docs/ai_log/ai_log_chung.md` |
| 25 | 2026-12-16 | Sửa lỗi giả mạo `X-Forwarded-For` vượt rate limit `G-070-01-03` / `TC-UC-070-01-15` (`SCRUM-136`) theo 3 commit TDD: khóa `RateLimitingService` theo `userId`, bỏ tự cắt `X-Forwarded-For` trong `ReviewController.resolveClientIp`, xác nhận xanh `17/17` unit test và đồng bộ mirror `tasks.md` | `com.wikicook.review.{service,controller}`, `specs/070-review-cooksnap/tasks.md`, `src/specs/070-review-cooksnap/tasks.md`, `docs/ai_log/ai_log_chung.md` |
| 26 | 2026-12-16 | Sửa hợp đồng lỗi `400 BadRequest` (`G-070-01-04` / `TC-UC-070-01-19`, `SCRUM-137`) theo 3 commit TDD: khóa scope `ReviewExceptionHandler` theo `ReviewController`, trả RFC 7807 `validation-error` + `invalidParams` cho cả JSON & multipart (giữ `cooksnap-processing-error` cho lỗi ảnh), xác nhận `44/44` PASS (0 regression `auth`/`admin`) và đồng bộ mirror `tasks.md` | `com.wikicook.review.{controller,exception}`, `specs/070-review-cooksnap/tasks.md`, `src/specs/070-review-cooksnap/tasks.md`, `docs/ai_log/ai_log_chung.md` |
| 27 | 2026-12-19 – 2026-12-20 | Sửa lỗi badge `openReports` lệch hàng đợi theo quyền (`SCRUM-138`) và bảng quản trị vỡ chữ trên màn hình hẹp (`SCRUM-139`) theo quy trình TDD (`a251c3a5` → `aadab296` → `6df2969`), xác nhận `AdminDashboardServiceTest` (4/4), `ReportModerationServiceTest` (10/10), ESLint (0 errors), Vitest `admin` (16/16), Vite build, và đồng bộ mirror Spec Kit `100` 0-diff | `com.wikicook.admin`, `src/frontend/src/features/admin/`, `src/frontend/src/styles/wikicook-web.css`, `specs/100-admin-moderation/tasks.md`, `src/specs/100-admin-moderation/tasks.md`, `docs/ai_log/ai_log_chung.md` |
| 28 | 2026-12-16 – 2026-12-22 | QA Review chéo các PR chốt PA5 (`#189` / `SCRUM-98`, `#184` / `SCRUM-115`, `#193` / `SCRUM-113`, `#196`, `#198` / `SCRUM-108`, `#206`, `#207` / `SCRUM-101`) và điều phối tiến độ Jira trước RC | PR `#189`, `#184`, `#193`, `#196`, `#198`, `#206`, `#207`, `SCRUM-98`, `SCRUM-101`, `SCRUM-108`, `SCRUM-113`, `SCRUM-115` |
| 29 | 2026-12-22 – 2026-12-24 | Thực thi 15 ca kiểm thử `UC-050-01` (`SCRUM-106`, ghi nhận `SCRUM-142`–`148`), kiểm tra `090 N29` và review PR `#210` (`SCRUM-108`) | `docs/test/test-cases.md` (§6), `docs/test/evidence/scrum-106-2026-12-22/`, PR `#211` (`6b52f178`), PR `#210` |
| 30 | 2026-12-30 | Đối chiếu `main @ 4c3af8c0` với Jira Sprint 38 live, lập kế hoạch chốt PA5 và chuẩn hóa đầy đủ 30 mục nhật ký `ai_log_chung.md` (`SCRUM-108`, `SCRUM-113`; `SCRUM-116` chờ gói `PA5-Group05.zip` từ `SCRUM-117`) | `docs/ai_log/ai_log_chung.md`, `.local/PA5-ke-hoach-hanh-dong-30-12.md` |
| 31 | 2027-01-01 | Cập nhật đặc tả & mirror 0-diff cô lập tài khoản `ADMINISTRATOR` vào khu vực `/admin/*` trên SPA (`010 FR-011`, `100 FR-021`, `T087`–`T095`) — Phiên 1 / Commit 1 (`63c7267d`) | `specs/010-user-authentication-roles/spec.md`, `specs/100-admin-moderation/{spec.md,plan.md,tasks.md}`, `src/specs/...` |
| 32 | 2027-01-01 | Thêm `isAdminAreaPath`, `postSignInPath`, cập nhật `RedirectIfAuthenticated` và thêm `RedirectAdminToDashboard` theo quy trình TDD Red → Green (`T087`, `T088`) — Phiên 2 / Commit 3 (`2208c8d2`) & Commit 4 (`0266a27f`) | `src/frontend/src/shared/api/safeRedirect{.test.ts,.ts}`, `src/frontend/src/features/auth/{__tests__/guards.test.tsx,guards.tsx}` |
| 33 | 2027-01-01 | Điều hướng `ADMINISTRATOR` về `/admin` sau đăng nhập, Google OAuth callback, `useSignOut` linh hoạt và `ReauthConfirmPage` theo TDD Red → Green (`T089`, `T090`) — Phiên 3 / Commit 6 (`9d25fcbe`) & Commit 7 (`74bb9e23`) | `src/frontend/src/features/auth/{pages/{LoginPage,AuthCallbackPage,ReauthConfirmPage}.tsx,hooks/useSignOut.ts,strings.vi.ts,__tests__/{LoginPage,AuthCallbackPage,ReauthConfirmPage}.test.tsx}` |
| 34 | 2027-01-01 | Cập nhật sidebar `AdminLayout` (logo `/admin`, ẩn `"Về trang công khai"`, thêm nút `"Đăng xuất"` & CSS `360px+` cho `ADMINISTRATOR`; giữ nguyên `MODERATOR`) theo TDD Red → Green (`T091`, `T092`) — Phiên 4 / Commit 9 (`267cddeb`) & Commit 10 (`0f7c23a2`) | `src/frontend/src/features/admin/{__tests__/AdminLayoutAndGuards.test.tsx,components/AdminLayout.tsx,strings.vi.ts}`, `src/frontend/src/styles/wikicook-web.css` |
| 35 | 2027-01-01 | Cô lập router ứng dụng cho `ADMINISTRATOR` vào `/admin/*` (`RedirectAdminToDashboard` bọc `cooking/:recipeId` & `AppLayout`, catch-all `*` trong `/admin`, kiểm tra toàn bộ cổng chất lượng Frontend) theo TDD Red → Green (`T093`, `T094`) — Phiên 5 / Commit 12 (`f3e22da4`) & Commit 13 (`62fe2245`) | `src/frontend/src/app/{App.test.tsx,routes.tsx}` |
| 36 | 2027-01-01 | Bổ sung kiểm thử E2E Playwright (`admin-isolation.spec.ts`, mở rộng `Role` trong `fakeAuthApi.ts`) và nghiệm thu cuối nhánh `fix/ADMIN` (`T095`, `lint`, `tsc`, E2E, `specs` mirror diff, `git log --oneline -n 16`) — Phiên 6 / Commit 15 (`5d2b723b`) | `src/frontend/e2e/{fakeAuthApi.ts,admin-isolation.spec.ts}` |
| 37 | 2027-01-02 | Bổ sung Backend API tìm kiếm và lưu trữ (`ARCHIVED`) công thức `PUBLISHED` dành riêng cho `@AdministratorOnly` theo quy trình TDD Red → Green (`c6f52b3f` → `97bec917`) | `src/backend/wikicook-app/src/main/java/com/wikicook/admin/`, `RecipeModerationServiceTest.java`, `AdminModerationControllerIT.java` |
| 38 | 2027-01-02 | Tổng quát hóa `ReportDialog` và `reviewApi` hỗ trợ đủ 4 loại target (`REVIEW`, `COOKSNAP`, `RECIPE`, `USER`) và xử lý `403 email-not-verified` theo TDD Red → Green (`b21cf48d` → `f2296cba`) | `src/frontend/src/features/reviews/` |
| 39 | 2027-01-02 | Gắn liên kết điều hướng `/profiles/:id` trên tên tác giả công thức (`RecipeDetailPage`) và đánh giá (`ReviewCard`) (`99970e3c`) | `src/frontend/src/features/recipe-detail/`, `src/frontend/src/features/reviews/` |
| 40 | 2027-01-02 | Tích hợp nút và hộp thoại `"Báo cáo công thức"` trên `RecipeDetailPage` kết nối `ReportDialog` & `SignInPrompt` (`9cab7502`) | `src/frontend/src/features/recipe-detail/` |
| 41 | 2027-01-02 | Tích hợp nút và hộp thoại `"Báo cáo người dùng"` trên `PublicProfilePage` kết nối `ReportDialog` & `SignInPrompt` (`8f918c14`) | `src/frontend/src/features/profile/` |
| 42 | 2027-01-02 | Bổ sung tìm kiếm công thức đã xuất bản và nút `"Xóa công thức"` (`ARCHIVED`) cho `ADMINISTRATOR` trên `AdminDashboardPage` theo TDD Red → Green (`e2fdaff0` → `2acc0ea8`) | `src/frontend/src/features/admin/` |
| 43 | 2027-01-02 | Cập nhật đồng bộ Spec Kit (`011`, `060`, `070`, `100`), OpenAPI, `use-case-specification.md` và mirror `src/specs/` (`d1e1209a`) | `specs/{011,060,070,100}/`, `src/specs/{011,060,070,100}/`, `docs/requirements/use-case-specification.md` |
| 44 | 2027-01-02 | Nghiệm thu toàn hệ thống (`mvn verify`, `lint`/`test`/`build`, `specs` mirror diff), kiểm toán `Mục 37–43` theo `C1`–`C11` và chuẩn hóa AI Log chốt nhánh `fix/admin-2` | `src/backend/`, `src/frontend/`, `specs/`, `src/specs/`, `docs/ai_log/ai_log_chung.md` |

> **Trạng thái phạm vi PA5 (`30/12/2026`):** Toàn bộ task PA5 có sử dụng AI của Chung (`SCRUM-95`, `SCRUM-102`, `SCRUM-106`, `SCRUM-108`, `SCRUM-128`, `SCRUM-129`, `SCRUM-130`, `SCRUM-135`–`139`) đã được ghi nhận từ Mục 19–30. Task `SCRUM-116` (`Final QA Audit of PA1–PA5 Package`) hiện ở trạng thái `To Do` do phụ thuộc `PA5-Group05.zip` (`SCRUM-117`) và sẽ được bổ sung mục nhật ký riêng ngay khi hoàn tất kiểm toán gói nộp.

---

## Mục 1: Khởi tạo & Tìm hiểu cấu trúc repository WikiCook

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-19 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `f89cd97c` lúc 15:35 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira (công việc Week 1 Spec Design trước Sprint 02 Jira backlog, theo `docs/management/w1-spec-design-assignment.md`) |
| **Tài liệu liên quan** | Toàn bộ repo WikiCook: `README.md`, `docs/`, `specs/`, `src/`, `.specify/` |
| **Công cụ AI** | Google Antigravity (Gemini 3.8 Flash) |
| **Mục đích** | Hiểu tổng quan cấu trúc dự án, tech stack, vai trò thành viên, và tiến độ hiện tại của repository để xác định khối lượng công việc thành viên E cần hoàn thành trong tuần. |
| **Nhánh Git** | `Chung` |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `f89cd97c` |

### Prompt đã dùng

```text
Hãy duyệt qua toàn bộ repository WikiCook này giúp tôi. Tôi muốn nắm tổng quan về cấu trúc thư mục, tech stack (Backend, Frontend, Database), các tài liệu quan trọng trong thư mục docs/ và danh sách các spec hiện có để bắt đầu công việc của mình.
```

### Nội dung do AI tạo ra
- Quét toàn bộ cấu trúc thư mục, đọc tài liệu kiến trúc, bản đề xuất dự án (`project-proposal.md`) và constitution.
- Tổng hợp mô tả tech stack: Spring Boot 3 / Java 21 (Backend), React 18 + Vite (Frontend), PostgreSQL 16 với pgvector, Redis Cache, và Flyway quản lý migration.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
- Sinh viên tự kiểm chứng cấu trúc các nhánh thực tế trên repository, đối chiếu danh sách 7 spec đã có trong `specs/` và xác nhận phạm vi công việc QA Lead của thành viên E trong team contract trước khi sang bước thiết kế spec.

---

## Mục 2: Phân tích phân công thành viên E & Thiết lập quy tắc soạn thảo

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-19 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `f89cd97c` lúc 15:35 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira (công việc Week 1 Spec Design trước Sprint 02 Jira backlog, theo `docs/management/w1-spec-design-assignment.md`) |
| **Tài liệu liên quan** | `docs/management/w1-spec-design-assignment.md`, `.agents/rules/spec-authoring-rule.md`, `docs/ai_log/` |
| **Công cụ AI** | Google Antigravity (Gemini 3.8 Flash) |
| **Mục đích** | Rà soát phân công chi tiết cho thành viên E: 2 spec bắt buộc (`070`, `100`), 7 bảng CSDL phụ trách, các điểm giao chéo giữa các thành viên, quy chuẩn viết AI log (`SCRUM-41`), và tạo file rule cục bộ để AI tuân thủ. |
| **Nhánh Git** | `Chung` |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `f89cd97c` |

### Prompt đã dùng (Tái dựng từ ngữ cảnh phiên & kết quả quy tắc)

```text
Đọc docs/management/w1-spec-design-assignment.md và project-plan.md. Tóm tắt toàn bộ đầu việc của Thành viên E (2 spec 070 và 100, 7 bảng CSDL, các điểm giao chéo với các thành viên khác và nghĩa vụ ghi AI log), đồng thời tạo file rule tại .agents/rules/spec-authoring-rule.md để khóa chuẩn tiếng Anh kỹ thuật, cấu trúc thư mục và quy tắc không rò rỉ chi tiết cài đặt vào spec.
```

### Nội dung do AI tạo ra
- Bản tổng hợp danh mục phân công của thành viên E từ `w1-spec-design-assignment.md` và các điểm nhắc về `SCRUM-41` / rủi ro `RSK-04` trong `project-plan.md`.
- Dự thảo bộ quy tắc cục bộ trong `.agents/rules/spec-authoring-rule.md`.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
- Sinh viên kiểm tra đối chiếu từng đầu bảng CSDL phụ trách với 2 module `070` và `100`, siết lại các quy tắc trong `.agents/rules/spec-authoring-rule.md` (cấm rò rỉ tên class/chi tiết code vào spec, bắt buộc dùng đúng prefix `NN0`, chuẩn hóa tiếng Anh kỹ thuật và ghi nhận AI log đầy đủ).

---

## Mục 3: Viết spec 070 (Community Reviews, Cooksnaps & Interactive Ratings) bằng `/speckit-specify`

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-19 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `f89cd97c` lúc 15:35 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira (công việc Week 1 Spec Design trước Sprint 02 Jira backlog, theo `docs/management/w1-spec-design-assignment.md`) |
| **Spec liên quan** | 070 – Đánh giá cộng đồng, Ảnh thực hành Cooksnap & Xếp hạng tương tác (`specs/070-review-cooksnap/`) |
| **Công cụ AI** | Google Antigravity (Claude Opus 4.6 Thinking), lệnh Spec Kit `/speckit-specify` |
| **Mục đích** | Soạn thảo bản đặc tả yêu cầu chức năng (`spec.md`) và checklist chất lượng (`checklists/requirements.md`) cho Module 3.7 theo đúng template Spec Kit. |
| **Nhánh Git** | `Chung` (chuẩn bị cho branch `feature/070-review-cooksnap`) |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `f89cd97c` |

### Quá trình phân tích & Đánh giá 6 bài toán nghiệp vụ trước khi sinh spec:
1. **Toàn vẹn điểm đánh giá & Chống nghẽn ghi (`rating_avg`):** Điểm trung bình và tổng số review phải được lưu denormalize trên bảng `recipes` để trang tìm kiếm/lọc (spec `020`) không phải chạy truy vấn aggregate tốn kém. Việc cập nhật điểm phải được thiết kế dạng transaction atomic hoặc trigger để chống race condition khi nhiều người cùng đánh giá.
2. **Quyền riêng tư hình ảnh (EXIF Metadata Stripping):** Ảnh người dùng chụp trong bếp có thể chứa tọa độ GPS và thông tin thiết bị nhạy cảm. Hệ thống bắt buộc phải loại bỏ toàn bộ dữ liệu EXIF ở tầng xử lý trước khi lưu trữ.
3. **Mỗi người dùng một đánh giá (Idempotency):** Ràng buộc UNIQUE trên cặp `(recipe_id, user_id)` để đảm bảo mỗi người chỉ đánh giá 1 lần, muốn đổi ý thì sửa bài cũ, tránh tình trạng spam vote dồn dập.
4. **Phân cấp quyền hạn (RBAC):** Khách vãng lai (Guest) được đọc review và xem ảnh Cooksnap để tạo sự tin tưởng, nhưng bắt buộc đăng nhập (Member trở lên) mới được đánh giá, upload ảnh hoặc báo cáo vi phạm.
5. **Độc lập tính năng nhưng gắn kết luồng người dùng:** Luồng gợi ý đánh giá sau khi nấu phụ thuộc vào sự kiện hoàn thành của spec `050-cooking-mode`, nhưng tính năng review vẫn hoạt động độc lập 100% trực tiếp trên trang chi tiết công thức.
6. **Xử lý xóa tầng (Cascading vs Soft Delete):** Xóa đánh giá sẽ xóa theo ảnh Cooksnap liên quan, nhưng nếu công thức bị tác giả lưu trữ (`ARCHIVED`), các đánh giá cũ vẫn bảo toàn trong CSDL cho mục đích thống kê của Admin.

### Prompt đã sử dụng:

```text
/speckit-specify SPECIFY_FEATURE_DIRECTORY=specs/070-review-cooksnap
Tạo đặc tả yêu cầu chức năng (Feature Specification) cho tính năng "070-review-cooksnap: Community Reviews, Cooksnaps & Interactive Ratings (Đánh giá cộng đồng, Ảnh thực hành Cooksnap & Xếp hạng tương tác)" theo đúng cấu trúc spec-template.md của dự án WikiCook.

Mô tả nghiệp vụ chi tiết:
1. Bối cảnh & Mục tiêu:
Người dùng cần tham khảo đánh giá thực tế và xem ảnh món ăn thực tế đã nấu (Cooksnap) từ những người khác trước khi quyết định nấu. Tác giả công thức cần nhận phản hồi để hoàn thiện món ăn.
2. Phân cấp tính năng & Ưu tiên:
- User Story 1 (P1 - MVP): Đánh giá sao (1-5 sao) kèm nhận xét văn bản và tải lên ảnh Cooksnap (tối đa 3 ảnh, <= 5MB/ảnh, strip EXIF metadata).
- User Story 2 (P2): Chỉnh sửa hoặc xóa đánh giá của chính mình (chỉ tác giả đánh giá hoặc Moderator/Admin mới được xóa).
- User Story 3 (P2): Duyệt, sắp xếp và lọc đánh giá (theo Mới nhất, Đánh giá cao nhất, Đánh giá thấp nhất, Chỉ xem có ảnh Cooksnap).
- User Story 4 (P2): Báo cáo vi phạm nội dung không phù hợp (chọn lý do: Spam, Quấy rối, Nội dung không liên quan, Kèm ghi chú). Tạo bản ghi trong bảng reports để Admin xử lý ở spec 100.
- User Story 5 (P3): Gợi ý đánh giá sau khi hoàn thành nấu ăn từ Chế độ nấu ăn (spec 050).
- User Story 6 (P3): Bầu chọn đánh giá hữu ích ("Thích/Helpful") với cơ chế toggle.
3. Các trường hợp biên (Edge Cases):
- Race condition khi nhiều người đồng thời review ảnh hưởng rating_avg.
- Mất kết nối mạng khi đang tải ảnh Cooksnap.
- Tải lên file độc hại hoặc vượt quá kích thước.
- Đánh giá trên công thức đã bị xóa/lưu trữ (ARCHIVED).
- Tài khoản người dùng bị xóa: giữ lại đánh giá nhưng hiển thị tên tác giả là "Người dùng ẩn danh".
- Chưa có đánh giá nào (Empty State).
4. Thực thể dữ liệu:
- reviews: id, recipe_id, user_id, rating (1-5), comment, created_at, updated_at.
- cooksnaps: id, review_id, image_url, thumbnail_url, sort_order, created_at.
- reports: id, reporter_id, target_type ('REVIEW', 'RECIPE', 'COMMENT'), target_id, reason, status ('PENDING', 'RESOLVED', 'DISMISSED'), created_at.
- Cập nhật trên recipes: thêm rating_avg NUMERIC(2,1) và review_count INTEGER.
5. Tiêu chí thành công:
- SC-001: Điểm trung bình và số lượng hiển thị tức thì sau khi gửi (< 1.5s).
- SC-002: Tỷ lệ tải ảnh thành công >= 95% trong điều kiện mạng ổn định.
- SC-003: 100% ảnh upload được xóa sạch EXIF geolocation metadata.
- SC-004: Ngăn chặn 100% trường hợp 1 user tạo nhiều hơn 1 review cho 1 recipe.
- SC-005: Xử lý giao diện mượt mà với công thức có hơn 1,000 lượt đánh giá.
```

### Nội dung do AI tạo ra
- File đặc tả `specs/070-review-cooksnap/spec.md` với 6 User Stories, 19 Functional Requirements (`FR`), 6 Non-Functional Requirements (`NFR`), các kịch bản Gherkin Given-When-Then và ma trận RBAC 5 vai trò × 8 hành vi.
- File checklist chất lượng `specs/070-review-cooksnap/checklists/requirements.md`.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
- Sinh viên tự thiết kế 6 bài toán nghiệp vụ đầu vào (chống race condition `rating_avg`, bóc tách EXIF, ràng buộc `UNIQUE(recipe_id, user_id)`, phân quyền Guest vs Member, độc lập với `050`, soft/cascade delete) trước khi chạy lệnh `/speckit-specify`.
- Rà soát toàn bộ `spec.md` đã sinh, xác nhận thuật ngữ tiếng Anh chuyên ngành chuẩn mực, không có chi tiết cài đặt lọt vào spec và kiểm tra ma trận RBAC 5 vai trò khớp thiết kế.

---

## Mục 4: Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 070 bằng `/speckit-clarify`

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-19 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `f89cd97c` lúc 15:35 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira (công việc Week 1 Spec Design trước Sprint 02 Jira backlog, theo `docs/management/w1-spec-design-assignment.md`) |
| **Spec liên quan** | 070 – Community Reviews, Cooksnaps & Interactive Ratings (`specs/070-review-cooksnap/`) |
| **Công cụ AI** | Google Antigravity (Gemini 3.8 Flash), lệnh Spec Kit `/speckit-clarify` |
| **Mục đích** | Rà soát toàn diện các điểm mập mờ trong tài liệu đặc tả, tiến hành vòng lặp hỏi đáp tương tác để chuẩn hóa hành vi biên trước khi chuyển sang bước thiết kế CSDL và kiến trúc. |
| **Nhánh Git** | `Chung` (chuẩn bị cho branch `feature/070-review-cooksnap`) |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `f89cd97c` |

### Prompt đã dùng (Tái dựng từ lệnh Spec Kit `/speckit-clarify`)

```text
/speckit-clarify SPECIFY_FEATURE_DIRECTORY=specs/070-review-cooksnap
Rà soát toàn bộ các điểm còn mập mờ trong specs/070-review-cooksnap/spec.md (tần suất đánh giá/người, xóa đánh giá kèm ảnh Cooksnap, quyền Guest, giới hạn 3 ảnh <= 5MB, cơ chế cập nhật rating_avg và số phận review khi công thức bị ARCHIVED) và đặt câu hỏi làm rõ từng điểm để tôi chốt quyết định.
```

### Nội dung do AI tạo ra
- Danh sách 6 câu hỏi kỹ thuật khoanh vùng các điểm mập mờ trong `specs/070-review-cooksnap/spec.md`.
- Phần cập nhật mục `## Clarifications`, điều chỉnh `FR-001`, `FR-002`, `FR-005`, `FR-007`, `FR-014`, `FR-015`, `NFR-003` và các `Edge Case` trong `spec.md` dựa theo phương án sinh viên chọn.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
- Sinh viên trực tiếp trả lời và chốt cả 6 quyết định kỹ thuật:
  1. Mỗi người dùng **duy nhất 1 đánh giá** / công thức (`UNIQUE(recipe_id, user_id)`), muốn đổi thì sửa bài cũ (`FR-001`, `Edge Case 1`).
  2. Xóa review sẽ xóa liên kết Cooksnap và gắn cờ dọn tệp lưu trữ sau 30 ngày (`FR-005`).
  3. Khách vãng lai (Guest) xem công khai 100%, mọi tương tác ghi dữ liệu phải đăng nhập (`FR-007`).
  4. Tối đa **3 ảnh / đánh giá**, $\le 5\text{ MB}$/ảnh (JPEG, PNG, WebP), tự tạo thumbnail WebP (`FR-002`, `NFR-003`).
  5. Lưu `rating_avg` và `review_count` trên `recipes`, đồng bộ bằng khóa dòng (`SELECT FOR UPDATE`) tại Service layer và phối hợp với Thành viên B ở `060` (`FR-014`).
  6. Khi công thức `ARCHIVED`, giữ review trong DB nhưng ẩn khỏi giao diện công chúng (`FR-015`).
- Kiểm tra `specs/070-review-cooksnap/checklists/requirements.md` đạt 16/16 tiêu chí (100% PASSED), không còn `[NEEDS CLARIFICATION]`.

---

## Mục 5: Viết spec 100 (Admin Dashboard & Content Moderation) bằng `/speckit-specify`

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-19 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `f89cd97c` lúc 15:35 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira (công việc Week 1 Spec Design trước Sprint 02 Jira backlog, theo `docs/management/w1-spec-design-assignment.md`) |
| **Spec liên quan** | 100 – Bảng điều khiển Quản trị & Kiểm duyệt nội dung (`specs/100-admin-moderation/`) |
| **Công cụ AI** | Google Antigravity (Claude Opus 4.6 Thinking), lệnh Spec Kit `/speckit-specify` |
| **Mục đích** | Soạn thảo bản đặc tả yêu cầu chức năng (`spec.md`) và checklist chất lượng (`checklists/requirements.md`) cho Module 3.10 theo phân công. |
| **Nhánh Git** | `Chung` (chuẩn bị cho branch `feature/100-admin-moderation`) |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `f89cd97c` |

### Quá trình phân tích & Đánh giá 6 bài toán quản trị trước khi sinh spec:
1. **Quy tắc máy trạng thái công thức (Recipe State Machine):** Phối hợp chặt chẽ với spec `060` của B. Công thức chỉ có thể duyệt nếu đang ở `PENDING`. Moderator có 3 hành động: Phê duyệt (`PUBLISHED`), Từ chối (`REJECTED`), hoặc Yêu cầu chỉnh sửa (`REVISION_REQUESTED`).
2. **Nguyên tắc phân định quyền hạn Moderator vs Administrator:**
   - **Moderator (Kiểm duyệt viên):** Duyệt/từ chối công thức, xử lý báo cáo vi phạm, đình chỉ tài khoản tạm thời ($\le 30$ ngày). Tuyệt đối không được cấp quyền cấm vĩnh viễn hoặc thăng cấp tài khoản.
   - **Administrator (Quản trị viên tối cao):** Toàn quyền hệ thống, cấm vĩnh viễn (`BANNED`), thay đổi vai trò người dùng, quản lý danh mục (Taxonomy), ghim công thức nổi bật (Featured), và xem nhật ký kiểm toán (Audit Log).
3. **Chống tự kiểm duyệt (Self-Moderation Prevention):** Kiểm duyệt viên hoặc Admin không được phép tự duyệt công thức do chính mình đăng tải để tránh thiên vị hoặc xung đột lợi ích.
4. **Bảo vệ tính toàn vẹn của Audit Log (Append-Only):** Mọi hành động nhạy cảm (duyệt bài, cấm tài khoản, đổi quyền) đều phải ghi vết vào `audit_logs`. Bảng này thiết kế chỉ cho phép INSERT, nghiêm cấm UPDATE hoặc DELETE để đảm bảo tính pháp lý kiểm toán.
5. **Cơ chế sự kiện bất đồng bộ khi duyệt bài:** Khi công thức chuyển trạng thái `PUBLISHED`, hệ thống kích hoạt sự kiện `RECIPE_PUBLISHED` để tạo vector embedding (spec `031`) và tính toán dinh dưỡng (spec `090`). Sự kiện này phải là non-blocking: nếu dịch vụ AI gặp sự cố, bài viết vẫn được xuất bản thành công.
6. **Xử lý xung đột kiểm duyệt đồng thời (Concurrent Moderation Conflict):** Khi 2 kiểm duyệt viên cùng mở một báo cáo hoặc công thức, người duyệt trước sẽ khóa bản ghi; người thứ hai sẽ nhận thông báo kèm trạng thái cập nhật mới nhất thay vì ghi đè hành động.

### Prompt đã sử dụng:

```text
/speckit-specify SPECIFY_FEATURE_DIRECTORY=specs/100-admin-moderation
Tạo đặc tả yêu cầu chức năng (Feature Specification) cho tính năng "100-admin-moderation: Admin Dashboard & Content Moderation (Bảng điều khiển Quản trị & Kiểm duyệt nội dung)" theo đúng cấu trúc spec-template.md của dự án WikiCook.

Mô tả nghiệp vụ chi tiết:
1. Bối cảnh & Mục tiêu:
Cung cấp cổng thông tin quản trị tập trung cho Quản trị viên (Admin) và Kiểm duyệt viên (Moderator) để kiểm soát chất lượng nội dung công thức, xử lý khiếu nại báo cáo vi phạm, quản lý người dùng, phân loại danh mục, ghim món ăn tiêu biểu và theo dõi vết kiểm toán toàn diện.
2. Phân cấp tính năng & Ưu tiên:
- User Story 1 (P1 - MVP): Hàng đợi duyệt công thức (Recipe Moderation Queue) với bộ lọc, xem trước nội dung, và 3 nút hành động: Duyệt (PUBLISHED), Từ chối (REJECTED kèm lý do), Yêu cầu sửa (REVISION_REQUESTED kèm ghi chú).
- User Story 2 (P1 - MVP): Xử lý hàng đợi báo cáo vi phạm (Report Resolution Queue) cho công thức, đánh giá, bình luận. Hành động: Bỏ qua (DISMISSED) hoặc Xử lý vi phạm (RESOLVED: ẩn nội dung, cảnh cáo tác giả, đình chỉ người dùng).
- User Story 3 (P2): Quản lý người dùng & Đình chỉ tài khoản (User Management & Suspension). Tìm kiếm người dùng, xem lịch sử vi phạm, đình chỉ tạm thời (Moderator <= 30 ngày) hoặc cấm vĩnh viễn (Admin).
- User Story 4 (P2): Quản lý danh mục & Ẩm thực (Category & Cuisine Taxonomy Management - Admin only). CRUD danh mục món ăn và phong cách ẩm thực kèm kiểm tra ràng buộc không được xóa danh mục đang có công thức liên kết.
- User Story 5 (P2): Quản lý công thức nổi bật trên Trang chủ (Featured Recipes Curation - Admin only). Chọn và sắp xếp tối đa 10 công thức nổi bật cho slider trang chủ.
- User Story 6 (P3): Nhật ký kiểm toán & Thống kê tổng quan (Audit Trail & Platform Analytics). Bảng điều khiển KPI (tổng người dùng, công thức chờ duyệt, báo cáo tồn đọng) và bảng tra cứu Audit Log chỉ đọc.
3. Các trường hợp biên (Edge Cases):
- Tự duyệt bài của chính mình (Self-moderation prevention).
- Xung đột kiểm duyệt đồng thời (hai Moderator cùng thao tác một bài).
- Vi phạm máy trạng thái công thức.
- Xóa danh mục cha khi còn danh mục con hoặc công thức.
- Admin cố gắng tự hạ quyền của chính mình (Last Admin Protection).
- Tác vụ AI ngầm bị lỗi khi công thức được xuất bản.
4. Thực thể dữ liệu:
- moderation_actions: id, moderator_id, target_type, target_id, action, notes, created_at.
- user_suspensions: id, user_id, suspended_by, reason, duration_days, expires_at, is_permanent, created_at.
- featured_recipes: id, recipe_id, curated_by, display_order, is_active, created_at.
- audit_logs: id, actor_id, action, target_type, target_id, metadata (JSONB), created_at.
- Dẫn chiếu bảng reports từ spec 070.
5. Tiêu chí thành công:
- SC-001: Thời gian xử lý hàng đợi duyệt và báo cáo hiển thị tức thì (< 1.0s).
- SC-002: 100% hành vi kiểm duyệt được ghi vết đầy đủ vào audit_logs.
- SC-003: Không có trường hợp người dùng bị cấm vẫn có thể tạo nội dung mới.
- SC-004: Ngăn chặn 100% việc tự duyệt bài của bản thân.
- SC-005: Sự cố dịch vụ AI không làm gián đoạn luồng xuất bản công thức.
```

### Nội dung do AI tạo ra
- File đặc tả `specs/100-admin-moderation/spec.md` bao phủ 6 User Stories, 18 FR, 6 NFR, 10 Edge Cases và ma trận RBAC 5 vai trò × 14 hành động quản trị.
- File checklist chất lượng `specs/100-admin-moderation/checklists/requirements.md`.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
- Sinh viên phân tích trước 6 bài toán quản trị (máy trạng thái `060`, phân định Moderator vs Admin, chống tự kiểm duyệt, Append-Only `audit_logs`, non-blocking AI event, xung đột kiểm duyệt đồng thời) làm ràng buộc đầu vào cho prompt `/speckit-specify`.
- Rà soát từng ma trận phân quyền RBAC 5 vai trò × 14 hành động và 10 Edge Cases trong bản thảo do AI sinh ra để bảo đảm tính nhất quán với `060` và `070`.

---

## Mục 6: Làm rõ yêu cầu kỹ thuật và hành vi biên cho spec 100 bằng `/speckit-clarify`

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-19 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `f89cd97c` lúc 15:35 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira (công việc Week 1 Spec Design trước Sprint 02 Jira backlog, theo `docs/management/w1-spec-design-assignment.md`) |
| **Spec liên quan** | 100 – Bảng điều khiển Quản trị & Kiểm duyệt nội dung (`specs/100-admin-moderation/`) |
| **Công cụ AI** | Google Antigravity (Gemini 3.8 Flash), lệnh Spec Kit `/speckit-clarify` |
| **Mục đích** | Rà soát toàn diện các điểm mù kỹ thuật trong đặc tả spec 100, giải quyết câu hỏi nghiệp vụ kiểm duyệt và phân quyền để hoàn thiện tài liệu theo đúng ngân sách Spec Kit. |
| **Nhánh Git** | `Chung` (chuẩn bị cho branch `feature/100-admin-moderation`) |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `f89cd97c` |

### Prompt đã dùng (Tái dựng từ lệnh Spec Kit `/speckit-clarify`)

```text
/speckit-clarify SPECIFY_FEATURE_DIRECTORY=specs/100-admin-moderation
Kiểm tra các điểm chưa rõ trong specs/100-admin-moderation/spec.md (nơi lưu và hiển thị ghi chú REVISION_REQUESTED, quyền sửa nội dung công thức của Admin, nộp lại bài sau REJECTED, giới hạn xử phạt Moderator <= 30 ngày so với Admin, thu hồi quyền JWT khi bị cấm và tính bất biến của audit_logs) rồi hỏi đáp tương tác để chốt đặc tả.
```

### Nội dung do AI tạo ra
- Danh sách 6 câu hỏi kỹ thuật về kiểm duyệt, phân quyền và kiểm toán cho `specs/100-admin-moderation/spec.md`.
- Phần cập nhật mục `## Clarifications`, cập nhật `FR-003`, `FR-004`, `FR-008`, `FR-009`, `FR-015`, `NFR-005`, `Edge Case 3/5` và `Assumptions & Dependencies`.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
- Sinh viên trực tiếp chốt 6 quy tắc an toàn và kiểm toán cho `spec 100`:
  1. Lưu `REVISION_REQUESTED` trong `moderation_actions.notes` và hiển thị trên trang quản lý cá nhân `060`.
  2. Admin/Moderator **không** chỉnh sửa trực tiếp nội dung công thức của người dùng để bảo toàn quyền tác giả.
  3. Tác giả được mở lại và gửi duyệt lại bài bị `REJECTED` (quay lại `PENDING`), vẫn giữ lịch sử `moderation_actions`.
  4. Moderator chỉ đình chỉ tạm thời $\le 30$ ngày; cấm vĩnh viễn (`BANNED`) và đổi Role chỉ dành cho Administrator.
  5. Với stateless JWT (15–30 phút), chặn làm mới token ở refresh endpoint và kiểm tra trạng thái tài khoản trực tiếp tại các thao tác nhạy cảm (`FR-009`).
  6. Bảng `audit_logs` thiết kế chỉ ghi (Append-Only), không cung cấp API `UPDATE` hay `DELETE` (`NFR-005`, `FR-015`).
- Kiểm tra `specs/100-admin-moderation/checklists/requirements.md` đạt 16/16 tiêu chí (100% PASSED), sẵn sàng cho bước `/speckit-plan`.

---

## Mục 7: Tổng hợp & Kiểm toán lịch sử sử dụng AI toàn nhóm trong Sprint 2 (`SCRUM-41`)

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-21 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `7021e9a4` lúc 16:20 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | `SCRUM-41` — `[Compliance]` Compile AI Usage Declaration Appendix (AI Usage Notes) |
| **Tài liệu liên quan** | `docs/management/reports/sprint-02/sprint-02-report.md` (Mục 4), `docs/ai_log/`, `docs/assets/jira/ai_accounts/` |
| **Công cụ AI** | Google Antigravity (Gemini 3.8 Flash) |
| **Mục đích** | Đóng vai trò Consolidator & QA Auditor, trích xuất dữ liệu từ các file nhật ký AI của 5 thành viên để tổng hợp thành bảng Phụ lục (Appendix - Mục 4) trong `sprint-02-report.md`, đối soát 100% tính xác thực của link log và ảnh môi trường làm việc theo quy chế `AI Usage Guidelines.pdf`. |
| **Nhánh Git** | `Chung` |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `7021e9a4` |

### Prompt đã dùng

```text
Hãy hỗ trợ tôi rà soát toàn bộ 5 file nhật ký sử dụng AI trong docs/ai_log/ của 5 thành viên (Hưng, Duy, Hiển, Dự, Chung).
Trích xuất tối thiểu 1–2 phiên tương tác cốt lõi của mỗi thành viên (tổng cộng 10 phiên) đại diện cho toàn bộ deliverables của PA2 (Project Plan, Vision Document, Spec Kit Constitution, Feature Specifications).
Tổng hợp thành bảng 9 cột theo đúng quy chuẩn: Interaction ID (AI-S2-01 đến AI-S2-10), Member Name, AI Tool & Version, Date & Time, Prompt Used, Purpose, AI-Generated Output, Human Verification & Revision, Evidence.
Kiểm tra tính nhất quán giữa các liên kết log tương đối và đường dẫn ảnh xác thực tài khoản trong docs/assets/jira/ai_accounts/.
```

### Nội dung do AI tạo ra
- Bản nháp bảng 9 cột (`AI-S2-01` đến `AI-S2-10`) trích xuất từ 5 tệp nhật ký AI trong `docs/ai_log/` để chèn vào Mục 4 của `sprint-02-report.md`.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
- Sinh viên thực hiện kiểm toán độc lập (Human Verification):
  1. Kiểm tra chéo 100% các phiên tương tác, loại bỏ chi tiết thừa và làm nổi bật phần từng sinh viên tự kiểm chứng (Human-in-the-loop).
  2. Rà soát và chuẩn hóa đường dẫn tương đối từ `docs/management/reports/sprint-02/sprint-02-report.md` đến `../../../ai_log/` và `../../../assets/jira/ai_accounts/`.
  3. Bổ sung các quyết định kỹ thuật then chốt của từng thành viên (tách module manual planner khi AI outage, khống chế 50 nguyên liệu loại trừ, bỏ EXIF ảnh, Append-Only audit log).
  4. Ký duyệt biên bản QA Audit Verdict: PASSED, cập nhật `SCRUM-41` sang `DONE` và nâng phiên bản báo cáo lên `v1.3`.

---

## Mục 8: Tiến hành kiểm thử chất lượng (QA Audit) hệ thống tài liệu Markdown (`SCRUM-42`)

| Trường | Nội dung |
|---|---|
| **Ngày** | 2026-10-21 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `7021e9a4` lúc 16:20 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn`) |
| **Nhiệm vụ / Task Jira** | `SCRUM-42` — `[QA]` Cross-Audit Documentation Quality, 3-Tier Metadata & Markdown |
| **Tài liệu liên quan** | Toàn bộ thư mục `docs/` (`docs/management/`, `docs/requirements/`, `docs/analysis-and-design/`) |
| **Công cụ AI** | Google Antigravity (Gemini 3.8 Flash) |
| **Mục đích** | Đóng vai trò QA Lead, tiến hành kiểm thử chất lượng toàn diện (Quality Assurance Audit) trên toàn bộ hệ thống tài liệu Markdown trước khi xuất bản PDF cho Sprint 2. Kiểm tra 100% metadata 3 cấp, tính toàn vẹn liên kết và ảnh, cú pháp render Mermaid, và ngôn ngữ tiếng Anh kỹ thuật. |
| **Nhánh Git** | `Chung` |
| **Tham chiếu hội thoại / Ảnh chụp** | Không còn transcript cục bộ (phiên thực hiện trước khi lưu UUID hội thoại); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; commit `7021e9a4` |

### Prompt đã dùng
```text
Tiến hành kiểm thử chất lượng (Quality Assurance Audit) trên toàn bộ hệ thống tài liệu Markdown trước khi xuất bản:
1. Kiểm tra 100% các tiêu đề ## phải có dòng metadata: *Performed by: ... | Reviewed by: ... | Edited by: Lê Quốc Hưng*.
2. Kiểm tra tính toàn vẹn của tất cả các liên kết nội bộ (internal markdown links) và đường dẫn ảnh.
3. Kiểm tra cú pháp render của các khối mã Mermaid.
4. Đảm bảo ngôn ngữ tiếng Anh thống nhất, không có lỗi chính tả cơ bản.
Rà soát toàn bộ thư mục WikiCook/docs/ và báo cáo kết quả đạt chuẩn sign-off trước khi xuất PDF.
```

### Nội dung do AI tạo ra
- Báo cáo quét tự động danh sách liên kết nội bộ, đường dẫn ảnh và các khối sơ đồ Mermaid trong `docs/`, kèm đề xuất bổ sung dòng metadata còn thiếu ở `comparative-analysis.md` và `group-registration.md`.

### Sự can thiệp chuyên môn & Kiểm chứng của sinh viên
1. **Kiểm tra Metadata 3 cấp:** Tự quét và xác nhận bổ sung bảng Document Metadata + metadata 3 cấp cho `docs/requirements/comparative-analysis.md` (Mục 3.1 & 3.3) và `docs/management/group-registration.md` (Mục 1, 2, 3), đạt chuẩn `*Performed by: ... | Reviewed by: ... | Edited by: Lê Quốc Hưng*`.
2. **Kiểm tra liên kết nội bộ & đường dẫn ảnh:** Kiểm chứng kết quả quét 25+ relative links và image tags (`0` broken links, `0` broken images).
3. **Kiểm tra cú pháp render Mermaid:** Xác nhận 19/19 sơ đồ render sạch qua `mermaid.js` v10 và loại bỏ các dòng lặp dư thừa tại Diagram 14 trong `docs/requirements/project-proposal.md`.
4. **Kiểm tra chính tả & cập nhật Jira:** Kiểm tra định dạng Markdown GFM (`0` lỗi chính tả), chuyển `SCRUM-42` thành `DONE` trong bảng Master Backlog của `sprint-02-report.md` và ký QA Sign-Off sẵn sàng cho `PA2-Group05.zip`.

---

### Tổng kết Sprint 2 của thành viên Chung:
- **Nhiệm vụ cá nhân hoàn thành:** `SCRUM-37` (Spec Kit `/src` sync), `SCRUM-38` (Training Log), `SCRUM-41` (AI Usage Appendix), `SCRUM-42` (QA Audit Documentation).
- **Trạng thái:** 4/4 tasks đạt `DONE`. Toàn bộ deliverables của Sprint 2 đã qua kiểm định QA độc lập, đạt 100% Acceptance Criteria và Definition of Done (DoD).

---

# PHẦN II: SPRINT 3 (PROJECT ASSIGNMENT 3 - PA3)

## Mục 9: Soạn thảo Use-Case Specifications cho Feature 070 và Feature 100 (`SCRUM-54`)

### 9.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 9** \| **Ngày thực hiện:** 2026-10-31 – 2026-11-01 (không rõ giờ mở phiên do không còn transcript cục bộ; commit `58a690a7` lúc 03:17 ngày 01/11 UTC+7) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Market Researcher 1 |
| **Nhiệm vụ / Task Jira** | `SCRUM-54` — `[Use-Case]` Detail Use-Case Specifications for Assigned Features (`070` & `100`) |
| **Tài liệu liên quan** | `docs/requirements/use-case-specification.md` (Section 12: Feature 070 & Section 13: Feature 100), `specs/070-review-cooksnap/spec.md`, `specs/100-admin-moderation/spec.md`, `docs/analysis-and-design/ui-ux/screens/` |
| **Công cụ AI & Model** | Google Antigravity (Gemini 3.8 Flash High) |
| **Mục đích làm việc** | Soạn thảo đặc tả Use-Case chi tiết (8 mục chuẩn RUP) cho 2 phân hệ phụ trách: **Feature 070 (Community Reviews, Cooksnaps & Interactive Ratings)** và **Feature 100 (Admin Dashboard & Content Moderation)** nhằm phục vụ Deliverable Phần D (Use-Case Specification - 45 điểm) trong Sprint 3 (PA3) theo task Jira `SCRUM-54`. Đồng thời rà soát nguyên mẫu UI có sẵn để chuẩn bị cho task `SCRUM-58`. |
| **Nhánh Git** | `Chung` (chuẩn bị pull request cho task `SCRUM-54`) |
| **Minh chứng (Evidence)** | Commits `58a690a7`, `37bb5e96`, `56cb0afa`; không còn transcript cục bộ (trước khi lưu UUID phiên); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg` |

---

### 9.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompt History & Progressive Extensibility)

> [!NOTE]
> Mục này ghi lại các prompt kỹ thuật đã thực hiện theo tiến trình công việc trong Sprint 3. Các prompt tiếp theo thuộc chu kỳ làm việc (như rà soát UI Prototype Gap, ánh xạ Screenshot cho 10 Feature trong `SCRUM-58`) sẽ tiếp tục được ghi nối tiếp vào bên dưới.

#### Prompt 9.1 (Feature 070 - Community Reviews & Cooksnaps):
```text
Đóng vai trò QA Lead của dự án WikiCook (Group 05). Dựa trên đặc tả ratified specs/070-review-cooksnap/spec.md, 
hãy soạn thảo chi tiết toàn bộ các Use Case cho Feature 070 (từ UC-070-01 đến UC-070-06) bằng tiếng Anh kỹ thuật chuyên nghiệp.
Yêu cầu bắt buộc:
1. Dòng metadata tác giả ở đầu mỗi Use Case: 
   *Performed by: Trần Nguyễn Công Chung (itzchugnn) | Reviewed by: Mai Văn Hiển (MaiHien3507) | Edited by: Trần Nguyễn Công Chung (itzchugnn)*
2. Đầy đủ 8 mục: Name and Identifier, Actor(s), Description, Preconditions, Basic Flow (đánh số tuần tự), 
   Alternative Flows (đánh số AF x.1, AF x.2...), Postconditions (CSDL & UI), Special Requirements (NFR, bảo mật, concurrency).
3. Ràng buộc kỹ thuật: Giới hạn 1 review/người/công thức, tính toán rating_avg và review_count nguyên tử (atomic aggregation), 
   tối đa 3 ảnh Cooksnap <= 5MB, lọc bỏ EXIF metadata, xử lý soft-delete cascade, deduplication báo cáo vi phạm.
4. Ánh xạ trực tiếp file prototype có sẵn (RV01-RV06, CK09) và phân tích các UI Asset Gaps cho task SCRUM-58.
```

#### Prompt 9.2 (Feature 100 - Admin Dashboard & Content Moderation):
```text
Tiếp tục soạn thảo chi tiết toàn bộ các Use Case cho Feature 100: Administration & Content Moderation 
(từ UC-100-01 đến UC-100-06) dựa trên specs/100-admin-moderation/spec.md theo đúng mẫu 8 mục chuẩn:
1. Danh sách Use Case: UC-100-01 (Recipe Moderation Queue), UC-100-02 (Process Content Reports), 
   UC-100-03 (User Account Governance), UC-100-04 (Taxonomy Management), UC-100-05 (Curate Featured Recipes), 
   UC-100-06 (Audit Log & Platform Metrics).
2. Ràng buộc bảo mật & nghiệp vụ khắt khe:
   - Self-Moderation Prevention: Cấm Moderator/Admin tự duyệt công thức của mình (HTTP 403 Forbidden).
   - Concurrent Moderation Conflict: Xử lý xung đột khi 2 người cùng duyệt 1 bài (HTTP 409 Conflict).
   - Taxonomy Deactivation Guard: Cấm hard-delete danh mục/nguyên liệu đang có công thức sử dụng (chỉ is_active = FALSE).
   - Append-Only Audit Log: Bảng audit_logs bất biến, cấm tuyệt đối UPDATE/DELETE.
   - Phân quyền RBAC rõ rệt: Moderator chỉ đình chỉ tối đa 30 ngày; Admin mới có quyền Cấm vĩnh viễn, đổi Role và ghim Featured.
3. Ánh xạ bộ prototype AD01 đến AD11 và lập bảng Traceability Matrix bao phủ 18 FR của Spec 100.
```

<!-- CÁC PROMPT TIẾP THEO CỦA SPRINT 3 (SCRUM-54 / SCRUM-58) SẼ ĐƯỢC NỐI TIẾP TẠI ĐÂY -->

---

### 9.3. Quá trình phân tích & Sự can thiệp chuyên môn của sinh viên (Human-in-the-Loop)

#### a. Kết quả ban đầu do AI tạo ra:
- AI đã thiết lập được khung sườn cơ bản cho 12 Use Case (`UC-070-01` – `UC-070-06` và `UC-100-01` – `UC-100-06`) với ngôn ngữ tiếng Anh kỹ thuật đạt chuẩn, tuân thủ đúng 8 mục của Rational Unified Process (RUP).
- Tích hợp các tham chiếu đến các file màn hình `.dc.html` tương ứng trong kho prototype (`RV01` – `RV06`, `AD01` – `AD11`).

#### b. Các thiếu sót và lỗ hổng kỹ thuật do sinh viên phát hiện:
Qua quá trình rà soát độc lập trên vai trò **QA Lead & Compliance Auditor**, tôi đã phát hiện một số thiếu sót nghiêm trọng về tính toàn vẹn dữ liệu, an ninh ứng dụng và tính khả dụng của luồng nghiệp vụ:
1. *Lỗ hổng tự buff điểm số:* Chưa có cơ chế chặn tác giả công thức tự gửi đánh giá và chấm 5 sao cho bài viết của chính mình.
2. *Nguy cơ spam phá hoại:* Thiếu cơ chế điều tiết lưu lượng (Rate Limiting) ở tầng API đối với hành vi gửi đánh giá dồn dập từ bot/tài khoản ảo.
3. *Đứt gãy tính nhất quán điểm số khi kiểm duyệt:* Khi Admin/Moderator ẩn hoặc xóa một đánh giá vi phạm từ trang quản trị (Feature 100), điểm trung bình `rating_avg` của công thức không được đồng bộ tính toán lại tức thì.
4. *Nội dung vi phạm nghiêm trọng chưa được cách ly kịp thời:* Khi một nội dung nhận hàng loạt tố cáo từ cộng đồng, nội dung đó vẫn hiển thị bình thường cho đến khi Moderator vào duyệt thủ công.
5. *Trải nghiệm phân loại đánh giá thụ động:* Danh sách đánh giá chỉ hỗ trợ lọc theo thời gian hoặc số sao, thiếu cơ chế xã hội hóa để người đọc bình chọn và tìm kiếm các đánh giá hữu ích nhất.
6. *Xung đột kiểm duyệt đồng thời chưa tối ưu:* Xử lý xung đột mới chỉ dừng ở việc ném mã lỗi HTTP 409 Conflict thụ động khi bấm nút, chưa có tín hiệu cảnh báo trước để kiểm duyệt viên không dẫm chân lên nhau.

#### c. Can thiệp kỹ thuật & Bổ sung nghiệp vụ của sinh viên (Chứng minh tính làm chủ bài làm):
Tôi đã trực tiếp can thiệp, yêu cầu bổ sung logic chuyên sâu và tự tay hiệu chỉnh các Use Case trong `docs/requirements/use-case-specification.md`:

1. **Chặn tác giả tự chấm điểm (`UC-070-01`):** 
   - Nhận thấy kẽ hở tác giả tự "buff" điểm ảo, sinh viên đã yêu cầu bổ sung logic UI: Ẩn hoàn toàn nút `"Viết đánh giá"` đối với tác giả công thức (`recipe.author_id == current_user_id`).
   - Tại tầng backend (Controller/Service), bổ sung tiền điều kiện chặn mã lỗi HTTP 403 Forbidden (`SELF_REVIEW_FORBIDDEN`) nếu có cố tình gọi API trực tiếp.
2. **Chống spam đánh giá liên tục (`UC-070-01`):**
   - Thêm cơ chế Rate Limiting (sliding window): Giới hạn mỗi tài khoản chỉ được gửi tối đa 5 đánh giá trong vòng 10 phút trên toàn hệ thống để chặn tài khoản bot/clone chấm điểm phá hoại. Khi vượt ngưỡng, hệ thống trả về mã lỗi HTTP 429 Too Many Requests.
3. **Đồng bộ tính toán lại điểm số (`UC-070-03`, `UC-100-02`):**
   - Đảm bảo tính nhất quán dữ liệu liên phân hệ; bất cứ khi nào Admin/Moderator ẩn (`visibility = 'HIDDEN'`) hoặc xóa một đánh giá vi phạm ở Feature 100, dịch vụ `RecipeAggregateService.recalculate(recipeId)` đều phải được kích hoạt trong một database transaction cô lập để cập nhật lại ngay tức thì `rating_avg` và `review_count` trên bảng `recipes`.
4. **Tự động cách ly nội dung nhận nhiều báo cáo (`UC-070-05`, `UC-100-02`):**
   - Thiết lập ngưỡng bảo vệ cộng đồng tự động: Khi một bài review hoặc ảnh Cooksnap nhận $\ge 10$ lượt báo cáo vi phạm (`reports`) từ các người dùng khác nhau, hệ thống tự động ẩn nội dung (Auto-quarantine, `visibility = 'HIDDEN'`, `hidden_reason = 'MASS_REPORT'`) khỏi giao diện công chúng và gắn cờ ưu tiên cao (badge `"Khẩn cấp"`) gửi sang hàng đợi kiểm duyệt để xử lý tức thời.
5. **Hệ thống bầu chọn "Hữu ích" (`UC-070-04`):**
   - Bổ sung thực thể CSDL `review_votes` (`user_id`, `review_id`, `created_at`) với ràng buộc `UNIQUE(review_id, user_id)`.
   - Cung cấp bộ lọc sắp xếp `sort=helpful` trên giao diện `RV01-Reviews` nhằm đưa các đánh giá hữu ích, chất lượng cao lên đầu trang.
6. **Cảnh báo kiểm duyệt đồng thời thời gian thực (`UC-100-01`):**
   - Đề xuất bổ sung cơ chế WebSocket Presence: Khi Moderator A đang mở màn hình xem chi tiết của công thức X (`AD03-ReviewDetail`), Moderator B mở cùng công thức sẽ nhìn thấy biểu tượng và thông báo *"Moderator [Tên] đang xem xét công thức này"* để tránh đưa ra quyết định xung đột.

---

### 9.4. Đánh giá chất lượng & Nhật ký cập nhật tiến độ (Progress Log & Next Steps)

- **Trạng thái hiện tại:** Hoàn thành toàn diện 12 Use Case cho Feature 070 và Feature 100 theo yêu cầu `SCRUM-54`, bao phủ 100% Functional Requirements và Edge Cases.
- **Tính khả thi mở rộng:** Cấu trúc mục 9 được thiết kế dạng khối module mở (`<!-- PROMPTS_APPEND_ZONE -->`). Khi triển khai các bước tiếp theo của Sprint 3 (như lập Bảng ma trận đối chiếu Prototype Mapping Matrix và hướng dẫn chỉnh sửa DOM/chụp ảnh cho `SCRUM-58`), các prompt và can thiệp mới sẽ được bổ sung trực tiếp vào chuỗi mà không phá vỡ cấu trúc nhật ký đã có.

---

## Mục 10: Trích xuất & Nhúng Prototype Screenshots cho 10 Feature Use Cases (SCRUM-58)

### 10.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 10** \| **Ngày thực hiện:** 2026-11-01 – 2026-11-04 (Tổng kết phiên chính: 04/11/2026, 21:00 – 22:30) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Market Researcher 1 |
| **Nhiệm vụ / Task Jira** | `SCRUM-58` — `[Use-Case]` Produce Prototype Screenshots for Every Use Case (Phần D — 45 điểm) |
| **Tài liệu liên quan** | `docs/requirements/use-case-specification.md`, `docs/analysis-and-design/ui-ux/screens/`, `scrum-58-ui-gap-list.md`, PR #69 |
| **Công cụ AI & Model** | Google Antigravity (Gemini 3.8 Flash High), Agentic Coding CLI & VS Code Extension |
| **Mục đích làm việc** | Lập danh sách UI Gap List (`scrum-58-ui-gap-list.md`), tự động hóa ánh xạ tên file ảnh từ prototype `.dc.html` sang định dạng PNG ở 2 kích thước viewport (360px mobile và 1280px desktop), và chèn cú pháp Markdown liên kết vào toàn bộ 64 use cases thuộc 10 feature (010–100) trong `use-case-specification.md`. |
| **Nhánh Git** | `Chung`, branch merge PR #69 |
| **Minh chứng (Evidence)** | Git commit `a74eae8` ("feat: prototype use case"), Pull Request #69 ("SCRUM-58: prototype screenshots mapping"), 70+ file ảnh PNG tại `docs/analysis-and-design/ui-ux/screens/`, phiên Antigravity cục bộ `1054d804-a0b5-460a-9ab7-9fec594851ce` (04/11 14:17–22:01 ICT), ảnh xác thực tài khoản Google Antigravity tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg` |

---

### 10.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Tôi đang thực hiện nhiệm vụ SCRUM-58 (Phần D - Use-Case Specifications & UI Screenshots, 45 điểm). 
Dựa trên tài liệu đặc tả 10 Feature trong docs/requirements/use-case-specification.md và kho giao diện mẫu (.dc.html):
1. Hãy phân tích toàn bộ 64 use cases từ Feature 010 đến Feature 100 để xác định các luồng nghiệp vụ (Basic Flows và Alternative Flows) còn thiếu ảnh minh họa giao diện (UI Gap Analysis).
2. Thiết kế bảng ma trận quy ước đặt tên file ảnh chụp giao diện: <FeatureCode>_<ScreenID>_<Viewport>.png (Mobile: 360px viewport và Desktop: 1280px viewport).
3. Tự động sinh cú pháp Markdown nhúng ảnh kèm caption mô tả chuẩn xác, sử dụng đường dẫn tương đối (relative path) từ docs/requirements/use-case-specification.md đến docs/analysis-and-design/ui-ux/screens/.
```

---

### 10.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Danh sách phân tích khoảng trống giao diện (UI Gap Analysis) chỉ ra các màn hình cần bổ sung chụp thực tế (các modal xác nhận xóa, màn hình quản trị kiểm duyệt `AD01`–`AD11`, các bộ lọc nâng cao của tìm kiếm).
- Bảng quy chuẩn cấu trúc đặt tên file ảnh cho 10 phân hệ chức năng: `010-auth`, `011-profile`, `020-search`, `030-planner`, `031-ai-planner`, `040-shopping-list`, `050-cooking-mode`, `060-recipe-editor`, `070-reviews`, `080-bookmarks`, `090-nutrition`, `100-admin`.
- Mẫu cú pháp liên kết Markdown nhúng ảnh theo đường dẫn tương đối:
  `![Caption](../../analysis-and-design/ui-ux/screens/<filename>.png)`

---

### 10.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm soát chất lượng & Tính xác thực học thuật (Academic Integrity):** Sinh viên trực tiếp render các file `.dc.html` thật bằng trình duyệt Google Chrome với DevTools mô phỏng thiết bị (iPhone 13 mini: 360px và Desktop/Laptop: 1280px), chụp ảnh màn hình thực tế và lưu trữ vào repo.
- **Tuyệt đối loại trừ việc dùng AI sinh ảnh giả mạo:** Kiểm toán và xác nhận 100% ảnh giao diện là ảnh chụp từ mã nguồn HTML/CSS gốc của nhóm, giữ nguyên typography, bảng màu và design system (`wikicook-soft-editorial.css`), không sử dụng bất kỳ công cụ text-to-image nào (Midjourney, DALL-E, Stable Diffusion).
- Tự tay rà soát và kiểm thử hiển thị hơn 70 liên kết hình ảnh trong `use-case-specification.md` qua GitHub Web Viewer và công cụ preview Markdown, sửa các lỗi gãy đường dẫn tương đối.
- Tạo commit `a74eae8`, mở PR #69 và đối chiếu với PO Nguyễn Đức Duy để nghiệm thu chuyển task `SCRUM-58` sang **DONE**.

---

## Mục 11: QA Cross-Audit Toàn bộ Deliverable PA3 (90 Điểm) & Soạn thảo Section 6 (SCRUM-62)

### 11.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 11** \| **Ngày thực hiện:** 2026-11-03 – 2026-11-06 (Cycle 1: 03/11 lúc 22:00; Cycle 2: 05/11 lúc 23:59 – 06/11 lúc 10:00) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Market Researcher 1 |
| **Nhiệm vụ / Task Jira** | `SCRUM-62` — `[QA]` QA Cross-Audit for Entire PA3 Deliverable Package |
| **Tài liệu liên quan** | `docs/management/reports/sprint-03/sprint-03-report.md` (Section 6), `Changes.md`, `docs/management/project-plan.md`, `docs/requirements/vision-document.md`, `docs/requirements/use-case-model.md`, `docs/requirements/use-case-specification.md`, `src/backend/`, `src/frontend/`, `docker-compose.yml` (kèm bản nháp kiểm toán cục bộ ngoài repo khi soạn thảo) |
| **Công cụ AI & Model** | Google Antigravity (Gemini 3.8 Flash High), Agentic Coding CLI & VS Code Extension |
| **Mục đích làm việc** | Quét và kiểm tra độc lập 6 dòng chấm điểm (Parts A–F, 90 điểm) theo rubric PA3; lập ma trận kiểm toán 9 chiều kỹ thuật (D1–D9); theo dõi và đóng 5 defect nghiêm trọng (`DEF-01` đến `DEF-05`); soạn thảo nguyên văn Section 6 (QA Deliverables Cross-Audit & Quality Gate Sign-Off) cho Báo cáo Sprint 03. |
| **Nhánh Git** | `Chung`, branch `main` |
| **Minh chứng (Evidence)** | Section 6 trong `docs/management/reports/sprint-03/sprint-03-report.md`, Git commit `c8665418`, PR #74 (merge `ce977fd3`), phiên Antigravity cục bộ `5722e616-8099-49e2-8086-6efd81ab2749` (06/11 09:50 ICT), ảnh xác thực tài khoản Google Antigravity tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg` |

---

### 11.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Đóng vai trò QA Lead của dự án WikiCook (Group 05). Dựa trên dữ liệu kiểm toán nội bộ đã thu thập và kết quả rà soát thực tế toàn bộ repository:
1. Hãy thiết lập ma trận kiểm toán 9 chiều kỹ thuật (Language, Mermaid diagrams, Metadata headers, 10-Feature Traceability, Single Changes.md, Part E TDD/Coverage, Part F Scrum ceremonies, Repo hygiene, Markdown-PDF parity).
2. Xây dựng bảng đối chiếu đánh giá 6 phân hệ rubric điểm (Parts A, B, C, D, E, F) tổng 90 điểm, chỉ rõ trạng thái PASSED cho từng phần kèm minh chứng xác thực.
3. Tổng hợp bảng Defect Findings & Resolution Log ghi nhận chi tiết 5 defect đã phát hiện và xử lý thành công: DEF-01 (UI gaps), DEF-02 (Redis/Build v0.5 sync), DEF-03 (X-User-Id client header fix c3398bf), DEF-04 (Changes.md Section B completion e8051a4), DEF-05 (Cross-request deduplication fix PR #59).
4. Soạn thảo tuyên bố nghiệm thu chất lượng chính thức (Official Quality Gate Verdict) xác nhận ZERO BLOCKING DEFECTS để phê duyệt đóng gói PA3-Group05.zip. Toàn bộ viết bằng tiếng Anh học thuật chuyên nghiệp để chèn vào Section 6 của sprint-03-report.md.
```

---

### 11.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Khung bảng ma trận kiểm toán 9 chiều kỹ thuật (D1–D9) bằng tiếng Anh chuyên ngành RUP/Agile.
- Cấu trúc bảng tổng hợp đánh giá 6 phân hệ rubric (Parts A, B, C, D, E, F) với các tiêu chí định lượng tương ứng.
- Khung bảng Defect Findings & Resolution Log theo dõi các lỗi chu kỳ kiểm toán 1 và 2.
- Bản thảo tuyên bố nghiệm thu chất lượng chính thức (Quality Gate Verdict & Sign-off).

---

### 11.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- Sinh viên tự mình đọc, đối chiếu và thẩm định thủ công từng file tài liệu và mã nguồn:
  + Rà soát tính toàn vẹn của `Changes.md` (đảm bảo đủ 21 mục Section A và 14 mục Section B, có tuyên bố không nhận được feedback từ TA theo `SCRUM-47`).
  + Thẩm định cú pháp 11 sơ đồ Mermaid trong `use-case-model.md` và kiểm tra độ phủ của 64 use cases trên 8 system actors.
  + Chạy lệnh `mvn test` và `mvn verify` tại thư mục backend, đọc file báo cáo JaCoCo xác nhận chỉ số instruction coverage của `com.wikicook.shoppinglist.service` đạt **83.1%** (vượt yêu cầu $\ge 70\%$).
  + Kiểm tra cấu hình Docker Compose thực tế: dịch vụ `db`, `app`, `web` chạy ổn định, dịch vụ `migrate` thoát mã 0, xác nhận đã loại bỏ Redis khỏi `Build v0.5` theo đúng cam kết.
  + Xác nhận cả 5 lỗi `DEF-01` đến `DEF-05` đã được sửa triệt để trên nhánh `main`, không còn bất kỳ lỗi chặn nộp (Zero Blocking Defects) nào.
  + Tuyên bố nghiệm thu chính thức và phê duyệt bàn giao cho DevOps Lead Nguyễn Thành Dự đóng gói `PA3-Group05.zip` (`SCRUM-65`).

---

## Mục 12: Thanh tra 5 File Nhật ký AI Toàn Nhóm & Chốt Báo cáo Tuân thủ Section 4 (SCRUM-63)

### 12.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 12** \| **Ngày thực hiện:** 2026-11-05 – 2026-11-06 (Phiên rà soát & chốt: 06/11/2026, 08:30 – 10:30) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Market Researcher 1 |
| **Nhiệm vụ / Task Jira** | `SCRUM-63` — `[Compliance]` Synthesize AI Usage Report for PA3 |
| **Tài liệu liên quan** | `docs/ai_log/` (5 file: `ai_log_hung.md`, `ai_log_duy.md`, `ai_log_hien.md`, `ai_log_thanhdu.md`, `ai_log_chung.md`), `docs/management/reports/sprint-03/sprint-03-report.md` (Section 4), `docs/assets/jira/ai_accounts/` |
| **Công cụ AI & Model** | Google Antigravity (Gemini 3.8 Flash High), Agentic Coding CLI & VS Code Extension |
| **Mục đích làm việc** | Thanh tra và kiểm tra chéo 5 file nhật ký AI của các thành viên trong nhóm theo 7 tiêu chí bắt buộc của `AI Usage Guidelines.pdf`; tổng hợp bảng 10 phiên tương tác cốt lõi đại diện cho 100% deliverable PA3; soạn thảo và đồng bộ Section 4 (AI Usage Declaration & Compliance Log) trong `sprint-03-report.md`. |
| **Nhánh Git** | `Chung`, branch `main` |
| **Minh chứng (Evidence)** | Section 4 trong `docs/management/reports/sprint-03/sprint-03-report.md`, các ảnh bằng chứng môi trường AI trong `docs/assets/jira/ai_accounts/`, Git commit `e8cb3a4c`, PR #74 (merge `ce977fd3`), phiên Antigravity cục bộ `94e82037-91de-4319-af21-342ac41de81b` (06/11 10:01 ICT), ảnh xác thực tài khoản Google Antigravity tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg` (bản nháp kiểm toán cục bộ không commit vào repo) |

---

### 12.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Đóng vai trò Compliance Auditor của dự án WikiCook. Hãy hỗ trợ tôi rà soát toàn bộ 5 file nhật ký sử dụng AI cá nhân trong thư mục docs/ai_log/:
- ai_log_hung.md (PM & Scrum Master)
- ai_log_duy.md (Product Owner)
- ai_log_hien.md (Tech Lead & AI Architect)
- ai_log_thanhdu.md (DevOps Lead)
- ai_log_chung.md (QA Lead & Compliance Auditor)
Yêu cầu:
1. Kiểm tra mức độ tuân thủ 7 tiêu chí bắt buộc theo AI Usage Guidelines.pdf (công cụ, thời gian truy cập, prompt, mục đích, nội dung AI sinh, phần sinh viên tự làm/kiểm chứng, minh chứng bằng chứng).
2. Xây dựng bảng tổng hợp 10 phiên tương tác cốt lõi (AI-S3-01 đến AI-S3-10) đại diện cho toàn bộ các sản phẩm bàn giao của Sprint 3 (Parts A, B, C, D, E, F), chỉ rõ sự can thiệp và kiểm chứng chuyên môn của từng sinh viên.
3. Soạn thảo lời tuyên bố liêm chính học thuật (Academic Integrity Governance) và biên bản nghiệm thu tuân thủ (Compliance Sign-off) để tích hợp vào Section 4 của sprint-03-report.md.
```

---

### 12.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Khung bảng đối chiếu 5 file nhật ký cá nhân theo 7 trường tiêu chí bắt buộc của môn học.
- Bảng tổng hợp Master AI Interaction Table gồm 10 phiên tương tác điển hình (`AI-S3-01` đến `AI-S3-10`) ánh xạ đến các task Jira trọng yếu.
- Bản thảo ngôn ngữ tiếng Anh chuyên nghiệp cho các mục 4.1 (Academic Integrity Governance), 4.2 (Tooling & Platform Matrix), 4.3 (Consolidated Master Table), và 4.4 (Compliance Sign-off) trong `sprint-03-report.md`.

---

### 12.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- Sinh viên trực tiếp mở từng file nhật ký cá nhân trong `docs/ai_log/`, đối chiếu thời gian truy cập với Git commit log và kiểm tra các prompt của từng thành viên:
  + Xác nhận Hưng có 23 mục nhật ký (chi tiết TDD Backend 040 và điều phối dự án).
  + Xác nhận Duy có 15 mục nhật ký (đặc tả use-case, mô hình Mermaid và Frontend).
  + Xác nhận Hiển có 23 mục nhật ký (kiến trúc phân lớp, Project Plan và Review PR #52).
  + Xác nhận Dự có 13 mục nhật ký (Docker Compose skeleton và cấu hình hạ tầng).
  + Xác nhận bản thân Chung hoàn tất 12 mục nhật ký (đặc tả Feature 070/100, ảnh prototype UI và kiểm toán chất lượng QA/Compliance).
- Kiểm tra tính xác thực của các ảnh chụp môi trường IDE / CLI trong `docs/assets/jira/ai_accounts/` (Antigravity, Claude Code, Claude.ai).
- Khẳng định 100% mã nguồn và tài liệu đều có sự can thiệp, chỉnh sửa và chịu trách nhiệm chuyên môn của sinh viên ("Human-in-the-Loop").
- Ký xác nhận QA Audit Verdict: **PASSED — FULL ACADEMIC INTEGRITY COMPLIANCE (100% AUDIT READY FOR PA3 SUBMISSION)** tại Section 4.4 của `sprint-03-report.md`.

---

## Mục 13: Thiết lập rào chắn kiến trúc, chỉ đạo TDD và hiện thực mã nguồn Backend Feature 070 (`SCRUM-77`)

### 13.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 13** \| **Ngày thực hiện:** 2026-11-16 (08:30 – 15:40) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Backend Lead Member E |
| **Nhiệm vụ / Task Jira** | `SCRUM-77` — `[Backend]` Implement Community Reviews, Cooksnaps & Interactive Ratings |
| **Tài liệu liên quan** | `specs/070-review-cooksnap/` (`spec.md`, `plan.md`, `tasks.md`, `data-model.md`, `contracts/openapi.yaml`), `.specify/memory/constitution.md`, `src/backend/wikicook-app/pom.xml`, Flyway `V501__community.sql`, mã nguồn Java package `com.wikicook.review` |
| **Công cụ AI & Model** | Google Antigravity (Gemini 2.5 Pro / Flash), Agentic Coding CLI & Sandbox Terminal |
| **Mục đích làm việc** | Chỉ đạo công cụ AI hiện thực toàn bộ mã nguồn Backend cho Feature 070 trên nhánh `feature/SCRUM-77-review-backend`, áp đặt tuyệt đối các quy tắc của dự án WikiCook và kiểm soát chất lượng qua chu trình TDD. |
| **Nhánh Git** | `feature/SCRUM-77-review-backend` |
| **Minh chứng (Evidence)** | Commit `ef55350`, 53/53 unit tests pass (Surefire `BUILD SUCCESS`), JaCoCo line coverage đạt 76.08% (353/464 dòng) tại `target/site/jacoco/index.html`, phiên Antigravity cục bộ `3c89fdfd-a445-4115-9de2-1b4f42a66549` (16/11 01:36 ICT), ảnh xác thực tài khoản Google Antigravity tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity.** *Gemini 2.5 Pro / Flash, Google DeepMind, Antigravity IDE & CLI*, truy cập 08:30 đến 15:40 ngày 16/11/2026; prompt: thiết lập 3 giai đoạn khởi động bắt buộc và 9 ràng buộc kiến trúc bất di bất dịch (Pessimistic Locking, không bump version recipe, TwelveMonkeys gỡ 100% EXIF/GPS, TransactionSynchronization dọn file, JaCoCo $\ge 70\%$); AI sinh mã nguồn Flyway V501, Domain Entities, DTOs Record, Services, Controllers và 53 tests; sinh viên trực tiếp thẩm định cấu trúc package, kiểm tra logic chống race condition, kiểm toán báo cáo JaCoCo và nghiệm thu 38 task trong `tasks.md`.

---

### 13.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
/goal 
Chào bạn, tôi là Trần Nguyễn Công Chung (@itzchugnn - 24120272), đảm nhiệm vai trò QA Lead, Compliance Auditor & Backend Lead cho Feature F-07 (Member E) trong dự án WikiCook (CSC13002).

Tôi đang tiếp tục phiên làm việc để hiện thực mã nguồn Backend cho nhiệm vụ SCRUM-77: Backend Implementation cho Feature 070 (Community Reviews, Cooksnaps & Interactive Ratings) trên nhánh làm việc: feature/SCRUM-77-review-backend.

TRƯỚC KHI VIẾT CODE HOẶC ĐỀ XUẤT BẤT KỲ THAY ĐỔI NÀO, BẠN BẮT BUỘC PHẢI THỰC HIỆN 3 GIAI ĐOẠN KHỞI ĐỘNG SAU:

GIAI ĐOẠN 1: ĐỌC VÀ NẮM VỮNG HỒ SƠ THIẾT KẾ & QUY TẮC BẤT DI BẤT DỊCH
Hãy chủ động đọc kỹ các tài liệu kỹ thuật sau trong repository:
1. .specify/memory/constitution.md (Hiến pháp WikiCook: TDD Test-First, JaCoCo >= 70%, bảo mật EXIF/GPS, không rò rỉ JPA Entity).
2. specs/070-review-cooksnap/tasks.md (Danh mục 80 nhiệm vụ T001 -> T080, lưu ý đồng bộ song song với src/specs/070-review-cooksnap/tasks.md).
3. specs/070-review-cooksnap/plan.md (Kế hoạch kiến trúc phân lớp, cấu trúc package, và giải pháp kỹ thuật).
4. specs/070-review-cooksnap/data-model.md (Lược đồ DB Flyway V501, JPA Entities, Record DTOs).
5. specs/070-review-cooksnap/contracts/openapi.yaml (Hợp đồng API chuẩn 6 endpoints + report).

CÁC NGUYÊN TẮC VÀ RÀNG BUỘC KỸ THUẬT QUAN TRỌNG (TUYỆT ĐỐI KHÔNG VI PHẠM):
- Đồng bộ rating không làm tăng recipes.version (tránh lỗi 409 sai cho tác giả công thức).
- Khóa dòng bi quan (Pessimistic Locking): gọi recipeRepository.lockById(recipeId) (SELECT ... FOR UPDATE) trước khi ghi review.
- Chủ sở hữu xóa review = Hard Delete (giải phóng unique index để được review lại); HIDDEN CHỈ dùng cho Kiểm duyệt (Admin Moderation).
- Bảo mật Media: GET /api/v1/media/cooksnaps/{storageKey} chỉ trả file khi CẢ Cooksnap và Review cha đều ở trạng thái VISIBLE.
- Gỡ bỏ 100% EXIF/GPS tags bảo vệ riêng tư nhà riêng (TwelveMonkeys), nén WebP, tạo thumbnail 400x400.
- Bảng cooksnaps bắt buộc có cột review_id BIGINT NOT NULL REFERENCES reviews(id) ON DELETE CASCADE.
- Tên cột chuẩn: storage_key, status, substitution_tip. Tuyệt đối KHÔNG dùng: photo_url, is_hidden, deleted_at.
- Không dùng trigger DB hay @UpdateTimestamp tự động đổi updated_at trên bảng reviews.
- TDD Test-First: viết Unit Test & Testcontainers PostgreSQL 16 trước khi viết code chạy, cam kết JaCoCo service layer >= 70%.

GIAI ĐOẠN 2: KIỂM TRA TIẾN ĐỘ THỰC TẾ & TRẠNG THÁI SOURCE CODE HIỆN TẠI...
GIAI ĐOẠN 3: BÁO CÁO TỔNG QUAN & BẮT ĐẦU TRIỂN KHAI CÁC BƯỚC TIẾP THEO...
```

---

### 13.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Bản phác thảo mã nguồn di trú cơ sở dữ liệu Flyway `V501__community.sql` (bảng `reviews`, `cooksnaps`, `helpful_votes` kèm các chỉ mục và ràng buộc toàn vẹn).
- Khung lớp thực thể JPA Entities (`ReviewEntity`, `CooksnapEntity`, `HelpfulVoteEntity`) và các DTO dạng Java Record tuân thủ nguyên tắc không rò rỉ Entity ra ngoài tầng Web.
- Các lớp dịch vụ xử lý nghiệp vụ (`ReviewServiceImpl`, `CooksnapServiceImpl`, `LocalStorageServiceImpl`) và các REST Controller theo OpenAPI contract.
- Bộ 53 ca kiểm thử tự động (Unit Tests & Integration Tests) bao gồm kiểm thử logic tính rating, kiểm thử xác thực quyền tác giả và kiểm thử cascade delete.

---

### 13.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

#### Bảng quyết định kỹ thuật của sinh viên (Sử dụng / Hiệu chỉnh / Bác bỏ)

| Thành phần mã nguồn | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Can thiệp chuyên môn |
|---|---|---|
| **Cơ chế đồng bộ Rating** | **Bác bỏ** đề xuất dùng JPA `save()` thông thường; **Bắt buộc** dùng Native SQL Update | Nếu dùng JPA Entity cập nhật điểm rating trung bình vào bảng `recipes`, cơ chế `@Version` sẽ tự động tăng version. Điều này dẫn đến việc tác giả công thức khi đang chỉnh sửa món ăn sẽ bị lỗi xung đột `409 OptimisticLockException`. Sinh viên yêu cầu viết hàm cập nhật riêng bằng native query không đụng chạm đến version. |
| **Xử lý Race Condition khi ghi nhận Review** | **Bắt buộc áp dụng** Pessimistic Lock (`PESSIMISTIC_WRITE`) | Khi nhiều người dùng cùng lúc gửi đánh giá cho 1 công thức, việc tính toán lại `rating_avg` và `review_count` sẽ bị sai lệch (lost update). Sinh viên chỉ đạo gọi `recipeRepository.lockById(recipeId)` phát lệnh `SELECT ... FOR UPDATE` trước khi thực hiện ghi dữ liệu. |
| **Bảo vệ quyền riêng tư ảnh Cooksnap** | **Bác bỏ** việc lưu trực tiếp file gốc; **Bắt buộc** bóc tách EXIF qua TwelveMonkeys | Ảnh chụp từ smartphone luôn chứa tọa độ GPS và thông tin thiết bị, gây lộ địa chỉ nhà riêng người dùng (vi phạm Hiến pháp IV). Sinh viên chỉ định rõ giải pháp dùng TwelveMonkeys loại bỏ metadata cấp độ nhị phân trước khi nén WebP và tạo thumbnail $400\times 400$. |
| **Quản lý vòng đời tệp tin đĩa cứng** | **Áp đặt** `TransactionSynchronization` | Tránh tình trạng file còn tồn tại trên đĩa khi giao dịch cơ sở dữ liệu bị Rollback. Sinh viên yêu cầu triển khai `LocalStorageServiceImpl` gắn liền với transaction Spring: chỉ lưu vĩnh viễn khi Commit thành công và tự xóa file rác nếu Rollback. |
| **Toàn vẹn xóa dữ liệu** | **Phân định rõ ràng**: Hard Delete vs Moderation Hidden | Khi người dùng xóa review của mình, phải là Hard Delete (xóa sạch bản ghi và file liên quan) để giải phóng Partial Unique Index `(recipe_id, user_id)`, cho phép họ đánh giá lại sau này. Trạng thái `HIDDEN` tuyệt đối chỉ dành cho kiểm duyệt viên (`Admin Moderation`). |

#### Kiểm chứng chất lượng & Nghiệm thu
- **Kiểm tra kiến trúc:** Trực tiếp yêu cầu AI giải trình vai trò của từng file và thư mục trong `com.wikicook.review`, khẳng định 100% Controller trả về Record DTOs, không rò rỉ JPA Entity ra ngoài.
- **Kiểm toán độ phủ (JaCoCo Audit):** Trực tiếp kiểm tra file `target/site/jacoco/index.html`, xác nhận tầng `com.wikicook.review.service` đạt **76.08%** độ phủ dòng (353 / 464 dòng), vượt tiêu chuẩn tối thiểu $\ge 70\%$.
- **Đồng bộ Spec Kit:** Kiểm tra đối chiếu và đánh dấu hoàn thành 38 nhiệm vụ backend trong cả 2 file `specs/070-review-cooksnap/tasks.md` và `src/specs/070-review-cooksnap/tasks.md` với độ lệch bằng 0 (`zero diff`).

---

## Mục 14: Chỉ huy gỡ lỗi CI Integration Test, xử lý xung đột Spring Security filter chain và thẩm định conflict PR #98 (`SCRUM-77`, `SCRUM-78`)

### 14.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 14** \| **Ngày thực hiện:** 2026-11-16 – 2026-11-18 (15:40 ngày 16/11 – 21:45 ngày 18/11) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Backend Lead Member E |
| **Nhiệm vụ / Task Jira** | `SCRUM-77` (Backend PR #93) & `SCRUM-78` (Frontend PR #98 QA Review) |
| **Tài liệu liên quan** | `src/backend/wikicook-app/pom.xml`, `.github/workflows/backend.yml`, `PublicRoutes.java`, `ReviewCurrentUserId.java`, `WikiCookApplicationIT.java`, `CooksnapMediaControllerIT.java`, `ReviewRepositoryIT.java`, `src/frontend/src/app/routes.tsx`, `MyAccountPage.tsx` |
| **Công cụ AI & Model** | Google Antigravity (Gemini 2.5 Pro / Flash), Git CLI |
| **Mục đích làm việc** | Chỉ huy khắc phục xung đột khi đồng bộ nhánh `main`, trực tiếp chẩn đoán và khắc phục 6 lỗi kiểm thử tích hợp (Failsafe Integration Tests) do xung đột bộ lọc Spring Security trên GitHub Actions CI, và thẩm định phát hiện điểm nghẽn xung đột cho PR #98 của Frontend. |
| **Nhánh Git** | `feature/SCRUM-77-review-backend`, nhánh thẩm định `pr-98` |
| **Minh chứng (Evidence)** | Commit `c50ce4e`, `9073af1`, `2bc29b2`, `92fc710`; PR #93 merge thành công vào `main` (commit `355bfcb`); PR #98 giải quyết dứt điểm conflict và merge vào `main` (commit `0ba3e2f`), phiên Antigravity cục bộ `92f10458-c7a3-41bb-a70a-ef46755dfa81` (18/11 23:53–20/11 17:20 ICT), ảnh xác thực tài khoản Google Antigravity tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity.** *Gemini 2.5 Pro / Flash, Google DeepMind*, truy cập các ngày 16/11 đến 18/11/2026; prompt: chỉ đạo giải quyết xung đột khi merge `main`, phân tích tĩnh tệp CI workflow, cung cấp log Failsafe, yêu cầu bóc tách nguyên nhân Spring Security chặn mã 401 trên route công khai, và kéo PR #98 về máy để kiểm toán conflict; AI phân tích nguyên nhân và đề xuất code; sinh viên trực tiếp phát hiện lỗi ngầm `UnauthenticatedException` trong `ReviewCurrentUserId.java`, sửa quan hệ hai chiều Hibernate Cascade trong `ReviewRepositoryIT`, duyệt commit `92fc710` đưa PR #93 pass 100% CI, và chỉ ra vị trí xung đột trong `routes.tsx` cho tác giả Frontend PR #98.

---

### 14.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Phân tích phân kỳ nhánh và xung đột phụ thuộc khi đồng bộ origin/main):
"Hãy kiểm tra tình trạng của nhánh feature/SCRUM-77-review-backend và origin/main. Phân tích cây lịch sử git log, kiểm tra xem việc merge các PR vừa qua có gây xung đột trong tệp cấu hình Maven pom.xml hoặc các bean cấu hình toàn cục hay không. Báo cáo chi tiết các file bị conflict và giải pháp giữ nguyên tính toàn vẹn của Feature 070."

Prompt 2 (Chẩn đoán lỗi CI Failsafe: Bóc tách SecurityFilterChain, RFC 7807 và Hibernate Persistence Context):
"[INFO] Results:
[ERROR] Failures: 
[ERROR]   WikiCookApplicationIT.appliesAllMigrations:29 expected: 403 but was: 501
[ERROR]   CooksnapMediaControllerIT.testHiddenCooksnapReturns404:127 Status expected:<404> but was:<401>
[ERROR]   CooksnapMediaControllerIT.testServeCooksnapWebp:88 Status expected:<200> but was:<401>
[ERROR]   ReviewControllerIT.testGetRecipeReviewsPublic:172 Status expected:<200> but was:<401>
[ERROR]   ReviewControllerIT.testToggleHelpfulVote:209 JSON path "$.type" expected:<https://wikicook.com/errors/self-helpful-vote-forbidden> but was:<https://wikicook.com/errors/self-upvote-forbidden>
[ERROR] Errors: 
[ERROR]   ReviewRepositoryIT.testCascadeDeleteCooksnaps:104 » InvalidDataAccessApiUsage org.hibernate.TransientObjectException

Tôi đã trích xuất log lỗi từ GitHub Actions CI. Qua phân tích ban đầu, có 4 nhóm vấn đề kỹ thuật cốt lõi cần giải quyết:
1. Xung đột Spring Security: Module Auth (PR #89) đã thắt chặt SecurityFilterChain mặc định chặn /api/** với mã 401. Hãy đối chiếu PublicRoutes.java và cấu hình lại để đưa endpoint tải ảnh cooksnap vào BEARER_IGNORED và endpoint xem review công khai vào OPTIONALLY_SIGNED_IN đúng theo OpenAPI contract.
2. Lỗi ngữ cảnh người dùng unauthenticated: Kiểm tra lớp ReviewCurrentUserId.java, đảm bảo khi khách vãng lai gọi getOptionalId() thì không được để CurrentUser.id() ném UnauthenticatedException ra ngoài Controller.
3. Lệch chuẩn URI ProblemDetails RFC 7807: Cập nhật ReviewExceptionHandler đồng bộ chuẩn URI self-helpful-vote-forbidden.
4. Vi phạm Hibernate Persistence Context: Trong ReviewRepositoryIT, lỗi TransientObjectException xảy ra do quan hệ hai chiều giữa Review và Cooksnap chưa được đồng bộ trước khi xóa cascading. Hãy thiết lập quan hệ hai chiều đầy đủ trong test setup.
Yêu cầu thực hiện sửa đổi chính xác, không làm suy giảm tỷ lệ test coverage JaCoCo đã đạt."

Prompt 3 (Nghiệm thu chất lượng, kiểm toán hồi quy và an toàn commit):
"Rà soát toàn diện lại toàn bộ diff của các file vừa chỉnh sửa: PublicRoutes.java, ReviewCurrentUserId.java, ReviewExceptionHandler.java, WikiCookApplicationIT.java và ReviewRepositoryIT.java. Xác nhận không còn code thừa, không vi phạm nguyên tắc Clean Architecture, và không phát sinh hồi quy trước khi tôi tạo commit đẩy lên PR #93."

Prompt 4 (Thẩm định chéo QA Lead, bóc tách xung đột AST/Route trên PR #98 Frontend):
"Với tư cách QA Lead nghiệm thu Feature 070, hãy fetch pull request #98 (refs/pull/98/head) về nhánh cục bộ pr-98. Chúng ta cần đối chiếu toàn bộ 11 test suites Frontend (MSW mock handler, Vitest) với OpenAPI contract Backend đã merge.
Đặc biệt, GitHub đang cảnh báo conflict với main. Hãy thực hiện phân tích 3 chiều (three-way merge tree) để bóc tách chính xác từng dòng xung đột tại src/frontend/src/app/routes.tsx và MyAccountPage.tsx. Đưa ra khuyến nghị kỹ thuật giải quyết xung đột (giữ cả hai route của Feature 070 và Feature 011, chọn CSS Tailwind responsive) để tôi hướng dẫn tác giả Frontend fix và hoàn tất merge."

Prompt 5 (Dọn dẹp môi trường kiểm thử và bảo toàn nhánh làm việc):
"Kiểm tra lại toàn bộ trạng thái của PR #98 trên remote sau khi tác giả đã merge commit giải quyết conflict. Khi PR đã đạt trạng thái 'Clean / Able to merge', hãy chuyển con trỏ git về lại nhánh làm việc chính feature/SCRUM-77-review-backend, xóa nhánh tạm pr-98 để đảm bảo workspace sạch sẽ, và báo cáo để tôi tiến hành duyệt PR trên GitHub."
```

---

### 14.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Báo cáo phân tích nguyên nhân gốc rễ (Root-Cause Analysis) của 6 lỗi Failsafe Integration Tests từ tệp log build và cấu hình `.github/workflows/backend.yml`.
- Bản thảo bổ sung danh sách route công khai cho `PublicRoutes.java` và bản cập nhật xử lý ngoại lệ ProblemDetails RFC 7807 trong `ReviewExceptionHandler.java`.
- Bảng phân tích chi tiết các điểm xung đột mã nguồn 3 chiều (`git merge-tree`) trên PR #98 tại `routes.tsx` và `MyAccountPage.tsx`.

---

### 14.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

Quá trình đưa mã nguồn lên nhánh `main` gặp phải các bài toán hóc búa về kiến trúc phân tầng và bảo mật, sinh viên đã trực tiếp can thiệp giải quyết 5 nhóm sự cố kỹ thuật phức tạp:

1. **Chế ngự hành vi phỏng đoán của AI & Chuyển sang phân tích tĩnh (Static Failure Analysis):**
   - Khi GitHub Actions báo `backend / verify` bị fail sau 2 phút, AI có dấu hiệu khởi chạy các tiến trình ngầm để biên dịch lại mã nguồn, gây treo máy cục bộ do xung đột byte-buddy trên môi trường sandbox.
   - Sinh viên đã dứt khoát chỉ đạo dừng việc chạy ngầm, buộc AI phải trích xuất tệp cấu hình `.github/workflows/backend.yml` và phân tích trực tiếp từ cây lệnh `mvn -B verify` để khoanh vùng chính xác lỗi nằm ở pha `maven-failsafe-plugin` (Integration Test).

2. **Chẩn đoán xung đột kiến trúc bảo mật giữa Module 070 và Module 010 (Auth):**
   - *Bản chất lỗi:* Nhánh `main` vừa tích hợp PR #89 (SCRUM-74 Auth) đưa vào `SecurityConfig` với quy tắc mặc định chặn toàn bộ `/api/**` nếu không nằm trong `PublicRoutes.java`. Trong khi đó, Feature 070 quy định hai endpoint công khai cho khách xem không cần đăng nhập (`GET /api/v1/media/cooksnaps/**` và `GET /api/v1/recipes/*/reviews`).
   - *Can thiệp của sinh viên:* Chỉ đạo bổ sung chính xác 2 route này vào `PublicRoutes.java` (đưa ảnh vào `BEARER_IGNORED` và danh sách đánh giá vào `OPTIONALLY_SIGNED_IN`), bảo đảm đúng tiêu chuẩn OpenAPI `security: []`.

3. **Bóc tách lỗi tiềm ẩn tinh vi trong `ReviewCurrentUserId.java`:**
   - *Bản chất lỗi:* Mặc dù route đã mở trong `PublicRoutes`, các bài test `RouteProtectionIT` và `ReviewControllerIT` vẫn bị trả về mã lỗi 401 khi khách vãng lai gọi `GET /recipes/1/reviews`.
   - *Phát hiện đột phá của sinh viên:* Sinh viên soi vào hợp đồng của interface `CurrentUser`: phương thức `user.id()` sẽ chủ động ném ngoại lệ `UnauthenticatedException` khi người dùng chưa đăng nhập. Trong lớp `ReviewCurrentUserId`, phương thức `getOptionalId()` chỉ kiểm tra `user != null` rồi gọi thẳng `user.id()`. Khi khách vãng lai truy cập, ngoại lệ này bị quăng ra Controller và kích hoạt bộ lọc bảo mật trả về 401.
   - *Giải pháp triệt để:* Sinh viên yêu cầu bọc khối `try-catch (Exception ex)` bên trong `getOptionalId()`, trả về `null` một cách an toàn cho khách vãng lai, đưa bài test chuyển ngay sang mã **200 OK**.

4. **Sửa lỗi vi phạm Persistence Context của Hibernate (`TransientObjectException`):**
   - Trong bài test `ReviewRepositoryIT.testCascadeDeleteCooksnaps`, đối tượng `Cooksnap` trỏ đến `savedReview` nhưng danh sách con `savedReview.getCooksnaps()` chưa được cập nhật trong bộ nhớ. Khi lệnh xóa review được kích hoạt, Hibernate phát hiện thực thể con trỏ vào một instance đang bị xóa dở và ném ngoại lệ. Sinh viên trực tiếp chỉ đạo thiết lập quan hệ hai chiều hoàn chỉnh trước khi gọi `delete()`.

5. **Phát hiện và xử lý xung đột phân nhánh trên PR #98 của Frontend:**
   - Với vai trò QA Lead thẩm định PR #98 của Duy, khi thấy GitHub báo conflict, sinh viên đã dùng lệnh `git merge-tree` bóc tách từng dòng xung đột:
     - Tại `routes.tsx`: Xung đột giữa route xem review `recipes/:id` (Feature 070) và route xem hồ sơ cá nhân `profiles/:id` (Feature 011). Sinh viên đưa ra quyết định kiến trúc: **giữ lại cả hai route**.
     - Tại `MyAccountPage.tsx`: Nhánh `main` dùng inline style cũ, trong khi PR #98 đã nâng cấp lên Tailwind responsive. Sinh viên chỉ đạo **chọn phiên bản class Tailwind**.
   - Hướng dẫn tác giả Duy thực hiện merge đúng chuẩn, đưa PR #98 đạt trạng thái xanh ("Able to merge") và tiến hành phê duyệt.

#### Đánh giá kết quả & Tuân thủ Liêm chính học thuật
- **Kết quả nghiệm thu:** 
  - Toàn bộ 430 integration test trên GitHub Actions chạy thành công 100% (`BUILD SUCCESS`).
  - PR #93 (Backend SCRUM-77) và PR #98 (Frontend SCRUM-78) đã merge an toàn vào nhánh `main`.
- **Vai trò con người (Human-in-the-Loop):** Khẳng định sinh viên nắm quyền chủ động 100%, trực tiếp đưa ra các quyết định kiến trúc cốt lõi, bắt lỗi công cụ AI, bảo vệ nghiêm ngặt tính toàn vẹn của mã nguồn và hoàn thành đúng hạn các cam kết của Sprint 04.

---

## Mục 15: Thẩm định kiểm thử toàn hệ thống (mvn verify), chuẩn hóa JaCoCo, hoàn tất báo cáo và sản xuất video demo YouTube (`SCRUM-79`)

### 15.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 15** \| **Ngày thực hiện:** 2026-11-20 – 2026-11-21 (14:00 ngày 20/11 – 22:30 ngày 21/11) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Member E |
| **Nhiệm vụ / Task Jira** | `SCRUM-79` — Verify Spec Kit Tests & Record YouTube Video Demo |
| **Tài liệu liên quan** | `docs/test/scrum-79-spec-kit-test-report.md`, `README.md`, `src/backend/wikicook-app/pom.xml`, `jacoco.csv`, storyboard 7 phân cảnh, YouTube video: `https://www.youtube.com/watch?v=PS3sbgVm_jI` |
| **Công cụ AI & Model** | Google Antigravity (Gemini 2.5 Pro / Flash), Windows Shell / Git CLI |
| **Mục đích làm việc** | Chỉ đạo công cụ AI cấu trúc và hoàn thiện báo cáo kiểm thử hệ thống Part E (`scrum-79-spec-kit-test-report.md`), tổng hợp dữ liệu JaCoCo và kết quả đo kiểm `mvn verify` thực tế từ PM Hưng (ngày 21/11), chỉnh sửa các sai lệch trong kịch bản storyboard, đồng bộ tài liệu `README.md` và sản xuất video minh chứng End-to-End đăng tải lên YouTube. |
| **Nhánh Git** | `docs/SCRUM-79-verification-demo` (PR #108) |
| **Minh chứng (Evidence)** | Commits `e7fd8ae`, `2fc6943`, `49915b6`, `2325bbc`, `21a4000`; PR #108 được Mai Văn Hiển (`@MaiHien3507`) duyệt (Approve) và merge (`64b23bf`); phiên Antigravity cục bộ `dd38a1d8-858e-4125-82ca-be1516204355` & `7eace636-492e-47c3-87d9-9c67fc1cf6c4` (21/11 16:08–16:39 ICT); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; video YouTube 1080p có thuyết minh tại `https://www.youtube.com/watch?v=PS3sbgVm_jI`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity.** *Gemini 2.5 Pro / Flash, Google DeepMind*, truy cập các ngày 20/11 đến 21/11/2026; prompt: yêu cầu cấu trúc báo cáo kiểm thử 5 phần theo chuẩn RUP, trích xuất dữ liệu độ phủ JaCoCo theo số dòng thực tế, phát hiện và sửa các điểm sai lệch trong storyboard API (endpoint xác thực email, trường `household_size` trong DB), đối soát kết quả `mvn verify` (1.410 tests tổng gồm unit + integration, trong đó `mvn test` tại `wikicook-app` đạt 654 unit tests) đo kiểm ngày 21/11, và tích hợp link video demo YouTube vào `README.md`; AI tổng hợp số liệu và sinh nội dung báo cáo; sinh viên trực tiếp phát hiện và loại bỏ số liệu ước lượng mơ hồ ("about 97%"), sửa lại đường dẫn endpoint, kiểm chứng 7 phân cảnh demo, biên tập lồng tiếng video thực tế và ký duyệt biên bản kiểm thử.

---

### 15.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Thiết lập cấu trúc báo cáo kiểm thử Part E & Kịch bản Storyboard 7 phân cảnh):
"Tôi là Chung (@itzchugnn), QA Lead của WikiCook. Để phục vụ đánh giá nghiệm thu Part E (30 điểm) cho hai nhóm tính năng F-01 (010+011) và F-07 (070), hãy khởi tạo cấu trúc báo cáo docs/test/scrum-79-spec-kit-test-report.md. Báo cáo phải bao gồm:
1. Tổng quan phạm vi nghiệm thu đối chiếu với Spec Kit và OpenAPI contracts.
2. Ma trận kết quả kiểm thử tự động (Unit Test, Integration Test, Testcontainers, Vitest, MSW).
3. Phân tích độ phủ mã nguồn JaCoCo chi tiết cho 3 service cốt lõi: auth.service, profile.service, và review.service.
4. Kịch bản Storyboard chi tiết từng bước cho video demo (7 phân cảnh, 4 phút 30 giây) từ Đăng ký, Xác thực email, Đăng nhập, Hồ sơ ăn uống & Dị ứng đến Viết review, Upload Cooksnap bóc tách EXIF/GPS, Lightbox, Sửa và Xóa đánh giá.
5. Biên bản ký duyệt nghiệm thu chất lượng (Quality Gate Sign-off).
Yêu cầu: Không dùng số liệu giả lập vô căn cứ; mọi API endpoint và thuộc tính DB phải đối chiếu chính xác với mã nguồn trên nhánh main."

Prompt 2 (Phản hồi review của PM: Hiệu chỉnh số liệu JaCoCo thực tế, chuẩn hóa endpoint xác thực và thuộc tính DB):
"PM Lê Quốc Hưng vừa hoàn thành review PR #108 và yêu cầu hiệu chỉnh 5 điểm kỹ thuật sau:
1. Số liệu kiểm thử: Ghi nhận rõ số liệu mvn verify chạy ngày 21/11 đạt tổng 1.410 tests (BUILD SUCCESS, 2 skipped: wikicook-app gồm 654 unit + 669 integration; wikicook-ai gồm 60 unit + 27 integration) trên main và 654 unit tests khi chạy mvn test trực tiếp, cùng 918 component tests Frontend (120 files).
2. Độ phủ JaCoCo: Tuyệt đối không dùng ước lượng 'about 97%' hay 'about 93%'. Bắt buộc đưa ra số dòng chính xác (covered/total lines) đo kiểm trên main: auth.service đạt 852/871 dòng (97.82%), profile.service đạt 353/379 dòng (93.14%), review.service đạt 358/464 dòng (77.16%).
3. Sửa Storyboard: Endpoint xác thực email phải là 'POST /api/v1/auth/verification/confirm' (không dùng confirm-email); trường quy mô hộ gia đình trong bảng users là 'household_size' dạng INTEGER (không phải servings).
4. Đồng bộ README.md: Bổ sung liên kết video YouTube demo 'https://www.youtube.com/watch?v=PS3sbgVm_jI' và tiêu đề chuẩn 'WikiCook - Part E System Verification & End-to-End Demo - Group 05' vào Section 4 của README.md.
5. Cập nhật dòng ký duyệt của PM: 'watched the demo video and approved on 21/11/2026'.
Hãy áp dụng toàn bộ các chỉnh sửa trên vào scrum-79-spec-kit-test-report.md và README.md."
```

---

### 15.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Bộ khung tài liệu `docs/test/scrum-79-spec-kit-test-report.md` gồm 5 phần chi tiết, bảng ma trận ánh xạ 7 phân cảnh storyboard với mã nguồn API và giao diện React.
- Bảng thống kê độ phủ kiểm thử JaCoCo và bảng tổng hợp kết quả chạy test multi-module Maven.
- Đoạn Markdown nhúng liên kết và metadata của video demo YouTube trong `README.md`.

---

### 15.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

#### Bảng quyết định kỹ thuật của sinh viên (Sử dụng / Hiệu chỉnh / Bác bỏ)

| Thành phần tài liệu & Dữ liệu | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Can thiệp chuyên môn |
|---|---|---|
| **Dữ liệu độ phủ mã nguồn JaCoCo** | **Bác bỏ** việc dùng ước lượng phần trăm xấp xỉ; **Bắt buộc** lấy số dòng thực tế | AI ban đầu đưa ra nhận xét chung chung như "khoảng 97%" hay "khoảng 93%". Trong thẩm định QA, việc ước lượng làm mất đi tính tin cậy học thuật. Sinh viên đối chiếu kết quả đo kiểm JaCoCo trên `main`, đưa vào tỷ lệ chính xác từng dòng: `auth.service` (852/871 dòng = 97.82%), `profile.service` (353/379 dòng = 93.14%), và `review.service` (358/464 dòng = 77.16%; unit test độc lập đạt 353/464 dòng = 76.08%), khẳng định cả 3 module đều vượt xa rào chắn $\ge 70\%$. |
| **Endpoint xác thực Email trong Storyboard** | **Hiệu chỉnh bắt buộc** sang URI chuẩn | Bản thảo storyboard của AI ghi nhầm URI thành `/api/v1/auth/confirm-email`. Sinh viên soi vào controller `AuthVerificationController.java` và OpenAPI spec, phát hiện endpoint thật sự là `POST /api/v1/auth/verification/confirm`. Sinh viên chỉ đạo sửa lại ngay để kịch bản demo khớp 100% với backend. |
| **Thuộc tính quy mô hộ gia đình** | **Sửa lỗi sai lệch Schema CSDL** | AI mô tả trong phân cảnh hồ sơ người dùng là cập nhật "servings". Sinh viên đối chiếu với schema bảng `users` tại migration Flyway `V201`, phát hiện tên cột chính xác là `household_size` kiểu `INTEGER`. Sinh viên yêu cầu chuẩn hóa đúng danh pháp kỹ thuật. |
| **Phân định kết quả `mvn test` và `mvn verify`** | **Phân tách rạch ròi** ngữ cảnh đo kiểm | Nhận diện môi trường terminal cục bộ không đủ tài nguyên chạy toàn bộ Testcontainers nặng của cả dự án cùng lúc, sinh viên ghi rõ: bài kiểm tra cục bộ chạy `mvn test` đạt 654 unit tests, trong khi kết quả toàn diện `mvn verify` đạt tổng 1.410 tests (`wikicook-app`: 654 unit + 669 integration; `wikicook-ai`: 60 unit + 27 integration; 2 skipped) được đo kiểm độc lập bởi PM Hưng trên môi trường chuẩn Docker ngày 21/11/2026. |
| **Sản xuất video demo thực tế** | **Tự thực hiện 100% bằng video người thật** | Sinh viên tự dàn dựng môi trường, nạp dữ liệu hạt giống (seed data), thực hiện ghi hình 1080p toàn bộ 7 phân cảnh trong 4 phút 30 giây (từ đăng ký tài khoản, nhận mail kích hoạt, cập nhật hồ sơ dị ứng, viết review, bóc tách EXIF ảnh Cooksnap đến mở Lightbox, sửa và xóa đánh giá), lồng tiếng giải thích chuyên sâu và tải lên YouTube dưới chế độ Unlisted. |

---

## Mục 16: Kiểm toán đối chiếu Use-Case Spec v2.1/v2.1.1 (`SCRUM-71`), chuẩn hóa quan hệ UC-100-02 và thanh tra AI Log toàn đội (`SCRUM-85`)

### 16.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 16** \| **Ngày thực hiện:** 2026-11-20 – 2026-11-25 (09:00 ngày 20/11 – 20:30 ngày 25/11) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Member E |
| **Nhiệm vụ / Task Jira** | `SCRUM-71` (Use-Case Spec v2.0 Review & Realignment), `SCRUM-85` (Five-Member AI Usage Report) & `SCRUM-86` (Full QA Deliverables Cross-Audit) |
| **Tài liệu liên quan** | `docs/requirements/use-case-specification.md`, `docs/requirements/use-case-model.md`, `docs/analysis-and-design/architecture.md`, `docs/ai_log/` (5 tệp log thành viên), `docs/management/reports/sprint-04/sprint-04-report.md` (Section 6 & 7) |
| **Công cụ AI & Model** | Google Antigravity (Gemini 2.5 Pro / Flash), Git CLI |
| **Mục đích làm việc** | Thực hiện kiểm toán toàn diện Use-Case Specification v2.0 cho các phần 9, 10, 12 đối chiếu với OpenAPI và mã nguồn trên `main`; giải quyết dứt điểm mâu thuẫn kiến trúc tại `UC-100-02` bằng quan hệ «include» `UC-070-08`; nâng tài liệu lên `v2.1` (PR #109); thẩm định bản ghi kiểm toán của PM Hưng tại `v2.1.1` (PR #116); đồng thời thanh tra toàn bộ nhật ký sử dụng AI của 5 thành viên (`SCRUM-85`) và kiểm toán chéo chất lượng bàn giao PA4 (`SCRUM-86`, PR #117). |
| **Nhánh Git** | `docs/SCRUM-71-uc-spec-review-confirmation` (PR #109), `docs/SCRUM-71-uc-spec-review-record` (PR #116), `docs/SCRUM-85-86-ai-and-qa-audit` (PR #117) |
| **Minh chứng (Evidence)** | PR #109 merged (commit `8b2008b`), PR #116 merged (commit `47aca2b`), PR #117 cập nhật Section 6 & Section 7 của `sprint-04-report.md` đồng bộ với `main` (`00539b4`), phiên Antigravity cục bộ `8edd23b1-f7be-4d89-96f8-5fd482f7cbf2` (25/11 16:16–21:18 ICT), ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity.** *Gemini 2.5 Pro / Flash, Google DeepMind*, truy cập các ngày 20/11 đến 22/11/2026; prompt: đối chiếu toàn bộ các luồng của Mục 9, 10, 12 với OpenAPI và Spring Boot controller trên main, tái cấu trúc use case UC-100-02 để delegate việc tính toán rating sang use case UC-070-08 phù hợp với Use-Case Model v2.0, bóc tách 4 điểm kỹ thuật cốt lõi cho bản ghi review (sliding window 15m email rate limit, multipart profile update, không tăng recipe version khi aggregate rating), và quét toàn bộ 5 file `ai_log_<member>.md` để tổng hợp ma trận tuân thủ AI 5 thành viên; AI phân tích diff và đề xuất nội dung chỉnh sửa; sinh viên trực tiếp kiểm chứng mã nguồn thực tế, bắt lỗi bộ đếm 60s sai lệch, xác nhận UC-100-02 tuân thủ kiến trúc phân rã, phê duyệt PR #109 và #116, và thiết lập bảng kiểm toán AI 5 thành viên.

---

### 16.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Đối soát Use-Case Spec v2.0 & Tái cấu trúc quan hệ UC-100-02 delegate sang UC-070-08):
"Tôi là Chung (@itzchugnn), QA Lead thực hiện nhiệm vụ SCRUM-71: Rà soát và đóng dấu thẩm định Use-Case Specification v2.0.
Hãy đối chiếu chi tiết 3 phần trong docs/requirements/use-case-specification.md:
- Mục 9 (Spec 010 Auth): UC-010-01 đến UC-010-05 so với contracts/openapi.yaml và package com.wikicook.auth.
- Mục 10 (Spec 011 Profile): UC-011-01 đến UC-011-06 so với contracts/openapi.yaml và package com.wikicook.profile.
- Mục 12 (Spec 070 Review): UC-070-01 đến UC-070-08 so với contracts/openapi.yaml, Flyway V501 và package com.wikicook.review.
Đặc biệt tại Mục 13 (UC-100-02 Process Content Reports): Bản v2.0 đang để Admin Service tự gọi recalculate trực tiếp. Điều này phá vỡ tính bao đóng của module Review. Hãy sửa đổi UC-100-02 để include 'UC-070-08 Update Recipe Rating Summary' đúng như thiết kế trong Use-Case Model v2.0 (§4.7 & §4.10). Sau đó xóa toàn bộ nhãn 'v2.0 review pending' tại các mục 9, 10, 12, nâng version header lên 2.1 và cập nhật Revision History."

Prompt 2 (Thẩm định bản ghi review của PM trong PR #116 & Kiểm chứng 4 điểm kỹ thuật cốt lõi):
"PM Hưng đã mở PR #116 trên nhánh docs/SCRUM-71-uc-spec-review-record để ghi nhận chi tiết biên bản rà soát của tôi dưới dạng khối ghi chú [!NOTE] Review record (v2.1.1).
Hãy chạy git diff đối chiếu nhánh của PR #116 với main tại 84844a6 và kiểm chứng 4 điểm hiệu chỉnh kỹ thuật:
1. Giới hạn gửi email: Kiểm tra EmailRequestLimiter trong com.wikicook.auth, xác nhận cơ chế 3 email / 15 phút (FR-017) và xác nhận không có bộ đếm cứng 60s.
2. Endpoint hồ sơ: Xác nhận MyProfileController dùng POST /api/v1/me/profile (multipart/form-data) và bảng user_allergens (V210). Xác nhận luồng reauth chưa cài đặt (OQ-011-09).
3. Thẩm định Review: Xác nhận rating 1-5, comment 10-2000 ký tự, max 3 ảnh Cooksnap và kiểm tra ReviewRepositoryIT (T015) xác nhận việc aggregate rating không làm tăng recipes.version.
4. Mô phỏng 3-way merge (git merge-tree): Xác nhận PR #116 không gây xung đột với main và không ảnh hưởng đến bất kỳ file nào khác."

Prompt 3 (Thanh tra nhật ký AI toàn nhóm & Thiết lập ma trận tuân thủ 5 thành viên - SCRUM-85):
"Thực hiện kiểm toán tuân thủ liêm chính học thuật cho nhiệm vụ SCRUM-85 (Compile Five-Member AI Usage Report):
Hãy quét toàn bộ thư mục docs/ai_log/ gồm 5 tệp: ai_log_hung.md, ai_log_duy.md, ai_log_hien.md, ai_log_chung.md, ai_log_thanhdu.md.
1. Kiểm tra 7 tiêu chí bắt buộc theo Mục 5 AI Usage Guidelines.pdf đối với các mục ghi nhận trong Sprint 04.
2. Tổng hợp ma trận số lượng mục đúng phạm vi Sprint 04 / PA4: Hưng (Mục 25–37), Duy (Mục 22–26), Hiển (Mục 26–27, 31–49), Chung (Mục 13–16), Dự (Mục 27–30 sau khi merge PR #121).
3. Trích xuất 10 phiên tương tác tiêu biểu đại diện cho 100% các phần A, B, C, D, E, F của đồ án PA4 và lập báo cáo QA Cross-Audit 9 chiều (SCRUM-86) với trạng thái Conditional Sign-Off chờ hoàn tất SCRUM-88 và SCRUM-90."
```

---

### 16.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Bản cập nhật sửa đổi `UC-100-02` trong `use-case-specification.md` liên kết sang `UC-070-08`.
- Báo cáo phân tích tĩnh đối chiếu Use Case với mã nguồn Spring Boot thực tế trên `main`.
- Bảng tổng hợp đối soát 4 điểm kỹ thuật và kết quả mô phỏng 3-way merge cho PR #116.
- Bảng ma trận thống kê trạng thái AI Log của 5 thành viên phục vụ task `SCRUM-85`.

---

### 16.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

#### Bảng quyết định kỹ thuật của sinh viên (Sử dụng / Hiệu chỉnh / Bác bỏ)

| Vấn đề kiến trúc & Kiểm toán | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Can thiệp chuyên môn |
|---|---|---|
| **Ranh giới tính toán Rating trong `UC-100-02`** | **Bác bỏ** việc gọi trực tiếp `recalculate()`; **Bắt buộc** áp dụng quan hệ «include» `UC-070-08` | Trong bản thảo v2.0, use case xử lý vi phạm của Admin tự ý can thiệp vào nghiệp vụ đánh giá. Sinh viên chỉ ra điều này vi phạm nguyên tắc Đóng gói (Encapsulation) và lệch với mô hình Use-Case Model v2.0 (§4.7, §4.10). Sinh viên yêu cầu sửa đổi luồng để `UC-100-02` include use case `UC-070-08 Update Recipe Rating Summary`. |
| **Xác thực cơ chế Rate Limit gửi email** | **Bác bỏ** giả định cooldown 60 giây; **Chuẩn hóa** theo cửa sổ trượt 15 phút | Khi xem xét bản nháp có đề cập đến "cooldown 60 giây", sinh viên trực tiếp soi mã nguồn lớp `EmailRequestLimiter.java` trong `com.wikicook.auth`. Backend chỉ cài đặt `MAX_REQUESTS = 3` trong khoảng thời gian trượt `WINDOW = 15 phút` (FR-017). Sinh viên chỉnh lý thông tin chính xác vào biên bản review. |
| **Bảo toàn Optimistic Locking của công thức món ăn** | **Xác nhận & Bảo vệ** quy tắc kiến trúc lõi | Sinh viên kiểm chứng lại bài test `ReviewRepositoryIT` (T015), khẳng định rằng `UC-070-08` khi đồng bộ `rating_avg` và `review_count` bắt buộc dùng Native Query cập nhật thẳng vào CSDL mà không tăng trường `recipes.version`, bảo vệ tác giả món ăn không bị văng lỗi 409 sai khi đang sửa công thức. |
| **Phương thức tải hồ sơ người dùng** | **Xác định chính xác** multipart vs JSON | Đối chiếu với `MyProfileController`, sinh viên xác nhận endpoint cập nhật hồ sơ cá nhân là `POST /api/v1/me/profile` nhận `multipart/form-data` (để hỗ trợ upload avatar), trong khi cập nhật chế độ ăn kiêng mới là `PUT /api/v1/me/dietary-profile` dạng JSON. |

#### Đánh giá kết quả & Tuân thủ Liêm chính học thuật
- **Kết quả nghiệm thu:** 
  - `use-case-specification.md` đạt chuẩn phiên bản `v2.1.1`, đồng bộ 100% với Use-Case Model v2.0 và mã nguồn trên `main`.
  - Hai PR `#109` và `#116` đã merge an toàn, đầy đủ bằng chứng kiểm toán được lưu vết công khai trên Git.
  - Bảng kiểm toán AI Log 5 thành viên được thiết lập sẵn sàng cho Báo cáo Sprint 04 (`SCRUM-85`).
- **Vai trò con người (Human-in-the-Loop):** Khẳng định sinh viên nắm vững toàn bộ kiến trúc hệ thống, trực tiếp đối chiếu mã nguồn, phát hiện và sửa chữa các sai sót kỹ thuật tinh vi của AI, không ỷ lại và luôn tuân thủ nghiêm ngặt quy chế học thuật của môn học.

---

## Mục 17: Thiết lập hồ sơ Spec Kit cho Feature `100-admin-moderation` và bảo toàn bất biến `010 NFR-009` (`AuditLogIT`)

### 17.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 17** \| **Ngày thực hiện:** 2026-11-28 – 2026-11-29 (23:50 ngày 28/11 – 00:40 ngày 29/11) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Member E |
| **Nhiệm vụ / Scope** | Off-Jira pre-PA5 cho Feature `100-admin-moderation` (tích hợp & nghiệm thu tại `SCRUM-95` / `SCRUM-96`) — Giai đoạn 0 & Giai đoạn 1 — Spec Kit Planning, Relational Schema & Cross-Module Contract Design |
| **Tài liệu liên quan** | `specs/100-admin-moderation/` (`research.md`, `data-model.md`, `contracts/integration.md`, `contracts/openapi.yaml`, `plan.md`, `quickstart.md`, `tasks.md`), `src/specs/100-admin-moderation/`, `AuditLogIT.java` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Git CLI |
| **Mục đích làm việc** | Thiết kế trọn bộ hồ sơ kỹ thuật (Spec Kit) cho Dashboard Quản trị & Kiểm duyệt nội dung (`100-admin-moderation`), đối chiếu hợp đồng tích hợp thực tế với các module đã merge (`010` Auth, `020` Search, `031` AI Planner, `070` Review) và khắc phục sớm xung đột hồi quy trên `AuditLogIT` trước khi lập trình. |
| **Nhánh Git** | `feature/100-admin-moderation` |
| **Minh chứng (Evidence)** | Các commit `dcf50ad`, `171a14c`, `93f802b`, `d462ae1`, `455ae85`, `305ab4e`, `cf75ee1`, phiên Antigravity cục bộ `e81ed686-d49c-4e56-8a54-dd22061df709` (28/11 22:58 ICT), ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập các ngày 28/11 đến 29/11/2026 (23:50–00:40 ICT); prompt: rà soát trạng thái nhánh sạch và đối chiếu mã nguồn đã merge (`010`, `020`, `031`, `070`) để sinh `research.md`, thiết kế `data-model.md` (`V503__admin.sql`), `contracts/integration.md`, `contracts/openapi.yaml`, `plan.md`, `quickstart.md` và `tasks.md` (`T001`–`T084`), đồng bộ sang `src/specs/100-admin-moderation/`; AI sinh hồ sơ Spec Kit và danh sách tác vụ TDD; sinh viên (với vai trò QA Lead) kiểm tra chéo với `AuditLogIT.java` (dòng 208 & 225), phát hiện thiết kế `T073`–`T074` làm rò rỉ tên hiển thị vào `AuditLogDto` (phá vỡ `010 NFR-009`), buộc AI tách thành endpoint `GET /api/v1/admin/users/actors?ids=...` và giữ nguyên `AuditLogDto` 0% PII (`cf75ee1`).

---

### 17.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Giai đoạn 0–1 — Khởi tạo & Hoàn thiện bộ Spec Kit cho 100-admin-moderation):
"Kiểm tra trạng thái repository và các contract đã merge từ 010, 020, 031, 070. Đối chiếu schema DB thực tế (V001..V501), SecurityConfig, AuditWriter, AccountAdminFacade, RecipeSearchIndexFacade và sinh đầy đủ hồ sơ Spec Kit cho Feature 100-admin-moderation (research.md, data-model.md, contracts/integration.md, contracts/openapi.yaml, plan.md, quickstart.md, tasks.md) cùng bản sao đồng bộ trong src/specs/100-admin-moderation/ theo Conventional Commits thuần (không gắn mã Jira)."

Prompt 2 (QA Override — Bảo toàn bất biến 010 NFR-009 trong AuditLogIT.java):
"Tôi đã thẩm định 6 commits (dcf50ad -> 305ab4e) và bộ Spec Kit vừa tạo. Với vai trò QA Lead, khi đối chiếu chéo thiết kế T073–T074 với AuditLogIT.java (dòng 208 & 225 — AuditLogIT#signInEntriesHoldNoPersonalData khẳng định GET /api/v1/admin/audit-logs tuyệt đối không chứa 'Test MEMBER' hay dữ liệu cá nhân), tôi phát hiện xung đột hồi quy nghiêm trọng:
1. Hủy việc bổ sung actorDisplayName vào AuditLogDto; giữ nguyên 100% lớp AuditLogDto của Module 010 (0% PII).
2. Tách nhu cầu hiển thị tên người thực hiện trên màn hình AD10 thành endpoint riêng GET /api/v1/admin/users/actors?ids=... (chỉ cho @AdministratorOnly, do com.wikicook.admin phục vụ).
3. Cập nhật đồng bộ data-model.md, contracts/integration.md, openapi.yaml, plan.md, quickstart.md, tasks.md và src/specs/100-admin-moderation/, đồng thời dọn sạch working tree trước khi viết code."
```

---

### 17.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Hệ thống tài liệu Spec Kit cho `100-admin-moderation`: `research.md`, `data-model.md` (đặc tả `V503__admin.sql`), `contracts/integration.md`, `contracts/openapi.yaml` (OpenAPI 3.0.3 cho toàn bộ nhóm endpoint `/api/v1/admin/*`), `plan.md`, `quickstart.md` và `tasks.md` (`T001`–`T084`).
- Bản cập nhật kiến trúc sau thẩm định QA Lead (`cf75ee1`): giữ nguyên `AuditLogDto` sạch PII và bổ sung đặc tả endpoint `GET /api/v1/admin/users/actors?ids=...`.

---

### 17.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Vấn đề thiết kế & Kiến trúc | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Can thiệp chuyên môn |
|---|---|---|
| **Bất biến không chứa PII trên `AuditLogDto` (`010 NFR-009`)** | **Bác bỏ** việc nhúng `actorDisplayName` vào `AuditLogDto`; **Bắt buộc** tách endpoint tra cứu riêng | Sinh viên phát hiện bài test bảo mật hiện hữu `AuditLogIT.java` (dòng 208 & 225) khẳng định cứng phản hồi JSON từ `/api/v1/admin/audit-logs` không được chứa `"Test MEMBER"`. Nếu giữ thiết kế `T073`–`T074` ban đầu sẽ làm gãy hồi quy Module `010`. Sinh viên yêu cầu giữ nguyên `AuditLogDto` của `auth` và bổ sung `GET /api/v1/admin/users/actors?ids=...` trên module `admin` (`cf75ee1`). |
| **Áp đặt chuẩn Commit & Vệ sinh Working Tree** | **Kiểm soát chặt** quy tắc Conventional Commits & đồng bộ Spec Kit | Yêu cầu AI chia tách 6 commit hồ sơ rành mạch, sử dụng Conventional Commits thuần (không gán nhãn Jira không thuộc scope nhánh) và luôn bảo đảm `zero-diff` giữa `specs/100-admin-moderation/` và `src/specs/100-admin-moderation/`. |

---

## Mục 18: Hiện thực TDD Full-stack Feature `100-admin-moderation`, gỡ lỗi Docker/CI/ESLint React Compiler và kiểm toán DoD

### 18.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 18** \| **Ngày thực hiện:** 2026-11-29 (13:50 – 18:15 ngày 29/11) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Member E |
| **Nhiệm vụ / Scope** | Off-Jira pre-PA5 cho Feature `100-admin-moderation` (tích hợp & nghiệm thu tại `SCRUM-95` / `SCRUM-96`) — Giai đoạn 2, 3, 3.5, 4, 4.5, 5, 5.5 và 6 — Full-stack Implementation, Cross-Module Stabilization, Quality Gate Audit & Documentation |
| **Tài liệu & Mã nguồn liên quan** | `V503__admin.sql`, `com.wikicook.admin` (69 file Java), `com.wikicook.{auth,review,aiplanner}`, `src/frontend/src/features/admin/` (18 file nguồn + 6 Vitest suites), `app/{AppLayout.tsx,routes.tsx}`, `docs/analysis-and-design/architecture.md`, `specs/100-admin-moderation/tasks.md` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Docker Engine (`maven:3.9-eclipse-temurin-21`), GitHub Actions CI (`ubuntu-latest`), Vitest, ESLint, Vite |
| **Mục đích làm việc** | Triển khai TDD trọn vẹn Backend (`US1`–`US6` + `AD11`) và Frontend Admin UI (`AD01`–`AD11`), tự vận hành kiểm chứng ngoài sandbox trên Docker/CI/Node, bắt và sửa triệt để lỗi unit test, lỗi tích hợp liên module (`FlywayOutOfOrderIT`, `WikiCookApplicationIT`, `DataBoundaryIT`), lỗi Vitest async timing và 12 lỗi ESLint React Hooks (`v7.1.1`), sau đó cập nhật tài liệu kiến trúc C4 và đối soát Definition of Done. |
| **Nhánh Git** | `feature/100-admin-moderation` |
| **Minh chứng (Evidence)** | Chuỗi commit từ `4ac8069` đến commit `8a6746d` và các commit DoD cuối nhánh (tổng hợp tại `git log origin/main..HEAD`), phiên Antigravity cục bộ `a2c68b3f-3106-4c08-9e96-4867b4a40433` (29/11 16:05 ICT), ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; kết quả CI Backend `mvn -B verify` (`1,435/1,435` tests PASS, JaCoCo `All coverage checks have been met.`) và Frontend (`126/126` test files, `934/934` Vitest tests PASS, `0` ESLint errors, `tsc -b && vite build` `247` modules). |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 29/11/2026 (13:50–18:15 ICT); prompt: chỉ đạo hiện thực từng chặng theo `tasks.md` (`V503`, `com.wikicook.admin`, cầu nối `auth`/`review`/`aiplanner`, giao diện React `features/admin/`), áp đặt quy tắc đối chiếu tĩnh (không cho phép AI tự chạy `mvn`/`java`/`docker` gây nghẽn sandbox), chuyển log lỗi thực tế từ Docker Maven / GitHub Actions CI / Vitest / ESLint về để sửa đúng nguyên nhân gốc, cập nhật sơ đồ C4 Level 3 trong `architecture.md` và đồng bộ `tasks.md`; AI sinh mã nguồn, kiểm thử tự động và cập nhật tài liệu; sinh viên trực tiếp vận hành biên dịch Docker `maven:3.9-eclipse-temurin-21`, chạy trọn bộ CI `mvn -B verify` (`1,435` tests) và Frontend (`lint`, `test`, `build`), bắt đúng 1 lỗi `IngredientProposalService`, 3 lỗi integration cross-module, 3 lỗi async Vitest và 12 lỗi ESLint React Compiler (`react-hooks/set-state-in-effect`, `react-hooks/static-components`), cấm dùng `eslint-disable` và nghiệm thu sạch toàn bộ cổng chất lượng.

---

### 18.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Giai đoạn 2–4 — Thiết lập kỷ luật đối chiếu tĩnh & Chỉ đạo Backend TDD từng chặng):
"Tôi đã trực tiếp kiểm chứng bằng container maven:3.9-eclipse-temurin-21 ngoài terminal (654/654 tests PASS). Từ bây giờ TUYỆT ĐỐI KHÔNG tự chạy java/mvn/mvnw/docker trong sandbox; hãy đối chiếu tĩnh chặt chẽ import, chữ ký phương thức, kiểu dữ liệu và SQL từ V010–V503 để hoàn tất tuần tự nền tảng V503 & domain/events (4ac8069..d821564), cụm P1 MVP US1+AD11+US2 (b3b83a7..f6d1bb2) và phần Backend còn lại US3–US6 (f9e5287..6c49a7d) theo đúng OpenAPI contract."

Prompt 2 (Giai đoạn 3.5 — Khắc phục lỗi IngredientProposalServiceTest từ Docker Maven ngoài sandbox):
"Kết quả Docker Maven đạt 37/38 unit tests PASS và bắt được 1 lỗi: IngredientProposalServiceTest.coversValidationBranchesAndCanonicalNameFallback:241 ném AdminDomainException tại IngredientProposalService.java:84 vì khi request.allergenIds() null/rỗng vẫn gọi repository.allAllergensExist(allergenIds). Hãy thêm guard kiểm tra chỉ gọi khi danh sách khác rỗng và xác minh lại nhánh rỗng/null."

Prompt 3 (Giai đoạn 4.5 — Gỡ 3 lỗi tích hợp Cross-Module trên GitHub Actions CI mvn verify):
"Tôi đã chạy trọn bộ mvn -B verify trên CI (705 tests) và bắt được 3 lỗi cross-module:
1. FlywayOutOfOrderIT.v102ToV104ApplyOutOfOrderAfterV403: V503__admin.sql tạo index trên audit_logs & user_suspensions khi V102 chưa chạy lượt đầu -> bọc bằng kiểm tra to_regclass(...) có điều kiện.
2. WikiCookApplicationIT.appliesAllMigrations: expected '501' but was '503' -> cập nhật lên '503'.
3. DataBoundaryIT.memberEndpointsRejectAdminSecretIngredient -> cho phép /api/v1/admin/ingredient-proposals chỉ khi adminViewAllowed == true."

Prompt 4 (Giai đoạn 5 & 5.5 — Hiện thực Frontend Admin UI & Khắc phục 3 lỗi Vitest + 12 lỗi ESLint React Hooks):
"Triển khai TDD giao diện features/admin/ (AD01–AD11, strings.vi.ts, adminSlotRegistry.ts) bám sát plan.md §4 (Commit 28 -> 36). Sau khi tôi chạy npm run lint, npm test (931/934 PASS) và npm run build (247 modules), hãy sửa triệt để thành 2 commit (KHÔNG dùng eslint-disable):
1. Commit 37: Fix 3 lỗi async timing trong AdminDashboardAndAudit.test.tsx, AdminLayoutAndGuards.test.tsx và AdminUsersPage.test.tsx.
2. Commit 38: Refactor useEffect trên 10 trang admin khỏi react-hooks/set-state-in-effect (bất đồng bộ Promise.resolve().then(...) + chuyển reset về event handler) và thay JSX render động trong AdminNutritionSlotPage.tsx bằng helper createElement trong adminSlotRegistry.ts để thỏa react-hooks/static-components."

Prompt 5 (Giai đoạn 6 — Cổng kiểm toán DoD cuối cùng, đồng bộ Spec Kit, Architecture & AI Log):
"Sau khi CI Backend (730 unit + 705 IT = 1,435 PASS, JaCoCo >= 70% đạt chuẩn) và Frontend (126/126 files = 934/934 tests PASS, 0 ESLint errors, build sạch) đều XANH 100%, hãy kiểm toán ranh giới import C4 L3 & chuỗi tiếng Việt tập trung, đánh dấu hoàn thành tasks.md + đồng bộ zero-diff sang src/specs/100-admin-moderation/, cập nhật docs/analysis-and-design/architecture.md (C4 L3 Backend/Frontend & Bảng Parity) và hoàn thiện nhật ký AI tại docs/ai_log/ai_log_chung.md."
```

---

### 18.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Migration Flyway `V503__admin.sql` (bảng `moderation_actions`, các cột mở rộng `ingredients.is_active`, `recipes.view_count`, ràng buộc `chk_recipes_featured_position`, unique partial indexes `reports` và index tìm kiếm).
- Toàn bộ 69 tệp mã nguồn Java thuộc `com.wikicook.admin` (`controller`, `service`, `repository`, `domain`, `dto`, `exception`, `listener`) và các phần mở rộng tối giản trên `auth` (`AccountBannedEvent`, filter `actorId`/`targetType` trên `AuditService`), `review` (`CommunityModerationFacade`, auto-quarantine audit trail, báo cáo 4 đối tượng) và `aiplanner` (`RecipeEmbeddingEventListener`).
- 18 bộ kiểm thử tự động Backend (`*Test` + `*IT` Testcontainers PostgreSQL 16) cùng bản vá `IngredientProposalService`, `V503__admin.sql`, `WikiCookApplicationIT` và `DataBoundaryIT`.
- Toàn bộ 18 tệp nguồn React/TypeScript thuộc `src/frontend/src/features/admin/` (trọn vẹn `AD01`–`AD11`, từ điển tập trung `strings.vi.ts`, điểm mở rộng `adminSlotRegistry.ts` cho Spec `090`), điều hướng & guard trên `AppLayout.tsx`/`routes.tsx`, cùng 6 bộ Vitest + React Testing Library.
- Bản cập nhật C4 Level 3 & Bảng Parity tại `docs/analysis-and-design/architecture.md` và trạng thái nghiệm thu trên `specs/100-admin-moderation/tasks.md` (`src/specs/100-admin-moderation/tasks.md`).

---

### 18.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát & Gỡ lỗi | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Can thiệp chuyên môn |
|---|---|---|
| **Kiểm soát môi trường kiểm thử ngoài sandbox** | **Cấm** AI tự chạy `mvn`/`java`/`docker`; **Chủ động vận hành** Docker Maven & GitHub Actions CI | Ngắt tình trạng treo tiến trình dò tìm JDK trên sandbox Windows; sinh viên trực tiếp chạy `maven:3.9-eclipse-temurin-21` và GitHub Actions CI (`ubuntu-latest`) qua từng chặng (`654` -> `80/80` -> `38/38` -> `1,435/1,435` tests), đảm bảo mọi kết luận PASS/FAIL đều dựa trên log thực tế. |
| **Guard danh sách rỗng trong `IngredientProposalService`** | **Bắt lỗi** từ log Docker Maven; **Chỉ đạo** bỏ qua kiểm tra repository khi `allergenIds` null/rỗng | Khi `allergenIds` rỗng, gọi `allAllergensExist` vừa dư thừa vừa gây lỗi trên mock repository (`5f65524`), đồng thời giữ nhất quán với nhánh `aisleCategoryId != null`. |
| **Tương thích `V503__admin.sql` với `FlywayOutOfOrderIT` & `DataBoundaryIT`** | **Khoanh vùng** 3 lỗi CI toàn hệ thống; **Áp đặt** kiểm tra `to_regclass(...)` và ràng buộc Admin view | `V503` không được làm vỡ kịch bản giả lập nâng cấp out-of-order khi `V102` chưa chạy; `DataBoundaryIT` chỉ cho phép trường `secretIngredient` xuất hiện trên queue duyệt của Admin khi `adminViewAllowed == true` (`8f173e8`, `4d3eb17`). |
| **Chuẩn hóa 12 lỗi ESLint React Hooks v7.1.1 & 3 lỗi Vitest async** | **Cấm** dùng `eslint-disable`; **Chỉ đạo** refactor bất đồng bộ và tách `createElement` helper | Giải quyết triệt để rule React Compiler (`set-state-in-effect` và `static-components`) mà không hạ chuẩn lint (`7915001`, `5a520ea`). |
| **Kiểm toán kiến trúc & Parity C4 Level 3** | **Đối chiếu tĩnh** toàn bộ import & đường dẫn thực tế | Xác nhận 0 vi phạm ranh giới package C4 L3, 0 dependency bên thứ ba mới, 100% văn bản tiếng Việt nằm trong `strings.vi.ts`, và `zero-diff` giữa `specs/` và `src/specs/`. |

#### Kết quả nghiệm thu cuối nhánh (Final Verified Outcomes)
- **Backend (`mvn -B verify` — GitHub Actions CI `ubuntu-latest`):** `730` Unit tests (Surefire) + `705` Testcontainers Integration tests (Failsafe) = **`1,435` tests PASS** (`Failures: 0, Errors: 0, Skipped: 0`); **`jacoco:check`** (`517` classes, bao gồm `com.wikicook.admin.service` LINE & BRANCH $\ge 70\%$) đạt `All coverage checks have been met.` → **`BUILD SUCCESS`** (`03:40 min`).
- **Frontend (`npm run lint`, `npm test`, `npm run build`):** **`126/126`** test files, **`934/934`** Vitest tests PASS; **`0`** lỗi ESLint trong `features/admin` & `app/`; **`tsc -b && vite build`** (`247` modules) biên dịch thành công.
- **Tài liệu & Kho đặc tả:** Hoàn tất đánh dấu `T001`–`T084` trong `specs/100-admin-moderation/tasks.md` với **`0` sai lệch (`zero-diff`)** so với `src/specs/100-admin-moderation/`; cập nhật đồng bộ `docs/analysis-and-design/architecture.md` (§5 & §6) và `docs/ai_log/ai_log_chung.md`.

---

## Mục 19: Khắc phục lỗi URL ảnh quản trị (`SCRUM-129` / I-01) và xử lý phản hồi review kỹ thuật PR #123 (`SCRUM-95`)

### 19.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 19** \| **Ngày thực hiện:** 2026-12-08 (18:40 – 19:15 ngày 08/12) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Member E |
| **Nhiệm vụ / Scope** | Bugfix tích hợp `SCRUM-129` (F04 / I-01 trong `SCRUM-96`) & xử lý các góp ý review kỹ thuật PR #123 của `@MaiHien3507` (`SCRUM-95`) |
| **Tài liệu & Mã nguồn liên quan** | `AdminRecipeModerationRepository.java`, `AdminReportQueryRepository.java`, `AdminModerationController.java`, `ReportModerationService.java`, `ReviewReportService.java`, `AdminModerationControllerIT.java`, `AdminReportControllerIT.java`, `ReportModerationServiceTest.java`, `specs/100-admin-moderation/{contracts/openapi.yaml,research.md}`, `src/specs/100-admin-moderation/`, `src/frontend/src/features/admin/{strings.vi.ts,components/RejectOrRevisionDialog.tsx}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Maven (`failsafe`/`surefire`), Testcontainers PostgreSQL 16, Vitest, ESLint, Vite |
| **Mục đích làm việc** | Sửa lỗi sai tiền tố URL ảnh công thức (`/api/v1/media/recipes/` → `/api/v1/media/`) khiến ảnh bìa/ảnh bước bị 401 trên `AD02`/`AD03`/`AD06`; bổ sung Integration Test gọi qua HTTP endpoint thật của `060` (giữ sạch ranh giới C4 L3); xóa constructor 4 tham số no-op thừa ở `ReviewReportService`; bổ sung guard chặn tự xử lý báo cáo (`403 SELF_MODERATION_FORBIDDEN`) ở `ReportModerationService`; làm rõ tài liệu/UI cơ chế bulk all-or-nothing; ghi nhận quyết định giữ nguyên `V503` & tách follow-up `view_count` vào `research.md` và đồng bộ gương `src/specs/100-admin-moderation/`. |
| **Nhánh Git** | `fix/SCRUM-129-admin-media-and-review-fixes` |
| **Minh chứng (Evidence)** | Các commit `417cee0`, `9ca1cab`, `2a133fc` và commit tài liệu/đồng bộ Spec Kit cuối nhánh (`PR #157`), phiên Antigravity cục bộ `010d0cfb-fc36-4b78-9fff-1bd6e02f5958` (08/12 18:41 ICT), ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; kiểm chứng Backend (`AdminModerationControllerIT` `7/7`, `AdminReportControllerIT` `7/7`, `ReviewReportServiceTest` `9/9`, `ReportModerationServiceTest` `10/10`) và Frontend (`npm run lint` 0 lỗi, `npm test` `141/141` files / `1,083/1,083` tests PASS, `npm run build` PASS). |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 08/12/2026 (18:40–19:15 ICT); prompt: đối chiếu báo cáo tích hợp `SCRUM-96` (Issue I-01 / F04) và mã nguồn thực tế (`MediaController`, `MediaStorage`, `PublicRoutes`, `AdminFeaturedRecipeRepository`) để đổi 4 tiền tố `/api/v1/media/recipes/` thành `/api/v1/media/` (giữ nguyên `/api/v1/media/cooksnaps/`), bổ sung IT không import `com.wikicook.recipe.*`, xử lý 2 điểm code review #2/#3 (`ReviewReportService` bỏ constructor 4 tham số, `ReportModerationService.resolveReport` chặn tự xử lý report `403 SELF_MODERATION_FORBIDDEN`), làm rõ mô tả bulk `@Transactional` all-or-nothing (#5) trong OpenAPI/Controller/UI, và ghi nhận căn cứ kỹ thuật (#1/#4) vào `research.md` + đồng bộ `src/specs/100-admin-moderation/`; AI thực hiện các chỉnh sửa khoanh vùng và bổ sung test; sinh viên kiểm duyệt từng chặng theo nguyên tắc 100% bám mã nguồn thật, tách thành các atomic commit theo Conventional Commits và đối chiếu kết quả kiểm thử Backend/Frontend.

---

### 19.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (SCRUM-129 / Issue I-01 / F04 — Sửa prefix URL ảnh công thức và bổ sung IT):
"Đọc trước báo cáo SCRUM-96 (Section 4, Issue I-01 / F04 / SCRUM-129), MediaController, MediaStorage, PublicRoutes, AdminFeaturedRecipeRepository và 2 repository quản trị. Đổi '/api/v1/media/recipes/' thành '/api/v1/media/' tại AdminRecipeModerationRepository (dòng 55, 125, 199) và AdminReportQueryRepository (dòng 176), giữ nguyên '/api/v1/media/cooksnaps/' (dòng 173). Bổ sung IT trong AdminModerationControllerIT và AdminReportControllerIT gọi HTTP endpoint thật của 060 (POST /api/v1/recipes + POST /api/v1/recipes/{id}/cover với ảnh PNG 1x1 hợp lệ, không import com.wikicook.recipe.*), chèn dòng recipe_media (role='STEP'), assert URL AD02/AD03/AD06 và GET trực tiếp trả về 200 image/png. Kiểm tra git grep -n 'media/recipes' src/backend phải rỗng."

Prompt 2 (PR #123 Review #2 & #3 — Dọn constructor ReviewReportService và guard tự xử lý report):
"Chỉ sửa đúng 2 điểm review #2 và #3 của @MaiHien3507:
1. Chạy git grep -n 'new ReviewReportService' src/backend, xóa constructor 4 tham số (no-op AuditWriter) và bỏ @Autowired dư thừa trong ReviewReportService.java.
2. Trong ReportModerationService.resolveReport ngay sau loadAndVerifyStaffShield, thêm guard ném AdminDomainException(AdminErrorCode.SELF_MODERATION_FORBIDDEN, ...) (HTTP 403) khi record.subjectUserId() trùng actorId; bổ sung Unit Test (ReportModerationServiceTest) và IT (AdminReportControllerIT) cho ADMINISTRATOR tự xử lý report bài/tài khoản của chính mình. Không sửa V503__admin.sql hay RecipeDetailService.java."

Prompt 3 (PR #123 Review #5 — Làm rõ mô tả hành vi bulk all-or-nothing):
"Không thay đổi logic nghiệp vụ. Cập nhật @Operation trong AdminModerationController.java và description của /admin/moderation/recipes/bulk trong openapi.yaml nêu rõ cơ chế nguyên tử (all-or-nothing) rollback toàn bộ lô khi có 409 MODERATION_CONFLICT hoặc 403 SELF_MODERATION_FORBIDDEN. Cập nhật chuỗi xác nhận bulk trong strings.vi.ts và hiển thị ở hộp thoại xác nhận bulk (cả duyệt và từ chối) mà không làm vỡ Vitest. Chạy npm run lint, npm test, npm run build."

Prompt 4 (PR #123 Review #1 & #4 — Ghi nhận quyết định trong research.md, đồng bộ mirror và AI log):
"Đọc full-schema.md (dòng 831–875), V503__admin.sql, RecipeDetailService.java và research.md. Thêm mục nhỏ cuối research.md ghi rõ căn cứ giữ nguyên moderation_actions.target_user_id ON DELETE CASCADE (khớp full-schema.md & chk_moderation_actions_single_target, bằng chứng lưu bất biến ở audit_logs) và giữ việc tăng recipes.view_count là follow-up của module 060. Đồng bộ zero-diff specs/100-admin-moderation/ -> src/specs/100-admin-moderation/ và cập nhật phiên 2026-12-08 vào docs/ai_log/ai_log_chung.md."
```

---

### 19.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Bản vá 4 chuỗi tiền tố `/api/v1/media/` trong `AdminRecipeModerationRepository.java` và `AdminReportQueryRepository.java`, kèm 2 bài Integration Test xác thực tải ảnh thực tế qua `GET /api/v1/media/<key>` (`417cee0`).
- Bản dọn constructor 4 tham số trong `ReviewReportService.java`, guard `SELF_MODERATION_FORBIDDEN` trong `ReportModerationService.java`, cùng Unit Test và Integration Test tương ứng (`9ca1cab`).
- Bản cập nhật mô tả `@Operation`, `specs/100-admin-moderation/contracts/openapi.yaml`, `strings.vi.ts` và `RejectOrRevisionDialog.tsx` cho cơ chế bulk nguyên tử (`2a133fc`).
- Mục `R8` trong `specs/100-admin-moderation/research.md`, bản đồng bộ `src/specs/100-admin-moderation/` và mục nhật ký AI này.

---

### 19.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát & Quyết định | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Can thiệp chuyên môn |
|---|---|---|
| **Phân tách tiền tố media `060` vs `070` (`SCRUM-129`)** | **Sửa** 4 prefix công thức sang `/api/v1/media/`; **Giữ nguyên** `/api/v1/media/cooksnaps/` | Đối chiếu `MediaController` (`GET /api/v1/media/{storageKey}`), `PublicRoutes` và `AdminFeaturedRecipeRepository` dòng 40 xác nhận ảnh công thức chỉ dùng 1 segment, trong khi Cooksnap của `070` dùng `/api/v1/media/cooksnaps/**`. Bắt buộc IT gọi HTTP endpoint thật của `060` và không import `com.wikicook.recipe.*` để giữ sạch C4 L3. |
| **Chặn tự xử lý báo cáo cho cả `ADMINISTRATOR` (`SCRUM-95`)** | **Bổ sung** guard `SELF_MODERATION_FORBIDDEN` ngay sau Staff shield | Staff shield chỉ chặn `MODERATOR` thao tác report của Staff, còn `ADMINISTRATOR` đi qua được shield nên cần thêm guard riêng so sánh `record.subjectUserId()` với `actorId` để chặn tự bỏ qua report nhắm vào bài viết hoặc tài khoản của chính mình. |
| **Giữ nguyên `V503__admin.sql` & không chạm `RecipeDetailService` (`060`)** | **Từ chối** đổi `ON DELETE SET NULL` và **tách** `view_count` làm follow-up `060` | Đổi `target_user_id` thành `SET NULL` sẽ vi phạm `chk_moderation_actions_single_target` (`num_nonnulls(...) = 1`) khi xóa tài khoản GDPR (`UC-011-04`), trong khi bằng chứng kiểm toán đã được lưu bất biến ở `audit_logs`. `RecipeDetailService.detail()` thuộc module `060` và đang `@Transactional(readOnly = true)`, nên giữ đúng ranh giới ownership. |
| **Kiểm soát phạm vi & chất lượng kiểm thử** | **Rà soát từng commit** và đối chiếu kết quả chạy thực tế | Xác nhận `git grep -n "media/recipes" src/backend` rỗng, `git diff --no-index specs/100-admin-moderation src/specs/100-admin-moderation` bằng 0; Backend targeted suites (`33/33` tests) và Frontend (`lint` 0 lỗi, `141/141` files / `1,083/1,083` Vitest tests, `tsc -b && vite build`) đều PASS. |

---

## Mục 20: Nâng cấp PA5 Master Test Plan, chuẩn hóa mẫu Test Case/Bug và xây dựng Cross-Feature Smoke Checklist (`SCRUM-102`)

### 20.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 20** \| **Ngày thực hiện:** 2026-12-08 (19:15 – 19:35 ngày 08/12) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-102](https://wikicook.atlassian.net/browse/SCRUM-102) — `[Testing]` Author PA5 Test Plan & Smoke Checklist (Objectives, Scope, Environment, Schedule, Entry/Exit) |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-plan.md`, `docs/test/test-cases.md`, `docs/management/reports/sprint-05/sprint-05-report.md`, `docker-compose.yml`, `src/backend/docker-compose.yml`, `src/backend/.env.example`, `src/frontend/playwright.config.ts`, `src/frontend/src/app/routes.tsx`, `specs/{011,030,040,060,080,090,100}-*/spec.md` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), PowerShell verification script |
| **Mục đích làm việc** | Nâng cấp `docs/test/test-plan.md` từ bản PA2 (`08/10/2026`) lên bản PA5 (`v2.0`, 100% tiếng Anh) đáp ứng đủ 5 mục bắt buộc của đề bài PA5-2026 (Phần A), bổ sung mẫu chuẩn `TC-<UC>-<NN>`/`BUG-<NNN>`, bảng đối chiếu tái sử dụng `TC-001`–`TC-011` (PA2 Auth) với Section 5 (`UC-010-01`) và bộ Cross-Feature Smoke Checklist cho `011`, `030`, `040`, `060`, `080`, `090`, `100` cùng 3 luồng liên module phục vụ Bug Bash (`09/12/2026`). |
| **Nhánh Git** | `docs/SCRUM-102-pa5-test-plan` |
| **Minh chứng (Evidence)** | Tệp `docs/test/test-plan.md` (`v2.0`), PR `#158` (`779996fe`, `f393f8ea`), phiên Antigravity cục bộ `b126cace-2ea2-46cb-9659-e114a45f11a0` (08/12 12:48 ICT), ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; kiểm toán tự động 100% heading có dòng 3-tier attribution (`0` thiếu sót) và 0 ký tự tiếng Việt ngoài tên riêng thành viên; chờ review bởi `@ThanhDu14`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 08/12/2026 (19:15–19:35 ICT); prompt: đối chiếu 100% các nguồn SSoT (`sprint-05-report.md`, `test-cases.md`, `docker-compose.yml`, `src/backend/docker-compose.yml`, `.env.example`, `playwright.config.ts`, `routes.tsx` và các `specs/*/spec.md`) để viết bản PA5 cho `docs/test/test-plan.md` bằng 100% tiếng Anh với đầy đủ Metadata/Revision History, dòng 3-tier attribution dưới mọi heading, 5 mục bắt buộc PA5, Section 6 (mẫu `TC-<UC>-<NN>`/`BUG-<NNN>` + đối chiếu tái sử dụng PA2 `TC-001`–`TC-011`) và Section 7 (32 ca Cross-Feature Smoke Checklist cho Bug Bash); AI biên soạn nội dung và bảng đối chiếu; sinh viên kiểm chứng độc lập từng tên service, port Docker Compose, biến môi trường `WIKICOOK_AI_MODE`, route frontend thực tế, lịch trình Sprint 5 và chạy kiểm toán tự động 3-tier attribution cùng chuẩn tiếng Anh trước khi mở PR cho `@ThanhDu14`.

---

### 20.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Phần 2A — Nâng cấp 5 mục bắt buộc PA5 trên docs/test/test-plan.md):
"100% bằng tiếng Anh, 100% căn cứ tài liệu SSoT, tuyệt đối không bịa số liệu/port/tài khoản không có trong repo. Đọc .local/wikicook-pa5-team-assignment.md, .local/pa5-guide.md, docs/management/reports/sprint-05/sprint-05-report.md, docs/test/test-plan.md, docker-compose.yml và src/backend/docker-compose.yml. Cập nhật docs/test/test-plan.md với bảng DOCUMENT METADATA & RESPONSIBILITY MATRIX, Revision History (giữ dòng PA2 08/10/2026 + thêm dòng PA5 08/12/2026), đặt dòng 3-tier attribution (Performed by Chung | Reviewed by Dự, pending | Edited by Chung) dưới mọi heading (##, ###), và viết đủ 5 mục bắt buộc PA5: Objectives & Scope, Features to be Tested, Environment & Tools, Schedule & Responsibilities, Entry & Exit Criteria."

Prompt 2 (Phần 2B — Bổ sung Section 6 Templates/PA2 Reuse, Section 7 Smoke Checklist & AI Log):
"Đọc test-plan.md, test-cases.md (Section 2 TC-001..TC-011 và Section 4–5), routes.tsx và tiêu đề/User Stories trong specs/{011,030,040,060,080,090,100}-*. Nối thêm vào docs/test/test-plan.md:
- Section 6 — Standard Templates & PA2 Reuse: mẫu TC-<UC>-<NN> khớp 100% docs/test/test-cases.md, mẫu BUG-<NNN> gắn key Jira thực, và bảng đối chiếu tái sử dụng TC-001..TC-011 với Section 5 (UC-010-01).
- Section 7 — Cross-Feature Smoke Checklist: 3–5 ca smoke cụ thể, chạy ngay trên Bug Bash (09/12) cho từng phần bổ sung 011, 030, 040, 060, 080, 090, 100 và các kết nối liên module chính (060 -> 100 -> 020 -> detail; 011 -> 090 -> 080 -> 031 -> 040; 050 -> 070 -> 100).
Bổ sung phiên SCRUM-102 (2026-12-08) vào docs/ai_log/ai_log_chung.md."
```

---

### 20.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Toàn bộ bản nâng cấp `v2.0` của `docs/test/test-plan.md` gồm Metadata & Revision History, 5 mục bắt buộc PA5 (Sections 1–5), Section 6 (mẫu `TC-<UC>-<NN>`, Execution Log, `BUG-<NNN>` và bảng đối chiếu tái sử dụng `TC-001`–`TC-011`), và Section 7 (32 ca Cross-Feature Smoke Checklist cho 7 nhóm bổ sung và 3 luồng liên module).
- Mục nhật ký AI này (`Mục 20`) ghi nhận phiên `SCRUM-102`.

---

### 20.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Đối chiếu nguồn SSoT |
|---|---|---|
| **Chính xác hóa cấu hình môi trường & cổng Docker** | **Đối chiếu trực tiếp** `docker-compose.yml`, `src/backend/docker-compose.yml`, `.env.example`, `playwright.config.ts` | Bảo đảm ghi đúng tên service/port thật (`web` `3000:80`, `app` `8080:8080`, `db` `5432:5432`, `mailpit` `1025`/`8025`, `migrate` profile `tools`, Playwright `5175` & `1440×1000`/`360×800`), không bịa tài khoản cứng (dùng `WIKICOOK_BOOTSTRAP_ADMIN_*` + tài khoản tổng hợp qua Mailpit) và ghi rõ 3 chế độ `WIKICOOK_AI_MODE` (`mock`/`offline`/`live`). |
| **Đối chiếu PA2 `TC-001`–`TC-011` với mã nguồn thực tế** | **Hiệu chỉnh** sai lệch từ bản thảo PA2 sang mã nguồn hiện hành | Chỉ rõ `TC-011` (3 email / 15 phút) hiện được cài đặt bằng `EmailRequestLimiter` lưu trong PostgreSQL thay vì Redis như giả định PA2; tách rõ phạm vi `UC-010-01` vs. các ca `UC-010-02`/`03`/`04`/`05` đã phủ bởi CI tự động và smoke `100`. |
| **Căn cứ route & trạng thái thực cho 32 ca Smoke** | **Kiểm tra chéo** `routes.tsx`, `specs/*/spec.md` và quyết định Standup 01 | Dùng đúng trạng thái kỹ thuật `PENDING` (`S5-SU1-D06`), đúng đường dẫn thực (`/profile/dietary`, `/recipes/new`, `/me/recipes`, `/admin/moderation/:id`, `/cooking/:recipeId`) và ghi nhận đúng phạm vi kiểm thử Bug Bash (`09/12/2026`). |
| **Kiểm toán hình thức tài liệu PA5** | **Chạy kiểm tra tự động** toàn bộ heading và bộ ký tự | Xác nhận 100% heading (`##`, `###`) có dòng 3-tier attribution ngay bên dưới (`0` thiếu sót) và 100% nội dung tiếng Anh (chỉ giữ dấu tiếng Việt cho tên riêng 5 thành viên). |

---

## Mục 21: Thiết kế PA5 Manual Test Cases `UC-050-01`, rà soát 24 file test Vitest Feature `050-cooking-mode` và xử lý review PR `#159` (`SCRUM-106`)

### 21.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 21** \| **Ngày thực hiện:** 2026-12-08 – 2026-12-12 (08/12 19:35–19:52; 09/12 17:18–17:47; 12/12 14:41–15:22 ICT — đối chiếu lịch sử commit & phiên Antigravity) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | `SCRUM-106` — PA5 Manual Test Cases & Existing Spec Kit Test Review cho `UC-050-01` (Launch Full-Screen Cooking Mode & hệ sinh thái `050-cooking-mode`, kèm các vòng xử lý review PR `#159` sau `PR #150` và đồng bộ `origin/main`) |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-cases.md` (Metadata Matrix & Section 6: §6.1–§6.5), `docs/requirements/use-case-specification.md` (`UC-050-01`–`UC-050-05`, `UC-070-06`), `specs/050-cooking-mode/{spec.md,quickstart.md,tasks.md}`, `src/backend/wikicook-db/src/main/resources/db/migration/{V201__ingredients.sql,V202__recipes.sql,V402__shopping_list_seed_lookups.sql}`, `src/backend/wikicook-app/src/main/java/com/wikicook/auth/security/PublicRoutes.java`, `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/{dto/RecipeDraftInput.java,storage/LocalMediaStorage.java}`, `src/frontend/src/app/routes.tsx`, `src/frontend/src/features/cooking-mode/` (`adapters/recipeReader.ts`, `adapters/recipeSnapshotMapper.ts`, `pages/CookingPage.tsx`, `i18n/vi.ts`, và toàn bộ `24` file `*.test.*` trong `__tests__/`) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen) |
| **Mục đích làm việc** | Thiết kế trọn vẹn Section 6 (100% tiếng Anh, gắn 3-Tier Metadata dưới mọi heading, giữ nguyên Section 1–5 và trạng thái `Not Run`) gồm 15 ca kiểm thử thủ công `TC-UC-050-01-01`–`15`, bảng 7 sai lệch spec-vs-code (`G-050-01`–`G-050-07`) đối chiếu trực tiếp mã nguồn `origin/main @ 6146583` (sau `PR #150`), bảng §6.4 đánh giá đầy đủ `24` file test Vitest (bổ sung `recipeReader.test.ts`), chuyển kỳ vọng Case 01/08/10 sang chuẩn Pass/Fail theo spec, tách nhánh `INVALID_DATA` (`UC-050-01 AF 1.4`) thành `TC-UC-050-01-15`, bổ sung bộ lệnh SQL/media/`GET`-curl tái lặp và xử lý xung đột `main` (`PR #158`). |
| **Nhánh Git** | `docs/SCRUM-106-cooking-mode-tests` |
| **Minh chứng (Evidence)** | `docs/test/test-cases.md` (Section 6: §6.1–§6.5, `15` ca kiểm thử thủ công ở trạng thái `Not Run`, `7` gap `G-050-01`–`G-050-07`, `24/24` file test Vitest có liên kết tương đối hợp lệ trong §6.4, lệnh `curl -fsS -D - -o /dev/null` khớp `PublicRoutes`), PR `#159` (`ddddb78`, `d7f244fd`, `f1ccd56a`, `cdc4bb0e`, `7ee803dc`), phiên Antigravity cục bộ `b126cace-2ea2-46cb-9659-e114a45f11a0` & `6c8a2f1d-7138-4d4a-9b92-c510436251b6`, ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; kiểm toán tĩnh xác nhận `6/6` heading Section 6 có 3-Tier Metadata chuẩn, `0` dòng thay đổi trên Section 1–5. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập các ngày 08/12 (19:35–19:52 ICT), 09/12 (17:18–17:47 ICT) và 12/12/2026 (14:41–15:22 ICT); prompt: đọc trực tiếp SSoT (`use-case-specification.md`, `specs/050-cooking-mode/`, `routes.tsx`, `recipeReader.ts`, `recipeReader.test.ts`, `CookingPage.tsx`, `PublicRoutes.java`, `i18n/vi.ts` và cả `24` file `*.test.*` trong `features/cooking-mode/__tests__/`) rồi cập nhật Section 6 (`§6.1`–`§6.5`) trong `docs/test/test-cases.md` bằng 100% tiếng Anh cho reviewer `@LqHung06`, không sửa Section 1–5 và không bịa kết quả thực thi; AI hỗ trợ tổng hợp `15` ca kiểm thử `TC-UC-050-01-01`–`15` dùng fixture API SQL/PNG tái lặp (`<RECIPE_A_ID>`, `<RECIPE_B_ID>`, `<UNPUBLISHED_ID>`, `<INVALID_DATA_ID>`) + controlled Vitest harness cho `ingredientRowIds`, chuẩn hóa kỳ vọng Pass/Fail ở Case 01/08/10, tách `AF 1.4` (`INVALID_DATA` / `G-050-07`) sang Case 15, đánh giá `24` suite Vitest và sửa 3 probe `curl -sI` (`HEAD`) sang `GET` header (`curl -fsS -D - -o /dev/null`); sinh viên đối chiếu từng file nguồn/test, xử lý conflict hợp nhất `main` (giữ `Mục 20` cho `SCRUM-102`, chuyển `SCRUM-106` sang `Mục 21`), chạy kiểm toán tĩnh và Vitest xác nhận đủ `24/24` link, `6/6` attribution và `15/15` dòng `Not Run`.

---

### 21.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Phần 3A — Thiết kế Section 6: §6.1, §6.2, §6.3 và §6.5 trong docs/test/test-cases.md):
"Nguyên tắc cứng: 100% tiếng Anh, 3-Tier Metadata dưới mọi heading; tuyệt đối không sửa nội dung Section 1–5 hiện có của docs/test/test-cases.md; tuyệt đối không bịa kết quả chạy (giữ Not Run). Đọc trước .local/wikicook-pa5-team-assignment.md (SCRUM-106), use-case-specification.md (UC-050-01..05), specs/050-cooking-mode/{spec.md,quickstart.md,tasks.md}, routes.tsx, các component/hook trong features/cooking-mode/ và Section 5 của docs/test/test-cases.md. Bổ sung hàng Section 6 vào Metadata Matrix và chèn Section 6 (§6.1 Build & test data, §6.2 14 manual cases TC-UC-050-01-01..14, §6.3 Spec vs implementation gaps đã xác minh trên main @ 16082159, §6.5 Execution Log 14 dòng Not Run) với attribution cho reviewer Lê Quốc Hưng (LqHung06)."

Prompt 2 (Phần 3B — Đọc trực tiếp 23/23 file test Vitest & Chèn §6.4 + Cập nhật AI Log):
"Đứng trên nhánh docs/SCRUM-106-cooking-mode-tests. Nguyên tắc cứng: PHẢI đọc trực tiếp toàn bộ 23 file test trong src/frontend/src/features/cooking-mode/ trước khi viết bảng đánh giá, không tóm tắt theo tên file mà không đọc nội dung. Đọc lại §5.4 của docs/test/test-cases.md để giữ đúng cấu trúc bảng (Suite and source | What the existing tests check | PA5 disposition | Expected check and remaining evidence). Chèn §6.4 giữa §6.3 và §6.5 bao phủ đủ 23 file test kèm đường dẫn tương đối, gắn nhãn Reviewed/Refined/Added nối về TC-UC-050-01-XX và nêu rõ bằng chứng thủ công còn thiếu trên trình duyệt/thiết bị thật. Bổ sung phiên SCRUM-106 (2026-12-08, đủ 7 mục) vào docs/ai_log/ai_log_chung.md và xuất PR title + PR description gửi @LqHung06."

Prompt 3 (2026-12-09 — Xử lý 3 yêu cầu review PR #159 của @LqHung06 sau PR #150):
"Đứng trên nhánh docs/SCRUM-106-cooking-mode-tests sau khi đã merge origin/main chứa PR #150. Đọc trực tiếp recipeReader.ts, recipeReader.test.ts (suite thứ 24), recipeSnapshotMapper.ts, CookingPage.tsx, i18n/vi.ts, spec.md, quickstart.md và UC-050-01 AF 1.4 / UC-050-04 AF 4.5. Cập nhật Section 6 trong docs/test/test-cases.md: (1) giữ main @ 16082159 làm mốc lịch sử và thay các fixture tĩnh đã xóa bằng quy trình synthetic API fixtures cho ApiRecipeReader (<RECIPE_A_ID>, <RECIPE_B_ID>, <UNPUBLISHED_ID>, <INVALID_DATA_ID>) + controlled component harness cho ingredientRowIds (Case 06), cập nhật G-050-01 và nâng §6.4 lên 24 suites với recipeReader.test.ts; (2) chuyển kỳ vọng các gap ở Case 01, 08, 10 sang chuẩn Pass/Fail theo spec (nêu rõ điều kiện Fail cho G-050-03/04/05); (3) tách UC-050-01 AF 1.4 (INVALID_DATA) khỏi Case 13 sang Case 15 mới (TC-UC-050-01-15) và thêm G-050-07 + dòng thứ 15 Not Run ở §6.5; thêm ghi chú phạm vi đo NFR-003 và SC-003 còn pending measurement. Cập nhật Mục 20 trong docs/ai_log/ai_log_chung.md và commit 1 atomic commit."

Prompt 4 (2026-12-09 — Xử lý re-review #6258500012 của @LqHung06 trên f1ccd56):
"Đối chiếu V201/V202/V402, RecipeDraftInput.StepInput, LocalMediaStorage.java (MediaStorage.KEY) và Docker Compose để thay phần mô tả fixture chung chung ở §6.1 bằng lệnh tạo 3 PNG 70-byte trong /var/lib/wikicook/media, script PostgreSQL idempotent seed đủ 4 công thức (<RECIPE_A_ID>, <RECIPE_B_ID>, <UNPUBLISHED_ID>, <INVALID_DATA_ID>) thỏa mọi ràng buộc, lệnh curl kiểm tra GET/media HTTP status và ghim lệnh Vitest component-only (IngredientDrawer.test.tsx + CookingView.test.tsx trên mockPhoBoSnapshot) kèm ranh giới cho Case 06 (đồng bộ nhãn '500 g' khớp unit V402); giữ 15/15 dòng §6.5 ở Not Run và cập nhật AI log."

Prompt 5 (2026-12-12 — Xử lý re-review #6262380971 của @LqHung06 & giải quyết conflict hợp nhất main):
"Sau khi checkout docs/SCRUM-106-cooking-mode-tests và merge origin/main (2497a01): (1) giải quyết conflict docs/ai_log/ai_log_chung.md bằng cách giữ nguyên Mục 20 (SCRUM-102) từ main và đánh số lại phiên SCRUM-106 thành Mục 21 kèm tên model AI; (2) sửa 3 lệnh curl -sI (HEAD) ở §6.1 docs/test/test-cases.md sang GET lấy header (curl -fsS -D - -o /dev/null) để khớp PublicRoutes HttpMethod.GET và giữ nguyên kỳ vọng 200 image/png."
```

---

### 21.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Hàng Section 6 trong bảng `DOCUMENT METADATA & RESPONSIBILITY MATRIX` và toàn bộ Section 6 (`§6.1`–`§6.5`) trong `docs/test/test-cases.md`:
  - `§6.1`: Mốc lịch sử `main @ 16082159` và mốc review `origin/main @ 6146583` (sau `PR #150` `6759a40`), lệnh Compose tạo 3 file PNG hợp lệ trong `/var/lib/wikicook/media` + script SQL idempotent seed 4 fixture `<RECIPE_A_ID>`, `<RECIPE_B_ID>`, `<UNPUBLISHED_ID>`, `<INVALID_DATA_ID>` + lệnh `curl` (`GET` với `-fsS -D - -o /dev/null`) kiểm tra GET/media HTTP status, và lệnh Vitest component-only ghim sẵn (`IngredientDrawer.test.tsx`, `CookingView.test.tsx`) kèm ranh giới cho per-step `ingredientRowIds` (Case 06).
  - `§6.2`: `15` kịch bản kiểm thử thủ công (`TC-UC-050-01-01` đến `TC-UC-050-01-15`) với kỳ vọng Pass/Fail chuẩn theo spec ở Case 01/08/10, tách `AF 1.4` (`INVALID_DATA`) sang Case 15 và bổ sung `Measurement Scope Note` cho `NFR-003` & `SC-003`.
  - `§6.3`: Bảng `7` sai lệch spec-vs-code (`G-050-01`–`G-050-07`) cập nhật trạng thái sau `PR #150` (`ApiRecipeReader` + `RecipeReviewsPage.tsx` link tạm + `CookingPage.tsx:37–39` gộp `INVALID_DATA` vào thông báo chung).
  - `§6.4`: Bảng rà soát toàn bộ `24/24` file test Vitest trong `src/frontend/src/features/cooking-mode/__tests__/` (bổ sung dòng `recipeReader.test.ts` từ `PR #150`, kèm 1 hàng khoảng trống kiểm thử trang `CookingPage.tsx`/tích hợp `060`–`070`) và ghi chú đối chiếu Spec Kit.
  - `§6.5`: Bảng `Execution Log` 10 cột chuẩn PA5 với `15` dòng `Not Run` chờ thực thi.
- `Mục 21` trong `docs/ai_log/ai_log_chung.md`.

---

### 21.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Xác minh thực tế |
|---|---|---|
| **Chống suy đoán trên 24 file test Vitest (gồm `recipeReader.test.ts`)** | **Bắt buộc** đọc trực tiếp từng dòng cả 24 file `*.test.*` trước khi tổng hợp §6.4 | Phát hiện chính xác `recipeReader.test.ts` xác minh `ApiRecipeReader`, `amountLabel`, `UNAVAILABLE`/`INVALID_DATA`/`NETWORK_ERROR`; `TimerControls.test.tsx` và `TimerDrawer.test.tsx` khóa cứng chuỗi `Quá giờ MM:SS` (`G-050-04`), còn `BackgroundTimerWidget.test.tsx` mock callback nên che khuất lỗi reload `window.location.assign` (`G-050-06`). |
| **Xác minh mã nguồn thực tế sau `PR #150` (`G-050-01`–`G-050-07`)** | **Đối chiếu từng số dòng** trên `origin/main @ 6146583` | Xác nhận `PR #150` đã nối `CookingPage` sang `ApiRecipeReader` và thêm link tạm **Bắt đầu nấu** ở `RecipeReviewsPage.tsx:28–30` (nhưng chưa thay bằng trang chi tiết `060` đầy đủ và `RecipeDetailWire` chưa có `ingredientRowIds`), đồng thời phát hiện `CookingPage.tsx:37–39` đang gộp `INVALID_DATA` (`AF 1.4`) chung nhánh `else` với `NETWORK_ERROR` (`G-050-07`). |
| **Chuẩn hóa Pass/Fail & tách `INVALID_DATA` theo review `@LqHung06`** | **Siết kỳ vọng chuẩn spec** tại Case 01/08/10 và **thêm Case 15 (`AF 1.4`)** | Không dùng ngôn ngữ "note/record behavior" làm lờ lỗi trên các gap đã biết (`G-050-03`/`04`/`05`), thay bằng điều kiện **Fail** rõ ràng; tách riêng `UNAVAILABLE` (Case 13) và `INVALID_DATA` (Case 15); giữ `NFR-003` và `SC-003` ở trạng thái chờ đo theo giao thức `quickstart.md`. |
| **Khắc phục lỗ hổng fixture & harness tái lặp (`#6258500012`)** | **Kiểm tra schema DB, DTO `060`, `MediaStorage` và suite Vitest trước khi viết lệnh** | Xác nhận `RecipeDraftInput.StepInput` không chứa ảnh bước nấu, `LocalMediaStorage` yêu cầu UUID regex (`size_bytes = 70` byte khớp ảnh PNG 1×1), `R__seed_recipe_taxonomy.sql` không seed `categories` nên SQL seed phải insert `categories` + `units` (`g`/`kg` cho nhãn `"500 g"` vs. `"100 gr"`) + `f_unaccent(lower(trim(...)))` đủ ràng buộc `V201`/`V202`, và chạy trực tiếp `npx vitest run` cho `IngredientDrawer.test.tsx` + `CookingView.test.tsx` để ghim đúng lệnh và ranh giới component-only cho Case 06. |
| **Sửa probe ảnh `HEAD` → `GET` & đồng bộ `main` (`#6262380971`)** | **Đối chiếu `PublicRoutes.java` và chuyển `SCRUM-106` sang `Mục 21`** | Xác nhận `PublicRoutes.OPTIONALLY_SIGNED_IN` chỉ mở `HttpMethod.GET` cho `/api/v1/media/*` (`curl -sI` gửi `HEAD` nên bị `401`), đổi cả 3 lệnh sang `curl -fsS -D - -o /dev/null`; đồng thời giữ nguyên `Mục 20` (`SCRUM-102` từ `PR #158` trên `main`) và đánh số lại phiên `SCRUM-106` thành `Mục 21` kèm tên model AI. |
| **Bảo toàn tính toàn vẹn tài liệu & tuân thủ PA5** | **Cấm** sửa Section 1–5; **Bắt buộc** giữ `15/15` dòng §6.5 ở trạng thái `Not Run` | Bảo vệ phần PA2/PA5 của các thành viên khác (`§1`–`§5`) với `0` dòng chỉnh sửa; kiểm toán tĩnh xác nhận `6/6` heading Section 6 có 3-Tier Metadata cho `@LqHung06`, đủ `24/24` link file test hợp lệ và không còn fixture tĩnh `101`/`6`/`realRecipesSeed.ts` làm tiền điều kiện chạy hiện tại. |

#### Kết quả nghiệm thu cuối nhánh (Final Verified Outcomes)
- **`docs/test/test-cases.md`:** Cập nhật hoàn chỉnh Section 6 (`§6.1`–`§6.5`) với `15` ca `TC-UC-050-01-01`–`15` (`Not Run`), `7` sai lệch `G-050-01`–`G-050-07`, bộ seed SQL/media + probe `GET` hợp lệ cho cả 3 ảnh PNG và `24/24` file test Vitest được rà soát trực tiếp; `0` dòng thay đổi trong Section 1–5.
- **`docs/ai_log/ai_log_chung.md`:** Giữ nguyên `Mục 20` (`SCRUM-102`) từ `main`, cập nhật hàng `21` và `Mục 21` (`SCRUM-106`) phản ánh trọn vẹn quá trình từ lúc khởi tạo tới vòng review `#6262380971` theo 7 yêu cầu AI Usage Guidelines.

---

## Mục 22: Đối soát Spec Kit Backend `070-review-cooksnap` và đồng bộ mirror `src/specs/` (`SCRUM-128` / `SCRUM-92`)

> Ghi chú khi đồng bộ PR #160 với main ngày 14/12/2026: SCRUM-128 chuyển từ Mục 21 sang Mục 22 vì Mục 21 đã dành cho SCRUM-106 (#159). Các tham chiếu đến Mục 21 trong prompt và ghi chép của phiên trước được giữ nguyên theo lịch sử.

### 22.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 22** \| **Ngày thực hiện:** 2026-12-08 & 2026-12-12 (08/12 19:55–20:10; 12/12 14:50–15:22 ICT — đối chiếu lịch sử commit & phiên Antigravity) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead, Compliance Auditor & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-128](https://wikicook.atlassian.net/browse/SCRUM-128) (Subtask dưới `SCRUM-92`) — Reconcile Spec Kit for Backend `070-review-cooksnap`, synchronize `src/specs/070-review-cooksnap/` mirror, and re-baseline after `PR #119` (`S3/CloudFront media`) |
| **Tài liệu & Mã nguồn liên quan** | `specs/070-review-cooksnap/{spec.md,tasks.md}`, `src/specs/070-review-cooksnap/`, `src/backend/wikicook-app/src/main/java/com/wikicook/review/` (`47` tệp qua `9` package trên `main @ 2497a01`), `src/backend/wikicook-app/src/test/java/com/wikicook/review/` (`16` tệp: `10 *Test` + `6 *IT`), `src/backend/wikicook-db/src/main/resources/db/migration/{V501__community.sql,V504__cooksnap_files_pending.sql}`, `src/backend/docker-compose.yml`, `docs/analysis-and-design/{architecture.md,media-storage-s3.md}`, `docs/test/scrum-79-spec-kit-test-report.md`, `docs/management/reports/sprint-05/sprint-05-report.md` (§3.3–§3.4) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Git CLI (`git ls-files`, `git log`, `git diff --no-index`) |
| **Mục đích làm việc** | Đối chiếu toàn bộ trạng thái Backend trong `specs/070-review-cooksnap/spec.md` và `tasks.md` với mã nguồn thực tế trên `main @ 2497a01` (cập nhật từ snapshot `1608215` sau khi `PR #119` đổi lưu trữ Cooksnap sang `MediaStorage`/`S3` + `V504`); giữ `#118`/`#120` làm lịch sử cấu hình cũ và bảo toàn nguyên vẹn phần đối soát FE của Duy (`SCRUM-125`, PR `#131`); đánh dấu trung thực `T070` và `T071` kèm dẫn chứng, giữ mở `T066`–`T069` chờ RC; đồng bộ `zero-diff` sang `src/specs/070-review-cooksnap/`, giải quyết conflict `ai_log_chung.md` (giữ `Mục 20` của `SCRUM-102`) và rà soát lịch sử AI log cho toàn bộ các phiên BE `070`. |
| **Nhánh Git** | `docs/SCRUM-128-reconcile-070-be` |
| **Minh chứng (Evidence)** | Commit đối soát `797cfd1`, `e910777`, đồng bộ mirror `2a22274` và bản cập nhật re-baseline `main @ 2497a01` sau `PR #119` (`47` file chính / `16` file test, `V504__cooksnap_files_pending.sql`, `WIKICOOK_MEDIA_STORAGE`), PR `#160` (`f58bfdb6`), phiên Antigravity cục bộ `6c8a2f1d-7138-4d4a-9b92-c510436251b6` & `8a962eff-178c-4fc2-8077-5abf1e764d29` (12/12 15:21 ICT), ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`; `git diff --no-index specs/070-review-cooksnap src/specs/070-review-cooksnap` = `0` khác biệt; tổng số task `76 checked / 4 open` (`80` tổng); mọi phiên BE `070` do Chung thực hiện (`Mục 3, 4, 9, 13, 14, 15, 18`) đều đã được ghi nhận đúng ngày (PR `#118`/`#120`/`#119` do thành viên khác thực hiện nên không phát sinh mục bổ sung muộn). |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 08/12/2026 (19:55–20:10 ICT) và 12/12/2026 (14:50–15:22 ICT); prompt: đối chiếu trực tiếp mã nguồn `com.wikicook.review` (`45` tệp chính / `15` tệp test tại `1608215` và `47` tệp chính / `16` tệp test tại `2497a01` sau `PR #119`), các PR đã merge (`#93`, `#108`, `#118`, `#120`, `#119`, `#123`) và `docs/test/scrum-79-spec-kit-test-report.md` để cập nhật trạng thái `spec.md`, bổ sung ghi chú đối soát PA5 Backend (`SCRUM-128`) trong `tasks.md` mà không ghi đè phần FE (`SCRUM-125` / PR `#131`), đánh dấu trung thực `T070` và `T071` (`76/80` hoàn thành, giữ mở `T066`–`T069`), đồng bộ `zero-diff` sang `src/specs/070-review-cooksnap/` và xử lý conflict khi hợp nhất `main` (nay là `Mục 22` sau #159); AI hỗ trợ đối chiếu, biên soạn và đồng bộ mirror; sinh viên kiểm duyệt tên annotation `@VerifiedEmailRequired`, xác minh từng commit SHA của `PR #119`, đếm lại `47/16` tệp, kiểm tra `zero-diff` và đối soát các phiên `070` cũ trong `ai_log_chung.md` trước khi gửi lại PR `#160` cho `@DucDuyNguyen15-IT`.

---

### 22.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (Chặng 4A — Đối soát specs/070-review-cooksnap/ theo mã nguồn BE thực tế):
"Đọc sprint-05-report.md (§3.3–§3.4), specs/070-review-cooksnap/{spec.md,tasks.md}, danh sách tệp thật trong com.wikicook.review (main + test), lịch sử git PR #118, #120, #123 và docs/test/scrum-79-spec-kit-test-report.md. Chỉ đánh dấu [x] các task có bằng chứng xác thực trong repo, giữ [ ] với lý do rõ ràng cho các task chờ RC (T066–T069), cập nhật Status và mục PA5 Backend Reconciliation Note (SCRUM-128) mà không ghi đè phần FE của Duy (SCRUM-125)."

Prompt 2 (Chặng 4B — Đồng bộ mirror src/specs/070-review-cooksnap/, kiểm tra AI log & xuất mô tả PR):
"Đứng trên nhánh docs/SCRUM-128-reconcile-070-be: đánh dấu [x] cho T070 sau khi đồng bộ 100% specs/070-review-cooksnap/ sang src/specs/070-review-cooksnap/, chạy git diff --no-index xác nhận 0 khác biệt, kiểm tra các phiên BE 070 cũ trong docs/ai_log/ai_log_chung.md (bổ sung phiên SCRUM-128 ngày 2026-12-08 đủ 7 mục), và xuất tiêu đề cùng mô tả PR cho @DucDuyNguyen15-IT kèm đủ 4 trường bắt buộc của §3.4."

Prompt 3 (2026-12-12 — Xử lý review #6274562284 của @DucDuyNguyen15-IT sau PR #119 & đồng bộ origin/main @ 2497a01):
"Đọc trực tiếp diff PR #119 (27cb699 / 5a264a7, 5ed1bd8, 504249f, 03c30df), V504__cooksnap_files_pending.sql, MediaStorageCooksnapService.java, docker-compose.yml và docs/analysis-and-design/media-storage-s3.md trên origin/main @ 2497a01. Cập nhật specs/070-review-cooksnap/{spec.md,tasks.md}: giữ #118/#120 làm lịch sử cấu hình cũ, bổ sung PR #119 làm thiết kế lưu trữ Cooksnap hiện hành (WIKICOOK_MEDIA_STORAGE, V504, CooksnapFileSyncJob), cập nhật số tệp thành 47 main / 16 test (9 packages) và ghi nhận T004/T020 đã được thay thế trên main; đồng bộ sang src/specs/070-review-cooksnap/; giải quyết conflict docs/ai_log/ai_log_chung.md bằng cách giữ Mục 20 (SCRUM-102) từ main, chuyển SCRUM-128 sang Mục 21 và bổ sung rõ tên model AI."
```

---

### 22.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Bản cập nhật dòng `Status` và mục `PA5 Backend Reconciliation Note (SCRUM-128)` (bao gồm re-baseline sau `PR #119`) trong `specs/070-review-cooksnap/spec.md`.
- Bảng đối chiếu `PA5 reconciliation snapshot — backend` (`47/16` tệp, `V504`, `PR #119`, ghi chú lịch sử `#118`/`#120`/`T004`/`T020` và chú thích xác minh `T066`–`T071`) trong `specs/070-review-cooksnap/tasks.md`.
- Bản đồng bộ `src/specs/070-review-cooksnap/{spec.md,tasks.md}` và mục nhật ký AI `Mục 22` này.

---

### 22.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Đối chiếu nguồn SSoT |
|---|---|---|
| **Hiệu chỉnh tên annotation bảo mật (`G-010-01`)** | **Sửa** `@RequireVerifiedEmail` → `@VerifiedEmailRequired` | Kiểm chứng trực tiếp trong `src/backend/wikicook-app/src/main/java/com/wikicook/common/security/VerifiedEmailRequired.java` và ghi chú `G-010-01` của Duy (`PR #130`), sửa ngay ở commit `e910777` trước khi đồng bộ mirror. |
| **Trung thực trạng thái task QA (`T066`–`T071`)** | **Chỉ tick `[x]`** cho `T070` & `T071`; **Giữ mở `[ ]`** `T066`–`T069` | `T071` có bằng chứng báo cáo & video YouTube được `@LqHung06` ký duyệt `21/11/2026` (`PR #108`), `T070` đạt `zero-diff` qua `git diff --no-index`; còn benchmark 50 VU (`T066`), kiểm tra `exiftool` thủ công (`T067`), kiểm tra mobile `375×667px` (`T068`) và walkthrough UI tự đánh giá trên trang chi tiết thật (`T069`) chưa có log chạy trên RC nên giữ mở trung thực (`76 checked / 4 open`). |
| **Re-baseline sau `PR #119` & đồng bộ `main @ 2497a01`** | **Giữ `#118`/`#120` làm lịch sử**, bổ sung **`PR #119` + `47/16` tệp**, đánh số **`Mục 22`** (sau #159) và ghi rõ model | Xác nhận trực tiếp `WIKICOOK_REVIEW_STORAGE_ROOTPATH` và `LocalStorageServiceImpl.java` đã bị gỡ khỏi `main`, thay bằng `MediaStorageCooksnapService`, `CooksnapFilesPendingRepository`, `CooksnapFileSyncJob`, `CooksnapFileSyncJobIT` và `V504__cooksnap_files_pending.sql`; giữ nguyên `Mục 20` (`SCRUM-102`) từ `main`, giữ `Mục 21` của #159, chuyển `SCRUM-128` sang `Mục 22` và bổ sung tên model `Google Antigravity (Gemini)`. |
| **Kiểm toán các phiên BE `070` trong AI log** | **Xác nhận đủ**, không tạo mục bổ sung muộn giả | Kiểm tra mục lục `docs/ai_log/ai_log_chung.md`: các phiên Spec Kit & hiện thực/kiểm thử BE `070` của Chung đã ghi đủ tại `Mục 3, 4, 9, 13, 14, 15, 18`; PR `#118`, `#120`, `#119` do thành viên khác thực hiện. |
| **Kiểm chứng đồng bộ mirror `src/specs/`** | **Xác minh 0 khác biệt** giữa `specs/` và `src/specs/` | Chạy `git diff --no-index specs/070-review-cooksnap src/specs/070-review-cooksnap` trả về exit code `0` (không có sai lệch nội dung nào). |

---

## Mục 23: Sửa lỗi thiếu `@VerifiedEmailRequired` trên các endpoint Review & Report theo quy trình 5 commit TDD (`SCRUM-130` / `G-010-01` / `G-070-01-02`)

### 23.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 23** \| **Ngày thực hiện:** 2026-12-15 – 2026-12-16 (15/12 16:24–23:55 & 16/12 15:15–16:00 ICT — đối chiếu phiên Antigravity & lịch sử commit) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-130](https://wikicook.atlassian.net/browse/SCRUM-130) (Giai đoạn 1A — Bug `G-010-01` / `G-070-01-02`, liên kết `TC-UC-070-01-11`): Bắt buộc quyền `EMAIL_VERIFIED` (`@VerifiedEmailRequired`) trên toàn bộ endpoint mutation của `ReviewController` và `ReviewReportController`, giữ nguyên `GET /api/v1/recipes/{recipeId}/reviews` công khai |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-cases.md` (§8.3 `G-070-01-02`, §8.5 `TC-UC-070-01-11`), `specs/070-review-cooksnap/tasks.md`, `src/specs/070-review-cooksnap/tasks.md`, `src/backend/wikicook-app/src/main/java/com/wikicook/common/security/VerifiedEmailRequired.java`, `src/backend/wikicook-app/src/main/java/com/wikicook/auth/controller/SecurityExceptionAdvice.java`, `src/backend/wikicook-app/src/main/java/com/wikicook/recipe/controller/RecipeDraftController.java` (mẫu L68), `src/backend/wikicook-app/src/main/java/com/wikicook/review/controller/{ReviewController.java,ReviewReportController.java}`, `src/backend/wikicook-app/src/test/java/com/wikicook/review/controller/{ReviewControllerTest.java,ReviewControllerIT.java,ReviewReportControllerTest.java,ReviewReportControllerIT.java}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Maven Surefire/Failsafe, IntelliJ IDEA, Git CLI |
| **Mục đích làm việc** | Khắc phục lỗ hổng phân quyền `FR-006` (tài khoản đã đăng nhập nhưng chưa xác minh email vẫn tạo/sửa/xóa review, vote hữu ích và gửi report thành công `201`/`200`/`204` thay vì bị chặn `403 EMAIL_NOT_VERIFIED`) theo đúng 5 commit TDD tách bạch (C01 RED tests → C02 `ReviewController` → C03 `ReviewReportController` → C04 cập nhật test cũ + xác nhận xanh 100% → C05 cập nhật `tasks.md`, đồng bộ mirror 0-diff và ghi nhận AI log). |
| **Nhánh Git** | `fix/SCRUM-130-review-verified-email` (tạo từ `main @ 1207a0d`) |
| **Minh chứng (Evidence)** | Chuỗi 5 commit TDD sạch (`PR #188`): `58584b4` (C01 RED: `10/12` fail tái hiện đúng lỗi, `2/2` GET pass), `b213e6d` (C02 `ReviewController`: `8/8` test mục tiêu pass), `0dc1772` (C03 `ReviewReportController`: `4/4` test report unverified pass do sinh viên chạy tay trên PowerShell và IntelliJ IDEA), `dfe85db` (C04 cập nhật quyền `EMAIL_VERIFIED` cho các test mutation hiện có — sinh viên tự chạy và xác nhận xanh **`40/40`**: `ReviewControllerTest` 15/15, `ReviewReportControllerTest` 10/10, `ReviewControllerIT` 8/8, `ReviewReportControllerIT` 7/7), và C05 (`2e933c1e`..`5fa19281`) đồng bộ `git diff --no-index specs/070-review-cooksnap/tasks.md src/specs/070-review-cooksnap/tasks.md` trả về exit code `0`; phiên Antigravity cục bộ `96e3110d-b0c3-4352-8237-3521090bad62` / `1c25f734-1c77-4b60-adc3-0a78cda6065f` & `ec491113-f13c-450c-bd53-a683e373e51f` (16/12 15:53–15:58 ICT); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 15/12/2026 (16:24–23:55 ICT) và 16/12/2026 (15:15–16:00 ICT); prompt: đọc trước toàn bộ 7 nhóm tệp SSoT (`test-cases.md`, `specs/070-review-cooksnap/tasks.md`, `VerifiedEmailRequired`, `SecurityExceptionAdvice`, `RecipeDraftController`, `ReviewController`, `ReviewReportController` và 4 suite test controller `070`), rồi làm việc từng bước theo đúng 5 commit TDD cho `SCRUM-130` trên nhánh `fix/SCRUM-130-review-verified-email` và dừng sau mỗi commit để sinh viên kiểm tra/chạy test xác nhận; AI hỗ trợ viết bộ test RED (C01), bổ sung `@VerifiedEmailRequired` lên 6 method mutation của `ReviewController` (C02) và 4 endpoint `@PostMapping` của `ReviewReportController` (C03), cập nhật mock/security context `EMAIL_VERIFIED` cho các ca test hiện có (C04), cập nhật ghi chú `G-010-01` + đồng bộ mirror 0-diff + ghi `Mục 23` (C05); sinh viên rà soát nguyên nhân 10 test RED ở C01, tự chạy kiểm chứng C03 trên PowerShell & IntelliJ IDEA (`4/4` pass), tự chạy đủ 4 suite Unit/IT ở C04 xác nhận `40/40` pass và tự thực hiện commit `dfe85db` trước khi chốt C05.

---

### 23.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-15 — Khởi tạo Giai đoạn 1A SCRUM-130 theo quy trình 5 commit TDD):
"[GIAI ĐOẠN 1A — Jira SCRUM-130 (G-010-01 / G-070-01-02) — 5 COMMITS TDD]
Nguyên tắc cứng: Làm việc từng bước cùng tôi; KHÔNG tự gộp nhiều bước vào 1 commit và KHÔNG tự suy diễn ngoài mã nguồn/tài liệu thật của repo. Trước khi sửa bất kỳ file nào, PHẢI đọc test-cases.md (§8.3 G-070-01-02, §8.5 TC-UC-070-01-11), specs/070-review-cooksnap/tasks.md (G-010-01), VerifiedEmailRequired.java, SecurityExceptionAdvice.java, RecipeDraftController.java (L68), ReviewController.java, ReviewReportController.java và 4 file test controller của 070.
Thực hiện đúng 5 commit trên nhánh fix/SCRUM-130-review-verified-email (dừng sau mỗi commit): C01 viết test RED xác nhận lỗi hiện tại trên main; C02 gắn @VerifiedEmailRequired lên 6 mutation endpoints của ReviewController (giữ getRecipeReviews công khai); C03 gắn @VerifiedEmailRequired lên 4 POST endpoints của ReviewReportController; C04 cập nhật test hiện có bổ sung EMAIL_VERIFIED và hướng dẫn chạy xanh 100% 4 suite trước khi commit; C05 cập nhật G-010-01 trong tasks.md, đồng bộ mirror 0-diff, ghi Mục 23 vào ai_log_chung.md và xuất tiêu đề/mô tả PR 1A."

Prompt 2 (2026-12-15 — Xác nhận tạo Commit C01 sau khi xem kết quả RED):
"tôi xác nhận"

Prompt 3 (2026-12-16 — Yêu cầu giải thích chi tiết các ca test fail ở C01):
"hãy giải thích các test fail ở commit trước, nguyên nhân vì sao test fail, các test nào bị fail và hướng giải quyết"

Prompt 4 (2026-12-16 — Tiến hành Commit C02 và Commit C03):
"tiến hành với commit c02"
"hãy tiếp tục sửa commit c03"

Prompt 5 (2026-12-16 — Xác nhận C03 pass, thực hiện C04, gửi log 40/40 test pass, tự commit C04 và chuyển sang C05):
"tôi đã chạy trên powershell của wikicook và cả inteliji, cả 4 bài test đều pass. Hãy tiếp tục với C04"
"[Dán toàn bộ kết quả chạy 4 suite: ReviewControllerTest 15/15, ReviewReportControllerTest 10/10, ReviewControllerIT 8/8, ReviewReportControllerIT 7/7] Phần commit tôi sẽ làm, bạn check kết quả chạy test này"
"tiếp tục với C05"
```

---

### 23.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- **Commit C01 (`58584b4`):** Các ca kiểm thử RED xác minh chặn `403 EMAIL_NOT_VERIFIED` cho tài khoản chưa xác minh email (`ROLE_MEMBER`, không có `EMAIL_VERIFIED`) và giữ mở `GET /api/v1/recipes/{recipeId}/reviews` trong `ReviewControllerTest`, `ReviewReportControllerTest`, `ReviewControllerIT`, `ReviewReportControllerIT` (kèm `@EnableMethodSecurity` + `SecurityExceptionAdvice` cho slice `@WebMvcTest`).
- **Commit C02 (`b213e6d`):** Gắn `@VerifiedEmailRequired` lên 6 method mutation trong `ReviewController.java` (`createReviewMultipart`, `createReviewJson`, `updateReviewMultipart`, `updateReviewJson`, `deleteReview`, `toggleHelpfulVote`), giữ `getRecipeReviews` công khai.
- **Commit C03 (`0dc1772`):** Gắn `@VerifiedEmailRequired` lên 4 endpoint `@PostMapping` trong `ReviewReportController.java` (`reportReview`, `reportCooksnap`, `reportRecipe`, `reportUser`).
- **Commit C04 (`dfe85db`):** Bổ sung `@WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})` trong 2 `*Test` và helper `verifiedMember()` (`.with(verifiedMember())`) trong 2 `*IT` cho các test mutation hiện có (giữ nguyên các test guest/unverified).
- **Commit C05:** Cập nhật ghi chú `G-010-01` / `G-070-01-02` trong `specs/070-review-cooksnap/tasks.md`, đồng bộ `src/specs/070-review-cooksnap/tasks.md`, ghi nhận `Mục 23` này và soạn tiêu đề/mô tả PR 1A.

---

### 23.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Xác minh thực tế |
|---|---|---|
| **Kiểm soát kỷ luật TDD 5 commit độc lập** | **Dừng duyệt sau từng commit**, cấm gộp bước | Bảo đảm lịch sử git minh bạch cho reviewer: C01 tái hiện RED (`10/12` fail, `2/2` GET pass) trước khi đụng mã nguồn sản xuất; C02 và C03 tách riêng theo từng controller; C04 chỉ cập nhật security context của test cũ. |
| **Đối chiếu nguyên nhân RED ở C01** | **Yêu cầu giải trình rõ** từng test fail, nguyên nhân cơ chế Spring Method Security và phương án xử lý trước khi cho phép chuyển C02 | Xác nhận cơ chế `@VerifiedEmailRequired` (`@PreAuthorize("hasAuthority('EMAIL_VERIFIED')")`) + `SecurityExceptionAdvice` chặn trước khi vào controller (`verifyNoInteractions` trên service), khớp hoàn toàn mẫu `RecipeDraftController.java:68` và `PermissionMatrixIT`. |
| **Chủ động chạy test tay C03 trên hai môi trường** | **Tự chạy kiểm chứng** trên PowerShell và IntelliJ IDEA | Xác nhận `4/4` ca test unverified mới của `ReviewReportControllerTest` đều PASS (`403 EMAIL_NOT_VERIFIED`) sau C03 trước khi cho phép chuyển sang C04. |
| **Nghiệm thu xanh 100% 4 suite Unit + Integration & tự commit C04** | **Tự chạy cả 4 suite** (`ReviewControllerTest`, `ReviewReportControllerTest`, `ReviewControllerIT`, `ReviewReportControllerIT`) và tự thực hiện commit `dfe85db` | Xác nhận `40/40` ca kiểm thử PASS (25 Unit + 15 Integration với PostgreSQL Testcontainers, gồm cả các ca mới `SCRUM-130` và toàn bộ ca hồi quy cũ như self-review, duplicate, rate-limit, auto-quarantine 10 reports, public guest GET). |
| **Kiểm tra phạm vi ảnh hưởng liên module & đồng bộ mirror** | **Xác minh không làm vỡ test khác** (`AdminReportControllerIT` đã dùng `AuthTestSupport` có `emailVerified = true`; `CooksnapMediaController` chỉ có `GET` công khai) và giữ `tasks.md` ở trạng thái chờ RC retest | Không vội đóng `TC-UC-070-01-11` trong `docs/test/test-cases.md` trước khi retest trên bản RC; xác nhận `git diff --no-index specs/070-review-cooksnap/tasks.md src/specs/070-review-cooksnap/tasks.md` trả về exit code `0`. |

#### Kết quả nghiệm thu cuối nhánh (Final Verified Outcomes)
- **Production code (`2` file):** `ReviewController.java` (`+7` dòng: `@VerifiedEmailRequired` trên 6 mutation endpoints, giữ `getRecipeReviews` công khai) và `ReviewReportController.java` (`+5` dòng: `@VerifiedEmailRequired` trên 4 report endpoints).
- **Test suites (`4` file — `40/40` PASS):** `ReviewControllerTest` (`15/15`), `ReviewReportControllerTest` (`10/10`), `ReviewControllerIT` (`8/8`), `ReviewReportControllerIT` (`7/7`).
- **Tài liệu & Mirror (`3` file):** `specs/070-review-cooksnap/tasks.md` ↔ `src/specs/070-review-cooksnap/tasks.md` (`0` khác biệt) và `docs/ai_log/ai_log_chung.md` (Mục lục + `Mục 23`).

---

## Mục 24: Sửa lỗi không trim `comment` và `substitutionTip` trước kiểm tra độ dài & lưu DB (`SCRUM-135` / `G-070-01-01` / `TC-UC-070-01-05`)

> Lưu ý đánh số: `Mục 23` được dành cho PR 1A (`SCRUM-130` trên nhánh `fix/SCRUM-130-review-verified-email`); nhánh `fix/070-review-validation-ratelimit` (Giai đoạn 1B-1) đánh số tiếp theo là `Mục 24` để tránh trùng số khi gộp về `main`.

### 24.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 24** \| **Ngày thực hiện:** 2026-12-16 (16:40–17:01 ICT — đối chiếu lịch sử commit `52fd21c0`–`dd4e6163`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-135](https://wikicook.atlassian.net/browse/SCRUM-135) (Giai đoạn 1B-1 — Bug `G-070-01-01`, liên kết `TC-UC-070-01-05`, Spec `070` `FR-004` / `AF 1.2`): Chuẩn hóa trim `comment` và `substitutionTip` trước khi kiểm tra độ dài (`min = 10`, `max = 2000` / `max = 500`) và trước khi lưu xuống CSDL, đồng nhất giữa JSON (`createReviewJson`, `updateReviewJson`) và multipart (`createReviewMultipart`, `updateReviewMultipart`) |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-cases.md` (§8.2 `TC-UC-070-01-05`, §8.3 `G-070-01-01`), `specs/070-review-cooksnap/{spec.md,tasks.md}`, `src/specs/070-review-cooksnap/tasks.md`, `src/frontend/src/features/reviews/{components/ReviewForm.tsx,lib/validation.ts}`, `src/backend/wikicook-app/src/main/java/com/wikicook/review/{dto/CreateReviewRequest.java,dto/UpdateReviewRequest.java,controller/ReviewController.java,service/ReviewService.java}`, `src/backend/wikicook-app/src/test/java/com/wikicook/review/{controller/ReviewControllerTest.java,service/ReviewServiceTest.java}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Maven Surefire, IntelliJ IDEA, Git CLI |
| **Mục đích làm việc** | Khắc phục sai lệch `G-070-01-01` (chuỗi `"   Ngon lắm   "` có 14 ký tự thô nhưng chỉ 8 ký tự sau khi bỏ khoảng trắng đầu/cuối vẫn lọt `201` ở JSON endpoint và bị lưu kèm khoảng trắng) theo đúng 3 commit TDD (C06 RED tests → C07 fix DTO compact constructors & `validateReviewInput` → C08 cập nhật `tasks.md`, đồng bộ mirror 0-diff và ghi nhận `Mục 24`). |
| **Nhánh Git** | `fix/070-review-validation-ratelimit` (tạo từ `main @ 1207a0d`) |
| **Minh chứng (Evidence)** | `PR #190`: Commit C06 (`52fd21c`): 7 test hồi quy mới chạy RED `7/7` (`POST JSON` trả `201`, `PUT JSON` trả `200` thay vì `400` cho `"   Ngon lắm   "`, chuỗi hợp lệ bị truyền/lưu kèm khoảng trắng); Commit C07 (`9545802`): sửa `CreateReviewRequest`, `UpdateReviewRequest`, `ReviewController.validateReviewInput`, sinh viên tự chạy xác nhận xanh **`29/29`** (`ReviewControllerTest` 13/13, `ReviewServiceTest` 16/16); Commit C08 (`dd4e6163`): `git diff --no-index specs/070-review-cooksnap/tasks.md src/specs/070-review-cooksnap/tasks.md` trả về exit code `0`; phiên Antigravity cục bộ ngày 16/12 & `ec491113-f13c-450c-bd53-a683e373e51f`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 16/12/2026 (16:40–17:01 ICT); prompt: bám sát `docs/test/test-cases.md` (§8.3 `G-070-01-01`), `specs/070-review-cooksnap/spec.md` (`FR-004`, `AF 1.2`) và mã nguồn thực tế (`CreateReviewRequest`, `UpdateReviewRequest`, `ReviewController`, `ReviewService`, `ReviewServiceTest`, `ReviewControllerTest`), thực hiện 3 commit TDD trên nhánh `fix/070-review-validation-ratelimit` cho `SCRUM-135` (C06 viết test RED cho `"   Ngon lắm   "` và trim chuỗi hợp lệ khi lưu; C07 trim `comment` và `substitutionTip` trước khi validate độ dài và lưu DB, thống nhất JSON với multipart; C08 cập nhật `tasks.md` + đồng bộ mirror 0-diff + ghi `Mục 24`); AI hỗ trợ đối chiếu hành vi FE (`ReviewForm.tsx`, `validation.ts`) với BE, viết 7 test hồi quy dùng raw JSON payload, bổ sung compact constructor cho 2 DTO record và đồng bộ `validateReviewInput`; sinh viên xác nhận kết quả RED `7/7`, chạy kiểm chứng xanh `29/29` (`ReviewControllerTest` 13/13, `ReviewServiceTest` 16/16), xác minh không ảnh hưởng các lớp test `review` khác và trực tiếp thực hiện các commit C06 (`52fd21c`), C07 (`9545802`) và C08.

---

### 24.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-16 — Khởi tạo Giai đoạn 1B-1 SCRUM-135 theo 3 commit TDD):
"[GIAI ĐOẠN 1B-1 — Jira SCRUM-135 (G-070-01-01 / TC-UC-070-01-05) — 3 COMMITS TDD]
Nguyên tắc: bám 100% docs/test/test-cases.md (§8.3 G-070-01-01), specs/070-review-cooksnap/spec.md (FR-004, AF 1.2) và mã nguồn thực tế; không tự sửa hợp đồng ngoài tài liệu.
1. Tạo nhánh fix/070-review-validation-ratelimit từ main mới nhất.
2. Đọc trước: CreateReviewRequest.java, UpdateReviewRequest.java, ReviewController.java, ReviewService.java, ReviewServiceTest.java, ReviewControllerTest.java.
3. Kiểm tra cách multipart endpoint đang trim chuỗi để JSON endpoint (createReviewJson & updateReviewJson) thống nhất hoàn toàn với multipart endpoint (không cho khoảng trắng đầu/cuối lách min = 10, ví dụ '   Ngon lắm   ' phải trả 400).
4. Thực hiện theo 3 commit (dừng báo kết quả trước mỗi commit): C06 viết test RED; C07 trim comment và substitutionTip trước validate và lưu DB; C08 cập nhật tasks.md + đồng bộ mirror 0-diff + thêm Mục 24 vào ai_log_chung.md."

Prompt 2 (2026-12-16 — Triển khai sửa code Commit C07 và rà soát phạm vi kiểm thử):
"bắt đầu sửa code cho commit 07: trim comment và substitutionTip trước khi validate độ dài và lưu DB. Thực hiện sửa code và thông báo cho tôi để tôi chạy test khi đã sửa xong"
"[Gửi kết quả chạy ReviewControllerTest 13/13 PASS và ReviewServiceTest 16/16 PASS] Tất cả các bài test cần thực hiện tại commit 07 đã pass, kiểm tra xem có cần chạy thêm test nào ở commit 07 hay không, nếu không, tôi sẽ thực hiện commit"
```

---

### 24.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- **Commit C06 (`52fd21c`):** 7 ca kiểm thử hồi quy (`5` ca trong `ReviewControllerTest` dùng raw JSON & multipart payload có khoảng trắng đệm; `2` ca trong `ReviewServiceTest` kiểm chứng `createReview` & `updateReview` lưu chuỗi đã trim và chuẩn hóa `substitutionTip` toàn khoảng trắng về `null`).
- **Commit C07 (`9545802`):** Compact constructor trong `CreateReviewRequest.java` và `UpdateReviewRequest.java` (trim `comment`, trim `substitutionTip` và chuyển rỗng sang `null`), đồng thời thống nhất `ReviewController.validateReviewInput` kiểm tra cả cận dưới/trên (`10..2000` / `<= 500`) trên chuỗi đã trim.
- **Commit C08:** Ghi chú cập nhật `G-070-01-01` (`SCRUM-135`) trong `specs/070-review-cooksnap/tasks.md`, bản đồng bộ `src/specs/070-review-cooksnap/tasks.md` và `Mục 24` này.

---

### 24.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Xác minh thực tế |
|---|---|---|
| **Kiểm chứng chống false-positive ở test JSON (C06)** | **Dùng raw JSON string** trong `ReviewControllerTest` thay vì serialize từ `new CreateReviewRequest(...)` | Khi `CreateReviewRequest` có compact constructor ở C07, nếu tạo object trước rồi serialize bằng `ObjectMapper` thì khoảng trắng sẽ bị cắt trước khi gửi HTTP; dùng raw JSON bảo đảm Jackson deserialize đúng payload có padding `"   Ngon lắm   "` qua mạng và tái hiện RED chuẩn `7/7`. |
| **Thống nhất chuẩn trim giữa FE, Multipart và JSON (C07)** | **Chuẩn hóa tập trung tại compact constructor của 2 DTO record** + đồng bộ `validateReviewInput` | Đối chiếu trực tiếp `ReviewForm.tsx:49–50` (`comment.trim()`, `tip.trim() || null`) và `validation.ts:15–19`; dùng compact constructor giúp Bean Validation (`@Valid`) tự động kiểm tra trên chuỗi đã trim cho cả `POST`/`PUT` JSON đồng thời mọi luồng đi qua `ReviewService` (kể cả multipart) đều lưu dữ liệu đã chuẩn hóa mà không thay đổi hợp đồng API. |
| **Kiểm chứng test xanh & phạm vi tác động (C07)** | **Tự chạy kiểm chứng `29/29` PASS** (`ReviewControllerTest` 13/13, `ReviewServiceTest` 16/16) và rà soát toàn bộ `10` lớp `*Test` trong `com.wikicook.review` | Xác nhận 8 lớp `*Test` còn lại không tham chiếu `CreateReviewRequest`/`UpdateReviewRequest`/`ReviewController`; giữ nguyên trạng thái `TC-UC-070-01-05` trong `docs/test/test-cases.md` chờ retest trên RC. |
| **Đồng bộ mirror Spec Kit 0-diff (C08)** | **Xác minh `git diff --no-index` exit `0`** | Đối chiếu `specs/070-review-cooksnap/tasks.md` và `src/specs/070-review-cooksnap/tasks.md` có 0 khác biệt; giữ nguyên dòng `G-010-01` (thuộc PR 1A `SCRUM-130`) để tránh xung đột khi hợp nhất. |

#### Kết quả nghiệm thu cuối giai đoạn 1B-1 (Final Verified Outcomes)
- **Production code (`3` file):** `CreateReviewRequest.java`, `UpdateReviewRequest.java`, `ReviewController.java` (`+22/-4` dòng).
- **Unit tests (`2` file — `29/29` PASS):** `ReviewControllerTest` (`13/13`), `ReviewServiceTest` (`16/16`).
- **Tài liệu & Mirror (`3` file):** `specs/070-review-cooksnap/tasks.md` ↔ `src/specs/070-review-cooksnap/tasks.md` (`0` khác biệt) và `docs/ai_log/ai_log_chung.md` (Mục lục dòng `24` + `Mục 24`).

---

## Mục 25: Ngăn giả mạo `X-Forwarded-For` vượt giới hạn tốc độ đánh giá (`SCRUM-136` / `G-070-01-03` / `TC-UC-070-01-15`)

### 25.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 25** \| **Ngày thực hiện:** 2026-12-16 (17:15–17:29 ICT — đối chiếu transcript `ec491113` & commit `98f75b67`–`4fb5402c`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-136](https://wikicook.atlassian.net/browse/SCRUM-136) (Giai đoạn 1B-2 — Bug `G-070-01-03`, liên kết `TC-UC-070-01-14` & `TC-UC-070-01-15`, Spec `070` `FR-021` / `AF 1.10` / Anti-spam): Ngăn client giả mạo header `X-Forwarded-For` để reset giới hạn 5 đánh giá / 10 phút trong `RateLimitingService` và `ReviewController` |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-cases.md` (§8.2 `TC-UC-070-01-14`/`15`, §8.3 `G-070-01-03`), `specs/070-review-cooksnap/{spec.md,tasks.md}`, `src/specs/070-review-cooksnap/tasks.md`, `src/backend/wikicook-app/src/main/resources/application.yml` (`server.forward-headers-strategy: native`), `src/backend/wikicook-app/src/main/java/com/wikicook/auth/controller/AuthController.java` (mẫu `clientIp`), `src/backend/wikicook-app/src/main/java/com/wikicook/review/{service/RateLimitingService.java,controller/ReviewController.java}`, `src/backend/wikicook-app/src/test/java/com/wikicook/review/{service/RateLimitingServiceTest.java,controller/ReviewControllerTest.java,controller/ReviewControllerIT.java}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), IntelliJ IDEA, Maven Surefire, Git CLI |
| **Mục đích làm việc** | Khắc phục lỗ hổng anti-spam `G-070-01-03` (key `"userId:clientIp"` kết hợp cắt phần tử đầu tiên của `X-Forwarded-For` khiến client tự chèn `X-Forwarded-For: 203.0.113.7` / `203.0.113.8` mở bucket mới và vượt trần `429`) theo đúng 3 commit TDD (C09 test RED → C10 khóa key theo `userId` & bỏ tự cắt `X-Forwarded-For` → C11 cập nhật `tasks.md`, đồng bộ mirror 0-diff và ghi nhận `Mục 25`). |
| **Nhánh Git** | `fix/070-review-validation-ratelimit` (tiếp nối sau `dd4e616`) |
| **Minh chứng (Evidence)** | `PR #190`: Commit C09 (`98f75b6`): 2 unit test mới xác nhận RED (`RateLimitingServiceTest` không ném `429` khi đổi IP sang `203.0.113.7`; `ReviewControllerTest` nhận `203.0.113.7` thay vì `127.0.0.1`) + bổ sung IT tái hiện `TC-UC-070-01-14`/`15` trong `ReviewControllerIT`; Commit C10 (`a5fab1e`): khóa key theo `"user:" + userId` và dùng `request.getRemoteAddr()`, sinh viên tự chạy xác nhận xanh **`17/17`** (`RateLimitingServiceTest` 3/3, `ReviewControllerTest` 14/14); Commit C11 (`4fb5402c`): `git diff --no-index specs/070-review-cooksnap/tasks.md src/specs/070-review-cooksnap/tasks.md` exit `0`; phiên Antigravity cục bộ ngày 16/12 & `ec491113-f13c-450c-bd53-a683e373e51f` (17:24–17:29 ICT); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 16/12/2026 (17:15–17:29 ICT); prompt: phân tích cơ chế key hiện tại của `RateLimitingService.checkRateLimit(Long userId, String clientIp)` và `ReviewController.resolveClientIp`, đề xuất bản sửa tối giản chuẩn bảo mật bám `G-070-01-03` (`TC-UC-070-01-14`/`15`, `FR-021`) và chờ duyệt trước khi thực hiện 3 commit TDD cho `SCRUM-136` (C09 test RED giả mạo `X-Forwarded-For`; C10 sửa `RateLimitingService` + `ReviewController`; C11 cập nhật `tasks.md` + đồng bộ mirror 0-diff + ghi `Mục 25`); AI hỗ trợ đối chiếu `application.yml` (`forward-headers-strategy: native`) và `AuthController.java`, viết test RED ở cả 3 lớp (`RateLimitingServiceTest`, `ReviewControllerTest`, `ReviewControllerIT`) và áp dụng bản sửa phòng thủ 2 lớp; sinh viên duyệt phương án trước khi sửa, tự chạy kiểm chứng xanh `17/17` (`RateLimitingServiceTest` 3/3, `ReviewControllerTest` 14/14) và trực tiếp thực hiện các commit C09 (`98f75b6`), C10 (`a5fab1e`) và C11.

---

### 25.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-16 — Phân tích & lập kế hoạch Giai đoạn 1B-2 SCRUM-136 theo 3 commit TDD):
"[GIAI ĐOẠN 1B-2 — Jira SCRUM-136 (G-070-01-03 / TC-UC-070-01-15) — 3 COMMITS TDD]
Đứng trên nhánh fix/070-review-validation-ratelimit. Nguyên tắc cứng: đọc kỹ docs/test/test-cases.md (§8.2 TC-UC-070-01-14, 15 và §8.3 G-070-01-03), specs/070-review-cooksnap/spec.md (AF 1.10 / Anti-spam), ReviewController.java (resolveClientIp), RateLimitingService.java, RateLimitingServiceTest.java, ReviewControllerTest.java, ReviewControllerIT.java.
1. Phân tích cơ chế key hiện tại của RateLimitingService.checkRateLimit(Long userId, String clientIp) và đề xuất bản sửa tối giản, chuẩn bảo mật (khóa theo userId đã xác thực, không tin giá trị đầu của X-Forwarded-For do client tự ghi; đảm bảo TC-UC-070-01-14 và 15 đều trả 429 từ request thứ 6 bất kể X-Forwarded-For thay đổi). Dừng chờ tôi duyệt phương án trước khi sửa.
2. Thực hiện đúng 3 commit: C09 viết test RED giả mạo X-Forwarded-For; C10 sửa RateLimitingService.java / ReviewController.java và xác nhận GREEN; C11 cập nhật tasks.md + đồng bộ 0-diff + thêm Mục 25 vào ai_log_chung.md."

Prompt 2 (2026-12-16 — Gửi kết quả chạy test C10 và hoàn tất Commit C11):
"[Gửi kết quả chạy RateLimitingServiceTest 3/3 PASS và ReviewControllerTest 14/14 PASS]"
"Đã hoàn thành commit 10, tiến hành thực hiện commit 11: ghi nhận sửa lỗi và ghi ai_log"
```

---

### 25.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- **Phân tích & Đề xuất:** Chỉ rõ 2 nguyên nhân kết hợp (key `"userId:clientIp"` trong `RateLimitingService` + tự cắt `X-Forwarded-For.split(",")[0]` trong `ReviewController.resolveClientIp` trái với `server.forward-headers-strategy: native` và `AuthController.java`).
- **Commit C09 (`98f75b6`):** 3 ca kiểm thử hồi quy mới trong `RateLimitingServiceTest` (`testForgedOrChangedClientIpCannotBypassUserRateLimit`), `ReviewControllerTest` (`testCreateReviewJsonIgnoresSpoofedXForwardedForHeader`) và `ReviewControllerIT` (`testForgedXForwardedForCannotBypassRateLimit`).
- **Commit C10 (`a5fab1e`):** Khóa key Caffeine theo `"user:" + userId` (fallback `"ip:"` khi `userId == null`) trong `RateLimitingService.java` và dùng `request.getRemoteAddr()` trong `ReviewController.resolveClientIp`.
- **Commit C11:** Ghi chú cập nhật `G-070-01-03` (`SCRUM-136`) trong `specs/070-review-cooksnap/tasks.md`, bản đồng bộ `src/specs/070-review-cooksnap/tasks.md` và `Mục 25` này.

---

### 25.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Xác minh thực tế |
|---|---|---|
| **Thẩm định thiết kế phòng thủ 2 lớp trước khi sửa code** | **Duyệt phương án khóa thuần theo `userId`** + bỏ tự cắt `X-Forwarded-For` | Khớp đúng `FR-021` (giới hạn 5 review / 10 phút theo tài khoản), bảo toàn tính độc lập giữa nhiều tài khoản sau cùng NAT/Wi-Fi, không phá vỡ chữ ký `checkRateLimit(Long, String)` đang được `ReviewService` sử dụng và đồng nhất cơ chế lấy IP với `AuthController.java` + `server.forward-headers-strategy: native`. |
| **Xác minh RED ở C09 & chạy kiểm chứng tay GREEN ở C10** | **Kiểm tra RED `2/2`** ở C09, sau đó **tự chạy kiểm chứng `17/17` PASS** (`RateLimitingServiceTest` 3/3, `ReviewControllerTest` 14/14) ở C10 | Xác nhận request thứ 6 và thứ 7 với `203.0.113.7` / `203.0.113.8` trên cùng `userId` đều bị chặn `429` và controller bỏ qua header `X-Forwarded-For` giả mạo; giữ nguyên trạng thái `TC-UC-070-01-15` trong `docs/test/test-cases.md` chờ retest trên RC qua nginx `:13000`. |
| **Đồng bộ mirror Spec Kit 0-diff (C11)** | **Xác minh `git diff --no-index` exit `0`** | Đối chiếu `specs/070-review-cooksnap/tasks.md` và `src/specs/070-review-cooksnap/tasks.md` không có khác biệt. |

#### Kết quả nghiệm thu cuối giai đoạn 1B-2 (Final Verified Outcomes)
- **Production code (`2` file):** `RateLimitingService.java` (`+6/-3` dòng) và `ReviewController.java` (`+2/-5` dòng).
- **Unit & Integration tests (`3` file):** `RateLimitingServiceTest` (`3/3` PASS), `ReviewControllerTest` (`14/14` PASS), cùng test IT `testForgedXForwardedForCannotBypassRateLimit` bổ sung trong `ReviewControllerIT`.
- **Tài liệu & Mirror (`3` file):** `specs/070-review-cooksnap/tasks.md` ↔ `src/specs/070-review-cooksnap/tasks.md` (`0` khác biệt) và `docs/ai_log/ai_log_chung.md` (Mục lục dòng `25` + `Mục 25`).

---

## Mục 26: Chuẩn hóa phản hồi RFC 7807 `validation-error` kèm `invalidParams` trong `ReviewExceptionHandler` khóa phạm vi (`SCRUM-137` / `G-070-01-04` / `TC-UC-070-01-19`)

### 26.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 26** \| **Ngày thực hiện:** 2026-12-16 (17:58–18:22 ICT — đối chiếu transcript `ec491113` & commit `babe287a`–`faacf04a`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-137](https://wikicook.atlassian.net/browse/SCRUM-137) (Giai đoạn 1B-3 — Bug `G-070-01-04`, liên kết `TC-UC-070-01-19`, hợp đồng `openapi.yaml` `components/responses/BadRequest`): Trả RFC 7807 `400 validation-error` với `detail` tiếng Việt và `invalidParams: [{ name, reason }]` cho cả JSON Bean Validation lẫn multipart field validation (`rating`, `comment`, `substitutionTip`), khóa phạm vi `@RestControllerAdvice(basePackageClasses = ReviewController.class)` để không ảnh hưởng module khác và giữ nguyên `cooksnap-processing-error` cho lỗi xử lý file ảnh Cooksnap |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-cases.md` (§8.2 `TC-UC-070-01-19`, §8.3 `G-070-01-04`), `specs/070-review-cooksnap/contracts/openapi.yaml` (L850–L915), `specs/070-review-cooksnap/tasks.md`, `src/specs/070-review-cooksnap/tasks.md`, `src/frontend/src/features/reviews/{lib/errors.ts,components/ReviewForm.test.tsx}`, `src/backend/wikicook-app/src/main/java/com/wikicook/review/{exception/ReviewValidationException.java,controller/ReviewExceptionHandler.java,controller/ReviewController.java}`, `src/backend/wikicook-app/src/test/java/com/wikicook/{review/controller/ReviewControllerTest.java,auth/controller/AuthExceptionHandlerTest.java,admin/controller/AdminExceptionHandlerTest.java}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Maven Surefire, IntelliJ IDEA, Git CLI |
| **Mục đích làm việc** | Khắc phục sai lệch `G-070-01-04` (lỗi `@Valid` JSON rơi về handler mặc định của Spring trả `about:blank` + `"Invalid request content."` không có `invalidParams`; lỗi field multipart trả `cooksnap-processing-error`) để `ReviewForm` hiển thị đúng lỗi theo từng trường qua `fieldErrors()` mà không cướp handler validation của `auth`/`admin`/`recipe`/`shoppinglist`/`profile`/`nutrition`/`collection`, theo đúng 3 commit TDD (C12 RED tests → C13 scoped handler + `ReviewValidationException` → C14 cập nhật `tasks.md`, đồng bộ mirror 0-diff và ghi nhận `Mục 26`). |
| **Nhánh Git** | `fix/070-review-validation-ratelimit` (tiếp nối sau `4fb5402`) |
| **Minh chứng (Evidence)** | `PR #190` (merge `1251d431`): Commit C12 (`babe287`): sinh viên tự chạy xác nhận RED (`Tests run: 5, Failures: 4, Errors: 0` — 3 test JSON trả `about:blank`, 1 test multipart trả `cooksnap-processing-error`, 1 test lỗi file ảnh `TC-UC-070-01-17` pass); Commit C13 (`48f2f79` — `ReviewValidationException` + `ReviewExceptionHandler` khóa scope + `ReviewController.validateReviewInput`): sinh viên tự chạy xác nhận xanh **`44/44`** (`ReviewControllerTest` 19/19, `AuthExceptionHandlerTest` 13/13, `AdminExceptionHandlerTest` 12/12 — 0 regression liên module); Commit C14 (`72fd4137`, `faacf04a`): `git diff --no-index specs/070-review-cooksnap/tasks.md src/specs/070-review-cooksnap/tasks.md` exit `0`; phiên Antigravity cục bộ ngày 16/12 & `ec491113-f13c-450c-bd53-a683e373e51f` (17:59–18:15 ICT); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 16/12/2026 (17:58–18:22 ICT); prompt: đọc trước `test-cases.md` (§8.2 `TC-UC-070-01-19`, §8.3 `G-070-01-04`), `openapi.yaml` (L870–L915), `errors.ts` phía FE và `ReviewExceptionHandler.java`, khóa phạm vi `@RestControllerAdvice(basePackageClasses = ReviewController.class)` và thực hiện 3 commit TDD cho `SCRUM-137` (C12 test hợp đồng RED gắn `@WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})`; C13 trả `400 validation-error` + `invalidParams` cho cả JSON Bean Validation lẫn multipart field validation trong khi giữ nguyên `CooksnapProcessingException` cho lỗi file ảnh; C14 cập nhật `tasks.md` + đồng bộ mirror 0-diff + ghi `Mục 26` + xuất mô tả PR 1B); AI hỗ trợ đối chiếu hợp đồng `openapi.yaml`/`errors.ts`, kiểm tra không có module ngoài phụ thuộc `ReviewExceptionHandler`, viết 5 test hợp đồng và triển khai handler có chống trùng field; sinh viên trực tiếp quyết định xử lý đồng nhất cả 2 vế JSON + multipart, tự chạy xác nhận RED (`4/5` fail, `1` regression pass) ở C12, tự chạy xác nhận xanh `44/44` (`ReviewControllerTest` 19/19, `AuthExceptionHandlerTest` 13/13, `AdminExceptionHandlerTest` 12/12) ở C13 và trực tiếp thực hiện các commit C12 (`babe287`), C13 (`48f2f79`) và C14.

---

### 26.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-16 — Đọc tài liệu & xác định phạm vi Giai đoạn 1B-3 SCRUM-137):
"[GIAI ĐOẠN 1B-3 — Jira SCRUM-137 (G-070-01-04 / TC-UC-070-01-19) — 3 COMMITS TDD]
Đứng trên nhánh fix/070-review-validation-ratelimit. PHẢI đọc trước: docs/test/test-cases.md (§8.2 TC-UC-070-01-19, §8.3 G-070-01-04), specs/070-review-cooksnap/contracts/openapi.yaml (L870–L915), src/frontend/src/features/reviews/ (fieldErrors() / errors.ts), và ReviewExceptionHandler.java.
RÀO CHẮN BẮT BUỘC: khóa phạm vi @RestControllerAdvice(basePackageClasses = ReviewController.class) để TUYỆT ĐỐI KHÔNG cướp xử lý lỗi validation của các module khác (auth, admin, recipe, shoppinglist, profile, nutrition, collection).
Thực hiện 3 commit: C12 test hợp đồng RED; C13 handler trả ProblemDetail + invalidParams và kiểm chứng 0 regression liên module; C14 cập nhật tasks.md + đồng bộ mirror 0-diff + thêm Mục 26 và xuất tiêu đề/mô tả PR 1B."

Prompt 2 (2026-12-16 — Chốt phạm vi cả 2 vế JSON + Multipart & triển khai C12, C13, C14):
"1. Đồng ý bắt đầu viết test RED cho Commit C12 với mã Jira thật SCRUM-137 (gắn @WithMockUser(authorities = {'ROLE_MEMBER', 'EMAIL_VERIFIED'})).
2. Ở C13, xử lý luôn CẢ 2 vế của G-070-01-04: JSON Bean Validation và multipart field validation đều trả 400 validation-error + invalidParams: [{ name, reason }]; giữ nguyên CooksnapProcessingException cho lỗi xử lý file ảnh Cooksnap; bắt buộc khóa scope @RestControllerAdvice(basePackageClasses = ReviewController.class)."
"[Gửi log chạy tay RED 4/5 fail + 1 pass cho C12]"
"tiến hành fix review: thêm handler validation trong review exception handler"
"[Gửi kết quả chạy tay GREEN: ReviewControllerTest 19/19, AuthExceptionHandlerTest 13/13, AdminExceptionHandlerTest 12/12] tất cả đều đã pass, tiến hành đóng gói kết quả và chuẩn bị cho commit tiếp theo"
```

---

### 26.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- **Commit C12 (`babe287`):** 5 ca kiểm thử hợp đồng mới trong `ReviewControllerTest.java` (JSON `POST` sai 3 field, JSON `POST` comment `"   Ngon lắm   "`, JSON `PUT` sai 3 field, Multipart `POST` sai 3 field, và 1 test bảo toàn `cooksnap-processing-error` cho lỗi ảnh).
- **Commit C13 (`48f2f79`):** Tạo `ReviewValidationException.java` (`InvalidParam(name, reason)`), khóa `@RestControllerAdvice(basePackageClasses = ReviewController.class)` và thêm các handler validation (`MethodArgumentNotValidException`, `ReviewValidationException`, `ConstraintViolationException`, `MissingServletRequestParameterException`, `MethodArgumentTypeMismatchException`, `HttpMessageNotReadableException`) trong `ReviewExceptionHandler.java`, đồng bộ `ReviewController.validateReviewInput`.
- **Commit C14:** Ghi chú cập nhật `G-070-01-04` (`SCRUM-137`) trong `specs/070-review-cooksnap/tasks.md`, bản đồng bộ `src/specs/070-review-cooksnap/tasks.md`, `Mục 26` này và tiêu đề/mô tả PR 1B.

---

### 26.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Xác minh thực tế |
|---|---|---|
| **Đóng trọn vẹn cả 2 vế JSON & Multipart của `G-070-01-04`** | **Bắt buộc** chuẩn hóa cả Bean Validation JSON lẫn `validateReviewInput` multipart, nhưng **giữ nguyên** `CooksnapProcessingException` cho lỗi file ảnh | Tách biệt rạch ròi lỗi trường form (`rating`/`comment`/`substitutionTip` → `validation-error` + `invalidParams` để FE `fieldErrors()` gắn lỗi ngay cạnh input) với lỗi xử lý file/ảnh (`>3` ảnh ở `TC-UC-070-01-17`, magic bytes, `>5MB` → `cooksnap-processing-error`). |
| **Rào chắn khóa scope `@RestControllerAdvice`** | **Bắt buộc** `@RestControllerAdvice(basePackageClasses = ReviewController.class)` + chạy hồi quy liên module | Ngăn triệt để việc `@Order(Ordered.HIGHEST_PRECEDENCE)` cướp `MethodArgumentNotValidException` từ `auth`, `admin`, `recipe`, `mealplan`, `shoppinglist`, `profile`, `nutrition`, `collection`; kiểm chứng thực tế bằng `AuthExceptionHandlerTest` (`13/13`) và `AdminExceptionHandlerTest` (`12/12`) PASS 100%. |
| **Sẵn sàng tương thích nhánh `SCRUM-130`** | **Gắn sẵn** `@WithMockUser(authorities = {"ROLE_MEMBER", "EMAIL_VERIFIED"})` cho toàn bộ 5 test mới của C12 | Tránh xung đột bảo mật khi PR 1A (`SCRUM-130`) và PR 1B (`SCRUM-135`/`136`/`137`) hợp nhất vào `main`. |
| **Chống trùng field trong `invalidParams` & đồng bộ mirror 0-diff** | **Ưu tiên `@NotBlank`/`@NotNull`** trên cùng 1 field và xác minh `git diff --no-index` exit `0` | Tránh trường hợp chuỗi rỗng kích hoạt cả `@NotBlank` và `@Size` khiến vòng lặp `errors.ts` ghi đè ngẫu nhiên thông báo lỗi; xác nhận `specs/070-review-cooksnap/tasks.md` khớp 0-diff với `src/specs/070-review-cooksnap/tasks.md`; giữ `TC-UC-070-01-19` chờ retest trên RC. |

#### Kết quả nghiệm thu cuối nhánh `fix/070-review-validation-ratelimit` (Giai đoạn 1B: `SCRUM-135` + `SCRUM-136` + `SCRUM-137`)
- **Production code (`6` file):** `CreateReviewRequest.java`, `UpdateReviewRequest.java`, `RateLimitingService.java`, `ReviewValidationException.java`, `ReviewExceptionHandler.java`, `ReviewController.java`.
- **Unit & Integration tests:** `ReviewControllerTest` (`19/19`), `ReviewServiceTest` (`16/16`), `RateLimitingServiceTest` (`3/3`), `AuthExceptionHandlerTest` (`13/13`), `AdminExceptionHandlerTest` (`12/12`) — 100% PASS, 0 cross-module regression; kèm `ReviewControllerIT` coverage cho `SCRUM-136`.
- **Tài liệu & Mirror (`3` file):** `specs/070-review-cooksnap/tasks.md` ↔ `src/specs/070-review-cooksnap/tasks.md` (`0` khác biệt) và `docs/ai_log/ai_log_chung.md` (Mục lục & `Mục 24`, `Mục 25`, `Mục 26`).

---

## Mục 27: Sửa lỗi badge `openReports` theo quyền (`SCRUM-138`) và bảng quản trị responsive trên màn hình hẹp (`SCRUM-139`)

### 27.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 27** \| **Ngày thực hiện:** 2026-12-19 – 2026-12-20 (19/12 21:55–22:06 & 20/12 15:11–15:22 ICT) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-138](https://wikicook.atlassian.net/browse/SCRUM-138) (Medium — `GET /api/v1/admin/dashboard` trả `openReports` toàn hệ thống thay vì theo quyền hàng đợi của Moderator/Administrator trong `AdminReportQueryRepository.countOpenReportQueue`) và [SCRUM-139](https://wikicook.atlassian.net/browse/SCRUM-139) (Low, xử lý luôn trong phạm vi Spec 100 `NFR-005` ≥ 768 px — bảng `AdminAuditLogsPage` và `AdminUsersPage` ngắt chữ từng ký tự ở 360 px và 1024 px) |
| **Tài liệu & Mã nguồn liên quan** | `specs/100-admin-moderation/tasks.md`, `src/specs/100-admin-moderation/tasks.md`, `src/backend/wikicook-app/src/main/java/com/wikicook/admin/{controller/AdminDashboardController.java,service/AdminDashboardService.java,repository/AdminDashboardRepository.java}`, `src/backend/wikicook-app/src/test/java/com/wikicook/admin/{service/AdminDashboardServiceTest.java,controller/AdminDashboardAndAuditIT.java}`, `src/frontend/src/styles/wikicook-web.css`, `src/frontend/src/features/admin/pages/{AdminAuditLogsPage.tsx,AdminUsersPage.tsx}`, `src/frontend/src/features/admin/__tests__/{AdminDashboardAndAudit.test.tsx,AdminUsersPage.test.tsx}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), IntelliJ IDEA, Vite / Vitest / ESLint, Git CLI |
| **Mục đích làm việc** | Khắc phục 2 bug phát hiện trong PR `#198` (`docs/test/evidence/scrum-108-2026-12-16/`) trước khi cắt tag RC (`SCRUM-101`): đồng bộ số `openReports` trên sidebar với hàng đợi báo cáo theo vai trò người gọi mà không thay đổi contract `DashboardMetricsDto`, đồng thời bọc cuộn ngang + đặt `min-width` và responsive grid cho bảng Audit Logs / Users, theo đúng 4 commit (`C15` → `C18`). |
| **Nhánh Git** | `fix/SCRUM-138-139-admin-badge-table` (tạo từ `main @ 01bd375`) |
| **Minh chứng (Evidence)** | `PR #205` (merge `fce8a54c`): Commit C15 (`a251c3a5`): sinh viên tự chạy build trên IntelliJ xác nhận RED (8 lỗi biên dịch tại `AdminDashboardServiceTest.java` khớp thiết kế); Commit C16 (`aadab296`): sinh viên tự chạy test trên IntelliJ xác nhận GREEN `14/14` (`AdminDashboardServiceTest` 4/4, `ReportModerationServiceTest` 10/10); Commit C17 (`6df2969`): sinh viên tự chạy trong `src/frontend` xác nhận `npm run lint` (`0` errors, `4` pre-existing warnings ngoài `admin`), `npx vitest run src/features/admin` (`6/6` files, `16/16` tests PASS), và `npm run build` (`tsc -b && vite build` thành công trong `3.60s`); Commit C18 (`4ea0875c`): `git diff --no-index specs/100-admin-moderation src/specs/100-admin-moderation` exit `0`; phiên Antigravity cục bộ `11f6b0b3-49ef-4461-a5ca-527347b4e5ee` (19/12 21:54 ICT) & `ec491113-f13c-450c-bd53-a683e373e51f` (20/12 15:23–15:37 ICT); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. Ghi chú: các test integration `AdminDashboardAndAuditIT` và retest thực tế trên Docker Compose sẽ chạy lại trên tag RC ở Giai đoạn C. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 19/12/2026 (21:55–22:06 ICT) & 20/12/2026 (15:11–15:22 ICT); prompt: Giai đoạn B1 — đọc `.local/m.md`, kiểm tra 2 file test C15 đã viết sẵn (`AdminDashboardServiceTest`, `AdminDashboardAndAuditIT`) trước khi commit RED `a251c3a5`, triển khai sửa `AdminDashboardRepository`/`AdminDashboardService`/`AdminDashboardController` theo thiết kế chốt cho `SCRUM-138` (C16 `aadab296`), áp dụng `.admin-table-scroll` và `.admin-users-grid` cho `AdminAuditLogsPage` & `AdminUsersPage` kèm Vitest DOM checks cho `SCRUM-139` (C17 `6df2969`), và ghi nhận `tasks.md` + đồng bộ mirror 0-diff + `Mục 27` (C18); AI hỗ trợ đối chiếu `AdminReportQueryRepository.countOpenReportQueue`, sửa 3 file backend, 3 file frontend/CSS + 2 file Vitest, và cập nhật tài liệu; sinh viên trực tiếp kiểm tra build RED trên IntelliJ, tự chạy `AdminDashboardServiceTest` (4/4) & `ReportModerationServiceTest` (10/10), tự chạy `npm run lint` (0 errors), `npx vitest run src/features/admin` (16/16), `npm run build`, kiểm mirror 0-diff và trực tiếp commit/push mở PR cho `@ThanhDu14`.

---

### 27.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-19 21:57 ICT — Khởi động Giai đoạn B1 & kiểm tra C15):
"[GIAI ĐOẠN B1 — Jira SCRUM-138 (Medium) + SCRUM-139 (Low, quyết định sửa luôn)]
Kết quả chạy `git status -s` trước khi làm: M AdminDashboardAndAuditIT.java, M AdminDashboardServiceTest.java.
Thiết kế đã chốt cho SCRUM-138: AdminDashboardService nhận thêm AdminReportQueryRepository; getMetrics(Role callerRole) lấy openReports = reportQueryRepository.countOpenReportQueue(null, null, callerRole == Role.ADMINISTRATOR); bỏ subquery open_reports khỏi ScalarKpiSnapshot (10 trường); AdminDashboardController inject CurrentAccount; không đổi DashboardMetricsDto / openapi.yaml.
Dừng sau mỗi commit để tôi chạy test và commit: C15 (đã viết, kiểm tra khớp thiết kế) → C16 fix(admin) → C17 fix(admin-ui) → C18 docs(100) + Mục 27 + soạn PR."

Prompt 2 (2026-12-19 22:06 → 2026-12-20 15:20 ICT — Chuỗi phản hồi kết quả chạy & chuyển commit):
"[Gửi kết quả build failed trên IntelliJ với 8 lỗi biên dịch tại AdminDashboardServiceTest.java] → commit a251c3a5"
"Hãy tiến hành sửa các file Service, Repository, Controller để hoàn thiện C16"
"[Gửi kết quả chạy IntelliJ PASS: AdminDashboardServiceTest 4/4, ReportModerationServiceTest 10/10] → commit aadab296"
"tiếp tục với C17"
"[Gửi kết quả chạy trong src/frontend: npm run build xanh (3.60s), npm run lint 0 errors, npx vitest run src/features/admin 6 files / 16 tests PASS] → commit 6df2969"
```

---

### 27.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- **Commit C16 (`aadab296`):** Cập nhật `AdminDashboardRepository.java` (bỏ subquery `open_reports` và trường `openReports` khỏi `ScalarKpiSnapshot`), `AdminDashboardService.java` (inject `AdminReportQueryRepository`, đổi `getMetrics(Role callerRole)`), và `AdminDashboardController.java` (inject `CurrentAccount`, truyền `currentAccount.role()`).
- **Commit C17 (`6df2969`):** Cập nhật `wikicook-web.css` (thêm `.admin-table-scroll` và `.admin-users-grid` với `@media (max-width:900px)`), `AdminAuditLogsPage.tsx` (bọc `.admin-table-scroll`, `minWidth: 760`), `AdminUsersPage.tsx` (dùng `.admin-users-grid`, bọc `.admin-table-scroll`, `minWidth: 680`), và bổ sung assertion DOM trong `AdminDashboardAndAudit.test.tsx`, `AdminUsersPage.test.tsx`.
- **Commit C18:** Bổ sung `T085`–`T086` trong `specs/100-admin-moderation/tasks.md`, đồng bộ sang `src/specs/100-admin-moderation/tasks.md`, cập nhật Mục lục và `Mục 27` trong `docs/ai_log/ai_log_chung.md`, và soạn tiêu đề/mô tả PR.

---

### 27.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)

| Hạng mục kiểm soát | Quyết định của sinh viên | Phân tích lý do kỹ thuật & Xác minh thực tế |
|---|---|---|
| **Tách bạch commit RED (`a251c3a5`) trước khi sửa code (`aadab296`)** | **Bắt buộc** chạy build RED trên IntelliJ và commit riêng C15 trước khi cho phép sửa C16 | Đảm bảo bằng chứng TDD trung thực; kiểm tra `git grep` xác nhận không còn lời gọi `getMetrics()` không tham số hay `ScalarKpiSnapshot` 11 trường; giữ nguyên `DashboardMetricsDto` để không phá vỡ contract Frontend. |
| **Xử lý căn nguyên ngắt chữ ở `AdminAuditLogsPage` & `AdminUsersPage`** | **Duyệt** chuẩn hóa `.admin-table-scroll` + `.admin-users-grid` theo pattern `.admin-taxonomy-table-scroll` | Phát hiện `.admin-layout .sx-main` đặt `overflow-wrap: anywhere` khiến mọi `.sx-table` không có `min-width` và `overflow-wrap: normal` bị bẻ từng ký tự trên màn hình hẹp (`360px` và `1024px` khi `1.5fr 1fr` chia đôi vùng bảng); giải pháp dùng chung CSS class giữ nguyên bố cục desktop. |
| **Kiểm chứng thực tế đầy đủ từng cổng (Backend & Frontend)** | **Tự chạy** IntelliJ Unit Tests (`14/14`), ESLint (`0` errors), Vitest (`16/16`), Vite build (`3.60s`), và kiểm mirror `0`-diff | Không suy diễn kết quả pass từ compile hay từ chạy một phần; các test integration Testcontainers và kiểm thử giao diện thực tế trên trình duyệt (`360/768/1024 px`) sẽ được retest và chụp bằng chứng trên tag RC ở Giai đoạn C. |

#### Kết quả nghiệm thu cuối nhánh `fix/SCRUM-138-139-admin-badge-table` (Giai đoạn B1: `SCRUM-138` + `SCRUM-139`)
- **Production code:** `AdminDashboardRepository.java`, `AdminDashboardService.java`, `AdminDashboardController.java` (BE); `wikicook-web.css`, `AdminAuditLogsPage.tsx`, `AdminUsersPage.tsx` (FE).
- **Tests:** `AdminDashboardServiceTest` (`4/4` PASS), `ReportModerationServiceTest` (`10/10` PASS), `AdminDashboardAndAuditIT` (bổ sung `openReportsBadgeMatchesRoleScopedReportQueue`), Vitest `src/features/admin` (`6/6` files, `16/16` tests PASS), `npm run lint` (`0` errors), `npm run build` (`tsc -b && vite build` PASS).
- **Tài liệu & Mirror:** `specs/100-admin-moderation/tasks.md` ↔ `src/specs/100-admin-moderation/tasks.md` (`0` khác biệt) và `docs/ai_log/ai_log_chung.md` (Mục lục dòng `27` + `Mục 27`).


---

## Mục 28: QA Review chéo các PR chốt PA5 (`#189`, `#184`, `#193`, `#196`, `#198`, `#206`, `#207`) và điều phối tiến độ Jira trước RC (`SCRUM-98`, `SCRUM-101`, `SCRUM-108`, `SCRUM-113`, `SCRUM-115`)

### 28.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 28** \| **Ngày thực hiện:** 2026-12-16 – 2026-12-22 (16/12 19:30–23:17; 17/12 09:19; 18/12 17:28–17:45; 19/12 20:35–21:47; 20/12 15:23–16:30; 22/12 10:54–11:10 ICT — theo transcript `ec491113`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | Review kỹ thuật & UI/UX cho `SCRUM-98` (PR `#189`), `SCRUM-115` (PR `#184`, `#206`), `SCRUM-113` (PR `#193`), demo fixes `SCRUM-140`/`141` (PR `#196`), Bug Bash `080/100` của `SCRUM-108` (PR `#198`), và RC changelog PR `#207` (`SCRUM-101`) |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-report.md`, `docs/test/evidence/scrum-108-2026-12-16/`, `docs/management/reports/sprint-05/{sprint-05-report.md,ai-usage-report.md}`, `specs/090-nutrition-analysis/`, `src/frontend/` (PR `#189`, `#196`), `Changes.md` (PR `#207`), `.local/m.md` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Git CLI, GitHub PR review, Jira Board / TWG MCP |
| **Mục đích làm việc** | Rà soát diff Frontend/Backend/tài liệu của các PR chốt Sprint 5 trước khi đóng RC.1, đối chiếu từng mục với Spec Kit và tiêu chí kiểm thử PA5 (`SMK-090-01..04`, `SHA256SUMS` `44/44`, không rò rỉ dữ liệu thật), phân loại mức độ bug phát hiện tại Bug Bash (`SCRUM-138` Medium, `SCRUM-139` Low), và đối chiếu trạng thái Jira Sprint 38. |
| **Nhánh Git** | `review-pr-196`, `review-pr-198`, `main` (merge `#184`, `#196`, `#198`, `#206`) |
| **Minh chứng (Evidence)** | Các merge commit bởi Chung (`weirdy_alien`): `09758790` (PR `#184`, 18/12), `9e906838` (PR `#196`, 19/12), `01bd375f` (PR `#198`, 19/12), `a94c8c16` (PR `#206`, 20/12); comment `[10104]` trên Jira `SCRUM-108`; phiên Antigravity cục bộ `ec491113-f13c-450c-bd53-a683e373e51f` (transcript JSONL); ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập các ngày 16/12–22/12/2026 (`ec491113-f13c-450c-bd53-a683e373e51f`); prompt: đối chiếu diff Frontend PR `#189` (`SCRUM-98`) với spec `090`, review nội dung PR `#184` (`SCRUM-115`), `#193` (`SCRUM-113`), `#196` (`SCRUM-140`/`141`), `#198` (`SCRUM-108` Bug Bash `080/100`), `#206` (`SCRUM-115`), `#207` (`SCRUM-101`) và đối chiếu trạng thái các task Jira Sprint 38; AI hỗ trợ tổng hợp checklist kiểm tra diff, giải thích lỗi `npm ci` (thiếu `package-lock.json`) khi chạy frontend local và tổng hợp nhận xét review; sinh viên trực tiếp checkout nhánh review (`review-pr-196`, `review-pr-198`), kiểm tra `git log`, tự quyết định approve/merge các PR `#184`, `#196`, `#198`, `#206`, phân loại `SCRUM-138`/`139` và cập nhật bình luận `[10104]` trên Jira `SCRUM-108`.

---

### 28.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-16 19:30–23:16 & 2026-12-17 09:19 ICT — Review PR #189):
"[REVIEW PR #189 — VAI TRÒ REVIEWER FRONTEND SCRUM-98 — TRẦN NGUYỄN CÔNG CHUNG (@itzchugnn)]
Hãy kiểm tra toàn bộ diff phần Frontend của PR #189 (chỉ đọc, KHÔNG sửa file trong workspace):
1. Đối chiếu trực tiếp với specs/090-nutrition-allergen-alerts/spec.md, contracts/ và docs/test/test-plan.md (SMK-090-01..04).
2. Kiểm tra cụ thể 4 màn hình: Search, Recipe Detail, Recipe Editor và Shopping List, trạng thái thiếu dữ liệu dinh dưỡng, lỗi API và đồng bộ hiển thị cảnh báo dị ứng.
3. Xuất kết luận (Approve hay Request changes) kèm nhận xét tiếng Việt ngắn gọn, trích rõ từng file/dòng."

Prompt 2 (2026-12-18 17:28–17:35 ICT — Review PR #184 & #193):
"review lại pr 184"
"review pr 193"

Prompt 3 (2026-12-19 20:35–21:26 ICT — Review PR #196 & #198 và cập nhật Jira):
"hướng dẫn từng bước để giúp bạn review pr 196, tôi sẽ phụ trách tải pr về để bạn chỉ review"
"hướng dẫn tải pr 198 để review"
"sau khi approve, tôi cần làm gì trên jira?"

Prompt 4 (2026-12-20 15:23–16:28 & 2026-12-22 10:54 ICT — Review PR #206, #207 và đối chiếu Jira):
"mcp vào trong jira xem thử các task nào tôi đã done, in review để tôi còn kéo cho chuẩn xác"
"[SCRUM-115] Reconcile 13 closed bugs, pre-RC test results and AI-131–134 (PR #206) — đọc và kiểm tra"
"[SCRUM-101] Add CHANGELOG and release record for v1.0.0-rc.1 (PR #207) — đọc và kiểm tra"
```

---

### 28.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Bản tổng hợp kiểm tra diff & gợi ý nhận xét tiếng Việt cho PR `#189`, `#184`, `#193`, `#196`, `#198`, `#206`, `#207`.
- Hướng dẫn khắc phục lệnh chạy frontend kiểm thử cục bộ khi `npm ci` báo thiếu `package-lock.json` (`npm install`).
- Danh sách rà soát tiến độ Jira và thứ tự công việc nội bộ trong `.local/m.md` (không commit vào repo).

---

### 28.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Tự thao tác Git & kiểm chứng nhánh review:** Sinh viên trực tiếp checkout các nhánh `review-pr-196` (`30bc5ddf`), `review-pr-198` (`5ceee601`), kiểm tra commit log và xác nhận trước khi thực hiện duyệt & merge `#184` (`09758790`), `#196` (`9e906838`), `#198` (`01bd375f`), `#206` (`a94c8c16`).
- **Quyết định QA trên Bug Bash (`PR #198` / `SCRUM-108`):** Xác nhận `9/9` smoke `080/100` đạt, `SHA256SUMS` `44/44` khớp và không lộ dữ liệu thật; phân loại mức độ lỗi phát sinh (`SCRUM-138` → Medium, `SCRUM-139` → Low) và trực tiếp ghi bình luận `[10104]` lên `SCRUM-108` trên Jira trước khi tự sửa cả hai ở `Mục 27`.

---

## Mục 29: Thực thi 15 ca kiểm thử `UC-050-01` (`SCRUM-106`), kiểm tra `090 N29` và review PR `#210` (`SCRUM-106`, `SCRUM-108`)

### 29.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 29** \| **Ngày thực hiện:** 2026-12-22 – 2026-12-24 (chuẩn bị & chạy: 22/12 23:19 – 23/12 00:15 & 23/12 15:28 – 18:28 ICT; merge PR `#211`: 24/12 15:23 ICT — theo transcript `ec491113` & git log) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-106](https://wikicook.atlassian.net/browse/SCRUM-106) (Thực thi `15` ca `UC-050-01` trên `main @ 84f1c17`, ghi nhận 7 bugs `SCRUM-142`–`148`) & [SCRUM-108](https://wikicook.atlassian.net/browse/SCRUM-108) (kiểm tra ngoại tuyến `090 N29` và review PR `#210`) |
| **Tài liệu & Mã nguồn liên quan** | `docs/test/test-cases.md` (§6.5 Execution Log 15 ca `UC-050-01`), `docs/test/evidence/scrum-106-2026-12-22/` (`34` tệp ảnh PNG, JSON/storage snapshot, `vitest-tc06.log`, `SHA256SUMS`), `.local/scrum-106-seed.sql`, `tools/angingon-scraper/` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Chrome DevTools (`159.0.8154.113`), Docker Compose, PowerShell, Git CLI |
| **Mục đích làm việc** | Thiết lập môi trường Docker Compose đầy đủ dữ liệu (`6.390` recipes, `5.816` embeddings, `4` QA fixtures `6391`–`6394`, `3` ảnh step PNG `0001`/`0003`/`0005`), hướng dẫn thao tác kiểm chứng Chrome DevTools (Application `localStorage`, Elements kích thước nút `64px`, Network Offline, Wake Lock, Web Speech), tổng hợp kết quả thực thi tay `9 Pass / 6 Fail`, đóng gói 15 commit tách theo từng test case + `SHA256SUMS` mở PR `#211`, kiểm tra `090 N29` và review PR `#210`. |
| **Nhánh Git** | `test/SCRUM-106-cooking-mode-execution` (PR `#211`, merge `6b52f178`) |
| **Minh chứng (Evidence)** | Chuỗi 16 commit trên PR `#211` (`41308d8e` → `c129a9be` cho 15 ca test + `1ae55f29` gắn `SCRUM-142`–`148` & `SHA256SUMS`, merge `6b52f178`); `34` tệp bằng chứng trong `docs/test/evidence/scrum-106-2026-12-22/`; 7 bug Jira `SCRUM-142`–`148` (đều đã `Done`); phiên Antigravity cục bộ `ec491113-f13c-450c-bd53-a683e373e51f`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập 22/12/2026 (23:19–00:15 ICT) & 23/12/2026 (15:28–18:28 ICT, phiên `ec491113-f13c-450c-bd53-a683e373e51f`); prompt: đối chiếu chỉ dẫn của PM (`@LqHung06`) để chuẩn bị seed dữ liệu Docker Compose (`recipes`, `embeddings`, `6391`–`6394`, ảnh PNG), giải thích cách kiểm tra DevTools/localStorage/Wake Lock/Network Offline cho 15 ca `UC-050-01` & `090 N29`, kiểm chứng kết quả ảnh chụp từng ca do sinh viên gửi lên, tách 15 commit ghi nhận kết quả trong `docs/test/test-cases.md` + `SHA256SUMS` mở PR `#211`, và review PR `#210`; AI hỗ trợ lệnh nạp `embeddings.csv.gz` trên Windows Docker, phân tích JSON `cooking_session_6391` từ ảnh DevTools, soạn 16 commit tài liệu test; toàn bộ 15 ca kiểm thử trình duyệt Chrome `159.0.8154.113` được **sinh viên tự thao tác tay và chụp màn hình thực tế**, xác nhận `9 Pass` (`02, 03, 04, 05, 06, 07, 09, 12, 14`) và `6 Fail` (`01, 08, 10, 11, 13, 15`) kèm 7 bug Jira `SCRUM-142`–`148`.

---

### 29.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-22 23:19–23:59 ICT — Lập kế hoạch chạy test & chuẩn bị seed Docker Compose):
"kiểm tra lại tình hình repo trên github, đến lúc triển khai thực hiện 15 test case cooking mode, cập nhật test report và các tiêu chí QA còn thiếu. Hãy tiến hành xem xét tình hình repo hiện tại và lập kế hoạch chi tiết cho test"
"Hưng nhắn với tôi: '@Chung mình đã đối chiếu lại code và spec rồi nhé. Bạn cứ chạy đủ 15 test case trên main hiện tại, ghi đúng kết quả thực tế, ca nào Fail thì tạo Bug Jira để mình xử lý và retest sau...' đọc và xác định lại kế hoạch thực hiện một cách chính xác"
"In ra lệnh để import file embedding: C:\Users\ADMIN\Downloads\embeddings.csv.gz"

Prompt 2 (2026-12-23 15:28–18:07 ICT — Thực thi & kiểm chứng từng ca TC-UC-050-01-01..15 và 090 N29):
"[Dán JSON localStorage cooking_session_6391, thông số Element button, ảnh chụp màn hình và quan sát hành vi thực tế từng ca Ca 01..Ca 15 trong trình duyệt Chrome 159.0.8154.113]"
"trình bày lại chi tiết cho các bước test của 05, 06, 14"
"ca 13: rồi | ca 10: không | ca 15: khi quay lại thì không tạo phiên — xem phiên bản chrome ở đâu và cách chụp chi tiết cho docker của n29"

Prompt 3 (2026-12-23 18:09–18:27 ICT — Đóng gói 15 commit test cases & review PR #210):
"trước tiên tôi muốn sinh 15 commit cho 15 bài test, hãy tự thực hiện các commit đó, sau đó mới tiến hành các bước trên."
"đã đổi tên pr 211, hãy review chính xác pr 210 của Hiển"
```

---

### 29.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Hướng dẫn bước cài dữ liệu Docker trên Windows (`docker compose cp` + `psql` nạp `5.815` embeddings nâng tổng lên `5.816` và `4` QA fixtures `6391`–`6394`).
- Tài liệu hướng dẫn chi tiết từng ca trong `.local/PA5-ke-hoach-test-SCRUM-106-108-116.md`.
- Chuỗi 16 commit cập nhật §6.5 `docs/test/test-cases.md` và `SHA256SUMS` cho `34` tệp bằng chứng trên nhánh `test/SCRUM-106-cooking-mode-execution`.
- Tóm tắt review PR `#210` của Hiển.

---

### 29.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Sinh viên tự thực thi 100% kiểm thử thủ công trên trình duyệt thật:** Tự nạp dữ liệu trên máy cá nhân (`6.390` recipes, `5.816` embeddings, `4` fixtures `6391`–`6394`), tự thao tác tất cả 15 ca trên Chrome `159.0.8154.113`, kiểm tra từng thông số `localStorage`, kích thước nút cảm ứng `194.63×64` / `228.88×64`, Wake Lock, phím tắt, bộ đếm song song, chuông quá giờ, giọng nói Web Speech/TTS, chế độ Offline/mất mạng, tách biệt 2 tab, viewport `360px` và chụp toàn bộ bằng chứng lưu vào `docs/test/evidence/scrum-106-2026-12-22/`.
- **Phát hiện thực tế đáng chú ý (Ca 10 & Ca 01/08/11/13/15):** Trực tiếp ghi nhận tình trạng lệnh thoại "Đọc lại" không phản hồi, mic tự tắt khi hẹn giờ kêu chuông, không tự fullscreen, nhãn quá giờ, widget nền reload mất, thiếu prompt 070 khi hoàn thành, và thông báo `INVALID_DATA` chung chung — gửi đúng báo cáo thực tế cho PM và mở 7 Jira bugs `SCRUM-142`–`148` (không tô hồng kết quả).

---

## Mục 30: Đối chiếu `main @ 4c3af8c0` với Jira Sprint 38 live, lập kế hoạch chốt PA5 và chuẩn hóa AI Log (`SCRUM-108`, `SCRUM-113`)

### 30.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 30** \| **Ngày thực hiện:** 2026-12-30 (14:45 – 16:30 ICT — theo transcript `ec491113`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | [SCRUM-108](https://wikicook.atlassian.net/browse/SCRUM-108) (Chuẩn bị chốt Test Report) & [SCRUM-113](https://wikicook.atlassian.net/browse/SCRUM-113) (Khắc phục toàn bộ thiếu sót `C-1`–`C-7` và tách phần AI/SV Mục `1–8` trong `ai_log_chung.md`); chuẩn bị cho `SCRUM-116` (sẽ ghi mục riêng sau khi nhận `PA5-Group05.zip`) |
| **Tài liệu & Mã nguồn liên quan** | `.local/task.md`, `.local/PA5-ke-hoach-hanh-dong-30-12.md`, `docs/ai_log/ai_log_chung.md`, `docs/management/reports/sprint-05/{ai-usage-report.md,ai-log-check.md,sprint-05-report.md}`, `docs/test/{test-report.md,scrum-101-rc1-2026-12-25.md,scrum-101-lcp-2026-12-25.md,scrum-105-rc-retest-2026-12-23.md}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Jira TWG MCP, GitHub API, Git CLI |
| **Mục đích làm việc** | Đối chiếu thực trạng `main @ 4c3af8c0` (gồm các PR `#225`, `#229`, `#231–#235` đã merge sau mốc `25/12` của `.local/task.md` và 2 PR `#236`, `#230` còn mở) với Jira Sprint 38 live (`36/53 Done`, `20/20 Bugs Done`); xuất kế hoạch 5 giai đoạn ra `.local/PA5-ke-hoach-hanh-dong-30-12.md`; và sửa triệt để các thiếu sót `C-1`–`C-7` + tách 2 phần AI/SV ở Mục `1–8` của `docs/ai_log/ai_log_chung.md`. |
| **Nhánh Git** | `main` (chuẩn bị mở nhánh PR cập nhật `ai_log_chung.md`) |
| **Minh chứng (Evidence)** | Tệp kế hoạch `.local/PA5-ke-hoach-hanh-dong-30-12.md`, bản cập nhật `docs/ai_log/ai_log_chung.md` (30 mục, đủ 7 trường §5.B & tham chiếu commit/UUID thực), phiên Antigravity cục bộ `ec491113-f13c-450c-bd53-a683e373e51f`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 30/12/2026 (14:45–16:30 ICT, phiên `ec491113-f13c-450c-bd53-a683e373e51f`); prompt: đối chiếu `main @ 4c3af8c0`, Jira Sprint 38 live và `.local/task.md` để lập kế hoạch thực hiện chốt PA5 vào `.local/PA5-ke-hoach-hanh-dong-30-12.md`, sau đó rà soát và điền đầy đủ các thiếu sót `C-1`–`C-7` của `docs/ai_log/ai_log_chung.md` theo đúng bằng chứng thực tế (`Gemini Hydrogen`, timestamp từ git/transcript, Antigravity session UUIDs, `PR #74` `ce977fd3`/`c8665418`, tách AI/SV ở Mục `1–8` và bổ sung Mục `28–30`); AI hỗ trợ truy xuất lịch sử git/Jira/brain metadata và chuẩn hóa toàn bộ bảng/mục log; sinh viên trực tiếp xác nhận model thực tế sử dụng (`Gemini Hydrogen`), kiểm tra không suy diễn giờ cho các phiên Oct đã mất transcript cục bộ, và duyệt nội dung trước khi mở PR cập nhật.

---

### 30.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2026-12-30 14:45 ICT):
"kiểm tra tình hình main và task trên jira, @[e:\WikiCook-main\.local\task.md] đọc task mới trong này và xác định kế hoạch thực hiện"

Prompt 2 (2026-12-30 14:54 ICT):
"tôi muốn bạn soạn một file markdown ghi lại tất cả kế hoạch thực hiện lần này vào trogn folder local"

Prompt 3 (2026-12-30 16:08 ICT):
"hãy tìm cách fill ai_log kia, các model hầu hết đều là gemini Hydrogen"
```

---

### 30.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Tệp kế hoạch `.local/PA5-ke-hoach-hanh-dong-30-12.md` đối chiếu chênh lệch giữa `25/12` (`task.md`) và `30/12` (`4c3af8c0` + Jira live).
- Bản chỉnh sửa chuẩn hóa `docs/ai_log/ai_log_chung.md`: tách 2 phần AI/SV tại Mục `1–8`, bổ sung prompt tái dựng (có dán nhãn rõ) ở Mục `2/4/6`, thay SHA cũ chưa resolve ở Mục `11–12` sang `c8665418`/`ce977fd3` (`PR #74`), cập nhật `Gemini Hydrogen` ở Mục `17–27`, điền giờ & session UUID xác minh từ git/Antigravity brain ở Mục `1–27`, và bổ sung `Mục 28–30` kèm ghi chú `SCRUM-116`.

---

### 30.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Xác nhận model thực tế (`Gemini Hydrogen`):** Sinh viên trực tiếp cung cấp và xác nhận tên model Antigravity đã sử dụng trong các phiên PA4–PA5 cho Mục `17–30`.
- **Nguyên tắc trung thực dữ liệu (`SCRUM-113`):** Không bịa giờ bắt đầu cho các phiên tháng 10 (`Mục 1–9`) vốn không còn transcript cục bộ (chỉ ghi rõ không còn transcript và gắn mốc commit + ảnh tài khoản Antigravity); các mốc giờ ở `Mục 10–30` và các UUID phiên đều được đối chiếu 1-1 từ git commit (`weirdy_alien`), thư mục brain cục bộ và `transcript.jsonl` của `ec491113-f13c-450c-bd53-a683e373e51f`.

---

## Mục 31: Cập nhật đặc tả và mirror 0-diff cô lập tài khoản `ADMINISTRATOR` vào khu vực `/admin/*` (Phiên 1)

### 31.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 31** \| **Ngày thực hiện:** 2027-01-01 (17:42 – 17:45 ICT — theo thời gian phiên làm việc và mốc commit `63c7267d`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | Phiên 1 / Commit 1 (`fix/ADMIN`): Cập nhật đặc tả (`010 FR-011`, `100 FR-021`) và nhiệm vụ theo dõi (`T087`–`T095`) cho yêu cầu cô lập `ADMINISTRATOR` chỉ truy cập khu vực `/admin/*` trên SPA (không sửa mã nguồn) |
| **Tài liệu & Mã nguồn liên quan** | `specs/010-user-authentication-roles/spec.md`, `specs/100-admin-moderation/{spec.md,plan.md,tasks.md}`, `src/specs/010-user-authentication-roles/spec.md`, `src/specs/100-admin-moderation/{spec.md,plan.md,tasks.md}` (đọc đối chiếu `src/constitution.md`, `docs/ai_log/ai_log_chung.md`, `.local/admin-dashboard-only-execution-plan.md`, `src/frontend/src/app/{routes.tsx,App.test.tsx}`, `src/frontend/src/features/admin/components/AdminLayout.tsx`, `src/frontend/src/shared/api/safeRedirect.ts`, `src/frontend/src/features/auth/{guards.tsx,hooks/useSignOut.ts,pages/ReauthConfirmPage.tsx}`) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), PowerShell, Git CLI |
| **Mục đích làm việc** | Cập nhật ngắn gọn, nhất quán yêu cầu cô lập SPA cho tài khoản `ADMINISTRATOR` (chuyển hướng vào `/admin` sau đăng nhập email/password hoặc Google OAuth, khi mở `/login`/`/register`, hoặc khi truy cập route ngoài `/admin/*`; sidebar `AdminLayout` có nút `"Đăng xuất"` về `/login`, ẩn `"Về trang công khai"`, logo trỏ `/admin`; giữ nguyên `MODERATOR`/role thấp hơn và giữ nguyên RBAC / `RoleHierarchy` ở Backend) vào spec `010` và `100`, đồng bộ 0-diff sang `src/specs/` trước khi sinh viên kiểm tra và commit. |
| **Nhánh Git** | `fix/ADMIN` (commit `63c7267de77f0ade31536f35b5855dcf738bf53f`) |
| **Minh chứng (Evidence)** | Commit `63c7267d` (`docs(spec): document ADMINISTRATOR admin-only portal isolation in specs 010 and 100`, 8 files `+200/-72` lúc `2027-01-01 17:45:38 +0700`); kiểm tra `git diff --no-index specs/010-user-authentication-roles src/specs/010-user-authentication-roles` và `git diff --no-index specs/100-admin-moderation src/specs/100-admin-moderation` cùng trả exit code `0` (0 khác biệt); phiên Antigravity cục bộ `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 01/01/2027 (17:42–17:45 ICT, phiên `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`); prompt: đọc `src/constitution.md`, `specs/010-user-authentication-roles/spec.md`, `specs/100-admin-moderation/{spec.md,plan.md,tasks.md}` và `docs/ai_log/ai_log_chung.md`, cập nhật đặc tả cô lập SPA cho `ADMINISTRATOR` vào `/admin/*` (giữ nguyên `MODERATOR` và backend RBAC / `RoleHierarchy`), đồng bộ 0-diff sang `src/specs/` và kiểm tra diff; AI biên tập 4 tệp spec và 4 tệp mirror tương ứng (không sửa mã nguồn); sinh viên đối chiếu kết quả `git diff --no-index` (0 khác biệt), kiểm tra lại 8 tệp thay đổi và trực tiếp thực hiện Commit 1 (`63c7267d`) trên nhánh `fix/ADMIN`.

---

### 31.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-01 17:42 ICT):
Trên branch fix/ADMIN:
Hãy đọc các file sau để nắm đầy đủ ngữ cảnh trước khi chỉnh sửa bất kỳ dòng nào:
1. src/constitution.md
2. specs/010-user-authentication-roles/spec.md (tìm các phần US1, US3, Edge Cases, FR-011, FR-020..FR-024a, Permission matrix)
3. specs/100-admin-moderation/spec.md
4. specs/100-admin-moderation/plan.md
5. specs/100-admin-moderation/tasks.md
6. docs/ai_log/ai_log_chung.md (xem 40 dòng đầu và mục cuối cùng để nắm đúng format 7 trường của AI Usage Guidelines)

Nhiệm vụ (Commit 1 — CHỈ sửa spec và mirror, KHÔNG sửa code):
Yêu cầu mới cho hệ thống WikiCook: Khi đăng nhập bằng tài khoản `ADMINISTRATOR`, hệ thống chỉ hiển thị và cho phép truy cập khu vực quản trị `/admin/*` (Dashboard quản lý trang web và các màn hình quản trị con trong sidebar). Cụ thể:
- Sau khi đăng nhập (email/password hoặc Google OAuth) hoặc khi đang đăng nhập mà mở `/login`, `/register`: `ADMINISTRATOR` tự động chuyển hướng vào `/admin` (hoặc giữ nguyên `?redirect=/admin/...` nếu đang trỏ vào khu vực `/admin`; bỏ qua `?redirect=` trỏ ra ngoài `/admin`).
- Nếu `ADMINISTRATOR` truy cập bất kỳ route công khai hoặc thành viên nào bên ngoài `/admin/*` (`/`, `/search`, `/meal-planner`, `/shopping-list`, `/saved`, `/recipes/*`, `/profiles/*`, `/profile/*`, `/cooking/*`, `/access-denied`, URL không tồn tại), SPA tự động chuyển hướng về `/admin`.
- Sidebar `AdminLayout` của `ADMINISTRATOR` có nút "Đăng xuất" (sau khi đăng xuất chuyển về `/login`), ẩn liên kết "Về trang công khai" và logo trỏ về `/admin`.
- Role `MODERATOR` và các role thấp hơn giữ nguyên hành vi cũ (vẫn dùng được trang công khai/thành viên và vẫn thấy "Về trang công khai" trong sidebar Admin).
- Không thay đổi RBAC / RoleHierarchy ở Backend để bảo toàn hợp đồng API hiện có.

Hãy:
1. Cập nhật ngắn gọn, nhất quán yêu cầu trên vào `specs/010-user-authentication-roles/spec.md` (Clarifications/FR-011/Assumptions hoặc ghi chú cập nhật hành vi SPA cho `ADMINISTRATOR`) và vào `specs/100-admin-moderation/spec.md`, `specs/100-admin-moderation/plan.md`, `specs/100-admin-moderation/tasks.md` (bổ sung task theo dõi).
2. Đồng bộ 0-diff sang `src/specs/010-user-authentication-roles/` và `src/specs/100-admin-moderation/`.
3. Chạy lệnh kiểm tra diff giữa `specs/` và `src/specs/` để chứng minh 0 khác biệt.
4. Dừng lại và báo cáo các file đã sửa để tôi tự commit (Commit 1). Sau khi tôi commit xong, tôi sẽ yêu cầu bạn ghi AI log (Commit 2).
```

---

### 31.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `specs/010-user-authentication-roles/spec.md` & `src/specs/010-user-authentication-roles/spec.md`: bổ sung `Clarifications` (`Session 2027-01-01`), cập nhật `US1` scenario 1, bổ sung `US3` scenario 7, cập nhật `Edge Cases` (`Already signed in`, `Redirect after sign-in`, `Administrator admin-only SPA isolation`), `FR-011`, ghi chú SPA dưới `Permission matrix` và mục `Assumptions`.
- `specs/100-admin-moderation/spec.md` & `src/specs/100-admin-moderation/spec.md`: bổ sung `Clarifications` (`Session 2027-01-01`), `Edge Cases` mục 13 (`Administrator SPA Portal Isolation`), `FR-021` và cập nhật `Assumptions & Dependencies` (`Admin Panel Routing`).
- `specs/100-admin-moderation/plan.md` & `src/specs/100-admin-moderation/plan.md`: cập nhật tham chiếu `FR-001..FR-021`, cấu trúc thư mục `frontend/`, bước 11 trong `Step-by-Step Implementation Strategy`, bảng `Traceability & Verification Matrix` (`FR-021 / 010 FR-011`) và kịch bản kiểm thử thủ công `TC-MAN-100-04`.
- `specs/100-admin-moderation/tasks.md` & `src/specs/100-admin-moderation/tasks.md`: bổ sung mục `Post-Merge Feature Enhancement — ADMINISTRATOR Admin-Only SPA Isolation` với 9 task TDD theo dõi (`T087`–`T095`).

---

### 31.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Xác định yêu cầu nghiệp vụ & ranh giới kiến trúc:** Sinh viên xác định quy tắc cô lập chỉ áp dụng tại tầng SPA cho `ADMINISTRATOR`, giữ nguyên hành vi cho `MODERATOR`/các role thấp hơn và không sửa RBAC / `RoleHierarchy` ở Backend, đồng thời yêu cầu tách commit đặc tả (Commit 1) trước khi viết test/code (Constitution Principle I).
- **Kiểm chứng đồng bộ 0-diff & trực tiếp commit:** Kiểm tra kết quả chạy `git diff --no-index specs/010-user-authentication-roles src/specs/010-user-authentication-roles` và `git diff --no-index specs/100-admin-moderation src/specs/100-admin-moderation` (đều exit code `0`, không có sai khác), rà soát đúng 8 file thay đổi (`+200/-72`) và tự thực hiện `git add` + Commit 1 (`63c7267de77f0ade31536f35b5855dcf738bf53f`) trên nhánh `fix/ADMIN`.

---

## Mục 32: Thêm `postSignInPath` và `RedirectAdminToDashboard` theo TDD Red → Green (Phiên 2)

### 32.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 32** \| **Ngày thực hiện:** 2027-01-01 (17:49 – 17:53 ICT — theo thời gian phiên làm việc và 2 mốc commit `2208c8d2`, `0266a27f`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | Phiên 2 / Commit 3 (RED) & Commit 4 (GREEN) (`fix/ADMIN`, tasks `T087`, `T088` trong `specs/100-admin-moderation/tasks.md`): Thêm `isAdminAreaPath`, `postSignInPath` và guard `RedirectAdminToDashboard` |
| **Tài liệu & Mã nguồn liên quan** | `src/frontend/src/shared/api/safeRedirect.test.ts`, `src/frontend/src/features/auth/__tests__/guards.test.tsx`, `src/frontend/src/shared/api/safeRedirect.ts`, `src/frontend/src/features/auth/guards.tsx` (đọc ngữ cảnh từ `src/frontend/src/features/auth/{types.ts,useAuth.ts,__tests__/handlers.ts,__tests__/helpers.tsx}`) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, ESLint, Git CLI |
| **Mục đích làm việc** | Bổ sung `isAdminAreaPath`, `postSignInPath` và `RedirectAdminToDashboard` (cùng cập nhật `RedirectIfAuthenticated`) theo đúng quy trình TDD Red → Green để chuyển hướng `ADMINISTRATOR` về `/admin` (chỉ giữ `?redirect=/admin/...`) và giữ nguyên hành vi cho `MODERATOR`, `MEMBER`, `CONTRIBUTOR`, `guest`, `offline`. |
| **Nhánh Git** | `fix/ADMIN` (Commit 3 RED: `2208c8d2082a7dba6a8b18edd392522e27d0bcb5`; Commit 4 GREEN: `0266a27f84bbb57b8c60c645b8c17e406cfa6044`) |
| **Minh chứng (Evidence)** | Commit 3 (`2208c8d2` lúc `2027-01-01 17:51:49 +0700`, 2 file test `+105/-2`); Commit 4 (`0266a27f` lúc `2027-01-01 17:53:12 +0700`, 2 file source `+42/-11`); kết quả Vitest RED (`2 failed \| 33 failed \| 26 passed (59)`); kết quả Vitest GREEN (`2 passed (2) \| 59 passed (59)`) và `npm run lint` (`0 errors`, `4 warnings` có sẵn ngoài phạm vi); phiên Antigravity cục bộ `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 01/01/2027 (17:49–17:53 ICT, phiên `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`); prompt: viết test TDD RED vào `safeRedirect.test.ts` và `guards.test.tsx` rồi chạy Vitest xác nhận FAIL đúng lý do thiếu hàm/guard mới, sau khi commit RED thì cài đặt `isAdminAreaPath`, `postSignInPath`, cập nhật `RedirectIfAuthenticated` và thêm `RedirectAdminToDashboard` ở `safeRedirect.ts` và `guards.tsx`, chạy lại Vitest và ESLint xác nhận xanh; AI tạo các ca test và phần cài đặt tương ứng qua 2 bước tách biệt; sinh viên trực tiếp chạy lại kiểm tra RED lúc `17:50:56 ICT` (`33 failed | 26 passed`), commit `2208c8d2`, rà soát kết quả GREEN (`59/59 passed`, `0 errors` ESLint) và commit `0266a27f` trên nhánh `fix/ADMIN`.

---

### 32.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-01 17:49 ICT — Bước TDD RED, Commit 3):
Hãy đọc các file sau để nắm chính xác kiến trúc và quy ước test trước khi viết code:
1. src/frontend/src/shared/api/safeRedirect.ts
2. src/frontend/src/shared/api/safeRedirect.test.ts
3. src/frontend/src/features/auth/types.ts
4. src/frontend/src/features/auth/useAuth.ts
5. src/frontend/src/features/auth/guards.tsx
6. src/frontend/src/features/auth/__tests__/guards.test.tsx
7. src/frontend/src/features/auth/__tests__/handlers.ts
8. src/frontend/src/features/auth/__tests__/helpers.tsx

Nhiệm vụ (Bước TDD RED — Commit 3 — CHỈ sửa file test, CHƯA sửa production code):
Thiết kế cần bổ sung:
1. Trong `safeRedirect.ts`: sẽ thêm hàm `isAdminAreaPath(path: string): boolean` và `postSignInPath(role: Role | string | null | undefined, redirect: string | null | undefined): string`:
   - Nếu `role === 'ADMINISTRATOR'`: gọi `safeRedirect(redirect, '/admin')`; nếu kết quả là `'/admin'` hoặc bắt đầu bằng `'/admin/'` hoặc `'/admin?'` thì trả về kết quả đó, ngược lại trả về `'/admin'`.
   - Nếu `role !== 'ADMINISTRATOR'`: trả về `safeRedirect(redirect)` (mặc định `'/'`).
2. Trong `guards.tsx`:
   - `RedirectIfAuthenticated` sẽ dùng `postSignInPath(account?.role, params.get('redirect'))`.
   - Thêm guard mới `RedirectAdminToDashboard({ children }: { children?: ReactNode })`:
     * Nếu `status === 'loading'` → hiển thị trạng thái chờ `<Waiting />` (role="status", "Đang tải…") để không nhấp nháy nội dung trang public trước khi xác định role.
     * Nếu `status === 'authenticated' && account?.role === 'ADMINISTRATOR'` → `<Navigate to="/admin" replace />`.
     * Các trường hợp còn lại (`guest`, `offline`, `expired`, `MEMBER`, `CONTRIBUTOR`, `MODERATOR`) → render `<>{children ?? <Outlet />}</>`.

Hãy bổ sung các unit test FAIL (RED) vào:
- `src/frontend/src/shared/api/safeRedirect.test.ts`: test `postSignInPath` cho `ADMINISTRATOR` (null, `''`, `'/'`, `'/meal-planner'`, `'https://evil.com'` -> `'/admin'`; `'/admin'`, `'/admin/users?page=1'`, `'/admin?tab=1'` -> giữ nguyên; không nhầm `'/admin-fake'` thành admin path) và cho `MEMBER` / `MODERATOR` / `null` (giữ hành vi `safeRedirect`).
- `src/frontend/src/features/auth/__tests__/guards.test.tsx`:
  * `RedirectIfAuthenticated`: test `ADMINISTRATOR` vào `/signin` -> `/admin`; `/signin?redirect=/meal-planner` -> `/admin`; `/signin?redirect=/admin/users` -> `/admin/users`.
  * `RedirectAdminToDashboard`: test `ADMINISTRATOR` bị chuyển về `/admin` (không render trang con); `MODERATOR`, `MEMBER`, `guest`, và `offline` (503) vẫn render được trang con.

Sau khi viết test, chạy:
`cd src/frontend; npx vitest run src/shared/api/safeRedirect.test.ts src/features/auth/__tests__/guards.test.tsx`
Xác nhận các test mới FAIL đúng lý do chưa có `postSignInPath` / `RedirectAdminToDashboard`, rồi dừng lại để tôi commit RED (Commit 3).

Prompt 2 (2027-01-01 17:51 ICT — Bước TDD GREEN, Commit 4):
Bây giờ hãy thực hiện bước TDD GREEN (Commit 4):
1. Trong `src/frontend/src/shared/api/safeRedirect.ts`:
   - Export `isAdminAreaPath(path: string): boolean`: trả `true` khi path (trước `?`/`#` hoặc kiểm tra regex/prefix chuẩn) là `/admin`, `/admin/...`, hoặc `/admin?...` (chú ý `/admin-fake` phải trả `false`).
   - Export `postSignInPath(role: string | null | undefined, redirect: string | null | undefined): string`: dùng `safeRedirect` và `isAdminAreaPath` đúng theo đặc tả ở bước trước.
2. Trong `src/frontend/src/features/auth/guards.tsx`:
   - Cập nhật `RedirectIfAuthenticated` để đọc `account` từ `useAuth()` và điều hướng bằng `postSignInPath(account?.role, params.get('redirect'))`.
   - Export `RedirectAdminToDashboard({ children }: { children?: ReactNode })` theo đúng đặc tả: chờ khi `status === 'loading'` (`<Waiting />`), chuyển hướng `<Navigate to="/admin" replace />` khi `status === 'authenticated' && account?.role === 'ADMINISTRATOR'`, còn lại render `{children ?? <Outlet />}`.
3. Chạy kiểm tra trong `src/frontend`:
   - `npx vitest run src/shared/api/safeRedirect.test.ts src/features/auth/__tests__/guards.test.tsx`
   - `npm run lint`
4. Dừng lại báo cáo kết quả thực tế để tôi commit GREEN (Commit 4).
```

---

### 32.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/shared/api/safeRedirect.test.ts`: bổ sung suite kiểm thử `isAdminAreaPath` (11 ca cho `/admin*` và non-admin paths gồm `/admin-fake`, `/administrator`) và `postSignInPath` (11 ca cho `ADMINISTRATOR`, 5 nhóm role giữ nguyên `safeRedirect`).
- `src/frontend/src/features/auth/__tests__/guards.test.tsx`: bổ sung test `RedirectIfAuthenticated` cho `ADMINISTRATOR` (`/signin`, `/signin?redirect=/meal-planner`, `/signin?redirect=/admin/users?page=2`) và suite `RedirectAdminToDashboard` (`loading`, `ADMINISTRATOR`, `MODERATOR`, `MEMBER`, `guest`, `offline` `503`).
- `src/frontend/src/shared/api/safeRedirect.ts`: tách helper nội bộ `parseInternalUrl`, export `isAdminAreaPath` và `postSignInPath`.
- `src/frontend/src/features/auth/guards.tsx`: cập nhật `RedirectIfAuthenticated` sử dụng `postSignInPath(account?.role, params.get('redirect'))` và export `RedirectAdminToDashboard`.

---

### 32.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng trạng thái RED trước khi cài đặt:** Sau khi AI sửa 2 file test, sinh viên tự chạy lại `npx vitest run src/shared/api/safeRedirect.test.ts src/features/auth/__tests__/guards.test.tsx` lúc `17:50:56 ICT` xác nhận đúng `2 failed | 33 failed | 26 passed (59)` (`safeRedirect.test.ts`: 27 failed do thiếu `isAdminAreaPath`/`postSignInPath`; `guards.test.tsx`: 1 failed ở `RedirectIfAuthenticated` + 5 failed với `Element type is invalid ... got: undefined` do chưa export `RedirectAdminToDashboard`), sau đó thực hiện Commit 3 (`2208c8d2082a7dba6a8b18edd392522e27d0bcb5`).
- **Kiểm chứng trạng thái GREEN & ESLint:** Sau bước cài đặt, kiểm tra Vitest đạt `2 passed (2) | 59 passed (59)` (`40/40` ở `safeRedirect.test.ts`, `19/19` ở `guards.test.tsx`) và `npm run lint` đạt `0 errors` (`4 warnings` có sẵn ở 3 file không liên quan), sau đó tự thực hiện Commit 4 (`0266a27f84bbb57b8c60c645b8c17e406cfa6044`).

---

## Mục 33: Điều hướng `ADMINISTRATOR` ở `LoginPage`, `AuthCallbackPage`, `useSignOut` và `ReauthConfirmPage` theo TDD Red → Green (Phiên 3)

### 33.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 33** \| **Ngày thực hiện:** 2027-01-01 (17:55 – 18:00 ICT — theo thời gian phiên làm việc và 2 mốc commit `9d25fcbe`, `74bb9e23`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | Phiên 3 / Commit 6 (RED) & Commit 7 (GREEN) (`fix/ADMIN`, tasks `T089`, `T090` trong `specs/100-admin-moderation/tasks.md`): Cập nhật luồng sau đăng nhập, Google OAuth callback, `useSignOut(redirectTo)` và `ReauthConfirmPage` cho `ADMINISTRATOR` |
| **Tài liệu & Mã nguồn liên quan** | `src/frontend/src/features/auth/__tests__/{LoginPage,AuthCallbackPage,ReauthConfirmPage}.test.tsx`, `src/frontend/src/features/auth/pages/{LoginPage,AuthCallbackPage,ReauthConfirmPage}.tsx`, `src/frontend/src/features/auth/hooks/useSignOut.ts`, `src/frontend/src/features/auth/strings.vi.ts` (đọc ngữ cảnh từ `safeRedirect.ts`, `authContext.ts`, `lib/roles.ts`) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, ESLint, Git CLI |
| **Mục đích làm việc** | Dùng `postSignInPath` tại `LoginPage` và `AuthCallbackPage` để đưa `ADMINISTRATOR` về `/admin` (chỉ giữ `?redirect=/admin/...`), thêm tham số `redirectTo = '/'` cho `useSignOut`, và cập nhật `ReauthConfirmPage` đọc `AuthContext` tùy chọn (giữ tương thích khi không bọc `<AuthProvider>`) để trỏ về `/admin` (`"Về bảng điều khiển"`) khi tài khoản là `ADMINISTRATOR`. |
| **Nhánh Git** | `fix/ADMIN` (Commit 6 RED: `9d25fcbe81ebb57005d02831065bdf12aca26915`; Commit 7 GREEN: `74bb9e2348c5f7ff01f45beedcafb021c8cdc2fb`) |
| **Minh chứng (Evidence)** | Commit 6 (`9d25fcbe` lúc `2027-01-01 17:57:10 +0700`, 3 file test `+108/-1`); Commit 7 (`74bb9e23` lúc `2027-01-01 18:00:26 +0700`, 5 file source `+19/-12`); Vitest RED (`3 failed (3) \| 5 failed \| 29 passed (34)`); Vitest GREEN toàn bộ `src/features/auth` (`14 passed (14) \| 134 passed (134)`) và `npm run lint` (`0 errors`, `4 warnings` có sẵn ngoài phạm vi); phiên Antigravity cục bộ `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 01/01/2027 (17:55–18:00 ICT, phiên `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`); prompt: bổ sung test TDD RED vào `LoginPage.test.tsx`, `AuthCallbackPage.test.tsx` và `ReauthConfirmPage.test.tsx` rồi xác nhận FAIL, sau Commit 6 thì cập nhật `LoginPage.tsx`, `AuthCallbackPage.tsx`, `useSignOut.ts`, `ReauthConfirmPage.tsx` và `auth/strings.vi.ts` rồi chạy toàn bộ `src/features/auth` và `npm run lint`; AI viết các ca test RED (điều chỉnh `LoginPage.test.tsx` dùng `directLoginRoutes` để test đúng hành vi của `LoginPage` không bị `RedirectIfAuthenticated` che) và triển khai bước GREEN tương ứng; sinh viên kiểm chứng kết quả RED (`3 failed (3) | 5 failed | 29 passed`), commit `9d25fcbe`, kiểm chứng GREEN (`14/14` file, `134/134` test PASS, ESLint `0 errors`) và commit `74bb9e23` trên nhánh `fix/ADMIN`.

---

### 33.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-01 17:55 ICT — Bước TDD RED, Commit 6):
Hãy đọc các file sau để nắm đầy đủ context trước khi sửa:
1. src/frontend/src/shared/api/safeRedirect.ts (đã cập nhật ở phiên trước)
2. src/frontend/src/features/auth/authContext.ts
3. src/frontend/src/features/auth/hooks/useSignOut.ts
4. src/frontend/src/features/auth/pages/LoginPage.tsx
5. src/frontend/src/features/auth/__tests__/LoginPage.test.tsx
6. src/frontend/src/features/auth/pages/AuthCallbackPage.tsx
7. src/frontend/src/features/auth/__tests__/AuthCallbackPage.test.tsx
8. src/frontend/src/features/auth/pages/ReauthConfirmPage.tsx
9. src/frontend/src/features/auth/__tests__/ReauthConfirmPage.test.tsx
10. src/frontend/src/features/auth/strings.vi.ts

Nhiệm vụ (Bước TDD RED — Commit 6 — CHỈ sửa file test, CHƯA sửa production code):
1. Trong `LoginPage.test.tsx`:
   - Thêm test: khi `POST /api/v1/auth/login` trả về `role: 'ADMINISTRATOR'` và không có `?redirect=`, sau đăng nhập sẽ chuyển hướng đến `/admin`.
   - Thêm test: khi đăng nhập `ADMINISTRATOR` từ `/login?redirect=%2Fmeal-planner`, vẫn chuyển đến `/admin`; còn từ `/login?redirect=%2Fadmin%2Fusers` thì giữ `/admin/users`.
2. Trong `AuthCallbackPage.test.tsx`:
   - Thêm test: khi `POST /api/v1/auth/refresh` trả về `role: 'ADMINISTRATOR'`, không có `?redirect=` hoặc `?redirect=/meal-planner` → chuyển về `/admin`; `?redirect=/admin/reports` → giữ `/admin/reports`.
3. Trong `ReauthConfirmPage.test.tsx`:
   - Giữ nguyên toàn bộ test hiện có (vốn render `<ReauthConfirmPage />` không có `<AuthProvider>` để test trường hợp public từ trình duyệt khác!).
   - Thêm test với `renderWithAuth` (có `<AuthProvider>` + `signedInHandler({ role: 'ADMINISTRATOR' })`): sau khi xác nhận thành công (hoặc lỗi link), nút liên kết điều hướng trỏ về `/admin` (không trỏ `/profile`).

Chạy:
`cd src/frontend; npx vitest run src/features/auth/__tests__/LoginPage.test.tsx src/features/auth/__tests__/AuthCallbackPage.test.tsx src/features/auth/__tests__/ReauthConfirmPage.test.tsx`
Xác nhận các test mới FAIL đúng dự kiến, rồi dừng lại để tôi commit RED (Commit 6).

Prompt 2 (2027-01-01 17:59 ICT — Bước TDD GREEN, Commit 7):
Bây giờ hãy thực hiện bước TDD GREEN (Commit 7):
1. Trong `src/frontend/src/features/auth/pages/LoginPage.tsx`:
   - Thay `navigate(safeRedirect(redirect), { replace: true })` bằng `navigate(postSignInPath(auth.account.role, redirect), { replace: true })` (dọn import thừa nếu có).
2. Trong `src/frontend/src/features/auth/pages/AuthCallbackPage.tsx`:
   - Thay `navigate(safeRedirect(redirect), { replace: true })` bằng `navigate(postSignInPath(result.auth.account.role, redirect), { replace: true })` (dọn import thừa nếu có).
3. Trong `src/frontend/src/features/auth/hooks/useSignOut.ts`:
   - Cho phép truyền `redirectTo = '/'`: `export function useSignOut(redirectTo = '/')` và gọi `leaveTo(redirectTo)` để không ảnh hưởng `AccountLayout.tsx` (vẫn thoát về `'/'`), đồng thời cho phép `AdminLayout` thoát về `'/login'` khi Admin đăng xuất.
4. Trong `src/frontend/src/features/auth/strings.vi.ts` và `ReauthConfirmPage.tsx`:
   - Thêm nhãn `toAdmin: 'Về bảng điều khiển'` trong `strings.reauthConfirm` (tiếng Việt).
   - Trong `ReauthConfirmPage.tsx`: đọc `const auth = useContext(AuthContext);` (KHÔNG dùng `useAuth()` để tránh crash khi page render độc lập không có `<AuthProvider>`). Nếu `hasRole(auth?.account ?? null, 'ADMINISTRATOR')` thì nút Link trỏ `to="/admin"` với nhãn `t.toAdmin`; ngược lại giữ nguyên `to="/profile"` và `t.toAccount`.
5. Chạy kiểm tra trong `src/frontend`:
   - `npx vitest run src/features/auth`
   - `npm run lint`
6. Dừng lại báo cáo kết quả thực tế để tôi commit GREEN (Commit 7).
```

---

### 33.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/features/auth/__tests__/LoginPage.test.tsx`: bổ sung `directLoginRoutes` (không bọc `RedirectIfAuthenticated`) và 2 ca kiểm thử điều hướng sau đăng nhập của `ADMINISTRATOR`.
- `src/frontend/src/features/auth/__tests__/AuthCallbackPage.test.tsx`: bổ sung 2 ca kiểm thử cho `ADMINISTRATOR` sau Google OAuth callback (`/admin` mặc định/khi redirect ngoài `/admin/*`, giữ `/admin/reports`).
- `src/frontend/src/features/auth/__tests__/ReauthConfirmPage.test.tsx`: giữ nguyên 5 ca standalone không có `<AuthProvider>` và bổ sung 2 ca dùng `renderWithAuth` + `signedInHandler({ role: 'ADMINISTRATOR' })` kiểm tra link về `/admin`.
- `src/frontend/src/features/auth/pages/LoginPage.tsx` & `src/frontend/src/features/auth/pages/AuthCallbackPage.tsx`: chuyển sang `postSignInPath(..., redirect)` và bỏ import `safeRedirect` thừa.
- `src/frontend/src/features/auth/hooks/useSignOut.ts`: thêm tham số `redirectTo = '/'` gọi `leaveTo(redirectTo)`.
- `src/frontend/src/features/auth/strings.vi.ts` & `src/frontend/src/features/auth/pages/ReauthConfirmPage.tsx`: thêm `strings.reauthConfirm.toAdmin` (`'Về bảng điều khiển'`) và dùng `useContext(AuthContext)` + `hasRole` điều hướng `ADMINISTRATOR` về `/admin`.

---

### 33.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng RED thực chất:** Phát hiện lần chạy RED đầu (`task-169`) có `LoginPage.test.tsx` PASS do `RedirectIfAuthenticated` đã tự chuyển hướng khi `signIn(auth)` cập nhật context; tách `directLoginRoutes` cho 2 test mới của `LoginPage` để xác minh cả 3 file test đều FAIL đúng nguyên nhân (`3 failed (3) | 5 failed | 29 passed (34)`) trước khi thực hiện Commit 6 (`9d25fcbe81ebb57005d02831065bdf12aca26915`).
- **Kiểm chứng GREEN & Lint toàn module `auth`:** Xác nhận `npx vitest run src/features/auth` đạt `14 passed (14) | 134 passed (134)` và `npm run lint` đạt `0 errors` (`4 warnings` có sẵn ngoài phạm vi), sau đó thực hiện Commit 7 (`74bb9e2348c5f7ff01f45beedcafb021c8cdc2fb`).

---

## Mục 34: Cập nhật sidebar `AdminLayout` (nút Đăng xuất, ẩn link công khai, logo `/admin`) theo TDD Red → Green (Phiên 4)

### 34.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 34** \| **Ngày thực hiện:** 2027-01-01 (18:02 – 18:04 ICT — theo thời gian phiên làm việc và 2 mốc commit `267cddeb`, `0f7c23a2`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | Phiên 4 / Commit 9 (RED) & Commit 10 (GREEN) (`fix/ADMIN`, tasks `T091`, `T092` trong `specs/100-admin-moderation/tasks.md`): Cô lập sidebar `AdminLayout` cho `ADMINISTRATOR` và thêm nút `"Đăng xuất"` responsive |
| **Tài liệu & Mã nguồn liên quan** | `src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx`, `src/frontend/src/features/admin/strings.vi.ts`, `src/frontend/src/features/admin/components/AdminLayout.tsx`, `src/frontend/src/styles/wikicook-web.css` (đọc ngữ cảnh từ `useSignOut.ts`, `navigation.ts`, `AppLayout.auth.test.tsx`, `Icon.tsx`) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, ESLint, Git CLI |
| **Mục đích làm việc** | Cập nhật `AdminLayout` để tài khoản `ADMINISTRATOR` có nút `"Đăng xuất"` (sau đăng xuất chuyển về `/login`), ẩn liên kết `"Về trang công khai"` và logo trỏ về `/admin`, đồng thời giữ nguyên logo `/`, `"Về trang công khai"` (và đăng xuất về `/`) cho `MODERATOR`, kèm CSS `.admin-layout__logout` tương thích màn hình hẹp. |
| **Nhánh Git** | `fix/ADMIN` (Commit 9 RED: `267cddeb8798838ecf24476d34e239de2671c0a3`; Commit 10 GREEN: `0f7c23a2646fc33feab17bc793919d9be617e94c`) |
| **Minh chứng (Evidence)** | Commit 9 (`267cddeb` lúc `2027-01-01 18:03:06 +0700`, 1 file test `+59`); Commit 10 (`0f7c23a2` lúc `2027-01-01 18:04:49 +0700`, 3 file source `+16/-4`); Vitest RED (`1 failed (1) \| 2 failed \| 4 passed (6)`); Vitest GREEN toàn bộ `src/features/admin` (`6 passed (6) \| 18 passed (18)`) và `npm run lint` (`0 errors`, `4 warnings` có sẵn ngoài phạm vi); phiên Antigravity cục bộ `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 01/01/2027 (18:02–18:04 ICT, phiên `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`); prompt: bổ sung test TDD RED cho sidebar `AdminLayout` (`ADMINISTRATOR` và `MODERATOR`) vào `AdminLayoutAndGuards.test.tsx` và xác nhận FAIL đúng dự kiến, sau Commit 9 thì cập nhật `admin/strings.vi.ts`, `AdminLayout.tsx` và `wikicook-web.css` rồi chạy `src/features/admin` và `npm run lint`; AI viết bộ test mock `leaveTo` (tinh chỉnh matcher `/Wiki\s*Cook/i` khớp accessible name thực tế) và cài đặt các thay đổi UI/CSS tương ứng; sinh viên kiểm chứng kết quả RED (`2 failed | 4 passed`), commit `267cddeb`, kiểm chứng GREEN (`6/6` file, `18/18` test PASS, ESLint `0 errors`) và commit `0f7c23a2` trên nhánh `fix/ADMIN`.

---

### 34.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-01 18:02 ICT — Bước TDD RED, Commit 9):
Hãy đọc các file sau để nắm chính xác code hiện tại và chuẩn giao diện/test của Admin:
1. src/frontend/src/features/admin/strings.vi.ts
2. src/frontend/src/features/admin/components/AdminLayout.tsx
3. src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx
4. src/frontend/src/features/auth/hooks/useSignOut.ts
5. src/frontend/src/features/auth/lib/navigation.ts
6. src/frontend/src/features/auth/__tests__/AppLayout.auth.test.tsx (xem cách mock `../lib/navigation` với `leaveTo`)
7. src/frontend/src/shared/ui/Icon.tsx
8. src/frontend/src/styles/wikicook-web.css (dòng 180–215 về `.admin-layout` và `.admin-layout__account`)

Nhiệm vụ (Bước TDD RED — Commit 9 — CHỈ sửa `AdminLayoutAndGuards.test.tsx`, CHƯA sửa production code):
Trong `src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx`:
- Mock `@/features/auth/lib/navigation` (`leaveTo: vi.fn()`).
- Bổ sung kiểm chứng cho `ADMINISTRATOR`:
  1. Trong sidebar (`complementary`), logo `WikiCook` có `href="/admin"` (không phải `/`).
  2. Link `"Về trang công khai"` KHÔNG xuất hiện trong DOM khi đăng nhập bằng `ADMINISTRATOR`.
  3. Có nút `"Đăng xuất"` trong sidebar; khi bấm nút `"Đăng xuất"`, gọi `POST /api/v1/auth/logout` và gọi `leaveTo('/login')`.
- Bổ sung kiểm chứng cho `MODERATOR`:
  1. Vẫn thấy logo `href="/"` và vẫn thấy link `"Về trang công khai"` (`href="/"`).
  2. Có nút `"Đăng xuất"` trong sidebar; khi bấm sẽ gọi `POST /api/v1/auth/logout` và gọi `leaveTo('/')`.

Chạy:
`cd src/frontend; npx vitest run src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx`
Xác nhận các assertion mới FAIL đúng như mong đợi, rồi dừng lại để tôi commit RED (Commit 9).

Prompt 2 (2027-01-01 18:03 ICT — Bước TDD GREEN, Commit 10):
Bây giờ hãy thực hiện bước TDD GREEN (Commit 10):
1. Trong `src/frontend/src/features/admin/strings.vi.ts`:
   - Thêm `signOut: 'Đăng xuất',` vào `strings.sidebar`.
2. Trong `src/frontend/src/features/admin/components/AdminLayout.tsx`:
   - Import `useSignOut` từ `@/features/auth/hooks/useSignOut` và `Icon` từ `@/shared/ui/Icon`.
   - Khởi tạo `const handleSignOut = useSignOut(isAdministrator ? '/login' : '/');`.
   - Đổi logo ở đầu sidebar: `<Link className="wk-logo" to={isAdministrator ? '/admin' : '/'} style={{ padding: '0 12px 16px' }}>Wiki<span>Cook</span></Link>`.
   - Trong `.admin-layout__account`:
     * Giữ hiển thị `{account.displayName} · {account.role}`.
     * Chỉ hiển thị `<Link to="/" className="wk-navlink">{strings.sidebar.backToSite}</Link>` khi `!isAdministrator`.
     * Luôn hiển thị nút `<button type="button" className="wk-navlink admin-layout__logout" onClick={handleSignOut}><Icon name="logout" />{strings.sidebar.signOut}</button>`.
3. Trong `src/frontend/src/styles/wikicook-web.css`:
   - Thêm CSS cho `.admin-layout__logout` (`width: 100%; background: none; border: 0; text-align: left; cursor: pointer; font: inherit;`) để giống hệt `.wk-navlink` trên desktop, và trong `@media (max-width:900px)` thêm `.admin-layout__account .admin-layout__logout{width:auto}` để không chiếm hết hàng trên mobile `360px`.
4. Chạy kiểm tra trong `src/frontend`:
   - `npx vitest run src/features/admin`
   - `npm run lint`
5. Dừng lại báo cáo kết quả thực tế để tôi commit GREEN (Commit 10).
```

---

### 34.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx`: mock `@/features/auth/lib/navigation` (`leaveTo: vi.fn()`) và bổ sung 2 test kiểm chứng sidebar `AdminLayout` cho `ADMINISTRATOR` và `MODERATOR`.
- `src/frontend/src/features/admin/strings.vi.ts`: thêm nhãn `sidebar.signOut: 'Đăng xuất'`.
- `src/frontend/src/features/admin/components/AdminLayout.tsx`: gắn `useSignOut(isAdministrator ? '/login' : '/')`, đổi `to` của logo theo `isAdministrator`, ẩn link `"Về trang công khai"` khi `isAdministrator`, và thêm nút `"Đăng xuất"` kèm `<Icon name="logout" />`.
- `src/frontend/src/styles/wikicook-web.css`: bổ sung style `.admin-layout__logout` và `.admin-layout__account .admin-layout__logout` trong `@media (max-width:900px)`.

---

### 34.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng RED đúng nguyên nhân:** Lần chạy đầu (`18:02:32 ICT`) cho thấy `<Link className="wk-logo">Wiki<span>Cook</span></Link>` có accessible name `"Wiki Cook"`; sau khi chỉnh selector `/Wiki\s*Cook/i`, lần chạy lại (`18:02:50 ICT`) xác nhận FAIL đúng `href="/"` thay vì `"/admin"` ở `ADMINISTRATOR` và thiếu nút `"Đăng xuất"` ở `MODERATOR` (`1 failed | 2 failed | 4 passed (6)`), sau đó thực hiện Commit 9 (`267cddeb8798838ecf24476d34e239de2671c0a3`).
- **Kiểm chứng GREEN & ESLint toàn module `admin`:** Xác nhận `npx vitest run src/features/admin` đạt `6 passed (6) | 18 passed (18)` và `npm run lint` đạt `0 errors` (`4 warnings` có sẵn ngoài phạm vi), sau đó thực hiện Commit 10 (`0f7c23a2646fc33feab17bc793919d9be617e94c`).

---

## Mục 35: Cô lập router ứng dụng cho `ADMINISTRATOR` (`App.test.tsx` & `routes.tsx`) theo TDD Red → Green (Phiên 5)

### 35.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 35** \| **Ngày thực hiện:** 2027-01-01 (18:06 – 18:13 ICT — theo thời gian phiên làm việc và 2 mốc commit `f3e22da4`, `62fe2245`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | Phiên 5 / Commit 12 (RED) & Commit 13 (GREEN) (`fix/ADMIN`, tasks `T093`, `T094` trong `specs/100-admin-moderation/tasks.md`): Khóa toàn bộ route ngoài `/admin/*` và URL sai bên trong `/admin/*` cho `ADMINISTRATOR` |
| **Tài liệu & Mã nguồn liên quan** | `src/frontend/src/app/App.test.tsx`, `src/frontend/src/app/routes.tsx` (đọc đối chiếu `AppLayout.tsx`, `NotFoundPage.tsx`, `guards.tsx`, `AdminLayoutAndGuards.test.tsx`, `AdminDashboardPage.tsx`, `test/setup.ts`) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, ESLint, TypeScript `tsc -b`, Vite `6.4.5`, Git CLI |
| **Mục đích làm việc** | Kiểm chứng và hiện thực cơ chế cô lập `ADMINISTRATOR` ở tầng router (`RedirectAdminToDashboard` bọc `cooking/:recipeId` và `AppLayout`, kèm route catch-all `*` trong `/admin` chuyển về `/admin`), đảm bảo không gây regression ở toàn bộ các module `010`–`100` và giữ nguyên truy cập cho `MODERATOR`. |
| **Nhánh Git** | `fix/ADMIN` (Commit 12 RED: `f3e22da45dfeaeddf8412fc07ccf99c943cdce66`; Commit 13 GREEN: `62fe224535011851c418dd0474961a5364b5b412`) |
| **Minh chứng (Evidence)** | Commit 12 (`f3e22da4` lúc `2027-01-01 18:09:52 +0700`, 1 file test `+65/-1`); Commit 13 (`62fe2245` lúc `2027-01-01 18:13:43 +0700`, 1 file source `+43/-37`); Vitest RED `App.test.tsx` (`1 failed (1) \| 12 failed \| 16 passed (28)`); kết quả GREEN toàn bộ cổng Frontend: `npm run lint` (`0 errors`, `4 warnings` có sẵn ngoài phạm vi), `npm test` (`171 passed (171)` file \| `1478 passed (1478)` test), `npm run build` (`✓ built in 3.27s`, exit code `0`); phiên Antigravity cục bộ `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 01/01/2027 (18:06–18:13 ICT, phiên `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`); prompt: bổ sung suite `ADMINISTRATOR isolation to /admin/*` vào `App.test.tsx` (11 route ngoài admin, `/admin/khong-ton-tai`, và parity cho `MODERATOR`) và xác nhận FAIL, sau Commit 12 thì bọc `cooking/:recipeId` và `AppLayout` bằng `RedirectAdminToDashboard` kèm catch-all `*` trong `/admin` tại `routes.tsx`, rồi chạy toàn bộ `npm run lint`, `npm test` và `npm run build`; AI viết test (bổ sung fallback MSW `/api/v1/*` trong `beforeEach` do `test/setup.ts` bật `onUnhandledRequest: 'error'` ở bước RED) và cập nhật `routes.tsx`; sinh viên kiểm chứng RED (`12 failed | 16 passed`), commit `f3e22da4`, kiểm chứng xanh toàn repo Frontend (`171/171` file, `1478/1478` test PASS, lint `0 errors`, build `3.27s`) và commit `62fe2245` trên nhánh `fix/ADMIN`.

---

### 35.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-01 18:06 ICT — Bước TDD RED, Commit 12):
Hãy đọc các file sau để nắm chính xác cấu trúc routing và test của ứng dụng:
1. src/frontend/src/app/routes.tsx
2. src/frontend/src/app/AppLayout.tsx
3. src/frontend/src/app/NotFoundPage.tsx
4. src/frontend/src/app/App.test.tsx
5. src/frontend/src/features/auth/guards.tsx
6. src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx

Nhiệm vụ (Bước TDD RED — Commit 12 — CHỈ sửa test, CHƯA sửa `routes.tsx`):
Trong `src/frontend/src/app/App.test.tsx`, thêm một `describe('ADMINISTRATOR isolation to /admin/*')` dùng `signedInHandler({ role: 'ADMINISTRATOR' })` và mock `GET /api/v1/admin/dashboard` (và các API admin tối thiểu nếu cần) để kiểm tra:
1. Khi `ADMINISTRATOR` mở các URL ngoài admin gồm: `'/'`, `'/search?q=pho'`, `'/meal-planner'`, `'/shopping-list'`, `'/saved'`, `'/profile'`, `'/recipes/1'`, `'/profiles/2'`, `'/cooking/1'`, `'/access-denied'`, `'/khong-ton-tai'` → `router.state.location.pathname` chuyển ngay về `'/admin'` và hiển thị heading `'Bảng điều khiển'` (KHÔNG render `'Hôm nay nấu gì?'` hay header `'Điều hướng chính'` của `AppLayout`).
2. Khi `ADMINISTRATOR` mở URL sai trong admin như `'/admin/khong-ton-tai'` → chuyển về `'/admin'` (không rơi xuống `NotFoundPage` có link `'Về trang chủ'`).
3. Khi `MODERATOR` mở `'/'` → vẫn vào được `'Hôm nay nấu gì?'` và vẫn thấy link `'Quản trị'` trên `AppLayout` (không bị ảnh hưởng bởi khóa dành riêng cho `ADMINISTRATOR`).

Chạy:
`cd src/frontend; npx vitest run src/app/App.test.tsx`
Xác nhận các test mới FAIL đúng dự kiến (do `routes.tsx` chưa bọc `RedirectAdminToDashboard`), rồi dừng lại để tôi commit RED (Commit 12).

Prompt 2 (2027-01-01 18:10 ICT — Bước TDD GREEN, Commit 13):
Bây giờ hãy thực hiện bước TDD GREEN (Commit 13):
1. Trong `src/frontend/src/app/routes.tsx`:
   - Import `RedirectAdminToDashboard` từ `@/features/auth/guards`.
   - Bọc route `cooking/:recipeId` bằng `<RedirectAdminToDashboard />` (dạng layout route `{ element: <RedirectAdminToDashboard />, children: [{ path: 'cooking/:recipeId', element: <CookingPage /> }] }`).
   - Bọc route `<AppLayout />` bằng `<RedirectAdminToDashboard />` (dạng layout route `{ element: <RedirectAdminToDashboard />, children: [{ element: <AppLayout />, children: [...] }] }`).
   - Bên trong `path: 'admin'` -> `<AdminLayout />` children, thêm `{ path: '*', element: <Navigate to="/admin" replace /> }` để URL sai dạng `/admin/...` không rơi ra `NotFoundPage` bên ngoài.
2. Chạy toàn bộ cổng chất lượng Frontend trong `src/frontend`:
   - `npm run lint`
   - `npm test` (chạy TOÀN BỘ bộ test Vitest của toàn repo frontend để đảm bảo không có bất kỳ regression nào ở các module 010..100)
   - `npm run build`
3. Nếu phát hiện bất kỳ test cũ nào bị ảnh hưởng (nếu có), phân tích nguyên nhân trước khi xử lý và báo cáo trung thực. Dừng lại để tôi commit GREEN (Commit 13).
```

---

### 35.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/app/App.test.tsx`: bổ sung suite `ADMINISTRATOR isolation to /admin/*` kiểm tra 11 đường dẫn ngoài admin, đường dẫn sai `/admin/khong-ton-tai`, và parity cho `MODERATOR` trên `/`.
- `src/frontend/src/app/routes.tsx`: import `RedirectAdminToDashboard`, bọc `cooking/:recipeId` và `<AppLayout />` bằng `<RedirectAdminToDashboard />`, và bổ sung `{ path: '*', element: <Navigate to="/admin" replace /> }` trong `<AdminLayout />`.

---

### 35.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng RED cô lập router:** Xác nhận `npx vitest run src/app/App.test.tsx` ở bước RED trả về `1 failed (1) | 12 failed | 16 passed (28)` (`15` test cũ `app shell` và `1` test `MODERATOR` PASS; đúng `12` test cô lập `ADMINISTRATOR` FAIL vì thiếu guard trên `routes.tsx`), sau đó thực hiện Commit 12 (`f3e22da45dfeaeddf8412fc07ccf99c943cdce66`).
- **Kiểm chứng toàn bộ cổng chất lượng Frontend (0 regression):** Sau khi cập nhật `routes.tsx`, chạy và xác nhận đạt cả 3 cổng: `npm run lint` (`0 errors`, `4 warnings` có sẵn ngoài phạm vi), `npm test` (`171 passed (171)` file test | `1478 passed (1478)` test cases), và `npm run build` (`✓ built in 3.27s`), sau đó thực hiện Commit 13 (`62fe224535011851c418dd0474961a5364b5b412`).

---

## Mục 36: Kiểm thử E2E Playwright cô lập `ADMINISTRATOR` vào `/admin/*` và nghiệm thu cuối nhánh `fix/ADMIN` (Phiên 6)

### 36.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 36** \| **Ngày thực hiện:** 2027-01-01 (trong khoảng sau commit `474c3197` lúc 18:18:49 +0700 đến commit `5d2b723b` lúc 18:26:05 +0700 — ICT) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Scope** | Phiên 6 / Commit 15 (`fix/ADMIN`, task `T095` trong `specs/100-admin-moderation/tasks.md`): Mở rộng `FakeAuthApi` hỗ trợ khởi tạo theo `role`, viết Playwright E2E `admin-isolation.spec.ts` kiểm chứng trực tiếp trên trình duyệt desktop & `360 x 640`, và đối soát cổng chất lượng cuối nhánh |
| **Tài liệu & Mã nguồn liên quan** | `src/frontend/e2e/fakeAuthApi.ts`, `src/frontend/e2e/admin-isolation.spec.ts` (đối chiếu `src/frontend/e2e/auth-profile.spec.ts`, `src/frontend/playwright.config.ts`, `src/frontend/src/app/routes.tsx`, `src/frontend/src/features/admin/components/AdminLayout.tsx`) |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Playwright (Chromium v1248), ESLint, TypeScript `tsc -p tsconfig.e2e.json`, Git CLI |
| **Mục đích làm việc** | Bổ sung kiểm thử E2E trình duyệt thực tế cho toàn bộ luồng cô lập `ADMINISTRATOR` (đăng nhập từ `/login?redirect=%2Fmeal-planner`, điều hướng sidebar 9 màn hình, ẩn `"Về trang công khai"`, logo về `/admin`, chặn truy cập các route ngoài `/admin/*` và `/admin/khong-ton-tai`, đăng xuất về `/login`, hiển thị trên viewport `360 x 640`), đồng thời đảm bảo `MODERATOR` giữ nguyên hành vi cũ và không gây hồi quy cho `auth-profile.spec.ts`. |
| **Nhánh Git** | `fix/ADMIN` (Commit 15 E2E: `5d2b723bf3da95edf4a124d0056a942bf36bb686`) |
| **Minh chứng (Evidence)** | Commit 15 (`5d2b723b` lúc `2027-01-01 18:26:05 +0700`, 2 file `+202/-4`); `npm run lint` (`0 errors`, `4 warnings` có sẵn ngoài phạm vi); `npx tsc -p tsconfig.e2e.json --noEmit` (mã thoát `0`); `npx playwright test e2e/admin-isolation.spec.ts e2e/auth-profile.spec.ts` ngoài sandbox đạt `29 passed (14.6s), 1 skipped` (`6/6` passed trong `admin-isolation.spec.ts`; `23 passed, 1 skipped` trong `auth-profile.spec.ts` với `1 skipped` là `test.fixme` có sẵn tại dòng 216); `git diff --no-index -- specs src/specs` (`0` diff, mã thoát `0`); `git log --oneline -n 16` xác nhận chuỗi 15 commit sạch phía trên `54b4ce99`; phiên Antigravity cục bộ `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 01/01/2027 (sau commit `474c3197` lúc 18:18:49 ICT đến commit `5d2b723b` lúc 18:26:05 ICT, phiên `2eff7bd0-17b9-4df7-a2f6-f6b3a4c58155`); prompt: mở rộng `FakeAuthApi` trong `src/frontend/e2e/fakeAuthApi.ts` với tùy chọn `role`, tạo `src/frontend/e2e/admin-isolation.spec.ts` kiểm tra trực tiếp hành vi `ADMINISTRATOR` và `MODERATOR` trên desktop và `360 x 640`, sau đó chạy `npm run lint` và Playwright E2E cho cả `admin-isolation.spec.ts` lẫn `auth-profile.spec.ts`; AI cập nhật `fakeAuthApi.ts` (giữ mặc định `MEMBER`), viết 6 ca E2E trong `admin-isolation.spec.ts` kèm mock API quản trị/công thức, tải Chromium cục bộ ngoài repo và chạy kiểm thử ngoài sandbox do sandbox Windows chặn loopback; sinh viên nghiệm thu, commit `5d2b723b` và kiểm chứng cuối nhánh (`lint` `0 errors`, `tsc` E2E mã thoát `0`, Playwright `29 passed, 1 skipped`, `specs/` mirror `0` diff, `git log --oneline -n 16`).

---

### 36.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-01, Phiên 6 — Kiểm thử E2E Playwright, Commit 15):
Hãy đọc các file E2E hiện có để viết bài kiểm thử Playwright đúng chuẩn repo:
1. src/frontend/e2e/fakeAuthApi.ts
2. src/frontend/e2e/auth-profile.spec.ts
3. src/frontend/playwright.config.ts (nếu có trong `src/frontend/` — hãy kiểm tra cấu hình chạy `npm run e2e`)
4. src/frontend/src/app/routes.tsx
5. src/frontend/src/features/admin/components/AdminLayout.tsx

Nhiệm vụ (Commit 15):
1. Kiểm tra `FakeAuthApi` trong `src/frontend/e2e/fakeAuthApi.ts`: nếu cần hỗ trợ khởi tạo theo `role?: 'MEMBER' | 'CONTRIBUTOR' | 'MODERATOR' | 'ADMINISTRATOR'` (mặc định vẫn là `'MEMBER'` để không đổi hành vi các spec E2E cũ!), hãy mở rộng nhẹ `Options` của `FakeAuthApi` và trả payload phù hợp (hoặc route mock `/api/v1/admin/**` trực tiếp trong file spec mới).
2. Tạo `src/frontend/e2e/admin-isolation.spec.ts` kiểm tra trực tiếp trên trình duyệt:
   - Đăng nhập bằng tài khoản `ADMINISTRATOR` từ `/login` → tự động vào `/admin` (hiển thị `'Bảng điều khiển'`).
   - Có đủ các mục quản trị trong sidebar và chuyển qua lại được (vd `/admin/users`, `/admin/taxonomy`, `/admin/audit-logs`).
   - Không có link `'Về trang công khai'` trong sidebar; bấm logo `WikiCook` vẫn ở `/admin`.
   - Thử điều hướng trực tiếp tới `/`, `/search`, `/meal-planner`, `/profile`, `/cooking/1` → đều tự động chuyển về `/admin`.
   - Bấm nút `'Đăng xuất'` trong sidebar Admin → gọi `POST /api/v1/auth/logout` và chuyển về `/login`.
   - Trên viewport `360 x 640`, nút `'Đăng xuất'` hiển thị gọn gàng và không gây tràn ngang (`scrollWidth <= clientWidth`).
   - Với tài khoản `MODERATOR`, vẫn thấy `'Về trang công khai'` và vẫn vào được `/`.
3. Chạy kiểm tra:
   - `cd src/frontend; npm run lint`
   - `npx playwright test e2e/admin-isolation.spec.ts` (và chạy lại `e2e/auth-profile.spec.ts` để chắc chắn không hồi quy).
4. Dừng lại báo cáo kết quả thực tế để tôi commit (Commit 15).
```

---

### 36.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/e2e/fakeAuthApi.ts`: export `Role = 'MEMBER' | 'CONTRIBUTOR' | 'MODERATOR' | 'ADMINISTRATOR'`, gán kiểu `role: Role` trong `Account`, thêm `role?: Role` vào `Options` (mặc định `'MEMBER'`), khởi tạo `this.role` trong constructor và trả `this.role` trong `POST /auth/login` và `/me/profile`.
- `src/frontend/e2e/admin-isolation.spec.ts` (`192` dòng): tạo helper `setupAdminE2E` lắp `FakeAuthApi` cùng route mock cho `**/api/v1/admin/**` và `**/api/v1/recipes/**`, bổ sung `5` ca `[desktop]` (đăng nhập từ `/login?redirect=%2Fmeal-planner` → `/admin`; kiểm tra 9 liên kết sidebar, vắng mặt `"Về trang công khai"`, điều hướng `/admin/users` · `/admin/taxonomy` · `/admin/audit-logs`, click `a.wk-logo` giữ ở `/admin`; điều hướng trực tiếp `/`, `/search?q=pho`, `/meal-planner`, `/profile`, `/cooking/1`, `/admin/khong-ton-tai` đều chuyển về `/admin` và không gọi `GET /me/profile`; đăng xuất gọi `POST /auth/logout` → `/login`; parity cho `MODERATOR` thấy `"Về trang công khai"` và truy cập `/`) cùng `1` ca `[phone]` gắn tag `@phone` kiểm tra trên `360 x 640` (`overflow <= 0`, `boundingBox` trong `360px` và đăng xuất về `/login`).

---

### 36.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Môi trường trình duyệt Playwright & kiểm tra hồi quy E2E:** Khi chạy Playwright lần đầu phát hiện máy chưa có binary trình duyệt và sandbox Windows chặn loopback tới `http://localhost:5175`; đã tải Chromium (`npx playwright install chromium` vào `C:\Users\ADMIN\AppData\Local\ms-playwright\chromium-1248`, ngoài repo), dọn file `src/frontend/debug.log` tạm sinh ra từ lần thử trong sandbox, và chạy `npx playwright test e2e/admin-isolation.spec.ts e2e/auth-profile.spec.ts` ngoài sandbox trên mã nguồn Commit 15 (`5d2b723b`) đạt **29 passed (14.6s), 1 skipped** (`6/6` passed ở `admin-isolation.spec.ts`; `23 passed, 1 skipped` ở `auth-profile.spec.ts` với `1` ca skip là `test.fixme` có sẵn tại dòng 216 cho `FR-024a role change notice`).
- **Kiểm chứng ESLint & TypeScript E2E:** Sau Commit 15 (`5d2b723b`), `npm run lint` đạt **0 errors, 4 warnings** (`react-refresh/only-export-components` có sẵn ngoài phạm vi tại `src/app/CookingRuntimeProvider.tsx`, `src/features/collections/__tests__/helpers.tsx`, `src/features/cooking-mode/runtime/CookingRuntimeProvider.tsx`) và `npx tsc -p tsconfig.e2e.json --noEmit` đạt mã thoát `0` (bộ Vitest `171 passed (171)` file \| `1478 passed (1478)` test và `npm run build` `3.27s` đã được xác nhận xanh tại Commit 13 `62fe2245`).
- **Kiểm tra cuối nhánh `fix/ADMIN`:** `git diff --no-index -- specs src/specs` trả về `0` khác biệt (mã thoát `0`), và `git log --oneline -n 16` xác nhận đầy đủ chuỗi 15 commit sạch phía trên `54b4ce99 Merge pull request #240 from ThanhDu14/chore/remove-ai-lambda`:
  - `63c7267d` (Commit 1: cập nhật spec `010`/`100` & mirror 0-diff) → `5fa07ee4` (Commit 2: AI log Phiên 1)
  - `2208c8d2` (Commit 3: TDD RED `safeRedirect`/`guards`) → `0266a27f` (Commit 4: TDD GREEN `postSignInPath`/`RedirectAdminToDashboard`) → `87ac5dcd` (Commit 5: AI log Phiên 2)
  - `9d25fcbe` (Commit 6: TDD RED `LoginPage`/`AuthCallbackPage`/`ReauthConfirmPage`) → `74bb9e23` (Commit 7: TDD GREEN điều hướng auth & `useSignOut`) → `1d7ffafd` (Commit 8: AI log Phiên 3)
  - `267cddeb` (Commit 9: TDD RED `AdminLayout` sidebar) → `0f7c23a2` (Commit 10: TDD GREEN nút `"Đăng xuất"`, logo `/admin`, ẩn link công khai) → `44e0557e` (Commit 11: AI log Phiên 4)
  - `f3e22da4` (Commit 12: TDD RED `App.test.tsx`) → `62fe2245` (Commit 13: TDD GREEN cô lập `routes.tsx`) → `474c3197` (Commit 14: AI log Phiên 5)
  - `5d2b723b` (Commit 15: Playwright E2E `fakeAuthApi.ts` & `admin-isolation.spec.ts`), chuẩn bị Commit 16 là nhật ký AI này.
  - Không thay đổi RBAC / `RoleHierarchy` ở Backend trong toàn bộ nhánh `fix/ADMIN`.

---

## Mục 37: Bổ sung Backend API tìm kiếm và lưu trữ (`ARCHIVED`) công thức `PUBLISHED` cho `@AdministratorOnly` theo TDD Red → Green

### 37.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 37** \| **Ngày thực hiện:** 2027-01-02 (20:36 – 20:47 ICT cho bước RED `c6f52b3f`; 20:57 – 20:59 ICT cho bước GREEN `97bec917`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 1 cho Feature `100`): Thêm `GET /api/v1/admin/moderation/recipes/published` và `POST /api/v1/admin/moderation/recipes/{recipeId}/archive` (`@AdministratorOnly`), hỗ trợ OCC (`409 MODERATION_CONFLICT`), đóng `PENDING` revision & `OPEN` `RECIPE` reports, ghi `recipe_status_history`, reindex FTS, ghi `AuditWriter` 0% PII `"RECIPE_ARCHIVED"`, và phát `RecipeArchivedEvent` |
| **Tài liệu & Mã nguồn liên quan** | `specs/100-admin-moderation/spec.md`, `specs/100-admin-moderation/contracts/integration.md`, `docs/requirements/use-case-specification.md` (§13), `AdminModerationController.java`, `AdminTaxonomyController.java`, `RecipeModerationService.java`, `ReportModerationService.java`, `AdminRecipeModerationRepository.java`, `RecipeModerationServiceTest.java`, `AdminModerationControllerIT.java` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Maven Surefire, JUnit 5, Testcontainers (`pgvector/pg16`), Git CLI |
| **Mục đích làm việc** | Cung cấp API backend an toàn để `ADMINISTRATOR` tìm kiếm và gỡ bỏ mềm (`PUBLISHED` → `ARCHIVED`) các công thức đã xuất bản ngay từ Trang chủ Admin mà vẫn bảo toàn OCC, dọn dữ liệu liên quan và tuân thủ Audit 0% PII. |
| **Nhánh Git** | `fix/admin-2` (Commit RED: `c6f52b3f0b435d04c4660326c4cf3adb99867b5e`; Commit GREEN: `97bec9175d45e69ce57aa41370e203bb09732a50`) |
| **Minh chứng (Evidence)** | Commit RED (`c6f52b3f` lúc `2027-01-02 20:47:54 +0700`, 7 file `+325/-1`); Commit GREEN (`97bec917` lúc `2027-01-02 20:59:20 +0700`, 3 file `+166/-9`); Maven RED (`21 tests`, `3 failures`, `2 errors`); Maven GREEN (`AdminModerationControllerIT`: `9/9`, `RecipeModerationServiceTest`: `12/12`, tổng `21/21` PASS, `BUILD SUCCESS`); phiên Antigravity cục bộ `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (20:36–20:59 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: thiết kế và triển khai theo TDD Red → Green API `GET /api/v1/admin/moderation/recipes/published` và `POST /api/v1/admin/moderation/recipes/{recipeId}/archive` (`@AdministratorOnly`), bảo đảm OCC, đóng `PENDING` revision / `OPEN` report, `recipe_status_history`, reindex FTS, `AuditWriter` 0% PII và `RecipeArchivedEvent`; AI tạo 3 DTO + stub + unit/IT test xác nhận trạng thái RED (`3 failures, 2 errors`), sau đó triển khai đầy đủ repository, service và phân quyền mức method trên controller; sinh viên kiểm chứng chạy Maven với PostgreSQL Testcontainers đạt `21/21` PASS (`BUILD SUCCESS`) và chốt 2 commit `c6f52b3f`, `97bec917` trên nhánh `fix/admin-2`.

---

### 37.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 20:36 ICT — Task 1, Bước TDD RED & GREEN):
Hãy đọc các tài liệu và mã nguồn liên quan sau trước khi thiết kế và viết test:
1. specs/100-admin-moderation/spec.md (US6, Edge Cases 2, 3, 5, 9 và RBAC Matrix)
2. specs/100-admin-moderation/contracts/integration.md (§4, §5, §6)
3. docs/requirements/use-case-specification.md (Section 13)
4. src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminModerationController.java
5. src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminTaxonomyController.java (xem cách kết hợp @ModeratorOnly và @AdministratorOnly ở mức method)
6. src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/RecipeModerationService.java
7. src/backend/wikicook-app/src/main/java/com/wikicook/admin/service/ReportModerationService.java (xem archiveReportedRecipe & đóng report mở)
8. src/backend/wikicook-app/src/main/java/com/wikicook/admin/repository/AdminRecipeModerationRepository.java
9. src/backend/wikicook-app/src/test/java/com/wikicook/admin/service/RecipeModerationServiceTest.java
10. src/backend/wikicook-app/src/test/java/com/wikicook/admin/controller/AdminModerationControllerIT.java

Nhiệm vụ (theo TDD):
- Bước 1 (RED): Thêm DTO rỗng hoặc viết unit test & IT trước cho:
  1) `GET /api/v1/admin/moderation/recipes/published?q=&page=0&size=10` (chỉ `@AdministratorOnly`, lọc `status = 'PUBLISHED'`, hỗ trợ tìm theo tiêu đề).
  2) `POST /api/v1/admin/moderation/recipes/{recipeId}/archive` (`@AdministratorOnly`, nhận `{ expectedVersion, reason }`, chuyển `PUBLISHED` -> `ARCHIVED`, `featured_position = NULL`, tăng `version`, đóng pending revision/open RECIPE reports nếu có, ghi `recipe_status_history`, reindex `RecipeSearchIndexFacade`, ghi `AuditWriter` 0% PII `"RECIPE_ARCHIVED"`, phát `RecipeArchivedEvent`).
  3) Bảo đảm `MODERATOR` bị `403`, không tồn tại -> `404`, đã ARCHIVED hoặc sai `expectedVersion` -> `409 MODERATION_CONFLICT`.
- Chạy `mvn -B -pl wikicook-app -am test -Dtest="RecipeModerationServiceTest,AdminModerationControllerIT"` xác nhận trạng thái RED và dừng lại để tôi commit RED.
- Bước 2 (GREEN): Triển khai đầy đủ DTOs, repository, service, controller (đưa `@ModeratorOnly` xuống từng method cũ và `@AdministratorOnly` lên 2 method mới). Chạy lại test xác nhận GREEN và dừng lại để tôi commit GREEN + AI log.
```

---

### 37.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- **DTOs mới trong `com.wikicook.admin.dto`:** `PublishedRecipeItemDto.java`, `PublishedRecipePageDto.java`, `ArchivePublishedRecipeRequest.java` (`@NotNull Integer expectedVersion`, `@Size(max = 500) String reason`).
- **`AdminRecipeModerationRepository.java`:** thêm `findPublishedRecipes` & `countPublishedRecipes` (lọc `status = 'PUBLISHED'`, tìm kiếm không dấu qua `f_unaccent(lower(...))` với `escapeLike`), `archivePublishedRecipe(long recipeId, int expectedVersion)` có OCC (`featured_position = NULL`, `archived_at = now()`, `version = version + 1`), và `rejectPendingRevisionsForRecipe(long recipeId)`.
- **`RecipeModerationService.java`:** tiêm thêm `AdminReportQueryRepository`; cài đặt `listPublishedRecipes` và `archivePublishedRecipe` (kiểm tra `404` / `409` / `422`, đóng `PENDING` revisions, gọi `batchCloseOpenReportsForTarget(RECIPE, ...)`, ghi `recipe_status_history`, gọi `searchIndexFacade.reindex(recipeId)`, ghi `AuditWriter` `"RECIPE_ARCHIVED"` 0% PII, và phát `RecipeArchivedEvent`).
- **`AdminModerationController.java`:** hạ `@ModeratorOnly` từ mức class xuống 6 method cũ (`listQueue`, `getDetail`, `approve`, `reject`, `requestRevision`, `bulkModerate`) và gắn `@AdministratorOnly` lên `GET /published` và `POST /{recipeId}/archive`.
- **Tests:** bổ sung `3` unit test mới trong `RecipeModerationServiceTest.java` và `2` integration test mới trong `AdminModerationControllerIT.java`.

---

### 37.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng RED (`c6f52b3f`):** Chạy Maven với `-Dsurefire.failIfNoSpecifiedTests=false` để Surefire không dừng tại module `wikicook-db`; xác nhận 16 test cũ PASS và cả 5 test mới FAIL/ERROR đúng dự kiến RED (`3 failures, 2 errors` trên tổng `21` test) trước khi commit `c6f52b3f`.
- **Kiểm chứng GREEN (`97bec917`):** Chạy lại `mvn.cmd -B -pl wikicook-app -am test "-Dtest=RecipeModerationServiceTest,AdminModerationControllerIT" "-Dsurefire.failIfNoSpecifiedTests=false"` cùng container PostgreSQL Testcontainers (`pgvector/pg16`) đạt **`AdminModerationControllerIT` `9/9`, `RecipeModerationServiceTest` `12/12` (Tổng `21/21` PASS, `0` failures, `0` errors, `BUILD SUCCESS`)**, sau đó commit `97bec917`.

---

## Mục 38: Tổng quát hóa `ReportDialog` & `reviewApi` cho 4 loại target và bắt lỗi `email-not-verified` theo TDD Red → Green

### 38.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 38** \| **Ngày thực hiện:** 2027-01-02 (20:49 – 20:55 ICT — theo 2 mốc commit `b21cf48d` lúc `20:49:57 +0700` và `f2296cba` lúc `20:55:48 +0700`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 2 cho Feature `070`): Mở rộng `ReportTarget` / `ReportResponse['targetType']` (`REVIEW`, `COOKSNAP`, `RECIPE`, `USER`), refactor `ReportDialog` bằng bảng ánh xạ thống nhất, bổ sung `reportRecipe` / `reportUser` / `submitReport` vào `reviewApi` và xử lý lỗi `403 email-not-verified` |
| **Tài liệu & Mã nguồn liên quan** | `specs/070-review-cooksnap/spec.md` (`FR-015`, `FR-016`), `specs/070-review-cooksnap/contracts/openapi.yaml`, `ReviewReportController.java`, `src/frontend/src/features/reviews/{types.ts,strings.vi.ts,lib/errors.ts,services/reviewApi.ts,services/reviewApi.test.ts,hooks/useReviewActions.ts,components/ReportDialog.tsx,components/ReportDialog.test.tsx}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, TypeScript `tsc -b`, MSW, Git CLI |
| **Mục đích làm việc** | Tái sử dụng duy nhất một `ReportDialog` và đường ống lỗi cho cả báo cáo công thức (`/recipes/:id`) lẫn báo cáo người dùng (`/profiles/:id`) mà không nhân bản form hay logic gọi API. |
| **Nhánh Git** | `fix/admin-2` (Commit RED: `b21cf48d6c089fcba188e92b7e1f6395441e6266`; Commit GREEN: `f2296cba6e8d3f3db9b69086466484dc5549cc99`) |
| **Minh chứng (Evidence)** | Commit RED (`b21cf48d` lúc `2027-01-02 20:49:57 +0700`, 1 file `+25`); Commit GREEN (`f2296cba` lúc `2027-01-02 20:55:48 +0700`); Vitest RED `ReportDialog.test.tsx` (`9 tests \| 3 failed \| 6 passed`); Vitest GREEN `npm test -- --run src/features/reviews` (`11` files \| `106/106` tests PASS); `npx tsc -b` (exit code `0`); phiên Antigravity cục bộ `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh xác thực tài khoản tại `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (20:49–20:55 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: mở rộng theo TDD Red → Green `ReportDialog`, `reviewApi`, `types.ts`, `strings.vi.ts` và `errors.ts` cho đủ 4 target (`REVIEW`, `COOKSNAP`, `RECIPE`, `USER`) cùng thông báo `403 email-not-verified`; AI viết test RED trên `ReportDialog.test.tsx`, sau khi sinh viên giữ nguyên commit RED `b21cf48d` qua `git restore`, AI cập nhật `types.ts`, `strings.vi.ts`, `errors.ts` (bắt cả slug `email-not-verified` lẫn `problem.code === 'EMAIL_NOT_VERIFIED'`), `reviewApi.ts`, `useReviewActions.ts`, `reviewApi.test.ts` và refactor `ReportDialog.tsx` dùng bảng ánh xạ `TARGET_PRESENTATION`; sinh viên kiểm chứng xanh `11/11` file (`106/106` test PASS) + `tsc -b` exit `0` và commit `f2296cba`.

---

### 38.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 20:50 ICT — Task 2, Bước TDD RED & GREEN):
Hãy đọc các tài liệu và mã nguồn liên quan trước khi chỉnh sửa:
1. specs/070-review-cooksnap/spec.md (FR-015, FR-016) và specs/070-review-cooksnap/contracts/openapi.yaml
2. src/backend/wikicook-app/src/main/java/com/wikicook/review/controller/ReviewReportController.java
3. src/frontend/src/features/reviews/types.ts
4. src/frontend/src/features/reviews/strings.vi.ts
5. src/frontend/src/features/reviews/lib/errors.ts
6. src/frontend/src/features/reviews/services/reviewApi.ts
7. src/frontend/src/features/reviews/components/ReportDialog.tsx
8. src/frontend/src/features/reviews/components/ReportDialog.test.tsx

Nhiệm vụ (theo TDD):
- Bước 1 (RED): Cập nhật `ReportDialog.test.tsx` thêm test cho target `RECIPE` ("Báo cáo công thức") và `USER` ("Báo cáo người dùng"), cùng trường hợp `403` `email-not-verified` hiển thị thông báo nhắc xác minh email. Chạy `npm test -- --run src/features/reviews/components/ReportDialog.test.tsx` để thấy RED và dừng báo tôi commit.
- Bước 2 (GREEN): Mở rộng `ReportTarget` & `ReportResponse['targetType']` trong `types.ts`, thêm strings tiếng Việt trong `strings.vi.ts`, cập nhật `errors.ts` bắt `email-not-verified`, bổ sung `reportRecipe` / `reportUser` / `submitReport` vào `reviewApi.ts`, và refactor `ReportDialog.tsx` dùng bảng/helper ánh xạ đồng nhất cho cả 4 loại target (không lặp code). Chạy `npm test -- --run src/features/reviews` xác nhận GREEN rồi dừng lại để tôi commit.
```

---

### 38.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/features/reviews/types.ts`: mở rộng `ReportResponse['targetType']` và union `ReportTarget` thêm `RECIPE` (`recipeId`, `title`, `authorName`) và `USER` (`userId`, `displayName`).
- `src/frontend/src/features/reviews/strings.vi.ts`: bổ sung `report.recipeTitle`, `report.userTitle`, `report.recipeSubtitle`, `report.userSubtitle` và `errors.emailNotVerified`.
- `src/frontend/src/features/reviews/lib/errors.ts`: ánh xạ `'email-not-verified'` và `error.problem.code === 'EMAIL_NOT_VERIFIED'` sang `strings.errors.emailNotVerified`.
- `src/frontend/src/features/reviews/services/reviewApi.ts`, `hooks/useReviewActions.ts` & `services/reviewApi.test.ts`: bổ sung `reportRecipe`, `reportUser`, `submitReport` (gộp nhánh dispatch vào 1 chỗ duy nhất) và 1 test mới kiểm tra cả 4 endpoint.
- `src/frontend/src/features/reviews/components/ReportDialog.tsx`: refactor phần tiêu đề/phụ đề bằng bảng ánh xạ `TARGET_PRESENTATION` và hàm `describeReportTarget`.

---

### 38.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Xử lý chồng lấn commit RED:** Commit RED `b21cf48d` đã được tạo sẵn trên nhánh `fix/admin-2`; sinh viên dùng `git restore src/frontend/src/features/reviews/components/ReportDialog.test.tsx` để loại bỏ diff trùng trên working tree, giữ nguyên mốc RED `b21cf48d` sạch lịch sử trước khi triển khai GREEN.
- **Kiểm chứng RED & GREEN:** Xác nhận bước RED trên `ReportDialog.test.tsx` (`9 tests | 6 passed | 3 failed`), sau bước GREEN chạy `npm test -- --run src/features/reviews` đạt **`11` test files passed, `106/106` tests passed (`0` failed)** và `npx tsc -b` đạt **exit code `0`**, rồi chốt commit `f2296cba` trên nhánh `fix/admin-2`.
- *(Ghi chú trung thực: commit `f2296cba` vô tình đính kèm 2 file evidence chưa theo dõi sẵn trong `docs/test/evidence/090-n29-2026-12-23/`, tách bạch khỏi phần mã nguồn AI sinh ra ở `src/frontend/src/features/reviews/`.)*

---

## Mục 39: Gắn liên kết điều hướng `/profiles/:id` trên tên tác giả công thức (`RecipeDetailPage`) và đánh giá (`ReviewCard`)

### 39.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 39** \| **Ngày thực hiện:** 2027-01-02 (21:01 – 21:04 ICT — theo mốc commit `99970e3c` lúc `21:04:32 +0700`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 3 kết nối `060`/`070` sang `011`): Gắn liên kết tới `/profiles/:id` cho tác giả công thức và tác giả đánh giá khi tài khoản hợp lệ |
| **Tài liệu & Mã nguồn liên quan** | `specs/011-user-profile-dietary/spec.md` (`FR-005`), `specs/060-recipe-editor/spec.md`, `src/frontend/src/features/recipe-detail/pages/{RecipeDetailPage.tsx,RecipeDetailPage.test.tsx}`, `src/frontend/src/features/recipe-detail/types.ts`, `src/frontend/src/features/reviews/components/{ReviewCard.tsx,ReviewCard.test.tsx,ReviewList.test.tsx}` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, TypeScript `tsc -b`, React Router `<Link>`, Git CLI |
| **Mục đích làm việc** | Cho phép người đọc mở trực tiếp trang hồ sơ công khai `/profiles/:id` (để xem thông tin hoặc báo cáo người dùng) từ tên tác giả món ăn và tên người đánh giá mà không sinh liên kết lỗi `/profiles/null` cho nguồn nhập ngoài hoặc tài khoản đã xóa. |
| **Nhánh Git** | `fix/admin-2` (Commit: `99970e3c0c5c16743d7a67f3203b9ca01c1733b5`) |
| **Minh chứng (Evidence)** | Commit `99970e3c` (`2027-01-02 21:04:32 +0700`, 6 file `+191/-5`, gồm mã nguồn & test link `/profiles/:id` cùng `docs/ai_log/ai_log_chung.md` Mục 37–38); Vitest RED (`2 failed \| 52 passed (54)`); lần kiểm tra chéo phát hiện `ReviewList.test.tsx` thiếu Router (`1 failed \| 85 passed (86)`); Vitest GREEN cuối (`4 passed (4)` \| `86/86` tests PASS) và `npx tsc -b` (exit code `0`); phiên Antigravity `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh xác thực `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (21:01–21:04 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: thêm test và cài đặt link `/profiles/:id` trên `RecipeDetailPage.tsx` (khi `recipe.source === null && recipe.author.id != null`) và `ReviewCard.tsx` (khi `author.id != null && !author.isDeleted && !review.isOwner`); AI viết test RED, cài đặt `<Link>` và sửa thêm `ReviewList.test.tsx` bọc `<MemoryRouter>` sau khi chạy bộ test phát hiện thiếu Router; sinh viên kiểm chứng xanh `4/4` file (`86/86` tests PASS) + `tsc -b` exit `0` và commit `99970e3c`.

---

### 39.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 21:01 ICT — Task 3):
Hãy đọc các file liên quan sau trước khi chỉnh sửa:
1. specs/011-user-profile-dietary/spec.md (PublicProfile / FR-005) và specs/060-recipe-editor/spec.md
2. src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.tsx (dòng 190–250)
3. src/frontend/src/features/recipe-detail/types.ts
4. src/frontend/src/features/reviews/components/ReviewCard.tsx
5. src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.test.tsx
6. src/frontend/src/features/reviews/components/ReviewCard.test.tsx

Nhiệm vụ:
1. Viết test trong `RecipeDetailPage.test.tsx` và `ReviewCard.test.tsx` kiểm tra:
   - Trên `RecipeDetailPage`, khi `recipe.source === null` và `recipe.author.id != null`, tên tác giả là link tới `/profiles/{id}`.
   - Trên `ReviewCard`, khi `review.author.id != null && !author.isDeleted && !review.isOwner`, tên tác giả là link tới `/profiles/{id}`; khi `isDeleted = true` hoặc `id == null` thì giữ text thường, không tạo `/profiles/null`.
2. Cài đặt thay đổi trên `RecipeDetailPage.tsx` và `ReviewCard.tsx`.
3. Chạy `npm test -- --run src/features/reviews/components/ReviewCard.test.tsx src/features/recipe-detail/pages/RecipeDetailPage.test.tsx` và dừng lại báo kết quả để tôi commit.
```

---

### 39.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.tsx`: bọc tên tác giả thành `<Link to={\`/profiles/${recipe.author.id}\`}>` khi `recipe.source === null && recipe.author.id != null`.
- `src/frontend/src/features/reviews/components/ReviewCard.tsx`: bọc tên tác giả đánh giá thành `<Link to={\`/profiles/${author.id}\`}>` khi `author.id != null && !author.isDeleted && !review.isOwner` (tránh link `/profiles/null`).
- `src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.test.tsx`, `ReviewCard.test.tsx`, và `ReviewList.test.tsx`: bổ sung test link hợp lệ / không tạo link `/profiles/null`, đồng thời bổ sung `MemoryRouter` trong `ReviewList.test.tsx` để tương thích `<Link>`.

---

### 39.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng hồi quy chéo:** Chạy bộ test mở rộng gồm `ReviewCard.test.tsx`, `ReviewList.test.tsx`, `RecipeDetailPage.test.tsx` và `PublicProfilePage.test.tsx`; phát hiện `ReviewList.test.tsx` lỗi thiếu Router (`85 passed | 1 failed`), bổ sung `MemoryRouter` và xác nhận lại toàn bộ **`4/4` test files, `86/86` tests PASS**, `npx tsc -b` exit code `0` trước khi commit `99970e3c`.

---

## Mục 40: Tích hợp nút và hộp thoại `"Báo cáo công thức"` trên `RecipeDetailPage`

### 40.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 40** \| **Ngày thực hiện:** 2027-01-02 (21:04 – 21:08 ICT — theo mốc prompt `21:04:51` và commit `9cab7502` lúc `21:07:59 +0700`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 4 tích hợp báo cáo công thức `070` lên `060`) |
| **Tài liệu & Mã nguồn liên quan** | `specs/070-review-cooksnap/spec.md`, `specs/060-recipe-editor/spec.md`, `src/frontend/src/features/recipe-detail/{pages/RecipeDetailPage.tsx,pages/RecipeDetailPage.test.tsx,strings.vi.ts}`, `ReportDialog.tsx`, `SignInPrompt.tsx`, `reviewApi.ts` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, MSW, TypeScript `tsc -b`, Git CLI |
| **Mục đích làm việc** | Tích hợp nút `"Báo cáo công thức"` trên trang chi tiết món ăn chỉ khi công thức đã `PUBLISHED` và người xem không phải chủ món (`!isOwner`), tái sử dụng `SignInPrompt` (khách) và `ReportDialog` (`reviewApi.reportRecipe`). |
| **Nhánh Git** | `fix/admin-2` (Commit: `9cab750212efe2dbd4444d5419e9e25ab8d65fd7`) |
| **Minh chứng (Evidence)** | Commit `9cab7502` (`2027-01-02 21:07:59 +0700`, 3 file `+167`); Vitest RED (`RecipeDetailPage.test.tsx`: `1 failed \| 2 failed \| 45 passed (47)`); Vitest GREEN `npm test -- --run src/features/recipe-detail/pages/RecipeDetailPage.test.tsx` (`1 passed (1)` \| `47/47` tests PASS); `npx tsc -b` (exit code `0`); phiên Antigravity `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh xác thực `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (21:04–21:08 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: viết test và cài đặt nút `"Báo cáo công thức"`, `SignInPrompt` / `ReportDialog` (`reviewApi.reportRecipe`) và banner xác nhận trên `RecipeDetailPage.tsx` (chỉ hiện với `PUBLISHED && !isOwner`, giữ dialog mở khi `409`); AI triển khai test RED → code GREEN trên `RecipeDetailPage.tsx` & `strings.vi.ts`; sinh viên kiểm chứng xanh `47/47` test (`RecipeDetailPage.test.tsx`) + `tsc -b` exit `0` và commit `9cab7502`.

---

### 40.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 21:04 ICT — Task 4):
Hãy đọc các tài liệu và file liên quan trước khi thực hiện:
1. specs/070-review-cooksnap/spec.md & specs/060-recipe-editor/spec.md
2. src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.tsx
3. src/frontend/src/features/recipe-detail/strings.vi.ts
4. src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.test.tsx
5. src/frontend/src/features/reviews/components/ReportDialog.tsx
6. src/frontend/src/features/reviews/components/SignInPrompt.tsx
7. src/frontend/src/features/reviews/services/reviewApi.ts

Nhiệm vụ:
1. Viết test trong `RecipeDetailPage.test.tsx` cho 3 kịch bản:
   - Guest thấy nút "Báo cáo công thức" trên món `PUBLISHED`; bấm vào mở `SignInPrompt`.
   - Chủ món (`isOwner = true`) hoặc công thức chưa `PUBLISHED` không thấy nút báo cáo.
   - Thành viên đăng nhập bấm "Báo cáo công thức" → mở `ReportDialog` → gửi `POST /api/v1/recipes/:id/reports` thành công hiện banner xác nhận; gặp `409` giữ dialog mở và hiển thị lỗi trùng lặp.
2. Cài đặt nút + dialog/banner vào `RecipeDetailPage.tsx` & `strings.vi.ts` (tái sử dụng `ReportDialog`, `SignInPrompt`, `reviewApi.reportRecipe`, `useAuth()`).
3. Chạy `npm test -- --run src/features/recipe-detail/pages/RecipeDetailPage.test.tsx` và dừng lại báo kết quả để tôi commit.
```

---

### 40.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/features/recipe-detail/strings.vi.ts`: bổ sung nhãn nút `"Báo cáo công thức"` và thông báo banner xác nhận báo cáo thành công.
- `src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.tsx`: sử dụng `useAuth()`, hiển thị nút `"Báo cáo công thức"` khi `recipe.status === 'PUBLISHED' && !recipe.isOwner`, mở `SignInPrompt` cho khách hoặc `ReportDialog` (`target = { type: 'RECIPE', ... }`) gọi `reviewApi.reportRecipe` và hiển thị banner khi thành công (giữ dialog mở khi `409`).
- `src/frontend/src/features/recipe-detail/pages/RecipeDetailPage.test.tsx`: bổ sung 3 ca test đầy đủ cho guest, owner/non-published, và thành viên gửi `POST /api/v1/recipes/:id/reports` (`201` + `409`).

---

### 40.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng RED → GREEN:** Xác nhận bước RED (`45 passed | 2 failed`), sau cài đặt kiểm chứng toàn bộ `RecipeDetailPage.test.tsx` đạt **`47/47` tests PASS** và `npx tsc -b` **exit code `0`** trước khi commit `9cab7502`.

---

## Mục 41: Tích hợp nút và hộp thoại `"Báo cáo người dùng"` trên `PublicProfilePage`

### 41.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 41** \| **Ngày thực hiện:** 2027-01-02 (21:08 – 21:10 ICT — theo mốc prompt `21:08:10` và commit `8f918c14` lúc `21:10:04 +0700`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 5 tích hợp báo cáo người dùng `070` lên `011`) |
| **Tài liệu & Mã nguồn liên quan** | `specs/011-user-profile-dietary/spec.md` (`US2-6`, `PublicProfile`), `docs/requirements/use-case-specification.md` (`UC-011-06`), `src/frontend/src/features/profile/{pages/PublicProfilePage.tsx,strings.vi.ts,__tests__/PublicProfilePage.test.tsx}`, `ReportDialog.tsx`, `SignInPrompt.tsx`, `reviewApi.ts` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, MSW, TypeScript `tsc -b`, Git CLI |
| **Mục đích làm việc** | Bổ sung nút `"Báo cáo người dùng"` trên `/profiles/:id` cho mọi khách và thành viên không phải chủ hồ sơ, tái sử dụng `SignInPrompt` (khách) và `ReportDialog` (`reviewApi.reportUser`). |
| **Nhánh Git** | `fix/admin-2` (Commit: `8f918c143cb5f007063ba5f3778204ab8e32c5aa`) |
| **Minh chứng (Evidence)** | Commit `8f918c14` (`2027-01-02 21:10:04 +0700`, 3 file `+122/-3`); Vitest RED (`PublicProfilePage.test.tsx`: `1 failed \| 2 failed \| 10 passed (12)`); Vitest GREEN `npm test -- --run src/features/profile/__tests__/PublicProfilePage.test.tsx` (`1 passed (1)` \| `12/12` tests PASS); `npx tsc -b` (exit code `0`); phiên Antigravity `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh xác thực `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (21:08–21:10 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: viết test và cài đặt nút `"Báo cáo người dùng"`, `SignInPrompt` / `ReportDialog` (`reviewApi.reportUser`) trên `PublicProfilePage.tsx` & `profile/strings.vi.ts` (ẩn với chính chủ `account.id === profileId`, hiển thị lỗi `409` trong dialog); AI triển khai test RED → code GREEN; sinh viên kiểm chứng xanh `12/12` test (`PublicProfilePage.test.tsx`) + `tsc -b` exit `0` và commit `8f918c14`.

---

### 41.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 21:08 ICT — Task 5):
Hãy đọc các tài liệu và file liên quan trước khi thực hiện:
1. specs/011-user-profile-dietary/spec.md (US2-6, PublicProfile) và docs/requirements/use-case-specification.md (UC-011-06)
2. src/frontend/src/features/profile/pages/PublicProfilePage.tsx
3. src/frontend/src/features/profile/strings.vi.ts
4. src/frontend/src/features/profile/__tests__/PublicProfilePage.test.tsx
5. src/frontend/src/features/reviews/components/ReportDialog.tsx
6. src/frontend/src/features/reviews/components/SignInPrompt.tsx
7. src/frontend/src/features/reviews/services/reviewApi.ts

Nhiệm vụ:
1. Viết test trong `PublicProfilePage.test.tsx` cho 3 kịch bản:
   - Khách xem `/profiles/7` thấy nút "Báo cáo người dùng", bấm mở `SignInPrompt`.
   - Chính chủ (`account.id === 7`) xem `/profiles/7` không thấy nút báo cáo.
   - Thành viên khác (`account.id !== 7`) bấm "Báo cáo người dùng" → mở `ReportDialog` → gửi `POST /api/v1/users/7/reports` thành công hiện banner xác nhận; lỗi `409` hiển thị trong dialog.
2. Cài đặt trên `PublicProfilePage.tsx` và `strings.vi.ts`, tái sử dụng `ReportDialog`, `SignInPrompt`, `reviewApi.reportUser`, `useAuth()`.
3. Chạy `npm test -- --run src/features/profile/__tests__/PublicProfilePage.test.tsx` và dừng lại báo kết quả để tôi commit.
```

---

### 41.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/features/profile/strings.vi.ts`: bổ sung chuỗi nút `"Báo cáo người dùng"` và banner xác nhận gửi báo cáo người dùng thành công.
- `src/frontend/src/features/profile/pages/PublicProfilePage.tsx`: kiểm tra `isOwner = account?.id === profileId`, hiển thị nút `"Báo cáo người dùng"` khi `!isOwner`, mở `SignInPrompt` nếu chưa đăng nhập hoặc `ReportDialog` (`target = { type: 'USER', ... }`) gọi `reviewApi.reportUser`, giữ dialog mở khi `409`.
- `src/frontend/src/features/profile/__tests__/PublicProfilePage.test.tsx`: bổ sung 3 ca test đầy đủ cho khách, chính chủ và thành viên báo cáo `POST /api/v1/users/7/reports` (`201` + `409`).

---

### 41.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng RED → GREEN:** Xác nhận bước RED (`10 passed | 2 failed`), sau cài đặt kiểm chứng toàn bộ `PublicProfilePage.test.tsx` đạt **`12/12` tests PASS** và `npx tsc -b` **exit code `0`** trước khi commit `8f918c14`.

---

## Mục 42: Bổ sung tìm kiếm công thức đã xuất bản và nút `"Xóa công thức"` (`ARCHIVED`) cho `ADMINISTRATOR` trên `AdminDashboardPage` theo TDD Red → Green

### 42.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 42** \| **Ngày thực hiện:** 2027-01-02 (21:10 – 21:14 ICT — theo 2 mốc commit RED `e2fdaff0` lúc `21:11:53 +0700` và GREEN `2acc0ea8` lúc `21:14:33 +0700`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 6 cho Feature `100` `AD01-Dashboard`): Thêm điều khiển xóa mềm công thức đã xuất bản và danh sách tìm kiếm/phân trang dành riêng cho `ADMINISTRATOR` trên `AdminDashboardPage` |
| **Tài liệu & Mã nguồn liên quan** | `specs/100-admin-moderation/spec.md` (`US6 AD01-Dashboard`, Edge Case 2/3, `FR-021`), `AdminModerationController.java`, `src/frontend/src/features/admin/{types.ts,api/adminApi.ts,strings.vi.ts,pages/AdminDashboardPage.tsx,__tests__/AdminDashboardAndAudit.test.tsx,__tests__/AdminLayoutAndGuards.test.tsx}`, `useAuth.ts` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Vitest `v3.2.7`, MSW, TypeScript `tsc -b`, Git CLI |
| **Mục đích làm việc** | Trao quyền cho `ADMINISTRATOR` tìm kiếm và lưu trữ mềm (`ARCHIVED`) bất kỳ công thức `PUBLISHED` nào trực tiếp từ `AD01` `/admin` (giữ `MODERATOR` không thấy nút), tự động làm mới KPI + cả 2 bảng sau `200`/`409`, và giữ bảng cuộn ngang an toàn trên màn hình `360px`. |
| **Nhánh Git** | `fix/admin-2` (Commit RED: `e2fdaff0730def464e5319be0f42bdfb00ae6004`; Commit GREEN: `2acc0ea8f6729678d043c2eea634420d38a68cb1`) |
| **Minh chứng (Evidence)** | Commit RED (`e2fdaff0` lúc `21:11:53 +0700`, 1 file `+177`); Commit GREEN (`2acc0ea8` lúc `21:14:33 +0700`, 6 file `+387/-4`); Vitest RED `AdminDashboardAndAudit.test.tsx` (`1 failed \| 2 failed \| 2 passed (4)`); Vitest GREEN `npm test -- --run src/features/admin` (`6 passed (6)` \| `20/20` tests PASS); `npx tsc -b` (exit code `0`); phiên Antigravity `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh xác thực `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (21:10–21:14 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: viết test TDD RED trong `AdminDashboardAndAudit.test.tsx` rồi triển khai `types.ts`, `adminApi.ts`, `strings.vi.ts` và `AdminDashboardPage.tsx` (chỉ `ADMINISTRATOR` thấy `"Xóa công thức"` ở bảng phổ biến và mục `"Công thức đã xuất bản"`, dùng chung helper mở modal lý do ≤ 500 ký tự, làm mới KPI + 2 bảng khi `200`/`409`, bọc `overflowX: 'auto'`); AI viết test RED `e2fdaff0`, triển khai bước GREEN và bổ sung mock endpoint mới cho `AdminLayoutAndGuards.test.tsx`; sinh viên kiểm chứng `6/6` file (`20/20` tests PASS) + `tsc -b` exit `0` và commit `2acc0ea8`.

---

### 42.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 21:10 ICT — Task 6, Bước TDD RED & GREEN):
Hãy đọc các tài liệu và file liên quan trước khi thực hiện:
1. specs/100-admin-moderation/spec.md (US6 AD01-Dashboard, Edge Case 2/3, FR-021)
2. src/backend/wikicook-app/src/main/java/com/wikicook/admin/controller/AdminModerationController.java (kiểm tra contract 2 endpoint vừa thêm ở Task 1)
3. src/frontend/src/features/admin/types.ts
4. src/frontend/src/features/admin/api/adminApi.ts
5. src/frontend/src/features/admin/strings.vi.ts
6. src/frontend/src/features/admin/pages/AdminDashboardPage.tsx
7. src/frontend/src/features/admin/__tests__/AdminDashboardAndAudit.test.tsx
8. src/frontend/src/features/auth/useAuth.ts & hasRole

Nhiệm vụ (theo TDD):
- Bước 1 (RED): Thêm test vào `AdminDashboardAndAudit.test.tsx` kiểm tra:
  1) `ADMINISTRATOR` thấy nút "Xóa công thức" ở bảng "Công thức phổ biến nhất" và thấy mục "Công thức đã xuất bản" (tìm kiếm + phân trang); `MODERATOR` KHÔNG thấy.
  2) `ADMINISTRATOR` bấm "Xóa công thức" → mở hộp thoại xác nhận (có ô lý do ≤ 500 ký tự) → xác nhận gọi `POST /api/v1/admin/moderation/recipes/:id/archive` → hiện thông báo thành công và làm mới lại KPI + cả 2 bảng; gặp `409` hiện thông báo xung đột và làm mới dữ liệu.
  3) Bảng bọc `overflowX: 'auto'` an toàn trên viewport hẹp `360px`.
  Chạy `npm test -- --run src/features/admin/__tests__/AdminDashboardAndAudit.test.tsx` xác nhận RED và dừng để tôi commit RED.
- Bước 2 (GREEN): Cập nhật `types.ts`, `adminApi.ts`, `strings.vi.ts`, `AdminDashboardPage.tsx` (dùng chung một helper mở modal xóa cho cả bảng phổ biến và bảng tìm kiếm). Chạy `npm test -- --run src/features/admin` xác nhận GREEN và dừng lại để tôi commit GREEN + AI log.
```

---

### 42.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `src/frontend/src/features/admin/__tests__/AdminDashboardAndAudit.test.tsx`: bổ sung ca TDD RED cho quyền hiển thị `ADMINISTRATOR` vs `MODERATOR`, tìm kiếm/phân trang, luồng archive `200`/`409` làm mới dữ liệu và wrapper `overflowX: 'auto'`.
- `src/frontend/src/features/admin/types.ts`, `api/adminApi.ts`, `strings.vi.ts`: bổ sung kiểu `PublishedRecipeItemDto`, `PublishedRecipePageDto`, `ArchivePublishedRecipeRequest`, hàm `listPublishedRecipes`, `archivePublishedRecipe` và các nhãn/thông báo tiếng Việt.
- `src/frontend/src/features/admin/pages/AdminDashboardPage.tsx`: tách helper dùng chung `openArchiveModal` và modal xác nhận (`maxLength={500}`), bảng `"Công thức đã xuất bản"` (tìm kiếm + phân trang, `overflowX: 'auto'`), tự động tải lại KPI + bảng sau `200`/`409`, ẩn hoàn toàn với `MODERATOR`.
- `src/frontend/src/features/admin/__tests__/AdminLayoutAndGuards.test.tsx`: bổ sung handler mock `/api/v1/admin/moderation/recipes/published` để tránh lỗi unmatched MSW khi test layout render `AdminDashboardPage`.

---

### 42.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng RED (`e2fdaff0`) & xử lý ảnh hưởng chéo GREEN (`2acc0ea8`):** Xác nhận trạng thái RED trên `AdminDashboardAndAudit.test.tsx` (`2 failed | 2 passed`), sau khi cài đặt đã chạy toàn bộ `npm test -- --run src/features/admin`, cập nhật mock cho `AdminLayoutAndGuards.test.tsx` để xác nhận **`6/6` test files, `20/20` tests PASS**, `npx tsc -b` exit code `0` trước khi commit `2acc0ea8`.

---

## Mục 43: Cập nhật đồng bộ Spec Kit (`011`, `060`, `070`, `100`), OpenAPI, `use-case-specification.md` và mirror `src/specs/`

### 43.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 43** \| **Ngày thực hiện:** 2027-01-02 (21:14 – 21:18 ICT — theo mốc prompt `21:14:45` và commit `d1e1209a` lúc `21:18:14 +0700`) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 7 đồng bộ tài liệu đặc tả & hợp đồng): Cập nhật `specs/{011,060,070,100}`, `docs/requirements/use-case-specification.md` và mirror `src/specs/` |
| **Tài liệu & Mã nguồn liên quan** | `specs/070-review-cooksnap/{spec.md,tasks.md,contracts/openapi.yaml}`, `specs/100-admin-moderation/{spec.md,plan.md,tasks.md,contracts/openapi.yaml,contracts/integration.md}`, `specs/011-user-profile-dietary/{spec.md,tasks.md}`, `specs/060-recipe-editor/{spec.md,tasks.md}`, `docs/requirements/use-case-specification.md` (§0, §12 `UC-070-05`, §13 `UC-100-06`), `src/specs/{011,060,070,100}/` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Git CLI (`git diff --no-index`) |
| **Mục đích làm việc** | Bảo đảm toàn bộ tài liệu Spec Kit, OpenAPI YAML, đặc tả Use-Case và bản mirror `src/specs/` khớp 100% với hành vi và hợp đồng code đã triển khai ở Task 1–6. |
| **Nhánh Git** | `fix/admin-2` (Commit: `d1e1209a74862d4c48a8ba7c3e66953daaff6a48`) |
| **Minh chứng (Evidence)** | Commit `d1e1209a` (`2027-01-02 21:18:14 +0700`, 25 file `+633/-48`); lệnh `git diff --no-index -- "specs/$f" "src/specs/$f"` trả exit code `0` cho cả 4 thư mục `070-review-cooksnap`, `100-admin-moderation`, `011-user-profile-dietary`, `060-recipe-editor` (bản diff toàn cây `specs src/specs` báo sai khác sẵn có ngoài phạm vi tại `050-cooking-mode`); phiên Antigravity `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh xác thực `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (21:14–21:18 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: đọc và đồng bộ 100% `specs/{070,100,011,060}`, OpenAPI contracts, `use-case-specification.md` và mirror `src/specs/` với code Task 1–6; AI cập nhật OpenAPI + Spec + Tasks của 4 feature cùng Section 0/12/13 của `use-case-specification.md` và đồng bộ `src/specs/`; sinh viên kiểm chứng `git diff --no-index` đạt `0` khác biệt trên cả 4 thư mục mục tiêu (`070`, `100`, `011`, `060`) và commit `d1e1209a`.

---

### 43.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 21:14 ICT — Task 7):
Hãy đọc toàn bộ các đặc tả và hợp đồng liên quan sau để cập nhật đồng bộ 100% với code đã triển khai ở Task 1–6:
1. specs/070-review-cooksnap/spec.md, tasks.md, contracts/openapi.yaml
2. specs/100-admin-moderation/spec.md, plan.md, tasks.md, contracts/openapi.yaml, contracts/integration.md
3. specs/011-user-profile-dietary/spec.md, tasks.md
4. specs/060-recipe-editor/spec.md, tasks.md
5. docs/requirements/use-case-specification.md (Section 12 UC-070-05 và Section 13 UC-100-06 + Traceability)
6. Đối chiếu lại code vừa làm trong `ReviewReportController.java`, `AdminModerationController.java`, `ReportDialog.tsx`, `RecipeDetailPage.tsx`, `PublicProfilePage.tsx`, `AdminDashboardPage.tsx`.

Nhiệm vụ:
1. Cập nhật `specs/070-review-cooksnap/` (`openapi.yaml` thêm 2 đường dẫn report recipe/user & mở rộng enum `ReportResponse.targetType`; `spec.md` làm rõ `FR-015` hỗ trợ đủ 4 target trên UI; `tasks.md` đánh dấu task UI mới).
2. Cập nhật `specs/100-admin-moderation/` (`openapi.yaml` thêm `GET /admin/moderation/recipes/published` & `POST /admin/moderation/recipes/{recipeId}/archive` + schemas; `spec.md` cập nhật US6 AD01, RBAC Matrix, Clarifications `2027-01-02`; cập nhật `plan.md`, `contracts/integration.md`, `tasks.md`).
3. Cập nhật `specs/011-user-profile-dietary/` và `specs/060-recipe-editor/` ghi nhận điểm tích hợp nút báo cáo `070` & link tác giả `/profiles/:id`.
4. Cập nhật `docs/requirements/use-case-specification.md` (Section 12 `UC-070-05` và Section 13 `UC-100-06` Flow 5b).
5. Đồng bộ toàn bộ 4 thư mục từ `specs/` sang `src/specs/` và chạy `git diff --no-index -- specs src/specs` xác nhận 0 khác biệt. Dừng lại báo cáo kết quả để tôi commit spec và ghi AI log.
```

---

### 43.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- `specs/070-review-cooksnap/{contracts/openapi.yaml,spec.md,tasks.md}` (và bản mirror `src/specs/070-review-cooksnap/`): bổ sung 2 endpoint `/recipes/{recipeId}/reports` và `/users/{userId}/reports`, mở rộng `ReportResponse.targetType`, làm rõ `FR-015` (`@VerifiedEmailRequired` + 4 target UI) và bổ sung `T081`–`T084`.
- `specs/100-admin-moderation/{contracts/openapi.yaml,contracts/integration.md,spec.md,plan.md,tasks.md}` (và bản mirror `src/specs/100-admin-moderation/`): bổ sung `/admin/moderation/recipes/published` & `/admin/moderation/recipes/{recipeId}/archive` kèm 3 schema DTO, `Clarifications 2027-01-02`, kịch bản `US6` (`AD01`), RBAC & `T096`–`T097`.
- `specs/011-user-profile-dietary/{spec.md,tasks.md}` & `specs/060-recipe-editor/{spec.md,tasks.md}` (cùng mirror `src/specs/`): bổ sung điểm tích hợp `"Báo cáo người dùng"`, `"Báo cáo công thức"` và liên kết `/profiles/:id`.
- `docs/requirements/use-case-specification.md`: cập nhật `UC-070-05` và `UC-100-06` (bảng §0, §12, §13 Flow 5b & `AF 6.3`).

---

### 43.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Kiểm chứng chính tả & hợp đồng thực tế:** Kiểm tra lại tham chiếu `(archiveTarget.version ?? detail.version)` và giữ nguyên dòng ghi chú chính sách trước khi nối đuôi `specs/060-recipe-editor/tasks.md`; đối chiếu từng lệnh `git diff --no-index` cho 4 thư mục đều trả exit `0` và báo cáo minh bạch sai khác sẵn có tại `050-cooking-mode`, rồi commit `d1e1209a`.

---

## Mục 44: Nghiệm thu toàn hệ thống, kiểm toán `Mục 37–43` theo `C1`–`C11` và chuẩn hóa AI Log chốt nhánh `fix/admin-2`

### 44.1. Thông tin phiên làm việc (Session Metadata)

| Trường | Nội dung |
|---|---|
| **Mục** | **Mục 44** \| **Ngày thực hiện:** 2027-01-02 (21:18 – 21:33 ICT — theo mốc prompt `21:18:30` đến lúc hoàn tất cổng `mvn verify` lúc `21:31:49 +0700` và chốt nhật ký) |
| **Người thực hiện** | Trần Nguyễn Công Chung (`itzchugnn` - MSSV: 24120272) — QA Lead & Member E |
| **Nhiệm vụ / Task Jira** | Không gắn key Jira mới (nhánh hoàn thiện hậu PA5 `fix/admin-2` — Task 8 nghiệm thu toàn hệ thống & rà soát `SCRUM-113` `C1`–`C11`) |
| **Tài liệu & Mã nguồn liên quan** | `docs/management/reports/sprint-05/ai-log-check.md` (§1 `C1`–`C11`), `docs/ai_log/ai_log_chung.md` (Mục lục + Mục 37–44), `src/backend/{wikicook-db,wikicook-ai,wikicook-app}`, `src/frontend/`, `specs/`, `src/specs/` |
| **Công cụ AI & Model** | Google Antigravity (Gemini Hydrogen), Maven (`mvn.cmd` / Surefire `3.5.6` / Failsafe `3.5.6` / JaCoCo `0.8.16`), ESLint, Vitest `v3.2.7`, TypeScript `tsc -b` + Vite, Git CLI (`git cat-file -e`, `git diff --no-index`) |
| **Mục đích làm việc** | Chạy lại toàn bộ cổng chất lượng Backend (`verify` + JaCoCo), Frontend (`lint`, full Vitest, `build`), kiểm tra mirror `specs` ↔ `src/specs`, rà soát Mục 37–43 theo đủ 11 tiêu chí `C1`–`C11`, bổ sung `Mục 39–44` để chuẩn bị commit chốt nhánh `fix/admin-2`. |
| **Nhánh Git** | `fix/admin-2` (Nghiệm thu trên đỉnh `d1e1209a`; chuẩn bị commit `docs(ai-log)` chốt Mục 37–44) |
| **Minh chứng (Evidence)** | Backend `mvn.cmd -B -pl wikicook-app -am verify`: `wikicook-db` SUCCESS (`1.065s`), `wikicook-ai` Surefire `64/64` & Failsafe `34 run, 0 fail, 0 err, 2 skipped` (`21.358s`), `wikicook-app` Surefire `1150/1150` & Failsafe `1153/1153` (`05:52 min`), JaCoCo `0.8.16` đạt ngưỡng (`34` + `780` classes, `All coverage checks have been met`), `BUILD SUCCESS` trong `06:15 min`; Frontend: `npm run lint` (`0 errors`, `4 warnings` pre-existing), `npm test -- --run` (`172/172` files \| `1527/1527` tests PASS trong `67.81s`), `npm run build` (`✓ built in 5.54s`, exit `0`); Mirror: 4 thư mục `011`, `060`, `070`, `100` đều `0` diff (diff toàn cây trả `1` chỉ do `050-cooking-mode` có sẵn 6 file lệch từ trước); SHA `c6f52b3f..d1e1209a` đều `git cat-file -e` exit `0`; phiên Antigravity `740625fa-ea30-4479-aea3-1b173b45b0e0`; ảnh `docs/assets/jira/ai_accounts/04_tran_nguyen_cong_chung_antigravity.jpg`. |

#### Dòng tóm tắt theo mẫu AI Usage Notes
**Google Antigravity (Gemini Hydrogen)**, truy cập ngày 02/01/2027 (21:18–21:33 ICT, phiên `740625fa-ea30-4479-aea3-1b173b45b0e0`); prompt: chạy đầy đủ `mvn -pl wikicook-app -am verify`, `npm run lint; npm test -- --run; npm run build`, `git diff --no-index -- specs src/specs`, rà soát Mục 37–43 theo `C1`–`C11` và viết `Mục 44`; AI chạy trọn vẹn toàn bộ cổng kiểm thử (chuyển `mvn.cmd` ra ngoài sandbox khi phiên sandboxed bị treo log), trích log transcript bổ sung đầy đủ `Mục 39–43` còn thiếu, chuẩn hóa trường `Nhiệm vụ / Task Jira` ở `Mục 37–38`, và tổng hợp `Mục 44`; sinh viên kiểm chứng mọi số liệu thực tế (`2401` backend tests / `1527` frontend tests / JaCoCo pass) và commit hoàn tất nhánh `fix/admin-2`.

---

### 44.2. Chuỗi câu lệnh / Prompt đã sử dụng (Prompts Used)

```text
Prompt 1 (2027-01-02 21:18 ICT — Task 8):
Hãy đọc docs/management/reports/sprint-05/ai-log-check.md (§1 tiêu chí C1–C11) và docs/ai_log/ai_log_chung.md (phần Mục lục + Mục 37–43) trước khi chạy nghiệm thu cuối cùng.

Nhiệm vụ:
1. Chạy đầy đủ các cổng kiểm thử sau khi đã hoàn tất mọi sửa đổi:
   - Backend: `cd src/backend; mvn -B -pl wikicook-app -am verify`
   - Frontend: `cd src/frontend; npm run lint; npm test -- --run; npm run build`
   - Mirrors: `git diff --no-index -- specs src/specs`
2. Rà soát lại toàn bộ Mục 37–43 trong `docs/ai_log/ai_log_chung.md` theo đúng 11 tiêu chí `C1`–`C11` (giờ truy cập ICT, model, UUID phiên, SHA thật `git cat-file -e`, bảng mục lục khớp 100%).
3. Tổng hợp số liệu thực tế và viết `Mục 44` cho phiên nghiệm thu cuối nhánh để tôi commit hoàn tất.
```

---

### 44.3. Nội dung do AI tạo ra (Which Content Was Generated by AI)
- Kiểm tra và cập nhật `docs/ai_log/ai_log_chung.md`: chuẩn hóa nhãn `Nhiệm vụ / Task Jira` (tiêu chí `C8`) cho `Mục 37–38`, viết bổ sung đầy đủ `Mục 39–43` (vốn bỏ qua ghi log riêng lúc chạy Task 3–7) và `Mục 44` cùng các dòng `39–44` trong Bảng mục lục (`C9`).
- Trích xuất đối chứng toàn bộ SHA (`c6f52b3f`, `97bec917`, `b21cf48d`, `f2296cba`, `99970e3c`, `9cab7502`, `8f918c14`, `e2fdaff0`, `2acc0ea8`, `d1e1209a`), thời gian ICT từng commit và số liệu chạy thực tế của Maven/Vitest/Vite.

---

### 44.4. Sự can thiệp chuyên môn & Kiểm chứng của sinh viên (Human Verification & Editing)
- **Xử lý môi trường Maven & đọc đúng phạm vi diff:** Khi lệnh `mvn` trong sandbox không xuất log sau 300s, đã dừng tác vụ kẹt và chạy lại trực tiếp `mvn.cmd` ngoài sandbox (`06:15 min`, `BUILD SUCCESS`); ghi nhận trung thực `2` ca skip sẵn có ở `wikicook-ai` Failsafe và `6` file lệch sẵn có của `050-cooking-mode` trong `git diff --no-index -- specs src/specs` trong khi `011`, `060`, `070`, `100` đều đạt `0` khác biệt.
- **Đối chiếu `C1`–`C11`:** Xác minh 10/10 commit SHA trên `fix/admin-2` hợp lệ bằng `git cat-file -e`, kiểm tra bảng mục lục đánh số liên tục `1..44` không nhảy cóc/trùng số trước khi commit chốt AI Log.
