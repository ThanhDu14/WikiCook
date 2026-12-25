# Hướng dẫn dựng máy dự phòng cho tổng duyệt và demo
*Performed by: Mai Văn Hiển (MaiHien3507), soạn với Claude Code | Reviewed by: Nguyễn Thành Dự (ThanhDu14), chưa review | Edited by: Mai Văn Hiển (MaiHien3507)*

Đã chạy thử ngày 23/12/2026 trên Windows 11, Docker 29.9.3, SHA `84f1c173`. Các lệnh dùng Git Bash, chạy từ thư mục gốc repo.

> **Ba điểm dễ sai**
> 1. Sau khi nhập công thức phải dựng chỉ mục tìm kiếm (bước 4). Thiếu bước này, tìm từ khóa nào cũng ra 0 kết quả.
> 2. Trên Git Bash, lệnh nạp embedding cần thêm `MSYS2_ARG_CONV_EXCL=/tmp`. Thiếu nó, lệnh báo `No such file or directory`.
> 3. Kho công thức không có sẵn dữ liệu dị ứng. Phải gắn cho mọi tên có đậu phộng, không chỉ "Đậu phộng" (bước 5).

## 1. Lấy đúng bản và cấu hình

```bash
git fetch origin
git switch --detach 84f1c173daece94b07fe89c92b7185463cec93a6
cp src/backend/.env.example src/backend/.env
```

Điền trong `src/backend/.env`: `POSTGRES_PASSWORD`, `WIKICOOK_JWT_SECRET`, `WIKICOOK_EMAIL_HASH_KEY`, `WIKICOOK_BOOTSTRAP_ADMIN_EMAIL`, `WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD`. Cách tạo khóa có trong [README](../../README.md). Chế độ AI phải giống máy chính, hỏi Dự.

Không lấy `main` mới nhất: `main` đã có thêm PR #209 về Cooking Mode, khác bản tổng duyệt.

## 2. Khởi động

```bash
docker compose up -d --build
docker compose ps
```

Chờ `db`, `app`, `web` đều `healthy`. Nếu báo trùng cổng 3000, 8080 hoặc 5432, máy đang chạy một stack khác.

## 3. Nhập công thức và embedding

Đặt hai file của nhóm vào `tools/angingon-scraper/data/`: `recipes.jsonl` (đã giải nén) và `embeddings.csv.gz`. Chỉ nhập vào database mới.

```bash
bash tools/angingon-scraper/import.sh
MSYS2_ARG_CONV_EXCL=/tmp bash tools/angingon-scraper/import-embeddings.sh
```

Kết quả đúng: 6.390 công thức, trong đó 170 bản nháp, và 5.815 embedding. Hai lệnh mất khoảng 35 giây. Trên macOS hoặc Linux bỏ phần `MSYS2_ARG_CONV_EXCL=/tmp`.

## 4. Dựng chỉ mục tìm kiếm

```bash
docker compose exec -T db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"' <<'SQL'
UPDATE recipes SET search_vector = f_recipe_search_vector(id) WHERE status = 'PUBLISHED' AND search_vector IS NULL;
SELECT count(*) AS con_thieu FROM recipes WHERE status = 'PUBLISHED' AND search_vector IS NULL;
SQL
```

Kết quả đúng: `UPDATE 6220`, rồi `con_thieu` bằng 0. Mất khoảng 2 giây.

## 5. Gắn dị ứng Đậu phộng

Nếu chỉ gắn "Đậu phộng" trong `/admin/taxonomy`, các món dùng "Đậu phộng rang" vẫn hiện cho người dị ứng. Lệnh sau gắn cả 41 tên liên quan:

```bash
docker compose exec -T db sh -c 'psql -U "$POSTGRES_USER" -d "$POSTGRES_DB"' <<'SQL'
INSERT INTO ingredient_allergens (ingredient_id, allergen_id)
SELECT i.id, a.id FROM ingredients i JOIN allergens a ON a.code = 'PEANUT'
 WHERE lower(i.name) LIKE '%đậu phộng%' OR lower(i.name) ~ '^lạc( |$)'
ON CONFLICT DO NOTHING;
SQL
```

