# 031 AI Weekly Meal Planner – kiểm chứng quickstart (T101, phần US6)

Ngày kiểm tra: 2026-11-10 · Nhánh `feature/031-ai-planner-us1-frontend` · Kịch bản A6 – A9, A17 của
[quickstart.md](../../specs/031-ai-weekly-meal-planner/quickstart.md) mục 4

Lần này chỉ chạy các kịch bản của US6. Những kịch bản còn lại (A1 – A5, A10 – A16, A18 – A24) sẽ ghi vào file này khi
chạy T101 đầy đủ.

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
