import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { MemoryRouter } from 'react-router-dom';
import { server } from '@/test/server';
import { makeGroup, makeItem, makeList } from '../test/fixtures';
import { ChecklistScreen } from './ChecklistScreen';

const BASE = '/api/v1/shopping-lists';
const item = makeItem({ clientUuid: 'beef', displayName: 'Thịt bò', sourceRecipeCount: 2, sources: [
  { sourceId: 1, recipeId: 1, mealPlanItemId: null, recipeTitleSnapshot: 'Bò kho', contributedQuantity: 1, unitName: 'kg' },
  { sourceId: 2, recipeId: 2, mealPlanItemId: null, recipeTitleSnapshot: 'Bò xào', contributedQuantity: 1, unitName: 'kg' },
] });
function mount() {
  return render(<MemoryRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}><ChecklistScreen /></MemoryRouter>);
}
function list(checked: boolean) { return makeList({ checkedItems: Number(checked), aisleGroups: [makeGroup([{ ...item, isChecked: checked }])] }); }

describe('purchased-state persistence regression', () => {
  it('persists an explicit check and uncheck, including shared dish views and remount', async () => {
    let checked = false;
    const bodies: unknown[] = [];
    server.use(
      http.get(`${BASE}/active`, () => HttpResponse.json(list(checked))),
      http.patch(`${BASE}/active/items/:uuid`, async ({ request }) => {
        const body = await request.json() as { isChecked: boolean }; bodies.push(body); checked = body.isChecked;
        return HttpResponse.json({ ...item, isChecked: checked });
      }),
    );
    const user = userEvent.setup(); let view = mount();
    await user.click(await within(await screen.findByRole('region', { name: 'Bò kho' })).findByRole('checkbox'));
    await waitFor(() => expect(checked).toBe(true));
    await waitFor(() => expect(screen.getAllByRole('checkbox').every(e => !e.hasAttribute('disabled'))).toBe(true));
    expect(screen.getAllByRole('checkbox')).toHaveLength(2);
    screen.getAllByRole('checkbox').forEach(e => expect(e).toBeChecked());
    view.unmount(); view = mount();
    expect(await within(await screen.findByRole('region', { name: 'Bò kho' })).findByRole('checkbox')).toBeChecked();
    await user.click(screen.getAllByRole('checkbox')[0]);
    await waitFor(() => expect(checked).toBe(false));
    await waitFor(() => expect(screen.getAllByRole('checkbox')[0]).toBeEnabled());
    view.unmount(); mount();
    await screen.findByRole('region', { name: 'Bò kho' });
    screen.getAllByRole('checkbox').forEach(e => expect(e).not.toBeChecked());
    expect(bodies).toEqual([{ isChecked: true }, { isChecked: false }]);
  });

  it.each([false, true])('rolls back a failed save starting at %s and shows the error', async (checked) => {
    server.use(
      http.get(`${BASE}/active`, () => HttpResponse.json(list(checked))),
      http.patch(`${BASE}/active/items/:uuid`, () => HttpResponse.json({ status: 500, title: 'Unavailable' }, { status: 500 })),
    );
    const user = userEvent.setup(); mount();
    await screen.findByRole('region', { name: 'Bò kho' });
    await user.click(screen.getAllByRole('checkbox')[0]);
    expect(await screen.findByRole('alert')).toHaveTextContent('Chưa lưu được trạng thái đã mua');
    screen.getAllByRole('checkbox').forEach(e => { expect(e).toBeEnabled(); expect((e as HTMLInputElement).checked).toBe(checked); });
  });

  it('disables both shared checkboxes until the server confirms the write', async () => {
    let release!: () => void;
    const responseGate = new Promise<void>(resolve => { release = resolve; });
    server.use(
      http.get(`${BASE}/active`, () => HttpResponse.json(list(false))),
      http.patch(`${BASE}/active/items/:uuid`, async () => { await responseGate; return HttpResponse.json({ ...item, isChecked: true }); }),
    );
    const user = userEvent.setup(); mount(); await screen.findByRole('region', { name: 'Bò kho' });
    await user.click(screen.getAllByRole('checkbox')[0]);
    screen.getAllByRole('checkbox').forEach(e => { expect(e).toBeChecked(); expect(e).toBeDisabled(); });
    expect(screen.getByRole('status')).toHaveTextContent('Đang lưu trạng thái đã mua');
    release(); await waitFor(() => expect(screen.getAllByRole('checkbox')[0]).toBeEnabled());
  });
  it('a failed item write does not undo a different item saved concurrently', async () => {
    const salt = makeItem({ clientUuid: 'salt', displayName: 'Muối' });
    let releaseBeef!: () => void, releaseSalt!: () => void;
    const beefGate = new Promise<void>(resolve => { releaseBeef = resolve; });
    const saltGate = new Promise<void>(resolve => { releaseSalt = resolve; });
    server.use(
      http.get(`${BASE}/active`, () => HttpResponse.json(makeList({ aisleGroups: [makeGroup([item, salt])] }))),
      http.patch(`${BASE}/active/items/:uuid`, async ({ params }) => {
        if (params.uuid === 'beef') { await beefGate; return HttpResponse.json({ status: 500 }, { status: 500 }); }
        await saltGate; return HttpResponse.json({ ...salt, isChecked: true });
      }),
    );
    const user = userEvent.setup(); mount(); await screen.findByRole('region', { name: 'Bò kho' });
    await user.click(screen.getAllByRole('checkbox', { name: 'Thịt bò' })[0]);
    await user.click(screen.getByRole('checkbox', { name: 'Muối' }));
    releaseSalt(); await waitFor(() => expect(screen.getByRole('checkbox', { name: 'Muối' })).toBeEnabled());
    releaseBeef(); await screen.findByRole('alert');
    expect(screen.getByRole('checkbox', { name: 'Muối' })).toBeChecked();
    screen.getAllByRole('checkbox', { name: 'Thịt bò' }).forEach(e => expect(e).not.toBeChecked());
    expect(screen.getByText('Đã mua 1/2 món')).toBeInTheDocument();
  });

});
