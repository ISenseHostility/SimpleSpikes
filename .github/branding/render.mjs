// Renders the Simple Spikes badges and spike icons from badges.html.
//
//   cd .github/branding
//   npm install --no-save playwright && npx playwright install chromium
//   node render.mjs
//
// Needs a network connection for Google Fonts. Each element with a data-out
// attribute becomes <data-out>.png (1x, for CurseForge and Modrinth) and
// <data-out>@2x.png (2x, for the GitHub README).
import { chromium } from 'playwright';
import { mkdirSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const here = dirname(fileURLToPath(import.meta.url));
const pageUrl = pathToFileURL(join(here, 'badges.html')).href;

const browser = await chromium.launch();
for (const scale of [1, 2]) {
  const page = await browser.newPage({ deviceScaleFactor: scale, viewport: { width: 1400, height: 900 } });
  await page.goto(pageUrl, { waitUntil: 'networkidle' });
  await page.evaluate(() => document.fonts.ready);
  for (const el of await page.$$('[data-out]')) {
    const name = await el.getAttribute('data-out');
    const file = join(here, `${name}${scale === 2 ? '@2x' : ''}.png`);
    mkdirSync(dirname(file), { recursive: true });
    await el.screenshot({ path: file, omitBackground: true, animations: 'disabled' });
    console.log(`${scale}x  ${name}`);
  }
  await page.close();
}
await browser.close();
