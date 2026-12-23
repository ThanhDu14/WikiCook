// UC-020-01 retest on the RC stack (project wk-rc-search). Disposable, synthetic data only.
import { createRequire } from 'node:module';
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
const repo = process.argv[2];
const out = process.argv[3];
const require = createRequire(repo + '/src/frontend/package.json');
const { chromium } = require('@playwright/test');
const WEB = 'http://localhost:3100', API = WEB + '/api/v1', MAIL = 'http://localhost:8125/api/v1';
const PW = 'Banhmi-Rc1-2026';
fs.mkdirSync(out, { recursive: true });
const results = {};
const rec = (id, part, pass, actual) => {
  (results[id] ??= []).push({ part, pass: !!pass, actual });
  console.log(pass ? 'PASS' : 'FAIL', id, part, typeof actual === 'string' ? actual : JSON.stringify(actual));
};
const dk = (...a) => execFileSync('docker', a, { encoding: 'utf8' });
const DB = 'wk-rc-search-db-1', APP = 'wk-rc-search-app-1';
const sql = (q, vars = []) => execFileSync('docker', ['exec', '-i', DB, 'sh', '-c',
  `psql -X -At -v ON_ERROR_STOP=1 ${vars.map((v) => '-v ' + v).join(' ')} -U "$POSTGRES_USER" -d "$POSTGRES_DB"`], { input: q, encoding: 'utf8' });
async function call(path, { method = 'GET', token, body } = {}) {
  const r = await fetch(API + path, { method, headers: { 'X-WikiCook-Client': 'web', ...(body ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: 'Bearer ' + token } : {}) }, body: body && JSON.stringify(body) });
  const t = await r.text(); let j; try { j = t ? JSON.parse(t) : null; } catch { j = t; }
  return { status: r.status, body: j };
}
const s = async (params, token) => { const r = await call('/recipes/search?' + new URLSearchParams(params), { token }); return { status: r.status, ...r.body }; };
const titles = (r) => r.items.map((i) => i.title);
async function guard(id, part, fn) { try { await fn(); } catch (e) { rec(id, part, false, 'script error: ' + String(e.message).slice(0, 400)); } }

// ---------- setup ----------
async function member(email, name) {
  let r = await call('/auth/register', { method: 'POST', body: { displayName: name, email, password: PW, confirmPassword: PW } });
  if (r.status !== 201) console.log('register', email, r.status, JSON.stringify(r.body));
  else {
    let tok;
    for (let i = 0; i < 40 && !tok; i++) {
      const l = await (await fetch(`${MAIL}/search?query=${encodeURIComponent('to:' + email)}`)).json();
      if (l.messages?.length) { const m = await (await fetch(`${MAIL}/message/${l.messages[0].ID}`)).json(); tok = /token=([\w.-]+)/.exec(m.Text + ' ' + m.HTML)?.[1]; }
      if (!tok) await new Promise((z) => setTimeout(z, 250));
    }
    const c = await call('/auth/verification/confirm', { method: 'POST', body: { token: tok } });
    console.log('verify', email, c.status);
  }
  r = await call('/auth/login', { method: 'POST', body: { email, password: PW, rememberMe: false } });
  return r.body.accessToken;
}
const [tAuthor, tPeanut, tVeg] = await Promise.all([
  member('s105-author@review.local', 'S105 Author'), member('s105-peanut@review.local', 'S105 Peanut'), member('s105-veg@review.local', 'S105 Veg')]);
if (sql('select count(*) from recipes').trim() === '0') {
  const uid = sql("select id from users where email='s105-author@review.local'").trim();
  console.log(sql(fs.readFileSync(repo + '/docs/test/fixtures/scrum-105-search-catalog.sql', 'utf8'), ['confirm_disposable=YES', 'fixture_user_id=' + uid, 'apply=true']));
}
const peanutId = +sql("select id from allergens where code='PEANUT'");
const prof = { allergenIds: [], excludedIngredientIds: [], dietType: 'NONE', preferredCuisineIds: [], householdSize: null, maxCookTimeMinutes: null };
for (const [t, p] of [[tPeanut, { allergenIds: [peanutId] }], [tVeg, { dietType: 'VEGETARIAN' }]]) {
  const cur = await call('/me/dietary-profile', { token: t });
  const u = await call('/me/dietary-profile', { method: 'PUT', token: t, body: { ...prof, ...p, version: cur.body.version } });
  console.log('profile', u.status);
}
const missing = sql("select count(*) from recipes where status='PUBLISHED' and search_vector is null").trim();
const id = (t) => +sql(`select id from recipes where title='${t}'`);
const pho = id('Phở bò S105'), pend = id('Bánh xèo chờ duyệt S105');

