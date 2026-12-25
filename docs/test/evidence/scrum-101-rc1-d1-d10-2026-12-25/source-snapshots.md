# SCRUM-101 · Bản lưu mã nguồn của hai lượt tự động

Ba đoạn mã bên dưới được lưu nguyên văn từ [commit 76c2dadf](https://github.com/ThanhDu14/WikiCook/tree/76c2dadf96bdfde515f240685533ca0d9bc3132c/docs/test/evidence/scrum-101-rc1-d1-d10-2026-12-25/) để đối chiếu với [kết quả của Hiển](../../scrum-101-rc1-d1-d10-check-2026-12-25.md). Đây là bản lưu phục vụ review. Dùng [phiếu tổng duyệt](../../scrum-101-rc1-2026-12-25.md) cho hai lượt của nhóm.

**Không chạy lại nguyên văn.** Các script dùng tên container, cổng, thư mục và SHA cố định của máy đã chạy. Script tạo dữ liệu sửa danh mục và tài khoản. Script database có thể xóa dữ liệu khi nhập sai tham số. SHA trong JSON do script điền sẵn. Muốn xác minh bản chạy mới, kiểm tra commit, image và dữ liệu độc lập trên môi trường biệt lập trước khi chạy.

## seed.mjs

```js
// Demo preparation of scrum-111-demo-script.md §2 on the disposable stack wk-rc1. Synthetic accounts only.
import { createRequire } from 'node:module';
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
const { chromium } = createRequire('D:/HK1_Năm 3/Nhập môn CNPM/Đồ án/WikiCook/src/frontend/package.json')('@playwright/test');
const API = 'http://localhost:3300/api/v1', MAIL = 'http://localhost:8325/api/v1', PW = 'Banhmi-Rc1-2026', DB = 'wk-rc1-db-1';
const sql = (q) => execFileSync('docker', ['exec', '-i', DB, 'sh', '-c', 'psql -X -At -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'], { input: q, encoding: 'utf8' }).trim();
const env = (k) => execFileSync('docker', ['exec', 'wk-rc1-app-1', 'printenv', k], { encoding: 'utf8' }).trim();
async function call(path, method = 'GET', token, body, form) {
  const r = await fetch(API + path, { method, headers: { 'X-WikiCook-Client': 'web', ...(body ? { 'Content-Type': 'application/json' } : {}), ...(token ? { Authorization: 'Bearer ' + token } : {}) }, body: form ?? (body && JSON.stringify(body)) });
  const t = await r.text(); if (!r.ok) throw new Error(`${method} ${path} ${r.status} ${t.slice(0, 400)}`);
  return t ? JSON.parse(t) : null;
}
const login = async (email, password = PW) => (await call('/auth/login', 'POST', null, { email, password, rememberMe: false })).accessToken;
async function member(alias, name) {
  const email = `${alias}@review.local`;
  await call('/auth/register', 'POST', null, { displayName: name, email, password: PW, confirmPassword: PW });
  let tok; for (let i = 0; i < 60 && !tok; i++) {
    const l = await (await fetch(`${MAIL}/search?query=${encodeURIComponent('to:' + email)}`)).json();
    if (l.messages?.length) tok = /token=([\w.-]+)/.exec((await (await fetch(`${MAIL}/message/${l.messages[0].ID}`)).json()).Text)?.[1];
    if (!tok) await new Promise((z) => setTimeout(z, 250));
  }
  await call('/auth/verification/confirm', 'POST', null, { token: tok });
  return login(email);
}
// photos: drawn locally, no third-party image
const b = await chromium.launch(); const pg = await b.newPage({ viewport: { width: 1200, height: 800 } });
for (const [f, e, c] of [['cover', '🥕🍚', '#f4b266'], ['cooksnap', '🍲🥕', '#8fbf7f']]) {
  await pg.setContent(`<body style="margin:0;height:800px;display:grid;place-items:center;background:${c};font-size:260px">${e}</body>`);
  await pg.screenshot({ path: `${f}.jpg`, type: 'jpeg', quality: 85 });
}
await b.close();
const adminEmail = env('WIKICOOK_BOOTSTRAP_ADMIN_EMAIL'), adminPw = env('WIKICOOK_BOOTSTRAP_ADMIN_PASSWORD');
const admin = await login(adminEmail, adminPw);
const [mod, author, planner, cook] = await Promise.all([member('mod', 'Mod Demo'), member('author', 'Tác giả Demo'), member('planner', 'Planner Demo'), member('cook', 'Cook Demo'), member('khoa', 'Khóa Demo')]);
await call('/auth/reauthenticate', 'POST', admin, { password: adminPw });
await call(`/admin/users/${sql("select id from users where email='mod@review.local'")}/role`, 'PATCH', admin, { role: 'MODERATOR' });
const { aisleCategories: aisles } = await call('/admin/taxonomies/lookups', 'GET', admin); console.log('aisles', aisles.map((a) => a.nameVi).join(', '));
const veg = aisles.find((a) => /rau|củ/i.test(a.nameVi)), dry = aisles.find((a) => /gạo|khô|ngũ cốc|mì/i.test(a.nameVi) && a.id !== veg.id);
const iid = (n) => +sql(`select id from ingredients where name='${n}'`), carrot = iid('Cà rốt'), rice = iid('Gạo');
for (const [id, name, a] of [[carrot, 'Cà rốt', veg], [rice, 'Gạo', dry]]) await call(`/admin/taxonomies/ingredients/${id}`, 'PUT', admin, { name, kind: 'PLANT', aisleCategoryId: a.id, allergenIds: [], active: true });
const v = (await call('/me/dietary-profile', 'GET', planner)).version;
await call('/me/dietary-profile', 'PUT', planner, { allergenIds: [+sql("select id from allergens where code='PEANUT'")], excludedIngredientIds: [iid('Ngò'), iid('Ngò rí')], dietType: 'NONE', preferredCuisineIds: [], householdSize: 3, maxCookTimeMinutes: null, version: v });
const o = await call('/recipes/editor/options', 'GET', author); const g = o.units.find((u) => (u.code ?? u.symbol ?? u.name) === 'g' || u.name === 'g' || u.nameVi === 'g') ?? o.units.find((u) => /gram|gam/i.test(JSON.stringify(u))); console.log('unit', g);
async function recipe(tok, title, cover) {
  const d = await call('/recipes', 'POST', tok, { clientDraftId: crypto.randomUUID() });
  const s = await call(`/recipes/${d.id}/draft`, 'PUT', tok, { version: d.version, lastWizardStep: 1,
    general: { title, description: 'Cơm nấu cùng cà rốt, dễ làm cho bữa sáng.', cuisineId: o.cuisines[0].id, categoryId: o.categories[0].id, methodIds: o.methods.length ? [o.methods[0].id] : [], tagIds: [], difficulty: 'EASY', servings: 2, prepTimeMinutes: 5, cookTimeMinutes: 15 },
    ingredients: [[carrot, '100'], [rice, '150']].map(([ingredientId, quantityText]) => ({ ingredientId, unitId: g.id, quantityText, optional: false })), equipmentIds: [],
    steps: [{ content: 'Rửa sạch cà rốt, thái hạt lựu.', timerSeconds: null }, { content: 'Cho gạo và cà rốt vào nồi, nấu chín.', timerSeconds: 60 }], video: null });
  if (cover) { const f = new FormData(); f.append('file', new Blob([fs.readFileSync('cover.jpg')], { type: 'image/jpeg' }), 'cover.jpg'); await call(`/recipes/${d.id}/cover`, 'POST', tok, null, f); }
  return cover ? call(`/recipes/${d.id}/draft`, 'GET', tok) : { ...s, id: d.id };
}
const draft = await recipe(author, 'Cơm cà rốt Tổng Duyệt RC1');
const backup = await recipe(author, 'Cơm dự phòng RC1', true), pending = await recipe(cook, 'Món chờ duyệt dự phòng RC1', true);
await call(`/recipes/${backup.id}/submit`, 'POST', author, { version: backup.version });
await call(`/recipes/${pending.id}/submit`, 'POST', cook, { version: pending.version });
const m = await call(`/admin/moderation/recipes/${backup.id}`, 'GET', mod);
await call(`/admin/moderation/recipes/${backup.id}/approve`, 'POST', mod, { expectedVersion: m.version });
const rf = new FormData(); rf.append('rating', '5'); rf.append('comment', 'Món dự phòng, nấu nhanh và dễ ăn.');
await call(`/recipes/${backup.id}/reviews`, 'POST', planner, null, rf).catch((e) => console.log('REVIEW', e.message));
fs.writeFileSync('ids.json', JSON.stringify({ draft: draft.id, backup: backup.id, pending: pending.id, allergen: 273 }));
console.log(fs.readFileSync('ids.json', 'utf8'), sql("select id,title,status from recipes where id>6390; select email,role from users"));
```

## db.sh

```bash
# usage: db.sh save|restore   (disposable stack wk-rc1 only)
set -e
D=wk-rc1-db-1; A=wk-rc1-app-1; [ "$1" = save ] && F=wikicook T=wikicook_ready || { F=wikicook_ready; T=wikicook; }
docker stop -t 10 $A >/dev/null
printf "DROP DATABASE IF EXISTS $T;\nCREATE DATABASE $T TEMPLATE $F;\n" | MSYS_NO_PATHCONV=1 docker exec -i $D sh -c 'psql -X -q -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d postgres'
docker start $A >/dev/null; for i in $(seq 1 90); do [ "$(docker inspect -f '{{.State.Health.Status}}' $A)" = healthy ] && echo "$1 ok" && exit 0; sleep 1; done; echo TIMEOUT; exit 1
```

## d1d10.mjs

```js
// D1-D10 of scrum-111-demo-script.md in a real browser. usage: node d1d10.mjs <runNo> <outDir>
// Speech recognition is replaced by a stub: the voice checks prove command handling, not the microphone.
import { createRequire } from 'node:module';
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
const { chromium } = createRequire('D:/HK1_Năm 3/Nhập môn CNPM/Đồ án/WikiCook/src/frontend/package.json')('@playwright/test');
const [run, out] = process.argv.slice(2); const WEB = 'http://localhost:3300', MAIL = 'http://localhost:8325/api/v1', PW = 'Banhmi-Rc1-2026';
const ids = JSON.parse(fs.readFileSync('ids.json', 'utf8')), R = ids.draft, TITLE = 'Cơm cà rốt Tổng Duyệt RC1';
fs.mkdirSync(out, { recursive: true });
const sql = (q) => execFileSync('docker', ['exec', '-i', 'wk-rc1-db-1', 'sh', '-c', 'psql -X -At -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'], { input: q, encoding: 'utf8' }).trim();
const results = [], started = new Date();
const rec = (d, check, pass, actual) => { results.push({ step: d, check, pass: !!pass, actual }); console.log(pass ? 'PASS' : 'FAIL', d, check, JSON.stringify(actual ?? null).slice(0, 420)); };
const times = {}, notes = [];
async function step(d, page, fn) { const t = Date.now(); try { await fn(); } catch (e) { rec(d, 'completed', false, String(e.message).replace(/\x1b\[\d+m/g, '').split('\n').slice(0, 6).join(' | ')); await page.screenshot({ path: `${out}/${d}-FAIL.png` }).catch(() => {}); } times[d] = (times[d] ?? 0) + Math.round((Date.now() - t) / 100) / 10; }
const b = await chromium.launch({ args: ['--autoplay-policy=no-user-gesture-required'] });
const ctxs = [], errors = [];
async function open(name) { const c = await b.newContext({ baseURL: WEB, locale: 'vi-VN', timezoneId: 'Asia/Ho_Chi_Minh', viewport: { width: 1366, height: 900 }, recordVideo: { dir: `${out}/video`, size: { width: 1366, height: 900 } } });
  c.setDefaultTimeout(7000); const p = await c.newPage(); ctxs.push([name, c, p]);
  p.on('response', (r) => { if (r.status() >= 500) errors.push(`${name} ${r.status()} ${new URL(r.url()).pathname}`); }); p.on('pageerror', (e) => errors.push(`${name} pageerror ${e.message.slice(0, 200)}`)); return p; }
async function signIn(p, email, pw = PW) { await p.goto('/login'); await p.locator('input[type=email]').fill(email); await p.locator('input[type=password]').first().fill(pw); await p.keyboard.press('Enter'); await p.waitForURL((u) => !u.pathname.startsWith('/login')); }
const shot = (p, n, full) => p.screenshot({ path: `${out}/${n}.png`, fullPage: !!full });
const btn = (p, name, exact = true) => p.getByRole('button', { name, exact });
const see = (p, t, o = {}) => p.getByText(t, o).first().waitFor();

const guest = await open('guest'), locked = await open('locked'), cook = await open('cook'), planner = await open('planner'), author = await open('author'), mod = await open('mod');
await cook.addInitScript(() => { class S { start() { window.__sr = this; } stop() { this.onend?.(); } } window.SpeechRecognition = S; window.webkitSpeechRecognition = S; });
await Promise.all([signIn(cook, 'cook@review.local'), signIn(planner, 'planner@review.local'), signIn(author, 'author@review.local'), signIn(mod, 'mod@review.local')]);

await step('D1', guest, async () => {
  const t0 = Date.now(); await guest.goto('/register');
  await guest.getByLabel('Tên hiển thị').fill('Người Mới'); await guest.getByLabel('Email').fill('moi@review.local');
  await guest.getByLabel('Mật khẩu', { exact: true }).fill(PW); await guest.getByLabel('Nhập lại mật khẩu').fill(PW);
  await btn(guest, 'Tạo tài khoản').click(); await see(guest, 'Kiểm tra hộp thư');
  let tok; for (let i = 0; i < 60 && !tok; i++) { const l = await (await fetch(`${MAIL}/search?query=${encodeURIComponent('to:moi@review.local')}`)).json(); const m = l.messages?.find((x) => Date.parse(x.Created) > t0 - 2000);
    if (m) tok = /https?:\/\/\S*token=[\w.-]+/.exec((await (await fetch(`${MAIL}/message/${m.ID}`)).json()).Text)?.[0]; if (!tok) await guest.waitForTimeout(250); }
  await guest.goto(tok); await see(guest, 'Email đã được xác minh'); await shot(guest, 'D1-verified'); rec('D1', 'register and verify by e-mail', true);
});
await step('D1', guest, async () => {
  await guest.goto('/'); await guest.getByRole('link', { name: 'Viết công thức' }).or(btn(guest, 'Viết công thức')).first().click(); await see(guest, 'Đăng nhập để tiếp tục'); rec('D1', 'guest sent to sign-in', true);
  const g = await guest.request.post(WEB + '/api/v1/recipes', { data: {} }); rec('D1', 'guest API answers 401', g.status() === 401, g.status());
  const [w] = await Promise.all([cook.goto('/admin'), see(cook, 'Bạn không có quyền xem trang này')]); await shot(cook, 'D1-member-denied'); rec('D1', 'member denied on /admin', true);
});
await step('D1', locked, async () => {
  const st = []; locked.on('response', (r) => { if (r.url().endsWith('/auth/login')) st.push(r.status()); }); await locked.goto('/login'); await locked.locator('input[type=email]').fill('khoa@review.local');
  for (let i = 0; i < 5; i++) { await locked.locator('input[type=password]').first().fill('Sai-mat-khau-1'); await Promise.all([locked.waitForResponse((r) => r.url().endsWith('/auth/login')), locked.keyboard.press('Enter')]); if (i < 4) await see(locked, 'Sai 5 lần liên tiếp'); }
  await see(locked, /Đăng nhập tạm khóa đến/); await shot(locked, 'D1-locked'); rec('D1', 'locked after 5 wrong passwords', st.length === 5 && st[4] === 423, st);
  await planner.goto('/profile/dietary'); await see(planner, 'Đậu phộng'); await see(planner, /Ngò/); await shot(planner, 'D1-profile'); rec('D1', 'dietary profile shown', true);
});
await step('D6', author, async () => {
  await author.goto('/me/recipes'); await author.getByRole('link', { name: 'Tiếp tục chỉnh sửa' }).or(btn(author, 'Tiếp tục chỉnh sửa')).first().click(); await author.waitForURL(`**/recipes/${R}/edit`);
  await author.locator('input[type=file]').first().setInputFiles('cover.jpg'); await author.locator('img[src]').first().waitFor();
  await btn(author, 'Lưu nháp').click(); await see(author, /Đã lưu lúc/); await author.waitForTimeout(800); await author.reload(); await author.getByLabel('Tên công thức').waitFor();
  const cover = await author.locator('main img').first().evaluate((i) => i.complete && i.naturalWidth > 0 ? 't' : 'f'); rec('D6', 'draft and cover kept after reload', (await author.getByLabel('Tên công thức').inputValue()) === TITLE && cover === 't', { cover }); await shot(author, 'D6-draft');
  for (let i = 0; i < 6 && !(await btn(author, 'Gửi duyệt').isVisible()); i++) { await btn(author, 'Tiếp').click(); await author.waitForTimeout(250); }
  await shot(author, 'D6-review', true); await btn(author, 'Gửi duyệt').click(); await btn(author, 'Xác nhận gửi duyệt').click(); await see(author, 'Công thức đã được gửi duyệt.');
  await author.goto('/me/recipes?status=PENDING'); await see(author, TITLE); await shot(author, 'D6-pending'); rec('D6', 'submitted, listed as pending', sql(`select status from recipes where id=${R}`) === 'PENDING');
});
await step('D10', mod, async () => {
  await mod.goto('/admin/moderation'); await see(mod, TITLE); await mod.getByRole('row').filter({ hasText: TITLE }).getByText('Xem chi tiết').click(); await btn(mod, 'Duyệt và đăng').click(); await mod.waitForTimeout(400);
  const dlg = mod.getByRole('dialog'); if (await dlg.count()) await dlg.getByRole('button').last().click();
  for (let i = 0; i < 20 && sql(`select status from recipes where id=${R}`) !== 'PUBLISHED'; i++) await mod.waitForTimeout(250);
  rec('D10', 'recipe approved', sql(`select status from recipes where id=${R}`) === 'PUBLISHED'); await shot(mod, 'D10-approved');
  await guest.goto('/'); const s = guest.locator('main').getByRole('searchbox').first(); await s.fill(TITLE); await s.press('Enter'); await guest.waitForURL('**/search?*'); await guest.locator(`a[href="/recipes/${R}"]`).first().click(); await guest.getByRole('heading', { name: TITLE }).first().waitFor(); await guest.getByRole('heading', { name: /Đánh giá/ }).first().waitFor(); await shot(guest, 'D10-guest-detail'); rec('D10', 'guest finds and opens it', true);
});
if (+run === 0 && results.some((x) => !x.pass)) { await b.close(); process.exit(1); }
await step('D2', planner, async () => {
  await planner.goto('/'); const s = planner.locator('main').getByRole('searchbox').first(); await s.fill('trứng, cà chua'); await s.press('Enter'); await planner.waitForURL('**/search?*'); await see(planner, /công thức cho/);
  const before = await planner.getByText(/công thức cho/).first().innerText();
  await btn(planner, 'Bộ lọc', false).first().click(); const fd = planner.getByRole('dialog', { name: 'Bộ lọc' }); await btn(fd, 'Dưới 30 phút').click(); await btn(fd, 'Dễ').click(); await planner.waitForTimeout(600); await fd.getByRole('button', { name: /^Hiện .* kết quả/ }).click(); await planner.waitForTimeout(800); const u = new URL(planner.url());
  const r = await planner.request.get(WEB + '/api/v1/recipes/search' + u.search); const j = await r.json();
  rec('D2', 'filters applied, all results easy and at most 30 minutes', /LE30/.test(u.search) && /EASY/.test(u.search) && j.totalItems > 0 && j.items.every((i) => i.totalTimeMinutes <= 30 && i.difficulty === 'EASY'), { before, after: await planner.getByText(/công thức cho/).first().innerText(), url: u.search, hidden: await planner.getByText(/Đã ẩn/).first().innerText().catch(() => null) }); await shot(planner, 'D2-search');
});
await step('D9', planner, async () => {
  await planner.goto(`/recipes/${ids.allergen}`); await see(planner, 'Có trong hồ sơ dị ứng của bạn'); rec('D9', 'peanut warning matches the profile', true);
  await see(planner, /Chưa có số liệu dinh dưỡng|Đang tính số liệu|kcal/); const t = await planner.locator('main').innerText(); const kcal = /\d+\s*kcal/.exec(t)?.[0] ?? null;
  rec('D9', 'kcal and macros per serving shown', !!kcal, { kcal, notice: /Chưa có số liệu dinh dưỡng|Đang tính số liệu dinh dưỡng…?/.exec(t)?.[0] ?? null }); await shot(planner, 'D9-allergen', true);
});
await step('D8', planner, async () => {
  await planner.goto(`/recipes/${R}`); await btn(planner, 'Lưu công thức').first().click(); await planner.getByText('Lưu vào bộ sưu tập').or(planner.getByText('Thêm vào bộ sưu tập')).first().click();
  const d = planner.getByRole('dialog'); await d.getByText('Tạo bộ sưu tập mới').click(); await d.getByRole('textbox').fill('Thử cuối tuần'); await btn(d, 'Tạo').click(); await planner.waitForTimeout(700); await btn(d, 'Xong').click();
  await planner.goto('/saved'); await planner.getByRole('link', { name: /Thử cuối tuần/ }).first().click(); await see(planner, TITLE); await planner.reload(); await see(planner, TITLE); await shot(planner, 'D8-collection'); rec('D8', 'recipe kept in the new collection after reload', true, planner.url().replace(WEB, ''));
});
let draftNames = [];
await step('D4', planner, async () => {
  await planner.goto('/meal-planner').catch(() => {}); if (!(await planner.getByRole('table', { name: 'Thực đơn' }).waitFor({ timeout: 5000 }).then(() => 1, () => 0))) await planner.getByRole('link', { name: 'Thực đơn' }).first().click();
  await btn(planner, 'Tuần sau').first().click(); await planner.waitForTimeout(700); await planner.getByRole('button', { name: /^Thêm món: Thứ Hai, bữa sáng/ }).or(planner.getByRole('cell', { name: /Thứ Hai, bữa sáng/ }).getByRole('button')).first().click();
  const d = planner.getByRole('dialog'); await d.getByRole('searchbox').or(d.getByRole('textbox')).first().fill(TITLE); await d.getByRole('listitem').filter({ hasText: TITLE }).or(d.locator('div').filter({ hasText: TITLE })).last().waitFor(); await planner.waitForTimeout(900); await btn(d, 'Chọn').first().click();
  await see(planner, /20 phút\s*·\s*3 phần/); await shot(planner, 'D4-manual-dish'); rec('D4', 'dish added by hand for 3 portions', true);
});
await step('D3', planner, async () => {
  await btn(planner, 'Tạo bằng AI').first().click(); const d = planner.getByRole('dialog'); const meals = d.getByRole('group', { name: 'Bữa' }); for (const m of ['Sáng', 'Trưa', 'Tối']) { const x = btn(meals, m); if (((await x.getAttribute('aria-pressed')) === 'true') !== (m === 'Tối')) await x.click(); }
  await see(d, '3 người'); await shot(planner, 'D3-dialog'); await btn(d, 'Tạo thực đơn').click(); await planner.getByText('7 món mới').waitFor({ timeout: 40000 });
  const bar = planner.getByRole('region', { name: 'Bản nháp AI · chưa lưu' }); const title = await bar.locator('strong').first().innerText(); rec('D3', '7 dinners drafted, no AI provider', title === 'Tạo tự động, không dùng AI', { title }); await shot(planner, 'D3-draft');
  const cell = planner.locator('[aria-label^="Thứ Hai, bữa tối"]').first(); const old = await cell.innerText(); await cell.click(); const menu = planner.getByRole('dialog'); await planner.waitForTimeout(400);
  const swap = menu.getByRole('button', { name: 'Đổi món' }); if (await swap.count()) await swap.click(); await planner.getByTestId('swap-name').first().waitFor(); await btn(planner.getByRole('dialog').last(), 'Chọn').first().click(); await planner.waitForTimeout(500); const now = await cell.innerText();
  rec('D3', 'one dish swapped', now !== old, { old: old.slice(0, 80), now: now.slice(0, 80) }); await btn(planner, 'Lưu thực đơn').click(); await see(planner, 'Nhập từ thực đơn tuần');
  const conflicts = sql(`select count(*) from meal_plan_items mi join meal_plans p on p.id=mi.meal_plan_id join users u on u.id=p.user_id join recipe_ingredients ri on ri.recipe_id=mi.recipe_id left join ingredient_allergens ia on ia.ingredient_id=ri.ingredient_id join ingredients i on i.id=ri.ingredient_id left join allergens a on a.id=ia.allergen_id where u.email='planner@review.local' and (a.code='PEANUT' or i.name in ('Ngò','Ngò rí'))`);
  const n = sql(`select count(*) from meal_plan_items mi join meal_plans p on p.id=mi.meal_plan_id join users u on u.id=p.user_id where u.email='planner@review.local'`); rec('D3', 'plan saved, no peanut or ngò in the 8 dishes', n === '8' && conflicts === '0', { dishes: n, conflicts });
});
await step('D4', planner, async () => {
  const d = planner.getByRole('dialog'); await see(d, '8 món trong tuần'); const amount = (n) => d.getByRole('row').filter({ has: planner.getByRole('checkbox', { name: n, exact: true }) }).locator('td').nth(1).innerText(); const g = (s) => +(/([\d.,]+)\s*g/.exec(s)?.[1].replace('.', '').replace(',', '.') ?? NaN);
  const c0 = await amount('Cà rốt'), r0 = await amount('Gạo'); for (let i = 0; i < 6; i++) await btn(d, `Thêm khẩu phần ${TITLE}`).click(); const c1 = await amount('Cà rốt'), r1 = await amount('Gạo'); await shot(planner, 'D4-import');
  rec('D4', 'scaling 3 to 6 people adds 150 g carrot and 225 g rice', g(c1) - g(c0) === 150 && g(r1) - g(r0) === 225, { carrot: [c0, c1], rice: [r0, r1] }); await btn(d, 'Nhập nguyên liệu').click(); await see(planner, /Đã mua 0\/\d+ món/);
  const tick = async (root) => { const x = root.getByRole('listitem').filter({ has: planner.getByRole('checkbox', { checked: false }) }).first().getByRole('checkbox'); await Promise.all([planner.waitForResponse((r) => r.request().method() !== 'GET' && /shopping/.test(r.url())), x.click({ force: true })]); await planner.getByText('Đang lưu trạng thái đã mua…').waitFor({ state: 'hidden' }); };
  await tick(planner.locator('main')); const by = planner.getByText('Đi chợ (gộp theo quầy)', { exact: true }).first(); await by.click(); await planner.getByRole('region', { name: 'Rau củ & Trái cây' }).waitFor(); await tick(planner.locator('main')); await planner.reload(); await see(planner, /Đã mua 2\/\d+ món/);
  const done = await planner.getByText(/Đã mua 2\/\d+ món/).first().innerText(); await shot(planner, 'D4-aisles', true); await planner.getByText('Theo món', { exact: true }).first().click(); const six = await planner.getByRole('region', { name: TITLE }).innerText(); rec('D4', 'two ticks kept after reload, dish says 6 người', /6 người/.test(six), { done });
});
await step('D5', cook, async () => {
  await cook.goto(`/recipes/${R}`); await cook.getByRole('link', { name: 'Bắt đầu nấu' }).or(btn(cook, 'Bắt đầu nấu')).first().click(); await see(cook, 'Bước 1 / 2'); const blur = () => cook.evaluate(() => document.activeElement?.blur());
  await blur(); await cook.keyboard.press('ArrowRight'); await see(cook, 'Bước 2 / 2'); await cook.keyboard.press('ArrowLeft'); await see(cook, 'Bước 1 / 2'); await cook.keyboard.press('Space'); await see(cook, 'Bước 2 / 2'); rec('D5', 'keyboard moves between steps', true);
  await cook.getByRole('button', { name: /1 phút.*Theo công thức/ }).first().click(); await see(cook, /Bộ đếm giờ \(1\)/);
  const say = (t) => cook.evaluate((x) => { const r = [{ transcript: x, confidence: 0.95 }]; r.isFinal = true; window.__sr.onresult({ resultIndex: 0, results: [r] }); }, t); const mic = async () => { await btn(cook, 'Bật nhận diện giọng nói').click(); await btn(cook, 'Đang lắng nghe...').waitFor(); };
  await mic(); await say('hẹn giờ hai mươi giây'); const d = cook.getByRole('dialog'); await see(d, 'Thêm bộ đếm giờ mới'); await btn(d, 'Bắt đầu').click(); await see(cook, /Bộ đếm giờ \(2\)/); const clocks = async () => (await cook.locator('.font-mono').allInnerTexts()).filter((x) => /\d:\d\d/.test(x)); const a = await clocks(); await cook.waitForTimeout(2500); const z = await clocks();
  await shot(cook, 'D5-two-timers'); rec('D5', 'two timers run at the same time', a.length >= 2 && a[0] !== z[0] && a[1] !== z[1], { a, z });
  await mic(); await say('bước trước'); await see(cook, 'Bước 1 / 2'); await say('tiếp theo'); await see(cook, 'Bước 2 / 2'); rec('D5', 'voice commands handled (speech recognition simulated)', true);
  await cook.getByText(/Đã quá hạn/).first().waitFor({ timeout: 30000 }); await shot(cook, 'D5-alarm'); await cook.mouse.click(5, 450); await cook.waitForTimeout(500); while (await btn(cook, 'Xóa').count()) { await btn(cook, 'Xóa').first().click(); await cook.waitForTimeout(300); }
  await btn(cook, 'Hoàn thành nấu ăn', false).first().click(); await cook.waitForURL(`**/recipes/${R}*`); await see(cook, 'Chúc mừng bạn đã hoàn thành món ăn!'); await shot(cook, 'D5-finished'); rec('D5', 'finished, back on the recipe', true);
});
const COMMENT = `Tổng duyệt lượt ${run}: món dễ nấu, rất ngon.`;
await step('D7', cook, async () => {
  await btn(cook, 'Viết đánh giá & Chụp Cooksnap').click(); const d = cook.getByRole('dialog'); await d.getByRole('radio', { name: '4 sao' }).click(); await d.getByLabel('Nhận xét').fill(COMMENT); await d.locator('input[type=file]').setInputFiles('cooksnap.jpg'); await btn(d, 'Gửi đánh giá').click(); await see(cook, 'Đã gửi đánh giá. Cảm ơn bạn đã chia sẻ!'); await see(cook, COMMENT);
  const q = sql(`select rv.rating, rv.status, (select count(*) from cooksnaps c where c.review_id=rv.id) from reviews rv where rv.recipe_id=${R}`); await shot(cook, 'D7-review', true); rec('D7', '4-star review with one Cooksnap', q === '4|VISIBLE|1', q);
});
await step('D10', mod, async () => {
  await planner.goto(`/recipes/${R}`); const card = planner.getByRole('article').filter({ hasText: COMMENT }); await card.getByRole('button', { name: 'Báo cáo' }).click(); const d = planner.getByRole('dialog'); await d.getByText('Spam / quảng cáo').click(); await btn(d, 'Gửi báo cáo').click(); await see(planner, 'Cảm ơn bạn đã báo cáo.'); rec('D10', 'review reported', true);
  await mod.goto('/admin/reports'); await mod.getByRole('row').filter({ hasText: 'Spam' }).getByText('Xem', { exact: true }).first().click(); await mod.getByRole('radio', { name: 'Ẩn nội dung' }).check({ force: true }); await mod.locator('#report-resolve-reason').fill('Nội dung quảng cáo, ẩn theo quy định.'); await btn(mod, 'Xác nhận xử lý').click(); await mod.waitForURL('**/admin/reports'); await see(mod, 'Không có báo cáo mở'); notes.push({ step: 'D10', scriptExpects: 'Đã xử lý xong …', shown: await mod.getByText(/Đã xử lý xong/).count() > 0 }); await shot(mod, 'D10-resolved'); rec('D10', 'report resolved with Ẩn nội dung, queue empty', true);
  await guest.goto(`/recipes/${R}`); await see(guest, 'Chưa có điểm'); const left = await guest.getByText(COMMENT).count(); await shot(guest, 'D10-hidden', true); rec('D10', 'hidden review gone, score recomputed', left === 0 && sql(`select status from reviews where recipe_id=${R}`) === 'HIDDEN', { left });
});
const ended = new Date(); const videos = {};
for (const [n, c, p] of ctxs) { const v = p.video(); await c.close(); if (v) { const f = `${out}/video/${n}.webm`; fs.rmSync(f, { force: true }); fs.renameSync(await v.path(), f); videos[n] = `video/${n}.webm`; } }
await b.close();
const steps = Object.fromEntries(['D1', 'D2', 'D3', 'D4', 'D5', 'D6', 'D7', 'D8', 'D9', 'D10'].map((d) => { const r = results.filter((x) => x.step === d); return [d, r.length && r.every((x) => x.pass) ? 'Pass' : 'Fail']; }));
fs.writeFileSync(`${out}/results.json`, JSON.stringify({ run: +run, sha: 'f9ed936c7d8432be5c350d7b4ce7acf8ed57d3de', aiMode: execFileSync('docker', ['exec', 'wk-rc1-app-1', 'printenv', 'WIKICOOK_AI_MODE'], { encoding: 'utf8' }).trim(), started, ended, seconds: Math.round((ended - started) / 1000), voice: 'simulated', steps, stepSeconds: times, serverOrPageErrors: errors, notes, results }, null, 2) + '\n');
console.log(JSON.stringify(steps), 'errors', errors, 'seconds', Math.round((ended - started) / 1000));
```
