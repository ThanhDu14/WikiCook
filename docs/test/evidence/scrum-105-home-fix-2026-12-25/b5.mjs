// B5 check: home page of a member with a peanut allergy. usage: node b5.mjs <repo> <webPort> <outDir> <sha>
// Needs the synthetic accounts and catalogue created by uc020-retest.mjs. Disposable stack only.
import { createRequire } from 'node:module';
import fs from 'node:fs';
const [repo, port, out, sha] = process.argv.slice(2);
const { chromium } = createRequire(repo + '/src/frontend/package.json')('@playwright/test');
const WEB = `http://localhost:${port}`, DISH = 'Gỏi đậu phộng S105', REFRESH = '**/api/v1/auth/refresh';
fs.mkdirSync(out, { recursive: true });
const results = [];
const rec = (check, pass, actual) => { results.push({ check, pass: !!pass, actual }); console.log(pass ? 'PASS' : 'FAIL', check, JSON.stringify(actual)); };
const guard = async (check, fn) => { try { await fn(); } catch (e) { rec(check, false, 'script: ' + String(e.message).split('\n')[0].slice(0, 250)); } };
const b = await chromium.launch();
const open = async (o = {}) => { const c = await b.newContext({ locale: 'vi-VN', viewport: { width: 1366, height: 1000 }, ...o }); c.setDefaultTimeout(12000); return c.newPage(); };
const newest = (p) => p.getByRole('heading', { name: 'Mới đăng' }).waitFor();
const ready = async (p) => { await newest(p); await p.locator('[aria-labelledby=newest-heading] a[href^="/recipes/"]').first().waitFor(); await p.waitForTimeout(500); };
const rows = async (p) => (await p.locator('[aria-labelledby=newest-heading], [aria-labelledby^=row-]').allInnerTexts()).join('\n');
const watch = (p) => { const s = []; p.on('request', (r) => { if (/\/recipes\/search$/.test(new URL(r.url()).pathname)) s.push(!!r.headers().authorization); }); return s; };

async function member() {
  const p = await open();
  await p.goto(WEB + '/login'); await p.locator('input[type=email]').fill('s105-peanut@review.local'); await p.locator('input[type=password]').first().fill('Banhmi-Rc1-2026');
  await p.keyboard.press('Enter'); await p.waitForURL((u) => !u.pathname.startsWith('/login')); await p.waitForTimeout(500);
  const seen = watch(p);
  await guard('member: F5 on the home page x5', async () => {
    let shown = 0; await p.goto(WEB + '/');
    for (let i = 0; i < 5; i++) { await p.reload(); await ready(p); if ((await rows(p)).includes(DISH)) shown++; }
    await p.screenshot({ path: `${out}/b5-after.png`, fullPage: true });
    rec('member: F5 on the home page x5', shown === 0 && seen.length > 0 && seen.every(Boolean), { dishShown: `${shown}/5`, withBearer: `${seen.filter(Boolean).length}/${seen.length}` });
  });
  await guard('member: refresh delayed 3 s', async () => {
    await p.route(REFRESH, async (r) => { await new Promise((z) => setTimeout(z, 3000)); await r.continue().catch(() => {}); }); seen.length = 0;
    await p.goto(WEB + '/'); await p.waitForTimeout(800); const early = seen.length; const box = await p.locator('main').getByRole('searchbox').first().isEnabled();
    await ready(p); await p.unroute(REFRESH); const t = await rows(p);
    rec('member: refresh delayed 3 s', early === 0 && box && !t.includes(DISH) && seen.every(Boolean), { searchesBeforeSession: early, searchBoxUsable: box, dish: t.includes(DISH) });
  });
  await guard('member: refresh 503, then recovery', async () => {
    let fail = true; await p.route(REFRESH, (r) => (fail ? r.fulfill({ status: 503, body: '' }) : r.continue())); seen.length = 0;
    await p.goto(WEB + '/'); const retry = p.getByRole('button', { name: 'Thử lại' }); await retry.first().waitFor(); const during = seen.length; fail = false;
    await retry.first().click(); await ready(p); await p.unroute(REFRESH); const t = await rows(p);
    rec('member: refresh 503, then recovery', during === 0 && !t.includes(DISH), { searchesDuring: during, dishAfter: t.includes(DISH) });
  });
}
async function guest() {
  const p = await open({ viewport: { width: 360, height: 780 } });
  await guard('guest at 360 px: rows shown, no overflow', async () => {
    const seen = watch(p); await p.goto(WEB + '/'); await ready(p); const t = await rows(p); const over = await p.evaluate(() => document.documentElement.scrollWidth - innerWidth);
    rec('guest at 360 px: rows shown, no overflow', t.includes(DISH) && over <= 0 && !seen.some(Boolean), { dish: t.includes(DISH), overflowPx: over });
  });
}
await Promise.all([member(), guest()]);
await b.close();
fs.writeFileSync(`${out}/b5-results.json`, JSON.stringify({ sha, run: new Date().toISOString(), aiMode: 'mock', results }, null, 2) + '\n');
console.log(`checks ${results.length}, failed ${results.filter((r) => !r.pass).length}`);
