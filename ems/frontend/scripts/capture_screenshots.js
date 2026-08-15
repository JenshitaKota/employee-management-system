import { chromium } from 'playwright';
import fs from 'fs';
const base = 'http://localhost:5173';
const routes = [ '/', '/dashboard', '/login', '/register', '/employees', '/leave', '/attendance' ];

(async function main(){
  const browser = await chromium.launch();
  const page = await browser.newPage();
  try {
    if (!fs.existsSync('screenshots')) fs.mkdirSync('screenshots');
    for (const r of routes) {
      const url = base + r;
      console.log('Visiting', url);
      await page.goto(url, { waitUntil: 'networkidle' }).catch(()=>{});
      await page.waitForTimeout(300);
      const name = (r === '/') ? 'home' : r.replace(/^\//,'');
      const out = `screenshots/${name}.png`;
      await page.screenshot({ path: out, fullPage: true });
      console.log('Saved', out);
    }
  } finally {
    await browser.close();
  }
})();
