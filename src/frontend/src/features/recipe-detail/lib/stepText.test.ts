import { readableDescription } from './description';
import { isResultStep, resultParagraphs, splitDurations, stepBlocks } from './stepText';

describe('stepBlocks', () => {
  it('keeps each line of a step as its own paragraph', () => {
    expect(stepBlocks('Đun nước.\n\nCho rau vào.')).toEqual([
      { kind: 'text', text: 'Đun nước.' },
      { kind: 'text', text: 'Cho rau vào.' },
    ]);
  });

  it('turns an imported tip into its heading and ways, without the heading line it repeats', () => {
    const content = [
      'Rửa sạch thịt bò.',
      'Cách khử mùi hôi thịt bò:',
      'Mẹo: Cách khử mùi hôi thịt bò:Cách 1:Đầu tiên, chà gừng 3 phút.Cách 2:Ngâm rượu 15 phút.',
    ].join('\n');
    expect(stepBlocks(content)).toEqual([
      { kind: 'text', text: 'Rửa sạch thịt bò.' },
      { kind: 'tip', title: 'Cách khử mùi hôi thịt bò', lines: ['Cách 1:Đầu tiên, chà gừng 3 phút.', 'Cách 2:Ngâm rượu 15 phút.'] },
    ]);
  });

  it('finds a heading glued to the text without a colon', () => {
    expect(stepBlocks('Cách khử tanh hiệu quả\nMẹo: Cách khử tanh hiệu quảĐể khử mùi, dùng muối.')).toEqual([
      { kind: 'tip', title: 'Cách khử tanh hiệu quả', lines: ['Để khử mùi, dùng muối.'] },
    ]);
  });

  it('says a tip once when the import wrote it twice', () => {
    expect(stepBlocks('Mách bạn: Ngâm tắc vào nước lạnh.\nĐể ráo.\nMẹo: Mách bạn:Ngâm tắc vào nước lạnh.')).toEqual([
      { kind: 'text', text: 'Để ráo.' },
      { kind: 'tip', title: 'Mách bạn', lines: ['Ngâm tắc vào nước lạnh.'] },
    ]);
  });

  it('never drops a line that no tip repeats', () => {
    expect(stepBlocks('Lưu ý:\nĐể nguội.\nĐun sôi.')).toEqual([
      { kind: 'text', text: 'Lưu ý:' },
      { kind: 'text', text: 'Để nguội.' },
      { kind: 'text', text: 'Đun sôi.' },
    ]);
    expect(stepBlocks('Đun sôi.\nMẹo: Nên đun sôi. Để nguội.')).toHaveLength(2);
  });

  it('marks the durations of a sentence', () => {
    expect(splitDurations('Ướp 15 - 20 phút rồi nấu 1,5 giờ.')).toEqual(['Ướp ', '15 - 20 phút', ' rồi nấu ', '1,5 giờ', '.']);
  });
});

describe('result step ("Thành phẩm")', () => {
  it('is known by its exact title, whatever the case and punctuation', () => {
    for (const title of ['Thành phẩm', ' THÀNH PHẨM: ', 'Thành Phẩm.']) expect(isResultStep(title)).toBe(true);
    for (const title of [null, 'Thành phẩm và bảo quản', 'Kiểm tra thành phẩm']) expect(isResultStep(title)).toBe(false);
  });

  it('folds the praise, never the first sentence, the keeping advice or a tip', () => {
    const content = 'Gà mềm, thơm. Ăn là mê!\nĂn không hết thì bảo quản trong ngăn mát 3 ngày. Ngon lắm.\nLưu ý: Không ăn sống.\nChúc bạn thành công!';
    expect(resultParagraphs(stepBlocks(content))).toEqual([
      [{ text: 'Gà mềm, thơm.', folded: false }, { text: 'Ăn là mê!', folded: true }],
      [{ text: 'Ăn không hết thì bảo quản trong ngăn mát 3 ngày.', folded: false }, { text: 'Ngon lắm.', folded: true }],
      { kind: 'tip', title: 'Lưu ý', lines: ['Không ăn sống.'] },
      [{ text: 'Chúc bạn thành công!', folded: true }],
    ]);
  });
});

describe('readableDescription', () => {
  const text = 'Cách làm phở trộn tại nhà: hướng dẫn nguyên liệu và các bước thực hiện cho 2 người (chuẩn bị 20 phút, nấu 30 phút).';
  it('leaves out what the facts above already say, for an imported recipe only', () => {
    expect(readableDescription(text, true)).toBe('Cách làm phở trộn tại nhà.');
    expect(readableDescription(text, false)).toBe(text);
    expect(readableDescription('  ', true)).toBeNull();
  });
});
