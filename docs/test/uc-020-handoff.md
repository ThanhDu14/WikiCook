# UC-020-01 — Bàn giao bằng chứng SCRUM-105 và danh sách ID cần chạy lại
*Soạn bởi: Claude Code theo yêu cầu của Mai Văn Hiển (MaiHien3507) | Ngày: 19/12/2026, cập nhật theo `main @ bfda59a` | Chưa ai review*

Tài liệu này chỉ tổng hợp lại bằng chứng đã có. Không có ca nào được chạy lại trong lần soạn này, nên không có kết quả mới.

## 1. Nguồn bằng chứng và giới hạn

- Nguồn duy nhất: [scrum-105-execution.md](scrum-105-execution.md) §5.1, chạy ngày 09/12/2026 trên `main @ 4fc9622`, Compose project `wikicook-s105`, fixture [scrum-105-search-catalog.sql](fixtures/scrum-105-search-catalog.sql), AI `mock`.
- Người thực hiện: Mai Văn Hiển, bằng script HTTP và Chromium headless. Duy (reviewer của 020) **chưa review**. Tài liệu ghi rõ "Results are by the author only".
- **Không có thư mục bằng chứng riêng cho SCRUM-105.** `docs/test/evidence/` không có thư mục `scrum-105-*`. Ghi chú cuối §5.1 viết "Scripts are not committed; screenshots were kept locally". Cột "bằng chứng" bên dưới vì vậy chỉ trỏ tới dòng kết quả trong tài liệu và tên lần chạy (`kw`, `page`, `filter`, `profile`, `moderate`, `probe`, `ui`, `ui020d`...), không trỏ tới file trong repo.
- `docs/test/scrum-108-smoke-030-090.md` và `docs/test/evidence/scrum-108-smoke-2026-12-16/` thuộc 030/090. Không có kiểm tra UC-020 nào trong đó (chỉ nhắc "recipe is searchable" ở SMK-090-02, không tính là bằng chứng cho ID nào).
- Chưa có Jira Bug nào cho UC-020: không có ca Fail.

## 2. Bảng 12 ID của UC-020-01

Bản chạy: `4fc9622` (09/12/2026). Công cụ: script HTTP (API) và Chromium headless (UI), do Mai Văn Hiển thực hiện. Mọi dòng dùng chung cột này nên không lặp lại. Mục "Bằng chứng" là tên lần chạy trong [§5.1](scrum-105-execution.md).

