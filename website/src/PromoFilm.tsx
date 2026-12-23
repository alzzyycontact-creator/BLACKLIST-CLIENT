import { useEffect, useRef, useState } from "react";

export interface FilmLabels {
  film1: string;
  film2: string;
  film3: string;
  film4: string;
  filmDownload: string;
  filmStart: string;
  filmStatus1: string;
  filmStatus2: string;
  filmStatus3: string;
  filmMusic: string;
}

/**
 * Canvas promo sequence: site -> download -> loader key entry -> launch
 * -> Minecraft with the client GUI. Pure 2D drawing, no assets; the music
 * toggle plays a small procedural WebAudio loop (no audio file needed).
 */
const DURATION = 18;

function clamp01(v: number) {
  return Math.max(0, Math.min(1, v));
}
function seg(t: number, a: number, b: number) {
  return clamp01((t - a) / (b - a));
}
function ease(v: number) {
  return v < 0.5 ? 2 * v * v : 1 - Math.pow(-2 * v + 2, 2) / 2;
}
function lerp(a: number, b: number, v: number) {
  return a + (b - a) * v;
}

function rr(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number,
) {
  ctx.beginPath();
  ctx.moveTo(x + r, y);
  ctx.arcTo(x + w, y, x + w, y + h, r);
  ctx.arcTo(x + w, y + h, x, y + h, r);
  ctx.arcTo(x, y + h, x, y, r);
  ctx.arcTo(x, y, x + w, y, r);
  ctx.closePath();
}

function cursor(ctx: CanvasRenderingContext2D, x: number, y: number, s: number) {
  ctx.save();
  ctx.translate(x, y);
  ctx.scale(s, s);
  ctx.beginPath();
  ctx.moveTo(0, 0);
  ctx.lineTo(0, 16);
  ctx.lineTo(4.4, 12.4);
  ctx.lineTo(6.8, 17.5);
  ctx.lineTo(9.2, 16.4);
  ctx.lineTo(6.9, 11.4);
  ctx.lineTo(11.5, 11.4);
  ctx.closePath();
  ctx.fillStyle = "#ffffff";
  ctx.strokeStyle = "rgba(20,10,40,0.85)";
  ctx.lineWidth = 1.4;
  ctx.fill();
  ctx.stroke();
  ctx.restore();
}

function clickPulse(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  p: number,
) {
  if (p <= 0 || p >= 1) return;
  ctx.save();
  ctx.strokeStyle = `rgba(185,140,255,${(1 - p) * 0.9})`;
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.arc(x, y, 4 + p * 26, 0, Math.PI * 2);
  ctx.stroke();
  ctx.restore();
}

