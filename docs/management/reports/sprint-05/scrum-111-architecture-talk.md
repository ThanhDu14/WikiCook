# Phần trình bày kiến trúc trong demo cuối (2:30)
*Performed by: Mai Văn Hiển (MaiHien3507), soạn với Claude Code | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), chưa review | Edited by: Mai Văn Hiển (MaiHien3507)*

Dùng cho phần 5 của [kịch bản demo](scrum-111-demo-script.md) §3.5. Nội dung đã đối chiếu với mã ở `84f1c173`. Lời nói khoảng 260 tiếng, chừa thời gian chỉ sơ đồ và chuyển tab. Cần đọc thử có bấm giờ vì chưa ai đo thật.

## 1. Mở sẵn trước khi nói

1. Sơ đồ ở mục 3 của file này, xem ở chế độ Preview.
2. Terminal đã chạy `docker compose ps`.
3. Bốn tab trong IDE, theo thứ tự:
   - `specs/100-admin-moderation/spec.md`, dòng 230 (FR-009)
   - `.../admin/controller/AdminReportController.java`, dòng 62
   - `.../admin/service/ReportModerationService.java`, dòng 159
   - `.../admin/service/ReportModerationServiceTest.java`, dòng 156

Không chiếu [architecture.md](../../../analysis-and-design/architecture.md) §2–§5 trước khi file này được cập nhật (mục 6).

## 2. Lời nói

| Thời gian | Màn hình | Lời nói |
| --- | --- | --- |
| 0:00–0:35 | Sơ đồ | "Phần vừa demo chạy trên ba khối chính. Giao diện là React và TypeScript, được nginx phục vụ. Backend là Spring Boot trên Java 21. Dữ liệu nằm trong PostgreSQL 16, có thêm pgvector để tìm món gần nghĩa. Cả hệ thống khởi động bằng một lệnh Docker Compose." |
| 0:35–1:15 | Sơ đồ, chỉ theo mũi tên | "Trình duyệt chỉ nói chuyện với nginx. nginx chuyển các lời gọi API sang backend. Backend là một ứng dụng duy nhất, chia gói theo tính năng: tìm kiếm, công thức, thực đơn, đánh giá, quản trị. Khi moderator duyệt một công thức, trạng thái và chỉ mục tìm kiếm được cập nhật trong cùng một giao dịch, nên khách tìm thấy món ngay. Việc gọi AI chỉ bắt đầu sau khi giao dịch hoàn tất. AI có lỗi thì công thức vẫn được đăng." |
| 1:15–2:15 | Bốn tab IDE, mỗi tab khoảng 15 giây | "Nhóm làm từng tính năng theo Spec Kit: đặc tả, kế hoạch, danh sách việc, rồi mới viết mã. Lấy ví dụ thao tác ẩn đánh giá vừa rồi. Yêu cầu FR-009 nói moderator phải ẩn được nội dung bị báo cáo. Đây là API nhận yêu cầu đó. Đây là phần xử lý: ẩn đánh giá, tính lại điểm trung bình và ghi nhật ký. Còn đây là test kiểm tra đúng hành vi này. CI chạy test mỗi khi có pull request sửa backend." |
| 2:15–2:30 | Sơ đồ | "Tóm lại, mỗi thao tác các thầy cô vừa xem đều lần được từ yêu cầu tới mã và test. Phần trình bày của nhóm em đến đây là hết, mời thầy cô đặt câu hỏi." |

**Nếu bị thiếu giờ:** bỏ tab controller. **Nếu phần 4 chưa kịp ẩn đánh giá:** đổi "vừa rồi" thành "của moderator".

## 3. Sơ đồ để chiếu

```mermaid
flowchart LR
    U(["Người dùng<br/>trình duyệt"]) -->|HTTP 3000| W["web<br/>nginx + React"]
    W -->|"/api/v1"| A["app<br/>Spring Boot, Java 21<br/>chia gói theo tính năng"]
    A -->|JDBC| D[("db<br/>PostgreSQL 16<br/>+ pgvector")]
    A --> M[/"media<br/>ảnh tải lên"/]
    A -->|SMTP| P["mailpit<br/>hộp thư thử nghiệm"]
    A -.->|"chỉ khi AI ở chế độ live"| G["Google Gemini"]
```

