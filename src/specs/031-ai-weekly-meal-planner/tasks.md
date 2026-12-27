---

description: "Task list for 031 AI Weekly Meal Planner"
---

# Tasks: AI Weekly Meal Planner

**Input**: Design documents from `specs/031-ai-weekly-meal-planner/`

**Prerequisites**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md),
[data-model.md](data-model.md), [contracts/openapi.yaml](contracts/openapi.yaml),
[contracts/integration.md](contracts/integration.md), [quickstart.md](quickstart.md)

**Tests**: BẮT BUỘC (constitution Principle II, spec SC-009). Trong mỗi phase, task test đứng
trước task code và **phải chạy FAIL trước** khi viết code. Mỗi task test ghi mã acceptance scenario
(`US1-3`…) hoặc edge case mà nó phủ.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- **⛓ 030 / B / D / Nhóm**: task chạm điểm nối với spec 030, với B (060 – event công thức), D (040 –
  route import) hoặc quyết định chung của nhóm (provider/model). Làm trước bằng fake/mock
  (`wikicook.ai.mode=mock`) để không bị chặn.

## Path Conventions

Backend là Maven multi-module (`src/backend/pom.xml`, cập nhật 2026-10-28). Đường dẫn
`src/backend/src/...` ghi trong từng task đọc theo bảng sau:

| Ghi trong task | Đường dẫn thật |
|---|---|
| `src/backend/src/{main,test}/java/com/wikicook/ai/**` | `src/backend/wikicook-ai/src/{main,test}/java/com/wikicook/ai/**` |
| `src/backend/src/{main,test}/java/com/wikicook/{aiplanner,common/diet}/**` | `src/backend/wikicook-app/src/{main,test}/java/com/wikicook/...` (module chưa có – Tech Lead thêm cùng skeleton v0.5) |
| `src/backend/src/main/resources/db/migration/` | `src/backend/wikicook-db/src/main/resources/db/migration/` (module chỉ chứa migration; `wikicook-ai` dùng ở scope test) |
| `src/backend/src/main/resources/application.yml` | `src/backend/wikicook-app/src/main/resources/application.yml` |
| `src/backend/pom.xml` (dependency) | pom của module chứa code đó; version đặt ở `dependencyManagement` của `src/backend/pom.xml` |
| `./mvnw verify` | `cd src/backend && mvn verify` (chưa có Maven wrapper) |

- `wikicook-ai` không được phụ thuộc `wikicook-app`, và hiện chỉ có `spring-boot-starter-jdbc` (không JPA):
  code trong `ai/quota` dùng `JdbcTemplate` thay cho entity/`JpaRepository` nếu không thêm JPA vào module.
- Frontend: `src/frontend/src/features/ai-planner/` (test trong `__tests__/`)
- Tiền điều kiện: skeleton Build v0.5 và spec 030 tới hết Phase 5 (MVP 030) + các task 030 nêu ở
  mục Dependencies.

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Dependency, cấu hình, khung thư mục, cổng chất lượng

- [x] T001 *(xong: đủ các package `ai/*`, `common/diet`, `aiplanner/{config,controller,service,embedding,repository,domain,dto}`, thêm `mealplan/{api,port,service,controller,domain}` (interface của 030) và `devstub`)* Tạo các package rỗng `ai/llm`, `ai/embedding`, `ai/quota`, `ai/config`, `common/diet`, `aiplanner/{controller,service,embedding,repository,domain,dto}` trong src/backend/src/main/java/com/wikicook/ và các package test tương ứng trong src/backend/src/test/java/com/wikicook/
- [x] T002 [P] *(xong: `pgvector` (compile) và `wiremock-standalone` 3.13.2 (test) trong wikicook-ai, version ở `dependencyManagement`)* Thêm `com.pgvector:pgvector` (compile) và `org.wiremock:wiremock-standalone` (test) vào src/backend/pom.xml – lý do ở plan.md Complexity Tracking
- [x] T003 [P] *(xong 2026-11-10: khối `wikicook.ai-planner.suggestions` trong application.yml (không cần biến env riêng); trước đó: `application.yml` của wikicook-app có khối `wikicook.ai` và `spring.threads.virtual.enabled`; `.env.example` + docker-compose có các biến `WIKICOOK_AI_*`; còn `suggestions.*` theo research R15)* Thêm `WIKICOOK_AI_MODE=mock`, `WIKICOOK_AI_API_KEY=` (để trống, chỉ tên biến) và `WIKICOOK_AI_EMBEDDING_RECONCILE_ON_STARTUP=false` vào .env.example; thêm khối `wikicook.ai` (mode, llm.model, llm.timeout 60s, embedding.model `gemini-embedding-001`, embedding.dimensions 768, daily-cap.total, daily-cap.meal-planner-share 0.7, daily-cap.nutrition-share 0.3, suggestions.pool-size 30, suggestions.alternatives-per-slot 5, suggestions.taste-history 50, suggestions.weights.reuse 0.05, suggestions.rating-prior-mean 3.5, suggestions.rating-prior-weight 5 theo research R15, đọc từ env) và `spring.threads.virtual.enabled: true` vào src/backend/src/main/resources/application.yml
- [x] T004 [P] *(xong: JaCoCo `check` ≥ 70% dòng và nhánh trên cả wikicook-ai và wikicook-app, thêm rule riêng ≥ 70% dòng cho `com.wikicook.aiplanner.service`)* Thêm rule JaCoCo `check` (LINE COVEREDRATIO ≥ 0.70) cho package `com.wikicook.aiplanner.service` và `com.wikicook.ai`, gắn vào phase `verify`, trong src/backend/pom.xml – để CI chặn ngay từ đầu
- [x] T005 [P] *(xong: thêm `api/` cạnh `components`, `hooks`, `__tests__`)* Tạo thư mục src/frontend/src/features/ai-planner/{components,hooks,__tests__}
- [x] T006 [P] *(xong trong wikicook-ai: `AiAsyncConfig.AI_TASK_EXECUTOR`, thread tên `ai-*`)* Bật `@EnableAsync`, `@EnableScheduling`, `@EnableCaching` trong src/backend/src/main/java/com/wikicook/ai/config/AiAsyncConfig.java (executor riêng `aiTaskExecutor` dùng virtual thread)

**Checkpoint**: `./mvnw verify` và `npm test` chạy được; rule JaCoCo đã có hiệu lực.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Schema AI, package `ai` dùng chung, luật hard rule, fake cho test, xử lý lỗi, API client

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

### Tests cho Foundational (viết trước, phải FAIL)

- [x] T007 [P] *(xong: dùng `com.wikicook.ai.db.AbstractPostgresIT` riêng của wikicook-ai vì 030 chưa có base class)* Integration test `AiSchemaIT` (extends `AbstractPostgresIT` của 030) – V302 chạy được; bị từ chối khi: `feature` ngoài `('MEAL_PLANNER','NUTRITION')`, `trigger` ngoài `('USER','APPROVAL','REVISION','IMPORT','ADMIN_RECALC')`, `outcome` ngoài `('AI_DRAFT','AUTO_DRAFT','NOT_ENOUGH','SUCCESS','FAILED','REJECTED','TIMEOUT','CANCELLED','QUOTA_CAP')`, vi phạm `CHECK (counted = (feature = 'MEAL_PLANNER' AND outcome = 'AI_DRAFT'))`, `MEAL_PLANNER` thiếu `user_id` hoặc `week_start`, `NUTRITION` thiếu `recipe_id`; `recipe_embeddings.embedding` sai số chiều (≠ 768) bị từ chối; xóa recipe → dòng embedding bị xóa (`CASCADE`); xóa user → dòng `ai_requests` của user bị xóa trong src/backend/src/test/java/com/wikicook/ai/quota/AiSchemaIT.java
- [x] T008 [P] Integration test `AiQuotaServiceIT` – `reserve` ghi dòng `outcome = 'FAILED'`, `counted = false`; `finish` cập nhật outcome/called_llm/removed_picks/reason; hạn mức ngày tính từ 00:00 giờ VN theo phần cấu hình của feature; 2 thread `reserve` đồng thời khi còn đúng 1 chỗ → chỉ 1 `llmAllowed = true` (advisory lock); `userAllowance`: chỉ đếm dòng `counted` trong 60 phút trượt (dòng 61 phút trước không tính), `nextAvailableAt` = dòng cũ nhất + 60 phút trong src/backend/src/test/java/com/wikicook/ai/quota/AiQuotaServiceIT.java
- [x] T009 [P] Integration test `EligibleRecipeQueryIT` với seed – loại công thức có nguyên liệu gắn dị ứng (`ingredient_allergens`), có nguyên liệu bị loại trừ; VEGAN loại DAIRY/EGG/HONEY; VEGETARIAN loại món có nước mắm (`kind = 'SEAFOOD'`); PESCATARIAN loại MEAT nhưng giữ SEAFOOD; `total_time_minutes <= maxCookTime`; chỉ `status = 'PUBLISHED'`; loại `is_snack`; lọc theo `for_breakfast/for_lunch/for_dinner`; công thức có `recipe_nutrition.diet_labels = {VEGAN}` nhưng chứa DAIRY vẫn bị loại (FR-009a); trả số hợp lệ theo từng bữa trong src/backend/src/test/java/com/wikicook/common/diet/EligibleRecipeQueryIT.java
- [x] T010 [P] Test `GeminiLlmClientTest` (WireMock) – body có `responseMimeType: application/json` và `responseSchema`; key gửi ở header, không xuất hiện trong log (bắt log bằng `OutputCaptureExtension`); quá timeout → `AiUnavailableException`; HTTP 429/5xx → `AiUnavailableException`; `CancellationToken.cancel()` đóng request đang chờ trong src/backend/src/test/java/com/wikicook/ai/llm/GeminiLlmClientTest.java ⛓ Nhóm
- [x] T011 [P] Test `GeminiEmbeddingClientTest` (WireMock) – gửi `outputDimensionality: 768` và task type `RETRIEVAL_DOCUMENT`/`RETRIEVAL_QUERY`; `embedBatch` gom request; vector trả về đúng 768 phần tử và có độ dài 1 (đã chuẩn hóa L2, research R3); lỗi → `AiUnavailableException` trong src/backend/src/test/java/com/wikicook/ai/embedding/GeminiEmbeddingClientTest.java ⛓ Nhóm
- [x] T012 [P] *(xong: phủ cả live có key → bean Gemini, key không lộ qua `toString`)* Test `AiClientConfigTest` – `wikicook.ai.mode=live|mock|offline` chọn đúng bean; `offline` luôn ném `AiUnavailableException`; thiếu key ở chế độ `live` → ứng dụng không khởi động, thông báo không chứa giá trị key trong src/backend/src/test/java/com/wikicook/ai/config/AiClientConfigTest.java
- [x] T013 [P] *(xong với controller giả trong src/test; controller thật làm ở T043)* Web slice test `AiPlannerExceptionHandlerTest` – map đúng `status` + `code` của research R16: 400 `VALIDATION_ERROR`, 422 `PAST_WEEK`/`NO_EMPTY_SLOT`/`NOT_ENOUGH_RECIPES` (kèm `eligibleCount`, `requestedSlots`, `suggestions`), 409 `GENERATION_IN_PROGRESS`, 429 `RATE_LIMITED` (kèm `nextAvailableAt` và header `Retry-After`), 503 `BACKUP_UNAVAILABLE`/`SUGGESTIONS_UNAVAILABLE`; không lộ thông điệp lỗi của provider trong src/backend/src/test/java/com/wikicook/aiplanner/controller/AiPlannerExceptionHandlerTest.java
- [x] T014 [P] *(xong: `features/ai-planner/__tests__/aiPlannerApi.test.ts`; `getSuggestions` chưa có, để T087/T089)* Test `aiPlannerApi.test.ts` (msw) – mỗi hàm gọi đúng method/URL của contracts/openapi.yaml; `generate` truyền `AbortSignal`; `cancel` gọi `DELETE /api/v1/ai-planner/generations/{requestId}`; `getSuggestions` hết 3 s hoặc nhận 503 → trả `null` không ném lỗi trong src/frontend/src/features/ai-planner/__tests__/aiPlannerApi.test.ts

### Implementation cho Foundational