// --- procedural music: kick + hats + bass + arp (Am F C G), 118 BPM -------
function startMusic() {
  const Ctx =
    window.AudioContext ||
    (window as unknown as { webkitAudioContext: typeof AudioContext })
      .webkitAudioContext;
  const ctx = new Ctx();
  const master = ctx.createGain();
  master.gain.value = 0.14;
  master.connect(ctx.destination);
  const bpm = 118;
  const stepDur = 60 / bpm / 2; // eighth notes
  const bassRoots = [55, 43.65, 65.41, 49]; // A1 F1 C2 G1
  const arpPool = [
    220, 261.63, 329.63, 440, 349.23, 329.63, 261.63, 220,
    174.61, 220, 261.63, 349.23, 329.63, 261.63, 220, 174.61,
    196, 246.94, 329.63, 392, 329.63, 246.94, 196, 164.81,
    164.81, 196, 246.94, 329.63, 392, 329.63, 246.94, 196,
  ];
  const noise = ctx.createBuffer(1, ctx.sampleRate * 0.2, ctx.sampleRate);
  const noiseData = noise.getChannelData(0);
  for (let i = 0; i < noiseData.length; i++)
    noiseData[i] = Math.random() * 2 - 1;
  const tone = (
    type: OscillatorType,
    freq: number,
    t: number,
    dur: number,
    gain: number,
    slideTo?: number,
  ) => {
    const osc = ctx.createOscillator();
    const g = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, t);
    if (slideTo)
      osc.frequency.exponentialRampToValueAtTime(Math.max(20, slideTo), t + dur);
    g.gain.setValueAtTime(gain, t);
    g.gain.exponentialRampToValueAtTime(0.001, t + dur);
    osc.connect(g).connect(master);
    osc.start(t);
    osc.stop(t + dur + 0.02);
  };
  const hat = (t: number) => {
    const src = ctx.createBufferSource();
    src.buffer = noise;
    const hp = ctx.createBiquadFilter();
    hp.type = "highpass";
    hp.frequency.value = 7000;
    const g = ctx.createGain();
    g.gain.setValueAtTime(0.16, t);
    g.gain.exponentialRampToValueAtTime(0.001, t + 0.05);
    src.connect(hp).connect(g).connect(master);
    src.start(t);
    src.stop(t + 0.08);
  };
  let step = 0;
  let next = ctx.currentTime + 0.08;
  const tick = () => {
    while (next < ctx.currentTime + 0.2) {
      const bar = Math.floor(step / 8) % 4;
      const eighth = step % 8;
      if (eighth % 2 === 0) tone("sine", 130, next, 0.13, 0.9, 42); // kick
      else hat(next);
      if (eighth % 2 === 0)
        tone("triangle", bassRoots[bar], next, 0.24, 0.5); // bass
      tone("triangle", arpPool[step % 32], next, 0.16, 0.16); // arp
      step++;
      next += stepDur;
    }
  };
  const timer = window.setInterval(tick, 40);
  tick();
  return () => {
    window.clearInterval(timer);
    void ctx.close().catch(() => undefined);
  };
}