## 4. Câu hỏi có thể gặp

| Câu hỏi | Trả lời ngắn |
| --- | --- |
| Vì sao không dùng microservices? | Nhóm 5 người, một database. Một ứng dụng chia gói dễ triển khai, và các bước cần nhất quán nằm chung một giao dịch. |
| Tìm kiếm hoạt động thế nào? | PostgreSQL full-text search, bỏ dấu tiếng Việt. Tên món có trọng số cao nhất, sau đó đến nguyên liệu, rồi mô tả. |
| pgvector dùng ở đâu? | Ở thực đơn AI, để chọn ra các món phù hợp trước khi đưa cho mô hình. Ô tìm kiếm không dùng pgvector. |
| AI hỏng hoặc hết lượt thì sao? | Thực đơn chuyển sang bản tạo tự động và ghi rõ là không dùng AI. Dinh dưỡng hiện "Chưa có số liệu". |
| AI có quyết định cảnh báo dị ứng không? | Không. Cảnh báo dựa trên liên kết giữa nguyên liệu và chất gây dị ứng trong database. Nguyên liệu chưa được liên kết thì chưa cảnh báo được. |
| Đăng nhập bảo mật ra sao? | Access token JWT sống 15 phút, giữ trong bộ nhớ trang. Refresh token nằm trong cookie HttpOnly. Mật khẩu băm bằng BCrypt. |
| Phân quyền kiểm tra ở đâu? | Ở backend. Giao diện chỉ ẩn nút cho gọn. |
| Có bao nhiêu test? | 295 file Java có test, 164 file test giao diện và 14 file kiểm thử đầu-cuối. CI bắt buộc ngưỡng độ phủ cho một số gói, chưa phải toàn bộ. |
| Đã đưa lên cloud chưa? | Có cấu hình Terraform cho AWS trong repo. Bản demo chạy bằng Docker Compose. Hỏi Dự về trạng thái triển khai. |

## 5. Cơ sở của từng ý

| Ý trong bài | Nguồn ở `84f1c173` |
| --- | --- |
| Phiên bản công nghệ | `src/backend/pom.xml` (Spring Boot 3.5.16, Java 21), `src/frontend/package.json` (React 18.3), `src/backend/docker-compose.yml` |
| Duyệt và cập nhật chỉ mục trong một giao dịch | `RecipeModerationService.approveRecipe` gọi `searchIndexFacade.reindex` |
| AI chạy sau giao dịch | `RecipeEmbeddingEventListener`, `NutritionTriggerListener` (`AFTER_COMMIT`) |
| Ẩn đánh giá, tính lại điểm, ghi nhật ký | `ReportModerationService.executeHideContent`, `CommunityModerationService.hideReview` |
| Test của ví dụ | `ReportModerationServiceTest.hideContentOnReviewDelegatesToFacadeAndBatchCloses` |
| Spec Kit trước, mã sau | `plan.md` (`455ae85e`) và `tasks.md` (`305ab4e9`) lúc 00:13–00:15 ngày 29/11; mã (`dc59b258`) lúc 14:49 cùng ngày |

## 6. Điểm `architecture.md` đang lệch với bản demo

File này được đối chiếu lần cuối ở `4fc9622` (09/12/2026). Trên `84f1c173`:

| Đang ghi | Thực tế |
| --- | --- |
| Bộ sưu tập (080), dinh dưỡng (090), trang chi tiết công thức và nhập danh sách đi chợ là "Planned" hoặc chưa có trên `main` | Đều đã có: gói `collection`, `nutrition`, `features/recipe-detail`, `JdbcRecipeImportAdapter` |
| Migration `V001`–`V503`, không có `V502` | Đã tới `V508`, có `V502` |
| Mô hình mặc định `gemini-3.5-flash` | `gemini-3.5-flash-lite` |
| `CollectionRecipePort`, `DayNutritionPort` là bản tạm | Đã có bản thật: `CollectionRecipePortAdapter`, `NutritionDayTotals` |
| `/recipes/:id` mở trang đánh giá | Mở `RecipeDetailPage` |

PA5 yêu cầu tài liệu khớp với sản phẩm cuối, nên cần cập nhật file này trước khi đóng gói nộp.
