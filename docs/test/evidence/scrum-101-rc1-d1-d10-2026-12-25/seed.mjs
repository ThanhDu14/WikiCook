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
