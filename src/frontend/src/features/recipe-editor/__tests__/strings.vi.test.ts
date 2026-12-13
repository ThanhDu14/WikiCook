import { describe, expect, it } from 'vitest';
import { editorText, issueMessage, stepNames } from '../strings.vi';
import { minutesLabel, timerLabel } from '../../recipe-detail/lib/format';

describe('060 Vietnamese copy', () => {
  it('labels the six steps in wizard order and formats a local save time', () => {
    expect(stepNames).toEqual(['Thông tin chung', 'Nguyên liệu', 'Dụng cụ', 'Các bước', 'Video', 'Xem lại']);
    expect(editorText.savedAt(new Date(2026, 11, 13, 9, 5))).toBe('Đã lưu lúc 09:05');
    expect(editorText.propose('Hành lá')).toBe('Đề xuất “Hành lá” là nguyên liệu mới');
  });

  it.each([
    ['REQUIRED', 'Bổ sung thông tin'],
    ['TOO_SHORT', 'chưa đủ dài'],
    ['TOO_LONG', 'vượt giới hạn'],
    ['OUT_OF_RANGE', '0 đến 1440'],
    ['INVALID_QUANTITY', '1/2 hoặc 0,5'],
    ['UNKNOWN_OPTION', 'không còn tồn tại'],
    ['INACTIVE_OPTION', 'ngừng sử dụng'],
    ['INVALID_VIDEO_URL', 'YouTube hoặc TikTok'],
    ['TOO_MANY', 'giảm số lượng'],
    ['TOTAL_TIME_ZERO', 'lớn hơn 0'],
    ['DUPLICATE_INGREDIENT', 'giữ cả hai'],
  ])('explains OpenAPI issue %s', (code, hint) => {
    expect(issueMessage({ step: 1, field: 'general.prepTimeMinutes', code })).toContain(hint);
  });

  it('uses field-specific guidance before the generic message', () => {
    expect(issueMessage({ step: 1, field: 'general.title', code: 'REQUIRED' })).toContain('5 đến 100');
    expect(issueMessage({ step: 1, field: 'general.servings', code: 'OUT_OF_RANGE' })).toContain('1 đến 50');
    expect(issueMessage({ step: 4, field: 'steps[0].timerSeconds', code: 'OUT_OF_RANGE' })).toContain('10 đến 86400');
    expect(issueMessage({ step: 1, field: 'general.title', code: 'UNKNOWN' })).toBe('Kiểm tra giá trị này.');
  });

  it('formats durations for readers and the wizard preview', () => {
    expect(minutesLabel(90)).toBe('1 giờ 30 phút');
    expect(timerLabel(10)).toBe('10 giây');
    expect(timerLabel(61)).toBe('1 phút 1 giây');
  });
});