- [x] T015 *(xong: `wikicook-db/.../V302__ai_requests_embeddings.sql`, `ExtensionsMigrationIT` chạy hết V001–V303; T007 vẫn phải viết)* Viết migration src/backend/src/main/resources/db/migration/V302__ai_requests_embeddings.sql đúng data-model.md mục 1: `recipe_embeddings(recipe_id BIGINT PK REFERENCES recipes ON DELETE CASCADE, embedding VECTOR(768) NOT NULL, model VARCHAR(50) NOT NULL, content_hash CHAR(64) NOT NULL, created_at, updated_at)` + `CREATE INDEX … USING hnsw (embedding vector_cosine_ops)`; `ai_requests(id BIGINT GENERATED ALWAYS AS IDENTITY PK, feature VARCHAR(15) NOT NULL CHECK IN ('MEAL_PLANNER','NUTRITION'), user_id BIGINT NULL REFERENCES users ON DELETE CASCADE, recipe_id BIGINT NULL REFERENCES recipes ON DELETE CASCADE, actor_id BIGINT NULL REFERENCES users ON DELETE SET NULL, trigger VARCHAR(15) NOT NULL CHECK IN (…), outcome VARCHAR(15) NOT NULL CHECK IN (…), called_llm BOOLEAN NOT NULL, counted BOOLEAN NOT NULL, week_start DATE NULL, requested_slots SMALLINT NULL, removed_picks SMALLINT NULL, constraints JSONB NULL, reason VARCHAR(100) NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT now())` + 3 CHECK của data-model.md + index `(user_id, created_at DESC) WHERE counted`, `(feature, created_at) WHERE called_llm`, `(recipe_id, created_at DESC)` (làm T007 xanh)
- [x] T016 [P] *(xong theo cách JDBC: record `AiRequest` + `AiRequestRepository` dùng `NamedParameterJdbcTemplate`, `constraints` ghi bằng `CAST(… AS jsonb)`, vì wikicook-ai không có JPA)* Tạo enum `AiFeature`, `AiTrigger`, `AiOutcome`, entity `AiRequest` (chỉ `created_at`, `constraints` map JSONB bằng `@JdbcTypeCode(SqlTypes.JSON)`) và `AiRequestRepository` trong src/backend/src/main/java/com/wikicook/ai/quota/
- [x] T017 *(xong 2026-11-10: phần `suggestions` đặt ở `AiPlannerProperties` (`wikicook.ai-planner.suggestions.*`, chốt cùng sinh viên), có validate khoảng giá trị trong `AiPlannerPropertiesTest`; trước đó: có `base-url`, `embedding.timeout`, `daily-cap.*` (tổng share ≤ 1, timeout > 0); `live` tạo `GeminiLlmClient`/`GeminiEmbeddingClient`; còn record lồng `Suggestions`)* Tạo `AiProperties` (`@ConfigurationProperties("wikicook.ai")`, validate model/timeout/share; record lồng `Suggestions` cho `wikicook.ai.suggestions.*` theo research R15: `pool-size` 5 – 100, `alternatives-per-slot` 3 – 10, `taste-history` 1 – 200, `rating-prior-mean` 1 – 5, trọng số và `rating-prior-weight` ≥ 0) và `AiClientConfig` chọn bean theo `mode` trong src/backend/src/main/java/com/wikicook/ai/config/ (làm T012 xanh)
- [x] T018 [P] *(xong: `GeminiLlmClient` dùng `ai.gemini.GeminiHttp` chung với embedding; mỗi lời gọi chạy trên virtual thread để hủy được; HTTP/1.1)* Tạo `LlmClient`, `LlmRequest`, `LlmResult`, `CancellationToken`, `AiUnavailableException`, và cài `GeminiLlmClient` (`RestClient`, read timeout = thời gian còn lại, JSON mode), `MockLlmClient` (trả plan hợp lệ từ candidate trong prompt), `OfflineLlmClient` trong src/backend/src/main/java/com/wikicook/ai/llm/ (làm T010 xanh) ⛓ Nhóm
- [x] T019 [P] *(xong: `GeminiEmbeddingClient` gom lô tối đa 100 văn bản/request và chuẩn hóa vector về độ dài 1)* Tạo `EmbeddingClient`, `EmbeddingTask` và cài `GeminiEmbeddingClient` (chuẩn hóa L2 vector 768 chiều, research R3), `MockEmbeddingClient` (vector tất định từ hash), `OfflineEmbeddingClient` trong src/backend/src/main/java/com/wikicook/ai/embedding/ (làm T011 xanh) ⛓ Nhóm
- [x] T020 *(xong: `reserve`/`finish`/`userAllowance` theo contracts/integration.md; bean ở `AiQuotaConfig`, dùng bean `Clock` của ứng dụng nếu có)* Cài `AiQuotaService` (`reserve` trong transaction có `pg_advisory_xact_lock(hashtext(feature))`, `finish`, `userAllowance`, ngày tính theo `Asia/Ho_Chi_Minh`) trong src/backend/src/main/java/com/wikicook/ai/quota/AiQuotaService.java (làm T008 xanh)
- [x] T021 *(xong: `DietRuleSql.notViolating(recipeIdColumn, DietRestrictions)` trả SQL + params có tên, `forbiddenKinds(dietType)`; enum `Meal`, `DietType` đặt ở `com.wikicook.mealplan.domain` – đúng chỗ 030 T015 định tạo, để hai spec dùng chung)* Tạo `DietRuleSql` (mệnh đề `NOT EXISTS` cho dị ứng qua `ingredient_allergens`, nguyên liệu loại trừ, và `ingredients.kind` cấm theo kiểu ăn: VEGETARIAN → MEAT, SEAFOOD; VEGAN → MEAT, SEAFOOD, EGG, DAIRY, HONEY; PESCATARIAN → MEAT) trong src/backend/src/main/java/com/wikicook/common/diet/DietRuleSql.java ⛓ 030 (030 T041 nên dùng lại lớp này)
- [x] T022 Cài `EligibleRecipeQuery` (`NamedParameterJdbcTemplate`, `status = 'PUBLISHED' AND NOT is_snack`, lọc bữa, thời gian, `DietRuleSql`; trả id hợp lệ theo bữa) trong src/backend/src/main/java/com/wikicook/aiplanner/repository/EligibleRecipeQuery.java (làm T009 xanh)
- [x] T023 [P] *(xong bằng JDBC + `PGvector`, không dùng JPA vì Hibernate không có sẵn kiểu cho cột `vector`; `RecipeEmbedding` là record; "tìm dòng lệch hash/model" = `findPublishedAfter` trả hash/model đang lưu để job so sánh)* Tạo entity `RecipeEmbedding` và `RecipeEmbeddingRepository` (upsert native với `PGvector`, xóa theo recipe, tìm dòng lệch hash/model, tìm công thức PUBLISHED chưa có embedding) trong src/backend/src/main/java/com/wikicook/aiplanner/domain/RecipeEmbedding.java và repository/RecipeEmbeddingRepository.java
- [x] T024 [P] *(xong 2026-11-10: thêm `RecipeEmbeddingFixtures` và `RecipeFixtures.Builder.reviews`; `FakeEmbeddingClient.vector(text, values)` có sẵn thay cho `withVectors`; trước đó: `FakeLlmClient`, `FakeEmbeddingClient`, `RecipeSeed` có ở `wikicook-ai` src/test, app dùng qua `test-jar`; `RecipeSeed` dựng trên `RecipeFixtures`; còn `FakeEmbeddingClient.withVectors` và `RecipeEmbeddingFixtures`)* Tạo test fixture `FakeLlmClient` (hàng đợi phản hồi theo kịch bản: JSON hợp lệ, id lạ, id ARCHIVED, id có dị ứng, thiếu ô, JSON hỏng, ngủ N giây, ném lỗi; ghi lại prompt đã nhận và cờ hủy), `FakeEmbeddingClient` (vector hash mặc định, `withVectors(Map<String, float[]>)` cho câu truy vấn cố định), `RecipeSeed` (dựng ≥ 60 công thức đủ bữa, ẩm thực, dị ứng, `is_snack`, 1 ARCHIVED) và `RecipeEmbeddingFixtures` (ghi `recipe_embeddings` bằng vector viết tay, research R17) trong src/backend/src/test/java/com/wikicook/ai/testing/ và src/backend/src/test/java/com/wikicook/aiplanner/support/
- [x] T025 *(xong: 7 exception kế thừa `AiPlannerException(status, code)`; `RelaxSuggestion` ở `aiplanner.domain`; handler chỉ áp cho `com.wikicook.aiplanner`, chạy trước `GlobalExceptionHandler`)* Tạo exception (`PastWeekException`, `NoEmptySlotException`, `NotEnoughRecipesException`, `RateLimitedException`, `GenerationInProgressException`, `BackupUnavailableException`, `SuggestionsUnavailableException`) và `AiPlannerExceptionHandler` (ProblemDetail + `code`, header `Retry-After`) trong src/backend/src/main/java/com/wikicook/aiplanner/controller/ (làm T013 xanh)
- [x] T026 [P] *(xong: `aiPlannerApi.ts` đặt ở `features/ai-planner/api/` như `meal-planner/api/mealPlanApi.ts` vì repo không có `src/api/`; có `getOptions`, `generate` (AbortSignal), `cancel`, `confirm`; lỗi thành `AiPlannerApiError` có `code`, thêm `NETWORK`/`ABORTED`)* Tạo type TS khớp contracts/openapi.yaml (`GenerationOptions`, `GenerationConstraints`, `GenerateRequest`, `DraftResponse`, `DraftItem`, `ConfirmRequest`, `ConfirmResult`, `Suggestion`) trong src/frontend/src/features/ai-planner/types.ts và `aiPlannerApi.ts` dùng client chung trong src/frontend/src/api/aiPlannerApi.ts (làm T014 xanh)
- [x] T027 [P] *(xong: `strings.vi.ts` export `strings`; thông báo lỗi theo mọi `code`)* Tạo string store tiếng Việt: disclaimer nguyên văn "Thực đơn do AI tạo dựa trên hồ sơ của bạn, hãy tự kiểm tra dị ứng và cân bằng dinh dưỡng" và dạng ngắn, "Tạo tự động, không dùng AI", "AI đã hết lượt hôm nay", "Chọn món", gợi ý nới ràng buộc, thông báo theo `code` trong src/frontend/src/features/ai-planner/strings.vi.ts

**Checkpoint**: V302 chạy trên Testcontainers; T007–T014 xanh; chưa có endpoint nghiệp vụ.

---

## Phase 3: User Story 1 - Generate a week of meals from my profile (Priority: P1) 🎯 MVP

**Goal**: Dialog ràng buộc điền sẵn từ hồ sơ; bấm "Tạo" chạy lọc → truy hồi → LLM và hiện bản nháp nhãn "AI" chỉ ở các ô trống được chọn.

**Independent Test**: Tài khoản dị ứng đậu phộng, 4 người; ≥ 60 công thức; tuần sau rỗng → "Tạo bằng AI" → chấp nhận mặc định → trong 60 s có bản nháp 21 ô, không đậu phộng, không trùng, mỗi món 4 khẩu phần (quickstart A1–A4).

### Tests for User Story 1 ⚠️ (viết trước, phải FAIL)

