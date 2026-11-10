# 031 AI Weekly Meal Planner – kiểm chứng quickstart (T101, phần US6 và backend US7)

Ngày kiểm tra: 2026-11-10 · Nhánh `feature/031-ai-planner-us1-frontend` · Kịch bản A6 – A9, A17 của
[quickstart.md](../../specs/031-ai-weekly-meal-planner/quickstart.md) mục 4

Đã chạy các kịch bản của US6 và phần backend của US7 (A18, A18a, A18d; mục cuối). Những kịch bản còn lại (A1 – A5,
A10 – A16, A18b, A18c, A19 – A24) sẽ ghi vào file này khi chạy T101 đầy đủ.

## Cách chạy

- Backend build từ nhánh (`wikicook-app-0.1.0-SNAPSHOT.jar`, OpenJDK 25), cổng 8090, `WIKICOOK_DEV_STUBS_ENABLED=true`,
  gọi API bằng `curl` với header `X-Dev-User-Id` (mỗi kịch bản một user 990001 – 990004).
- DB dev `wikicook-db-1` (`pgvector/pgvector:pg16`, Postgres 16.15): 5815 công thức `PUBLISHED` nạp bằng
  `tools/angingon-scraper/import.sh`, đủ 5815 dòng `recipe_embeddings`.
- Mỗi lượt tạo đều nhắm tuần 16/11 – 22/11/2026 (tuần trống, 21 ô), cả 7 ngày × 3 bữa, 2 khẩu phần, không
  ràng buộc thêm.
- Chạy xong thì xóa các dòng `ai_requests` của user 990001 – 990004.

## Kết quả

| # | Cấu hình | Kết quả đo được | Kết luận |
|---|---|---|---|
| A6 | `WIKICOOK_AI_MODE=mock`. `MockLlmClient` của app luôn trả `{}`, tức là JSON không dùng được | 200 trong 0,86 s; `mode = AUTO`, `notice = AUTO_NO_AI`; 21 món, tất cả `source = AUTO`, 0 trùng; log `llmCalls=2` (lần đầu và một lần retry); `ai_requests`: `AUTO_DRAFT`, `counted = false`, `called_llm = true`, `reason = RETRY_FAILED`; `remaining` vẫn 5 | Đạt |
| A7 | `WIKICOOK_AI_MODE=offline` | 200 trong 0,67 s (≤ 2 s, SC-002a); `AUTO` / `AUTO_NO_AI`; 21 món, 0 trùng; đối chiếu SQL thì 21/21 món `PUBLISHED`, không phải món ăn vặt và đúng cột bữa (`for_breakfast` / `for_lunch` / `for_dinner`); `ai_requests`: `AUTO_DRAFT`, `counted = false`, `called_llm = false`, `reason = OFFLINE`; `remaining` vẫn 5 | Đạt, sau khi sửa lỗi 1 |
| A8 | Mock ngủ 70 s | App không có mock ngủ được (`MockLlmClient` trả lời ngay). Kịch bản được phủ bằng test tự động: `GenerationServiceFallbackTest` (quá ngân sách 60 s → `TIMEOUT` + bản nháp AUTO, không tính lượt) | Đạt qua test tự động, chưa chạy tay |
| A9 | Bấm hủy khi đang tạo | Lượt chạy xong ngay nên không bấm hủy kịp. Phủ bằng `CancelGenerationIT` (`FakeLlmClient` ngủ 30 s → `DELETE` → `POST` trả `409 GENERATION_CANCELLED` trong < 10 s, `outcome = CANCELLED`, `counted = false`, `remaining` vẫn 5) và `GenerationProgress.cancel.test.tsx` (bấm "Hủy" → `DELETE` với đúng `requestId`, quay lại form). Chạy tay trên app: `DELETE` cho lượt AUTO đã xong, cho id không tồn tại và khi không gửi header đều trả 204 | Đạt qua test tự động; phần chạy tay chỉ kiểm tra 204 |
| A17 | `WIKICOOK_AI_MODE=mock`, `WIKICOOK_AI_DAILY_CAP_TOTAL=0` | 200 trong 0,65 s; `AUTO` / `AI_DAILY_CAP` ("AI đã hết lượt hôm nay" ở `DraftBar`); 21 món, 0 trùng; log `llmCalls=0`; `ai_requests`: `QUOTA_CAP`, `counted = false`, `called_llm = false`; `remaining` vẫn 5 | Đạt |

## Lỗi tìm được và đã sửa

1. **Chế độ offline ghi `called_llm = true`.** Lần chạy A7 đầu tiên ghi `AUTO_DRAFT`, `called_llm = true`,
   `reason = LLM_UNAVAILABLE`, vì `GenerationService` vẫn "gọi" `OfflineLlmClient` rồi mới chuyển sang bản nháp dự
   phòng. Hạn mức ngày đếm theo `called_llm`, nên chạy offline khoảng 70 lượt sẽ làm hết hạn mức, và bản demo khi tắt
   mạng sẽ báo sai "AI đã hết lượt hôm nay". Sửa: ở chế độ `offline`, `GenerationService` không gọi LLM mà chuyển
   thẳng sang bản nháp dự phòng với `reason = OFFLINE`. `OfflineModeIT` đã thêm assertion `called_llm = false`: test
   đỏ trước khi sửa, xanh sau khi sửa.

## Tồn đọng

- DB dev chưa có dữ liệu dị ứng (`allergens` và `ingredient_allergens` đều 0 dòng), nên chưa kiểm tay được hard rule
  dị ứng trên dữ liệu thật. Phần này đã được phủ bằng `OfflineModeIT` và `DraftSafetyIT` trên bộ seed có dị ứng đậu
  phộng.
