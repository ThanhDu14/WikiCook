import type { Difficulty } from '@/features/search/types';

const LEVEL = { EASY: 1, MEDIUM: 2, HARD: 3 } as const;

/** Three bars, filled up to the difficulty; the word next to it says the same. */
export function DifficultyIcon({ difficulty, size = 24 }: { difficulty: Difficulty | null; size?: 16 | 24 }) {
  const level = difficulty === null ? 0 : LEVEL[difficulty];
  return (
    <svg className={`wk-icon wk-icon--${size}`} viewBox="0 0 24 24" aria-hidden="true">
      {['M6 20v-6', 'M12 20V9', 'M18 20V4'].map((path, index) => (
        <path key={path} d={path} strokeWidth={3.5} opacity={index < level ? 1 : 0.25} />
      ))}
    </svg>
  );
}
