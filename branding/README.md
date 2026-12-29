<img src="logo.gif" alt="Simple Spikes" width="520">

# Branding

The logo, banners, section headers, badges and charts for Simple Spikes. They are
all drawn in code, from the HTML pages in [`src/`](src), and rendered to GIF and
PNG with Chromium, so they stay crisp and can be re-rendered when something
changes. The spikes in them are the mod's own item textures, read straight from
[`common/`](../common/src/main/resources/assets/simple_spikes/textures/item).

## Assets

| File | Size | Used for |
| --- | --- | --- |
| [`icon.gif`](icon.gif) | 512 × 512 | Project avatar on CurseForge |
| [`logo.gif`](logo.gif) | 1110 × 300 | Icon and wordmark, transparent background |
| [`banner.gif`](banner.gif) | 1600 × 512 | Hero banner at the top of the README and mod pages |
| [`lineup.gif`](lineup.gif) | 1600 × 320 | Every spike in the mod, by material |
| [`damage.gif`](damage.gif) | 1600 × 448 | Damage per hit for each spike, as a health bar |
| [`footer.gif`](footer.gif) | 1600 × 208 | Closing banner |
| [`headers/`](headers) | 1600 × 160 | Section headers |
| [`badges/`](badges) | 80 px high | Download, loader, dependency and bug-report badges. Show them at `height="40"` |
| [`items/`](items) | 64 × 64 | Each spike's item texture at 4×, for the tables. Show them at 32 × 32 |
| [`../common/src/main/resources/simple_spikes.png`](../common/src/main/resources/simple_spikes.png) | 256 × 256 | The in-game mod icon (mod list, Mod Menu) |

Every GIF has a PNG of the same name next to it: its first frame, for places that
don't show GIFs. Don't delete those, because older versions of the CurseForge
page load them.

The full-width images share the same width, so they line up when shown at 100%.
The badges are rendered at twice their display size so they stay sharp on
high-density screens.

## Where they're used

- [`README.md`](../README.md) uses relative paths.
- [`curseforge.html`](../curseforge.html) (pasted into CurseForge's description
  editor in source mode) loads the images from
  `https://raw.githubusercontent.com/ISenseHostility/SimpleSpikes/latest/branding/…`,
  so they only show up once this folder is on the `latest` branch.

## Rendering

```bash
cd branding
npm install
npx playwright install chromium
npm run render              # everything
npm run render -- headers/  # only outputs whose path contains "headers/"
npm run render -- .gif      # only what moves
```

[`render.js`](render.js) lists every output: to add a section header, add a line
to its `headers` list (title, icon and which spike lines its floor) and run the
render again. The pages read the item textures' pixels, so open them through
`render.js` (it starts Chromium with `--allow-file-access-from-files`) rather
than straight in a browser.

### Movement

A page that moves hands its drawing to `show` in [`pixel.js`](src/lib/pixel.js),
which draws one frame at a time. `clock` holds the current frame, and everything
that moves reads it, mostly through `sway`, `along` (a way from place to place) and
`sunk` (how far a spike is inside its block, before it shoots out). A frame takes
80 ms.

- The first frame has to be the picture without any movement, because it's also
  the PNG. Things that come and go are outside the picture then.
- Use a multiple of 24 frames, so that everything is back in its place at the end
  of the loop.
- To add movement to a page, list it with `moving` in [`render.js`](render.js).

### Sources

| Source | What it draws |
| --- | --- |
| [`src/lib/pixel.js`](src/lib/pixel.js) | Palette, spike materials, sprites (spikes, slime, torch, hearts, icons) and helpers for bricks, torchlight, dithering, frames and movement. The 32 × 32 mod icon is `PX.icon()` |
| [`src/lib/base.css`](src/lib/base.css) | Fonts, the wordmark style and chips |
| [`src/icon.html`](src/icon.html) | The mod icon, `?scale=` sets the size |
| [`src/logo.html`](src/logo.html) | Icon and wordmark |
| [`src/banner.html`](src/banner.html) | The hero banner (200 × 64 pixel scene at 8×) |
| [`src/header.html`](src/header.html) | Section headers, `?title=…&icon=…&spike=…` |
| [`src/lineup.html`](src/lineup.html) | Every spike, on stone shelves |
| [`src/damage.html`](src/damage.html) | The damage chart |
| [`src/badge.html`](src/badge.html) | Badges, `?kind=platform\|loader\|requires\|minecraft\|bug` |
| [`src/item.html`](src/item.html) | One item texture, `?texture=` names it |
| [`src/footer.html`](src/footer.html) | The footer |

## Palette

| Name | Hex | Use |
| --- | --- | --- |
| Ink | `#080b13` | Outlines |
| Dungeon | `#1a2337` | Panels, badge labels, chips |
| Stone | `#344463` | Brick highlights, bevels |
| Mist | `#e8eef7` | Text |
| Steel | `#dbe5ee` | "Simple" in the wordmark, the spikes on the icon |
| Lime | `#befe8e` | Accent colour, "Spikes" in the wordmark, the spike block |
| Torchlight | `#ffb547` | Torches and the warm light they throw |
| Heart | `#e8424f` | Damage |

## Credits

- Fonts: [Jersey 10](https://fonts.google.com/specimen/Jersey+10),
  [Silkscreen](https://fonts.google.com/specimen/Silkscreen) and
  [Pixelify Sans](https://fonts.google.com/specimen/Pixelify+Sans), under the
  SIL Open Font License 1.1 (see [`src/fonts/OFL.txt`](src/fonts/OFL.txt)).
- CurseForge and GitHub glyphs: [Simple Icons](https://simpleicons.org/) (CC0).
  The names and logos belong to their owners.
- Everything else (pixel art, layouts, item textures) is part of Simple Spikes.
