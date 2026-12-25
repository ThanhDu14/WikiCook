// Focused B1-B4 check (SCRUM-105). usage: node b1b4.mjs <repo> <webPort> <outDir> <sha>
// Needs the synthetic accounts and catalogue created by uc020-retest.mjs. Disposable stack only.
import { createRequire } from 'node:module';
import fs from 'node:fs';
const [repo, port, out, sha] = process.argv.slice(2);
const { chromium } = createRequire(repo + '/src/frontend/package.json')('@playwright/test');
const WEB = `http://localhost:${port}`, PW = 'Banhmi-Rc1-2026', DISH = 'Gỏi đậu phộng S105';
fs.mkdirSync(out, { recursive: true });
const results = [];
const rec = (bug, check, pass, actual) => { results.push({ bug, check, pass: !!pass, actual }); console.log(pass ? 'PASS' : 'FAIL', bug, check, JSON.stringify(actual)); };
const guard = async (bug, check, fn) => { try { await fn(); } catch (e) { rec(bug, check, false, 'script: ' + String(e.message).split('\n')[0].slice(0, 250)); } };
const browser = await chromium.launch();
async function page(o = {}) {
  const c = await browser.newContext({ locale: 'vi-VN', viewport: { width: 1366, height: 850 }, ...o });
  c.setDefaultTimeout(12000);
  return c.newPage();
}
async function login(p) {
  await p.goto(WEB + '/login');
  await p.locator('input[type=email]').fill('s105-peanut@review.local');
  await p.locator('input[type=password]').first().fill(PW);
  await p.keyboard.press('Enter');
  await p.waitForURL((u) => !u.pathname.startsWith('/login'));
  await p.waitForTimeout(500);
}
/** Records whether each search request carried a bearer. */
function watch(p) {
  const seen = [];
  p.on('request', (r) => { if (/\/recipes\/search$/.test(new URL(r.url()).pathname)) seen.push(!!r.headers().authorization); });
  return seen;
}
const main = (p) => p.locator('main').innerText();
const settle = async (p) => { await p.locator('p[role=status]').waitFor(); await p.waitForTimeout(1200); };
const shot = (p, n) => p.screenshot({ path: `${out}/${n}.png` });
const search = async (p, q) => { const b = p.getByRole('searchbox').first(); await b.fill(q); await b.press('Enter'); };