- [x] T028 [P] [US1] *(xong, stub 030: `DietaryProfilePort`/`MealPlanWriteFacade` là mock; giờ chốt ở `wikicook.ai-planner.meal-cutoffs`)* Unit test `GenerationOptionsServiceTest` (`Clock` cố định) – giá trị mặc định lấy từ `DietaryProfilePort` (US1-1); household null → `servings = null` ("Theo công thức"); tuần hiện tại chỉ chọn được từ hôm nay, tuần sau chọn được cả 7 ngày, tuần đã qua → `selectableDays` rỗng (US1-2, edge case tuần đã qua); `emptySlots` lấy từ `MealPlanWriteFacade` và bỏ các bữa của hôm nay đã qua giờ (BREAKFAST sau 10:00, LUNCH sau 14:00, DINNER sau 20:00 giờ VN, cấu hình `wikicook.ai-planner.meal-cutoffs`) – Chủ nhật 21:00 → không còn ô (edge case); `profileIncomplete` khi hồ sơ không có dị ứng/loại trừ/kiểu ăn (US1-8); `remaining`, `aiAvailableToday` từ `AiQuotaService` trong src/backend/src/test/java/com/wikicook/aiplanner/service/GenerationOptionsServiceTest.java
- [x] T029 [P] [US1] Integration test `CandidateQueryIT` (`FakeEmbeddingClient`) – mỗi bữa lấy `k = max(3 × số ô của bữa, 20)` theo khoảng cách cosine, tổng ≤ 90; công thức hợp lệ chưa có embedding được thêm cuối; `EmbeddingClient` lỗi → xếp bằng SQL (ẩm thực ưa thích → `rating_avg` → `id`) và không ném lỗi trong src/backend/src/test/java/com/wikicook/aiplanner/repository/CandidateQueryIT.java
- [x] T030 [P] [US1] Unit test `PromptBuilderTest` – prompt chứa danh sách ô và candidate dạng `id | tên | bữa | phút | ẩm thực | nguyên liệu chính`; tên dài cắt còn 80 ký tự, bỏ xuống dòng; có JSON schema `{"slots":[{"day","meal","recipeId"}]}`; **không** chứa tên, email hay id người dùng (NFR-003) trong src/backend/src/test/java/com/wikicook/aiplanner/service/PromptBuilderTest.java
- [x] T031 [P] [US1] *(xong: `GenerationServiceTest` + `GenerationFixture`; thêm case 409, 429, tuần đã qua, `NO_EMPTY_SLOT`)* Unit test `GenerationServiceTest` (đường AI thành công, Mockito) – gọi theo đúng thứ tự lọc → truy hồi → LLM → kiểm tra; chỉ điền ô trống được chọn, món người dùng đã xếp (kể cả món có dị ứng) giữ nguyên (US1-5, FR-007, edge case); món có `source = AI` và servings theo ràng buộc (US1-5); không trùng công thức, món sáng ở bữa sáng, ≤ thời gian tối đa (US1-6); ràng buộc sửa trong dialog không ghi vào hồ sơ (US1-3, FR-004 – `DietaryProfilePort` chỉ được đọc); `finish(AI_DRAFT, calledLlm = true)` trong src/backend/src/test/java/com/wikicook/aiplanner/service/GenerationServiceTest.java
- [x] T032 [P] [US1] *(xong, stub 030: chạy với `wikicook.dev-stubs.enabled=true`, `FakeLlmClient`/`FakeEmbeddingClient`; có 200 AI, 200 AUTO khi LLM lỗi, 422 `PAST_WEEK`/`NO_EMPTY_SLOT`, 400 `INVALID_WEEK_START`/`VALIDATION_ERROR`, 409; "không token → 401" kiểm ở `WikiCookApplicationIT` (stub tắt, chưa có Spring Security của 010))* Integration test `AiPlannerControllerUS1IT` (MockMvc + Testcontainers + `FakeLlmClient`) – `GET …/options` 200 đúng schema; `POST …/generations` 200 `mode = AI`; 400 khi `days` rỗng, `meals` rỗng, `servings` 0 hoặc 21, `maxCookTimeMinutes` 5 (edge case); tuần đã qua → 422 `PAST_WEEK`; tuần đầy → 422 `NO_EMPTY_SLOT` (edge case); không token → 401; `ai_requests.constraints` không có email/tên (NFR-003) trong src/backend/src/test/java/com/wikicook/aiplanner/controller/AiPlannerControllerUS1IT.java
- [x] T033 [P] [US1] *(xong: hồ sơ chỉ trả id nên dialog hiện số lượng dị ứng/nguyên liệu loại trừ, không có tên)* Test `AiGenerateDialog.test.tsx` – điền sẵn dị ứng, loại trừ, kiểu ăn, khẩu phần, thời gian, ẩm thực (US1-1); mặc định chọn mọi ngày còn lại và cả 3 bữa, bỏ chọn được (US1-2); bỏ chọn hết ngày hoặc hết bữa → "Tạo" bị tắt (edge case); khẩu phần có lựa chọn "Theo công thức"; hồ sơ trống → nhắc hoàn thiện hồ sơ kèm link (US1-8); có disclaimer (US1-7); hiện số lượt còn lại trong src/frontend/src/features/ai-planner/__tests__/AiGenerateDialog.test.tsx
- [x] T034 [P] [US1] Test `GenerationProgress.test.tsx` – hiện trạng thái đang tạo dễ hiểu (không có chữ kỹ thuật) cho tới khi có bản nháp; nút hủy gọi `onCancel` (US1-4) trong src/frontend/src/features/ai-planner/__tests__/GenerationProgress.test.tsx
- [x] T035 [P] [US1] Test `useAiDraft.test.ts` – tạo draft từ `DraftResponse`; chuyển thành `draftItems` cho `WeekGrid` với nhãn "AI"; không ghi `localStorage`/`sessionStorage` trong src/frontend/src/features/ai-planner/__tests__/useAiDraft.test.ts
- [x] T036 [P] [US1] Test `DraftBar.test.tsx` – disclaimer luôn hiện trên bản nháp (US1-7, FR-028); hiện nhãn chế độ AI trong src/frontend/src/features/ai-planner/__tests__/DraftBar.test.tsx
- [x] T037 [P] [US1] Test `AiGenerateButton.test.tsx` (msw cho `GET …/options`, `Clock` cố định) – tuần có 2 món và còn ô trống → nút bật, bấm mở `AiGenerateDialog` với `weekStart` (FR-001); `emptySlots` rỗng → nút tắt kèm gợi ý "Tuần này không còn ô trống" (edge case tuần đầy); tuần đã qua (`selectableDays` rỗng) → không render nút (edge case tuần đã qua); Chủ nhật 21:00 tuần hiện tại, `emptySlots` rỗng → nút tắt kèm gợi ý hết bữa hôm nay (edge case); `GET …/options` lỗi 5xx hoặc mất mạng → không render nút, trang 030 vẫn dùng được (NFR-006) trong src/frontend/src/features/ai-planner/__tests__/AiGenerateButton.test.tsx

### Implementation for User Story 1

- [x] T038 [P] [US1] *(xong: `GenerateRequest`, `DraftItemDto`, `DraftResponse` (+ `DraftMode`, `DraftNotice`), `GenerationOptionsResponse`; ô dùng thẳng `mealplan.domain.SlotKey` nên không cần `SlotKeyDto`)* Tạo DTO record theo data-model.md mục 3: `GenerationConstraints` (`@Min(1) @Max(20) Integer servings` nullable, `@Min(10) Integer maxCookTimeMinutes` nullable, list id không null), `GenerateRequest` (`@NotNull UUID requestId`, `@NotEmpty @Size(max = 7) Set<DayOfWeek> days`, `@NotEmpty @Size(max = 3) Set<Meal> meals`, `@Valid @NotNull constraints`), `DraftItemDto`, `DraftResponse`, `GenerationOptions`, `SlotKeyDto` trong src/backend/src/main/java/com/wikicook/aiplanner/dto/
- [x] T039 [US1] *(xong, stub 030: port của 030 inject `@Lazy`; thêm `AiQuotaService.dailyCapAvailable` cho `aiAvailableToday`)* Cài `GenerationOptionsService` (dùng `DietaryProfilePort`, `MealPlanWriteFacade.emptySlots`, `WeekCalendar`, meal cut-off, `AiQuotaService`) trong src/backend/src/main/java/com/wikicook/aiplanner/service/GenerationOptionsService.java (làm T028 xanh) ⛓ 030 (T020, T100)
- [x] T040 [US1] *(xong: vector khác model coi như chưa có; món chưa có embedding được tối đa 1/4 số chỗ, hoặc mọi chỗ vector không lấp được)* Cài `CandidateQuery` (pgvector `ORDER BY embedding <=> :q LIMIT :k` trong tập hợp lệ của bữa, phần đuôi cho món chưa có embedding, nhánh SQL khi không có vector) và `CandidateService` (dựng câu truy vấn theo bữa, không chứa dữ liệu cá nhân, embed với `QUERY`) trong src/backend/src/main/java/com/wikicook/aiplanner/repository/CandidateQuery.java và service/CandidateService.java (làm T029 xanh)
- [x] T041 [US1] *(xong; thêm `correction(...)` cho lần retry của T061)* Cài `PromptBuilder` và mẫu prompt src/backend/src/main/resources/prompts/meal-plan.v1.txt (vai trò, luật cứng, ưu tiên hợp bữa/đa dạng/dùng lại nguyên liệu/ẩm thực, JSON schema) trong src/backend/src/main/java/com/wikicook/aiplanner/service/PromptBuilder.java (làm T030 xanh)
- [x] T042 [US1] *(xong, stub 030: lỗi AI tạm thời không ném `BackupUnavailableException` mà đi thẳng sang fallback của T081; thông tin món đọc qua `RecipeCardQuery` (thay `RecipeSummaryPort` của 060 khi có))* Cài `GenerationService.generate` đường AI: kiểm tra tuần/ô (`PastWeekException`, `NoEmptySlotException`) → `AiQuotaService.reserve` → `EligibleRecipeQuery` → `CandidateService` → `LlmClient` (timeout 60 s) → parse pick → `DraftResponse` → `finish(AI_DRAFT)`; lỗi AI tạm thời ném `BackupUnavailableException` (US6 thay bằng fallback) trong src/backend/src/main/java/com/wikicook/aiplanner/service/GenerationService.java (làm T031 xanh)
- [x] T043 [US1] *(xong, stub 030: `CurrentUser` lấy qua `ObjectProvider`, không có bean → 401 `UNAUTHENTICATED`; `weekStart` sai → 400 `INVALID_WEEK_START`)* Cài `AiPlannerController` (`GET /api/v1/ai-planner/weeks/{weekStart}/options`, `POST …/generations`, `@MondayDate` của 030, `@Valid`, OpenAPI annotation) trong src/backend/src/main/java/com/wikicook/aiplanner/controller/AiPlannerController.java (làm T032 xanh)
- [x] T044 [US1] *(xong: draft giữ trong store bộ nhớ dùng chung theo tuần (`useSyncExternalStore`) để nút trên header và lịch của trang thấy cùng draft; ô `chooseSlots` thành `recipeId = null`)* Cài hook `useAiDraft(weekStart)` (state draft, map sang `draftItems`) trong src/frontend/src/features/ai-planner/hooks/useAiDraft.ts (làm T035 xanh)
- [x] T045 [P] [US1] *(xong: `GenerationProgress` hiện trong dialog; Hủy chỉ abort request, gọi `cancel` để T083)* Cài `AiGenerateButton`, `AiGenerateDialog`, `GenerationProgress`, `AiDisclaimer`, `DraftBar` (bản đầu: disclaimer + nhãn chế độ) trong src/frontend/src/features/ai-planner/components/ (làm T033, T034, T036, T037 xanh)
- [x] T046 [US1] *(xong: thêm `registerAiPlannerDraft`/`useAiPlannerDraft` vào `aiPlannerEntry` của 030; `MealPlannerPage` truyền `draftItems` và hiện `DraftBar`, tuần rỗng có draft thì ẩn empty state; `registerAiPlanner()` gọi ở `main.tsx`; test `register.test.tsx`; `onDraftChange` để T053)* Tạo `register.ts`: đăng ký `AiGenerateButton` vào `aiPlannerEntry` và truyền `draftItems` của `useAiDraft` vào `WeekGrid`/`DayView` của trang Meal Planner trong src/frontend/src/features/ai-planner/register.ts ⛓ 030 (T075, T102)

**Checkpoint**: Independent Test ở trên đạt với `mode=mock`; quickstart A1–A4.

---

## Phase 4: User Story 2 - Review, adjust and confirm the draft (Priority: P1)

**Goal**: Sửa bản nháp bằng công cụ của 030, Xác nhận (lưu + mở shopping list), Bỏ, Tạo lại, hỏi trước khi rời trang.

**Independent Test**: Tạo bản nháp, chuyển một món, thay một món, xóa một món → "Xác nhận" → lịch đúng các thay đổi sau khi tải lại, flow shopping list của tuần đó mở ra (quickstart A10–A14).

### Tests for User Story 2 ⚠️ (viết trước, phải FAIL)

- [x] T047 [P] [US2] *(xong: `ConfirmService` chỉ nhận `MealPlanWriteFacade`, nên không thể gọi LLM hay ghi `ai_requests`)* Unit test `ConfirmServiceTest` – gọi `MealPlanWriteFacade.saveDraft` với đúng item, giữ `source` AI/AUTO/MANUAL và servings (US2-2); trả `saved`, `skippedOccupied` (US2-6), `skippedUnavailable` (edge case công thức bị archive giữa lúc tạo và lúc xác nhận); không gọi `LlmClient` và không ghi `ai_requests` trong src/backend/src/test/java/com/wikicook/aiplanner/service/ConfirmServiceTest.java
- [x] T048 [P] [US2] *(xong: 7 test, thêm công thức ARCHIVED → `skippedUnavailable` và `weekStart` không phải thứ Hai → 400)* Integration test `AiPlannerControllerUS2IT` – `POST …/confirm` 200 và `GET /api/v1/meal-plans/{weekStart}` của 030 thấy món với `source = AI`; thiết bị khác điền một ô trước → `skippedOccupied = 1` và ô giữ món của thiết bị kia (US2-6); hai tab xác nhận lần lượt → tab sau bị bỏ qua các ô đã có (edge case draft ở 2 tab); cùng công thức ở ô tự xếp và ô AI được phép (edge case); `items` rỗng hoặc > 21 → 400 trong src/backend/src/test/java/com/wikicook/aiplanner/controller/AiPlannerControllerUS2IT.java ⛓ 030 (T100)
- [x] T049 [P] [US2] *(xong: key draft = `day:meal` để giữ nguyên khi chuyển/xóa; chuyển vào bữa đã có món hoặc ô "Chọn món" của draft → đổi chỗ)* Test `useAiDraft.edit.test.ts` – move/swap/thay/xóa trong draft chỉ đổi state, không gọi API meal plan (US2-1, FR-017); món thay bằng picker có `source = MANUAL` và lấy khẩu phần của draft, kể cả món chọn từ kết quả tìm kiếm (FR-040); "Bỏ" trả tuần về đúng như trước (US2-3); "Tạo lại" mở dialog với ràng buộc lần trước, kết quả mới thay draft, món tự xếp không đổi (US2-5) trong src/frontend/src/features/ai-planner/__tests__/useAiDraft.edit.test.ts
- [x] T050 [P] [US2] *(xong: dialog "Bỏ bản nháp?" theo W-AI04; chuyển sang `/login` không hỏi mà bỏ draft; sự kiện `offline` bỏ draft)* Test `useLeaveGuard.test.tsx` – có draft thì đăng ký `beforeunload`; đổi route hoặc đổi tuần → hỏi xác nhận qua `useBlocker`, Hủy thì ở lại (US2-4, FR-022); 401 khi có draft → draft mất, chuyển `/login` giữ tuần (edge case phiên hết hạn); mất mạng → draft mất, hiện thông báo offline của 030 (edge case) trong src/frontend/src/features/ai-planner/__tests__/useLeaveGuard.test.tsx
- [x] T051 [P] [US2] *(xong, đổi so với mô tả: chỉ khi có món bị bỏ qua mới ở lại trang để báo "{n} món bị bỏ qua" kèm nút "Đi chợ cho tuần này", không có thì chuyển thẳng sang import; nhãn nút theo W-AI03: "Lưu thực đơn"; sau đó sửa theo W-AI05: thông báo là snackbar "Đã lưu {n} món vào thực đơn tuần · {m} món bị bỏ qua" + "Xem danh sách đi chợ", tự ẩn sau 10 s)* Test `DraftBar.confirm.test.tsx` – "Xác nhận" gọi confirm, báo "{n} món bị bỏ qua" khi có, tải lại tuần, điều hướng `/shopping-list/import?weekStart=…` (US2-2, US2-6) trong src/frontend/src/features/ai-planner/__tests__/DraftBar.confirm.test.tsx

