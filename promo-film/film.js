// BlackList promo: site -> download -> loader key entry -> launch -> in-game GUI.
// One morphing window is the hero; the camera pushes in the whole way.
const TOGGLES = ['KillFX', 'Glass', 'ESP', 'Sakura', 'Fly'];
// Gercek BL logosu (website/public/brand/blacklist.png, 506x196 seffaf PNG).
const LOGO_SRC = 'data:image/png;base64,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';
const LOGO_RATIO = 196 / 506;
function drawLogo(g, img, x, y, w) {
  if (img && img.complete && img.naturalWidth > 0) g.drawImage(img, x, y, w, w * LOGO_RATIO);
}
const LICENSE_KEY = 'BL-9F3A-7C21-D4E8-52B0';

function rr(g, x, y, w, h, r) {
  g.beginPath();
  g.moveTo(x + r, y);
  g.arcTo(x + w, y, x + w, y + h, r);
  g.arcTo(x + w, y + h, x, y + h, r);
  g.arcTo(x, y + h, x, y, r);
  g.arcTo(x, y, x + w, y, r);
  g.closePath();
}
function txt(g, s, x, y, size, color, weight, align) {
  g.fillStyle = color;
  g.font = `${weight || 600} ${size}px Inter, Arial, sans-serif`;
  g.textAlign = align || 'left';
  g.textBaseline = 'middle';
  g.fillText(s, x, y);
}
function pulse(g, x, y, p, color) {
  if (p <= 0 || p >= 1) return;
  g.save();
  g.strokeStyle = color;
  g.globalAlpha = (1 - p) * 0.85;
  g.lineWidth = 4;
  g.beginPath();
  g.arc(x, y, 12 + p * 70, 0, Math.PI * 2);
  g.stroke();
  g.restore();
}
function cursorShape(g, x, y, glow) {
  g.save();
  if (glow) {
    const gr = g.createRadialGradient(x, y, 2, x, y, 90);
    gr.addColorStop(0, 'rgba(178,132,255,0.55)');
    gr.addColorStop(1, 'rgba(178,132,255,0)');
    g.fillStyle = gr;
    g.fillRect(x - 95, y - 95, 190, 190);
  }
  g.translate(x, y);
  g.scale(2.1, 2.1);
  g.beginPath();
  g.moveTo(0, 0);
  g.lineTo(0, 17);
  g.lineTo(4.8, 13.2);
  g.lineTo(7.4, 19.4);
  g.lineTo(10.2, 18.2);
  g.lineTo(7.6, 12.2);
  g.lineTo(12.4, 12.2);
  g.closePath();
  g.fillStyle = '#ffffff';
  g.strokeStyle = 'rgba(18,8,38,0.9)';
  g.lineWidth = 1.5;
  g.fill();
  g.stroke();
  g.restore();
}

