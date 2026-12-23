# UC-020-01: Kết quả chạy lại trên RC `84f1c173` (SCRUM-105)
*Performed by: Mai Văn Hiển (MaiHien3507), chạy bằng script với Claude Code | Reviewed by: Nguyễn Đức Duy (DucDuyNguyen15-IT), chưa review | Edited by: Mai Văn Hiển (MaiHien3507)*

Ngày chạy: 23/12/2026. Bản này thay cho cột kết quả trong [uc-020-handoff.md](uc-020-handoff.md), vốn dựa trên bản `4fc9622`.

## 1. Kết luận

- **Đường demo chạy được:** Trang chủ, gõ từ khóa, Enter, mở công thức, quay lại. Công thức vừa duyệt tìm thấy ngay.
- **12 ID chính: 10 Pass, 2 Fail (`06`, `12`), 0 Blocked.** Ca `10` trước đây Blocked nay đã Pass.
- **7 ca phụ: 6 Pass, 1 Fail (`A4`).**
- **4 lỗi mới, chưa có Jira Bug.** Lỗi cần xem trước là B1: tải lại trang thì kết quả tìm kiếm không còn ẩn món gây dị ứng.
- Cả 4 lỗi vẫn còn trên `main @ 9df924de`, vì PR #209 không đổi mã tìm kiếm.

## 2. Lỗi tìm thấy

Mức độ là đề xuất của người chạy. Chung quyết định mức cuối cùng.

| Mã | Ca | Mức đề xuất | Lỗi | Tránh khi demo |
| --- | --- | --- | --- | --- |
| B1 | 12 | S2 | Thành viên đã khai dị ứng tải lại trang `/search`, hoặc mở thẳng URL. Món có chất gây dị ứng hiện ra, không có thông báo. | Luôn tìm bằng ô tìm kiếm sau khi trang đã tải xong. Không nhấn F5 ở trang kết quả. |
| B2 | A4 | S3 | Đang có kết quả mà lượt tìm sau bị lỗi máy chủ: trang giữ kết quả cũ, không báo lỗi, không có nút "Thử lại". | Nếu số kết quả vẫn ghi từ khóa cũ, tải lại trang. |
| B3 | ngoài 12 ID | S3 | Khi mọi kết quả bị ẩn, nút "Sửa hồ sơ ăn uống" mở `/profile/diet` và ra trang 404. Route đúng là `/profile/dietary`. | Không bấm nút này. |
| B4 | 06 | S4 | Từ khóa dài hơn 100 ký tự bị cắt nhưng giao diện không báo. Spec 020 yêu cầu báo cho người dùng. | Không ảnh hưởng demo. |

### B1: tải lại trang làm mất bộ lọc dị ứng

1. Đăng nhập tài khoản có dị ứng Đậu phộng.
2. Tìm "dau phong" bằng ô tìm kiếm. Kết quả đúng: "Đã ẩn 1 món theo hồ sơ ăn uống".
3. Nhấn F5.

- **Mong đợi:** món vẫn bị ẩn (UC-020, US3).
- **Thực tế:** "Gỏi đậu phộng" hiện ra, không có thông báo. Lặp lại 3/3 lần trong bộ chạy chính và 5/5 lần khi kiểm tra riêng.
- **Nguyên nhân:** trang gọi `/recipes/search` trước khi `/auth/refresh` khôi phục phiên, nên máy chủ trả kết quả của khách. Sau khi có phiên, `useRecipeSearch` không gọi lại. PR #191 đã sửa lỗi cùng loại ở trang chi tiết.
- **Phạm vi:** trang chi tiết công thức vẫn cảnh báo dị ứng đúng sau khi tải lại.
- **Ảnh:** [trước khi tải lại](evidence/scrum-105-rc-2026-12-23/12-hidden.png), [sau khi tải lại](evidence/scrum-105-rc-2026-12-23/12-reload.png).

### B2: lỗi máy chủ bị che bởi kết quả cũ

1. Tìm "pho", có kết quả.
2. Làm API tìm kiếm trả 503, rồi tìm "canh chua".

- **Mong đợi:** "Không tải được kết quả" và nút "Thử lại".
- **Thực tế:** URL là `q=canh+chua`, trang vẫn ghi "1 công thức cho “pho”".
- **Nguyên nhân:** `SearchResultsPage` chỉ hiện lỗi khi `error && !data`.
- **Ảnh:** [kết quả cũ khi backend đã dừng](evidence/scrum-105-rc-2026-12-23/A4-stale-page.png).

## 3. Kết quả từng ca