### Implementation for User Story 2

- [x] T052 [US2] *(xong: facade 030 đã bỏ qua bữa có món và công thức không còn PUBLISHED; `maxItems = 21` theo contract, T107 sẽ nâng khi mỗi bữa có nhiều món)* Tạo `ConfirmRequest` (`@NotNull UUID requestId`, `@NotEmpty @Size(max = 21) List<@Valid Item> items`, mỗi item `servings` `@Min(1) @Max(20)` nullable), `ConfirmResult`, cài `ConfirmService` và endpoint `POST /api/v1/ai-planner/weeks/{weekStart}/confirm` trong src/backend/src/main/java/com/wikicook/aiplanner/service/ConfirmService.java, dto/ và controller/AiPlannerController.java (làm T047, T048 xanh) ⛓ 030 (T100)
- [x] T053 [US2] *(xong: store giữ thêm `GenerateRequest` của lượt tạo để "Tạo lại" và khẩu phần món chọn từ picker; `AiGenerateDialog` nhận `initial`, dị ứng/ẩm thực vẫn lấy từ hồ sơ; picker mở trong `DraftLayer`)* Thêm move/swap/thay/xóa/bỏ/tạo lại vào `useAiDraft` (nối `onDraftChange` của 030, mở `RecipePicker` cho thay thế; món chọn từ picker lấy khẩu phần của draft – FR-040) trong src/frontend/src/features/ai-planner/hooks/useAiDraft.ts (làm T049 xanh)
- [x] T054 [US2] *(xong: guard chạy trong hook đăng ký của trang, nên đóng trang cũng bỏ draft; 030 `aiPlannerEntry` thêm `overlay` và `AiPlannerPageContext { reload, reportNetworkError }`)* Cài `useLeaveGuard` (`beforeunload` + `useBlocker`, xử lý 401/offline) trong src/frontend/src/features/ai-planner/hooks/useLeaveGuard.ts (làm T050 xanh)
- [x] T055 [US2] *(xong: 401 → bỏ draft, về `/login` giữ tuần; mất mạng → bỏ draft, 030 hiện thông báo offline; lỗi khác hiện trong thanh nháp)* Thêm nút Xác nhận / Tạo lại / Bỏ vào `DraftBar` và điều hướng sang flow import sau khi xác nhận trong src/frontend/src/features/ai-planner/components/DraftBar.tsx (làm T051 xanh) ⛓ D (route `/shopping-list/import`)

**Checkpoint**: US1 + US2 chạy độc lập; quickstart A10–A14.

---

## Phase 5: User Story 3 - Never show unsafe or non-existent dishes (Priority: P1)

**Goal**: Mọi pick sai bị loại trước khi người dùng thấy, ô tương ứng thành "Chọn món"; kết quả sai số ô hoặc JSON hỏng thì retry một lần.

**Independent Test**: AI trả 1 công thức không tồn tại, 1 ARCHIVED, 1 chứa dị ứng → 3 ô trống "Chọn món", 3 công thức đó không xuất hiện ở đâu (quickstart A5).

### Tests for User Story 3 ⚠️ (viết trước, phải FAIL)

- [x] T056 [P] [US3] Unit test `DraftValidatorTest` – loại id không thuộc candidate, id không tồn tại (US3-1), id không còn PUBLISHED (US3-1), id vi phạm dị ứng/loại trừ/kiểu ăn khi kiểm tra lại (US3-2); trùng công thức giữ lần đầu theo ngày → bữa (FR-011); thiếu ô, thừa ô, ô không được yêu cầu, JSON hỏng → `RETRY`; đếm `removedPicks` đúng trong src/backend/src/test/java/com/wikicook/aiplanner/service/DraftValidatorTest.java
- [x] T057 [P] [US3] *(xong)* Unit test `GenerationServiceRetryTest` – lần 1 `RETRY` → gọi LLM lần 2 kèm tin nhắn sửa lỗi; lần 2 hợp lệ → `AI_DRAFT`; chỉ retry khi còn ≥ 15 s; `chooseSlots` và `removedPicks` có trong response (US3-1, US3-2, US3-4) trong src/backend/src/test/java/com/wikicook/aiplanner/service/GenerationServiceRetryTest.java
- [x] T058 [P] [US3] *(xong, đổi so với mô tả: file nằm ở `controller/DraftSafetyIT.java` vì đi qua HTTP; xanh ngay lần chạy đầu vì `DraftValidator`/T061 đã cài; thêm kiểm tra không có lần retry)* Integration test `DraftSafetyIT` (Testcontainers + `FakeLlmClient`) – chèn 3 pick xấu → 3 ô trong `chooseSlots`, không công thức nào trong 3 công thức đó có trong `items` (SC-003, NFR-004); `ai_requests.removed_picks = 3` (FR-032) trong src/backend/src/test/java/com/wikicook/aiplanner/service/DraftSafetyIT.java
- [x] T059 [P] [US3] *(xong: test qua trang thật; nhãn đếm theo W-AI03 là "{n} ô cần bạn chọn"; thêm kiểm tra món chọn được lưu `MANUAL` với khẩu phần của draft)* Test `ChooseSlot.test.tsx` – ô "Chọn món" hiện nhãn; bấm mở `RecipePicker` của 030 cho đúng ô (US3-3); `DraftBar` báo "{n} ô cần bạn tự chọn" (US3-4) trong src/frontend/src/features/ai-planner/__tests__/ChooseSlot.test.tsx

### Implementation for User Story 3

- [x] T060 [US3] Cài `DraftValidator` (parse JSON, so tập ô, kiểm tra candidate, đọc lại trạng thái + `DietRuleSql`, khử trùng) trong src/backend/src/main/java/com/wikicook/aiplanner/service/DraftValidator.java (làm T056 xanh)
- [x] T061 [US3] *(xong cùng T042; `DraftSafetyIT` của T058 xanh)* Gắn `DraftValidator` và retry một lần (ngân sách thời gian) vào `GenerationService` trong src/backend/src/main/java/com/wikicook/aiplanner/service/GenerationService.java (làm T057, T058 xanh)
- [x] T062 [US3] *(xong: chọn món và đếm ô đã chạy từ T053; chỉ sửa ô "Chọn món" của 030 theo W-AI03 (`wk-slot--needs`, "Không đủ món phù hợp cho bữa này" + nút "Chọn món"))* Hiển thị ô "Chọn món" qua `draftItems` của 030 và thông báo số ô trong `DraftBar`; chọn món cho ô đó cập nhật draft trong src/frontend/src/features/ai-planner/components/DraftBar.tsx và hooks/useAiDraft.ts (làm T059 xanh) ⛓ 030 (T047, T102)

**Checkpoint**: MVP (US1 + US2 + US3) hoàn chỉnh: tạo → kiểm tra → xác nhận an toàn; quickstart A1–A5, A10–A14.

---

## Phase 6: User Story 4 - Not enough suitable recipes (Priority: P2)

**Goal**: Khi số công thức hợp lệ của một bữa ít hơn số ô của bữa đó, không tạo bản nháp, báo rõ và gợi ý nới ràng buộc; không tính lượt.

**Independent Test**: Ràng buộc chỉ khớp ít công thức hơn số ô → thông báo kèm gợi ý, lượt còn lại không đổi (quickstart A15).

### Tests for User Story 4 ⚠️ (viết trước, phải FAIL)

- [x] T063 [P] [US4] *(xong: các case nằm trong `GenerationServiceTest` (`fewerEligibleRecipes…`, `notEnoughSuggests…`))* Unit test `GenerationServiceNotEnoughTest` – bữa nào có số hợp lệ < số ô của bữa đó → `NotEnoughRecipesException` (US4-1), kể cả khi số hợp lệ > 0 (edge case); `suggestions`: `INCREASE_MAX_COOK_TIME` khi có thời gian tối đa, `REMOVE_PREFERRED_CUISINES` khi có ẩm thực ưa thích, `SELECT_FEWER_SLOTS` luôn có (US4-2, FR-024); không gọi LLM, `finish(NOT_ENOUGH, calledLlm = false)`, không tính lượt (US4-3) trong src/backend/src/test/java/com/wikicook/aiplanner/service/GenerationServiceNotEnoughTest.java
- [x] T064 [P] [US4] *(xong: `maxCookTime = 15` để bữa sáng có vài món (> 0, < 7); kiểm tra dòng `NOT_ENOUGH`, `counted = false`, không gọi LLM; xanh ngay vì T066 đã cài)* Integration test `NotEnoughRecipesIT` – 422 `NOT_ENOUGH_RECIPES` với `eligibleCount`, `requestedSlots`, `suggestions`; `remaining` không đổi trong src/backend/src/test/java/com/wikicook/aiplanner/controller/NotEnoughRecipesIT.java
- [x] T065 [P] [US4] *(xong: test component và test 422 trong dialog (quay lại giữ ngày, kiểu ăn, thời gian); 422 thiếu chi tiết vẫn hiện)* Test `NotEnoughRecipesMessage.test.tsx` – hiện lý do và từng gợi ý bằng tiếng Việt, nút quay lại dialog giữ ràng buộc trong src/frontend/src/features/ai-planner/__tests__/NotEnoughRecipesMessage.test.tsx

### Implementation for User Story 4

- [x] T066 [US4] *(xong cùng T042)* Thêm kiểm tra số hợp lệ theo bữa (sau bước lọc, trước truy hồi) và dựng `suggestions` trong src/backend/src/main/java/com/wikicook/aiplanner/service/GenerationService.java (làm T063, T064 xanh)
- [x] T067 [US4] *(xong, đổi so với mô tả: theo W-AI06 thay form trong dialog bằng `wk-state` + danh sách gợi ý + "Nới điều kiện"; bỏ nút "Dùng {n} món, phần còn lại tự chọn" của mockup vì API trả 422 không kèm bản nháp; câu mô tả ghi "Với các điều kiện đã chọn" thay vì liệt kê tên điều kiện; đọc chi tiết bằng `lib/problem.ts`)* Cài `NotEnoughRecipesMessage` và hiển thị trong `AiGenerateDialog` khi nhận 422 trong src/frontend/src/features/ai-planner/components/NotEnoughRecipesMessage.tsx (làm T065 xanh)

**Checkpoint**: US4 chạy độc lập; quickstart A15.

---

## Phase 7: User Story 5 - Fair use limit (Priority: P2)

**Goal**: 5 lượt được tính trong 60 phút trượt, hiện lượt còn lại và thời điểm có lượt mới; chỉ bản nháp AI được tính; một người chỉ chạy một lượt cùng lúc.

**Independent Test**: 5 lượt thành công trong một giờ → lượt 6 bị từ chối kèm thời điểm; lỗi AI không trừ lượt (quickstart A16).

### Tests for User Story 5 ⚠️ (viết trước, phải FAIL)

