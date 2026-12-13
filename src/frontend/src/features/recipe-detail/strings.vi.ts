import type { Difficulty } from '../recipe-editor/types';

export const DIFFICULTY: Record<Difficulty, string> = { EASY: 'Dễ', MEDIUM: 'Vừa', HARD: 'Khó' };

export const detailText = {
  loading: 'Đang tải công thức',
  missing: 'Công thức này không còn tồn tại',
  missingHint: 'Có thể công thức đã bị gỡ hoặc đường dẫn không đúng.',
  backToExplore: 'Về Khám phá',
  loadError: 'Không tải được công thức',
  retry: 'Thử lại',
  untitled: 'Công thức chưa đặt tên',
  breadcrumb: 'Vị trí',
  explore: 'Khám phá',
  noDifficulty: 'Chưa chọn độ khó',
  noRatings: 'Chưa có đánh giá',
  startCooking: 'Bắt đầu nấu',
  equipment: 'Dụng cụ',
  steps: 'Các bước',
  noSteps: 'Công thức chưa có bước làm.',
  video: 'Video',
  reviews: 'Đánh giá',
  optional: '(tùy chọn)',
  source: 'Nguồn:',

  hours: 'giờ',
  minutes: 'phút',
  seconds: 'giây',
  photo: (title: string) => `Ảnh ${title}`,
  servings: (count: number) => `${count} phần`,
  prep: (duration: string) => `Sơ chế ${duration}`,
  cook: (duration: string) => `Nấu ${duration}`,
  videoTitle: (title: string) => `Video: ${title}`,
  stepPhoto: (step: number, index: number) => `Bước ${step} – ảnh ${index}`,
};
