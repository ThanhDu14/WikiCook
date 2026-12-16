# 090 Nutrition & Allergen: kết quả chạy quickstart N1–N29 (T078)

- Ngày chạy: 2026-12-16, 14:30–14:50 (giờ VN)
- Môi trường: Compose `wikicook` trên máy dev (`localhost:3000` / `:8080`), image dựng ngày 2026-12-13,
  `WIKICOOK_AI_MODE=live`, `WIKICOOK_AI_LLM_MODEL=gemini-3.5-flash-lite` (Gemini thật, không mock).
- Người chạy: Thành Dự (có AI hỗ trợ thao tác trình duyệt và API).
- Trình duyệt: Chrome, đăng nhập bằng tài khoản test; API gọi trực tiếp `localhost:8080/api/v1`.
- Test tự động cùng ngày: backend 13 lớp nutrition/diet xanh, frontend 8 file / 77 test xanh.

## Dữ liệu test

| Mã | Tài khoản / dữ liệu | Ghi chú |
|----|---------------------|---------|
| Admin | `n090.admin@wikicook.test` | đăng ký qua API, nâng ADMINISTRATOR bằng SQL (DB đã có admin `system@` nên bootstrap bỏ qua) |
| Mod | `n090.mod@wikicook.test` | Admin nâng MODERATOR qua `PATCH /admin/users/{id}/role` |
| Author | `n090.author@wikicook.test` | MEMBER, viết 7 công thức |
| Allergy | `n090.allergy@wikicook.test` | hồ sơ dị ứng `PEANUT` |
| A 5977 | N090 Phở bò Hà Nội | bánh phở 400 g, thịt bò 300 g, hành tây, gừng, nước; 4 phần (sau N13: 2 phần) |
| B 5978 | N090 Cơm gà luộc | gà 500 g, gạo 300 g, Muối "vừa đủ", Ngò (tùy chọn); 2 phần |
| C 5979 | N090 Gà sốt đậu phộng sữa | gà 400 g, đậu phộng 100 g, sữa tươi 200 ml; 2 phần |
| D 5980 | N090 Nước chấm muối tiêu | chỉ nguyên liệu "vừa đủ" |
| E 5981 | thiếu khẩu phần | **không submit được**: wizard 060 bắt buộc `servings` (422 REQUIRED) |
| F 5982 / G 5983 | N090 Gà xào gừng (offline / online) | dùng cho N16 |

Danh mục: gắn `PEANUT` cho "Đậu phộng" (kind PLANT) và `MILK` cho "Sữa tươi" (kind DAIRY) qua API admin taxonomy.
Trước đó **toàn bộ danh mục không có liên kết allergen nào và mọi nguyên liệu kind = OTHER** (dữ liệu scraper).

## Kết quả