film({
  title: 'BlackList tanitim', seconds: 12, stage: '2d', size: [1920, 1080],
  look: { light: 'pool', from: [1, 1.2, 1], key: '#c09aff', backdrop: '#0d0620', top: '#05020e', accent: '#9b5cff', edge: .36, radius: .36 },
  lens: { blur: .35, bloom: .55, exposure: 1, grain: .02, vignette: .38, saturation: 1.06 },

  moves: {
    morph: [
      { t: 0, v: 0 }, { t: 2.7, v: 0 },
      { t: 3.6, v: 1, ease: 'io', pull: .12, sound: 'whoosh', db: -5 },
      { t: 12, v: 1, quiet: 'held' },
    ],
    'cursor.x': [
      { t: 0, v: 600 }, { t: 1.0, v: 600 },
      { t: 2.5, v: 1280, ease: 'io', sound: 'slide', db: -11 },
      { t: 3.0, v: 1280 },
      { t: 4.2, v: 720, ease: 'io', sound: 'slide', db: -13 },
      { t: 5.4, v: 960, ease: 'io', quiet: 'same hand journey as cursor.y' },
      { t: 9.0, v: 1560, ease: 'io', quiet: 'leaves with the window' },
      { t: 12, v: 1560, quiet: 'held off frame' },
    ],
    'cursor.y': [
      { t: 0, v: 780 }, { t: 1.0, v: 780 },
      { t: 2.5, v: 635, ease: 'io', quiet: 'paired with cursor.x' },
      { t: 3.0, v: 635 },
      { t: 4.2, v: 502, ease: 'io', quiet: 'paired with cursor.x' },
      { t: 5.4, v: 640, ease: 'io', quiet: 'paired with cursor.x' },
      { t: 9.0, v: 920, ease: 'io', quiet: 'paired with cursor.x' },
      { t: 12, v: 920, quiet: 'held' },
    ],
    progress: [
      { t: 0, v: 0 }, { t: 6.1, v: 0 },
      { t: 8.7, v: 1, ease: 'out', sound: 'riser', db: -3 },
      { t: 12, v: 1, quiet: 'held' },
    ],
    'gui.slide': [
      { t: 0, v: 0 }, { t: 9.1, v: 0 },
      { t: 10.3, v: 1, ease: 'io', pull: .12, sound: 'whoosh', db: -5 },
      { t: 12, v: 1, quiet: 'held' },
    ],
    tog0: [{ t: 0, v: 0 }, { t: 10.35, v: 0 }, { t: 10.55, v: 1, ease: 'snap', sound: 'click', db: -6 }, { t: 12, v: 1, quiet: 'held' }],
    tog1: [{ t: 0, v: 0 }, { t: 10.72, v: 0 }, { t: 10.92, v: 1, ease: 'snap', sound: 'click', db: -6 }, { t: 12, v: 1, quiet: 'held' }],
    tog2: [{ t: 0, v: 0 }, { t: 11.09, v: 0 }, { t: 11.29, v: 1, ease: 'snap', sound: 'click', db: -6 }, { t: 12, v: 1, quiet: 'held' }],
    tog3: [{ t: 0, v: 0 }, { t: 11.46, v: 0 }, { t: 11.66, v: 1, ease: 'snap', sound: 'click', db: -6 }, { t: 12, v: 1, quiet: 'held' }],
    tog4: [{ t: 0, v: 0 }, { t: 11.78, v: 0 }, { t: 11.96, v: 1, ease: 'snap', sound: 'click', db: -5 }, { t: 12, v: 1, quiet: 'held' }],
  },
  follows: { cursorGlow: { of: 'cursor.x', swing: 1.4, damp: .28, gain: 26 } },
  light: {
    key: [
      { t: 0, v: .85 }, { t: 3, v: 1.12, ease: 'soft' }, { t: 6, v: 1, ease: 'soft' },
      { t: 9, v: 1.18, ease: 'soft' }, { t: 12, v: 1.05, ease: 'soft' },
    ],
    exposure: [
      { t: 0, v: .96 }, { t: 4, v: 1.04, ease: 'soft' }, { t: 8, v: 1, ease: 'soft' }, { t: 12, v: 1.03, ease: 'soft' },
    ],
    backdrop: [{ t: 0, v: .9 }, { t: 12, v: 1, ease: 'soft' }],
  },
  focus: [
    { t: 0, on: 'browser' },
    { t: 3.1, on: 'loader', over: .7 },
    { t: 6.1, on: 'progress', over: .6 },
    { t: 9.3, on: 'gui', over: .7 },
  ],
  camera: [
    { t: 0, pos: [960, 540], zoom: .92 },
    { t: 3, pos: [960, 545], zoom: 1.0, ease: 'flow' },
    { t: 6, pos: [960, 535], zoom: 1.08, ease: 'flow' },
    { t: 9, pos: [1000, 540], zoom: 1.14, ease: 'flow' },
    { t: 12, pos: [1120, 540], zoom: 1.22, ease: 'flow' },
  ],
  setup(D) {
    const img = new Image();
    img.src = LOGO_SRC;
    D.logo = img;
  },
  sound: {
    bed: { s: 'night', db: -7 }, hush: [[8.6, 9.15]],
    cues: [
      { t: 2.5, s: 'click', db: -2, for: 'download button press' },
      { t: 5.45, s: 'click', db: -2, for: 'loader start press' },
      { t: 9.7, s: 'power-up', db: -4, for: 'in-game GUI arrives' },
    ],
  },

  draw(t, m, D) {
    const morph = m.morph, cx = m['cursor.x'], cy = m['cursor.y'];
    const prog = m.progress, slide = m['gui.slide'];
    const winW = D.lerp(1440, 980, morph), winH = D.lerp(780, 640, morph);
    const winX = (D.W - winW) / 2, winY = D.lerp(150, 220, morph);
    const panelW = 560, panelH = 720;
    const panelX = D.lerp(D.W + 60, 1280, slide), panelY = 170;
    const gameA = D.part(t, 8.75, 9.5, 'io');

    D.mark('browser', [960, 540, 1440, 780]);
    D.mark('loader', [960, 540, winW, winH]);
    D.mark('progress', [960, 510, 780, 380]);
    D.mark('gui', [panelX + panelW / 2, panelY + panelH / 2, panelW, panelH]);

    // backdrop: deep room, dust in the light, one purple glow behind the hero
    D.layer(.1, (g) => {
      const bg = g.createLinearGradient(0, 0, 0, D.H);
      bg.addColorStop(0, '#070313'); bg.addColorStop(.55, '#150833'); bg.addColorStop(1, '#05020f');
      g.fillStyle = bg; g.fillRect(-200, -120, D.W + 400, D.H + 240);
      const glow = g.createRadialGradient(960, 520, 80, 960, 520, 900);
      glow.addColorStop(0, `rgba(139,77,255,${.30 * m['light.key']})`);
      glow.addColorStop(1, 'rgba(139,77,255,0)');
      g.fillStyle = glow; g.fillRect(0, 0, D.W, D.H);
      for (let i = 0; i < 70; i++) {
        const sx = D.rnd(i * 3 + 11) * D.W, sy = D.rnd(i * 5 + 31) * D.H;
        const tw = .25 + .45 * (0.5 + 0.5 * Math.sin(t * 1.4 + i * 1.7));
        g.fillStyle = `rgba(205,180,255,${tw * .5})`;
        g.beginPath(); g.arc(sx, sy + Math.sin(t * .6 + i) * 4, 1 + D.rnd(i + 90) * 2.2, 0, 7); g.fill();
      }
    });

    // in-game world, revealed at the payoff
    if (gameA > 0) D.layer(.55, (g) => {
      g.save(); g.globalAlpha = gameA;
      const sky = g.createLinearGradient(0, 0, 0, D.H);
      sky.addColorStop(0, '#1b0d3a'); sky.addColorStop(.62, '#3d1c74'); sky.addColorStop(1, '#170832');
      g.fillStyle = sky; g.fillRect(-100, -60, D.W + 200, D.H + 120);
      g.fillStyle = '#e9ddff'; g.fillRect(210, 150, 46, 46);
      g.fillStyle = 'rgba(233,221,255,0.85)';
      for (let i = 0; i < 40; i++) { g.fillRect(D.rnd(i + 200) * D.W, D.rnd(i + 400) * D.H * .42, 4, 4); }
      const hill = (base, color, step, seed) => {
        g.fillStyle = color;
        for (let x = -60; x < D.W + 60; x += step) {
          const raw = (Math.sin(x * .004 + seed) * .5 + .5) * 170 + 90;
          const hgt = Math.round(raw / 18) * 18; // quantized steps, Minecraft-like
          g.fillRect(x, base - hgt, step + 1, hgt + 160);
        }
      };
      hill(920, '#22103f', 84, 1.7);
      hill(990, '#2e6339', 70, 4.2);
      g.fillStyle = '#6b4a2f'; g.fillRect(-100, 1010, D.W + 200, 130);
      // crosshair + hotbar
      g.strokeStyle = 'rgba(255,255,255,0.92)'; g.lineWidth = 4;
      g.beginPath();
      g.moveTo(960 - 18, 497); g.lineTo(960 + 18, 497);
      g.moveTo(960, 497 - 18); g.lineTo(960, 497 + 18);
      g.stroke();
      const slot = 62, hx = 960 - slot * 9 / 2;
      for (let i = 0; i < 9; i++) {
        rr(g, hx + i * slot, 938, slot - 6, slot - 6, 7);
        g.fillStyle = 'rgba(10,6,24,0.55)'; g.fill();
        g.strokeStyle = i === 0 ? '#ffffff' : 'rgba(255,255,255,0.35)'; g.lineWidth = i === 0 ? 4 : 2; g.stroke();
      }
      g.fillStyle = '#8b4dff'; g.fillRect(hx + 10, 948, slot - 26, slot - 26);
      rr(g, 430, 104, 300, 50, 25);
      g.fillStyle = 'rgba(10,6,24,0.72)'; g.fill();
      g.strokeStyle = 'rgba(155,92,255,0.55)'; g.lineWidth = 2; g.stroke();
      txt(g, 'BlackList · 1.21.11', 456, 130, 23, '#e9ddff', 700);
      g.restore();
    });

    // the morphing hero window
    if (gameA < 1) D.layer(1, (g) => {
      g.save(); g.globalAlpha *= (1 - gameA);
      g.shadowColor = 'rgba(124,58,237,0.5)'; g.shadowBlur = 60;
      rr(g, winX, winY, winW, winH, 26);
      const wg = g.createLinearGradient(winX, winY, winX, winY + winH);
      wg.addColorStop(0, '#331b66'); wg.addColorStop(.5, '#241147'); wg.addColorStop(1, '#180b33');
      g.fillStyle = wg; g.fill();
      g.shadowBlur = 0;
      rr(g, winX, winY, winW, winH, 26);
      g.strokeStyle = 'rgba(178,132,255,0.65)'; g.lineWidth = 2; g.stroke();
      // title bar
      rr(g, winX, winY, winW, 62, 26); g.fillStyle = '#2c1760'; g.fill();
      g.fillRect(winX, winY + 34, winW, 28);
      ['#ff5f57', '#febc2e', '#28c840'].forEach((c, i) => {
        g.beginPath(); g.arc(winX + 30 + i * 34, winY + 31, 9, 0, 7); g.fillStyle = c; g.fill();
      });
      const pill = morph < .5 ? 'blacklist.gg' : 'BlackList Loader';
      rr(g, winX + 120, winY + 17, 330, 30, 15); g.fillStyle = '#3a2078'; g.fill();
      txt(g, pill, winX + 140, winY + 33, 19, '#d9c9ff', 600);
      txt(g, morph < .5 ? '' : '1.21.11', winX + winW - 28, winY + 33, 20, '#b9a5e8', 600, 'right');

      // scene 1 content: the site
      const siteA = D.clamp(1 - morph * 1.7);
      if (siteA > 0) {
        g.save(); g.globalAlpha *= siteA;
        drawLogo(g, D.logo, winX + 64, winY + 104, 400);
        txt(g, 'VIP LOADER', winX + 66, winY + 318, 44, '#b18cff', 800);
        g.fillStyle = 'rgba(220,205,255,0.45)';
        [352, 386, 420].forEach((dy, i) => { rr(g, winX + 66, winY + dy, winW * (i === 2 ? .26 : .32), 15, 8); g.fill(); });
        const bx = winX + winW * .56, by = winY + winH * .58, bw = 470, bh = 66;
        const flash = D.part(t, 2.3, 2.55, 'out') * (1 - D.part(t, 2.85, 3.25, 'io'));
        g.shadowColor = `rgba(155,92,255,${.5 + flash * .6})`; g.shadowBlur = 26 + flash * 40;
        rr(g, bx, by, bw, bh, 20);
        g.fillStyle = flash > .12 ? '#a06bff' : '#8b4dff'; g.fill();
        g.shadowBlur = 0;
        txt(g, 'İNDİR', bx + bw / 2, by + bh / 2 + 2, 30, '#ffffff', 800, 'center');
        pulse(g, bx + bw / 2, by + bh / 2, D.part(t, 2.45, 3.05, 'out'), '#c09aff');
        for (let i = 0; i < 3; i++) {
          rr(g, winX + 64 + i * (winW * .24 + 22), winY + winH * .76, winW * .24, 68, 16);
          g.fillStyle = '#2e1a5e'; g.fill();
          g.strokeStyle = 'rgba(155,92,255,0.4)'; g.lineWidth = 2; g.stroke();
        }
        g.restore();
      }

      // scene 2/3 content: the loader
      const loadA = D.clamp((morph - .45) * 2);
      if (loadA > 0) {
        g.save(); g.globalAlpha *= loadA;
        drawLogo(g, D.logo, 960 - 155, winY + 62, 310);
        txt(g, 'BlackList Loader', 960, winY + 220, 34, '#f3efff', 700, 'center');

        const progA = D.part(t, 6.0, 6.35, 'io');
        // key entry
        if (progA < 1) {
          g.save(); g.globalAlpha *= (1 - progA);
          const ix = 960 - 330, iy = winY + 252, iw = 660;
          rr(g, ix, iy, iw, 68, 16); g.fillStyle = '#0d0620'; g.fill();
          g.strokeStyle = 'rgba(155,92,255,0.7)'; g.lineWidth = 2; g.stroke();
          const shown = Math.floor(D.part(t, 3.85, 5.15, 'out') * LICENSE_KEY.length);
          const typed = LICENSE_KEY.slice(0, shown);
          txt(g, typed, ix + 26, iy + 36, 27, '#e9ddff', 700);
          if (shown < LICENSE_KEY.length && Math.floor(t * 2) % 2 === 0) {
            g.fillStyle = '#e9ddff';
            g.fillRect(ix + 28 + g.measureText(typed).width, iy + 18, 3, 32);
          }
          const bw = 360, bx = 960 - bw / 2, by = winY + 352;
          const flash = D.part(t, 5.3, 5.52, 'out') * (1 - D.part(t, 5.75, 6.05, 'io'));
          g.shadowColor = `rgba(155,92,255,${.5 + flash * .6})`; g.shadowBlur = 24 + flash * 44;
          rr(g, bx, by, bw, 62, 18);
          g.fillStyle = flash > .12 ? '#a06bff' : '#8b4dff'; g.fill();
          g.shadowBlur = 0;
          txt(g, 'BAŞLAT', 960, by + 33, 28, '#ffffff', 800, 'center');
          pulse(g, 960, by + 31, D.part(t, 5.4, 6.0, 'out'), '#c09aff');
          txt(g, 'Lisans anahtarını gir', 960, by + 96, 22, '#9d84d8', 600, 'center');
          g.restore();
        }
        // launch progress
        if (progA > 0) {
          g.save(); g.globalAlpha *= progA;
          const status = prog < .34 ? 'Lisans doğrulanıyor' : prog < .72 ? 'Paket indiriliyor' : 'Oyun başlatılıyor';
          const barX = 960 - 360, barY = winY + 300, barW = 720;
          rr(g, barX, barY, barW, 22, 11); g.fillStyle = '#0d0620'; g.fill();
          if (prog > .02) {
            rr(g, barX, barY, Math.max(24, barW * prog), 22, 11);
            const pg = g.createLinearGradient(barX, 0, barX + barW, 0);
            pg.addColorStop(0, '#8b4dff'); pg.addColorStop(1, '#c09aff');
            g.fillStyle = pg; g.fill();
          }
          txt(g, status, 960, winY + 374, 28, '#e9ddff', 700, 'center');
          txt(g, `${Math.round(prog * 100)}%`, 960, winY + 420, 24, '#9d84d8', 600, 'center');
          g.restore();
        }
        g.restore();
      }
      g.restore();
    });

    // in-game GUI panel slides in over the world
    if (slide > 0) D.layer(1.1, (g) => {
      g.save();
      g.shadowColor = 'rgba(0,0,0,0.55)'; g.shadowBlur = 44;
      rr(g, panelX, panelY, panelW, panelH, 24);
      const pg2 = g.createLinearGradient(panelX, panelY, panelX, panelY + panelH);
      pg2.addColorStop(0, '#452482'); pg2.addColorStop(.5, '#331963'); pg2.addColorStop(1, '#221047');
      g.fillStyle = pg2; g.fill();
      g.shadowBlur = 0;
      rr(g, panelX + 10, panelY + 10, panelW - 20, 120, 18);
      g.fillStyle = 'rgba(178,132,255,0.16)'; g.fill();
      rr(g, panelX, panelY, panelW, panelH, 24);
      g.strokeStyle = 'rgba(178,132,255,0.6)'; g.lineWidth = 2; g.stroke();
      drawLogo(g, D.logo, panelX + panelW - 172, panelY + 24, 142);
      txt(g, 'BlackList', panelX + 30, panelY + 52, 32, '#f3efff', 800);
      txt(g, 'VIP LOADER', panelX + 30, panelY + 84, 19, '#9d84d8', 600);
      TOGGLES.forEach((name, i) => {
        const on = [m.tog0, m.tog1, m.tog2, m.tog3, m.tog4][i] > .5;
        const ry = panelY + 118 + i * 84;
        rr(g, panelX + 22, ry, panelW - 44, 62, 16);
        g.fillStyle = on ? 'rgba(178,120,255,0.52)' : 'rgba(255,255,255,0.10)'; g.fill();
        txt(g, name, panelX + 44, ry + 32, 25, '#e9ddff', 700);
        const tw = 64, tx = panelX + panelW - 44 - tw, ty = ry + 16;
        rr(g, tx, ty, tw, 30, 15);
        g.fillStyle = on ? '#8b4dff' : '#3a2a63'; g.fill();
        g.beginPath();
        g.arc(tx + (on ? tw - 15 : 15), ty + 15, 11, 0, 7);
        g.fillStyle = '#ffffff'; g.fill();
      });
      txt(g, 'Minecraft 1.21.11', panelX + 30, panelY + panelH - 36, 20, '#9d84d8', 600);
      g.restore();
    });

    // cursor rides on top, with its glow trailing behind the hand
    if (t < 8.6) D.layer(1.3, (g) => {
      cursorShape(g, cx + m.cursorGlow, cy + Math.sin(t * 2.2) * 2, true);
    });
  },
});