- A8, A9 qua giao diện cần một LLM chậm (chế độ `live` hoặc một mock có độ trễ). Sẽ chạy lại khi làm T097 (đánh giá
  với `WIKICOOK_AI_MODE=live`).

## US7 backend: gợi ý và món thay thế (2026-11-10)

Cách chạy giống phần trên: jar build từ commit `72c6ccd` cộng bản sửa vòng chọn của `SlotReranker` (lỗi 2 dưới đây),
`WIKICOOK_AI_MODE=offline`, cổng 8090, gọi API bằng `curl`, user 990005 – 990007, tuần 16/11 – 22/11/2026. V305 được
áp vào DB dev với `SPRING_FLYWAY_OUT_OF_ORDER=true`, vì DB đã ở V403 (giống V304). Trên DB mới thì thứ tự 305 trước
401 vẫn đúng, nên không cần cờ này. Chạy xong đã xóa các dòng `ai_requests`, `meal_plans` và `users` của 990005 – 990007.

Chỉ kiểm qua API. Phần giao diện (A18b, A18c, A19) chờ frontend T086/T089.

| # | Cấu hình | Kết quả đo được | Kết luận |
|---|---|---|---|
| A18 | Thứ Hai sáng có "Phở bò" (#4384, xếp qua API 030), mở gợi ý thứ Ba sáng, hồ sơ trống | 200 trong 0,82 s cho lần đầu (khởi động JIT), 0,10 – 0,12 s cho 10 lần sau; 5 món sáng, không có "Phở bò"; lý do dạng "Món sáng · Việt Nam · 70 phút · dùng chung Thịt bò với Thứ Hai"; `remaining` vẫn 5, không có dòng `ai_requests` nào | Đạt. Chưa kiểm phần dị ứng tôm vì DB dev chưa có dữ liệu dị ứng (mục Tồn đọng) |
| A18a | Như A18 | 2 món cháo, 2 món bánh, 1 món nước. "Bánh canh cá" cùng danh mục món nước với "Phở bò" của ngày liền kề nên xếp cuối; mở thứ Năm thì không còn bị coi là gần giống. Món dùng chung nguyên liệu có `sharedIngredientName`/`sharedWithDay = MONDAY`. `replacing = 4384` ở thứ Hai sáng: không còn món nước nào trong 5 món, và không còn lý do "dùng chung" với chính "Phở bò" | Đạt, sau khi sửa lỗi 2 |
| A18d | Tạo bản nháp offline cho 21 ô, `maxCookTimeMinutes = 20`, ưu tiên món Việt (user 990006) | 200 trong 0,56 s; 21 ô đều có 5 món thay thế, tất cả ≤ 20 phút, không trùng món trong bản nháp, khác loại nhau (sáng thứ Hai: cháo, mì soba, bánh tart, chuối nếp nướng). Gợi ý thứ Ba trưa với `requestId` và `exclude` = 21 món: 5 món, tất cả ≤ 20 phút, không có món nào của bản nháp. User 990007 dùng cùng `requestId` thì nhận gợi ý theo hồ sơ của mình (có món 95 phút). `exclude` 22 id → 400 `VALIDATION_ERROR`. Dòng `ai_requests` có `request_id` | Đạt. Phần "món gần khẩu vị lên đầu" chờ dữ liệu của A (080) và E (070), T085a |

### Lỗi tìm được và đã sửa (US7)

2. **Gợi ý thứ Ba sáng có 3 món cháo trong 5 món.** DB dev chỉ có 3 danh mục món sáng (bánh, nước, cháo), nên lượt 1
   của `SlotReranker` lấy được 3 món. Lượt 2 lấp chỗ trống theo thứ hạng, mà mọi món đều có điểm đánh giá 0, nên các món
   cháo có chung thịt bò với thứ Hai thắng nhờ điểm `reuse`. Sửa: lượt 2 trở đi chia vòng theo danh mục, mỗi vòng lấy
   thêm tối đa một món cho mỗi danh mục. Thêm test `laterRoundsSpreadOverTheCategoriesInsteadOfFillingWithTheBestOne`
   vào `SlotRerankerTest`: test đỏ trước khi sửa (ra `[1, 2, 3, 4, 6]`), xanh sau khi sửa.
3. **Món thay thế của bữa sáng đều là cháo** (tìm ra trước phần này, đã sửa ở commit `0a1e569`). Món thay thế lấy từ
   candidate của lượt tạo, nhưng candidate ít và phần lớn đã nằm trong bản nháp. Nay món thay thế lấy từ tập món hợp lệ
   của bữa, và `pool` xen kẽ các danh mục khi chưa có vector khẩu vị.

### Ghi nhận về dữ liệu (không phải lỗi của 031)

- Một số món được đánh dấu là món sáng nhưng không giống món sáng, ví dụ "Bánh sinh nhật kem tươi trái cây",
  "Cà ri nai". Cờ `for_breakfast` lấy từ dữ liệu scrape. Cần B rà lại cờ bữa nếu muốn gợi ý sáng tự nhiên hơn.
- Mọi công thức đều có `rating_avg = 0`, nên khi chưa có vector khẩu vị, thứ tự trong cùng danh mục chủ yếu do `reuse`
  và `recipe_id` quyết định.
- Gợi ý chỉ coi món đã lên lịch (của 030) là "món trong tuần" khi xếp hạng. Món của bản nháp chưa lưu chỉ bị loại qua
  `exclude`, vì `exclude` không mang ngày, nên lý do "dùng chung … với Thứ …" không nhắc tới món của bản nháp.