| # | Kết quả | Bằng chứng |
|---|---------|-----------|
| N1 | ✅ Đạt | Mod bấm "Duyệt và đăng" A trên UI; publish trả ngay; Gemini xong sau ~3 s → `AVAILABLE`. Trạng thái "Đang tính…" không kịp quan sát trên UI vì AI trả nhanh; `CALCULATING` thấy rõ ở N13. |
| N2 | ✅ Đạt | Trang A: 233 kcal · 19 g đạm · 35 g tinh bột · 2 g béo, "Mỗi phần · 4 phần", badge AI, disclaimer, nhãn AI tách khỏi vùng dị ứng. |
| N3 | ✅ Đạt | 10 lần `GET /nutrition` + chi tiết + tìm kiếm: `ai_requests` 33 → 33. Tìm kiếm trả `kcal: 233`. Planner kiểm ở N27. |
| N4 | ✅ Đạt | B: `low_confidence=true`, toTaste `[Muối]`, optional `[Ngò]`; UI: "Độ tin cậy thấp · Không tính các nguyên liệu 'vừa ăn': Muối", "Không tính: nguyên liệu tùy chọn (Ngò)". Xem phát hiện F3. |
| N5 | ✅ Đạt | D: `FAILED/NOTHING_TO_ESTIMATE`, `called_llm=false`; UI "Chưa có số liệu dinh dưỡng"; admin: "Không có nguyên liệu nào có định lượng". |
| N6 | ⛔ Không chạy được | Wizard 060 bắt buộc khẩu phần; DB không có công thức PUBLISHED nào `servings IS NULL`. Chỉ có unit test. |
| N7 | ⏭ Bỏ qua | Cần mock trả JSON hỏng/số âm…; không ép được với Gemini thật. Có trong `NutritionValidatorTest` (40 case), `LlmResponseFixturesTest`. |
| N8 | ✅ Đạt (live) | C: nhãn lưu `GLUTEN_FREE, LOW_SODIUM`, không có Dairy-Free/Nut-Free; vùng dị ứng "Đậu phộng, Sữa" tách khỏi nhãn AI. Không ép được AI trả nhãn mâu thuẫn; nhánh lọc có unit test. |
| N9 | ✅ Đạt | Allergy mở C: "Đậu phộng · Có trong hồ sơ dị ứng của bạn" (có chữ, không chỉ màu); "Sữa" hiển thị thường. |
| N10 | ✅ Đạt | A/B/D: "Không có chất gây dị ứng nào được ghi trong danh mục nguyên liệu". |
| N11 | ⚠️ Đạt một phần | Admin gắn GLUTEN cho "Bánh phở" → vùng dị ứng A đổi ngay, `ai_requests` không đổi. Moderator `PUT /admin/taxonomies/ingredients` → **403** (taxonomy chỉ Admin), khác câu chữ quickstart. **Lỗi F1**: A vẫn hiện nhãn AI "Không gluten" cạnh cảnh báo "Gluten". Đã gỡ GLUTEN sau khi thử. |
| N12 | ✅ Đạt (giả lập) | 060 chưa có luồng sửa công thức đã đăng (FR-027) → chèn `recipe_revisions` chỉ đổi mô tả bằng SQL, Mod duyệt qua API: số giữ 233, `computed_at` không đổi, không gọi AI. |
| N13 | ✅ Đạt (biến thể) | Revision áp dụng không đổi nguyên liệu (repo chỉ áp trường general) → đổi khẩu phần 4→2: `CALCULATING` (số cũ ẩn) → `AVAILABLE` 410 kcal/phần sau ~2 s, 1 lượt AI. |
| N14 | ⏭ Bỏ qua | Cần mock ngủ 30 s; unit test `NutritionQueueTest`/`EstimationServiceTest` (STALE). |
| N15 | ⛔ Không chạy được | Không có endpoint archive/khôi phục công thức trong app. |
| N16 | ✅ Đạt | `WIKICOOK_AI_MODE=offline`: duyệt F trong 102 ms → `FAILED/AI_ERROR`, tìm kiếm và planner vẫn 200. Live: duyệt G 108 ms (SC-005 đạt). Xem F5 (`called_llm=true` ở offline). |
| N17 | ⏭ Bỏ qua | Cần mock ngủ 70 s. |
| N18 | ⏭ Bỏ qua | Cần đổi `daily-cap.total=1` và chạy import scraper. |
| N19 | ✅ Đạt (có ghi chú) | Admin tính lại 6 món rồi `docker restart` app: 3 dòng `CALCULATING` → `FAILED/INTERRUPTED`, không gọi AI. Xem F4. |
| N20 | ✅ Đạt | `/admin/nutrition`: lọc "Thất bại" chỉ còn D + lý do; tìm "N090" ra 4 món; phân trang 20 (291 trang). |
| N21 | ⚠️ Đạt backend, lỗi UI | C: số cũ 493 giữ tới khi có 542; audit `NUTRITION_RECALC_REQUESTED` (actor admin). **Lỗi F2**: ngay sau khi bấm, cột "Lần thử gần nhất" hiện "Thất bại" và đứng yên tới khi tải lại trang. |
| N22 | ⏭ Bỏ qua | Cần mock JSON hỏng. |
| N23 | ✅ Đạt | Ẩn A kèm lý do → công khai `NO_DATA`, không nhãn AI, mất kcal khỏi tìm kiếm; audit `NUTRITION_HIDDEN {reason}`. |
| N24 | ✅ Đạt | Tính lại khi ẩn → DB `AVAILABLE 411, hidden=true`, công khai vẫn `NO_DATA`; Bỏ ẩn → hiện 411. |
| N25 | ✅ Đạt | Moderator `GET /admin/nutrition` và `POST …/hide` → 403. |
| N26 | ✅ Đạt | `calories=FROM_300_TO_500` → A(411); `FROM_500_TO_800` → C(542); `OVER_800` → B(910); `UNDER_300` → rỗng; D không xuất hiện khi lọc. |
| N27 | ✅ Đạt | Thứ Hai: A + C + D → "~953 kcal · 1 món chưa có số liệu" + disclaimer (API `kcalPerPerson=953, includedDishes=2, missingDishes=1`). |
| N28 | ⚠️ Một phần | Chrome không thu cửa sổ dưới ~590 px; ở 592 px không cuộn ngang, khối dinh dưỡng có `aria-live="polite"`. **Cần kiểm tay 360 px bằng DevTools device mode + NVDA/VoiceOver (T075).** |
| N29 | ⏭ Chưa chạy | Cần tắt mạng trình duyệt; để kiểm tay. |

