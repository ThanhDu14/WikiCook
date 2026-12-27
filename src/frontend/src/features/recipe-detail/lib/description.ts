/** The tail every imported description of one kind ends with; it repeats the servings and times shown above it. */
const IMPORTED_TAIL = /:\s*hướng dẫn nguyên liệu và các bước thực hiện cho \d+ người \([^()]*\)\.?\s*$/i;

/** The description as the reader sees it. Only an imported recipe loses the repeated tail, never an author's own words. */
export function readableDescription(description: string | null, imported: boolean): string | null {
  const text = description?.trim() || null;
  return text && imported ? text.replace(IMPORTED_TAIL, '.') : text;
}
