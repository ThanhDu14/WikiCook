import { chromium, expect } from '@playwright/test';
import fs from 'node:fs/promises';
import path from 'node:path';
const web='http://127.0.0.1:13914';
const evidence=path.resolve('../../docs/test/evidence/shopping-checked-2026-12-11');
const fixture=JSON.parse(await fs.readFile(path.join(evidence,'journey-mobile/results.json'),'utf8'));
const suffix=fixture.title.split(' ').at(-1), password='SyntheticAudit!2026';
const out=path.join(evidence,'focused');await fs.mkdir(out,{recursive:true});
const browser=await chromium.launch();const results=[],pictures=[],pageErrors=[];
const auth=new Map();let uuid,listId;
async function fresh(width=1440) {
 const context=await browser.newContext({viewport:{width,height:width===360?800:1000},locale:'vi-VN',timezoneId:'Asia/Ho_Chi_Minh'});
 const page=await context.newPage();page.setDefaultTimeout(12000);
 page.on('pageerror',e=>pageErrors.push(e.message));
 page.on('request',r=>{if(r.url().includes('/api/v1/shopping-lists/')){const value=r.headers().authorization;if(value)auth.set(page,value);}});
 return page;
}
async function login(page,kind='author') {
 await page.goto(web+'/login');await page.getByLabel('Email',{exact:true}).fill(`audit-${kind}-${suffix}@review.local`);
 await page.getByLabel('Mật khẩu',{exact:true}).fill(password);await page.getByRole('button',{name:'Đăng nhập',exact:true}).click();await page.waitForURL(u=>u.pathname!=='/login');
 const loaded=page.waitForResponse(r=>r.request().method()==='GET'&&new URL(r.url()).pathname==='/api/v1/shopping-lists/active');
 await page.goto(web+'/shopping-list');const response=await loaded;expect(response.ok()).toBe(true);return response.json();
}
async function shot(page,name) {
 await page.evaluate(()=>document.fonts.ready);
 const size=await page.evaluate(()=>({viewport:innerWidth,document:document.documentElement.scrollWidth}));
 expect(size.document).toBeLessThanOrEqual(size.viewport+1);
 await page.screenshot({path:path.join(out,name+'.png'),fullPage:false,mask:[page.locator('input[type="password"]')]});pictures.push({name,...size});
}
async function step(name,action){const data=await action();results.push({name,result:'Pass',...data});await fs.writeFile(path.join(out,'progress.json'),JSON.stringify({results,pictures,uuid,listId,pageErrors},null,2));}
const owner=await fresh(),second=await fresh(360),other=await fresh(360);
let name;
function checkbox(page){return page.getByRole('checkbox',{name,exact:true});}
async function save(page,value){
 const saved=page.waitForResponse(r=>r.request().method()==='PATCH'&&r.url().endsWith('/active/items/'+uuid));
 await checkbox(page).setChecked(value);const response=await saved;
 expect(response.status()).toBe(200);expect((await response.json()).isChecked).toBe(value);await expect(checkbox(page)).toBeEnabled();
 expect(await checkbox(page).isChecked()).toBe(value);
}
async function reload(page,value){
 const loaded=page.waitForResponse(r=>r.request().method()==='GET'&&new URL(r.url()).pathname==='/api/v1/shopping-lists/active');
 await page.reload();const list=await (await loaded).json();
 expect(list.aisleGroups.flatMap(g=>g.items).find(i=>i.clientUuid===uuid).isChecked).toBe(value);
 await expect(checkbox(page)).toHaveJSProperty('checked',value);return {listId:list.id,checkedItems:list.checkedItems};
}
try {
 await step('acknowledged uncheck and check persist after F5 on desktop',async()=>{
  const list=await login(owner);listId=list.id;const item=list.aisleGroups.flatMap(g=>g.items).find(i=>i.displayName.startsWith('Rau cải audit'));
  uuid=item.clientUuid;name=item.displayName;
  if(item.isChecked)await save(owner,false);
  await reload(owner,false);await shot(owner,'01-unchecked-desktop');
  await save(owner,true);const readback=await reload(owner,true);await shot(owner,'02-checked-reloaded-desktop');return readback;
 });
 await step('fresh independent login reads server state at 360px',async()=>{
  const list=await login(second);expect(list.id).toBe(listId);await expect(checkbox(second)).toBeChecked();await shot(second,'03-checked-new-session-mobile');return {checkedItems:list.checkedItems};
 });
 await step('uncheck on mobile persists and is visible to the first session',async()=>{
  await save(second,false);await reload(second,false);await shot(second,'04-unchecked-reloaded-mobile');await reload(owner,false);return {};
 });
 await step('controlled HTTP 500 rolls back and retry persists normally',async()=>{
  await second.route('**/api/v1/shopping-lists/active/items/'+uuid,route=>route.fulfill({status:500,contentType:'application/problem+json',body:JSON.stringify({status:500,title:'Controlled test failure'})}));
  await checkbox(second).check();await expect(second.getByRole('alert')).toContainText('Chưa lưu được trạng thái đã mua');await expect(checkbox(second)).not.toBeChecked();await shot(second,'05-controlled-error-rollback');
  await second.unroute('**/api/v1/shopping-lists/active/items/'+uuid);await reload(second,false);await save(second,true);await reload(second,true);await shot(second,'06-retry-persisted');return {fault:'500 injected for one PATCH, not an actual server outage'};
 });
 await step('offline failed write is reported and rolled back; online retry saves',async()=>{
  await second.context().setOffline(true);await checkbox(second).uncheck();await expect(second.getByRole('alert')).toContainText('Chưa lưu được trạng thái đã mua');await expect(checkbox(second)).toBeChecked();await shot(second,'07-offline-not-silently-saved');
  await second.context().setOffline(false);await reload(second,true);await save(second,false);await reload(second,false);await save(second,true);await reload(second,true);return {scope:'Online persistence repair; no offline queue claim'};
 });
 await step('another account and guest cannot patch this item; invalid body rejected',async()=>{
  await login(other,'cook');
  const foreign=await other.request.patch(web+'/api/v1/shopping-lists/active/items/'+uuid,{headers:{Authorization:auth.get(other)},data:{isChecked:false}});expect(foreign.status()).toBe(404);
  const guest=await fresh(360);const unauthorized=await guest.request.patch(web+'/api/v1/shopping-lists/active/items/'+uuid,{data:{isChecked:false}});expect(unauthorized.status()).toBe(401);
  const invalid=await second.request.patch(web+'/api/v1/shopping-lists/active/items/'+uuid,{headers:{Authorization:auth.get(second)},data:{isChecked:null}});expect(invalid.status()).toBe(400);
  await reload(second,true);return {foreignStatus:404,guestStatus:401,invalidStatus:400};
 });
 await step('archive preserves purchased state and rejects later active-item writes',async()=>{
  const archived=await second.request.post(web+'/api/v1/shopping-lists/active/archive',{headers:{Authorization:auth.get(second)},data:{}});expect(archived.status()).toBe(201);
  const denied=await second.request.patch(web+'/api/v1/shopping-lists/active/items/'+uuid,{headers:{Authorization:auth.get(second)},data:{isChecked:false}});expect(denied.status()).toBe(404);
  const history=await second.request.get(web+'/api/v1/shopping-lists/'+listId,{headers:{Authorization:auth.get(second)}});expect(history.status()).toBe(200);const list=await history.json();expect(list.status).toBe('ARCHIVED');expect(list.aisleGroups.flatMap(g=>g.items).find(i=>i.clientUuid===uuid).isChecked).toBe(true);
  return {archivedListId:listId,status:'ARCHIVED',isChecked:true,rejectedPatchStatus:404};
 });
} catch(e) { results.push({name:'stopped-at-failure',result:'Fail',message:e.message.slice(0,1600)});process.exitCode=1; }
finally {await fs.writeFile(path.join(out,'results.json'),JSON.stringify({results,pictures,uuid,listId,pageErrors,credentials:'excluded; only synthetic accounts used'},null,2));await browser.close();console.log(JSON.stringify({results,screenshots:pictures.length,pageErrors},null,2));}