Bảo mật (T074, phần RC): trang công thức, planner và `/admin/nutrition` chỉ gọi `localhost:3000`
(Performance API + network log); bundle trong container `web` không chứa `generativelanguage`, `AIza`
hay `WIKICOOK_AI_API_KEY`; log DEBUG `com.wikicook.ai`/`nutrition` không có email, tên tác giả hay key.

Tổng: 19 đạt (3 có ghi chú), 3 đạt một phần, 7 bỏ qua (cần mock/kiểm tay), 2 không chạy được do 060.

## Phát hiện

| # | Mức | Mô tả | Gợi ý |
|---|-----|-------|-------|
| F1 | Cao (vi phạm SC-004) | FR-011 chỉ áp dụng lúc ước tính. Khi danh mục thêm allergen sau đó, công thức vẫn hiện nhãn AI mâu thuẫn (A: "Không gluten" + cảnh báo "Gluten"). | Lọc nhãn theo `ingredient_allergens`/kind lúc đọc (`NutritionReadService`), hoặc đưa công thức bị ảnh hưởng vào hàng đợi khi taxonomy đổi. |
| F2 | Trung bình | `AiQuotaService.reserveForRecipe` chèn dòng `ai_requests` với `outcome=FAILED` tạm; admin list đọc dòng này nên lượt đang chạy hiện "Thất bại". Trang không tự làm mới khi `queued` hết. | Dùng outcome tạm riêng (hoặc ẩn khi `queued`), và poll lại khi còn hàng `queued=true`. |
| F3 | Thấp | B có muối "vừa ăn" (bị loại khỏi tính toán) nhưng AI vẫn gắn "Ít muối". C (không muối) cũng được "Ít muối". | Bỏ `LOW_SODIUM` khi có nguyên liệu mặn trong toTaste, hoặc chấp nhận và ghi rõ trong spec. |
| F4 | Thấp | Restart khi đang gọi Gemini: dòng `ai_requests` kẹt `FAILED`, `reason` rỗng, `called_llm=true` (vẫn tính quota). Lệnh tính lại đang xếp hàng (5978, 5979) mất không dấu vết (hàng đợi trong bộ nhớ). | `InterruptedEstimatesCleaner` cũng đóng các dòng `ai_requests` dở; ghi chú giới hạn hàng đợi trong spec. |
| F5 | Thấp | Ở `offline`, lượt AI_ERROR vẫn ghi `called_llm=true`. Hai lần `AI_ERROR` lúc 14:45–14:47 ở chế độ live (ngay sau khi tạo lại container) không có log nguyên nhân; gọi lại thì thành công. | Ghi log WARN lỗi gốc trong `EstimationService` (nhánh `catch RuntimeException`); `called_llm=false` khi mode offline. Image hiện tại dựng trước #181 nên chưa có log lý do. |
| F6 | Dữ liệu | Danh mục không có liên kết allergen nào và mọi nguyên liệu kind OTHER → trên dữ liệu thật mọi công thức báo "không có chất gây dị ứng", và luật FR-011 (Vegetarian/Vegan theo kind) không có tác dụng. 5.815 công thức đã đăng chưa có ước tính nào. | Seed allergen/kind cho nguyên liệu phổ biến trước demo; chạy tính lại hàng loạt (có giới hạn quota) cho món demo. |
| F7 | Ghi chú độ chính xác | C (gà 400 g + đậu phộng 100 g + sữa 200 ml, 2 phần) ước tính 493 rồi 542 kcal/phần; tính tay khoảng 680–760 → thấp hơn 20–35%. A ổn định (233×4 ≈ 410×2 ±12%). | Chạy T072 (20 món tham chiếu) trước khi chốt SC-006. |

## Dữ liệu còn lại trong DB dev

Tài khoản `n090.*@wikicook.test`, công thức 5977–5983 (A–D, F, G đã PUBLISHED; E là DRAFT), 3 món trong
planner tuần 14/12 của `n090.admin`, 2 revision đã APPROVED của A, liên kết allergen `PEANUT`→Đậu phộng và
`MILK`→Sữa tươi (kind đổi thành PLANT/DAIRY), ước tính FAILED/INTERRUPTED cho 1789, 2988, 5069.
