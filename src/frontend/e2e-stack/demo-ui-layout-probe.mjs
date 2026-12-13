import { chromium, expect } from '@playwright/test';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
const run=(await fs.readFile(path.join(os.homedir(),'.local/state/wikicook-ui-audit/latest-run.txt'),'utf8')).trim();
const env=Object.fromEntries((await fs.readFile(path.join(run,'private.env'),'utf8')).trim().split('\n').map(line=>{const i=line.indexOf('=');return [line.slice(0,i),line.slice(i+1)];}));
const out=path.resolve('../../docs/test/evidence/scrum-94-ui-audit-2026-12-11/layout-probe-table-fix');
await fs.mkdir(out,{recursive:true});
const browser=await chromium.launch();
const page=await browser.newPage({viewport:{width:1440,height:900},locale:'vi-VN'});
const measurements=[];
page.setDefaultTimeout(10000);page.setDefaultNavigationTimeout(15000);
try {
 await page.goto('http://127.0.0.1:13914/login');
 await page.getByLabel('Email',{exact:true}).fill(env.S94_ADMIN_EMAIL);
 await page.getByLabel('Mật khẩu',{exact:true}).fill(env.S94_ADMIN_PASSWORD);
 await page.getByRole('button',{name:'Đăng nhập',exact:true}).click();
 await page.waitForURL(url=>url.pathname!=='/login');
 for(const width of [901,1024,1100,1101,1200,1201,1440]){
  await page.setViewportSize({width,height:900});
  await page.goto('http://127.0.0.1:13914/profile');
  const nav=page.locator('header .wx-nav__links');await expect(nav).toBeVisible();
  const m=await page.evaluate(()=>({width:innerWidth,scrollWidth:document.documentElement.scrollWidth,links:[...document.querySelectorAll('header .wx-nav__links a')].map(e=>{const r=e.getBoundingClientRect();return {label:e.textContent.trim(),x:r.x,right:r.right,height:r.height};})}));
  expect(m.scrollWidth).toBeLessThanOrEqual(width+1);
  for(const link of m.links){expect(link.x).toBeGreaterThanOrEqual(0);expect(link.right).toBeLessThanOrEqual(width);expect(link.height).toBeLessThanOrEqual(44);}
  const write=page.getByRole('link',{name:'Viết công thức',exact:true});await expect(write).toBeVisible();
  await write.focus();await expect(write).toBeFocused();await write.press('Enter');await page.waitForURL(url=>url.pathname==='/recipes/new');
  await expect(page.getByLabel('Tên công thức',{exact:true})).toBeVisible();
  await page.goto('http://127.0.0.1:13914/profile');
  await expect(page.getByRole('heading',{name:'Administrator',exact:true})).toBeVisible();
  await page.evaluate(()=>document.fonts.ready);
  await page.screenshot({path:path.join(out,`admin-header-${width}.png`),fullPage:false});
  measurements.push(m);
 }
 await page.setViewportSize({width:360,height:800});
 await page.goto('http://127.0.0.1:13914/admin/taxonomy');
 await expect(page.getByRole('heading',{name:'Danh mục',exact:true})).toBeVisible();
 const table=page.getByRole('region',{name:'Danh mục',exact:true});
 await expect(table.locator('tbody tr').first()).toBeVisible();
 expect(await page.evaluate(()=>document.documentElement.scrollWidth)).toBe(360);
 expect(await table.evaluate(e=>e.scrollWidth>e.clientWidth)).toBe(true);
 await page.screenshot({path:path.join(out,'admin-taxonomy-360.png'),fullPage:false});
 await table.focus();await expect(table).toBeFocused();await page.keyboard.press('ArrowRight');
 await expect.poll(()=>table.evaluate(e=>e.scrollLeft)).toBeGreaterThan(0);
 await table.evaluate(e=>{e.scrollLeft=e.scrollWidth;});
 await page.screenshot({path:path.join(out,'admin-taxonomy-actions-360.png'),fullPage:false});
 measurements.push({name:'taxonomy 360px readable internal table scroll and keyboard',result:'Pass',geometry:await table.evaluate(e=>({container:e.clientWidth,table:e.scrollWidth,scrollLeft:e.scrollLeft}))});
 await page.setViewportSize({width:1440,height:1000});
 await table.evaluate(e=>{e.scrollLeft=0;});
 await page.screenshot({path:path.join(out,'admin-taxonomy-1440.png'),fullPage:false});
 await page.setViewportSize({width:360,height:800});
 // Native horizontal scrolling keeps every admin destination keyboard-accessible.
 const logs=page.getByRole('navigation').getByRole('link',{name:'Nhật ký kiểm toán',exact:true});
 await logs.focus();await page.keyboard.press('Enter');await page.waitForURL('**/admin/audit-logs');
 await page.screenshot({path:path.join(out,'admin-mobile-keyboard-navigation.png'),fullPage:false});
 measurements.push({name:'mobile admin last destination reachable by keyboard',result:'Pass',documentWidth:await page.evaluate(()=>document.documentElement.scrollWidth)});
 await fs.writeFile(path.join(out,'results.json'),JSON.stringify({result:'Pass',measurements},null,2));
} catch(error){await page.screenshot({path:path.join(out,'collector-failure.png'),fullPage:false,mask:[page.locator('input[type="password"]')]});await fs.writeFile(path.join(out,'results.json'),JSON.stringify({result:'Fail',message:error.message,url:page.url(),activeElement:await page.evaluate(()=>document.activeElement?.outerHTML.slice(0,400)),measurements},null,2));process.exitCode=1;}
finally{await browser.close();}
