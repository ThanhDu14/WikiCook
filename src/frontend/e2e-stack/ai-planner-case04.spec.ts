import { expect, test } from '@playwright/test';
import { readFileSync, writeFileSync } from 'node:fs';

// Opt-in only. See tools/testing/scrum103-case04/README.md for the disposable
// real-API stack and the matching backend Clock. No planner HTTP interception.
const enabled = process.env.S103_CASE04_DISPOSABLE === 'YES';
test.skip(!enabled, 'Requires the isolated mock-provider / controlled-clock stack');
const instant = '2026-12-09T04:00:00Z';
const week = '2026-12-07';
const previousWeek = '2026-11-30';

test('TC-UC-031-01-04: past days, elapsed meal and previous week are excluded', async ({ page, baseURL }, testInfo) => {
  test.setTimeout(90_000);
  if (!baseURL || new URL(baseURL).hostname !== '127.0.0.1') throw new Error('Use a disposable loopback stack');
  const credentialsPath = process.env.S103_CASE04_CREDENTIALS;
  if (!credentialsPath) throw new Error('Set the private synthetic-Member credentials file');
  const { email, password } = JSON.parse(readFileSync(credentialsPath, 'utf8'));
  await page.clock.setFixedTime(new Date(instant));
  const login = await page.request.post('/api/v1/auth/login', { data: { email, password }, headers: { 'X-WikiCook-Client': 'web' } });
  expect(login.ok()).toBe(true);
  const { accessToken } = await login.json();
  const headers = { Authorization: `Bearer ${accessToken}` };
  const currentResponse = await page.request.get(`/api/v1/ai-planner/weeks/${week}/options`, { headers });
  expect(currentResponse.status()).toBe(200);
  const current = await currentResponse.json();
  expect(current.selectableDays).toEqual(['WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']);
  const expectedSlots = [
    ...['LUNCH', 'DINNER'].map(meal => ({ day: 'WEDNESDAY', meal })),
    ...['THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'].flatMap(day => ['BREAKFAST', 'LUNCH', 'DINNER'].map(meal => ({ day, meal }))),
  ];
  expect(current.emptySlots).toEqual(expectedSlots);

  // Also exercise server enforcement: an altered client cannot generate into
  // Monday, Wednesday's elapsed breakfast, or the previous week.
  const rejected: { week: string; day: string; meal: string; status: number; code: string }[] = [];
  for (const [targetWeek, day, meal, expectedCode] of [
    [week, 'MONDAY', 'LUNCH', 'NO_EMPTY_SLOT'],
    [week, 'WEDNESDAY', 'BREAKFAST', 'NO_EMPTY_SLOT'],
    [previousWeek, 'MONDAY', 'LUNCH', 'PAST_WEEK'],
  ]) {
    const response = await page.request.post(`/api/v1/ai-planner/weeks/${targetWeek}/generations`, {
      headers, data: { requestId: crypto.randomUUID(), days: [day], meals: [meal], constraints: current.defaults },
    });
    const body = await response.json();
    expect(response.status()).toBe(422);
    expect(body.code).toBe(expectedCode);
    rejected.push({ week: targetWeek, day, meal, status: response.status(), code: body.code });
  }
  const afterRejected = await (await page.request.get(`/api/v1/ai-planner/weeks/${week}/options`, { headers })).json();
  expect(afterRejected.remaining).toBe(current.remaining);

  await page.goto('/meal-planner');
  expect(await page.evaluate(() => new Date().toISOString())).toBe(new Date(instant).toISOString());
  await page.getByRole('button', { name: 'Tạo bằng AI', exact: true }).click();
  const dialog = page.getByRole('dialog', { name: 'Tạo thực đơn bằng AI' });
  await expect(dialog).toBeVisible();
  const days = dialog.getByRole('group', { name: 'Ngày', exact: true });
  await expect(days.getByRole('button')).toHaveText(['T4', 'T5', 'T6', 'T7', 'CN']);
  for (const label of ['T5', 'T6', 'T7', 'CN']) await days.getByRole('button', { name: label, exact: true }).click();
  // Meals are shared across all selected days, so breakfast remains a chip for
  // future days. Eligibility is represented by emptySlots, not chip visibility.
  const meals = dialog.getByRole('group', { name: 'Bữa', exact: true });
  await meals.getByRole('button', { name: 'Sáng', exact: true }).click();
  await expect(days.getByRole('button', { name: 'T4', exact: true })).toHaveAttribute('aria-pressed', 'true');
  await expect(meals.getByRole('button', { name: 'Trưa', exact: true })).toHaveAttribute('aria-pressed', 'true');
  await expect(meals.getByRole('button', { name: 'Tối', exact: true })).toHaveAttribute('aria-pressed', 'true');
  await page.screenshot({ path: testInfo.outputPath('01-current-week-dialog.png'), fullPage: true });
  const generatedPromise = page.waitForResponse(r => r.url().endsWith(`/weeks/${week}/generations`) && r.request().method() === 'POST');
  await dialog.getByRole('button', { name: 'Tạo thực đơn', exact: true }).click();
  const generatedResponse = await generatedPromise;
  expect(generatedResponse.status()).toBe(200);
  const submitted = generatedResponse.request().postDataJSON();
  expect(submitted.days).toEqual(['WEDNESDAY']);
  expect(submitted.meals).toEqual(['LUNCH', 'DINNER']);
  const draft = await generatedResponse.json();
  expect(draft.weekStart).toBe(week);
  expect(draft.items).toHaveLength(2);
  expect(draft.chooseSlots).toEqual([]);
  const slots = draft.items.map(({ day, meal }: { day: string; meal: string }) => ({ day, meal }));
  expect(slots).toEqual([{ day: 'WEDNESDAY', meal: 'LUNCH' }, { day: 'WEDNESDAY', meal: 'DINNER' }]);
  await expect(page.getByRole('button', { name: 'Lưu thực đơn', exact: true })).toBeVisible();
  await page.screenshot({ path: testInfo.outputPath('02-wednesday-draft.png'), fullPage: true });
  await page.getByRole('button', { name: 'Bỏ nháp', exact: true }).click();
  const previousPromise = page.waitForResponse(r => r.url().endsWith(`/weeks/${previousWeek}/options`) && r.request().method() === 'GET');
  await page.getByRole('button', { name: 'Tuần trước', exact: true }).click();
  const previousResponse = await previousPromise;
  expect(previousResponse.status()).toBe(200);
  const previous = await previousResponse.json();
  expect(previous.selectableDays).toEqual([]);
  expect(previous.emptySlots).toEqual([]);
  await expect(page.getByRole('button', { name: 'Tạo bằng AI', exact: true })).toHaveCount(0);
  await expect(page.getByRole('heading', { name: /30\/11.*6\/12/ })).toBeVisible();
  await page.screenshot({ path: testInfo.outputPath('03-previous-week.png'), fullPage: true });
  // Exclude credentials, session state, headers and verification mail from evidence.
  writeFileSync(testInfo.outputPath('observations.json'), JSON.stringify({
    testId: 'TC-UC-031-01-04', fixedInstant: instant, timezone: 'Asia/Ho_Chi_Minh',
    currentOptions: current, rejected, remainingAfterRejected: afterRejected.remaining,
    submitted, draft, previousOptions: previous, result: 'Pass',
  }, null, 2) + '\n');
});
