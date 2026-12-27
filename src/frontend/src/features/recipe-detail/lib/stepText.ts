export type StepBlock = { kind: 'text'; text: string } | { kind: 'tip'; title: string | null; lines: string[] };

/** What a tip is called when it has no heading of its own. */
const LABEL = 'mách nhỏ|mách bạn|mẹo nhỏ|lưu ý|chú ý';
const ONLY_LABEL = new RegExp(`^(?:mẹo|${LABEL})\\s*:?$`, 'iu');
const TIP = new RegExp(`^(mẹo|${LABEL})\\s*:\\s*(\\S.*)$`, 'iu');
const LEADING_LABEL = new RegExp(`^(${LABEL})\\s*:\\s*(\\S.*)$`, 'iu');
/** "Cách khử mùi hôi thịt bò:Đầu tiên": a heading glued to its text by the import. "Cách 1:" is a list item. */
const GLUED_HEADING = /^(?!cách \d)([^:.!?]{3,90}):(?=\p{Lu})(.+)$/iu;
/** "là được.Cách 2:Ngoài ra": sentences the import joined without a space. */
const GLUED_SENTENCES = /(?<=[\p{Ll}\d)][.!?…]+)(?=\p{Lu})|(?<=:)(?=Cách \d+:)/u;

const plain = (text: string) => text.toLowerCase().replace(/[\s:]+/gu, '');

function readTip(line: string, before: string[]): { title: string | null; lines: string[] } | null {
  const match = TIP.exec(line);
  if (!match) return null;
  let title: string | null = /^mẹo$/iu.test(match[1]) ? null : match[1];
  let body = match[2];
  const labelled = LEADING_LABEL.exec(body);
  if (labelled) {
    title = labelled[1];
    body = labelled[2];
  } else {
    // the import writes the heading of a tip on its own line, then glues it to the text of the tip
    const heading = before.map((text) => text.replace(/\s*:$/u, '')).find(
      (text) => text.length >= 3 && text.length <= 90 && body.length > text.length && body.startsWith(text)
        && /^\s*:|^\p{Lu}/u.test(body.slice(text.length)),
    );
    const glued = GLUED_HEADING.exec(body);
    if (heading) {
      title = heading;
      body = body.slice(heading.length).replace(/^\s*:\s*/u, '');
    } else if (glued) {
      title = glued[1].trim();
      body = glued[2];
    }
  }
  return { title, lines: body.split(GLUED_SENTENCES).map((text) => text.trim()).filter(Boolean) };
}

/**
 * The text of a step as paragraphs and tips ("Mẹo: …", "Lưu ý: …"). Imported steps say each tip twice: the copy in the
 * paragraphs is left out, and only when the tip shows the same words.
 */
export function stepBlocks(content: string): StepBlock[] {
  const lines = content.split('\n').map((line) => line.trim()).filter(Boolean);
  const tips = lines.map((line, index) => readTip(line, lines.slice(0, index)));
  const repeated = (index: number) =>
    lines.some((other, at) => {
      if (at <= index || !tips[at] || !/^mẹo\s*:/iu.test(other)) return false;
      const line = lines[index];
      if (ONLY_LABEL.test(line)) return true;
      const heading = tips[at].title !== null && plain(tips[at].title) === plain(line);
      return heading || ((line.length > 40 || tips[index] !== null) && plain(other).includes(plain(line)));
    });
  return lines.flatMap((line, index): StepBlock[] => {
    if (repeated(index)) return [];
    const tip = tips[index];
    return [tip ? { kind: 'tip', ...tip } : { kind: 'text', text: line }];
  });
}

const DURATION = /(\d+(?:[.,/]\d+)?(?:\s*[-–]\s*\d+(?:[.,/]\d+)?)?\s*(?:phút|giây|giờ|tiếng)(?!\p{L}))/giu;

/** Splits a sentence around its durations ("15 - 20 phút"); every odd part is one. */
export function splitDurations(text: string): string[] {
  return text.split(DURATION);
}

/** The last step of an imported recipe: a photo of the dish and a long praise of it. */
export function isResultStep(title: string | null): boolean {
  return title?.normalize('NFC').toLowerCase().replace(/[^\p{L}\s]/gu, '').replace(/\s+/g, ' ').trim() === 'thành phẩm';
}

/** Keeping and safety advice, which stays in view when the praise around it is folded. */
const ADVICE =
  /bảo quản|ngăn mát|ngăn đá|ngăn đông|tủ lạnh|cấp đông|đông lạnh|nhiệt độ phòng|hâm (?:nóng|lại)|dùng dần|(?:giữ|để|dùng) được[^.]*\d|hạn sử dụng|lưu ý|chú ý|cẩn thận|không nên|không được|tránh|ngộ độc|dị ứng|ôi thiu|bị hỏng|hư hỏng|mang thai|trẻ (?:em|nhỏ)/iu;
const SENTENCE_END = /(?<=[.!?…]["”]?)\s+(?=[\p{Lu}\d*"“])/u;

export type ResultSentence = { text: string; folded: boolean };

/** The paragraphs of a result step by sentence: the first sentence and the advice are read at once, the rest is folded. */
export function resultParagraphs(blocks: StepBlock[]): (ResultSentence[] | Extract<StepBlock, { kind: 'tip' }>)[] {
  const lead = blocks.findIndex((block) => block.kind === 'text');
  return blocks.map((block, index) =>
    block.kind === 'tip'
      ? block
      : block.text
          .split(GLUED_SENTENCES)
          .flatMap((text) => text.split(SENTENCE_END))
          .map((text, at) => ({ text, folded: !(index === lead && at === 0) && !ADVICE.test(text) })),
  );
}
