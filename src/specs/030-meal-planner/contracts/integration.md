# Contracts nội bộ – Meal Planner (030)

Các interface Java giữa module `mealplan` và module khác trong cùng ứng dụng Spring Boot. Đây
là chữ ký đề xuất để các bên cùng duyệt; tên package có thể đổi khi Tech Lead chốt layout
(research R1).

## 1. Port mà 030 cần (module khác cài đặt)

Đặt tại `com.wikicook.mealplan.port`. Khi module chủ chưa có, 030 dùng bean mặc định
(`@ConditionalOnMissingBean`) trả giá trị rỗng/`null` để vẫn chạy được (research R7).

```java
/** Cài bởi module hồ sơ (spec 011, A). */
public interface DietaryProfilePort {
    PlannerProfile findByUserId(long userId);
}
public record PlannerProfile(
    Integer householdSize,            // null → dùng servings của công thức (FR-012)
    DietType dietType,                // NONE | VEGETARIAN | VEGAN | PESCATARIAN
    Integer maxCookTimeMinutes,       // null = không giới hạn
    Set<Long> allergenIds,
    Set<Long> excludedIngredientIds,
    Set<Long> preferredCuisineIds) {}

/** Cài bởi module bộ sưu tập (spec 080, A). */
public interface CollectionRecipePort {
    /** Mọi recipe id người dùng đã lưu trong bất kỳ bộ sưu tập nào. */
    Set<Long> savedRecipeIds(long userId);
}

/** Cài bởi module công thức (spec 060, B). */
public interface RecipeSummaryPort {
    Map<Long, RecipeSummary> findByIds(Collection<Long> recipeIds);
}
public record RecipeSummary(
    long id, String title, String coverImageUrl, Integer totalTimeMinutes,
    Integer servings, RecipeStatus status, boolean snack, DietType dietType) {}

/** Cài bởi module dinh dưỡng (spec 090, C). */
public interface DayNutritionPort {
    /** Key: ngày trong tuần → danh sách recipe id của các món trong ngày đó. */
    Map<DayOfWeek, DayNutrition> totals(Map<DayOfWeek, List<Long>> recipeIdsByDay);
}
public record DayNutrition(int kcalPerPerson, int includedDishes, int missingDishes) {}
```

## 2. Interface mà 030 cung cấp

### 2.1. Cho Shopping List (spec 040, D)

```java
/** com.wikicook.mealplan.api */
public interface MealPlanShoppingFacade {
    /** Món khả dụng của tuần + số món "không còn khả dụng" bị bỏ qua (FR-024, FR-025). */
    ShoppingHandoff getHandoff(long userId, LocalDate weekStart);
}
public record ShoppingHandoff(LocalDate weekStart, List<HandoffItem> items, int skippedUnavailable) {}
public record HandoffItem(long mealPlanItemId, long recipeId, int servings, DayOfWeek day, Meal meal) {}
```

Luồng UI: nút "Tạo shopping list" gọi `GET /api/v1/meal-plans/{weekStart}/shopping-handoff`.
Nếu `skippedUnavailable > 0` hiện thông báo số món bị bỏ qua, rồi điều hướng tới route import của
040: `/shopping-list/import?weekStart={weekStart}` (D chốt tên route). 040 gọi
`MealPlanShoppingFacade` phía server để dựng preview và câu hỏi gộp/tạo mới (040 FR-004).
`mealPlanItemId` dùng cho cột `shopping_list_item_sources.meal_plan_item_id` (full-schema câu hỏi 8).

*(2026-11-02)* Spec 040 đang có `shoppinglist.port.MealPlanHandoffPort.getMealPlanForShoppingList(userId,
mealPlanId)` (trả kèm nguyên liệu), chưa có cài đặt. 030 giữ facade theo `weekStart` ở trên và không trả
`mealPlanId` cho frontend; phía 040 đổi port sang `weekStart` và viết adapter ghép `MealPlanShoppingFacade`
với `RecipeDetailPort` của 040 để lấy nguyên liệu và khẩu phần gốc.

