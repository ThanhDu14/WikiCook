import { useState } from 'react';
import { fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, expect, it } from 'vitest';
import { GeneralFields, IngredientFields, StepFields } from '../WizardFields';
import { type EditorOptions, type General, type Ingredient, type Step } from '../model';

const options: EditorOptions = { cuisines: [], categories: [], methods: [], tags: [], equipment: [], units: [] };
const errorAt = () => undefined;
function GeneralForm() {
  const [value, change] = useState<General>({ title: 'Canh', description: 'Ngon' });
  return <GeneralFields value={value} change={change} options={options} onCover={() => undefined} errorAt={errorAt} saving={false} />;
}
function IngredientsForm() {
  const [rows, change] = useState<Ingredient[]>([{ clientKey: 'ingredient' }]);
  return <IngredientFields rows={rows} change={change} options={options} errorAt={errorAt} warnings={[]} offline />;
}
function StepsForm() {
  const [rows, change] = useState<Step[]>([{ clientKey: 'step', content: 'Nấu canh', timerSeconds: 900 }]);
  return <><StepFields rows={rows} change={change} errorAt={errorAt} /><output aria-label="Thời gian đã lưu">{rows[0].timerSeconds ?? 'Không hẹn giờ'}</output></>;
}

describe('wizard text limits and timer input', () => {
  it('shows live counters and enforces title/description input limits with accessible descriptions', async () => {
    const user = userEvent.setup();
    render(<GeneralForm />);
    const title = screen.getByRole('textbox', { name: 'Tên công thức' });
    expect(title).toHaveAccessibleDescription('4/100 ký tự');
    await user.clear(title);
    await user.type(title, 'a'.repeat(101));
    expect(title).toHaveValue('a'.repeat(100));
    expect(title).toHaveAccessibleDescription('100/100 ký tự');
    const description = screen.getByRole('textbox', { name: 'Mô tả ngắn' });
    expect(description).toHaveAttribute('maxlength', '500');
    fireEvent.change(description, { target: { value: 'Canh nóng' } });
    expect(description).toHaveAccessibleDescription('9/500 ký tự');
  });

  it('provides a counter for ingredient notes without changing the field label', () => {
    render(<IngredientsForm />);
    const note = screen.getByRole('textbox', { name: 'Ghi chú' });
    fireEvent.change(note, { target: { value: 'Thái nhỏ' } });
    expect(note).toHaveAccessibleDescription('8/100 ký tự');
    expect(note).toHaveAttribute('maxlength', '100');
  });

  it('converts minutes and seconds to the stored duration, bounds each part, and clears an optional timer', async () => {
    const user = userEvent.setup();
    render(<StepsForm />);
    const content = screen.getByRole('textbox', { name: 'Cách thực hiện' });
    expect(content).toHaveAccessibleDescription('8/1000 ký tự');
    expect(content).toHaveAttribute('maxlength', '1000');
    const minutes = screen.getByRole('spinbutton', { name: 'Phút hẹn giờ' });
    const seconds = screen.getByRole('spinbutton', { name: 'Giây hẹn giờ' });
    expect(minutes).toHaveValue(15);
    expect(seconds).toHaveValue(0);
    fireEvent.change(minutes, { target: { value: '2' } });
    fireEvent.change(seconds, { target: { value: '30' } });
    expect(screen.getByLabelText('Thời gian đã lưu')).toHaveTextContent('150');
    fireEvent.change(seconds, { target: { value: '90' } });
    expect(seconds).toHaveValue(59);
    fireEvent.change(minutes, { target: { value: '1440' } });
    expect(screen.getByLabelText('Thời gian đã lưu')).toHaveTextContent('86400');
    expect(seconds).toHaveValue(0);
    await user.click(screen.getByRole('button', { name: 'Bỏ hẹn giờ' }));
    expect(minutes).toHaveValue(null);
    expect(seconds).toHaveValue(null);
    expect(screen.getByLabelText('Thời gian đã lưu')).toHaveTextContent('Không hẹn giờ');
  });
});