Món dùng được cho phần cảnh báo dị ứng: `/recipes/273` (nước chấm gỏi cuốn chay từ đậu phộng). Mã món có thể khác trên máy khác, nên mở thử trước.

## 6. Tài khoản

Đăng ký tại `/register`, mở liên kết xác minh trong Mailpit (`http://localhost:8025`).

| Tài khoản | Cần chuẩn bị |
| --- | --- |
| `mod@review.local` | Admin nâng lên Moderator ở `/admin/users` |
| `author@review.local` | Một ảnh bìa dưới 5 MB trên màn hình nền |
| `planner@review.local` | Hồ sơ ăn uống: ăn chay, dị ứng Đậu phộng, không ăn ngò |
| `cook@review.local` | Một ảnh món ăn trên màn hình nền |

Còn phải làm bằng tay theo [kịch bản demo](../management/reports/sprint-05/scrum-111-demo-script.md) §2 và §4: công thức dự phòng có hẹn giờ và một đánh giá, thực đơn tuần đã lưu, và mỗi tài khoản đăng nhập trong một hồ sơ trình duyệt riêng.

## 7. Lưu bản sạch và khôi phục giữa hai lượt tổng duyệt

Làm bước lưu một lần, sau khi mọi thứ đã sẵn sàng:

```bash
docker compose stop app
docker compose exec -T db sh -c 'psql -U "$POSTGRES_USER" -d postgres -c "CREATE DATABASE wikicook_ready TEMPLATE wikicook"'
docker compose start app
```

Khôi phục trước mỗi lượt. **Lệnh này xóa mọi thay đổi kể từ lúc lưu:**

```bash
docker compose stop app
docker compose exec -T db sh -c 'psql -U "$POSTGRES_USER" -d postgres -c "DROP DATABASE wikicook" -c "CREATE DATABASE wikicook TEMPLATE wikicook_ready"'
docker compose start app
```

Mỗi thao tác mất khoảng 25–40 giây, tính cả lúc `app` healthy trở lại. Ảnh đã tải lên không bị xóa, nhưng cũng không ảnh hưởng dữ liệu.

## 8. Kiểm tra nhanh trước giờ demo

- [ ] `git rev-parse HEAD` đúng SHA đã công bố trên SCRUM-101.
- [ ] Tìm "pho bo" ra khoảng 1.800 công thức, món đầu là phở.
- [ ] `planner` tìm "đậu phộng" thấy dòng "Đã ẩn … món theo hồ sơ ăn uống".
- [ ] Mở được món dị ứng và thấy cảnh báo đậu phộng.
- [ ] Mailpit mở được, `mod` vào được `/admin/moderation`.
- [ ] Có mạng Internet: ảnh món trong kho công thức tải từ `cdn.angingon.com`.

**Khi nào chuyển sang máy dự phòng:** máy chính không mở được trang sau một lần tải lại. Người trình bày nói tiếp, người cầm chuột đổi máy và bắt đầu lại từ đầu phần đang trình bày, vì dữ liệu hai máy không đồng bộ.

## 9. Giới hạn đã biết

- Kho công thức chưa phân loại nguyên liệu, nên lọc "Món chay" chỉ còn 4 món. Bản nháp AI cho hồ sơ ăn chay có thể không đủ món. Chuẩn bị sẵn cách chọn món bằng tay ở kịch bản §3.3.
- Không nhấn F5 ở trang chủ khi đang dùng `planner` nếu máy chạy bản trước `1479de9a` ([lỗi B5](scrum-105-rc-retest-2026-12-23.md#b5-tải-lại-trang-chủ-làm-hiện-món-gây-dị-ứng), đã sửa ở PR #214). Nếu máy chạy `84f1c173`, cũng không nhấn F5 ở trang kết quả tìm kiếm (lỗi B1, đã sửa từ `d6d6230f`).
- SHA trong hướng dẫn này là RC cũ. Đổi sang SHA mới khi nhóm công bố.
- Lượt thử dùng AI `mock` và chỉ kiểm phần tìm kiếm, tài khoản, dị ứng, lưu và khôi phục. Chưa chạy trọn kịch bản D1–D10 trên máy dự phòng.