| ID | Kết quả thực tế (theo bằng chứng cũ) | P/F/B | Bằng chứng | Bug |
| --- | --- | --- | --- | --- |
| TC-UC-020-01-01 | `q=pho bo` chỉ trả "Phở bò S105" (id 36), `sort=RELEVANCE`, `totalItems=1`. | Pass | API `kw` | — |
| TC-UC-020-01-02 | `PHỞ BÒ`, `phở bò`, `pho bo` cùng trả id 36. | Pass | API `kw` | — |
| TC-UC-020-01-03 | `q=sả` và `q=sa` trả "Gà rang gừng S105" (id 39), từ khóa nằm ở nguyên liệu. | Pass | API `kw` | — |
| TC-UC-020-01-04 | `q=canh chua ca`: 3 kết quả, "Canh chua cá" đứng đầu. "Đậu hũ sốt cà chua" xếp trên "Canh chua tôm" vì `cà` bị gập thành `ca` (ghi chú N5). | Pass | API `kw` | — |
| TC-UC-020-01-05 | `q=zzzxqj`: 200, `totalItems=0`. **Không đọc** thông báo trạng thái rỗng trên UI. | Pass (một phần: chỉ API) | API `kw` | — |
| TC-UC-020-01-06 | `q` rỗng hoặc vắng: 200, duyệt tất cả (33), `sort=NEWEST`. `q` 300 ký tự: cắt còn 100, `keywordTruncated=true`. **Không kiểm tra** thông báo cắt trên UI. | Pass (một phần: chỉ API) | API `kw` | — |
| TC-UC-020-01-07 | `%*<script>` và `'; DROP TABLE recipes;--`: 200, không lỗi SQL, bảng còn nguyên. Trên trình duyệt `<img src=x onerror=alert(1)>%*` không tạo `img`, không có dialog. | Pass | API `kw`; browser `ui020d` | — |
| TC-UC-020-01-08 | 25 kết quả chia 2 trang (20 + 5). `page=999` bị kẹp về 2/2. `NEWEST` đúng thứ tự. `QUICKEST`/`TOP_RATED` trả 200; sort lạ rơi về `RELEVANCE`. Enter trên "Trang sau" sang `page=2`. **Thứ tự `TOP_RATED` chưa kiểm** (mọi rating = 0). | Pass (một phần) | API `page`; browser `tabs` | — |
| TC-UC-020-01-09 | `cuisine=viet-nam&difficulty=EASY&time=LE30`: 31 mục, đều khớp. Bỏ chip đầu giữ `q` và chip còn lại; "Xóa tất cả" giữ `q=canh chua`. Quick filter "Dưới 30 phút" sang `/search?time=LE30`. | Pass | API `filter`; browser `ui` | — |
| TC-UC-020-01-10 | Thẻ kết quả mở `/recipes/36`, Back về `/search?q=pho%20bo` giữ từ khóa. Nhưng lúc đó `/recipes/:id` là trang đánh giá, không có nguyên liệu và bước nấu (060 chưa tích hợp), nên chưa đạt kết quả mong đợi. Không ghi Bug (N1). | **Blocked** | browser `probe` (`detail.png`, giữ cục bộ) | — |
| TC-UC-020-01-11 | Công thức 45 (PENDING): `q=xeo` trả 0. Admin `POST /admin/moderation/recipes/45/approve` (`expectedVersion=0`) trả 200 `PUBLISHED`. Sau đó `q=xeo` và `q=BÁNH XÈO` trả id 45, `search_vector` đã có, không cần reindex. | Pass | API `moderate` | — |
| TC-UC-020-01-12 | Member dị ứng PEANUT (hồ sơ thật, JWT): `q=dau phong` ẩn "Gỏi đậu phộng" (`hiddenCount=1`, `applied=true`). `showHidden=true` trả lại kèm `conflicts=[{ALLERGEN, Đậu phộng}]`. Khách thấy cả hai, `profileAvailable=false`. **Chưa quan sát** thông báo "Đã ẩn N món" trên UI (N4). | Pass (một phần: chỉ API) | API `profile` | — |

Tổng: 7 Pass đầy đủ (01, 02, 03, 04, 07, 09, 11), 4 Pass một phần (05, 06, 08, 12), 1 Blocked (10), 0 Fail, 0 "chưa có bằng chứng". Cả 12 ID đều có dòng kết quả. Bốn ca Pass một phần chỉ có kết quả ở phần API; phần UI của 05, 06, 12 và thứ tự `TOP_RATED` của 08 chưa được kiểm, nên không tính là Pass đầy đủ.

Các ca phụ, không nằm trong 12 ID: `V1`, `V2`, `V3` (bộ lọc chay) và `A1`–`A4` (trợ năng, offline) đều Pass cùng bản chạy `4fc9622`. `A3` chỉ kiểm tra DOM và accessibility name, không dùng screen reader. `A4` hiện lỗi sau khoảng 39 giây (N2, chờ Duy quyết định).

## 3. So sánh SHA với `main` hiện tại

