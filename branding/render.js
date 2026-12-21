#!/usr/bin/env node
/*
 * Renders every branding image from the HTML sources in ./src.
 *
 *   node render.js            render everything
 *   node render.js header     render only outputs whose path contains "header"
 *
 * Needs Playwright with Chromium: npm install && npx playwright install chromium
 */
const path = require('path');
const fs = require('fs');
const { chromium } = require('playwright');

const ROOT = __dirname;
const REPO = path.resolve(ROOT, '..');

// Section headers: [file, title, icon, the spike shown on the right].
const headers = [
  ['about', 'About', 'spike', 'oak'],
  ['features', 'Features', 'star', 'iron'],
  ['the-spikes', 'The spikes', 'heart', 'gold'],
  ['crafting', 'Crafting', 'grid', 'copper'],
  ['installation', 'Installation', 'arrow', 'stone'],
  ['versions', 'Supported versions', 'scroll', 'diamond'],
  ['faq', 'FAQ', 'question', 'slime'],
  ['building', 'Building from source', 'hammer', 'cherry'],
  ['support', 'Support', 'bubble', 'mangrove'],
];

const badges = [
  ['curseforge', 'platform', { platform: 'curseforge' }],
  ['modrinth', 'platform', { platform: 'modrinth' }],
  ['github', 'platform', { platform: 'github' }],
  ['fabric', 'loader', { loader: 'fabric' }],
  ['forge', 'loader', { loader: 'forge' }],
  ['neoforge', 'loader', { loader: 'neoforge' }],
  ['requires-balm', 'requires', { name: 'Balm' }],
  ['requires-fabric-api', 'requires', { name: 'Fabric API' }],
  ['minecraft', 'minecraft', { versions: '1.18.2 – 26.4.1' }],
  ['report-a-bug', 'bug', {}],
];

// Every spike gets a 64 px icon for the tables on the mod pages.
const TEXTURES = path.join(REPO, 'common/src/main/resources/assets/simple_spikes/textures/item');
const BLOCKS = path.join(REPO, 'common/src/main/resources/assets/simple_spikes/textures/block');
const items = fs.readdirSync(TEXTURES)
  .filter((f) => f.endsWith('_spikes.png') && fs.existsSync(path.join(BLOCKS, f)))
  .map((f) => f.slice(0, -'_spikes.png'.length));

const jobs = [
  { page: 'icon.html', query: { scale: 16 }, out: 'icon.png' },
  { page: 'icon.html', query: { scale: 8 }, out: '../common/src/main/resources/simple_spikes.png' },
  { page: 'logo.html', out: 'logo.png' },
  { page: 'banner.html', out: 'banner.png' },
  { page: 'damage.html', out: 'damage.png' },
  { page: 'lineup.html', out: 'lineup.png' },
  { page: 'footer.html', out: 'footer.png' },
  ...headers.map(([file, title, icon, spike]) => ({ page: 'header.html', query: { title, icon, spike }, out: `headers/${file}.png` })),
  ...badges.map(([file, kind, q]) => ({ page: 'badge.html', query: { kind, ...q }, out: `badges/${file}.png` })),
  ...items.map((item) => ({ page: 'item.html', query: { texture: item }, out: `items/${item}.png` })),
];

(async () => {
  const filter = process.argv[2];
  const todo = jobs.filter((j) => !filter || j.out.includes(filter));
  // The pages read the in-game textures' pixels, which file:// pages may only do with this flag.
  const browser = await chromium.launch({ args: ['--allow-file-access-from-files'] });
  const page = await browser.newPage({ viewport: { width: 2000, height: 1200 }, deviceScaleFactor: 1 });
  page.on('pageerror', (e) => console.error('page error:', e.message));
  page.on('console', (m) => m.type() === 'error' && console.error('console:', m.text()));
  for (const job of todo) {
    const url = new URL('file://' + path.join(ROOT, 'src', job.page));
    for (const [k, v] of Object.entries(job.query || {})) url.searchParams.set(k, v);
    await page.goto(url.href);
    await page.waitForSelector('body[data-ready="1"]', { timeout: 15000 });
    const out = path.resolve(ROOT, job.out);
    fs.mkdirSync(path.dirname(out), { recursive: true });
    await page.locator('#art').screenshot({ path: out, omitBackground: true });
    console.log('rendered', path.relative(REPO, out));
  }
  await browser.close();
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
