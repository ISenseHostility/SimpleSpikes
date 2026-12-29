/*
 * Simple Spikes: a tiny pixel-art engine shared by every branding page.
 *
 * Art is drawn on small canvases (1 canvas pixel = 1 art pixel) and scaled up
 * with nearest-neighbour sampling, so every output image stays crisp.
 * Everything is deterministic: random scenery uses a seeded generator.
 */
(function (global) {
  'use strict';

  // ---------------------------------------------------------------- palette
  const C = {
    ink: '#080b13',        // outlines, the deepest shadow

    // Dungeon stone, darkest to lightest.
    w0: '#0e1320',
    w1: '#131a2b',
    w2: '#1a2337',
    w3: '#212c44',
    w4: '#2a3753',
    w5: '#344463',
    w6: '#405275',
    w7: '#506790',

    mist: '#e8eef7',
    mistDim: '#b5c2d6',
    haze: '#7a8aa6',

    lime: '#befe8e',
    limeLight: '#efffd6',
    limeDark: '#86d65a',
    limeDeep: '#4f9a3a',

    moss: '#3f6e3c',
    mossLight: '#5f9a4a',
    mossDark: '#2a4a2e',

    heart: '#e8424f',
    heartLight: '#ff8a8f',
    heartDark: '#9c2236',

    wood: '#9a6436',
    woodLight: '#c08550',
    woodDark: '#653a1f',
    woodDeep: '#3f2414',

    flame: '#ff9636',
    flameHot: '#ffd451',
    flameCore: '#fff4c2',
    amber: '#ffb547',

    // Torchlight on the dungeon stone, darkest to lightest.
    warm: ['#16131d', '#241c25', '#34262b', '#473132', '#5f3f37', '#7b5240', '#9a684a'],

    iron: '#c9ced6',
    ironLight: '#eef1f5',
    ironDark: '#7d8696',
  };

  /**
   * Spike materials, sampled from the in-game textures: hi, light, fill,
   * dark, deep (lightest to darkest).
   */
  const M = {
    oak: ['#e0bf86', '#c29d62', '#af8f55', '#7e6237', '#5a4527'],
    stone: ['#b4b4b4', '#8f8f8f', '#747474', '#585858', '#3d3d3d'],
    copper: ['#e8957a', '#c87456', '#b26247', '#9a5038', '#6e3424'],
    iron: ['#ffffff', '#ececec', '#d1cfcf', '#b1b0b0', '#7f7f86'],
    gold: ['#feffbd', '#fffd90', '#f5cc27', '#d39632', '#965f14'],
    diamond: ['#ffffff', '#9efeeb', '#4bede6', '#15c2c6', '#0b7f86'],
    netherite: ['#7a7279', '#4d494d', '#3b393b', '#2f2829', '#1a1516'],
    slime: ['#e0fad6', '#b2e5a7', '#98d08c', '#81b971', '#557f4a'],
  };

  // ----------------------------------------------------------------- random
  function rng(seed) {
    let a = seed >>> 0;
    return function () {
      a = (a + 0x6d2b79f5) >>> 0;
      let t = a;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  // ---------------------------------------------------------------- canvas
  function canvas(w, h) {
    const c = document.createElement('canvas');
    c.width = w;
    c.height = h;
    const ctx = c.getContext('2d', { willReadFrequently: true });
    ctx.imageSmoothingEnabled = false;
    return c;
  }

  function px(ctx, x, y, color) {
    if (!color) return;
    ctx.fillStyle = color;
    ctx.fillRect(x, y, 1, 1);
  }

  function rect(ctx, x, y, w, h, color) {
    ctx.fillStyle = color;
    ctx.fillRect(x, y, w, h);
  }

  /** Nearest-neighbour upscale of an art canvas into a new canvas. */
  function scaled(src, s) {
    const c = canvas(src.width * s, src.height * s);
    const ctx = c.getContext('2d');
    ctx.imageSmoothingEnabled = false;
    ctx.drawImage(src, 0, 0, c.width, c.height);
    return c;
  }

  /** Multiplies each channel of a hex colour by `f`. */
  function shade(hex, f) {
    return '#' + [0, 2, 4].map((i) => Math.max(0, Math.min(255, Math.round(parseInt(hex.slice(1 + i, 3 + i), 16) * f)))
      .toString(16).padStart(2, '0')).join('');
  }

  // ------------------------------------------------------------- dithering
  const BAYER4 = [
    [0, 8, 2, 10],
    [12, 4, 14, 6],
    [3, 11, 1, 9],
    [15, 7, 13, 5],
  ];

  /** Picks between two colours using an ordered dither (t in 0..1). */
  function dither(x, y, t, a, b) {
    return (BAYER4[y & 3][x & 3] + 0.5) / 16 < t ? b : a;
  }

  /** Vertical gradient through `stops` (array of colours) with ordered dithering. */
  function vGradient(ctx, x0, y0, w, h, stops) {
    const n = stops.length - 1;
    for (let y = 0; y < h; y++) {
      const f = (y / Math.max(1, h - 1)) * n;
      const i = Math.min(n - 1, Math.floor(f));
      const t = f - i;
      for (let x = 0; x < w; x++) {
        px(ctx, x0 + x, y0 + y, dither(x0 + x, y0 + y, t, stops[i], stops[i + 1]));
      }
    }
  }

  /** Soft circular glow made of dithered rings, drawn only where `mask` allows. */
  function glow(ctx, cx, cy, radius, colors, mask) {
    const n = colors.length;
    for (let y = Math.floor(cy - radius); y <= cy + radius; y++) {
      for (let x = Math.floor(cx - radius); x <= cx + radius; x++) {
        if (mask && !mask(x, y)) continue;
        const d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy) / radius;
        if (d >= 1) continue;
        const f = (1 - d) * n; // 0 at the rim, n at the centre
        const i = Math.floor(f);
        const t = f - i;
        if (i === 0) {
          if ((BAYER4[y & 3][x & 3] + 0.5) / 16 < t) px(ctx, x, y, colors[0]);
        } else {
          px(ctx, x, y, dither(x, y, t, colors[i - 1], colors[Math.min(i, n - 1)]));
        }
      }
    }
  }

  // ---------------------------------------------------------------- sprites
  /**
   * A sprite from an ASCII map. `.` and space are transparent; every other
   * character is looked up in `pal`.
   */
  function sprite(rows, pal) {
    const w = rows[0].length;
    rows.forEach((r, i) => {
      if (r.length !== w) throw new Error(`sprite row ${i} is ${r.length} wide, expected ${w}`);
      [...r].forEach((ch) => {
        if (ch !== '.' && ch !== ' ' && !(ch in pal)) throw new Error(`no colour for '${ch}'`);
      });
    });
    const data = rows.map((r) => [...r].map((ch) => (ch === '.' || ch === ' ' ? null : pal[ch])));
    return { w, h: rows.length, data };
  }

  /**
   * A shaded sprite from an inside-test: pixels touching the outside on the top
   * or left get the light shade, on the bottom or right the dark shade, and a
   * one-pixel outline is added around the shape (so the sprite grows by 2).
   */
  function bevel(w, h, inside, col) {
    const ins = (x, y) => x >= 0 && y >= 0 && x < w && y < h && inside(x, y);
    const data = [];
    for (let y = -1; y <= h; y++) {
      const row = [];
      for (let x = -1; x <= w; x++) {
        let c = null;
        if (ins(x, y)) {
          if (!ins(x, y - 1) || !ins(x - 1, y)) c = col.light || col.fill;
          else if (!ins(x, y + 1) || !ins(x + 1, y)) c = col.dark || col.fill;
          else c = col.fill;
          if (col.paint) c = col.paint(x, y, c) || c;
        } else if (col.outline && (ins(x - 1, y) || ins(x + 1, y) || ins(x, y - 1) || ins(x, y + 1))) {
          c = col.outline;
        }
        row.push(c);
      }
      data.push(row);
    }
    return { w: w + 2, h: h + 2, data };
  }

  /** Shaded sprite from a mask drawn with `#` (inside) and `.` (outside). */
  function mask(rows, col) {
    const w = rows[0].length;
    return bevel(w, rows.length, (x, y) => rows[y][x] === '#', col);
  }

  /** A sprite painted by `fn(x, y)` (a colour or null), with an optional 1px outline. */
  function paint(w, h, fn, outline) {
    const raw = [];
    for (let y = 0; y < h; y++) {
      const row = [];
      for (let x = 0; x < w; x++) row.push(fn(x, y) || null);
      raw.push(row);
    }
    const spr = { w, h, data: raw };
    return outline ? outlined(spr, outline) : spr;
  }

  /** Adds a 1px outline around every opaque pixel (the sprite grows by 2). */
  function outlined(spr, color) {
    const at = (x, y) => x >= 0 && y >= 0 && x < spr.w && y < spr.h && spr.data[y][x];
    const data = [];
    for (let y = -1; y <= spr.h; y++) {
      const row = [];
      for (let x = -1; x <= spr.w; x++) {
        if (at(x, y)) row.push(spr.data[y][x]);
        else if (at(x - 1, y) || at(x + 1, y) || at(x, y - 1) || at(x, y + 1)) row.push(color);
        else row.push(null);
      }
      data.push(row);
    }
    return { w: spr.w + 2, h: spr.h + 2, data };
  }

  function draw(ctx, spr, x, y, opts = {}) {
    for (let j = 0; j < spr.h; j++) {
      for (let i = 0; i < spr.w; i++) {
        const c = spr.data[j][opts.flip ? spr.w - 1 - i : i];
        if (c) px(ctx, x + i, y + j, opts.tint || c);
      }
    }
  }

  /** Stacks sprites into one: `parts` is a list of [sprite, x, y], later ones on top. */
  function compose(w, h, parts) {
    const data = Array.from({ length: h }, () => Array(w).fill(null));
    parts.forEach(([spr, ox, oy]) => spr.data.forEach((row, j) => row.forEach((col, i) => {
      if (col && oy + j >= 0 && oy + j < h && ox + i >= 0 && ox + i < w) data[oy + j][ox + i] = col;
    })));
    return { w, h, data };
  }

  /** Draws a sprite onto its own canvas, scaled by `s`. */
  function spriteCanvas(spr, s) {
    const c = canvas(spr.w, spr.h);
    draw(c.getContext('2d'), spr, 0, 0);
    return scaled(c, s);
  }

  // ------------------------------------------------------------- textures
  const TEXTURES = '../../common/src/main/resources/assets/simple_spikes/textures/item/';

  /** Loads in-game item textures by name (without `_spikes.png`). Resolves to { name: Image }. */
  function textures(names) {
    return Promise.all(names.map((name) => new Promise((resolve, reject) => {
      const img = new Image();
      img.onload = () => resolve([name, img]);
      img.onerror = () => reject(new Error('missing texture ' + name));
      img.src = TEXTURES + name + '_spikes.png';
    }))).then((pairs) => Object.fromEntries(pairs));
  }

  /**
   * An in-game item texture as a sprite, cropped to its opaque pixels and
   * outlined in ink. Needs --allow-file-access-from-files to read the pixels.
   */
  function itemSprite(img, outline = C.ink) {
    const c = canvas(16, 16);
    const ctx = c.getContext('2d');
    ctx.drawImage(img, 0, 0);
    const d = ctx.getImageData(0, 0, 16, 16).data;
    let x0 = 16, y0 = 16, x1 = -1, y1 = -1;
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
      if (d[(y * 16 + x) * 4 + 3] > 0) { x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x); y1 = Math.max(y1, y); }
    }
    const hex = (i) => '#' + [0, 1, 2].map((k) => d[i + k].toString(16).padStart(2, '0')).join('');
    const spr = paint(x1 - x0 + 1, y1 - y0 + 1, (x, y) => {
      const i = ((y + y0) * 16 + x + x0) * 4;
      return d[i + 3] > 0 ? hex(i) : null;
    });
    return outline ? outlined(spr, outline) : spr;
  }

  // -------------------------------------------------------- sprite library
  const S = {};

  /**
   * A spike block seen from the side, in the style of the in-game textures:
   * a slab with `n` cone spikes standing on it. Heights per spike can vary.
   *
   *   mat     one of M (or a 5-colour ramp)
   *   w       width of the slab
   *   n       number of spikes
   *   heights spike heights (array, or one number for all)
   *   base    slab height
   */
  S.spikes = (mat, { w = 14, n = 2, heights = 6, base = 3, sw = null } = {}) => {
    const ramp = typeof mat === 'string' ? M[mat] : mat;
    const [hi, light, fill, dark, deep] = ramp;
    const hs = Array.isArray(heights) ? heights : Array(n).fill(heights);
    const top = Math.max(...hs);
    const H = top + base;
    const pitch = w / n;
    const half = sw ? sw / 2 : Math.max(1.5, pitch / 2 - 0.5);
    const cones = hs.map((h, i) => ({ cx: pitch * (i + 0.5), h }));
    return paint(w, H, (x, y) => {
      const X = x + 0.5;
      if (y >= top) {
        // The slab: lit top edge, dark bottom, seams in between.
        const by = y - top;
        if (by === 0) return light;
        if (by === base - 1) return deep;
        if (x === 0) return light;
        if (x === w - 1) return dark;
        if (base > 3 && by === base - 2) return dark;
        return (x % 5 === 2 && by > 0) ? dark : fill;
      }
      for (const k of cones) {
        const ty = top - k.h; // tip row
        if (y < ty) continue;
        const f = (y - ty + 1) / k.h; // 0..1 from tip to base
        const hw = Math.max(0.5, half * f);
        const dx = X - k.cx;
        if (Math.abs(dx) > hw) continue;
        if (y === ty) return hi;
        if (dx < -hw + 1) return light;
        if (Math.abs(dx) < 0.75) return dx <= 0 ? hi : fill;
        if (dx < 0) return light;
        if (dx > hw - 1) return deep;
        return dark;
      }
      return null;
    }, C.ink);
  };

  // A twinkle of light on a sharp tip.
  S.glint = (core = '#ffffff', edge = C.lime) => sprite([
    '...a...',
    '...b...',
    '..aba..',
    'abbcbba',
    '..aba..',
    '...b...',
    '...a...',
  ], { a: shade(edge, 0.7), b: edge, c: core });

  S.sparkle = (color = C.mist, core = '#ffffff', edge = C.w6) => sprite([
    '..a..',
    '..b..',
    'abcba',
    '..b..',
    '..a..',
  ], { a: edge, b: color, c: core });

  // Four-pointed star.
  S.star = () => mask([
    '....#....',
    '....#....',
    '...###...',
    '..#####..',
    '#########',
    '..#####..',
    '...###...',
    '....#....',
    '....#....',
  ], { fill: C.lime, light: C.limeLight, dark: C.limeDark, outline: C.ink });

  // A heart: fill is 1 (whole), 0.5 (half) or 0 (an empty container).
  S.heart = (fill = 1) => sprite([
    '.oo.oo.',
    'oLRoRRo',
    'oRRRRRo',
    'oRRRRDo',
    '.oRRDo.',
    '..oDo..',
    '...o...',
  ].map((r) => [...r].map((ch, i) => {
    if (ch === 'o' || ch === '.') return ch;
    if (fill === 0 || (fill === 0.5 && i > 3)) return i === 1 || (i < 3 && r.indexOf(ch) === i) ? 'f' : 'e';
    if (fill === 0.5 && i === 3) return 'R';
    return ch;
  }).join('')), {
    o: C.ink, L: C.heartLight, R: C.heart, D: C.heartDark, e: C.w1, f: C.w2,
  });

  // A big heart, for damage.
  S.bigHeart = () => mask([
    '.###.###.',
    '#########',
    '#########',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], {
    fill: C.heart, light: C.heartLight, dark: C.heartDark, outline: C.ink,
    paint: (x, y) => (x === 1 && y === 1 ? '#ffffff' : null),
  });

  // A small isometric spike block, for icon slots.
  S.miniBlock = () => {
    const c = canvas(24, 24);
    const ctx = c.getContext('2d');
    isoBlock(ctx, 12, 9, { half: 8, depth: 3, grid: 2, coneW: 5, cone: (d) => (d < 0.75 ? 7 : d < 1.25 ? 6 : 5) });
    const d = ctx.getImageData(0, 0, 24, 24).data;
    let x0 = 24, y0 = 24, x1 = 0, y1 = 0;
    for (let y = 0; y < 24; y++) for (let x = 0; x < 24; x++) if (d[(y * 24 + x) * 4 + 3]) {
      x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x); y1 = Math.max(y1, y);
    }
    const hex = (i) => '#' + [0, 1, 2].map((k) => d[i + k].toString(16).padStart(2, '0')).join('');
    return paint(x1 - x0 + 1, y1 - y0 + 1, (x, y) => {
      const i = ((y + y0) * 24 + x + x0) * 4;
      return d[i + 3] ? hex(i) : null;
    });
  };

  /**
   * A trap floor: an in-game spike texture tiled from x0 to x1, standing on
   * row `y` (the bottom row of the slab), outlined in ink. Over the first
   * `fade` pixels it dithers in, so the strip slides in from the left.
   */
  function spikeFloor(ctx, img, x0, x1, y, { fade = 30, mask } = {}) {
    const spr = itemSprite(img, null); // 14 x 9, no outline
    const solid = (x, yy) => {
      if (x < x0 || x >= x1) return null;
      const tx = (x - x0) % spr.w, ty = yy - (y - spr.h + 1);
      return ty >= 0 && ty < spr.h ? spr.data[ty][tx] : null;
    };
    for (let x = x0 - 1; x <= x1; x++) {
      const t = Math.min(1, Math.max(0, (x - x0) / fade));
      for (let yy = y - spr.h; yy <= y + 1; yy++) {
        if (mask && !mask(x, yy)) continue;
        if (!dither(x, yy, t * 1.06, false, true)) continue;
        const col = solid(x, yy);
        if (col) px(ctx, x, yy, col);
        else if (solid(x - 1, yy) || solid(x + 1, yy) || solid(x, yy - 1) || solid(x, yy + 1)) px(ctx, x, yy, C.ink);
      }
    }
  }

  // A bouncy slime cube: a clear jelly shell around a darker core with a face.
  S.slime = () => sprite([
    '.oooooooooo.',
    'ohhlllllllLo',
    'ohllllllllLo',
    'ollddddddlLo',
    'olldEddEdlLo',
    'olldEddEdlLo',
    'ollddddddlLo',
    'olldddMddlLo',
    'ollddddddLLo',
    'olllllllLLLo',
    'oLLLLLLLLLLo',
    '.oooooooooo.',
  ], { o: C.ink, h: '#efffd6', l: '#a4e57c', L: '#6dbb52', d: '#5ea548', E: '#1c3319', M: '#2c5426' });

  // A wall torch on an iron bracket.
  S.torch = () => sprite([
    '...a...',
    '..aba..',
    '.abcba.',
    '.bcdcb.',
    '.bcdcb.',
    '..bcb..',
    '..oeo..',
    '..ofo..',
    '..ofo..',
    '..ogo..',
    'oooooo.',
    'oIIIiio',
    'oooooo.',
  ], {
    a: C.flame, b: C.flameHot, c: C.flameCore, d: '#ffffff',
    e: C.woodDeep, f: C.wood, g: C.woodDark, o: C.ink, I: C.ironLight, i: C.ironDark,
  });

  // A hanging chain, `n` links long: round links alternating with edge-on ones.
  S.chain = (n = 4) => {
    const rows = [];
    for (let i = 0; i < n; i++) {
      rows.push('.ooo.', 'oIIio', 'oI.io', 'oI.io', 'oiiio', '.ooo.');
      if (i < n - 1) rows.push('..o..', '.oIo.', '..o..');
    }
    return sprite(rows, { o: C.ink, I: '#a3aec2', i: '#5d6880' });
  };

  /** Vines hanging from the ceiling: `lengths` per strand, drawn from (x, y). */
  function vines(ctx, x, y, lengths, seed = 1) {
    const rand = rng(seed);
    lengths.forEach((len, i) => {
      const vx = x + i * 2 + (i > 1 ? 1 : 0);
      for (let j = 0; j < len; j++) {
        px(ctx, vx, y + j, j === len - 1 ? C.mossLight : C.moss);
        if (j > 0 && j < len - 1 && rand() < 0.35) px(ctx, vx + (rand() < 0.5 ? -1 : 1), y + j, C.mossLight);
      }
      px(ctx, vx, y + len, C.mossDark);
    });
  }

  // A cobweb for a dark corner (top-left; flip for the right).
  S.web = () => sprite([
    'wwwwwwwww',
    'w..w..w..',
    'w.w..w...',
    'ww.ww....',
    'w.ww.....',
    'w.w......',
    'ww.......',
    'w........',
    'w........',
  ], { w: '#5b6884' });

  S.arrow = () => mask([
    '..#####..',
    '..#####..',
    '..#####..',
    '..#####..',
    '#########',
    '.#######.',
    '..#####..',
    '...###...',
    '....#....',
  ], { fill: C.lime, light: C.limeLight, dark: C.limeDark, outline: C.ink });

  S.tray = () => mask([
    '#.........#',
    '#.........#',
    '###########',
  ], { fill: C.mist, light: '#ffffff', dark: C.mistDim, outline: C.ink });

  S.download = () => {
    const a = S.arrow(), t = S.tray();
    return compose(t.w, a.h + t.h - 2, [[t, 0, a.h - 2], [a, 1, 0]]);
  };

  S.question = () => mask([
    '.#####.',
    '###.###',
    '##...##',
    '....###',
    '...###.',
    '..###..',
    '..##...',
    '.......',
    '..##...',
    '..##...',
  ], { fill: C.lime, light: C.limeLight, dark: C.limeDark, outline: C.ink });

  S.bubble = () => {
    const inside = (x, y) => {
      const X = x + 0.5, Y = y + 0.5;
      const inRect = (X >= 1 && X <= 14 && Y >= 0 && Y <= 9) && !(
        (X < 2 && Y < 1) || (X > 13 && Y < 1) || (X < 2 && Y > 8) || (X > 13 && Y > 8));
      const tail = Y > 9 && Y <= 12 && X >= 3 && X <= 3 + (12 - Y) * 1.4 + 0.5;
      return inRect || tail;
    };
    const dots = [[4, 4], [5, 4], [7, 4], [8, 4], [10, 4], [11, 4], [4, 5], [5, 5], [7, 5], [8, 5], [10, 5], [11, 5]];
    return bevel(15, 12, inside, {
      fill: C.mist, light: '#ffffff', dark: C.mistDim, outline: C.ink,
      paint: (x, y) => (dots.some(([a, b]) => a === x && b === y) ? C.w3 : null),
    });
  };

  S.hammer = () => {
    const head = mask([
      '.##########.',
      '############',
      '############',
      '.##########.',
    ], { fill: C.iron, light: C.ironLight, dark: C.ironDark, outline: C.ink });
    const handle = mask(['##', '##', '##', '##', '##', '##', '##', '##'],
      { fill: C.wood, light: C.woodLight, dark: C.woodDark, outline: C.ink });
    return compose(head.w, head.h + handle.h - 1, [[handle, 5, head.h - 1], [head, 0, 0]]);
  };

  // A crafting grid with a spike recipe laid out in it.
  S.grid = () => {
    // Ingots around a metal block, the way most spikes are crafted.
    const ing = { y: M.gold[2], Y: M.gold[3], x: M.iron[2], X: M.iron[4] };
    // 3x3 slots of 4x4 pixels with 1px ink gaps.
    const W = 16, H = 16;
    const recipe = ['.y.', 'yxy', '...'];
    const data = [];
    for (let y = 0; y < H; y++) {
      const row = [];
      for (let x = 0; x < W; x++) {
        const gx = Math.floor((x - 1) / 5), gy = Math.floor((y - 1) / 5);
        const lx = (x - 1) % 5, ly = (y - 1) % 5;
        if (x === 0 || y === 0 || x === W - 1 || y === H - 1 || lx === 4 || ly === 4) { row.push(C.ink); continue; }
        const slot = recipe[gy][gx];
        let col = (lx === 0 || ly === 0) ? C.w3 : C.w6;
        if (slot === 'y' && lx > 0 && ly > 0) col = (lx === 1 || ly === 1) ? ing.y : ing.Y;
        if (slot === 'x' && lx > 0 && ly > 0) col = (lx === 1 || ly === 1) ? ing.x : ing.X;
        row.push(col);
      }
      data.push(row);
    }
    return { w: W, h: H, data };
  };

  // A rolled-up scroll (for the version list).
  S.scroll = () => sprite([
    '.oooooooooooo.',
    'oPPpppppppppPo',
    'oDooooooooooDo',
    '.oWWWWWWWWWWo.',
    '.oWllllllllWo.',
    '.oWWWWWWWWWWo.',
    '.oWlllllWWWWo.',
    '.oWWWWWWWWWWo.',
    '.oWllllllllWo.',
    '.oWWWWWWWWWWo.',
    'oPPpppppppppPo',
    'oDooooooooooDo',
    '.oooooooooooo.',
  ], { o: C.ink, P: '#f3e3bd', p: '#d9c08f', D: '#9c7f4f', W: '#f1e6cb', l: '#a3906a' });

  /** Puzzle piece (compatibility). */
  S.puzzle = () => mask([
    '....####........',
    '...######.......',
    '...######.......',
    '....####........',
    '############....',
    '############....',
    '############....',
    '############.##.',
    '..##############',
    '..##############',
    '..##############',
    '..##############',
    '############.##.',
    '############....',
    '############....',
    '############....',
  ], { fill: C.lime, light: C.limeLight, dark: C.limeDark, outline: C.ink });

  // ------------------------------------------------------------ backgrounds
  /**
   * Stone-brick wall. Each brick gets a slightly different tone, a lit top-left
   * edge and a mortar line below and to its right. `tone(x, y)` returns a
   * 0..1 brightness for the spot (for vignettes and torch light).
   */
  function bricks(ctx, x0, y0, w, h, { bw = 10, bh = 5, seed = 1, ramp, tone, mask } = {}) {
    const rand = rng(seed);
    const cool = [C.w0, C.w1, C.w2, C.w3, C.w4, C.w5, C.w6];
    const pick = typeof ramp === 'function' ? ramp : () => ramp || cool;
    const jitter = {};
    for (let y = 0; y < h; y++) {
      const row = Math.floor((y0 + y) / bh);
      const off = row % 2 ? Math.floor(bw / 2) : 0;
      for (let x = 0; x < w; x++) {
        const X = x0 + x, Y = y0 + y;
        if (mask && !mask(X, Y)) continue;
        const col = Math.floor((X + off) / bw);
        const key = row + ':' + col;
        if (!(key in jitter)) jitter[key] = (rand() - 0.5) * 0.7;
        const lx = (X + off) % bw, ly = Y % bh;
        const t = tone ? tone(X, Y) : 0.5;
        const R = pick(X, Y);
        // Base level in the ramp: brightness plus this brick's own variation.
        const lvl = t * (R.length - 2) + 0.5 + jitter[key];
        let i = Math.max(0, Math.min(R.length - 2, Math.floor(lvl)));
        const f = lvl - Math.floor(lvl);
        let c;
        if (lx === bw - 1 || ly === bh - 1) c = R[Math.max(0, i - 1)];          // mortar
        else if (ly === 0) c = dither(X, Y, f, R[i], R[Math.min(R.length - 1, i + 1)]); // lit top edge
        else c = R[i];
        px(ctx, X, Y, c);
      }
    }
  }

  /**
   * Torchlight for `bricks`: each torch is { x, y, r }. Returns a tone (how lit
   * the stone is) and a ramp (cool stone, dithered into warm near the flames).
   */
  function torchlight(torches, { base = 0.22, falloff = null } = {}) {
    const cool = [C.w0, C.w1, C.w2, C.w3, C.w4, C.w5, C.w6];
    const tone = (x, y) => {
      let t = base - (falloff ? falloff(x, y) : 0);
      torches.forEach((k) => { t += Math.max(0, 1 - Math.hypot(x - k.x, (y - k.y) * 1.15) / k.r) * 0.6; });
      return Math.max(0, Math.min(0.95, t));
    };
    const ramp = (x, y) => {
      let w = 0;
      torches.forEach((k) => { w = Math.max(w, 1 - Math.hypot(x - k.x, (y - k.y) * 1.15) / (k.r * 0.75)); });
      return dither(x, y, Math.max(0, w) * 1.3, false, true) ? C.warm : cool;
    };
    return { tone, ramp };
  }

  /** A stone floor: a lit lip on top, big slabs below. `lit(x)` brightens the lip. */
  function floor(ctx, x0, y0, w, h, { seed = 3, lit, mask } = {}) {
    const rand = rng(seed);
    let next = x0 + 4 + Math.floor(rand() * 10);
    const seams = [];
    while (next < x0 + w) { seams.push(next); next += 12 + Math.floor(rand() * 10); }
    for (let x = x0; x < x0 + w; x++) {
      const glowing = lit ? lit(x) : 0;
      for (let y = y0; y < y0 + h; y++) {
        if (mask && !mask(x, y)) continue;
        const d = y - y0;
        let c;
        if (d === 0) c = dither(x, y, glowing, C.w5, '#8c6a5a');
        else if (d === 1) c = dither(x, y, glowing * 0.8, C.w3, C.warm[4]);
        else c = d < 4 ? C.w2 : C.w1;
        if (d > 0 && seams.includes(x)) c = C.w0;
        if (d > 1 && seams.includes(x - 1)) c = d < 4 ? C.w3 : C.w2;
        px(ctx, x, y, c);
      }
    }
  }

  /** Dust motes drifting in the air. */
  function motes(ctx, x0, y0, w, h, count, seed, avoid) {
    const rand = rng(seed);
    const colors = [C.w6, C.haze, C.mistDim];
    for (let i = 0; i < count; i++) {
      const x = x0 + Math.floor(rand() * w);
      const y = y0 + Math.floor(rand() * h);
      const k = rand();
      if (avoid && avoid(x, y)) continue;
      if (k > 0.95) draw(ctx, S.sparkle(), x - 2, y - 2);
      else px(ctx, x, y, colors[Math.floor(k * k * colors.length)]);
    }
  }

  /** Rounded-rectangle frame: clears the corners and draws a 1px outline. */
  function frame(ctx, w, h, r, outline, inner) {
    const inside = (x, y) => {
      if (x < 0 || y < 0 || x >= w || y >= h) return false;
      const cx = x < r ? r : x >= w - r ? w - r : x + 0.5;
      const cy = y < r ? r : y >= h - r ? h - r : y + 0.5;
      return Math.hypot(x + 0.5 - cx, y + 0.5 - cy) <= r;
    };
    for (let y = 0; y < h; y++) {
      for (let x = 0; x < w; x++) {
        if (!inside(x, y)) ctx.clearRect(x, y, 1, 1);
        else if (!inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) px(ctx, x, y, outline);
        else if (inner && (!inside(x, y - 2) || !inside(x - 2, y) || !inside(x + 2, y))) px(ctx, x, y, inner);
      }
    }
    return inside;
  }

  /** A small steel cone, outlined: the spikes on the isometric block. */
  S.cone = (h = 9, ramp = [C.ironLight, '#dde3ea', '#b9c3cf', '#8a96a8', '#566176'], w = 5) => {
    const [hi, light, fill, dark, deep] = ramp;
    const mid = (w - 1) / 2;
    return paint(w, h, (x, y) => {
      const hw = ((y + 0.6) / h) * (w / 2);
      const dx = x - mid;
      if (Math.abs(dx) > hw) return null;
      if (y === 0) return hi;
      if (dx === 0) return y < h * 0.7 ? hi : light;
      if (dx < 0) return dx === -1 ? light : fill;
      return dx === 1 ? dark : deep;
    }, C.ink);
  };

  /**
   * An isometric spike block: a slab seen from above at an angle, with a
   * `grid` x `grid` bed of cones standing on it.
   *   cx, top  screen position of the top face's back corner
   *   half     half the width of the top face (its height is the same)
   *   depth    height of the side faces
   *   sunk     how far the cone at depth d is pulled back into the slab, in pixels
   */
  function isoBlock(ctx, cx, top, { half = 12, depth = 5, grid = 3, cone = 9, coneW = 5, body, spikeRamp, sunk = () => 0 } = {}) {
    const [tl, tf, td, lf, ld, rf, rd] = body || [C.limeLight, C.lime, '#a3ea74', C.limeDark, '#6dbf48', C.limeDeep, '#3c7a2d'];
    const H = half; // top face is 2H wide and H tall (2:1 isometric)
    const inTop = (x, y) => Math.abs(x + 0.5 - cx) / H + Math.abs(y + 0.5 - (top + H / 2)) / (H / 2) <= 1;
    // Side faces: below the lower edges of the top face.
    for (let y = top; y < top + H + depth + 1; y++) {
      for (let x = cx - H; x < cx + H; x++) {
        const X = x + 0.5;
        const edgeY = top + H / 2 + (H / 2) * (1 - Math.abs(X - cx) / H); // lower edge of the top face
        if (y + 0.5 > edgeY && y + 0.5 <= edgeY + depth) {
          const left = X < cx;
          const lip = y + 0.5 - edgeY < 1.2;
          px(ctx, x, y, left ? (lip ? lf : ld) : (lip ? rf : rd));
        }
      }
    }
    // Top face, lighter towards the back corner.
    for (let y = top; y <= top + H; y++) {
      for (let x = cx - H; x < cx + H; x++) {
        if (!inTop(x, y)) continue;
        const t = (y - top) / H;
        px(ctx, x, y, dither(x, y, t, tf, td));
      }
    }
    // Outline: every outside pixel touching the block.
    const solid = (x, y) => {
      const X = x + 0.5;
      if (Math.abs(X - cx) > H) return false;
      const edgeY = top + H / 2 + (H / 2) * (1 - Math.abs(X - cx) / H);
      return inTop(x, y) || (y + 0.5 > edgeY && y + 0.5 <= edgeY + depth);
    };
    const ink = [];
    for (let y = top - 1; y <= top + H + depth + 1; y++) {
      for (let x = cx - H - 1; x <= cx + H; x++) {
        if (!solid(x, y) && (solid(x - 1, y) || solid(x + 1, y) || solid(x, y - 1) || solid(x, y + 1))) ink.push([x, y]);
      }
    }
    ink.forEach(([x, y]) => px(ctx, x, y, C.ink));
    // Lit rim along the two upper edges, and the front corner edge.
    for (let x = cx - H; x < cx + H; x++) {
      for (let y = top; y <= top + H; y++) if (inTop(x, y) && !inTop(x, y - 1)) { px(ctx, x, y, tl); break; }
    }
    for (let y = top + H; y < top + H + depth + 1; y++) px(ctx, cx, y, solid(cx, y) ? rf : null);

    // The bed of spikes, back to front so the near ones overlap the far ones.
    const spots = [];
    for (let i = 0; i < grid; i++) for (let j = 0; j < grid; j++) {
      const u = (i + 0.5) / grid, v = (j + 0.5) / grid;
      spots.push({ x: cx + (u - v) * H, y: top + (u + v) * (H / 2), d: u + v });
    }
    spots.sort((a, b) => a.d - b.d || a.x - b.x);
    spots.forEach((s) => {
      const whole = S.cone(typeof cone === 'function' ? cone(s.d) : cone, spikeRamp, coneW);
      const h = Math.max(0, whole.h - sunk(s.d));
      const spr = { ...whole, h, data: whole.data.slice(0, h) };
      const bx = Math.round(s.x - 0.5), by = Math.round(s.y);
      // A dark socket where the spike meets the slab.
      const r = Math.floor(coneW / 2);
      for (let dx = -r - 1; dx <= r + 1; dx++) for (let dy = 0; dy <= 1; dy++) [[dx, dy]].forEach(([dx, dy]) => {
        if (inTop(bx + dx, by + dy)) px(ctx, bx + dx, by + dy, rd);
      });
      draw(ctx, spr, bx - Math.floor(spr.w / 2), by - spr.h + 2);
    });
  }

  /**
   * The 32x32 mod icon: a lime spike block bristling with steel, glinting in
   * the torchlight of a dungeon wall. In icon.gif the spikes snap back and
   * shoot out again; the first of its frames is icon.png.
   */
  function icon(f = 0) {
    const W = 32, H = 32;
    const sub = canvas(W, H);
    const c = sub.getContext('2d');

    const inside = frame(c, W, H, 3, C.ink, null);
    // Torchlit dungeon bricks, brightest behind the block.
    bricks(c, 0, 0, W, H, {
      bw: 8, bh: 4, seed: 9,
      tone: (x, y) => Math.max(0, 0.78 - Math.hypot(x - 16, (y - 11) * 1.2) / 19),
    });

    // A soft shadow on the floor under the block.
    for (let y = 27; y < 31; y++) for (let x = 2; x < 30; x++) {
      const d = Math.abs(x + 0.5 - 16) / 14 + Math.abs(y + 0.5 - 28.5) / 2.5;
      if (d < 1 && inside(x, y)) px(c, x, y, dither(x, y, 1 - d, C.w2, C.w0));
    }

    const top = 13;
    // The far spike stands tallest so all four read clearly.
    const heights = (d) => (d < 0.75 ? 14 : d < 1.25 ? 11 : 9);
    // How much of every spike is inside the block, frame by frame: they sink slowly, wait, and shoot out, front ones first.
    const TRAP = [0, 0, 0, 0, 0, 0, 0, 0, 0.15, 0.3, 0.5, 0.7, 0.85, 0.85, 0.85, 0.85, 0.4, 0];
    const sunk = (d) => Math.round((heights(d) + 2) * (TRAP[f + Math.round(d * 2) - 2] || 0));
    isoBlock(c, 16, top, { half: 13, depth: 4, grid: 2, cone: heights, coneW: 7, sunk });
    // A glint on the tip of the tallest spike, once it is out.
    const glint = f < 5 || f > 20 ? 2 : f === 5 || f === 20 ? 1 : f === 6 || f === 19 ? 0 : -1;
    const spark = S.sparkle(C.limeLight, '#ffffff', C.lime);
    spark.data.forEach((row, j) => row.forEach((col, i) => { if (Math.abs(i - 2) + Math.abs(j - 2) <= glint) px(c, 14 + i, 1 + j, col); }));

    frame(c, W, H, 3, C.ink, null);
    return sub;
  }

  /** Marks the page as finished once fonts are loaded (the renderer waits on this). */
  function ready() {
    document.fonts.ready.then(() => requestAnimationFrame(() => { document.body.dataset.ready = '1'; }));
  }

  function param(name, fallback) {
    const v = new URLSearchParams(location.search).get(name);
    return v === null ? fallback : v;
  }

  global.PX = {
    C, M, rng, canvas, px, rect, scaled, shade, dither, vGradient, glow, sprite, bevel, mask, paint, outlined,
    draw, compose, spriteCanvas, textures, itemSprite, S, bricks, torchlight, floor, vines, spikeFloor, motes, frame, isoBlock, icon, ready, param,
  };
})(window);
