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
  perServing: 'Dinh dưỡng mỗi phần',
  servings: (servings: number) => `${servings} phần`,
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
  /** The list could not be loaded: never read as "no allergens". */
  allergensUnavailable: 'Không kiểm tra được chất gây dị ứng của món này. Hãy tự kiểm tra từng nguyên liệu.',
  inMyProfile: 'Có trong hồ sơ dị ứng của bạn',
  allergenDialog: {
    title: 'Món này có chất bạn dị ứng',
    body: (dish: string) => `“${dish}” có chất nằm trong hồ sơ dị ứng của bạn`,
    back: 'Quay lại',
    continue: 'Vẫn xem món này',
  },
  allergenCheck: {
    conflict: (names: string) => `Lưu ý: món này có chất bạn dị ứng: ${names}`,
    ingredients: (list: string) => `Nguyên liệu: ${list}`,
  },

  /** The only caveat next to the labels (US4-3): keep "AI" and "tham khảo". */
  aiLabelsTitle: 'Chế độ ăn (AI gợi ý, chỉ tham khảo)',
  dietLabel: {
    GLUTEN_FREE: 'Không gluten',
    DAIRY_FREE: 'Không sữa',
    NUT_FREE: 'Không các loại hạt',
    LOW_SODIUM: 'Ít muối',
    VEGETARIAN: 'Chay',
    VEGAN: 'Thuần chay',
  } satisfies Record<DietLabel, string>,

  /** Planner and search totals (030, 020). */
  missingDishes: (n: number) => `${n} món chưa có số liệu`,

  admin: {
    title: 'Ước tính dinh dưỡng',
    page: {
      subtitle: 'Xem trạng thái ước tính của công thức đã đăng, tính lại hoặc ẩn số liệu sai.',
      statusFilter: 'Trạng thái',
      allStatuses: 'Tất cả',
      search: 'Tìm theo tên món',
      columns: { title: 'Công thức', status: 'Trạng thái', kcal: 'Calo/khẩu phần', lastAttempt: 'Lần thử gần nhất', actions: 'Thao tác' },
      loading: 'Đang tải…',
      empty: 'Không có công thức nào khớp bộ lọc.',
      loadError: 'Không tải được danh sách. Vui lòng thử lại.',
      forbidden: 'Chỉ quản trị viên mới xem được trang này.',
      queued: 'Đang trong hàng đợi',
      recalculate: 'Tính lại',
      hide: 'Ẩn',
      unhide: 'Bỏ ẩn',
      history: 'Lịch sử',
      alreadyQueued: 'Công thức này đã có trong hàng đợi.',
      notPublished: 'Công thức không còn ở trạng thái đã đăng.',
      actionError: 'Không thực hiện được thao tác. Vui lòng thử lại.',
      hideTitle: 'Ẩn số liệu dinh dưỡng',
      hideHint: 'Số liệu sẽ không hiện ở trang công thức, bộ lọc calo và thực đơn.',
      hideReason: 'Lý do (bắt buộc, tối đa 300 ký tự)',
      confirmHide: 'Ẩn số liệu',
      cancel: 'Hủy',
      close: 'Đóng',
      historyTitle: (title: string) => `Lịch sử ước tính – ${title}`,
      historyEmpty: 'Chưa có lượt ước tính nào trong 30 ngày qua.',
      system: 'Hệ thống',
      prev: 'Trang trước',
      next: 'Trang sau',
      pagination: 'Phân trang',
      pageOf: (page: number, pages: number) => `Trang ${page}/${pages}`,
    },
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