- [x] T068 [P] [US5] *(xong: `MutableClock` qua `AiPlannerItBeans` dùng chung với T058/T064; lượt AUTO (LLM lỗi) và `NOT_ENOUGH` không tính; lượt 6 không ghi dòng, không gọi LLM; quá giờ và hủy đã có trong `GenerationServiceFallbackTest`, hủy qua HTTP để T077; xanh ngay vì T071 đã cài)* Integration test `RateLimitIT` (`FakeLlmClient`, `Clock` điều khiển được) – `GET …/options` trả `remaining` (US5-1); 5 lượt `AI_DRAFT` (kể cả "Tạo lại") → lượt 6 trả 429 `RATE_LIMITED` với `nextAvailableAt` và `Retry-After` (US5-2, US5-3, SC-007); lượt lỗi, quá giờ, bị hủy, `NOT_ENOUGH`, bản nháp `AUTO` không làm giảm `remaining` (US5-4, FR-026); sau 60 phút từ lượt cũ nhất lại có lượt trong src/backend/src/test/java/com/wikicook/aiplanner/controller/RateLimitIT.java
- [x] T069 [P] [US5] *(xong: thêm 7 test cho danh sách "vừa xong", `markConfirmed`, `takeRefundable`)* Unit test `InFlightGenerationsTest` – người dùng đã có một lượt đang chạy → lượt thứ hai ném `GenerationInProgressException`; lượt kết thúc (thành công/lỗi/hủy) thì không còn chặn lượt mới, nhưng được giữ 10 phút trong danh sách "vừa xong" (`requestId`, dòng `ai_requests`, cờ đã confirm) rồi tự xóa trong src/backend/src/test/java/com/wikicook/aiplanner/service/InFlightGenerationsTest.java
- [x] T070 [P] [US5] *(xong)* Test `AiGenerateDialog.limit.test.tsx` – `remaining = 0` → "Tạo" bị tắt, hiện giờ có lượt mới (US5-2); nhận 429 khi bấm → cập nhật cùng trạng thái đó trong src/frontend/src/features/ai-planner/__tests__/AiGenerateDialog.limit.test.tsx

### Implementation for User Story 5

- [x] T071 [US5] *(xong: không cần sửa code, `RateLimitIT` xanh với phần đã cài)* Kiểm tra `AiQuotaService.userAllowance` trước khi `reserve` và ném `RateLimitedException` (kèm `nextAvailableAt`); trả `remaining`/`nextAvailableAt` trong `DraftResponse` trong src/backend/src/main/java/com/wikicook/aiplanner/service/GenerationService.java (làm T068 xanh)
- [x] T072 [US5] *(xong, đổi so với mô tả: không giữ `Future` vì lượt tạo chạy đồng bộ, hủy qua `CancellationToken`; `Running.finished(row, outcome)` ghi kết quả, `close()` đưa vào danh sách "vừa xong" 10 phút (dọn khi truy cập); `markConfirmed(userId, requestId)` gọi từ `ConfirmService`; `takeRefundable` cho T082)* Cài `InFlightGenerations` (`ConcurrentHashMap<userId, InFlight(requestId, Future, CancellationToken)>` + danh sách "vừa xong" giữ 10 phút theo research R9, `markConfirmed(requestId)` gọi từ `ConfirmService`) và dùng trong `GenerationService` trong src/backend/src/main/java/com/wikicook/aiplanner/service/InFlightGenerations.java (làm T069 xanh)
- [x] T073 [US5] *(xong, đổi so với mô tả: theo W-AI07, hết lượt thì dialog thay form bằng `LimitReachedMessage` (giờ mở lại theo giờ Việt Nam, "Về thực đơn"), nên nút "Tạo" không hiện thay vì bị tắt; 429 chuyển về cùng trạng thái; 2026-11-10: dialog render qua portal ra `document.body`, vì mở từ tuần trống của 030 thì nó nằm trong `wk-state` và bị kế thừa chữ căn giữa, `p` tối đa 36ch)* Hiển thị lượt còn lại / giờ có lượt mới và xử lý 429 trong `AiGenerateDialog` trong src/frontend/src/features/ai-planner/components/AiGenerateDialog.tsx (làm T070 xanh)

**Checkpoint**: US5 chạy độc lập; quickstart A16.

---

## Phase 8: User Story 6 - AI unavailable: backup draft without AI (Priority: P2)

**Goal**: AI lỗi, quá 60 s, trả kết quả không dùng được hai lần hoặc hết hạn mức ngày → bản nháp tự động ≤ 2 s, nhãn "Auto", không tính lượt; người dùng hủy được khi đang chờ.

**Independent Test**: Tắt AI (`mode=offline`) → trong 2 s có bản nháp "Tạo tự động, không dùng AI", mọi món qua hard rule, không trùng, lượt còn lại không đổi (quickstart A6–A9, A17).

### Tests for User Story 6 ⚠️ (viết trước, phải FAIL)

- [x] T074 [P] [US6] Unit test `BackupPlannerTest` – kết quả tất định với cùng đầu vào; chỉ chọn món hợp bữa; không trùng công thức; ẩm thực ưa thích được ưu tiên; món dùng lại nguyên liệu được cộng điểm; phạt cùng danh mục với ngày trước; hết candidate của bữa → ô vào `chooseSlots` (US6-5); 21 ô × 90 candidate chạy < 50 ms trong src/backend/src/test/java/com/wikicook/aiplanner/service/BackupPlannerTest.java
- [x] T075 [P] [US6] *(xong)* Unit test `GenerationServiceFallbackTest` – LLM ném lỗi → `AUTO_DRAFT`, `notice = AUTO_NO_AI`, món `source = AUTO` (US6-1, US6-3); hai lần `RETRY` → fallback (US3-5, FR-014); quá ngân sách 60 s → `TIMEOUT` + bản nháp AUTO (US6-2, FR-023); hết hạn mức ngày → không gọi LLM, `QUOTA_CAP`, `notice = AI_DAILY_CAP` (FR-025a, edge case); không lượt nào trong số này được tính (US6-4); bước lọc cũng lỗi → `BackupUnavailableException` (US6-6) trong src/backend/src/test/java/com/wikicook/aiplanner/service/GenerationServiceFallbackTest.java
- [x] T076 [P] [US6] *(xong 2026-11-10: xanh ngay lần đầu vì `OfflineLlmClient` + đường xếp hạng không vector của `CandidateService` và fallback của T080/T081 đã có; dùng client offline thật, không fake. Chạy tay A7 lộ lỗi `called_llm = true` ở chế độ offline (làm hết hạn mức ngày); đã thêm assertion `called_llm = false` (đỏ) rồi sửa `GenerationService` bỏ qua LLM khi `mode = offline`, `reason = OFFLINE`)* Integration test `OfflineModeIT` (SC-002a) – `wikicook.ai.mode=offline`, tuần trống 21 ô: thời gian response ≤ 2 s, 0 món vi phạm hard rule (đối chiếu `EligibleRecipeQuery`), 0 công thức trùng, `remaining` không đổi trong src/backend/src/test/java/com/wikicook/aiplanner/controller/OfflineModeIT.java
- [x] T077 [P] [US6] *(xong 2026-11-10: đỏ trước (404), xanh sau T082; lượt đang chạy bị hủy thì `POST` trả `409 GENERATION_CANCELLED`, chốt cùng sinh viên, đã thêm vào openapi.yaml và research R9/R16)* Integration test `CancelGenerationIT` – `FakeLlmClient` ngủ 30 s; `DELETE /api/v1/ai-planner/generations/{requestId}` → request generate kết thúc, `CancellationToken` của LLM đã bị hủy, `outcome = CANCELLED`, không tính lượt (US1-4, US5-4); lượt đã xong với `AI_DRAFT`, chưa confirm, trong 10 phút → `DELETE` đổi thành `CANCELLED`, `counted = false`, `called_llm` vẫn `true`, `remaining` tăng lại (edge case mất mạng); đã confirm hoặc quá 10 phút → 204 nhưng vẫn tính lượt; `requestId` của người khác → không đổi gì; `DELETE` id không tồn tại → 204 trong src/backend/src/test/java/com/wikicook/aiplanner/controller/CancelGenerationIT.java
- [x] T078 [P] [US6] *(xong 2026-11-10: đỏ trước (không có `DELETE`), xanh sau T083; test qua `AiGenerateDialog` vì hủy nằm ở đó. Dialog bị 030 gỡ khi offline nên `requestId` giữ ở module `lib/lostGenerations.ts` (bộ nhớ), không trong dialog; thông báo offline do `useOnlineStatus` của 030 hiện khi có event `offline`. Thêm trường hợp lỗi mạng khi chờ → gọi `cancel`)* Test `GenerationProgress.cancel.test.tsx` – bấm hủy → `AbortController.abort()` + gọi `cancel`, quay lại dialog; mất mạng khi đang tạo → hiện thông báo offline của 030, giữ `requestId` trong bộ nhớ; khi có `online` event → gọi `cancel(requestId)` đúng một lần, không ghi `localStorage`/`sessionStorage` (edge case "không tính lượt") trong src/frontend/src/features/ai-planner/__tests__/GenerationProgress.cancel.test.tsx
- [x] T079 [P] [US6] *(xong 2026-11-10: xanh ngay lần đầu, `DraftBar`, nhãn "Auto" của `toDraftItems` và thông báo 503 trong dialog đã có từ US1/US5)* Test `DraftBar.auto.test.tsx` – `mode = AUTO` hiện "Tạo tự động, không dùng AI" và nhãn "Auto" trên món (US6-3); `AI_DAILY_CAP` hiện "AI đã hết lượt hôm nay"; 503 `BACKUP_UNAVAILABLE` → thông báo gợi ý thử lại sau hoặc tự lên kế hoạch, tuần không đổi (US6-6) trong src/frontend/src/features/ai-planner/__tests__/DraftBar.auto.test.tsx

### Implementation for User Story 6

- [x] T080 [US6] Cài `BackupPlanner` (greedy có điểm theo research R8) trong src/backend/src/main/java/com/wikicook/aiplanner/service/BackupPlanner.java (làm T074 xanh)
- [x] T081 [US6] *(xong: ngân sách 60 s, retry hỏng/LLM lỗi → `AUTO_DRAFT`, quá giờ → `TIMEOUT`, hết hạn mức ngày → `QUOTA_CAP` không gọi LLM; T076 xanh 2026-11-10, hủy ở T082)* Thay nhánh lỗi tạm của T042 bằng fallback: ngân sách 60 s cho cả lượt, hết hạn mức ngày → fallback không gọi LLM, ghi đúng `outcome`/`called_llm` trong src/backend/src/main/java/com/wikicook/aiplanner/service/GenerationService.java (làm T075, T076 xanh)
- [x] T082 [US6] *(xong: `InFlightGenerations.cancelRunning` hủy token của lượt đang chạy, `GenerationService.cancel` hoàn lượt qua `takeRefundable`; `GenerationService` gặp token đã hủy thì không chạy dự phòng, ghi `CANCELLED` với `called_llm` theo thực tế, reason `USER_CANCELLED`, ném `GenerationCancelledException`)* Thêm endpoint `DELETE /api/v1/ai-planner/generations/{requestId}` gọi `InFlightGenerations.cancel` (chỉ hủy lượt của chính người gọi; lượt "vừa xong" `AI_DRAFT` chưa confirm → `AiQuotaService.finish(…, CANCELLED, …, "CLIENT_LOST")`) trong src/backend/src/main/java/com/wikicook/aiplanner/controller/AiPlannerController.java (làm T077 xanh)
- [x] T083 [US6] *(xong: `cancel()`, gỡ dialog lúc đang chờ và lỗi `NETWORK` đều gọi `cancelGeneration`; event `offline` lúc đang chờ → `cancelWhenOnline`, gửi đúng một lần ở event `online`; phần `DraftBar` không phải sửa; thêm mã `GENERATION_CANCELLED` vào type và strings)* Nối hủy (`AbortController` + `cancel`) vào `GenerationProgress`, gọi `cancel` khi có mạng lại sau khi mất mạng lúc đang tạo, hiển thị notice AUTO/AI_DAILY_CAP và lỗi `BACKUP_UNAVAILABLE` trong `DraftBar` trong src/frontend/src/features/ai-planner/components/GenerationProgress.tsx và DraftBar.tsx (làm T078, T079 xanh)

**Checkpoint**: US6 chạy độc lập; quickstart A6–A9, A17.

---

## Phase 9: User Story 7 - Swap a dish and get suggestions for one slot (Priority: P2)

**Goal**: Bản nháp kèm sẵn món thay thế đã xếp hạng cho từng ô (nút ↻ "Đổi", tức thì, không gọi server); picker của 030 hiện "Gợi ý cho bạn" theo khẩu vị và tuần đang mở. Không gọi LLM hay embedding API, không tính lượt (research R15).

**Independent Test**: Tạo bản nháp, bấm "Đổi" ở thứ Hai sáng → 3 món sáng hiện ngay, chọn một món → thay với khẩu phần của draft, không tốn lượt. Hồ sơ dị ứng tôm, ưa món Việt; thứ Hai sáng đã có "Phở bò"; mở picker từ thứ Ba sáng → ≤ 3 s hiện ≤ 5 món sáng, không tôm, không "Phở bò", món Việt đứng trước; mở 10 lần không tốn lượt (quickstart A18–A20).