// ---------- API ----------
async function api() {
  let r = await s({ q: 'pho bo' });
  rec('01', 'API', r.status === 200 && r.items.some((i) => i.id === pho) && r.sort === 'RELEVANCE' && missing === '0', { titles: titles(r), sort: r.sort, total: r.totalItems, missingVectors: missing });
  const three = await Promise.all(['PHỞ BÒ', 'phở bò', 'pho bo'].map((q) => s({ q })));
  rec('02', 'API', new Set(three.map((x) => JSON.stringify(x.items.map((i) => i.id)))).size === 1 && three[0].items.length > 0, three.map((x) => x.items.map((i) => i.id)));
  const sa = await Promise.all(['sả', 'sa'].map((q) => s({ q })));
  rec('03', 'API', sa.every((x) => titles(x).includes('Gà rang gừng S105')), sa.map(titles));
  r = await s({ q: 'canh chua ca' });
  rec('04', 'API', titles(r)[0] === 'Canh chua cá S105' && titles(r).includes('Canh chua tôm S105'), titles(r));
  r = await s({ q: 'zzzxqj' });
  rec('05', 'API', r.status === 200 && r.totalItems === 0 && r.items.length === 0, { status: r.status, total: r.totalItems });
  const [e, n, l] = await Promise.all([s({ q: '' }), s({}), s({ q: 'a'.repeat(300) })]);
  rec('06', 'API', e.status === 200 && e.totalItems === 33 && n.totalItems === 33 && e.sort === 'NEWEST' && l.status === 200 && l.keyword.length === 100 && l.keywordTruncated === true, { blank: e.totalItems, absent: n.totalItems, sort: e.sort, longLen: l.keyword.length, truncated: l.keywordTruncated });
  const [x1, x2] = await Promise.all([s({ q: '%*<script>' }), s({ q: "'; DROP TABLE recipes;--" })]);
  rec('07', 'API', x1.status === 200 && x2.status === 200 && x1.keyword === '%*<script>' && sql('select count(*) from recipes').trim() === '35', { echo: [x1.keyword, x2.keyword], recipes: sql('select count(*) from recipes').trim() });
  const [p1, p2, p9, nw, qk, bad] = await Promise.all([s({ q: 'com tron' }), s({ q: 'com tron', page: 2 }), s({ q: 'com tron', page: 999 }), s({ q: 'com tron', sort: 'NEWEST' }), s({ sort: 'QUICKEST' }), s({ q: 'com tron', sort: 'NOPE' })]);
  const ids = new Set([...p1.items, ...p2.items].map((i) => i.id));
  const qt = qk.items.map((i) => i.totalTimeMinutes);
  rec('08', 'API paging and sort', p1.items.length === 21 && p2.items.length === 4 && ids.size === 25 && p9.page === 2 && p9.totalPages === 2 && titles(nw)[0].endsWith('01') && titles(nw)[20].endsWith('21') && qt.every((v, i) => !i || v >= qt[i - 1]) && bad.sort === 'RELEVANCE', { sizes: [p1.items.length, p2.items.length], pageSize: p1.pageSize, distinct: ids.size, page999: p9.page, newestFirst: titles(nw)[0], unknownSort: bad.sort });
  r = await s({ cuisine: 'viet-nam', difficulty: 'EASY', time: 'LE30' });
  const r2 = await s({ cuisine: 'viet-nam', difficulty: 'EASY', time: 'LE30', page: 2 });
  const all = [...r.items, ...r2.items];
  rec('09', 'API', r.totalItems === 31 && all.length === 31 && all.every((i) => i.difficulty === 'EASY' && i.totalTimeMinutes <= 30), { total: r.totalItems });
  r = await call('/recipes/' + pho);
  rec('10', 'API', r.status === 200 && r.body.ingredientGroups?.flatMap((g) => g.items).length === 2 && r.body.steps?.length === 1, { status: r.status, ingredients: r.body.ingredientGroups?.flatMap((g) => g.items).length, steps: r.body.steps?.length });
  const [h, sh, g] = await Promise.all([s({ q: 'dau phong' }, tPeanut), s({ q: 'dau phong', showHidden: 'true' }, tPeanut), s({ q: 'dau phong' })]);
  const goi = sh.items.find((i) => i.title.startsWith('Gỏi'));
  rec('12', 'API', !titles(h).some((t) => t.startsWith('Gỏi')) && h.dietary.hiddenCount === 1 && h.dietary.applied && goi?.conflicts.length === 1 && titles(g).some((t) => t.startsWith('Gỏi')) && g.dietary.profileAvailable === false, { member: h.dietary, shown: goi?.conflicts, guest: g.dietary });
  const [v, vg, vp, vr] = await Promise.all([s({ diet: 'VEGETARIAN' }), s({ diet: 'VEGAN' }), s({ diet: 'VEGETARIAN', q: 'pho bo' }), s({ diet: 'VEGETARIAN', q: 'ga rang' })]);
  rec('V1', 'API', v.totalItems === 29 && vg.totalItems === 28 && !titles(v).some((t) => /Phở bò|Canh chua|Gà/.test(t)), { vegetarian: v.totalItems, vegan: vg.totalItems });
  rec('V2', 'API', vp.totalItems === 0 && vr.totalItems === 0, { phoBo: vp.totalItems, gaRang: vr.totalItems });
  const [w, wa] = await Promise.all([s({ q: 'ga rang' }, tVeg), s({}, tVeg)]);
  rec('V3', 'API', titles(w).includes('Gà rang gừng S105') && wa.totalItems === 33 && w.dietary.hiddenCount === 0, { titles: titles(w), browse: wa.totalItems, dietary: w.dietary });
}

