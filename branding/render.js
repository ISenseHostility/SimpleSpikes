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
const { GIFEncoder } = require('gifenc');
const { PNG } = require('pngjs');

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
  { page: 'icon.html', query: { scale: 16 }, out: 'icon.gif', frames: 24, delay: 80 },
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

/** Puts PNG frames into one looping GIF. Pixels that stay the same are left out, which keeps the file small. */
function gif(shots, delay) {
  const frames = shots.map((shot) => PNG.sync.read(shot));
  const { width, height } = frames[0];
  // One palette for the whole loop, with the exact colours of the art. Entry 0 is see-through.
  const colors = new Map();
  const indexed = frames.map(({ data }) => Array.from({ length: width * height }, (_, p) => {
    if (data[p * 4 + 3] < 128) return 0;
    const rgb = data.readUIntBE(p * 4, 3);
    if (!colors.has(rgb)) colors.set(rgb, colors.size + 1);
    return colors.get(rgb);
  }));
  if (colors.size > 255) throw new Error(`a GIF holds 255 colours, not ${colors.size}`);
  const palette = [[0, 0, 0], ...[...colors.keys()].map((rgb) => [rgb >> 16, (rgb >> 8) & 255, rgb & 255])];
  const encoder = GIFEncoder();
  indexed.forEach((frame, number) => {
    const changed = Uint8Array.from(frame, (color, p) => (number && color === indexed[number - 1][p] ? 0 : color));
    encoder.writeFrame(changed, width, height, { palette: number ? undefined : palette, delay, transparent: true, transparentIndex: 0, dispose: 1, repeat: 0 });
  });
  encoder.finish();
  return Buffer.from(encoder.bytes());
}

(async () => {
  const filter = process.argv[2];
  const todo = jobs.filter((j) => !filter || j.out.includes(filter));
  // The pages read the in-game textures' pixels, which file:// pages may only do with this flag.
  const browser = await chromium.launch({ args: ['--allow-file-access-from-files'] });
  const page = await browser.newPage({ viewport: { width: 2000, height: 1200 }, deviceScaleFactor: 1 });
  page.on('pageerror', (e) => console.error('page error:', e.message));
  page.on('console', (m) => m.type() === 'error' && console.error('console:', m.text()));
  for (const job of todo) {
    const shots = [];
    for (let frame = 0; frame < (job.frames || 1); frame++) {
      const url = new URL('file://' + path.join(ROOT, 'src', job.page));
      for (const [k, v] of Object.entries(job.query || {})) url.searchParams.set(k, v);
      if (job.frames) url.searchParams.set('frame', frame);
      await page.goto(url.href);
      await page.waitForSelector('body[data-ready="1"]', { timeout: 15000 });
      shots.push(await page.locator('#art').screenshot({ omitBackground: true }));
    }
    const out = path.resolve(ROOT, job.out);
    fs.mkdirSync(path.dirname(out), { recursive: true });
    fs.writeFileSync(out, job.frames ? gif(shots, job.delay) : shots[0]);
    console.log('rendered', path.relative(REPO, out));
  }
  await browser.close();
})().catch((e) => {
  console.error(e);
  process.exit(1);
});
