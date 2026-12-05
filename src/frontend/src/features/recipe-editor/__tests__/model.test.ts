import { describe, expect, it } from 'vitest';
import { emptyDraft, validateDraft, videoPreview } from '../model';
import type { EditorOptions } from '../model';

const options: EditorOptions = {
  cuisines: [], categories: [], methods: [], tags: [], equipment: [],
  units: [
    { id: 1, code: 'g', name: 'g', requiresQuantity: true },
    { id: 26, code: 'to_taste', name: 'vừa đủ', requiresQuantity: false },
  ],
};

function quantityIssues(quantityText: string, unitId = 1) {
  const draft = { ...emptyDraft(), ingredients: [{ ingredientId: 100, unitId, quantityText }] };
  return validateDraft(draft, null, options).filter(issue => issue.field.endsWith('quantityText') && ['REQUIRED', 'INVALID_QUANTITY'].includes(issue.code));
}

describe('060 editor input validation', () => {
  it.each(['1/2', '0,5', '0.5', '1 1/2', '2'])('accepts the quantity %s', quantity => {
    expect(quantityIssues(quantity)).toHaveLength(0);
  });

  it.each(['0', '-1', 'abc', '1/0', ''])('rejects the required quantity %j', quantity => {
    expect(quantityIssues(quantity)).toHaveLength(1);
  });

  it('allows an empty quantity only when the unit marks it optional', () => {
    expect(quantityIssues('', 26)).toHaveLength(0);
    expect(quantityIssues('abc', 26)).toHaveLength(1);
  });

  it.each([
    ['https://youtube.com/watch?v=dQw4w9WgXcQ', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ'],
    ['https://m.youtube.com/watch?v=dQw4w9WgXcQ', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ'],
    ['https://youtu.be/dQw4w9WgXcQ', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ'],
    ['https://www.youtube.com/shorts/dQw4w9WgXcQ', 'https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ'],
    ['https://www.tiktok.com/@user/video/123456789', 'https://www.tiktok.com/embed/v2/123456789'],
    ['https://vimeo.com/123', null],
    ['https://facebook.com/video/123', null],
    ['http://youtube.com/watch?v=dQw4w9WgXcQ', null],
    ['https://youtube.com.example.test/watch?v=dQw4w9WgXcQ', null],
    ['javascript:void(0)', null],
  ])('handles the video link %s', (input, preview) => {
    expect(videoPreview(input)).toBe(preview);
  });
});