// ---------- UI ----------
const browser = await chromium.launch();
const ctx = async (o = {}) => { const c = await browser.newContext({ locale: 'vi-VN', viewport: { width: 1366, height: 850 }, ...o }); c.setDefaultTimeout(12000); return c; };
const status = (p) => p.locator('p[role=status]').innerText();
const shot = (p, n) => p.screenshot({ path: `${out}/${n}.png` });
const ui = {
  async main() {
    const p = await (await ctx()).newPage();
    await guard('01', 'UI', async () => { // the exact demo path: Home -> Enter -> card -> detail -> Back
      await p.goto(WEB + '/'); const b = p.getByRole('searchbox').first(); await b.fill('pho bo'); await b.press('Enter');
      await p.waitForURL(/\/search\?q=/); const t = await status(p).catch(() => null) ?? await p.locator('p[role=status]').innerText();
      rec('01', 'UI', /1 công thức cho “pho bo”/.test(t), t); await shot(p, '01-search-pho-bo'); });
    await guard('10', 'UI', async () => {
      const url = p.url(); await p.getByRole('link', { name: /Phở bò S105/ }).first().click(); await p.waitForURL('**/recipes/' + pho);
      await p.getByRole('heading', { level: 1, name: 'Phở bò S105' }).waitFor(); const txt = await p.locator('main').innerText(); await shot(p, '10-detail');
      await p.goBack(); await p.locator('p[role=status]').waitFor();
      const kw = await p.getByRole('searchbox').first().inputValue();
      rec('10', 'UI', /thịt bò/i.test(txt) && /bánh phở/i.test(txt) && /Nấu chín nguyên liệu fixture/.test(txt) && p.url() === url && kw === 'pho bo', { ingredientsAndSteps: /thịt bò/i.test(txt) && /Nấu chín/.test(txt), back: p.url(), keyword: kw }); });
  },
  async empty() {
    const p = await (await ctx()).newPage();
    await guard('05', 'UI', async () => { await p.goto(WEB + '/search?q=zzzxqj'); await p.getByRole('heading', { name: 'Không tìm thấy “zzzxqj”' }).waitFor(); await shot(p, '05-empty'); rec('05', 'UI', true, 'Không tìm thấy “zzzxqj” + gợi ý hiển thị'); });
    await guard('06', 'UI', async () => { await p.goto(WEB + '/search?q=' + 'a'.repeat(300)); await p.locator('.wk-state h2').waitFor(); const t = await p.locator('main').innerText(); await shot(p, '06-long');
      rec('06', 'UI notice (spec edge case: user is told)', /cắt|rút gọn|100 ký tự/i.test(t), { heading: (await p.locator('.wk-state h2').innerText()).length + ' chars', truncationNotice: /cắt|rút gọn|100 ký tự/i.test(t) }); });
    await guard('07', 'UI', async () => { let dialog = false; p.on('dialog', (d) => { dialog = true; d.dismiss(); }); const q = '<img src=x onerror=alert(1)>%*'; await p.goto(WEB + '/search?q=' + encodeURIComponent(q));
      await p.locator('p[role=status]').waitFor(); const imgs = await p.locator('img[src="x"]').count(); const t = await status(p); rec('07', 'UI', !dialog && imgs === 0 && t.includes(q), { dialog, imgs, text: t }); });
  },
  async paging() {
    const p = await (await ctx()).newPage();
    await guard('08', 'UI', async () => { await p.goto(WEB + '/search?q=com%20tron'); await p.getByRole('button', { name: 'Trang sau' }).focus(); await p.keyboard.press('Enter'); await p.waitForURL(/page=2/);
      await p.locator('button[aria-current=page]', { hasText: '2' }).waitFor(); await p.waitForFunction(() => document.querySelectorAll('main a[href^="/recipes/"]').length > 0);
      const u = p.url(); await p.getByRole('combobox').selectOption('NEWEST'); await p.waitForURL(/sort=NEWEST/); rec('08', 'UI', !/page=/.test(p.url()), { page2: u, afterSort: p.url() }); });
    await guard('09', 'UI', async () => { await p.goto(WEB + '/search?q=canh%20chua&difficulty=EASY&time=LE30'); const chips = p.getByLabel('Các bộ lọc đang chọn'); await chips.waitFor();
      await chips.getByRole('button').first().click(); await p.waitForFunction(() => !location.search.includes('time=')); const a = p.url(); await chips.getByRole('button', { name: 'Xóa tất cả' }).click(); await p.waitForFunction(() => !location.search.includes('difficulty=')); const b = p.url();
      await p.goto(WEB + '/'); await p.getByText('Dưới 30 phút', { exact: true }).first().click(); await p.waitForURL(/\/search\?time=LE30/);
      rec('09', 'UI', /difficulty=EASY/.test(a) && /q=canh/.test(a) && /q=canh/.test(b), { afterChip: a, afterClear: b, quick: p.url() }); });
    await guard('V1', 'UI', async () => { await p.goto(WEB + '/'); await p.getByText('Món chay', { exact: true }).first().click(); await p.waitForURL(/diet=VEGETARIAN/); await p.locator('p[role=status]').waitFor(); const t = await p.locator('main').innerText(); await shot(p, 'V1-vegetarian'); rec('V1', 'UI', /29 công thức/.test(t) && !/Phở bò|Canh chua|Gà rang/.test(t), await status(p)); });
  },
  async peanut() {
    const p = await (await ctx()).newPage();
    await guard('12', 'UI', async () => { await p.goto(WEB + '/login'); await p.locator('input[type=email]').fill('s105-peanut@review.local'); await p.locator('input[type=password]').first().fill(PW); await p.keyboard.press('Enter'); await p.waitForURL((u) => !u.pathname.startsWith('/login'));
      await p.waitForTimeout(800); const h = p.getByRole('searchbox').first(); await h.fill('dau phong'); await h.press('Enter'); await p.waitForURL(/\/search\?q=/); const btn = p.getByRole('button', { name: 'Hiện cho lần tìm này' }); await btn.waitFor(); const t = await p.locator('main').innerText(); await shot(p, '12-hidden'); await btn.click(); await p.waitForURL(/showHidden=true/); await p.getByText('Gỏi đậu phộng S105').first().waitFor(); const t2 = await p.locator('main').innerText(); await shot(p, '12-shown');
      rec('12', 'UI, search box after sign-in', /1 món|đều bị ẩn/.test(t) && !/Gỏi đậu phộng S105/.test(t) && /Đang hiện 1 món không hợp hồ sơ/.test(t2) && /Có Đậu phộng/i.test(t2), { hidden: /Đã ẩn[^\n]*|Cả \d+ món[^\n]*/.exec(t)?.[0], shown: /Đang hiện[^\n]*/.exec(t2)?.[0], badge: /Có Đậu phộng/i.exec(t2)?.[0] }); });
    await guard('12', 'UI, page reload', async () => { let seen = 0; for (let i = 0; i < 3; i++) { await p.goto(WEB + '/search?q=dau%20phong'); await p.locator('p[role=status]').waitFor(); await p.waitForTimeout(1500); if (await p.getByText('Gỏi đậu phộng S105').count()) seen++; } await shot(p, '12-reload'); rec('12', 'UI, page reload', seen === 0, { allergenDishShown: seen + '/3 reloads' }); });
    await guard('EDIT-PROFILE', 'UI', async () => { await p.waitForTimeout(500); const sb = p.getByRole('searchbox').first(); await sb.fill('goi'); await sb.press('Enter'); await p.getByRole('button', { name: 'Sửa hồ sơ ăn uống' }).click(); await p.waitForURL(/profile/); await p.waitForTimeout(800); const t = await p.locator('body').innerText(); await shot(p, 'edit-profile-link'); rec('EDIT-PROFILE', 'UI', new URL(p.url()).pathname === '/profile/dietary', { url: p.url(), text: t.replace(/\s+/g, ' ').slice(0, 200) }); });
  },
  async a11y() {
    const p = await (await ctx()).newPage();
    await guard('A1', 'UI', async () => { await p.goto(WEB + '/search?q=com%20tron'); await p.locator('nav[aria-label="Phân trang"]').waitFor(); const seq = []; let noFocus = 0;
      for (let i = 0; i < 110; i++) { await p.keyboard.press('Tab'); const f = await p.evaluate(() => { const e = document.activeElement; if (!e || e === document.body) return null; const vis = (n) => { const c = getComputedStyle(n); return (c.outlineStyle !== 'none' && parseFloat(c.outlineWidth) > 0) || c.boxShadow !== 'none'; }; let n = e, ok = false; for (let k = 0; k < 4 && n; k++, n = n.parentElement) ok ||= vis(n); return { n: (e.getAttribute('aria-label') || e.innerText || e.tagName).trim().slice(0, 40), ok }; }); if (!f) break; seq.push(f.n); if (!f.ok) noFocus++; if (f.n === 'Trang sau') break; }
      const o = ['Tìm kiếm', 'Bộ lọc', 'Trang sau'].map((n) => seq.indexOf(n)); rec('A1', 'UI', o.every((v, i) => v >= 0 && (!i || v > o[i - 1])) && noFocus === 0, { stops: seq.length, order: o, withoutIndicator: noFocus }); });
    await guard('A3', 'UI', async () => { const bad = await p.evaluate(() => [...document.querySelectorAll('button,input,select,a[href]')].filter((e) => e.offsetParent && !(e.getAttribute('aria-label') || e.getAttribute('aria-labelledby') || e.innerText?.trim() || e.labels?.length || e.title || e.querySelector('img[alt]:not([alt=""]),[aria-label]'))).map((e) => e.outerHTML.slice(0, 120))); const live = await p.locator('p[role=status][aria-live=polite]').innerText(); rec('A3', 'DOM only', bad.length === 0 && /25 công thức/.test(live), { unnamed: bad, live }); });
    const m = await (await ctx({ viewport: { width: 600, height: 800 } })).newPage();
    await guard('A2', 'UI', async () => { await m.goto(WEB + '/search?q=canh%20chua'); await m.locator('p[role=status]').waitFor(); const b = m.getByRole('button', { name: 'Bộ lọc', exact: true }); const u = m.url(); await b.click(); const d = m.getByRole('dialog'); await d.waitFor(); const inside = await d.evaluate((e) => e.contains(document.activeElement)); await shot(m, 'A2-sheet'); await m.keyboard.press('Escape'); await d.waitFor({ state: 'detached' }); const back = await b.evaluate((e) => e === document.activeElement); rec('A2', 'UI', inside && back && m.url() === u, { inside, focusBack: back, urlSame: m.url() === u }); });
  },
};
await Promise.all([guard('API', 'run', api), ...Object.values(ui).map((f) => f())]);