export default function PromoFilm({ labels }: { labels: FilmLabels }) {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const wrapRef = useRef<HTMLDivElement>(null);
  const logoRef = useRef<HTMLImageElement | null>(null);
  const [playing, setPlaying] = useState(false);
  const stopRef = useRef<(() => void) | null>(null);

  useEffect(() => {
    if (!logoRef.current) {
      const img = new Image();
      img.src = "/brand/blacklist.png";
      logoRef.current = img;
    }
    const canvas = canvasRef.current!;
    const wrap = wrapRef.current!;
    const ctx = canvas.getContext("2d")!;
    const reduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    let raf = 0;
    let visible = true;
    let W = 800;
    let H = 450;

    const draw = (t: number) => {
      const w = W;
      const h = H;
      const u = Math.min(w, h) / 450; // scale unit
      // background
      const bg = ctx.createLinearGradient(0, 0, 0, h);
      bg.addColorStop(0, "#0d0620");
      bg.addColorStop(0.55, "#1b0b38");
      bg.addColorStop(1, "#0a0518");
      ctx.fillStyle = bg;
      ctx.fillRect(0, 0, w, h);

      const scene = t < 4.5 ? 1 : t < 9 ? 2 : t < 13 ? 3 : 4;
      const sceneT =
        scene === 1 ? t : scene === 2 ? t - 4.5 : scene === 3 ? t - 9 : t - 13;
      const sceneLen = scene === 1 ? 4.5 : scene === 2 ? 4.5 : scene === 3 ? 4 : 5;
      const fadeIn = clamp01(sceneT / 0.45);
      const fadeOut = clamp01((sceneLen - sceneT) / 0.45);
      const alpha = Math.min(fadeIn, fadeOut, 1);
      ctx.save();
      ctx.globalAlpha = alpha;

      const font = (weight: number, size: number) =>
        `${weight} ${size * u}px Inter, system-ui, sans-serif`;
      const drawLogo = (lx: number, ly: number, lw: number) => {
        const im = logoRef.current;
        if (im && im.complete && im.naturalWidth > 0)
          ctx.drawImage(im, lx, ly, lw, lw * (196 / 506));
      };

      const windowShell = (
        x: number, y: number, ww: number, hh: number, title: string, pill?: string,
      ) => {
        ctx.save();
        ctx.shadowColor = "rgba(124,58,237,0.45)";
        ctx.shadowBlur = 40 * u;
        rr(ctx, x, y, ww, hh, 14 * u);
        ctx.fillStyle = "#150a2e";
        ctx.fill();
        ctx.restore();
        rr(ctx, x, y, ww, hh, 14 * u);
        ctx.strokeStyle = "rgba(155,92,255,0.45)";
        ctx.lineWidth = 1.2;
        ctx.stroke();
        // title bar
        rr(ctx, x, y, ww, 34 * u, 14 * u);
        ctx.fillStyle = "#1e0f42";
        ctx.fill();
        ctx.fillRect(x, y + 18 * u, ww, 16 * u);
        ["#ff5f57", "#febc2e", "#28c840"].forEach((c, i) => {
          ctx.beginPath();
          ctx.arc(x + 16 * u + i * 18 * u, y + 17 * u, 5 * u, 0, Math.PI * 2);
          ctx.fillStyle = c;
          ctx.fill();
        });
        if (pill) {
          rr(ctx, x + 64 * u, y + 8 * u, 170 * u, 18 * u, 9 * u);
          ctx.fillStyle = "#2a1854";
          ctx.fill();
          ctx.fillStyle = "#cdbcf7";
          ctx.font = font(500, 10);
          ctx.textAlign = "left";
          ctx.textBaseline = "middle";
          ctx.fillText(pill, x + 76 * u, y + 17.5 * u);
        }
        ctx.fillStyle = "#d9c9ff";
        ctx.font = font(600, 11);
        ctx.textAlign = "right";
        ctx.fillText(title, x + ww - 14 * u, y + 17.5 * u);
      };

      if (scene === 1) {
        const x = w * 0.09;
        const y = h * 0.1;
        const ww = w * 0.82;
        const hh = h * 0.72;
        windowShell(x, y, ww, hh, "", "blacklist.gg");
        // hero: real logo + tagline
        drawLogo(x + 34 * u, y + 52 * u, 190 * u);
        ctx.fillStyle = "#b18cff";
        ctx.font = font(800, 26);
        ctx.textAlign = "left";
        ctx.fillText("VIP LOADER", x + 36 * u, y + 162 * u);
        ctx.fillStyle = "rgba(220,205,255,0.5)";
        [188, 210, 232].forEach((dy, i) => {
          rr(ctx, x + 36 * u, y + dy * u, ww * (i === 2 ? 0.3 : 0.34), 9 * u, 5 * u);
          ctx.fill();
        });
        // download button
        const bx = x + ww * 0.55;
        const by = y + hh * 0.52;
        const bw = ww * 0.34;
        const bh = 44 * u;
        const flash = seg(sceneT, 3.45, 3.7) * (1 - seg(sceneT, 3.9, 4.3));
        ctx.save();
        ctx.shadowColor = `rgba(155,92,255,${0.5 + flash * 0.5})`;
        ctx.shadowBlur = (18 + flash * 26) * u;
        rr(ctx, bx, by, bw, bh, 12 * u);
        ctx.fillStyle = flash > 0.1 ? "#b07bff" : "#8b4dff";
        ctx.fill();
        ctx.restore();
        ctx.fillStyle = "#ffffff";
        ctx.font = font(700, 16);
        ctx.textAlign = "center";
        ctx.fillText(labels.filmDownload, bx + bw / 2, by + bh / 2 + 1);
        // mini cards
        for (let i = 0; i < 3; i++) {
          rr(ctx, x + 34 * u + i * (ww * 0.24 + 14 * u), y + hh * 0.74, ww * 0.24, 40 * u, 10 * u);
          ctx.fillStyle = "#201145";
          ctx.fill();
          ctx.strokeStyle = "rgba(155,92,255,0.3)";
          ctx.stroke();
        }
        // cursor journey to the button
        const p = ease(seg(sceneT, 1.2, 3.3));
        const cx = lerp(w * 0.3, bx + bw / 2, p);
        const cy = lerp(h * 0.72, by + bh / 2, p) + Math.sin(sceneT * 3) * 2 * u * (1 - p);
        cursor(ctx, cx, cy, u);
        clickPulse(ctx, bx + bw / 2, by + bh / 2, seg(sceneT, 3.45, 4.2));
      } else if (scene === 2 || scene === 3) {
        const ww = w * 0.52;
        const hh = h * 0.64;
        const x = (w - ww) / 2;
        const y = h * 0.12;
        windowShell(x, y, ww, hh, "BlackList Loader");
        // logo (real brand mark)
        drawLogo(x + ww / 2 - 78 * u, y + 40 * u, 156 * u);
        ctx.font = font(700, 17);
        ctx.fillText("BlackList Loader", x + ww / 2, y + 122 * u);
        if (scene === 2) {
          // license input with typing
          const full = "BL-9F3A-7C21-D4E8-52B0";
          const shown = Math.floor(seg(sceneT, 0.8, 3.0) * full.length);
          const ix = x + ww * 0.16;
          const iy = y + 142 * u;
          const iw = ww * 0.68;
          rr(ctx, ix, iy, iw, 42 * u, 10 * u);
          ctx.fillStyle = "#0d0620";
          ctx.fill();
          ctx.strokeStyle = "rgba(155,92,255,0.55)";
          ctx.stroke();
          ctx.fillStyle = "#e9ddff";
          ctx.font = font(600, 15);
          ctx.textAlign = "left";
          const typed = full.slice(0, shown);
          ctx.fillText(typed, ix + 14 * u, iy + 22 * u);
          const tw = ctx.measureText(typed).width;
          if (Math.floor(sceneT * 2) % 2 === 0 && shown < full.length) {
            ctx.fillRect(ix + 16 * u + tw, iy + 11 * u, 2 * u, 20 * u);
          }
          // start button
          const bw = ww * 0.36;
          const bx = x + ww / 2 - bw / 2;
          const by = y + 202 * u;
          const flash = seg(sceneT, 3.7, 3.95) * (1 - seg(sceneT, 4.05, 4.4));
          ctx.save();
          ctx.shadowColor = `rgba(155,92,255,${0.45 + flash * 0.5})`;
          ctx.shadowBlur = (16 + flash * 24) * u;
          rr(ctx, bx, by, bw, 40 * u, 11 * u);
          ctx.fillStyle = flash > 0.1 ? "#b07bff" : "#8b4dff";
          ctx.fill();
          ctx.restore();
          ctx.fillStyle = "#ffffff";
          ctx.font = font(700, 15);
          ctx.textAlign = "center";
          ctx.fillText(labels.filmStart, bx + bw / 2, by + 21 * u);
          const p = ease(seg(sceneT, 2.6, 3.6));
          cursor(
            ctx,
            lerp(w * 0.82, bx + bw / 2, p),
            lerp(h * 0.8, by + 20 * u, p),
            u,
          );
          clickPulse(ctx, bx + bw / 2, by + 20 * u, seg(sceneT, 3.7, 4.4));
        } else {
          // progress: verify -> download -> launch
          const p = clamp01(seg(sceneT, 0.3, 3.4));
          const status =
            p < 0.34
              ? labels.filmStatus1
              : p < 0.72
                ? labels.filmStatus2
                : labels.filmStatus3;
          const barX = x + ww * 0.14;
          const barW = ww * 0.72;
          const barY = y + 172 * u;
          rr(ctx, barX, barY, barW, 14 * u, 7 * u);
          ctx.fillStyle = "#0d0620";
          ctx.fill();
          if (p > 0.02) {
            rr(ctx, barX, barY, Math.max(14 * u, barW * p), 14 * u, 7 * u);
            const g2 = ctx.createLinearGradient(barX, 0, barX + barW, 0);
            g2.addColorStop(0, "#8b4dff");
            g2.addColorStop(1, "#c09aff");
            ctx.fillStyle = g2;
            ctx.fill();
          }
          ctx.fillStyle = "#e9ddff";
          ctx.font = font(600, 15);
          ctx.textAlign = "center";
          ctx.fillText(status, x + ww / 2, y + 214 * u);
          ctx.fillStyle = "#9d84d8";
          ctx.font = font(700, 13);
          ctx.fillText(`${Math.round(p * 100)}%`, x + ww / 2, y + 240 * u);
        }
      } else {
        // scene 4: game world + client GUI slides in
        const sky = ctx.createLinearGradient(0, 0, 0, h);
        sky.addColorStop(0, "#2a1656");
        sky.addColorStop(0.62, "#5b2ea6");
        sky.addColorStop(1, "#241046");
        ctx.fillStyle = sky;
        ctx.fillRect(0, 0, w, h);
        // square sun + stars
        ctx.fillStyle = "#e9ddff";
        ctx.fillRect(w * 0.12, h * 0.16, 26 * u, 26 * u);
        ctx.fillStyle = "rgba(233,221,255,0.8)";
        for (let i = 0; i < 26; i++) {
          const sx = ((i * 137.5) % w) + Math.sin(i * 7.3) * 12;
          const sy = (i * 53.7) % (h * 0.5);
          ctx.fillRect(sx, sy, 2.4 * u, 2.4 * u);
        }
        // blocky hills
        const hill = (base: number, color: string, step: number, seed: number) => {
          ctx.fillStyle = color;
          for (let bx = 0; bx < w; bx += step) {
            const bh = (Math.sin(bx * 0.011 + seed) * 0.5 + 0.5) * h * 0.16 + h * 0.1;
            ctx.fillRect(bx, base - bh, step - 2 * u, bh + h * 0.1);
          }
        };
        hill(h * 0.86, "#31156b", 46 * u, 1.7);
        hill(h * 0.94, "#3f7d4e", 38 * u, 4.2);
        ctx.fillStyle = "#6b4a2f";
        ctx.fillRect(0, h * 0.94, w, h * 0.06);
        // crosshair
        ctx.strokeStyle = "rgba(255,255,255,0.9)";
        ctx.lineWidth = 2 * u;
        const cxp = w / 2;
        const cyp = h * 0.46;
        ctx.beginPath();
        ctx.moveTo(cxp - 10 * u, cyp);
        ctx.lineTo(cxp + 10 * u, cyp);
        ctx.moveTo(cxp, cyp - 10 * u);
        ctx.lineTo(cxp, cyp + 10 * u);
        ctx.stroke();
        // hotbar
        const slot = 34 * u;
        const hx = w / 2 - (slot * 9) / 2;
        for (let i = 0; i < 9; i++) {
          rr(ctx, hx + i * slot, h * 0.9, slot - 4 * u, slot - 4 * u, 4 * u);
          ctx.fillStyle = "rgba(10,6,24,0.55)";
          ctx.fill();
          ctx.strokeStyle = i === 0 ? "#ffffff" : "rgba(255,255,255,0.35)";
          ctx.lineWidth = i === 0 ? 2.4 * u : 1.2;
          ctx.stroke();
        }
        ctx.fillStyle = "#8b4dff";
        ctx.fillRect(hx + 6 * u, h * 0.9 + 6 * u, slot - 16 * u, slot - 16 * u);
        // top-left tag
        rr(ctx, 16 * u, 16 * u, 150 * u, 28 * u, 14 * u);
        ctx.fillStyle = "rgba(10,6,24,0.7)";
        ctx.fill();
        ctx.strokeStyle = "rgba(155,92,255,0.5)";
        ctx.stroke();
        ctx.fillStyle = "#e9ddff";
        ctx.font = font(700, 12);
        ctx.textAlign = "left";
        ctx.fillText("BlackList · 1.21.11", 28 * u, 30.5 * u);
        // GUI panel slides in from the right
        const slide = ease(seg(sceneT, 0.6, 1.8));
        const pw = w * 0.27;
        const px = lerp(w + 20, w - pw - w * 0.035, slide);
        const py = h * 0.16;
        const ph = h * 0.62;
        ctx.save();
        ctx.shadowColor = "rgba(0,0,0,0.5)";
        ctx.shadowBlur = 30 * u;
        rr(ctx, px, py, pw, ph, 14 * u);
        ctx.fillStyle = "rgba(18,9,40,0.94)";
        ctx.fill();
        ctx.restore();
        rr(ctx, px, py, pw, ph, 14 * u);
        ctx.strokeStyle = "rgba(155,92,255,0.5)";
        ctx.stroke();
        drawLogo(px + pw - 104 * u, py + 14 * u, 88 * u);
        ctx.fillStyle = "#f3efff";
        ctx.font = font(800, 16);
        ctx.textAlign = "left";
        ctx.fillText("BlackList", px + 16 * u, py + 30 * u);
        ctx.fillStyle = "#9d84d8";
        ctx.font = font(600, 10);
        ctx.fillText("VIP LOADER", px + 16 * u, py + 47 * u);
        const modules = ["KillFX", "Glass", "ESP", "Sakura", "Fly"];
        modules.forEach((name, i) => {
          const ry = py + (66 + i * 44) * u;
          const on = sceneT > 1.7 + i * 0.45;
          rr(ctx, px + 12 * u, ry, pw - 24 * u, 34 * u, 9 * u);
          ctx.fillStyle = on ? "rgba(139,77,255,0.22)" : "rgba(255,255,255,0.05)";
          ctx.fill();
          ctx.fillStyle = "#e9ddff";
          ctx.font = font(600, 13);
          ctx.fillText(name, px + 24 * u, ry + 21 * u);
          // toggle pill
          const tw = 34 * u;
          const tx = px + pw - 24 * u - tw;
          const ty = ry + 8 * u;
          rr(ctx, tx, ty, tw, 18 * u, 9 * u);
          ctx.fillStyle = on ? "#8b4dff" : "#3a2a63";
          ctx.fill();
          ctx.beginPath();
          ctx.arc(tx + (on ? tw - 9 * u : 9 * u), ty + 9 * u, 6.5 * u, 0, Math.PI * 2);
          ctx.fillStyle = "#ffffff";
          ctx.fill();
        });
      }

      // caption pill bottom-left
      const caption =
        scene === 1
          ? labels.film1
          : scene === 2
            ? labels.film2
            : scene === 3
              ? labels.film3
              : labels.film4;
      ctx.globalAlpha = alpha;
      ctx.font = font(700, 15);
      const cw = ctx.measureText(caption).width + 36 * u;
      rr(ctx, 18 * u, h - 52 * u, cw, 34 * u, 17 * u);
      ctx.fillStyle = "rgba(10,6,24,0.78)";
      ctx.fill();
      ctx.strokeStyle = "rgba(155,92,255,0.5)";
      ctx.stroke();
      ctx.fillStyle = "#f3efff";
      ctx.textAlign = "left";
      ctx.fillText(caption, 36 * u, h - 52 * u + 22 * u);
      ctx.restore();
    };

    const resize = () => {
      const width = wrap.clientWidth;
      const ratio = 9 / 16;
      const height = Math.round(width * ratio);
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.round(width * dpr);
      canvas.height = Math.round(height * dpr);
      canvas.style.height = `${height}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      W = width;
      H = height;
      if (reduced) draw(7);
    };
    resize();
    const ro = new ResizeObserver(resize);
    ro.observe(wrap);
    const io = new IntersectionObserver(
      (entries) => {
        visible = entries[0].isIntersecting;
      },
      { rootMargin: "120px" },
    );
    io.observe(wrap);
    if (!reduced) {
      const start = performance.now();
      const loop = () => {
        if (visible && !document.hidden)
          draw(((performance.now() - start) / 1000) % DURATION);
        raf = requestAnimationFrame(loop);
      };
      raf = requestAnimationFrame(loop);
    }
    return () => {
      cancelAnimationFrame(raf);
      ro.disconnect();
      io.disconnect();
    };
  }, [labels]);

  useEffect(
    () => () => {
      stopRef.current?.();
      stopRef.current = null;
    },
    [],
  );

  const toggleMusic = () => {
    if (playing) {
      stopRef.current?.();
      stopRef.current = null;
      setPlaying(false);
    } else {
      try {
        stopRef.current = startMusic();
        setPlaying(true);
      } catch {
        setPlaying(false);
      }
    }
  };

  return (
    <div className="promo-film">
      <div className="promo-film-stage" ref={wrapRef}>
        <canvas ref={canvasRef} role="img" aria-label={labels.film1} />
      </div>
      <div className="promo-film-controls">
        <button
          type="button"
          className="button promo-music"
          aria-pressed={playing}
          onClick={toggleMusic}
        >
          <span className={`music-bars${playing ? " playing" : ""}`} aria-hidden>
            <i />
            <i />
            <i />
            <i />
          </span>
          {labels.filmMusic}
        </button>
      </div>
    </div>
  );
}