### Tests for User Story 7 ⚠️ (viết trước, phải FAIL)

- [x] T084a [P] [US7] *(xong 2026-11-10: 14 test, đỏ trước vì chưa có class)* Unit test `SlotRerankerTest` (dữ liệu viết tay, không DB; FR-034, FR-041) – món thuộc ẩm thực ưa thích luôn đứng trước món khác (Clarification 2026-10-29 câu 1); món `nearDup` (cùng danh mục hoặc trùng ≥ 2 nguyên liệu chính với `avoid`, trùng ≥ 2 nguyên liệu chính với món trong `W`, cùng danh mục với món cùng ngày / ngày liền kề) xếp sau món khác kiểu cùng tầng dù `taste` cao hơn (US7-8, US7-14); chọn hai lượt: lượt 1 khác danh mục, lượt 2 cho trùng danh mục nhưng không trùng ≥ 2 nguyên liệu chính – bữa sáng chỉ có 3 danh mục vẫn ra đủ 5 món; không bao giờ có hai món trùng ≥ 2 nguyên liệu chính (US7-8, FR-034); `nearDup` theo danh mục chỉ xét món cùng ngày / ngày liền kề, theo nguyên liệu chính thì xét cả tuần (vd. "Phở bò" thứ Hai, ô thứ Sáu: món nước khác chỉ trùng 1 nguyên liệu không bị đẩy xuống); `taste` = cosine với vector khẩu vị khi có, ngược lại là điểm đánh giá đã làm trơn (món 5★/1 lượt xếp sau 4.6★/200 lượt); `reuse` chỉ phá thế gần hòa, không đẩy được món `nearDup` lên và không tính món `avoid`; món chưa có embedding vẫn được xét; cùng đầu vào → cùng kết quả, hòa điểm theo `recipe_id`; thiếu món → trả số có được (US7-6) trong src/backend/src/test/java/com/wikicook/aiplanner/service/SlotRerankerTest.java
- [x] T084b [P] [US7] *(xong 2026-11-10: 5 test; thêm 2 case vào `GenerationServiceTest` (có alternatives, builder lỗi vẫn ra bản nháp), 1 case vào `GenerationServiceFallbackTest` (bản AUTO), `OfflineModeIT` kiểm 21 ô có alternatives hợp lệ; thay `verifyNoInteractions(embeddingClient)` bằng `never().embed/embedBatch` vì cần đọc tên model. Sửa cùng ngày: món thay thế lấy từ tập hợp lệ của bữa qua `RerankFeatureQuery.pool` (mỗi bữa một truy vấn, thêm test `onePoolPerMealFromTheEligibleRecipesWithoutTheTakenOnes`) thay vì candidate của lượt tạo, vì chạy thật thì 5 món thay thế bữa sáng đều là cháo; `pool` không có khẩu vị xen kẽ danh mục (`RerankFeatureQueryIT` thêm 1 test); xem research R15)* Unit test `DraftAlternativesBuilderTest` (FR-039, US7-10/12/14) – mỗi ô đã điền và mỗi ô "Chọn món" có ≤ `alternatives-per-slot` món cùng bữa, lấy từ candidate của chính lượt tạo (nên đúng ràng buộc của lần tạo); không chứa món đang có trong draft hay đã lên lịch; `avoid` = món ở ô (null với ô "Chọn món"); bản nháp dự phòng (`AUTO`) cũng có; vector khẩu vị đọc một lần cho cả lượt; `verifyNoInteractions(llmClient, embeddingClient)` trong src/backend/src/test/java/com/wikicook/aiplanner/service/DraftAlternativesBuilderTest.java
- [x] T084 [P] [US7] *(xong 2026-11-10: 12 test, đỏ vì chưa có class rồi xanh; món đã lên lịch lấy qua `GenerationOptionsService.plannedItems` thay cho `plannedRecipeIds` vì cần ngày để xếp hạng; ràng buộc lưu không đọc được → hồ sơ; LLM được kiểm bằng `verifyNoInteractions`, embedding bằng `never().embed/embedBatch`, `ai_requests` bằng `never().reserve/finish`)* Unit test `SuggestionServiceTest` – tối đa 5 món, đều hợp bữa của ô (US7-1); không vi phạm hard rule, không trùng món đã lên lịch (mock `MealPlanWriteFacade.plannedRecipeIds`) hay `exclude` (US7-2); có `requestId` của chính người dùng → lọc theo `ai_requests.constraints` của lượt đó, `requestId` của người khác hoặc không có → hồ sơ đã lưu (US7-12, FR-040); `replacing` → truyền làm `avoid` (FR-041); vector khẩu vị lấy từ `TasteProfileQuery` (mock), rỗng → xếp theo điểm đánh giá (US7-13); `reason` "Món sáng · Việt Nam · 20 phút", thêm "· dùng chung … với Thứ …" chỉ với món khác `avoid` (US7-3, FR-035); ít hơn 5 → trả số có, không có → rỗng (US7-6); `verifyNoInteractions(llmClient, embeddingClient)` và không ghi `ai_requests` (FR-033, FR-036) trong src/backend/src/test/java/com/wikicook/aiplanner/service/SuggestionServiceTest.java
- [x] T085 [P] [US7] *(xong 2026-11-10: 7 test, đỏ 7/7 trước khi có endpoint. Khác mô tả: `TasteProfileQuery` test trả thẳng vector khẩu vị thay vì danh sách món đã lưu (việc tính trung bình thuộc `JdbcTasteProfileQuery`, chờ T085a); "DB chậm" giả bằng `TasteProfileQuery` ngủ 3,5 s; ca `offline` đặt trong `OfflineModeIT` để dùng chung context offline; thêm ca `exclude` > 21 → 400 `VALIDATION_ERROR`)* Integration test `SuggestionsIT` (seed `recipe_embeddings` bằng vector viết tay qua `RecipeEmbeddingFixtures`, `TasteProfileQuery` test trả danh sách món "đã lưu" cố định – research R17) – 200 đúng schema; truy vấn DB chậm > 2,5 s → 503 `SUGGESTIONS_UNAVAILABLE` (US7-7); `wikicook.ai.mode=offline` vẫn có gợi ý vì không gọi provider (FR-033, FR-037); người dùng đã hết 5 lượt/giờ vẫn nhận gợi ý (US7-5); seed tuần có "Phở bò" thứ Hai sáng + profile thích món Việt → mở thứ Ba sáng: món Việt trước, món gần giống xếp sau món khác kiểu, có `sharedIngredientName`/`sharedWithDay` khi dùng chung nguyên liệu (US7-3, US7-8, FR-034, FR-035); có món đã lưu → món gần nó lên đầu trong tầng (US7-13); `requestId` với `maxCookTimeMinutes = 20` → không món nào > 20 phút (US7-12); `replacing` = "Phở bò" → món cùng kiểu xếp sau (US7-14) trong src/backend/src/test/java/com/wikicook/aiplanner/controller/SuggestionsIT.java
- [ ] T085a *(đối soát 13/12/2026, SCRUM-126: hết bị chặn: `V501__community.sql` (`reviews`) và `V502__collections.sql` (`collections`, `collection_recipes`) đã có trên main. Còn đăng ký `JdbcTasteProfileQuery` làm bean thay `EmptyTasteProfileQuery` và viết IT; hiện US7 vẫn chạy với hồ sơ khẩu vị rỗng.)* [P] [US7] *(chờ ⛓ A (080), E (070): chưa có migration `collection_recipes`, `reviews`; bật `JdbcTasteProfileQuery` làm bean khi viết test này)* Integration test `TasteProfileQueryIT` – lấy tối đa `taste-history` món gần nhất trong `collection_recipes` của người dùng hoặc `reviews` `rating >= 4`, `status = 'VISIBLE'`; bỏ món không còn dòng `recipe_embeddings`; vector trả về có độ dài 1; không có món nào → rỗng trong src/backend/src/test/java/com/wikicook/aiplanner/repository/TasteProfileQueryIT.java ⛓ A (080), E (070) – cần migration hai bảng
- [x] T086 [P] [US7] *(xong 2026-11-10: 7 test, đỏ vì chưa có component rồi xanh; quá 3 s thử bằng prop `timeoutMs` nhỏ; ca "mở từ draft" render `DraftLayer` thật; thêm 1 test vào `register.test.tsx` cho picker của ô đã lưu (gợi ý được thêm với `source = AI`))* Test `SlotSuggestions.test.tsx` – render phía trên kết quả của picker (US7-1); mỗi món có lý do ngắn và danh sách có disclaimer dạng ngắn (US7-3); chọn món → thêm như lựa chọn picker với `source = AI` (US7-4, FR-038); quá 3 s hoặc 503 → ẩn, không báo lỗi (US7-7); rỗng → "Chưa có gợi ý phù hợp" (US7-6); mở từ draft → truyền `exclude` (id món trong draft), `requestId` và `replacing`, món chọn lấy khẩu phần của draft (US7-12, FR-040); gõ từ khóa → danh sách ẩn và không gọi API, xóa từ khóa → hiện lại (US7-9, FR-037) trong src/frontend/src/features/ai-planner/__tests__/SlotSuggestions.test.tsx
- [x] T086a [P] [US7] *(xong 2026-11-10: 6 + 3 test, đỏ rồi xanh. Khác mô tả: không có nút ↻ riêng trên thẻ món, vì mockup AI-03/AI-09 không có và thẻ món của 030 đã mở menu khi bấm. "Đổi" mở từ mục "Đổi món" trong menu của món AI/AUTO và từ nút "Chọn món"; món người dùng tự chọn, hoặc bữa không có `alternatives`, đi thẳng vào picker. "Không có request" kiểm bằng `server.events` của msw và `fetch` spy)* Test `SwapPopover.test.tsx` + `useAiDraft.swap.test.ts` (msw khẳng định không có request nào khi bấm "Đổi"; SC-010) – nút ↻ có trên mỗi món và mỗi ô "Chọn món" của draft; hiện 3 món đầu của `alternatives` chưa nằm trong draft (US7-10); bấm lại → 3 món sau; hết → chỉ còn "Tìm món khác…" mở picker (US7-11); chọn → thay trong state, giữ khẩu phần của draft, nhãn "AI" (hoặc "Auto" với bản nháp dự phòng), lượt còn lại không đổi (US7-10); vẫn chạy khi mất mạng; popup có disclaimer dạng ngắn (FR-039); món người dùng tự xếp không có nút ↻ trong src/frontend/src/features/ai-planner/__tests__/SwapPopover.test.tsx và __tests__/useAiDraft.swap.test.ts

### Implementation for User Story 7

