// Internal helper. Only rc-check.py creates these disposable projects.
const { chromium, expect } = require('../../src/frontend/node_modules/@playwright/test');
const { execFileSync } = require('node:child_process');
const fs = require('node:fs');
const path = process.argv[2];
const config = JSON.parse(fs.readFileSync(path));
const { app, mailpit } = config.services;
const web = app.environment.WIKICOOK_PUBLIC_BASE_URL;
const mail = mailpit.ports[0].split(':')[1];
if (!/^wcqa[a-f0-9]{16}$/.test(config.name) || !/^http:\/\/localhost:\d+$/.test(web)
    || !/^\d+$/.test(mail) || app.environment.WIKICOOK_AI_MODE !== 'mock'
    || app.environment.WIKICOOK_AI_API_KEY) throw Error('Requires the private mock stack');
const sql = (input, ...args) => execFileSync('docker', [
  'compose', '--env-file', '/dev/null', '-p', config.name, '-f', path, 'exec', '-T', 'db',
  'psql', '-XAtq', '-U', 'wikicook', '-d', 'wikicook', '-v', 'ON_ERROR_STOP=1', ...args,
], { input, encoding: 'utf8' }).trim();

async function check(browser) {
  const page = await browser.newPage({ baseURL: web, timezoneId: 'Asia/Ho_Chi_Minh' });
  const api = page.request;
  const email = crypto.randomUUID() + '@pa5-fixture.invalid';
  const password = 'Local!9' + crypto.randomUUID();
  const post = async (endpoint, data) => {
    const res = await api.post('/api/v1/auth/' + endpoint, { data, headers: { 'X-WikiCook-Client': 'web' } });
    expect(res.ok()).toBeTruthy();
    return res;
  };
  await post('register', { email, password, confirmPassword: password, displayName: 'RC Member' });
  const inbox = 'http://127.0.0.1:' + mail + '/api/v1';
  let id;
  await expect.poll(async () => {
    const res = await api.get(inbox + '/search?query=' + encodeURIComponent('to:' + email));
    id = (await res.json()).messages?.[0]?.ID;
    return Boolean(id);
  }, { timeout: 20000 }).toBeTruthy();
  const message = await (await api.get(inbox + '/message/' + id)).json();
  await post('verification/confirm', { token: decodeURIComponent(/token=([A-Za-z0-9_.%-]+)/.exec(message.Text)[1]) });
  const session = await (await post('login', { email, password })).json();
  const headers = { Authorization: `Bearer ${session.accessToken}`, 'X-WikiCook-Client': 'web' };
  const uid = sql("SELECT id FROM users WHERE email='" + email + "'");
  expect(uid).toMatch(/^\d+$/);
  sql(fs.readFileSync('docs/test/fixtures/scrum-103-catalog.sql', 'utf8'),
    '-v', 'confirm_disposable=YES', '-v', 'fixture_user_id=' + uid, '-v', 'variant=small', '-v', 'apply=true');
  const week = sql('SELECT week_start FROM meal_plans WHERE user_id=' + uid);
  // Cases 02 and 14: rehearse only the observable mock portion before saving any draft.
  const url = '/api/v1/ai-planner/weeks/' + week;
  const options = async () => {
    const res = await api.get(url + '/options', { headers });
    expect(res.status()).toBe(200);
    return res.json();
  };
  const baseline = await options();
  expect(baseline.defaults.dietType).toBe('VEGETARIAN');
  expect(baseline.defaults.allergenIds).toHaveLength(1);
  expect(baseline.defaults.excludedIngredientIds).toHaveLength(1);
  const propose = async () => {
    const response = await api.post(url + '/generations', {
      headers,
      data: { requestId: crypto.randomUUID(), days: ['MONDAY','TUESDAY','WEDNESDAY'], meals: ['BREAKFAST'],
        constraints: { ...baseline.defaults, servings: 3, maxCookTimeMinutes: 30 } },
    });
    expect(response.status()).toBe(200);
    return response.json();
  };
  // Initially allow all three safe breakfasts, then change one ingredient to OTHER.
  sql("UPDATE recipes SET status='PUBLISHED' WHERE title='PA5-S103 safe-breakfast-3'");
  const trial = await propose();
  expect(trial.mode).toBe('AUTO');
  expect(trial.items.map(i => i.day).sort()).toEqual(['MONDAY','TUESDAY','WEDNESDAY']);
  const safe = sql("SELECT id FROM recipes WHERE title LIKE 'PA5-S103 safe-breakfast-%' ORDER BY id");
  expect(trial.items.map(i => i.recipeId).sort((a,b) => a-b)).toEqual(safe.split('\n').map(Number));
  for (const item of trial.items) {
    expect(item.meal).toBe('BREAKFAST');
    expect(item.servings).toBe(3);
  }
  expect((await options()).defaults).toEqual(baseline.defaults);
  expect(sql(`SELECT meal,servings FROM meal_plan_items i JOIN meal_plans p ON p.id=i.meal_plan_id
    WHERE p.user_id=${uid}`)).toBe('LUNCH|4');
  const stored = sql(`SELECT constraints::text FROM ai_requests WHERE user_id=${uid}
    AND feature='MEAL_PLANNER' ORDER BY id DESC LIMIT 1`);
  expect(stored).toBeTruthy();
  expect(stored).not.toContain(email);
  expect(stored).not.toContain('RC Member');
  expect(stored).not.toMatch(/"(userId|user_id|email|displayName|accessToken)"\s*:/i);
  // Time-shift only test rows, never change the host or application clock.
  sql(`INSERT INTO ai_requests(feature,user_id,trigger,outcome,called_llm,counted,week_start,reason)
    SELECT 'MEAL_PLANNER',${uid},'USER','FAILED',true,false,'${week}','QA_DAY' FROM generate_series(1,70)`);
  const capped = await propose();
  expect(capped.mode).toBe('AUTO');
  expect(capped.notice).toBe('AI_DAILY_CAP');
  expect((await options()).remaining).toBe(baseline.remaining);
  expect(sql(`SELECT called_llm FROM ai_requests WHERE user_id=${uid} ORDER BY id DESC LIMIT 1`)).toBe('f');
  sql(`DELETE FROM ai_requests WHERE reason='QA_DAY' AND user_id=${uid};
    INSERT INTO ai_requests(feature,user_id,trigger,outcome,called_llm,counted,week_start,reason)
    SELECT 'MEAL_PLANNER',${uid},'USER','AI_DRAFT',true,true,'${week}','QA_HOUR' FROM generate_series(1,5)`);
  const exhausted = await options();
  expect(exhausted.remaining).toBe(0);
  expect(exhausted.nextAvailableAt).toBeTruthy();
  sql(`UPDATE ai_requests SET created_at=now()-interval '61 minutes' WHERE reason='QA_HOUR' AND user_id=${uid}`);
  expect((await options()).remaining).toBe(baseline.remaining);
  sql(`INSERT INTO ingredients(name,name_normalized,kind) VALUES('Unknown RC','unknown rc','OTHER');
    UPDATE recipe_ingredients SET ingredient_id=(SELECT id FROM ingredients WHERE name='Unknown RC')
      WHERE recipe_id=(SELECT id FROM recipes WHERE title='PA5-S103 safe-breakfast-3');`);
  const button = name => page.getByRole('button', { name, exact: true });
  const planner = '/meal-planner?week=' + week;
  await page.goto(planner);
  await button('Tạo bằng AI').click();
  const group = page.getByRole('dialog');
  for (const name of ['T5', 'T6', 'T7', 'CN', 'Trưa', 'Tối']) {
    const option = group.getByRole('button', { name, exact: true });
    if (await option.getAttribute('aria-pressed') === 'true') await option.click();
  }
  const generate = async () => {
    const response = page.waitForResponse(r => r.request().method() === 'POST' && r.url().endsWith('/generations'));
    await button('Tạo thực đơn').click();
    return response;
  };
  const shortage = await generate();
  expect(shortage.status()).toBe(422);
  expect((await shortage.json()).code).toBe('NOT_ENOUGH_RECIPES');
  await button('Nới điều kiện').click();
  await button('T4').click();
  const draft = await (await generate()).json();
  expect(draft.mode).toBe('AUTO');
  const eligible = sql("SELECT id FROM recipes WHERE title IN ('PA5-S103 safe-breakfast-1','PA5-S103 safe-breakfast-2') ORDER BY id");
  expect(draft.items.map(i => i.recipeId).sort((a,b) => a-b)).toEqual(eligible.split('\n').map(Number));
  const confirm = page.waitForResponse(r => r.request().method() === 'POST' && r.url().endsWith('/confirm'));
  await button('Lưu thực đơn').click();
  expect((await confirm).status()).toBe(200);
  sql(`UPDATE meal_plan_items SET servings=3 WHERE meal='BREAKFAST' AND meal_plan_id IN
    (SELECT id FROM meal_plans WHERE user_id=${uid});
    UPDATE recipes SET servings=2 WHERE title='PA5-S103 safe-breakfast-1';`);
  const title = 'PA5-S103 safe-breakfast-1';
  const imports = [];
  for (const n of [4.5, 6]) {
    await page.goto(planner);
    await button('Đi chợ').click();
    for (let i=0; i<(n-3)*2; i++) await button('Thêm khẩu phần ' + title).click();
    const radio = page.getByRole('radio').last();
    if (await radio.isVisible()) await radio.click();
    await button('Nhập nguyên liệu').click();
    const header = page.getByText('Bữa sáng · ' + String(n).replace('.', ',') + ' người', { exact: true }).first();
    await expect(header).toBeVisible();
    await page.reload();
    await expect(header).toBeVisible();
    const row = sql(`SELECT scaled_servings,contributed_quantity,i.servings FROM shopping_list_item_sources s
      JOIN meal_plan_items i ON i.id=s.meal_plan_item_id WHERE s.recipe_title_snapshot='PA5-S103 safe-breakfast-1'
      ORDER BY s.id DESC LIMIT 1`).split('|').map(Number);
    expect(row).toEqual([n, n*50, 3]);
    imports.push({ servings: n, quantity: row[1], planned: row[2] });
  }
  return { rehearsal02: 'AUTO only', constraints14: 'no synthetic name/email or listed identity fields',
    daily: capped.notice, hourly: [baseline.remaining, exhausted.remaining, baseline.remaining],
    SCRUM140: '422 then two eligible recipes', SCRUM141: imports };
}

(async () => {
  const browser = await chromium.launch();
  try { console.log(JSON.stringify(await check(browser))); }
  finally { await browser.close(); }
})().catch(error => { console.error(error.message.slice(0, 500)); process.exitCode = 1; });
