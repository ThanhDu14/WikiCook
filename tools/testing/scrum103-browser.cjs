// Executes reviewed SCRUM-103 cases on a disposable stack with a local provider stub.
// Never run against shared/demo data. Credentials and response tokens stay in the private run directory.
const fs = require('node:fs');
const path = require('node:path');
const { createRequire } = require('node:module');
const requireFrontend = createRequire(path.resolve('src/frontend/package.json'));
const { chromium, expect } = requireFrontend('@playwright/test');
const { execFileSync } = require('node:child_process');
if (process.env.S103_DISPOSABLE !== 'YES') throw new Error('Set S103_DISPOSABLE=YES only for the isolated synthetic stack');
const privateDir = process.env.S103_RUN_DIR || '/tmp/wikicook-s103-run';
const account = JSON.parse(fs.readFileSync(path.join(privateDir, 'account.json')));
const compose = ['compose','-p','wikicook-s103-07','-f',path.join(privateDir,'compose.json'),'exec','-T','db','psql','-U','wikicook','-d','wikicook','-At','-c'];
function sql(q) { return execFileSync('docker', [...compose,q], {encoding:'utf8'}).trim(); }
const week = sql(`SELECT week_start FROM meal_plans WHERE user_id=${account.uid} ORDER BY week_start DESC LIMIT 1`);
const output = 'docs/test/evidence/scrum-103-2026-12-07';
fs.mkdirSync(output,{recursive:true});
let browser, page, api, requests=0;
const results=[];
const days=['T2','T3','T4','T5','T6','T7','CN'];
async function call(p, method='GET', data) {
 const r=await api.fetch('http://127.0.0.1:18080/api/v1'+p,{method,headers:{Authorization:`Bearer ${account.token}`,'X-WikiCook-Client':'web'},...(data?{data}:{})});
 return {status:r.status(),body:r.status()===204?null:await r.json()};
}
async function control(mode){ const r=await api.post('http://127.0.0.1:19090/control',{data:{mode,...(mode==='mixed'?{forbiddenId:Number(sql("SELECT id FROM recipes WHERE title='PA5-S103 negative-peanut'"))}:{})}});expect(r.ok()).toBeTruthy(); }
async function open(){
 await page.goto(`http://127.0.0.1:15175/meal-planner?week=${week}`);
 await page.getByRole('button',{name:'Tạo bằng AI',exact:true}).click();
 await expect(page.getByRole('heading',{name:'Tạo thực đơn bằng AI'})).toBeVisible();
}
async function selectBreakfast(indices=[0,1,2]){
 const g=page.getByRole('group',{name:'Ngày',exact:true});
 for(const [i,d] of days.entries()){ const b=g.getByRole('button',{name:d,exact:true}); if((await b.getAttribute('aria-pressed')==='true') !== indices.includes(i)) await b.click(); }
 const m=page.getByRole('group',{name:'Bữa',exact:true});
 for(const name of ['Sáng','Trưa','Tối']) {const b=m.getByRole('button',{name,exact:true}); if((await b.getAttribute('aria-pressed')==='true')!==(name==='Sáng')) await b.click();}
}
async function generate(){
 const p=page.waitForResponse(r=>r.request().method()==='POST'&&/\/generations$/.test(new URL(r.url()).pathname),{timeout:100000});
 await page.getByRole('button',{name:'Tạo thực đơn',exact:true}).click(); const r=await p;return {status:r.status(),body:await r.json()};
}
async function run(id,fn){
 if(process.env.S103_CASES && !process.env.S103_CASES.split(',').includes(id.slice(-2))) return;
 try{const actual=await fn(); results.push({id,status:'Pass',actual}); console.log(id,'Pass');}
 catch(e){results.push({id,status:'Fail',actual:String(e.message).slice(0,1600)}); console.log(id,'Fail',String(e.message).split('\n')[0]);}
 fs.writeFileSync(path.join(output,(process.env.S103_RUN_LABEL||'browser-results')+'.json'),JSON.stringify({date:'2026-12-07',source:'209e376',week,execution:'Chromium browser-assisted; real frontend/API/database; local deterministic provider stub; not live AI or final RC',results},null,2));
}
(async()=>{
 browser=await chromium.launch({headless:true,executablePath:process.env.CHROMIUM_EXECUTABLE_PATH||'/snap/bin/chromium'});
 const context=await browser.newContext({locale:'vi-VN',timezoneId:'Asia/Ho_Chi_Minh',viewport:{width:1440,height:1000}});
 page=await context.newPage();api=context.request; page.on('dialog',d=>d.accept());
 page.on('request',r=>{if(r.method()==='POST'&&/\/generations$/.test(new URL(r.url()).pathname))requests++;});
 const login=await api.post('http://127.0.0.1:15175/api/v1/auth/login',{data:{email:account.email,password:account.password,rememberMe:false}});expect(login.ok()).toBeTruthy();account.token=(await login.json()).accessToken;
 await control('valid');
 await run('TC-UC-031-01-01',async()=>{
  await open();const o=(await call(`/ai-planner/weeks/${week}/options`)).body;
  expect(o.defaults.dietType).toBe('VEGETARIAN');expect(o.defaults.servings).toBe(4);expect(o.defaults.maxCookTimeMinutes).toBe(45);
  expect(o.defaults.allergenIds).toHaveLength(1);expect(o.defaults.excludedIngredientIds).toHaveLength(1);expect(o.defaults.preferredCuisineIds).toHaveLength(1);
  expect(o.emptySlots.some(s=>s.day==='MONDAY'&&s.meal==='LUNCH')).toBe(false);
  await expect(page.getByText('1 chất gây dị ứng',{exact:true})).toBeVisible();await expect(page.getByText('1 nguyên liệu loại trừ',{exact:true})).toBeVisible();
  await expect(page.getByRole('button',{name:'Ăn chay',exact:true})).toHaveAttribute('aria-pressed','true');
  await expect(page.getByRole('spinbutton',{name:'Số phút tối đa'})).toHaveValue('45');
  await page.screenshot({path:path.join(output,'case-01-dialog.png')});
  return {remaining:o.remaining,emptySlots:o.emptySlots.length,defaults:'vegetarian, allergy/exclusion/cuisine=1 each, servings=4, maxMinutes=45; existing Monday lunch excluded'};
 });
 await run('TC-UC-031-01-03',async()=>{
  const before=requests;const g=page.getByRole('group',{name:'Ngày',exact:true});
  for(const d of days){const b=g.getByRole('button',{name:d,exact:true});if(await b.getAttribute('aria-pressed')==='true')await b.click();}
  await expect(page.getByRole('button',{name:'Tạo thực đơn',exact:true})).toBeDisabled();await g.getByRole('button',{name:'T2',exact:true}).click();
  const m=page.getByRole('group',{name:'Bữa',exact:true});for(const name of ['Sáng','Trưa','Tối']){const b=m.getByRole('button',{name,exact:true});if(await b.getAttribute('aria-pressed')==='true')await b.click();}
  await expect(page.getByRole('button',{name:'Tạo thực đơn',exact:true})).toBeDisabled();await m.getByRole('button',{name:'Sáng',exact:true}).click();
  const servings=page.getByRole('group',{name:'Số người ăn',exact:true});
  for(let i=0;i<3;i++)await servings.getByRole('button',{name:'Bớt',exact:true}).click();await expect(servings.getByRole('button',{name:'Bớt',exact:true})).toBeDisabled();
  for(let i=0;i<19;i++)await servings.getByRole('button',{name:'Thêm',exact:true}).click();await expect(servings.getByRole('button',{name:'Thêm',exact:true})).toBeDisabled();
  await page.getByRole('spinbutton',{name:'Số phút tối đa'}).fill('9');await expect(page.getByRole('spinbutton',{name:'Số phút tối đa'})).toHaveAttribute('aria-invalid','true');await expect(page.getByRole('button',{name:'Tạo thực đơn',exact:true})).toBeDisabled();expect(requests).toBe(before);
  await page.screenshot({path:path.join(output,'case-03-validation.png')});
  await page.getByRole('button',{name:'Hủy',exact:true}).click();
  return {generationRequests:0,servings:'Stepper stops at 1 and 20; invalid 0/21 cannot be entered',maxMinutes9:'inline error, generation disabled'};
 });
 for(const [n,mode] of [['06','error'],['08','invalid'],['09','mixed']])await run(`TC-UC-031-01-${n}`,async()=>{
  await control(mode);await open();await selectBreakfast();const before=(await call(`/ai-planner/weeks/${week}/options`)).body.remaining;
  const r=await generate();expect(r.status).toBe(200);
  if(n==='09'){expect(r.body.items.length).toBe(1);expect(r.body.chooseSlots.length).toBe(2);expect(r.body.items[0].recipeId).not.toBe(Number(sql("SELECT id FROM recipes WHERE title='PA5-S103 negative-peanut'")));await expect(page.getByText('Chọn món',{exact:true}).first()).toBeVisible();}
  else{expect(r.body.mode).toBe('AUTO');expect(r.body.notice).toBe('AUTO_NO_AI');await expect(page.getByText('Tạo tự động, không dùng AI',{exact:true}).first()).toBeVisible();}
  const after=(await call(`/ai-planner/weeks/${week}/options`)).body.remaining;
  if(n!=='09')expect(after).toBe(before);
  await page.screenshot({path:path.join(output,`case-${n}.png`)});
  const state=await(await api.get('http://127.0.0.1:19090')).json();
  return {http:r.status,mode:r.body.mode,notice:r.body.notice,items:r.body.items.map(i=>({recipeId:i.recipeId,day:i.day,meal:i.meal})),chooseSlots:r.body.chooseSlots,allowanceBefore:before,allowanceAfter:after,stub:state};
 });
 await run('TC-UC-031-01-07',async()=>{
  await control('timeout');await open();await selectBreakfast();const before=(await call(`/ai-planner/weeks/${week}/options`)).body.remaining;const start=Date.now();const r=await generate();const elapsedMs=Date.now()-start;
  expect(r.status).toBe(200);expect(r.body.mode).toBe('AUTO');expect(r.body.notice).toBe('AUTO_NO_AI');expect(elapsedMs).toBeGreaterThan(59000);expect((await call(`/ai-planner/weeks/${week}/options`)).body.remaining).toBe(before);
  await expect(page.getByText('Tạo tự động, không dùng AI',{exact:true}).first()).toBeVisible();await page.waitForTimeout(6000);await expect(page.getByText('Tạo tự động, không dùng AI',{exact:true}).first()).toBeVisible();
  await page.screenshot({path:path.join(output,'case-07-timeout.png')});return {elapsedMs,mode:r.body.mode,notice:r.body.notice,allowanceUnchanged:true,lateResponseDidNotReplace:true};
 });
 await run('TC-UC-031-01-12',async()=>{
  await control('valid');await open();await selectBreakfast();let r=await generate();expect(r.body.mode).toBe('AI');expect(r.body.items).toHaveLength(3);
  await page.reload();await expect(page.getByText('Bản nháp AI · chưa lưu',{exact:true})).toHaveCount(0);
  expect(Number(sql(`SELECT count(*) FROM meal_plan_items i JOIN meal_plans p ON p.id=i.meal_plan_id WHERE p.user_id=${account.uid} AND p.week_start='${week}'`))).toBe(1);
  await open();await selectBreakfast();r=await generate();expect(r.body.mode).toBe('AI');
  const confirm=page.waitForResponse(r=>r.request().method()==='POST'&&r.url().endsWith('/confirm'));await page.getByRole('button',{name:'Lưu thực đơn',exact:true}).click();expect((await confirm).status()).toBe(200);
  await page.goto(`http://127.0.0.1:15175/meal-planner?week=${week}`);await page.reload();
  const rows=sql(`SELECT i.day_of_week,i.meal,i.source,i.servings FROM meal_plan_items i JOIN meal_plans p ON p.id=i.meal_plan_id WHERE p.user_id=${account.uid} AND p.week_start='${week}' ORDER BY i.day_of_week,i.meal`);
  expect(rows.split('\n')).toHaveLength(4);expect(rows).toContain('1|LUNCH|MANUAL|4');await page.screenshot({path:path.join(output,'case-12-saved.png')});return {unconfirmedLostAfterReload:true,confirmedPersistedDishes:4,originalManualLunchUnchanged:true,rows};
 });
 await run('TC-UC-031-01-13',async()=>{
  await control('valid');
  const o=(await call('/recipes/editor/options')).body;
  let d=(await call('/recipes','POST',{clientDraftId:crypto.randomUUID()})).body;
  const ingredient=Number(sql("SELECT id FROM ingredients WHERE name='PA5-S103 rau'"));
  const unit=Number(sql("SELECT id FROM units WHERE code='PA5S103_G'"));
  const save=await call(`/recipes/${d.id}/draft`,'PUT',{version:d.version,lastWizardStep:6,general:{title:'PA5-S103 newly approved breakfast',description:'Synthetic publication fixture for SCRUM-103.',cuisineId:o.cuisines[0].id,categoryId:o.categories[0].id,methodIds:[o.methods[0].id],tagIds:[],difficulty:'EASY',servings:4,prepTimeMinutes:3,cookTimeMinutes:5},ingredients:[{ingredientId:ingredient,proposedName:null,unitId:unit,quantityText:'100',optional:false}],equipmentIds:[],steps:[{content:'Nấu chín rau fixture.',timerSeconds:60}],video:null});expect(save.status).toBe(200);d=save.body;
  const uploaded=await api.post(`http://127.0.0.1:18080/api/v1/recipes/${d.id}/cover`,{headers:{Authorization:`Bearer ${account.token}`},multipart:{file:{name:'fixture.png',mimeType:'image/png',buffer:Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg==','base64')}}});expect(uploaded.ok()).toBeTruthy();
  sql(`UPDATE recipes SET for_breakfast=true,for_lunch=false,for_dinner=false WHERE id=${d.id}`);
  d=(await call(`/recipes/${d.id}/draft`)).body;
  const submitted=await call(`/recipes/${d.id}/submit`,'POST',{version:d.version});expect(submitted.status).toBe(200);
  const pending=(await call(`/recipes/${d.id}/draft`)).body;expect(pending.status).toBe('PENDING');
  const adminEmail='s103-moderator@pa5-fixture.invalid';
  sql(`INSERT INTO users(email,display_name,password_hash,email_verified_at,role) SELECT '${adminEmail}','S103 synthetic administrator',password_hash,now(),'ADMINISTRATOR' FROM users WHERE id=${account.uid} ON CONFLICT(email) DO NOTHING`);
  const adminLogin=await api.post('http://127.0.0.1:18080/api/v1/auth/login',{data:{email:adminEmail,password:account.password,rememberMe:false}});expect(adminLogin.ok()).toBeTruthy();const admin=(await adminLogin.json()).accessToken;
  const approved=await api.post(`http://127.0.0.1:18080/api/v1/admin/moderation/recipes/${d.id}/approve`,{headers:{Authorization:`Bearer ${admin}`},data:{expectedVersion:pending.version}});expect(approved.ok()).toBeTruthy();
  await expect.poll(()=>Number(sql(`SELECT count(*) FROM recipe_embeddings WHERE recipe_id=${d.id}`)),{timeout:20000}).toBeGreaterThan(0);
  sql("UPDATE recipes SET prep_time_minutes=3,cook_time_minutes=5 WHERE title='PA5-S103 negative-unpublished'");
  const options=(await call(`/ai-planner/weeks/${week}/options`)).body;
  const r=await call(`/ai-planner/weeks/${week}/generations`,'POST',{requestId:crypto.randomUUID(),days:['THURSDAY'],meals:['BREAKFAST'],constraints:{...options.defaults,maxCookTimeMinutes:10}});expect(r.status).toBe(200);expect(r.body.mode).toBe('AI');expect(r.body.items.map(i=>i.recipeId)).toEqual([d.id]);
  const supplied=(await(await api.get('http://127.0.0.1:19090')).json()).candidateIds;
  const unpublishedId=Number(sql("SELECT id FROM recipes WHERE title='PA5-S103 negative-unpublished'"));
  expect(supplied).toEqual([d.id]);expect(supplied).not.toContain(unpublishedId);
  // Restore the member's browser session after the role-separated approval API call.
  await api.post('http://127.0.0.1:15175/api/v1/auth/login',{data:{email:account.email,password:account.password,rememberMe:false}});
  return {newRecipeId:d.id,submit:'PENDING',approval:'PUBLISHED via real Admin endpoint',embeddingEventObserved:true,maxMinutes10OnlyCandidate:true,unpublishedCounterpartExcluded:true,suppliedCandidateIds:supplied,generatedRecipeIds:r.body.items.map(i=>i.recipeId),publishedStatus:sql(`SELECT status FROM recipes WHERE id=${d.id}`),sourceMode:'real API/database; local provider stub; catalogue meal flags configured as fixture before publication'};
 });
 await run('TC-UC-031-01-10',async()=>{
  await control('valid');
  const before=(await call(`/ai-planner/weeks/${week}/options`)).body.remaining;expect(before).toBeGreaterThan(0);
  sql(`INSERT INTO ai_requests(feature,user_id,trigger,outcome,called_llm,counted,week_start,reason) SELECT 'MEAL_PLANNER',${account.uid},'USER','FAILED',true,false,'${week}','S103_QUOTA_FIXTURE' FROM generate_series(1,70)`);
  try{
   await open();await selectBreakfast([3,4]);const r=await generate();expect(r.status).toBe(200);expect(r.body.mode).toBe('AUTO');expect(r.body.notice).toBe('AI_DAILY_CAP');const state=await(await api.get('http://127.0.0.1:19090')).json();expect(state.generateCalls).toBe(0);const after=(await call(`/ai-planner/weeks/${week}/options`)).body.remaining;expect(after).toBe(before);
   await expect(page.getByText('AI đã hết lượt hôm nay',{exact:true})).toBeVisible();await page.screenshot({path:path.join(output,'case-10-quota.png')});
   return {mode:r.body.mode,notice:r.body.notice,allowanceBefore:before,allowanceAfter:after,stubGenerateCalls:0,conditioning:'70 explicitly marked S103_QUOTA_FIXTURE DB rows simulate platform quota; removed afterward'};
  }finally{sql("DELETE FROM ai_requests WHERE reason='S103_QUOTA_FIXTURE'");}
 });
 await run('TC-UC-031-01-11',async()=>{
  await control('valid');let o=(await call(`/ai-planner/weeks/${week}/options`)).body;
  while(o.remaining>0){const r=await call(`/ai-planner/weeks/${week}/generations`,'POST',{requestId:crypto.randomUUID(),days:['THURSDAY'],meals:['BREAKFAST'],constraints:{...o.defaults,maxCookTimeMinutes:10}});expect(r.body.mode).toBe('AI');o=(await call(`/ai-planner/weeks/${week}/options`)).body;}
  await page.goto(`http://127.0.0.1:15175/meal-planner?week=${week}`);await page.getByRole('button',{name:'Tạo bằng AI',exact:true}).click();await expect(page.getByRole('heading',{name:'Bạn đã dùng hết 5 lượt tạo'})).toBeVisible();expect(o.nextAvailableAt).toBeTruthy();await page.getByRole('button',{name:'Về thực đơn',exact:true}).click();
  await page.getByRole('button',{name:'Thêm món: Thứ Năm, bữa trưa',exact:true}).click();
  const picker=page.getByRole('dialog');
  await picker.getByRole('searchbox',{name:'Tìm kiếm',exact:true}).fill('safe-lunch-2');
  const added=page.waitForResponse(r=>r.request().method()==='POST'&&r.url().includes('/meals/THURSDAY/LUNCH/items'));
  await picker.locator('li').filter({hasText:'PA5-S103 safe-lunch-2'}).getByRole('button',{name:'Chọn',exact:true}).click();
  const addedResponse=await added;expect(addedResponse.status()).toBe(201);
  await page.reload();expect(Number(sql(`SELECT count(*) FROM meal_plan_items i JOIN meal_plans p ON p.id=i.meal_plan_id WHERE p.user_id=${account.uid} AND p.week_start='${week}' AND i.day_of_week=4 AND i.meal='LUNCH' AND i.source='MANUAL'`))).toBe(1);
  expect((await call(`/ai-planner/weeks/${week}/options`)).body.remaining).toBe(0);await page.screenshot({path:path.join(output,'case-11-manual.png')});return {remaining:0,nextAvailableAt:o.nextAvailableAt,manualThursdayLunchPersisted:true,quotaUnchangedByManualEdit:true,conditioning:'Real local-stub AI generation requests fill the five-count rolling window'};
 });
 await run('TC-UC-031-01-05',async()=>{
  await control('valid');await open();await selectBreakfast();const before=(await call(`/ai-planner/weeks/${week}/options`)).body.remaining;
  const r=await generate();expect(r.status).toBe(422);expect(r.body.code).toBe('NOT_ENOUGH_RECIPES');const state=await(await api.get('http://127.0.0.1:19090')).json();expect(state.generateCalls).toBe(0);
  const called=sql(`SELECT called_llm FROM ai_requests WHERE user_id=${account.uid} ORDER BY id DESC LIMIT 1`);expect(called).toBe('f');expect((await call(`/ai-planner/weeks/${week}/options`)).body.remaining).toBe(before);
  await page.screenshot({path:path.join(output,'case-05-not-enough.png')});await page.getByRole('button',{name:'Nới điều kiện',exact:true}).click();const daysGroup=page.getByRole('group',{name:'Ngày',exact:true});await expect(daysGroup.getByRole('button',{name:'T4',exact:true})).toHaveAttribute('aria-pressed','true');await daysGroup.getByRole('button',{name:'T4',exact:true}).click();const retry=await generate();expect(retry.status).toBe(200);expect(retry.body.items).toHaveLength(2);expect(new Set(retry.body.items.map(i=>i.recipeId)).size).toBe(2);
  return {http:422,code:r.body.code,calledLlm:false,allowanceUnchanged:true,selectionsRestored:true,retryItems:retry.body.items.map(i=>i.recipeId),fixture:'Fresh isolated small catalogue: exactly two eligible breakfasts'};
 });

 await browser.close();
 if(results.some(result=>result.status==='Fail')) process.exitCode=1;
})().catch(async e=>{console.error(String(e.message));if(browser)await browser.close();process.exitCode=1;});
