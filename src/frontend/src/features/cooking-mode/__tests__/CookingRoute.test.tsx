import { act, fireEvent, render, screen } from '@testing-library/react';
import { createMemoryRouter, RouterProvider } from 'react-router-dom';
import { afterEach, beforeEach, expect, it, vi } from 'vitest';
import { defaultRecipeReader } from '../adapters/recipeReader';
import { CookingRuntimeProvider } from '../runtime/CookingRuntimeProvider';
import { CookingRuntimeManager } from '../runtime/cookingRuntime';
import { CookingPage } from '../pages/CookingPage';
import { COOKING_VI as viText } from '../i18n/vi';
import { mockPhoBoSnapshot } from './fixtures/recipeFixtures';

let runtime: CookingRuntimeManager;
beforeEach(() => {
  localStorage.clear();
  runtime = new CookingRuntimeManager();
  vi.spyOn(defaultRecipeReader, 'loadPublished').mockImplementation(async (recipeId) => ({
    kind: 'READY' as const, snapshot: { ...mockPhoBoSnapshot, recipeId },
  }));
});

afterEach(() => {
  runtime.cleanup();
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
  localStorage.clear();
});

function mount(path = '/cooking/101') {
  const router = createMemoryRouter([
    { path: '/cooking/:recipeId', element: <CookingPage /> },
    { path: '/recipes/:id', element: <p>Recipe detail</p> },
    { path: '/shopping-list', element: <p>Shopping list</p> },
  ], { initialEntries: [path] });
  render(
    <CookingRuntimeProvider customRuntime={runtime} navigateToCooking={(url) => void router.navigate(url)}>
      <RouterProvider router={router} />
    </CookingRuntimeProvider>,
  );
  return router;
}

it.each([true, false])('returns to the recipe, signaling completion only on Finish (%s)', async (finish) => {
  const router = mount();
  await screen.findByLabelText(viText.jumpToStep);
  if (finish) fireEvent.change(screen.getByLabelText(viText.jumpToStep), { target: { value: '4' } });
  fireEvent.click(screen.getByLabelText(finish ? viText.finishCooking : viText.exitCooking));
  expect(router.state.location.pathname).toBe('/recipes/101');
  expect(router.state.location.state?.cookedRecipeId).toBe(finish ? '101' : undefined);
});

it('returns to the displayed timer owner without losing the in-memory session', async () => {
  for (const id of ['101', '202']) {
    runtime.startSession({ ...mockPhoBoSnapshot, recipeId: id });
    runtime.addTimer('Soup ' + id, id === '101' ? 300 : 60);
    runtime.exitSession(true);
  }
  const router = mount('/recipes/101');
  expect(screen.getByText('Soup 202')).toBeInTheDocument();
  await act(async () => fireEvent.click(screen.getByText(viText.returnToCooking)));
  expect(router.state.location.pathname).toBe('/cooking/202');
  await screen.findByLabelText(viText.jumpToStep);
  expect(runtime.getActiveSession()?.phase).toBe('COOKING');
  expect(runtime.getSessions().find(s => s.recipeId === '101')?.phase).toBe('BACKGROUND');
});

it.each(['INVALID_DATA', 'NETWORK_ERROR'] as const)('distinguishes %s before starting a session', async kind => {
  vi.mocked(defaultRecipeReader.loadPublished).mockResolvedValue({ kind, retryable: kind === 'NETWORK_ERROR' });
  mount();
  expect(await screen.findByRole('alert')).toHaveTextContent(kind === 'INVALID_DATA'
    ? 'Dữ liệu công thức không đầy đủ để bắt đầu nấu. Vui lòng thử lại sau.'
    : 'Không thể tải công thức nấu ăn. Vui lòng thử lại.');
  expect(runtime.getSessions()).toHaveLength(0);
});

it('blocks the microphone while offline and re-enables it when online', async () => {
  vi.stubGlobal('SpeechRecognition', class {});
  const online = vi.spyOn(navigator, 'onLine', 'get').mockReturnValue(false);
  mount();
  const mic = await screen.findByLabelText(viText.tapToSpeak);
  expect(mic).toBeDisabled();
  expect(screen.getByText(viText.voiceOfflineNotice)).toBeInTheDocument();
  online.mockReturnValue(true);
  fireEvent(window, new Event('online'));
  expect(mic).toBeEnabled();
});

it('explains missing browser recognition support', async () => {
  vi.stubGlobal('SpeechRecognition', undefined);
  vi.stubGlobal('webkitSpeechRecognition', undefined);
  mount();
  expect(await screen.findByLabelText(viText.tapToSpeak)).toBeDisabled();
  expect(screen.getByText(/không hỗ trợ nhận diện giọng nói/)).toBeInTheDocument();
});

it('disables the mic with settings guidance after denial and keeps step controls usable', async () => {
  vi.stubGlobal('SpeechRecognition', class {
    start() { throw new DOMException('Denied', 'NotAllowedError'); }
    stop() {}
  });
  mount();
  const mic = await screen.findByLabelText(viText.tapToSpeak);
  fireEvent.click(mic);
  expect(mic).toBeDisabled();
  expect(mic).toHaveAttribute('title', viText.micPermissionDenied);
  expect(screen.getByText(viText.micPermissionDenied)).toBeInTheDocument();
  fireEvent.click(screen.getByLabelText(viText.nextStep));
  expect(runtime.getActiveSession()?.currentStepIndex).toBe(1);
});