// ---------- state-changing cases, after the others ----------
await guard('11', 'API', async () => {
  const before = await s({ q: 'xeo' });
  const envAdmin = dk('exec', APP, 'printenv', 'WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD').trim();
  const a = await call('/auth/login', { method: 'POST', body: { email: 'admin@review.local', password: envAdmin, rememberMe: false } });
  const ver = +sql(`select version from recipes where id=${pend}`);
  const r = await call(`/admin/moderation/recipes/${pend}/approve`, { method: 'POST', token: a.body.accessToken, body: { expectedVersion: ver } });
  const t0 = Date.now(); const after = await Promise.all(['xeo', 'BÁNH XÈO'].map((q) => s({ q })));
  rec('11', 'API', before.totalItems === 0 && r.status === 200 && after.every((x) => x.items[0]?.id === pend), { before: before.totalItems, approve: r.status, after: after.map(titles), ms: Date.now() - t0 });
});
await guard('08', 'TOP_RATED', async () => {
  const [a, b, c, d] = sql("select id from recipes where status='PUBLISHED' order by id limit 4").trim().split('\n').map(Number);
  sql(`update recipes set rating_avg=4.2, review_count=5 where id=${a}; update recipes set rating_avg=4.8, review_count=3 where id=${b}; update recipes set rating_avg=5.0, review_count=1 where id=${c}; update recipes set rating_avg=4.2, review_count=9 where id=${d};`);
  const r = await s({ sort: 'TOP_RATED' }); const got = r.items.slice(0, 4).map((i) => i.id);
  rec('08', 'TOP_RATED order (ratings set by SQL)', JSON.stringify(got) === JSON.stringify([b, d, a, c]), { got, expected: [b, d, a, c] });
});
await guard('A4', 'UI', async () => {
  const p = await (await ctx()).newPage(); await p.goto(WEB + '/search?q=pho'); await p.locator('p[role=status]').waitFor();
  dk('stop', '-t', '5', APP); const t0 = Date.now(); const b = p.getByRole('searchbox').first(); await b.fill('canh chua'); await b.press('Enter');
  const err = p.getByText('Không tải được kết quả'); let shownAfter = null; let stale = null;
  try { await err.waitFor({ timeout: 15000 }); shownAfter = Date.now() - t0; } catch { stale = (await p.locator('main').innerText()).slice(0, 300); }
  await shot(p, 'A4-stale-page');
  // fresh page load while the backend is down
  const q = await (await ctx()).newPage(); const t1 = Date.now(); await q.goto(WEB + '/search?q=canh%20chua'); let fresh = null;
  try { await q.getByText('Không tải được kết quả').waitFor({ timeout: 60000 }); fresh = Date.now() - t1; } catch { /* recorded as null */ }
  await shot(q, 'A4-fresh-page'); dk('start', APP);
  for (let i = 0; i < 90; i++) { if (dk('inspect', '-f', '{{.State.Health.Status}}', APP).trim() === 'healthy') break; await new Promise((z) => setTimeout(z, 1000)); }
  await q.getByRole('button', { name: 'Thử lại' }).click(); await q.locator('p[role=status]').waitFor(); const t = await status(q);
  rec('A4', 'UI, page opened while backend down', fresh !== null && /canh chua/.test(t), { errorAfterMs: fresh, afterRetry: t });
  rec('A4', 'UI, new search on a page that already had results', shownAfter !== null, { errorAfterMs: shownAfter, stillOnScreen: stale });
});
await browser.close();
fs.writeFileSync(`${out}/results.json`, JSON.stringify({ sha: '84f1c173daece94b07fe89c92b7185463cec93a6', run: new Date().toISOString(), aiMode: 'mock', results }, null, 2) + '\n');
const flat = Object.values(results).flat(); console.log(`checks ${flat.length}, failed ${flat.filter((x) => !x.pass).length}`);
