/**
 * Vietnamese strings repository for Recipe Search & Filtering (spec 020).
 * Principle V & NFR-003: Vietnamese is primary language, all strings centralized.
 */

import type { CalorieRange, Difficulty, DietFilter, SearchSort, TimeRange } from './types';

export const strings = {
  home: {
    title: 'Hôm nay nấu gì?',
    greeting: 'Chào bạn',
    searchPlaceholder: 'Tìm món, nguyên liệu…',
    searchAriaLabel: 'Tìm kiếm',
    featuredTitle: 'Nổi bật tuần này',
    featuredBadge: 'Nổi bật tuần này',
    featuredError: 'Không tải được món nổi bật.',
    viewAll: 'Xem tất cả',
    pauseStrip: (title: string) => `Tạm dừng dãy món ${title}`,
    resumeStrip: (title: string) => `Chạy tiếp dãy món ${title}`,
    newRecipesTitle: 'Mới đăng',
    newestError: 'Không tải được món mới đăng.',
    quickFiltersAriaLabel: 'Bộ lọc nhanh',
    quickFilters: {
      under30: 'Dưới 30 phút',
      vegetarian: 'Món chay',
      easy: 'Dễ làm',
      under500kcal: 'Dưới 500 kcal',
    },
  },

  search: {
    title: 'Kết quả',
    keywordTruncated: 'Chỉ 100 ký tự đầu tiên của từ khóa được dùng để tìm kiếm.',
    searchPlaceholder: 'Tìm món, nguyên liệu…',
    searchAriaLabel: 'Tìm kiếm',
    backAriaLabel: 'Quay lại',
    filterButton: 'Bộ lọc',
    resultsCount: (count: number, keyword?: string) =>
      keyword ? `${count} công thức cho “${keyword}”` : `${count} công thức`,
    resultsAriaLive: (count: number, keyword?: string) =>
      keyword ? `Tìm thấy ${count} công thức cho ${keyword}` : `Tìm thấy ${count} công thức`,
    clearAll: 'Xóa tất cả',
    sortLabel: 'Sắp xếp',
    sortSelectAriaLabel: 'Chọn thứ tự sắp xếp',
  },

  recipeCard: {
    timeMinutes: (minutes: number) => `${minutes} phút`,
    ratingAriaLabel: (rating: string, count: number) => `${rating} trên 5 sao (${count} đánh giá)`,
    conflictBadge: (name: string) => `Có ${name}`,
    saveRecipe: 'Lưu công thức',
    savedRecipe: 'Đã lưu',
    imageAlt: (title: string) => `Ảnh món ${title}`,
    defaultImageAlt: 'Ảnh món ăn',
  },

  difficulty: {
    EASY: 'Dễ',
    MEDIUM: 'Vừa',
    HARD: 'Khó',
  } as Record<Difficulty, string>,

  timeRange: {
    LE15: 'Dưới 15 phút',
    LE30: 'Dưới 30 phút',
    LE60: 'Dưới 60 phút',
    GT60: 'Trên 60 phút',
  } as Record<TimeRange, string>,

  /** 090 US6-1: bands of the AI estimate per serving. */
  calorieRange: {
    UNDER_300: 'Dưới 300 kcal',
    FROM_300_TO_500: '300–500 kcal',
    FROM_500_TO_800: '500–800 kcal',
    OVER_800: 'Trên 800 kcal',
  } as Record<CalorieRange, string>,

  diet: {
    VEGETARIAN: 'Món chay',
    VEGAN: 'Thuần chay',
    PESCATARIAN: 'Chay có cá',
  } as Record<DietFilter, string>,

  sort: {
    RELEVANCE: 'Liên quan',
    NEWEST: 'Mới nhất',
    TOP_RATED: 'Đánh giá cao',
    QUICKEST: 'Nấu nhanh nhất',
  } as Record<SearchSort, string>,

  filters: {
    title: 'Bộ lọc',
    close: 'Đóng bộ lọc',
    chosen: 'đang chọn',
    timeGroup: 'Thời gian',
    cuisineGroup: 'Ẩm thực',
    difficultyGroup: 'Độ khó',
    categoryGroup: 'Phân loại',
    methodGroup: 'Cách chế biến',
    dietGroup: 'Chế độ ăn',
    /** FR-016: the figures are an AI estimate; recipes without one are left out while a band is picked. */
    calorieGroup: 'Calo mỗi phần · AI ước tính',
    reset: 'Đặt lại',
    showMore: (count: number) => `Xem thêm ${count}`,
    showLess: 'Thu gọn',
    applyButton: (count: number) => `Hiện ${count} kết quả`,
    removeChipAriaLabel: (label: string) => `Bỏ lọc ${label}`,
  },

  dietary: {
    hiddenNotice: (count: number) => `Đã ẩn ${count} món theo hồ sơ ăn uống`,
    showForThisSearch: 'Hiện cho lần tìm này',
    showingHiddenTitle: (count: number) => `Đang hiện ${count} món không hợp hồ sơ`,
    showingHiddenSubtitle: 'Chỉ áp dụng cho lần tìm này. Tìm mới sẽ ẩn lại.',
    allHiddenTitle: (count: number) => `Cả ${count} món đều bị ẩn`,
    allHiddenDescription: (keyword: string) =>
      `Mọi kết quả cho “${keyword}” chứa những thứ có trong hồ sơ ăn uống của bạn.`,
    editProfile: 'Sửa hồ sơ ăn uống',
  },

  emptyState: {
    noResultsTitle: (keyword: string) => `Không tìm thấy “${keyword}”`,
    suggestions: 'Thử kiểm tra chính tả, bỏ bộ lọc cuối cùng hoặc dùng từ ngắn hơn.',
    clearLastFilter: (label: string) => `Bỏ lọc “${label}”`,
    clearAllFilters: 'Xóa tất cả bộ lọc',
    tryQuick: 'Thử nhanh',
  },

  errorState: {
    title: 'Không tải được kết quả',
    subtitle: 'Từ khóa và bộ lọc vẫn được giữ nguyên.',
    retry: 'Thử lại',
  },

  loadingState: {
    loading: 'Đang tải…',
  },

  pagination: {
    previous: 'Trang trước',
    next: 'Trang sau',
    pageAriaLabel: (page: number) => `Trang ${page}`,
    currentPageAriaLabel: (page: number) => `Trang hiện tại, trang ${page}`,
  },
};