- Bằng chứng: `4fc9622`. `origin/main` hiện tại: `bfda59a` (19/12/2026, sau khi #182 merge), cách bằng chứng **323 commit**. Lần soạn trước so với `0211428` (259 commit); từ đó `main` thêm 64 commit.
- Lệnh đã dùng: `git rev-list --count 4fc9622..origin/main`, `git log` và `git diff --stat 4fc9622 origin/main -- <đường dẫn>`; đường dẫn gồm `search/` (backend, test, frontend), `db/migration`, `common/diet`.

### 3.1. Các PR mở lúc soạn lần trước: nay đều đã vào `main`

#196, #197, #198, #199, #201, #202 và #203 đều đã merge ngày 19/12/2026 (kiểm bằng `gh pr list --state merged` và `gh pr view <số> --json files`). Không còn PR nào mở, trừ chính PR #204 chứa tài liệu này.

| PR | Có đụng luồng tìm kiếm? | Cơ sở |
| --- | --- | --- |
| #196 (SCRUM-140/141), merge 13:52 | **Có, gián tiếp** | Đổi `common/diet/DietRuleSql.java` và thêm migration `V507__diet_ingredient_kinds.sql` (view `diet_ingredients`) cùng `V508`. `RecipeSearchQueryRepository` (dòng 163, 167) gọi `DietRuleSql.notViolating` cho `diet=` và cho hồ sơ dị ứng. Chay, thuần chay và pescatarian đổi: cấm thêm `OTHER`, đòi công thức có ít nhất một nguyên liệu, đọc `kind` từ `diet_ingredients` thay vì `ingredients`. |
| #197 (SCRUM-94/103) | Không | Chỉ tài liệu pre-RC và `recipe-editor-main.spec.ts`. |
| #198 (SCRUM-108) | Không | Bằng chứng smoke 080/100 và AI log. |
| #199 (SCRUM-115) | Không | Tài liệu quản lý, báo cáo sprint, checklist RC. |
| #201 (SCRUM-117) | Không | Chỉ `tools/pdf/*`. |
| #202 (SCRUM-94/103) | Không | Bằng chứng RC, e2e trình soạn thảo, `tools/testing/*`. |
| #203 (SCRUM-103) | Không | Chỉ `src/frontend/nginx.conf`. |

**Từ `0211428` đến `bfda59a`, chỉ `DietRuleSql.java`, `V507` và `V508` thay đổi trong các thư mục `search/`, `common/` và `wikicook-db`.** Không có thay đổi nào ở `src/frontend/src/features/search` trong khoảng này.

**ID cần chạy lại vì #196 (nay là bắt buộc, không còn "nếu"): `TC-UC-020-01-V1`, `V2`** (hai ca nằm ngoài 12 ID, nhưng là phần lọc chay duy nhất bị đổi). Nên chạy thêm `TC-UC-020-01-12` vì cùng hàm `notViolating` xử lý dị ứng; phần dị ứng không đổi trong diff, nên rủi ro thấp. Trong 12 ID chính không có ID nào bắt buộc chạy lại chỉ vì #196. Đã đọc fixture `scrum-105-search-catalog.sql`: các nguyên liệu đều có `kind` rõ (MEAT, SEAFOOD, EGG, PLANT), không có `OTHER`. View `diet_ingredients` của V507 giữ nguyên `kind` khác `OTHER`, nên với fixture này #196 **dự kiến không làm đổi** kết quả lọc chay (29/33 và 28/33). Chưa kiểm: mỗi công thức trong fixture có ít nhất một nguyên liệu (dòng 77 và 87 cho thấy có, nhưng chưa chạy thật). Vì vậy V1, V2 vẫn cần chạy lại trên RC để xác nhận.

### 3.2. Thay đổi đã nằm trong `main` kể từ `4fc9622` (quan trọng hơn các PR ngày 19/12)

| Commit | Ngày | Thay đổi |
| --- | --- | --- |
| `47b07d9` | 16/12 | Làm lại giao diện tìm kiếm: `FilterPanel`, `Pagination`, `HomePage`, `RecipeRow`, `CategoryTile`. |
| `ad1f4c4` | 16/12 | `PAGE_SIZE` thành 21 mỗi trang (trước là 20). |
| `a5dcd1d`, `9a26614` | 13/12 | Bộ lọc calo, `kcal` trên thẻ kết quả (`SearchCriteria`, `RecipeSearchQueryRepository`). |
| `03a7fd8` | 17/12 | Giữ bộ lọc khi tìm kiếm (`FilterPanel`, `SearchResultsPage`). |
| `2dc8d57`, `316b404` | 13–16/12 | Trang chi tiết công thức (nguyên liệu, bước, dinh dưỡng). |
| `af9de3c` | 16/12 | Thay đổi phía admin/moderation (cạnh luồng của case 11). |

Logic từ khóa (`Keyword`, `V204`, `RecipeSearchIndexFacade`) **không đổi** từ `4fc9622` đến `bfda59a`: `git diff --stat 4fc9622 origin/main` cho các file này trả về rỗng. Hằng `PAGE_SIZE = 21` đã xác nhận trong `SearchCriteria.java` trên `origin/main`.

## 4. ID cần chạy lại (tổng hợp)

| ID | Cần chạy lại? | Lý do |
| --- | --- | --- |
| 01, 02, 03, 04, 05, 06, 07 (phần API) | Chạy nhanh, hồi quy | Logic từ khóa không đổi, nhưng DTO có thêm `kcal`, và build đã khác 323 commit. |
| 05, 06, 07 (phần UI) | **Có** | Giao diện tìm kiếm bị làm lại (`47b07d9`). Hai thông báo trước đây chưa kiểm (trạng thái rỗng, cắt 100 ký tự) cũng nên xem luôn. |
| 08 | **Có** | Trang 21 mục thay vì 20: 25 kết quả sẽ thành 21 + 4. Kết quả cũ (20 + 5) không còn đúng. Phân trang cũng được viết lại. |
| 09 | **Có** | `FilterPanel` và chip bị làm lại, có thêm bộ lọc calo và `03a7fd8` đổi cách giữ bộ lọc. |
| 10 | **Có, ưu tiên** | Đang Blocked vì thiếu trang chi tiết. Trang này đã vào `main` (`2dc8d57`, `316b404`), nên có thể chạy được lần đầu. |
| 11 | Có | Luồng duyệt có đổi (`af9de3c`). Cần xác nhận công thức duyệt xong vẫn tìm được ngay. |
| 12 | Có | Giao diện thông báo "Đã ẩn N món" chưa từng quan sát. #196 đã vào `main`, nên chạy cùng đợt với V1, V2. |
| V1, V2 | **Có, bắt buộc** | #196 đã vào `main`: `DietRuleSql` và `V507` thay đổi cách lọc chay. |
| V3 | Chạy nhanh | Cùng lý do với 12. |
| A1–A4 | Có | Giao diện bị làm lại, ảnh hưởng thứ tự Tab, bottom sheet, vùng thông báo. |

Không ID nào được coi là còn hiệu lực cho RC cho đến khi chạy lại trên SHA mới. Bằng chứng cũ chỉ chứng minh `4fc9622`.

## 5. Comment cho Chung

> **UC-020-01 (SCRUM-105): bằng chứng cũ và phần cần chạy lại**
> - **Task:** SCRUM-105, UC-020-01 tìm kiếm theo từ khóa (12 ID + V1–V3 + A1–A4).
> - **PR/SHA:** PR #161 (merge `abe0da8`); bằng chứng chạy trên `main @ 4fc9622` ngày 09/12/2026. `origin/main` hiện tại là `bfda59a` (cách 323 commit). #196, #197, #198, #199, #201, #202, #203 đã merge ngày 19/12.
> - **Kết quả:** 7 Pass đầy đủ, 4 Pass một phần (05, 06, 08, 12: chỉ có phần API), 1 Blocked (`-10`, lúc đó chưa có trang chi tiết), 0 Fail, không Bug. Trong các PR ngày 19/12 chỉ #196 đụng luồng tìm kiếm (`DietRuleSql`, `V507`): cần chạy lại V1, V2 và nên chạy 12. Các PR còn lại không đụng. Ngoài ra `main` đã thay đổi lớn từ 16/12 (UI tìm kiếm làm lại, 21 mục/trang, bộ lọc calo, trang chi tiết), nên cần chạy lại 08, 09, 10, 11, A1–A4 và phần UI của 05–07, 12. Chưa ca nào được chạy lại, nên chưa ID nào được tính là còn hiệu lực cho RC.
> - **Bằng chứng:** [docs/test/scrum-105-execution.md](scrum-105-execution.md) §5.1 và [docs/test/uc-020-handoff.md](uc-020-handoff.md). Chưa có file bằng chứng trong repo: script không được commit, ảnh chụp giữ cục bộ trên máy Hiển.
> - **Còn chờ ai:** Dự công bố tag/SHA RC; Duy review UC-020 (chưa review) và quyết định N2 (lỗi hiện sau khoảng 39 giây); Hiển (MaiHien3507) chạy lại các ID trên SHA RC sau khi Dự công bố tag/SHA, kèm bằng chứng commit vào `docs/test/evidence/`, rồi báo kết quả cho Chung.
