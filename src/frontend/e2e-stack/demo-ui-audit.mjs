import { chromium, expect } from '@playwright/test';
import fs from 'node:fs/promises';
import path from 'node:path';
import os from 'node:os';

// Explicitly isolated local run; no trace/storage-state/password screenshots are published.
const run = (await fs.readFile(path.join(os.homedir(), '.local/state/wikicook-ui-audit/latest-run.txt'), 'utf8')).trim();
const env = Object.fromEntries((await fs.readFile(path.join(run, 'private.env'), 'utf8')).trim().split('\n').map(line => {
  const at = line.indexOf('='); return [line.slice(0, at), line.slice(at + 1)];
}));
const phase = process.env.UI_AUDIT_PHASE ?? 'baseline';
const mobile = process.env.UI_AUDIT_MOBILE === '1';
const out = path.resolve(process.env.UI_AUDIT_OUTPUT ?? `../../docs/test/evidence/scrum-94-ui-audit-2026-12-11/${phase}`);
await fs.mkdir(out, { recursive: true });
const web = 'http://127.0.0.1:13914';
const mail = 'http://127.0.0.1:18924';
const password = 'SyntheticAudit!2026';
const resumed = process.env.UI_AUDIT_RESUME ? JSON.parse(await fs.readFile(process.env.UI_AUDIT_RESUME,'utf8')) : null;
const suffix = resumed ? resumed.title.split(' ').at(-1) : Date.now().toString(36);
const title = resumed?.title ?? `Canh rau kiểm chứng giao diện ${suffix}`;
const checks = [], pictures = [], errors = [];
let recipeId = resumed?.recipeId;
const browser = await chromium.launch({ headless: true });
const contexts = [];
const primary = mobile ? { width: 360, height: 800 } : { width: 1440, height: 1000 };
async function newPage() {
  const context = await browser.newContext({ viewport: primary, locale: 'vi-VN', timezoneId: 'Asia/Ho_Chi_Minh' });
  context.setDefaultTimeout(12000); context.setDefaultNavigationTimeout(25000);
  contexts.push(context);
  const page = await context.newPage();
  page.on('pageerror', error => errors.push({ message: error.message.split('\n')[0] }));
  return page;
}
async function capture(page, name, target) {
  for (const viewport of mobile ? [primary] : [primary, { width: 1024, height: 900 }, { width: 360, height: 800 }]) {
    await page.setViewportSize(viewport);
    await page.evaluate(() => { window.scrollTo(0,0); return document.fonts.ready; });
    if(target) await page.locator(target).first().scrollIntoViewIfNeeded();
    await page.waitForTimeout(180);
    const metrics = await page.evaluate(() => ({
      viewport: innerWidth, document: document.documentElement.scrollWidth,
      headerLinks: [...document.querySelectorAll('header .wx-nav__links .wk-navlink')].filter(e=>e.getBoundingClientRect().width>0).map(e=>({text:e.textContent.trim(),lines:[...e.childNodes].filter(n=>n.nodeType===Node.TEXT_NODE&&n.textContent.trim()).map(n=>{const range=document.createRange();range.selectNodeContents(n);return range.getClientRects().length;})})),
      dialogs: [...document.querySelectorAll('[role="dialog"],dialog[open]')].map(e => {
        const r = e.getBoundingClientRect(); return { x:r.x, y:r.y, width:r.width, height:r.height, scrollHeight:e.scrollHeight, clientHeight:e.clientHeight };
      }),
      overflowing: [...document.querySelectorAll('h1,h2,button,input,select,textarea,.wx-nav__in,.wx-nav__search,.wx-split')].map(e=>{
        const r=e.getBoundingClientRect();return {tag:e.tagName,cls:String(e.className).slice(0,100),text:(e.textContent??'').trim().slice(0,70),x:r.x,y:r.y,width:r.width,height:r.height};
      }).filter(r=>r.width>0 && (r.x < -1 || r.x+r.width>innerWidth+1)).slice(0,15),
    }));
    const filename = `${name}-${viewport.width}.png`;
    await page.screenshot({ path: path.join(out, filename), fullPage: false, mask: [page.locator('input[type="password"]')] });
    pictures.push({ name, filename, ...metrics });
  }
  await page.setViewportSize(primary);
}
async function step(name, action) {
  await action(); checks.push({ name, result: 'Pass' });
  await fs.writeFile(path.join(out,'progress.json'), JSON.stringify({ checks,pictures,errors,recipeId },null,2));
}
async function login(page,email,secret=password) {
  await page.goto(`${web}/login`);
  await page.getByLabel('Email', {exact:true}).fill(email);
  await page.getByLabel('Mật khẩu', {exact:true}).fill(secret);
  await page.getByRole('button', {name:'Đăng nhập',exact:true}).click();
  await page.waitForURL(url=>url.pathname!=='/login');
}
async function register(page,displayName,email) {
  await page.goto(`${web}/register`);
  if(displayName==='Audit Author') await capture(page,'02-register-empty');
  await page.getByLabel('Tên hiển thị',{exact:true}).fill(displayName);
  await page.getByLabel('Email',{exact:true}).fill(email);
  await page.getByLabel('Mật khẩu',{exact:true}).fill(password);
  await page.getByLabel('Nhập lại mật khẩu',{exact:true}).fill(password);
  await page.getByRole('button',{name:'Tạo tài khoản',exact:true}).click();
  await expect(page.getByRole('heading',{name:'Kiểm tra hộp thư'})).toBeVisible();
  let token;
  await expect.poll(async()=>{
    const r=await page.request.get(`${mail}/api/v1/search?query=${encodeURIComponent('to:'+email)}`);
    const m=(await r.json()).messages?.[0];
    if(!m)return false;
    const detail=await (await page.request.get(`${mail}/api/v1/message/${m.ID}`)).json();
    token=/token=([A-Za-z0-9_.%-]+)/.exec(detail.Text)?.[1];return Boolean(token);
  },{timeout:20000}).toBe(true);
  const verified = page.waitForResponse(r=>r.url().includes('/auth/verification/confirm') && r.request().method()==='POST');
  await page.goto(`${web}/verify-email#token=${token}`);
  expect((await verified).ok()).toBe(true);
  await login(page,email);
}
async function api(page,url,method='GET',data) {
  const r=await page.request.fetch(web+'/api/v1'+url,{method,data});
  expect(r.ok(),`${method} ${url} -> ${r.status()}`).toBe(true);
  return r.status()===204 ? null : r.json();
}
const guest=await newPage(),author=await newPage(),admin=await newPage(),cook=await newPage();
try {
 if (!resumed) {
 await step('guest home and real UI registration/verification',async()=>{
   await guest.goto(web);await capture(guest,'01-home');
   await register(author,'Audit Author',`audit-author-${suffix}@review.local`);
   await author.goto(web+'/profile');await capture(author,'03-profile');
   await register(cook,'Audit Cook',`audit-cook-${suffix}@review.local`);
   await login(admin,env.S94_ADMIN_EMAIL,env.S94_ADMIN_PASSWORD);
   await admin.goto(web+'/admin/taxonomy');
   await admin.getByRole('button',{name:/Tạo mới/}).click();
   await admin.getByLabel('Tên hiển thị',{exact:true}).fill('Canh kiểm chứng giao diện '+suffix);
   await admin.getByRole('button',{name:'Lưu',exact:true}).click();
   await expect(admin.getByText('Canh kiểm chứng giao diện '+suffix,{exact:true})).toBeVisible();
   await capture(admin,'04-admin-taxonomy');
 });
 await step('wizard UI fields, quantities, save and reload',async()=>{
   await author.goto(web+'/recipes/new');await expect(author.getByLabel('Tên công thức',{exact:true})).toBeVisible();
   await author.getByLabel('Tên công thức',{exact:true}).fill(title);
   await author.getByLabel('Mô tả ngắn',{exact:true}).fill('Kiểm chứng bố cục và các luồng web bằng dữ liệu tổng hợp.');
   const selectLabels=['Ẩm thực','Danh mục','Độ khó'];
   for(const label of selectLabels)await author.getByRole('combobox',{name:label,exact:true}).selectOption(label==='Danh mục'?{label:'Canh kiểm chứng giao diện '+suffix}:{index:1});
   await author.getByRole('group',{name:'Phương pháp nấu',exact:true}).getByRole('checkbox').first().check();
   await author.getByLabel('Sơ chế (phút)',{exact:true}).fill('5');
   await author.getByLabel('Nấu (phút)',{exact:true}).fill('15');
   await author.getByLabel('Khẩu phần',{exact:true}).fill('2');
   const cover=Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAEAAAABACAIAAAAlC+aJAAAAd0lEQVR4nO3PQQkAMAzAwEqf81XEHscgEAGXuWe+zgsa0IIGtKABLWhACxrQgga0oAEtaEALGtCCBrSgAS1oQAsa0IIGtKABLWhACxrQgga0oAEtaEALGtCCBrSgAS1oQAsa0IIGtKABLWhACxrQgga0oAEteGwB+YHxWo8IcP4AAAAASUVORK5CYII=','base64');
   await author.getByLabel('Ảnh bìa',{exact:true}).setInputFiles({name:'audit.png',mimeType:'image/png',buffer:cover});
   await author.getByRole('button',{name:'Lưu nháp',exact:true}).click();await expect(author.locator('.re-save-status')).toContainText('Đã lưu lúc');
   recipeId=Number(new URL(author.url()).pathname.split('/')[2]);await capture(author,'05-wizard-general');
   await author.reload();await expect(author.getByLabel('Tên công thức',{exact:true})).toHaveValue(title);
   await author.getByRole('button',{name:'Tiếp',exact:true}).click();
   for(let i=0;i<2;i++){
     await author.getByRole('button',{name:'Thêm nguyên liệu',exact:true}).click();
     const row=author.getByRole('group',{name:`Nguyên liệu ${i+1}`,exact:true});
     await row.getByLabel('Tên nguyên liệu',{exact:true}).fill(`${i?'Muối':'Rau cải'} audit ${suffix}`);
     await row.getByRole('button',{name:/Đề xuất/}).click();
     await row.getByLabel('Nhóm',{exact:true}).fill(i?'Gia vị':'Rau');
     await row.getByLabel('Lượng',{exact:true}).fill(i?'1/2':'200');
     await row.getByRole('combobox',{name:'Đơn vị',exact:true}).selectOption({label:'g'});
     await row.getByLabel('Ghi chú',{exact:true}).fill(i?'Nêm sau':'Rửa sạch và cắt khúc');
   }
   await capture(author,'06-wizard-ingredients');
   await author.getByRole('button',{name:'Tiếp',exact:true}).click();await capture(author,'07-wizard-equipment');
   await author.getByRole('button',{name:'Tiếp',exact:true}).click();
   for(let i=0;i<2;i++){
     await author.getByRole('button',{name:'Thêm bước nấu',exact:true}).click();
     const row=author.getByRole('group',{name:`Bước ${i+1}`,exact:true});
     await row.getByLabel('Cách thực hiện',{exact:true}).fill(i?'Đun sôi nước, cho rau vào và nấu chín.':'Rửa sạch rau và chuẩn bị nguyên liệu.');
     if(i) await row.getByLabel('Giây hẹn giờ',{exact:true}).fill('10');
   }
   await capture(author,'08-wizard-steps');
   await author.getByRole('button',{name:'Tiếp',exact:true}).click();
   await author.getByRole('button',{name:'Tiếp',exact:true}).click();
   await capture(author,'09-wizard-review');
   await author.getByRole('button',{name:'Lưu nháp',exact:true}).click();
   await expect(author.locator('.re-save-status')).toContainText('Đã lưu lúc');
   await author.reload();await expect(author.getByText('Hẹn giờ 10 giây',{exact:false})).toBeVisible();
 });
 await step('offline edit and real reconnect persistence',async()=>{
   await author.getByRole('button',{name:/Thông tin chung/}).click();
   await expect(author.locator('.re-save-status')).toContainText('Đã lưu lúc');
   await author.context().setOffline(true);
   await author.getByLabel('Mô tả ngắn',{exact:true}).fill('Kiểm chứng bố cục. Chỉnh sửa ngoại tuyến được giữ lại.');
   await author.getByRole('button',{name:'Lưu nháp',exact:true}).click();
   await expect(author.locator('.re-save-status')).toContainText('Ngoại tuyến');
   await capture(author,'10-offline');
   await author.context().setOffline(false);
   await author.getByRole('button',{name:'Lưu nháp',exact:true}).click();
   await expect(author.locator('.re-save-status')).toContainText('Đã lưu lúc');
   await author.reload();await expect(author.getByLabel('Mô tả ngắn',{exact:true})).toHaveValue(/ngoại tuyến/);
 });
 await step('submit, Admin image and actual publish',async()=>{
   for(let i=0;i<5;i++)await author.getByRole('button',{name:'Tiếp',exact:true}).click();
   await author.getByRole('button',{name:'Gửi duyệt',exact:true}).click();
   await capture(author,'11-submit-dialog');
   await author.getByRole('dialog').getByRole('button',{name:/gửi duyệt/i}).click();
   await expect(author.getByText('Chờ duyệt',{exact:true}).first()).toBeVisible();await capture(author,'12-pending');
   await admin.goto(web+`/admin/moderation/${recipeId}`);
   await expect(admin.locator('img').first()).toBeVisible();
   expect(await admin.locator('img').first().evaluate(e=>e.complete&&e.naturalWidth>0)).toBe(true);
   await capture(admin,'13-admin-detail');
   await admin.getByRole('button',{name:'Duyệt và đăng',exact:true}).click();
   await admin.waitForURL('**/admin/moderation');
   const r=await guest.request.get(web+`/api/v1/recipes/${recipeId}`);expect((await r.json()).status).toBe('PUBLISHED');
 });
 await step('guest real search and public detail',async()=>{
   await guest.goto(web+'/search?q='+encodeURIComponent(title));
   await expect(guest.getByRole('link',{name:new RegExp(title)}).first()).toBeVisible();await capture(guest,'14-guest-search');
   await guest.getByRole('link',{name:new RegExp(title)}).first().click();
   await expect(guest.getByRole('heading',{level:1,name:title})).toBeVisible();await capture(guest,'15-detail-guest');
 });
 await step('bookmark, collection persistence, cascading unsave',async()=>{
   await author.goto(web+`/recipes/${recipeId}`);
   await author.getByRole('button',{name:'Lưu công thức',exact:true}).click();
   await author.reload();await expect(author.getByRole('button',{name:'Đã lưu',exact:true})).toBeVisible();
   await author.getByRole('button',{name:'Lưu vào bộ sưu tập',exact:true}).click();
   await author.getByLabel('Tạo bộ sưu tập mới',{exact:true}).fill('Bộ sưu tập audit '+suffix);
   await author.getByRole('button',{name:'Tạo',exact:true}).click();await capture(author,'16-collection-dialog');
   await author.getByRole('button',{name:'Xong',exact:true}).click();
   await author.goto(web+'/saved');await expect(author.getByText('Bộ sưu tập audit '+suffix,{exact:true})).toBeVisible();await capture(author,'17-collections');
   await author.goto(web+`/recipes/${recipeId}`);await author.getByRole('button',{name:'Đã lưu',exact:true}).click();
   await capture(author,'18-unsave-dialog');await author.getByRole('button',{name:'Bỏ lưu',exact:true}).click();
   await author.reload();await expect(author.getByRole('button',{name:'Lưu công thức',exact:true})).toBeVisible();
 });
 } else {
   await login(author,`audit-author-${suffix}@review.local`);
   await login(cook,`audit-cook-${suffix}@review.local`);
   await author.goto(web+`/recipes/${recipeId}`);
 }
 await step('planner and real 4-serving ingredient import',async()=>{
   await author.getByRole('button',{name:'Thêm vào thực đơn',exact:true}).click();
   const dialog=author.getByRole('dialog');
   await dialog.getByRole('button',{name:'Tuần sau',exact:true}).click();
   await dialog.getByRole('button',{name:/Thứ Hai/}).click();
   await dialog.getByRole('button',{name:'Trưa',exact:true}).click();
   await dialog.getByRole('button',{name:'Thêm',exact:true}).click({clickCount:2});
   await capture(author,'19-plan-dialog');
   await dialog.getByRole('button',{name:'Thêm vào thực đơn',exact:true}).click();
   await dialog.getByRole('link',{name:'Xem thực đơn',exact:true}).click();
   await author.waitForURL(url=>url.pathname==='/meal-planner');
   await expect(author.getByText(title,{exact:true}).first()).toBeVisible();await capture(author,'20-planner');
   await author.getByRole('button',{name:'Đi chợ',exact:true}).click();
   await expect(author.getByRole('dialog',{name:'Nhập từ thực đơn tuần'})).toBeVisible();await capture(author,'21-import-dialog');
   await author.getByRole('button',{name:'Nhập nguyên liệu',exact:true}).click();
   await expect(author.getByRole('dialog',{name:'Nhập từ thực đơn tuần'})).toHaveCount(0);
   if(!resumed){
     await expect(author.getByText('400 g',{exact:true})).toBeVisible();
     await expect(author.getByText('1 g',{exact:true})).toBeVisible();
   }
   await capture(author,'22-shopping');
   const box=author.getByRole('checkbox').first();
   const itemName=await box.getAttribute('aria-label');
   const checkedSave = author.waitForResponse(r => r.request().method() === 'PATCH' && r.url().includes('/shopping-lists/active/items/'));
   await box.check();expect((await checkedSave).ok()).toBe(true);
   await expect(box).toBeChecked();await expect(box).toBeEnabled();await author.reload();
   const persisted=await author.getByRole('checkbox',{name:itemName,exact:true}).isChecked();
   checks.push({name:'shopping checked state survives reload',result:persisted?'Pass':'Fail',message:persisted?'Real PATCH acknowledged; checked state persisted after reload':'Checked state lost after acknowledged save and reload'});
   expect(persisted).toBe(true);
   await capture(author,'22b-shopping-reload');
 });
 await step('Cooking Mode timer and actual review POST/public persistence',async()=>{
   await cook.goto(web+`/recipes/${recipeId}`);await cook.getByRole('link',{name:'Bắt đầu nấu',exact:true}).click();
   await expect(cook.getByText('Rửa sạch rau và chuẩn bị nguyên liệu.',{exact:true})).toBeVisible();await capture(cook,'23-cooking-step1');
   await cook.getByRole('button',{name:'Bước tiếp theo',exact:true}).click();
   await cook.getByRole('button',{name:/10 giây/}).click();await capture(cook,'24-cooking-timer');
   await expect(cook.getByRole('button',{name:/Chạm hoặc nhấn Space để tắt chuông báo/})).toBeVisible({timeout:18000});
   await capture(cook,'24b-cooking-expired');
   // Do not infer audible output from headless execution. Alarm state is recorded independently.
   const silence=cook.getByRole('button',{name:/tắt chuông/i});if(await silence.count())await silence.first().click();
   await cook.getByRole('button',{name:'Hoàn thành nấu ăn',exact:true}).click();
   await expect(cook.getByText('Đã hoàn thành 2 bước nấu.',{exact:true})).toBeVisible();
   await cook.goto(web+`/recipes/${recipeId}`);await cook.getByRole('button',{name:'Viết đánh giá',exact:true}).first().click();
   const form=cook.getByRole('dialog');await form.getByRole('radio',{name:'4 sao',exact:true}).check();
   await form.getByLabel('Nhận xét',{exact:true}).fill('Đánh giá kiểm thử giao diện: chuyển bước và hẹn giờ hoạt động.');await capture(cook,'25-review-form');
   const posted=cook.waitForResponse(r=>r.url().includes(`/recipes/${recipeId}/reviews`)&&r.request().method()==='POST');
   await form.getByRole('button',{name:'Gửi đánh giá',exact:true}).click();expect((await posted).ok()).toBe(true);
   await cook.reload();await expect(cook.getByText('Đánh giá kiểm thử giao diện: chuyển bước và hẹn giờ hoạt động.',{exact:true})).toBeVisible();
   await capture(cook,'26-posted-review','#reviews-heading');
   const r=await guest.request.get(web+`/api/v1/recipes/${recipeId}/reviews?page=0&size=10`);const data=await r.json();expect(data.items.some(x=>x.rating===4&&x.author.displayName==='Audit Cook')).toBe(true);
 });
} catch(error) {
 checks.push({name:'stopped-at-failure',result:'Fail',message:String(error.message).replace(/token=[^\s&#]+/g,'token=[redacted]').slice(0,1800)});
 for(const [i,page] of [guest,author,admin,cook].entries()){
   try{await page.screenshot({path:path.join(out,`failure-page-${i}.png`),fullPage:false,mask:[page.locator('input[type="password"]')]});}catch{}
 }
 process.exitCode=1;
} finally {
 checks.push({name:'document has no horizontal overflow in captured viewports',result:pictures.every(p=>p.document<=p.viewport+1)?'Pass':'Fail'});
 checks.push({name:'desktop header labels stay on one line',result:pictures.every(p=>p.headerLinks?.every(l=>l.lines.every(n=>n<=1)))?'Pass':'Fail'});
 checks.push({name:'dialogs stay within viewport',result:pictures.every(p=>p.dialogs.every(d=>d.x>=-1&&d.y>=-1&&d.x+d.width<=p.viewport+1))?'Pass':'Fail'});
 await fs.writeFile(path.join(out,'results.json'),JSON.stringify({phase,mobile,base:'2497a01',recipeId,title,checks,pictures,errors,audio:'Not measured in headless browser'},null,2));
 await browser.close();
 console.log(JSON.stringify({phase,recipeId,checks,screenshots:pictures.length,overflowScreens:pictures.filter(x=>x.document>x.viewport+1).map(x=>`${x.name}/${x.viewport}`)},null,2));
}