### 2.2. Cho AI Weekly Meal Planner (spec 031, C) *(sửa 2026-11-02: nhiều món mỗi bữa)*

031 điền **cả mâm** cho những bữa còn trống: bữa sáng 1 món; trưa và tối gồm canh, món mặn và món
rau (cơm mặc định, không lưu thành món). Chữ ký giữ nguyên để 031 không phải đổi code gọi; nghĩa của
"ô" nay là một bữa `(day, meal)`.

```java
public interface MealPlanWriteFacade {
    /** Bữa chưa có món nào của tuần (031 chỉ điền bữa trống, 031 FR-007). */
    Set<SlotKey> emptySlots(long userId, LocalDate weekStart);

    /** Id công thức đã có trong tuần, không trùng (để gợi ý loại món đã xếp, 031 FR-034). */
    Set<Long> plannedRecipeIds(long userId, LocalDate weekStart);

    /**
     * Mọi món có công thức của tuần kèm ngày và bữa, theo ngày, bữa, thứ tự trong bữa; công thức xếp
     * hai lần thì có hai dòng (031 FR-034, FR-035: món cùng ngày / ngày liền kề, ngày dùng chung
     * nguyên liệu). Thêm 2026-11-10.
     */
    List<PlannedItem> plannedItems(long userId, LocalDate weekStart);

    /**
     * Lưu nhiều món một lần trong một transaction (031 FR-018, FR-019). Các món cùng (day, meal)
     * giữ thứ tự trong danh sách làm thứ tự trong bữa; mỗi bữa tối đa 4 món (món thứ 5 trở đi bị
     * bỏ). Bỏ qua cả nhóm món của một bữa nếu bữa đó đã có món (đếm vào skippedOccupied), và món có
     * công thức không còn PUBLISHED (skippedUnavailable).
     */
    BatchSaveResult saveDraft(long userId, LocalDate weekStart, List<DraftItem> items);
}
public record SlotKey(DayOfWeek day, Meal meal) {}
public record PlannedItem(DayOfWeek day, Meal meal, long recipeId) {}
public record DraftItem(DayOfWeek day, Meal meal, long recipeId, Integer servings, ItemSource source) {}
public record BatchSaveResult(int saved, int skippedOccupied, int skippedUnavailable) {}
```

Item do 031 tạo dùng cùng bảng, cùng DTO `PlanItem`; chỉ khác `source` (`AI` / `AUTO`), nên
mọi thao tác của 030 áp dụng y hệt (FR-030).

## 3. Frontend – điểm nối với spec khác

| Điểm | Hướng | Mô tả |
|---|---|---|
| Nút "Tạo bằng AI" (FR-022) | 030 → 031 | Registry `aiPlannerEntry`: 031 đăng ký `AiGenerateButton({ weekStart })`. Nút tự gọi `GET …/options` để bật, tắt kèm gợi ý, hoặc ẩn, rồi mở dialog ràng buộc của 031. 030 đặt nút vào `EmptyWeekState` khi tuần rỗng, và vào `WeekHeader` khi tuần đã có món (031 FR-001); khi 031 chưa có thì nút ẩn (FR-031). |
| "Gợi ý cho bạn" (FR-007c) | 030 ← 031 | `RecipePicker` nhận prop `suggestionsSlot` (render prop `({ pick, busy })`) để 031 chèn danh sách gợi ý; chỉ render khi ô tìm kiếm trống (031 FR-037); `pick(recipe, 'AI')` đi qua `onPick(recipe, source)` như kết quả của picker. Trang lấy slot qua `aiPlannerSuggestionsSlot(...)`, 031 đăng ký bằng `registerAiPlannerSuggestions`; không có thì không hiện. |
| Draft của 031 | 030 ← 031 | `WeekGrid` nhận `draftItems` và `onDraftChange` để hiển thị/sửa bản nháp trên cùng lịch (031 FR-017). |
| Nút "Thêm vào meal plan" (FR-008) | 060 → 030 | Trang chi tiết công thức nhúng `<AddToPlanButton recipeId>` của 030. |