- [x] T087a [P] [US7] *(xong; lệch so với mô tả: reranker nhận record riêng `RankedRecipe` (rating, review count, embedding) thay cho mở rộng `Candidate`, chốt cùng sinh viên 2026-11-10; kết quả cuối sắp lại theo khóa xếp hạng sau hai lượt chọn; `reuse` và `sharedIngredientName`/`sharedWithDay` tính trên tuần trừ món đang bị thay, ngày gần ô nhất. Sửa 2026-11-10 khi chạy tay A18: lượt 2 thành các vòng chia đều theo danh mục, thêm 1 test)* Cài `SlotReranker` thuần Java theo research R15 (`similar`, `nearDup`, `taste`, `reuse`; khóa `tier` → `nearDup` → `taste + w·reuse` → `recipe_id`; chọn hai lượt (khác danh mục, rồi không trùng ≥ 2 nguyên liệu chính); tham số từ `wikicook.ai.suggestions.*`) trong src/backend/src/main/java/com/wikicook/aiplanner/service/SlotReranker.java (làm T084a xanh)
- [x] T087c [P] [US7] *(xong 2026-11-10: `TasteProfileQuery` + bean `EmptyTasteProfileQuery` trả rỗng; `JdbcTasteProfileQuery` viết sẵn, chưa là bean, chưa có test vì chưa có bảng; kèm `RerankFeatureQuery` (đặc trưng cho `RankedRecipe` + pool gợi ý theo vector khẩu vị hoặc điểm làm trơn, phần đuôi chưa có embedding) và `RerankFeatureQueryIT`)* Tạo interface `TasteProfileQuery` (`Optional<float[]> tasteVector(userId)`) và cài JDBC theo research R15 (trung bình + chuẩn hóa L2); trước khi 070/080 có migration, bean mặc định trả rỗng trong src/backend/src/main/java/com/wikicook/aiplanner/repository/TasteProfileQuery.java (làm T085a xanh khi có bảng) ⛓ A (080), E (070)
- [x] T087b [US7] *(xong: một lần đọc `RerankFeatureQuery` và một lần `TasteProfileQuery` cho cả lượt; `W` = draft ∪ `MealPlanWriteFacade.plannedItems` (mới, 030 integration 2.2); builder lỗi → `alternatives` rỗng + log warn; pool rộng từ tập hợp lệ, xem T084b)* Cài `DraftAlternativesBuilder` và gọi nó ở cuối đường AI (T042) và đường dự phòng (T081); thêm `alternatives` (`SlotAlternatives { day, meal, options[] }`) vào `DraftResponse` (T038) trong src/backend/src/main/java/com/wikicook/aiplanner/service/DraftAlternativesBuilder.java (làm T084b xanh)
- [x] T087 [US7] *(xong 2026-11-10. Bước đầu: `V305` thêm `ai_requests.request_id`, `GenerationService` ghi `requestId` lúc `reserve`, `AiQuotaService.constraintsOf(userId, requestId)` chỉ tìm trong dòng của chính người dùng, test trong `AiQuotaServiceIT`. `W` chỉ gồm món đã lên lịch vì `exclude` không mang ngày; món của bản nháp chỉ bị loại khỏi gợi ý. Timeout chạy trên virtual thread, quá hạn thì hủy và trả 503)* Cài `SuggestionService` (ràng buộc từ `ai_requests.constraints` khi `requestId` thuộc người dùng, ngược lại từ hồ sơ; tập hợp lệ của bữa trừ món đã lên lịch và `exclude`; lấy rộng `pool-size` món trong DB theo vector khẩu vị hoặc điểm đánh giá + phần đuôi chưa có embedding; gọi `SlotReranker` với `avoid` = `replacing`; `reason` + `sharedIngredientName`/`sharedWithDay`; timeout 2,5 s) trong src/backend/src/main/java/com/wikicook/aiplanner/service/SuggestionService.java (làm T084 xanh) ⛓ 030 (T100)
- [x] T088 [US7] *(xong 2026-11-10: `exclude` dạng `1,2,3`, `@Size(max = 21)`)* Thêm endpoint `GET /api/v1/ai-planner/weeks/{weekStart}/suggestions` (`day`, `meal`, `exclude` tối đa 21 id, `requestId` và `replacing` tùy chọn) trong src/backend/src/main/java/com/wikicook/aiplanner/controller/AiPlannerController.java (làm T085 xanh)
- [x] T089 [US7] *(xong 2026-11-10: `suggestionsSlot` của `RecipePicker` (030) thành render prop `({ pick, busy })` đúng như 030 integration.md ghi, chỉ render khi ô tìm kiếm trống; `onPick(recipe, source?)`; `aiPlannerEntry.registerAiPlannerSuggestions` để trang 030 đặt gợi ý vào picker của ô đã lưu, có bản nháp thì gửi kèm `exclude`/`requestId` của nó)* Cài `SlotSuggestions` (ẩn khi ô tìm kiếm của picker có từ khóa; mở từ draft thì gửi `requestId`, `replacing` và dùng khẩu phần của draft) và đăng ký vào `suggestionsSlot` của `RecipePicker` trong `register.ts` trong src/frontend/src/features/ai-planner/components/SlotSuggestions.tsx và register.ts (làm T086 xanh) ⛓ 030 (T047)
- [x] T089a [US7] *(xong 2026-11-10: thêm `useAiDraft.swap` và `alternativesFor`; `place` nhận `source` để gợi ý trong picker của draft có nhãn AI; `SwapPopover` theo AI-09, 3 món mỗi trang, tiêu đề "Đổi món · Sáng T2")* Thêm type `SlotAlternatives`/`AlternativeOption` (T026), hàm `swap(slot, recipeId)` vào `useAiDraft` và component `SwapPopover` (nút ↻ trên món `AI`/`AUTO` và ô "Chọn món" qua `draftItems` của 030, disclaimer dạng ngắn) trong src/frontend/src/features/ai-planner/components/SwapPopover.tsx và hooks/useAiDraft.ts (làm T086a xanh) ⛓ 030 (T102)

**Checkpoint**: US7 chạy độc lập; quickstart A18–A20 (gồm A18a – A18d).

---

## Phase 10: User Story 8 - Keep the AI's recipe choices up to date (Priority: P3)

**Goal**: Công thức mới/sửa được AI dùng trong ≤ 24 h; công thức bị archive không bao giờ xuất hiện; lỗi embedding không chặn publish.

**Independent Test**: Publish công thức mới, chạy job đối soát, tạo với ràng buộc chỉ món đó hợp → được chọn; archive → không bao giờ được chọn nữa (quickstart A21, A22).

### Tests for User Story 8 ⚠️ (viết trước, phải FAIL)

- [x] T090 [P] [US8] Unit test `EmbeddingTextBuilderTest` – văn bản gồm tên, danh mục, ẩm thực, bữa, tổng thời gian, tên nguyên liệu; `content_hash` (SHA-256, 64 ký tự hex) ổn định với cùng nội dung, đổi khi nguyên liệu đổi trong src/backend/src/test/java/com/wikicook/aiplanner/embedding/EmbeddingTextBuilderTest.java
- [ ] T091 *(đối soát 13/12/2026, SCRUM-126: một phần: `RecipeEmbeddingEventListenerTest` (unit, gọi thẳng handler) và `EmbeddingReconcileJobIT`. Chưa có IT đi qua commit thật của transaction publish.)* [P] [US8] *(chờ: 4 event của 060 chưa có)* Integration test `RecipeEmbeddingSyncIT` – sau commit `RecipePublishedEvent` → có dòng embedding (US8-1); cùng hash và model → không gọi `EmbeddingClient`; `RecipeRevisionApprovedEvent` đổi nội dung → cập nhật (US8-2); `RecipeArchivedEvent` → xóa dòng; `EmbeddingClient` lỗi → transaction publish vẫn commit, không có dòng embedding (US8-4, FR-031) trong src/backend/src/test/java/com/wikicook/aiplanner/embedding/RecipeEmbeddingSyncIT.java ⛓ B
- [x] T092 [P] [US8] Integration test `EmbeddingReconcileJobIT` – tạo embedding cho công thức PUBLISHED thiếu dòng, lệch `content_hash` hoặc lệch `model`; xóa dòng của công thức không còn PUBLISHED; xử lý theo lô 50; xóa dòng `ai_requests` `MEAL_PLANNER` cũ hơn 90 ngày trong src/backend/src/test/java/com/wikicook/aiplanner/embedding/EmbeddingReconcileJobIT.java
- [ ] T093 *(đối soát 13/12/2026, SCRUM-126: một phần: `DraftSafetyIT` (LLM chọn món ARCHIVED thì món bị loại khỏi draft, T058) và `CandidateQueryIT#recipesWithoutEmbeddingAreAddedAtTheEnd` (US8-1). Chưa thử món ARCHIVED còn dòng `recipe_embeddings`: món ARCHIVED trong `RecipeSeed` không có embedding.)* [P] [US8] *(chờ: cần `GenerationService`/`CandidateQuery` của US1)* Integration test `ArchivedRecipeNeverChosenIT` – công thức đã ARCHIVED nhưng còn dòng embedding không bao giờ có trong draft, kể cả khi `FakeLlmClient` chọn nó (US8-3, FR-030); công thức mới PUBLISHED chưa có embedding vẫn được chọn qua phần đuôi candidate (US8-1) trong src/backend/src/test/java/com/wikicook/aiplanner/service/ArchivedRecipeNeverChosenIT.java

### Implementation for User Story 8

- [x] T094 [P] [US8] Cài `EmbeddingTextBuilder` trong src/backend/src/main/java/com/wikicook/aiplanner/embedding/EmbeddingTextBuilder.java (làm T090 xanh)
- [ ] T095 *(đối soát 13/12/2026, SCRUM-126: một phần: đã cài với tên `embedding/RecipeEmbeddingEventListener` (AFTER_COMMIT, `@Async` trên `aiTaskExecutor`) cho `RecipePublishedEvent`, `RecipeRevisionApprovedEvent`, `RecipeArchivedEvent`. `RecipesImportedEvent` không có trong code (nạp bằng `tools/angingon-scraper/import.sql`); `EmbeddingReconcileJob` (T096) bù phần này.)* [US8] *(chờ: 4 event của 060 chưa có; job đối soát T096 đã bù cho tới khi có event)* Cài `RecipeEmbeddingSync` nghe `RecipePublishedEvent`, `RecipeRevisionApprovedEvent`, `RecipeArchivedEvent`, `RecipesImportedEvent` bằng `@TransactionalEventListener(phase = AFTER_COMMIT)` + `@Async("aiTaskExecutor")`, nuốt và log lỗi (không có key/nội dung) trong src/backend/src/main/java/com/wikicook/aiplanner/embedding/RecipeEmbeddingSync.java (làm T091 xanh) ⛓ B (B publish 4 event theo contracts/integration.md mục 2; trước đó test dùng event tự publish)
- [x] T096 [US8] *(xong: thêm `reconcile-limit` để giới hạn số món mỗi lần chạy và `batch-pause` cấu hình được; lỗi provider dừng lượt chạy, lần sau làm tiếp; dọn `ai_requests` qua `AiRequestRepository.deleteOlderThan`)* Cài `EmbeddingReconcileJob` (`@Scheduled(cron = "0 0 3 * * *", zone = "Asia/Ho_Chi_Minh")`, lô 50, nghỉ giữa lô, cờ `wikicook.ai.embedding.reconcile-on-startup`) và dọn `ai_requests` > 90 ngày trong src/backend/src/main/java/com/wikicook/aiplanner/embedding/EmbeddingReconcileJob.java (làm T092, T093 xanh)

**Checkpoint**: Mọi user story chạy độc lập; quickstart A21, A22.

---

## Phase 11: Polish & Cross-Cutting Concerns

**Purpose**: Chất lượng với LLM thật, bảo mật, hiệu năng, truy vết, tài liệu