| ID | Kết quả | Thực tế |
| --- | --- | --- |
| TC-UC-020-01-01 | Pass | `pho bo` ra "Phở bò S105", sắp theo Liên quan. Đã chạy cả trên giao diện từ Trang chủ. |
| TC-UC-020-01-02 | Pass | `PHỞ BÒ`, `phở bò`, `pho bo` ra cùng một món. |
| TC-UC-020-01-03 | Pass | `sả` và `sa` ra "Gà rang gừng S105" nhờ nguyên liệu. |
| TC-UC-020-01-04 | Pass | "Canh chua cá S105" đứng đầu khi tìm `canh chua ca`. |
| TC-UC-020-01-05 | Pass | 0 kết quả, giao diện hiện "Không tìm thấy “zzzxqj”". |
| TC-UC-020-01-06 | **Fail** | API đúng: từ khóa rỗng ra 33 món, 300 ký tự bị cắt còn 100. Giao diện không báo đã cắt (B4). |
| TC-UC-020-01-07 | Pass | Ký tự đặc biệt và thẻ HTML được hiện như văn bản, dữ liệu còn nguyên. |
| TC-UC-020-01-08 | Pass | 25 món chia 21 + 4. `page=999` về trang 2. Thứ tự Mới nhất, Nấu nhanh nhất và Đánh giá cao đều đúng. |
| TC-UC-020-01-09 | Pass | 31 món khớp cả ba bộ lọc. Bỏ một chip giữ các phần còn lại, "Xóa tất cả" giữ từ khóa. |
| TC-UC-020-01-10 | Pass | Trang chi tiết có nguyên liệu và bước nấu. Quay lại giữ từ khóa. |
| TC-UC-020-01-11 | Pass | Trước khi duyệt 0 kết quả. Duyệt xong tìm thấy ngay, không cần dựng lại chỉ mục. |
| TC-UC-020-01-12 | **Fail** | Tìm bằng ô tìm kiếm: đúng, có thông báo và nhãn "Có Đậu phộng". Tải lại trang: sai (B1). |
| TC-UC-020-01-V1 | Pass | Món chay 29/33, thuần chay 28/33. |
| TC-UC-020-01-V2 | Pass | Lọc chay với `pho bo` và `ga rang`: 0 món. |
| TC-UC-020-01-V3 | Pass | Hồ sơ ăn chay không tự ẩn món. |
| TC-UC-020-01-A1 | Pass | Thứ tự Tab hợp lý, 87 điểm dừng đều thấy rõ tiêu điểm. |
| TC-UC-020-01-A2 | Pass | Bảng lọc ở 600 px nhận tiêu điểm, Esc đóng và trả tiêu điểm. |
| TC-UC-020-01-A3 | Pass | Chỉ kiểm DOM: không có nút, ô nhập hay liên kết thiếu tên. Chưa dùng trình đọc màn hình. |
| TC-UC-020-01-A4 | **Fail** | Mở trang khi backend dừng: có báo lỗi, "Thử lại" hoạt động. Tìm tiếp trên trang đã có kết quả: không báo lỗi (B2). |

## 4. Cách chạy và giới hạn

- **Bản chạy:** `84f1c173daece94b07fe89c92b7185463cec93a6`, build Docker từ worktree sạch, database mới, AI `mock`.
- **Dữ liệu:** [scrum-105-search-catalog.sql](fixtures/scrum-105-search-catalog.sql), tài khoản giả, xác minh email qua Mailpit.
- **Bằng chứng:** [results.json](evidence/scrum-105-rc-2026-12-23/results.json), [script](evidence/scrum-105-rc-2026-12-23/uc020-retest.mjs) và ảnh cùng thư mục. Bộ chạy có 32 kiểm tra, 28 đạt.
- **Test tự động:** `npx vitest run src/features/search` đạt 87/87. Không chạy lại `mvn verify`; CI backend đã xanh ở `fce8a54`, và mã chạy từ đó đến `84f1c173` không đổi.
- **Ca 08:** điểm đánh giá được gán bằng SQL để kiểm thứ tự "Đánh giá cao".
- **B2:** bước trả 503 và lượt lặp 5/5 của B1 chạy riêng, không nằm trong `results.json`. Trong `results.json`, phần này chỉ chờ 15 giây sau khi dừng backend.
- **Thời gian báo lỗi khi backend dừng:** 3,6 giây ở lượt đầu, 39,5 giây ở lượt sau. Đây là ghi chú N2 cũ, Duy chưa quyết định.
- **Dữ liệu thật:** trên 6.220 công thức của nhóm, tìm theo tên đầy đủ của 60 món ngẫu nhiên đều ra đúng món ở vị trí đầu. Mỗi truy vấn khoảng 20–45 ms.

## 5. Việc cần quyết định

- **Chung:** tạo Jira Bug cho B1–B4 và chốt mức độ. Quy định RC yêu cầu không còn lỗi S1/S2, nên mức của B1 ảnh hưởng tới Go/No-Go.
- **Dự, Hưng:** nếu sửa B1 trước demo thì SHA đổi và phải chạy lại cả hai lượt tổng duyệt. Nếu giữ `84f1c173`, dùng cách tránh ở mục 2.