async function b1() {
  const p = await page(); await login(p); const seen = watch(p);
  await guard('B1', 'open URL directly, then F5 x5', async () => {
    let shown = 0;
    for (let i = 0; i < 6; i++) {
      if (i) await p.reload(); else await p.goto(WEB + '/search?q=dau%20phong');
      await settle(p);
      if ((await main(p)).includes(DISH)) shown++;
    }
    const t = await main(p); await shot(p, 'b1-reload');
    rec('B1', 'open URL directly, then F5 x5', shown === 0 && seen.length === 6 && seen.every(Boolean) && /Cả \d+ món|Đã ẩn \d+ món/.test(t), { dishShown: `${shown}/6`, requests: seen.length, withBearer: seen.filter(Boolean).length, notice: /Đã ẩn[^\n]*|Cả \d+ món[^\n]*/.exec(t)?.[0] });
  });
  await guard('B1', 'showHidden=true survives F5 with the warning', async () => {
    await p.goto(WEB + '/search?q=dau%20phong&showHidden=true'); await settle(p); await p.reload(); await settle(p);
    const t = await main(p); await shot(p, 'b1-show-hidden');
    rec('B1', 'showHidden=true survives F5 with the warning', t.includes(DISH) && /Có Đậu phộng/i.test(t), { dish: t.includes(DISH), badge: /Có Đậu phộng/i.test(t) });
  });
  await guard('B1', 'refresh delayed 3 s', async () => {
    await p.route('**/api/v1/auth/refresh', async (r) => { await new Promise((z) => setTimeout(z, 3000)); await r.continue(); });
    seen.length = 0; let leaked = false; const nav = p.goto(WEB + '/search?q=dau%20phong');
    for (let i = 0; i < 25; i++) { await p.waitForTimeout(200); if (await p.getByText(DISH).count().catch(() => 0)) leaked = true; }
    await nav; await settle(p); await p.unroute('**/api/v1/auth/refresh');
    rec('B1', 'refresh delayed 3 s', !leaked && !(await main(p)).includes(DISH) && seen.every(Boolean), { leaked, withBearer: `${seen.filter(Boolean).length}/${seen.length}` });
  });
  await guard('B1', 'refresh 503, then recovery', async () => {
    let fail = true; await p.route('**/api/v1/auth/refresh', (r) => (fail ? r.fulfill({ status: 503, body: '' }) : r.continue()));
    seen.length = 0; await p.goto(WEB + '/search?q=dau%20phong'); await p.waitForTimeout(1500);
    const during = await main(p); const requests = seen.length; fail = false;
    const retry = p.getByRole('button', { name: 'Thử lại' }); if (await retry.count()) await retry.first().click(); else await p.reload();
    await settle(p); const after = await main(p); await p.unroute('**/api/v1/auth/refresh');
    rec('B1', 'refresh 503, then recovery', !during.includes(DISH) && !after.includes(DISH) && /Cả \d+ món|Đã ẩn/.test(after), { dishDuring: during.includes(DISH), searchesDuring: requests, dishAfter: after.includes(DISH) });
  });
  await guard('INFO', 'home page after F5: peanut dish without warning', async () => {
    seen.length = 0; await p.goto(WEB + '/'); await p.waitForTimeout(2500); const t = await main(p); await shot(p, 'info-home');
    rec('INFO', 'home page after F5: peanut dish without warning', !(t.includes(DISH) && !/Có Đậu phộng/i.test(t)), { dish: t.includes(DISH), warning: /Có Đậu phộng/i.test(t), withBearer: `${seen.filter(Boolean).length}/${seen.length}` });
  });
}
async function b2() {
  const p = await page();
  await guard('B2', '503 on a later search, then retry', async () => {
    await p.goto(WEB + '/search?q=pho%20bo'); await settle(p); const before = await main(p);
    await p.route('**/api/v1/recipes/search?*', (r) => r.fulfill({ status: 503, contentType: 'application/problem+json', body: '{"status":503}' }));
    await search(p, 'canh chua'); await p.waitForURL(/canh/); await p.waitForTimeout(1500); const t = await main(p); await shot(p, 'b2-error');
    const btn = p.getByRole('button', { name: 'Thử lại' }); const hasRetry = (await btn.count()) > 0; const stale = /Phở bò S105/.test(t);
    await p.unroute('**/api/v1/recipes/search?*'); let after = null;
    if (hasRetry) { await btn.click(); await settle(p); after = await main(p); }
    rec('B2', '503 on a later search, then retry', /Phở bò S105/.test(before) && !stale && /Không tải được kết quả/.test(t) && !!after && /Canh chua cá S105/.test(after) && /canh/.test(p.url()), { staleResult: stale, errorShown: /Không tải được kết quả/.test(t), retryWorks: !!after && /Canh chua cá S105/.test(after) });
  });
}
async function b3() {
  const p = await page(); await login(p);
  await guard('B3', 'edit profile from the all-hidden state', async () => {
    await search(p, 'goi'); await p.getByRole('button', { name: 'Sửa hồ sơ ăn uống' }).click(); await p.waitForURL(/\/profile/); await p.waitForTimeout(1500);
    const t = await p.locator('body').innerText(); await shot(p, 'b3-profile');
    const peanut = await p.evaluate(() => [...document.querySelectorAll('input:checked,[aria-pressed=true],[aria-checked=true]')].some((e) => /đậu phộng/i.test((e.closest('label') ?? e).innerText + (e.getAttribute('aria-label') ?? '') + [...(e.labels ?? [])].map((l) => l.innerText).join())));
    rec('B3', 'edit profile from the all-hidden state', new URL(p.url()).pathname === '/profile/dietary' && !/404|không tìm thấy trang/i.test(t) && peanut, { path: new URL(p.url()).pathname, peanutSelected: peanut });
  });
  await guard('B3', 'Back returns to filtered results', async () => {
    await p.goBack(); await settle(p); const t = await main(p);
    rec('B3', 'Back returns to filtered results', /q=goi/.test(p.url()) && !t.includes(DISH), { url: p.url().replace(WEB, ''), dish: t.includes(DISH) });
  });
  await guard('B1', 'sign-out in place switches to guest results', async () => {
    const seen = watch(p); await p.context().clearCookies(); await p.reload(); await settle(p); const t = await main(p);
    rec('B1', 'guest (no session) still gets results', t.includes(DISH) && seen.length === 1 && !seen[0], { dish: t.includes(DISH), requests: seen.length });
  });
}
async function b4() {
  const p = await page({ viewport: { width: 360, height: 780 } });
  for (const [n, want] of [[300, true], [101, true], [100, false]]) {
    await guard('B4', `${n} characters`, async () => {
      await p.goto(WEB + '/search?q=' + 'a'.repeat(n)); await settle(p); const t = await main(p); if (n === 300) await shot(p, 'b4-300');
      const over = await p.evaluate(() => document.documentElement.scrollWidth - innerWidth); const notice = /100 ký tự/.test(t);
      rec('B4', `${n} characters`, notice === want && over <= 0, { notice, expected: want, overflowPx: over });
    });
  }
  await guard('B4', 'typed in the search box', async () => {
    await p.goto(WEB + '/search?q=pho'); await settle(p); await search(p, 'b'.repeat(150)); await p.waitForTimeout(2000); const t = await main(p);
    const len = (new URL(p.url()).searchParams.get('q') ?? '').length;
    rec('B4', 'typed in the search box', len <= 100 || /100 ký tự/.test(t), { charsInUrl: len, notice: /100 ký tự/.test(t) });
  });
}
await Promise.all([b1(), b2(), b3(), b4()]);
await browser.close();
fs.writeFileSync(`${out}/b1b4.json`, JSON.stringify({ sha, run: new Date().toISOString(), aiMode: 'mock', results }, null, 2) + '\n');
console.log(`checks ${results.length}, failed ${results.filter((r) => !r.pass).length}`);