- [ ] T097 *(đối soát 13/12/2026, SCRUM-126: chưa chạy: cần key và chế độ `live`. Người làm: Dự, cùng nhóm.)* [P] Đánh giá 20 lượt tạo với `WIKICOOK_AI_MODE=live` trên bộ seed đầy đủ: tỉ lệ ô được điền (SC-004 ≥ 90%), thời gian (NFR-001: 90% ≤ 30 s), số pick bị loại; chạy quickstart A18a – A18d với embedding thật và ghi nhận xét về món thay thế / gợi ý (có hợp khẩu vị, có đa dạng không); ghi vào docs/test/031-ai-planner-evaluation.md ⛓ Nhóm (cần key và provider đã chốt)
- [ ] T098 *(đối soát 13/12/2026, SCRUM-126: chưa chạy.)* [P] Kiểm tra bảo mật theo quickstart mục 5 (không có request trình duyệt → provider, không có key trong `src/frontend/dist`, `ai_requests.constraints` và log không có email/tên) và ghi vào docs/test/031-ai-planner-security.md (NFR-002, NFR-003)
- [ ] T099 *(đối soát 13/12/2026, SCRUM-126: chưa có: `src/backend/perf/` chỉ có `meal-planner.k6.js` của 030.)* [P] Viết script k6: `GET …/suggestions` p90 ≤ 3 s (SC-008) và `POST …/generations` ở `mode=mock` dưới 20 VU, trong src/backend/perf/ai-planner.k6.js
- [x] T100 *(đối soát 13/12/2026, SCRUM-126: chạy `tools/openapi-compare/compare.mjs` với `/v3/api-docs` của stack Compose `main @ 2249b29`: 5/5 thao tác của contract có trong code, "no difference", không có route `/ai-planner` thừa. Contract 030 cũng không lệch: 9/9.)* [P] So sánh OpenAPI do springdoc sinh với specs/031-ai-weekly-meal-planner/contracts/openapi.yaml, sửa chỗ lệch
- [ ] T101 *(một phần, 2026-11-10: A6, A7, A17 chạy tay đạt; A8, A9 đạt qua test tự động – xem docs/test/031-ai-planner-acceptance.md)* Chạy quickstart A1–A24 (specs/031-ai-weekly-meal-planner/quickstart.md) và ghi kết quả vào docs/test/031-ai-planner-acceptance.md
- [ ] T102 *(đối soát 13/12/2026, SCRUM-126: chưa có file ma trận truy vết.)* [P] Lập ma trận truy vết acceptance scenario (US1-1 … US8-4) và edge case → test trong docs/test/031-ai-planner-traceability.md (SC-009)
- [ ] T103 *(đối soát 13/12/2026, SCRUM-126: code đã tách `V302__ai_requests_embeddings.sql` / `V303__recipe_nutrition.sql`. `full-schema.md` trên main vẫn ghi `V302__ai.sql`; PR #162 (SCRUM-110, Hiển) viết lại mục này. Đóng khi #162 được merge.)* [P] Cập nhật docs/analysis-and-design/database/full-schema.md mục 7 (tách `V302__ai_requests_embeddings.sql` / `V303__recipe_nutrition.sql`) sau khi nhóm đồng ý (research R18)
- [x] T104 *(đối soát 13/12/2026, SCRUM-126: đã chép `specs/031-ai-weekly-meal-planner` sang `src/specs/031-ai-weekly-meal-planner`; `diff -r` không còn khác biệt.)* [P] Đồng bộ specs/031-ai-weekly-meal-planner sang src/specs/031-ai-weekly-meal-planner theo src/README.md mục 5

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: cần skeleton Build v0.5.
- **Foundational (Phase 2)**: sau Setup – CHẶN mọi story. T007 dùng `AbstractPostgresIT` (030 T004); T015 cần `V202` (recipes) và `V301` (meal plans).
- **US1 (Phase 3)**: sau Foundational và các điểm nối 030 bên dưới.
- **US2, US3 (Phase 4, 5)**: sau US1; độc lập với nhau (US2 thêm confirm/sửa draft, US3 thêm validator). Cùng sửa `GenerationService.java`/`useAiDraft.ts` nên làm tuần tự nếu một người.
- **US4, US5 (Phase 6, 7)**: sau US1; độc lập với nhau.
- **US6 (Phase 8)**: sau US3 (fallback thay nhánh "hai lần RETRY") và US5 (`InFlightGenerations` cho hủy).
- **US7 (Phase 9)**: chỉ cần Foundational + `CandidateService` (T040); có thể làm song song với US2–US6.
- **US8 (Phase 10)**: chỉ cần Foundational; có thể làm sớm để có embedding thật cho demo.
- **Polish (Phase 11)**: sau các story muốn giao.

### Phụ thuộc vào spec 030

| 031 task | Cần từ 030 | Ghi chú |
|---|---|---|
| T007, T009 … (mọi IT) | 030 T004 `AbstractPostgresIT` | |
| T028, T039 | 030 T020 `DietaryProfilePort`, 030 T019 `WeekCalendar` | |
| T039, T047, T048, T052, T087 | 030 T100 `MealPlanWriteFacade` | Có thể mock interface trong unit test trước khi 030 T100 xong |
| T046, T062, T089a | 030 T102 `WeekGrid`/`DayView` `draftItems` + `onDraftChange` | Nút ↻ "Đổi" gắn vào món/ô của draft |
| T046 | 030 T075 registry `aiPlannerEntry` | |
| T062, T089 | 030 T047 `RecipePicker` `suggestionsSlot` | |
| T021 | 030 T041 | 030 nên chuyển sang dùng `DietRuleSql` để hai bên một luật |

### Bổ sung 2026-11-02: AI điền cả mâm (spec Clarifications 2026-11-02, FR-007a)

Spec 030 đổi sang tối đa 4 món mỗi bữa. Chữ ký `MealPlanWriteFacade` giữ nguyên; `emptySlots` nay là
các bữa chưa có món, `saveDraft` giữ thứ tự món của cùng một bữa (030 contracts/integration.md 2.2).
Các task dưới đây làm cùng 030 Phase 10, chưa làm bây giờ.

- [ ] T105 *(đối soát 13/12/2026, SCRUM-126: chưa làm: chưa có phân vai món trong code (FR-007a).)* Chốt cách phân vai món (canh / món mặn / món rau) trong plan.md và research.md: đề xuất dùng
  `recipes.category_id` ("Món canh" → canh; "Món kho", "Món chiên", "Món nướng", "Món hấp", "Món từ gà",
  "Món từ bò" → mặn; "Món xào", "Món gỏi - salad", "Món cuốn - trộn" có nguyên liệu chính là rau → rau),
  cần mình duyệt danh sách
- [ ] T106 *(đối soát 13/12/2026, SCRUM-126: chưa làm, chờ T105.)* Test trước rồi sửa `CandidateQuery`, `PlanAssembler`, prompt LLM và `BackupDraftService` để mỗi
  bữa trưa/tối có canh + mặn + rau, bữa sáng 1 món; vai thiếu món phù hợp → bỏ vai đó và đánh dấu
  "Choose a dish" (FR-007a)
- [ ] T107 *(đối soát 13/12/2026, SCRUM-126: chưa làm, chờ T105. `ConfirmService` đã trả `skippedOccupied` cho một món mỗi bữa.)* Test trước rồi sửa draft trên lưới tuần (030 `WeekGrid` `draftItems`) và `ConfirmService`
  cho nhiều món mỗi bữa; bữa đã có món lúc xác nhận → bỏ cả nhóm, đếm vào `skippedOccupied` (FR-019)
- [x] T108 *(không cần nữa: 030 T100 đã cài `MealPlanWriteService` theo nghĩa mới, dev stub bị xóa)* Sửa `InMemoryMealPlanFacade` (dev stub) theo nghĩa mới của `emptySlots`/`saveDraft`

### Bổ sung 2026-11-10: tăng đa dạng của bản nháp

Bản nháp hay lặp lại: mỗi bữa chỉ có một vector truy vấn nên top-k gần như cố định, thứ tự món trong
prompt cố định, "Tạo lại" và tuần trước không được tính tới. Mọi thay đổi dưới đây đều "mềm": không đổi
luật cứng, không làm phát sinh `NOT_ENOUGH_RECIPES` mới.

- [x] T110 [P] *(xong: 4 test `RepeatAvoiderTest`, 2 case trong `GenerationServiceTest`)* Unit test `RepeatAvoiderTest` và thêm case vào `GenerationServiceTest` – món cần tránh
  (`avoidRecipeIds` của request ∪ món đã lên lịch tuần này ∪ tuần trước) bị bỏ khỏi danh sách hợp lệ của
  bữa khi phần còn lại ≥ 2 × số ô của bữa; ít hơn thì giữ nguyên; kiểm tra "không đủ món" vẫn chạy trên
  danh sách đầy đủ
- [x] T111 [P] *(xong: 6 test `CandidateDiversifierTest`, 2 test `CandidateServiceTest`; sửa `CandidateQueryIT` cho hành vi mới (k món lấy từ 2k món gần nhất, món gần nhất vẫn đứng đầu; thứ tự SQL kiểm thẳng ở `CandidateQuery.bySql`))* Unit test `CandidateDiversifierTest` và `CandidateServiceTest` – lấy 2k món gần nhất rồi chọn
  k món, phạt món cùng danh mục hoặc cùng nguyên liệu đầu tiên với món đã chọn; giữ thứ tự gần khi không
  trùng; tất định
- [x] T112 [P] *(xong)* Thêm case vào `PromptBuilderTest` (thứ tự món trong prompt xáo theo seed, cùng seed cùng thứ
  tự, đủ món) và `BackupPlannerTest` (phạt trùng nguyên liệu đầu tiên với ngày trước; hòa điểm thì seed
  quyết định trong cùng nhóm hạng)
- [x] T113 [P] *(xong: thêm vào test "Tạo lại" của `DraftBar.confirm.test.tsx`)* Test frontend – "Tạo lại" gửi `avoidRecipeIds` là các món của bản nháp đang có
- [x] T114 *(xong: phạt 3 điểm cho mỗi món đã chọn cùng danh mục hoặc cùng nguyên liệu đầu tiên; `BackupPlanner` phạt −2 khi trùng nguyên liệu đầu tiên với ngày trước, hòa điểm trong nhóm 5 hạng thì seed quyết định; seed = các bit của `requestId`; món đã lên lịch đọc qua `GenerationOptionsService.plannedRecipeIds` (030 `MealPlanWriteFacade`); temperature giữ 0.4, để T097 đo rồi mới đổi)* Cài `RepeatAvoider`, `CandidateDiversifier`, seed theo `requestId` cho prompt và `BackupPlanner`;
  thêm `avoidRecipeIds` (tùy chọn, tối đa 84) vào `GenerateRequest` và contracts/openapi.yaml (làm T110 – T112 xanh)
- [x] T115 *(xong)* Gửi `avoidRecipeIds` khi "Tạo lại" trong `AiGenerateDialog`/`DraftLayer` (làm T113 xanh)

### Bổ sung 2026-12-27: bớt lặp món (SCRUM-97)

- [x] T116 [P] Chia đều candidate theo danh mục, bốc theo seed, cả khi embedding lỗi (`CandidateQuery`,
  `CandidateDiversifier`, research R5; thay cách phạt điểm của T111, T114)
- [x] T117 [P] `WeekVariety` bớt lặp trong tuần cho bản nháp `AI` và `AUTO` (FR-010a, research R7a)
- [x] T118 [P] [US7] Xoay vòng "Gợi ý cho bạn" và món thay thế theo ngày, tuần, người dùng và lượt tạo
  (`RerankFeatureQuery.pools`, `SlotReranker`; FR-034a, FR-039, research R15)

### Phụ thuộc người khác (⛓) – không chặn nhờ fake/mock

| Task | Người | Tạm thời | Khi bên kia xong |
|---|---|---|---|
| T010, T011, T018, T019, T097 | Nhóm (provider/model) | `wikicook.ai.mode=mock` | Điền model thật vào cấu hình, chạy T097 |
| T091, T095 | B (060) | Test tự publish event | B publish 4 event từ `RecipeService` |
| T055 | D (040) | Route placeholder `/shopping-list/import` | D cài flow import |
| T039, T046, T048, T052, T062, T087, T089, T089a | C (030) | Mock interface / prop | Dùng cài đặt thật của 030 |
| T085a, T087c | A (080 `collection_recipes`), E (070 `reviews`) | `TasteProfileQuery` trả rỗng → gợi ý theo điểm đánh giá | Bật cài đặt JDBC, chạy T085a |

### Within Each User Story

- Test viết trước và FAIL → DTO → repository/query → service → controller → hook → component → đăng ký.

### Parallel Opportunities

- Setup: T002–T006 song song.
- Foundational: T007–T014 song song; T016, T018, T019, T023, T024, T026, T027 song song.
- Sau US1: US4, US5, US7, US8 có thể giao cho người khác nhau cùng lúc; backend và frontend của cùng story song song.

---

## Parallel Example: User Story 1

```bash
# Viết toàn bộ test US1 cùng lúc (phải FAIL):
Task: "T028 GenerationOptionsServiceTest in src/backend/src/test/java/com/wikicook/aiplanner/service/GenerationOptionsServiceTest.java"
Task: "T029 CandidateQueryIT in src/backend/src/test/java/com/wikicook/aiplanner/repository/CandidateQueryIT.java"
Task: "T030 PromptBuilderTest in src/backend/src/test/java/com/wikicook/aiplanner/service/PromptBuilderTest.java"
Task: "T033 AiGenerateDialog.test.tsx in src/frontend/src/features/ai-planner/__tests__/AiGenerateDialog.test.tsx"
Task: "T035 useAiDraft.test.ts in src/frontend/src/features/ai-planner/__tests__/useAiDraft.test.ts"
Task: "T037 AiGenerateButton.test.tsx in src/frontend/src/features/ai-planner/__tests__/AiGenerateButton.test.tsx"

# Sau đó code song song:
Task: "T038 DTO records in src/backend/src/main/java/com/wikicook/aiplanner/dto/"
Task: "T041 PromptBuilder in src/backend/src/main/java/com/wikicook/aiplanner/service/PromptBuilder.java"
Task: "T045 AiGenerateButton, AiGenerateDialog, GenerationProgress, AiDisclaimer, DraftBar in src/frontend/src/features/ai-planner/components/"
```

---

## Implementation Strategy

### MVP First (Setup + Foundational + US1 + US2 + US3)

1. Phase 1 Setup → Phase 2 Foundational (CHẶN mọi story).
2. Phase 3 US1 → **dừng và kiểm chứng** A1–A4 với `mode=mock`.
3. Phase 4 US2 → kiểm chứng A10–A14.
4. Phase 5 US3 → kiểm chứng A5. **MVP xong**: tạo → kiểm tra an toàn → xác nhận.
   Lưu ý: trong MVP, khi AI lỗi người dùng nhận 503 (nhánh tạm của T042); fallback có ở US6.

### Incremental Delivery

1. MVP → demo nội bộ với `mode=mock`.
2. US6 (fallback, hủy) ngay sau MVP – project-plan yêu cầu plan hợp lệ ≤ 2 s khi tắt LLM cho Build v0.8.
3. US5 (giới hạn lượt) + US4 (không đủ món).
4. US8 (embedding thật) + US7 (gợi ý một ô).
5. Polish trước Build v0.8: T097 với LLM thật, T098 bảo mật, T099 k6.

### Parallel Team Strategy

1. C làm Setup + Foundational (package `ai` sẽ được 090 dùng lại).
2. Sau US1: một người làm US2 + US3 (frontend draft + validator), một người làm US8 + US7 (embedding, gợi ý).
3. US6 sau US3 + US5.

---

## Notes

- [P] = file khác nhau, không phụ thuộc task chưa xong.
- Mã scenario (US1-3…) trong mô tả test dùng cho ma trận truy vết T102.
- Commit theo Conventional Commits kèm mã Jira, ví dụ `feat(aiplanner): add draft validator (SCRUM-xx)`.
- Không commit `WIKICOOK_AI_API_KEY`; CI chạy `mode=mock`.
