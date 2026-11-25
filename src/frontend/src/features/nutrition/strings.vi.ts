import type { AdminStatus, AttemptOutcome, AttemptTrigger, DietLabel, FailureReason } from './types';

/**
 * Every Vietnamese text of the nutrition module (T021, NFR-007), worded as in screens NU-02, NU-03 and NU-05. The
 * disclaimer and "Chưa có số liệu dinh dưỡng" are fixed by the spec (FR-016, US1-4): do not reword them.
 */
export const vi = {
  /** FR-016: shown in every state of the block and next to every calorie figure. */
  disclaimer: 'Số liệu dinh dưỡng do AI ước tính, chỉ mang tính tham khảo',
  /** Short form next to a calorie figure in cards and the planner. */
  disclaimerShort: 'AI ước tính',

  blockTitle: 'Dinh dưỡng',
  /** Badge next to every AI figure or label. */
  aiBadge: 'AI',
  perServing: (servings: number) => `Mỗi phần · ${servings} phần`,
  kcal: 'kcal',
  gram: 'g',
  protein: 'Đạm',
  carbs: 'Tinh bột',
  fat: 'Chất béo',

  calculating: 'Đang tính số liệu dinh dưỡng…',
  noData: 'Chưa có số liệu dinh dưỡng',
  lowConfidence: 'Độ tin cậy thấp',
  lowConfidenceDetail: (names: string[]) => `Không tính các nguyên liệu “vừa ăn”: ${names.join(', ')}`,
  optionalExcluded: 'Không tính: nguyên liệu tùy chọn',

  allergenTitle: 'Chất gây dị ứng',
  allergenSource: 'Theo danh mục nguyên liệu đã kiểm tra, không phải AI.',
  /** US4-2, worded as contracts/openapi.yaml and quickstart N10: never "allergen-free". */
  noAllergens: 'Không có chất gây dị ứng nào được ghi trong danh mục nguyên liệu',
  inMyProfile: 'Có trong hồ sơ dị ứng của bạn',

  aiLabelsTitle: 'Gợi ý của AI',
  aiLabelsNote: 'AI gợi ý, không dùng để lọc an toàn.',
  dietLabel: {
    GLUTEN_FREE: 'Không gluten',
    DAIRY_FREE: 'Không sữa',
    NUT_FREE: 'Không các loại hạt',
    LOW_SODIUM: 'Ít muối',
    VEGETARIAN: 'Chay',
    VEGAN: 'Thuần chay',
  } satisfies Record<DietLabel, string>,

  /** Dev-only preview route `/dev/nutrition/:recipeId` (T043), until the 060 recipe page embeds the blocks. */
  devPreviewTitle: (recipeId: number) => `Xem thử dinh dưỡng · công thức #${recipeId}`,
  devPreviewInvalid: 'Mã công thức không hợp lệ',

  /** Planner and search totals (030, 020). */
  missingDishes: (n: number) => `${n} món chưa có số liệu`,

  admin: {
    title: 'Ước tính dinh dưỡng',
    status: {
      NO_DATA: 'Chưa có',
      CALCULATING: 'Đang tính',
      AVAILABLE: 'Có số liệu',
      LOW_CONFIDENCE: 'Độ tin cậy thấp',
      FAILED: 'Thất bại',
      HIDDEN: 'Đã ẩn',
    } satisfies Record<AdminStatus, string>,
    reason: {
      AI_ERROR: 'AI không phản hồi',
      TIMEOUT: 'Quá thời gian 60 giây',
      MALFORMED: 'Kết quả AI sai định dạng',
      NEGATIVE: 'Có giá trị âm',
      OUT_OF_RANGE: 'Vượt ngưỡng hợp lý',
      MACRO_MISMATCH: 'Calo lệch macro > 20%',
      USAGE_CAP: 'Hết hạn mức ngày',
      NOTHING_TO_ESTIMATE: 'Không có nguyên liệu nào có định lượng',
      NO_SERVINGS: 'Công thức chưa có số khẩu phần',
      INTERRUPTED: 'Bị gián đoạn khi khởi động lại',
      QUEUE_FULL: 'Hàng đợi đã đầy',
      STALE: 'Công thức đã đổi trong lúc tính',
    } satisfies Record<FailureReason, string>,
    outcome: {
      SUCCESS: 'Thành công',
      REJECTED: 'Bị từ chối',
      TIMEOUT: 'Quá thời gian',
      QUOTA_CAP: 'Hết hạn mức',
      FAILED: 'Thất bại',
    } satisfies Record<AttemptOutcome, string>,
    trigger: {
      APPROVAL: 'Duyệt công thức',
      REVISION: 'Duyệt bản sửa',
      IMPORT: 'Nhập dữ liệu',
      ADMIN_RECALC: 'Quản trị tính lại',
    } satisfies Record<AttemptTrigger, string>,
  },
};
