export const COOKING_VI = {
  // Navigation & View
  invalidRecipe: 'Dữ liệu công thức không đầy đủ để bắt đầu nấu. Vui lòng thử lại sau.',
  micUnsupported: 'Trình duyệt không hỗ trợ nhận diện giọng nói. Bạn có thể dùng phím hoặc nút chuyển bước.',
  startCooking: 'Bắt đầu nấu',
  nextStep: 'Bước tiếp theo',
  prevStep: 'Bước trước',
  prevShort: 'Trước',
  stepCounter: (current: number, total: number) => `Bước ${current} / ${total}`,
  finishCooking: 'Hoàn thành nấu ăn',
  finishShort: 'Hoàn thành',
  cancelCooking: 'Hủy phiên nấu',
  exitCooking: 'Thoát',
  viewIngredients: 'Nguyên liệu',
  allIngredients: 'Tất cả nguyên liệu',
  stepIngredients: 'Nguyên liệu cho bước này',
  jumpToStep: 'Chuyển đến bước',
  noStepIngredients: 'Bước này không có nguyên liệu riêng.',
  stepImageAlt: (stepNumber: number) => `Ảnh minh họa bước ${stepNumber}`,

  fontScale: 'Cỡ chữ',
  fullscreen: 'Toàn màn hình',
  loading: 'Đang tải chế độ nấu...',
  back: 'Quay lại',
  retry: 'Thử lại',

  // Themes & Display
  themeLight: 'Giao diện sáng',
  themeHighContrastDark: 'Giao diện tương phản cao',
  unsupportedWakeLockNotice:
    'Màn hình có thể tự tắt. Hãy tăng thời gian chờ trong cài đặt máy.',

  // Timers
  addCustomTimer: 'Hẹn giờ',
  customTimerTitle: 'Hẹn giờ mới',
  timerLabel: 'Tên hẹn giờ',
  timerLabelPlaceholder: 'Ví dụ: Luộc mì',
  timerList: (count: number) => `Bộ đếm giờ (${count})`,
  timerPaused: 'Đang tạm dừng',
  timerHours: 'Giờ',
  timerMinutes: 'Phút',
  timerSeconds: 'Giây',
  startTimer: 'Bắt đầu',
  cancel: 'Hủy',
  pauseTimer: 'Tạm dừng',
  resumeTimer: 'Tiếp tục',
  deleteTimer: 'Xóa',
  extend1Min: '+1 phút',
  extend5Min: '+5 phút',
  timerCompleted: 'Hoàn thành',
  tapToSilence: 'Chạm hoặc nhấn Space để tắt chuông báo',
  overdueMinutes: (minutes: number) => `Đã quá hạn ${minutes} phút`,
  multipleTimersExpired: (count: number) => `${count} bộ đếm giờ đã hoàn thành!`,

  // Voice & Audio
  unrecognizedCommand: 'Không rõ khẩu lệnh',
  voiceOfflineNotice: 'Tính năng giọng nói tạm ngừng do mất kết nối mạng',
  unsupportedTtsNotice: 'Thiết bị chưa hỗ trợ giọng đọc tiếng Việt',
  micPermissionDenied: 'Vui lòng cho phép quyền truy cập micro trong cài đặt trình duyệt để sử dụng khẩu lệnh.',
  listeningActive: 'Đang lắng nghe...',
  tapToSpeak: 'Bật nhận diện giọng nói',
  stopListening: 'Dừng nhận diện',

  // Session Recovery
  resumeModalTitle: (step: number) => `Tiếp tục từ Bước ${step}?`,
  resumeModalMessage: (step: number) => `Bạn đang nấu dở ở Bước ${step}.`,
  resumeButton: 'Tiếp tục',
  startOverButton: 'Bắt đầu lại',
  conflictWarning:
    'Món này đang được nấu ở một tab khác. Hãy chỉ dùng một tab.',
  storageQuotaWarning:
    'Không thể lưu trạng thái phiên vào bộ nhớ cục bộ. Bạn vẫn có thể tiếp tục nấu, nhưng dữ liệu có thể mất nếu tải lại trang.',
  clockJumpWarning:
    'Đã phát hiện đồng hồ hệ thống thay đổi bất thường. Vui lòng kiểm tra lại thời gian thiết bị.',

  // Exit dialog
  exitDialogTitle: 'Hẹn giờ vẫn đang chạy',
  exitDialogMessage: (running: number, paused: number, expired: number) => {
    const parts: string[] = [];
    if (running > 0) parts.push(`${running} đang chạy`);
    if (paused > 0) parts.push(`${paused} tạm dừng`);
    if (expired > 0) parts.push(`${expired} đã quá hạn chưa xác nhận`);
    return `${parts.join(', ')}.`;
  },
  keepTimersButton: 'Thoát và giữ hẹn giờ',
  discardAllButton: 'Thoát và hủy hẹn giờ',

  // Floating widget
  floatingWidgetTitle: 'Bộ đếm đang chạy',
  returnToCooking: 'Nấu tiếp',

  // Completion
  completionBanner: 'Chúc mừng bạn đã hoàn thành món ăn!',
} as const;
