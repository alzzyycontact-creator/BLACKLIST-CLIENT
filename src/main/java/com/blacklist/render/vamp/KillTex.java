package com.blacklist.render.vamp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * One 1024 x 1024 texture with all the art for Kill Effects, painted in code the first time it is needed:
 * playing card faces and a card back, sprites (heart, snowflake, smoke, flame, spark, soft dot, ring, crack),
 * eight runes, an engraved gravestone and a full magic circle.
 * White sprites are tinted by the vertex colour; cards and the gravestone carry their own colours.
 */
final class KillTex {
    static final int S = 1024;
    static final Identifier ID = Identifier.of("blacklist-client", "visuals/kill_effects_atlas");
    private static boolean made, ok;

    // ---- regions (pixels): x, y, w, h
    static final int CARD_W = 140, CARD_H = 196;
    /** Card faces 0..5 (A spades, K hearts, Q diamonds, J clubs, A diamonds, K spades); 6 = back. */
    static int[] card(int i) {
        return new int[]{i * 146 + 2, 2, CARD_W, CARD_H};
    }

    static final int HEART = 0, SNOW = 1, SMOKE = 2, FLAME = 3, SPARK = 4, DOT = 5, RING = 6, CRACK = 7;

    static int[] sprite(int i) {
        return new int[]{i * 128, 204, 128, 128};
    }

    static int[] rune(int i) {
        return new int[]{(i & 7) * 128, 336, 128, 128};
    }

    static final int[] GRAVE = {0, 470, 220, 300};
    static final int[] CIRCLE = {500, 470, 520, 520};

    private KillTex() {
    }

    /** Makes the texture once; false if that failed (callers then draw plain shapes). */
    private static int generation=-1;
    static boolean ready() {
        int now=com.blacklist.render.PostEffects.resourceGeneration;
        if(generation!=now) {
            if(made)MinecraftClient.getInstance().getTextureManager().destroyTexture(ID);
            generation=now;made=false;ok=false;
        }
        if (made) {
            return ok;
        }
        made = true;
        try {
            Canvas c = new Canvas(S);
            for (int i = 0; i < 6; i++) face(c, card(i), i);
            back(c, card(6));
            heart(c, sprite(HEART));
            snowflake(c, sprite(SNOW));
            smoke(c, sprite(SMOKE));
            flame(c, sprite(FLAME));
            spark(c, sprite(SPARK));
            dot(c, sprite(DOT));
            ring(c, sprite(RING));
            crack(c, sprite(CRACK));
            for (int i = 0; i < 8; i++) rune(c, rune(i), i, 1.0);
            grave(c, GRAVE);
            circle(c, CIRCLE);
            NativeImage img = new NativeImage(S, S, false);
            for (int y = 0; y < S; y++) {
                for (int x = 0; x < S; x++) img.setColorArgb(x, y, c.argb(x, y));
            }
            NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> "BlackList kill effects", img);
            try { // smooth filtering if this version has it (not required)
                tex.getClass().getMethod("setFilter", boolean.class, boolean.class).invoke(tex, true, false);
            } catch (Throwable ignored) {
            }
            MinecraftClient.getInstance().getTextureManager().registerTexture(ID, tex);
            Gfx.depthSorted(ID);
            ok = true;
            return true;
        } catch (Throwable t) {
            Modules.lastError = "kill effects texture: " + t;
            return false;
        }
    }

    /** u0, v0, u1, v1 of a region. */
    static float[] uv(int[] r) {
        return new float[]{(r[0] + 0.5f) / S, (r[1] + 0.5f) / S, (r[0] + r[2] - 0.5f) / S, (r[1] + r[3] - 0.5f) / S};
    }

    // =========================================================== painting

    /** Float RGBA canvas with anti-aliased shape helpers. */
    static final class Canvas {
        final int n;
        final float[] r, g, b, a;

        Canvas(int n) {
            this.n = n;
            r = new float[n * n];
            g = new float[n * n];
            b = new float[n * n];
            a = new float[n * n];
            // transparent pixels are white, so smooth filtering never pulls dark fringes into the sprites
            java.util.Arrays.fill(r, 1f);
            java.util.Arrays.fill(g, 1f);
            java.util.Arrays.fill(b, 1f);
        }

        /** Source-over blend of an rgb colour with coverage al at pixel (x, y). */
        void over(int x, int y, int rgb, double al) {
            if (x < 0 || y < 0 || x >= n || y >= n || al <= 0) return;
            float al2 = (float) Math.min(1, al);
            int i = y * n + x;
            float sr = ((rgb >> 16) & 255) / 255f, sg = ((rgb >> 8) & 255) / 255f, sb = (rgb & 255) / 255f;
            float oa = al2 + a[i] * (1 - al2);
            if (oa <= 0) return;
            r[i] = (sr * al2 + r[i] * a[i] * (1 - al2)) / oa;
            g[i] = (sg * al2 + g[i] * a[i] * (1 - al2)) / oa;
            b[i] = (sb * al2 + b[i] * a[i] * (1 - al2)) / oa;
            a[i] = oa;
        }

        int argb(int x, int y) {
            int i = y * n + x;
            return (clamp8(a[i]) << 24) | (clamp8(r[i]) << 16) | (clamp8(g[i]) << 8) | clamp8(b[i]);
        }

        static int clamp8(float v) {
            return Math.max(0, Math.min(255, Math.round(v * 255)));
        }

        /** Fill where the signed distance (in pixels, negative inside) is below zero, anti-aliased. */
        void sdf(int x0, int y0, int w, int h, Sdf f, int rgb, double al) {
            for (int y = y0; y < y0 + h; y++) {
                for (int x = x0; x < x0 + w; x++) {
                    double d = f.d(x + 0.5, y + 0.5);
                    double cov = Math.max(0, Math.min(1, 0.5 - d));
                    if (cov > 0) over(x, y, rgb, cov * al);
                }
            }
        }

        /** A stroke from (ax, ay) to (bx, by) with round ends. */
        void line(double ax, double ay, double bx, double by, double width, int rgb, double al) {
            int x0 = (int) Math.floor(Math.min(ax, bx) - width - 2), x1 = (int) Math.ceil(Math.max(ax, bx) + width + 2);
            int y0 = (int) Math.floor(Math.min(ay, by) - width - 2), y1 = (int) Math.ceil(Math.max(ay, by) + width + 2);
            sdf(x0, y0, x1 - x0, y1 - y0, (x, y) -> segDist(x, y, ax, ay, bx, by) - width * 0.5, rgb, al);
        }

        /** Soft glow around a stroke. */
        void glowLine(double ax, double ay, double bx, double by, double radius, int rgb, double al) {
            int x0 = (int) Math.floor(Math.min(ax, bx) - radius), x1 = (int) Math.ceil(Math.max(ax, bx) + radius);
            int y0 = (int) Math.floor(Math.min(ay, by) - radius), y1 = (int) Math.ceil(Math.max(ay, by) + radius);
            for (int y = y0; y < y1; y++) {
                for (int x = x0; x < x1; x++) {
                    double d = segDist(x + 0.5, y + 0.5, ax, ay, bx, by) / radius;
                    if (d < 1) over(x, y, rgb, al * (1 - d) * (1 - d));
                }
            }
        }
    }

    interface Sdf {
        double d(double x, double y);
    }

    static double segDist(double px, double py, double ax, double ay, double bx, double by) {
        double dx = bx - ax, dy = by - ay;
        double l2 = dx * dx + dy * dy;
        double t = l2 > 0 ? Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / l2)) : 0;
        return Math.hypot(px - ax - dx * t, py - ay - dy * t);
    }

    static double roundRect(double x, double y, double cx, double cy, double hw, double hh, double rad) {
        double qx = Math.abs(x - cx) - (hw - rad), qy = Math.abs(y - cy) - (hh - rad);
        return Math.hypot(Math.max(qx, 0), Math.max(qy, 0)) + Math.min(Math.max(qx, qy), 0) - rad;
    }

    static double hash(int x, int y, int s) {
        long h = x * 374761393L + y * 668265263L + s * 2147483647L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        return ((h ^ (h >>> 16)) & 0xFFFFFF) / (double) 0xFFFFFF;
    }

    static double vnoise(double x, double y, int s) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
        double fx = x - xi, fy = y - yi;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        double a = hash(xi, yi, s), b = hash(xi + 1, yi, s), c = hash(xi, yi + 1, s), d = hash(xi + 1, yi + 1, s);
        return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
    }

    static double fbm(double x, double y, int s) {
        double v = 0, amp = 0.5;
        for (int i = 0; i < 5; i++) {
            v += vnoise(x, y, s + i * 17) * amp;
            x *= 2.03;
            y *= 2.03;
            amp *= 0.5;
        }
        return v;
    }

    // ---- suits, in a unit box: (u, v) in [-1, 1], v down. Negative = inside.
    static double suit(int suit, double u, double v) {
        switch (suit) {
            case 1: // heart
                return heartD(u, v);
            case 2: { // diamond
                return (Math.abs(u) * 1.25 + Math.abs(v)) * 0.75 - 0.72;
            }
            case 3: { // club: three circles and a stem
                double c1 = Math.hypot(u, v + 0.42) - 0.36;
                double c2 = Math.hypot(u - 0.4, v + 0.02) - 0.36;
                double c3 = Math.hypot(u + 0.4, v + 0.02) - 0.36;
                double stem = stemD(u, v);
                return Math.min(Math.min(c1, Math.min(c2, c3)), stem);
            }
            default: { // spade: an upside-down heart (point up) and a flared stem below it
                double k = 1.3;
                double h = heartD(u * k, (-v + 0.05) * k) / k;
                double stem = (v < 0.25 || v > 0.98) ? Math.max(0.25 - v, v - 0.98) : Math.abs(u) - (0.05 + (v - 0.25) * 0.42);
                return Math.min(h, stem);
            }
        }
    }

    private static double heartD(double u, double v) {
        // implicit heart, scaled to roughly fill the box; turned into an approximate distance
        double x = u * 1.25, y = -v * 1.25 + 0.15;
        double f = Math.pow(x * x + y * y - 1, 3) - x * x * y * y * y;
        return Math.cbrt(f) * 0.55;
    }

    private static double stemD(double u, double v) {
        // a flared stem below the centre
        if (v < 0.1 || v > 0.95) return 1;
        double half = 0.06 + (v - 0.1) * 0.32;
        return Math.abs(u) - half;
    }

    // ---- a 5 x 7 pixel font for the few letters we need
    private static final String[] FONT = {
        "A", "01110 10001 10001 11111 10001 10001 10001",
        "K", "10001 10010 10100 11000 10100 10010 10001",
        "Q", "01110 10001 10001 10001 10101 10010 01101",
        "J", "00111 00010 00010 00010 00010 10010 01100",
        "R", "11110 10001 10001 11110 10100 10010 10001",
        "I", "11111 00100 00100 00100 00100 00100 11111",
        "P", "11110 10001 10001 11110 10000 10000 10000",
    };

    /** Draws a letter with rounded pixels; (x, y) = top-left, px = pixel size. */
    static void letter(Canvas c, char ch, double x, double y, double px, int rgb, double al) {
        for (int i = 0; i < FONT.length; i += 2) {
            if (FONT[i].charAt(0) != ch) continue;
            String[] rows = FONT[i + 1].split(" ");
            for (int ry = 0; ry < 7; ry++) {
                for (int rx = 0; rx < 5; rx++) {
                    if (rows[ry].charAt(rx) != '1') continue;
                    double cx = x + (rx + 0.5) * px, cy = y + (ry + 0.5) * px;
                    c.sdf((int) (cx - px), (int) (cy - px), (int) (px * 2 + 2), (int) (px * 2 + 2),
                        (sx, sy) -> roundRect(sx, sy, cx, cy, px * 0.56, px * 0.56, px * 0.25), rgb, al);
                }
            }
        }
    }

    // ---- card faces
    private static final char[] RANK = {'A', 'K', 'Q', 'J', 'A', 'K'};
    private static final int[] SUIT = {0, 1, 2, 3, 2, 0};

    private static void face(Canvas c, int[] r, int i) {
        int x0 = r[0], y0 = r[1], w = r[2], h = r[3];
        double cx = x0 + w / 2.0, cy = y0 + h / 2.0;
        int suit = SUIT[i];
        boolean red = suit == 1 || suit == 2;
        int ink = red ? 0xD3263B : 0x1B1D24;
        // paper with a soft gradient and fine grain
        for (int y = y0; y < y0 + h; y++) {
            for (int x = x0; x < x0 + w; x++) {
                double d = roundRect(x + 0.5, y + 0.5, cx, cy, w / 2.0 - 1, h / 2.0 - 1, 12);
                double cov = Math.max(0, Math.min(1, 0.5 - d));
                if (cov <= 0) continue;
                double t = (y - y0) / (double) h;
                double grain = (hash(x, y, 9) - 0.5) * 0.025;
                int v = (int) (255 * (0.985 - 0.06 * t + grain));
                int col = (Math.min(255, v + 2) << 16) | (Math.min(255, v) << 8) | Math.max(0, v - 10);
                c.over(x, y, col, cov);
            }
        }
        // thin inner frame
        c.sdf(x0, y0, w, h, (x, y) -> Math.abs(roundRect(x, y, cx, cy, w / 2.0 - 8, h / 2.0 - 8, 7)) - 0.7, ink, 0.35);
        // corner indices
        letter(c, RANK[i], x0 + 10, y0 + 10, 3.6, ink, 1);
        drawSuit(c, suit, x0 + 19, y0 + 47, 10, ink, 1);
        letter(c, RANK[i], x0 + w - 10 - 18, y0 + h - 10 - 25.2, 3.6, ink, 1);
        drawSuit(c, suit, x0 + w - 19, y0 + h - 47, 10, ink, 1);
        boolean court = RANK[i] != 'A';
        if (court) {
            // court card: a gold frame with a big letter and the suit
            int gold = 0xC9972E;
            c.sdf(x0, y0, w, h, (x, y) -> Math.abs(roundRect(x, y, cx, cy, w / 2.0 - 26, h / 2.0 - 30, 6)) - 1.6, gold, 0.95);
            c.sdf(x0, y0, w, h, (x, y) -> roundRect(x, y, cx, cy, w / 2.0 - 29, h / 2.0 - 33, 4), red ? 0xFBE6E3 : 0xE6E9F2, 0.9);
            letter(c, RANK[i], cx - 22, cy - 46, 8.8, ink, 0.95);
            drawSuit(c, suit, cx, cy + 34, 18, ink, 0.95);
            // little diamonds on the frame corners
            for (int k = 0; k < 4; k++) {
                double fx = cx + ((k & 1) == 0 ? -1 : 1) * (w / 2.0 - 26), fy = cy + (k < 2 ? -1 : 1) * (h / 2.0 - 30);
                c.sdf((int) fx - 7, (int) fy - 7, 14, 14, (x, y) -> (Math.abs(x - fx) + Math.abs(y - fy)) - 5, gold, 1);
            }
        } else {
            // ace: one large suit with a soft shadow
            c.sdf(x0, y0, w, h, (x, y) -> suit(suit, (x - cx - 2) / 40, (y - cy - 3) / 40) * 40, 0x000000, 0.12);
            drawSuit(c, suit, cx, cy, 40, ink, 1);
            if (suit == 0) { // the ace of spades gets a decorative ring
                c.sdf(x0, y0, w, h, (x, y) -> Math.abs(Math.hypot(x - cx, y - cy) - 49) - 1.2, ink, 0.6);
                c.sdf(x0, y0, w, h, (x, y) -> Math.abs(Math.hypot(x - cx, y - cy) - 53) - 0.6, ink, 0.4);
            }
        }
    }

    private static void drawSuit(Canvas c, int suit, double cx, double cy, double rad, int rgb, double al) {
        int pad = (int) (rad * 1.3) + 2;
        c.sdf((int) (cx - pad), (int) (cy - pad), pad * 2, pad * 2, (x, y) -> suit(suit, (x - cx) / rad, (y - cy) / rad) * rad, rgb, al);
    }

    /** Card back: greyscale (tinted with the effect colour) - dark field, light lattice, border and emblem. */
    private static void back(Canvas c, int[] r) {
        int x0 = r[0], y0 = r[1], w = r[2], h = r[3];
        double cx = x0 + w / 2.0, cy = y0 + h / 2.0;
        for (int y = y0; y < y0 + h; y++) {
            for (int x = x0; x < x0 + w; x++) {
                double px = x + 0.5, py = y + 0.5;
                double d = roundRect(px, py, cx, cy, w / 2.0 - 1, h / 2.0 - 1, 12);
                double cov = Math.max(0, Math.min(1, 0.5 - d));
                if (cov <= 0) continue;
                double v;
                if (d > -7) {
                    v = 0.97; // white border
                } else {
                    double lx = (px - cx) / 11.0, ly = (py - cy) / 11.0;
                    double a1 = Math.abs(((lx + ly) % 2 + 2) % 2 - 1), a2 = Math.abs(((lx - ly) % 2 + 2) % 2 - 1);
                    double lattice = Math.max(1 - Math.min(1, Math.abs(a1 - 0.5) * 9), 1 - Math.min(1, Math.abs(a2 - 0.5) * 9));
                    v = 0.22 + 0.42 * lattice + (hash(x, y, 4) - 0.5) * 0.02;
                    double inner = roundRect(px, py, cx, cy, w / 2.0 - 13, h / 2.0 - 13, 7);
                    if (Math.abs(inner) < 1.2) v = 0.9;
                }
                int g = (int) Math.round(255 * Math.max(0, Math.min(1, v)));
                c.over(x, y, (g << 16) | (g << 8) | g, cov);
            }
        }
        // central emblem: a ring with a diamond
        c.sdf(x0, y0, w, h, (x, y) -> Math.hypot(x - cx, y - cy) - 30, 0x2A2A2A, 1);
        c.sdf(x0, y0, w, h, (x, y) -> Math.abs(Math.hypot(x - cx, y - cy) - 27) - 1.5, 0xF0F0F0, 1);
        drawSuit(c, 0, cx, cy, 15, 0xF0F0F0, 1);
    }

    // ---- sprites (white, alpha = shape)
    private static void heart(Canvas c, int[] r) {
        double cx = r[0] + 64, cy = r[1] + 66;
        c.sdf(r[0], r[1], 128, 128, (x, y) -> suit(1, (x - cx) / 50, (y - cy) / 50) * 50, 0xFFFFFF, 1);
    }

    private static void snowflake(Canvas c, int[] r) {
        double cx = r[0] + 64, cy = r[1] + 64;
        for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3, ca = Math.cos(a), sa = Math.sin(a);
            c.glowLine(cx, cy, cx + ca * 52, cy + sa * 52, 9, 0xFFFFFF, 0.35);
            c.line(cx, cy, cx + ca * 52, cy + sa * 52, 4.2, 0xFFFFFF, 1);
            for (int j = 1; j <= 2; j++) {
                double bx = cx + ca * 18 * j + ca * 4, by = cy + sa * 18 * j + sa * 4;
                for (int s = -1; s <= 1; s += 2) {
                    double b = a + s * 0.75;
                    c.line(bx, by, bx + Math.cos(b) * (16 - j * 3), by + Math.sin(b) * (16 - j * 3), 3.2, 0xFFFFFF, 1);
                }
            }
        }
        c.sdf(r[0], r[1], 128, 128, (x, y) -> Math.hypot(x - cx, y - cy) - 6, 0xFFFFFF, 1);
    }

    private static void smoke(Canvas c, int[] r) {
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                double u = (x - 63.5) / 64, v = (y - 63.5) / 64;
                double d = Math.hypot(u, v);
                double n = fbm(x / 22.0, y / 22.0, 5);
                double a = Math.max(0, 1 - d * (1.05 + (0.5 - n) * 0.9));
                a = a * a * (0.55 + 0.6 * n);
                c.over(r[0] + x, r[1] + y, 0xFFFFFF, Math.min(1, a * 1.3));
            }
        }
    }

    /** Flame tongue: white-hot base, the alpha also fades toward the tip (colour comes from the vertices). */
    private static void flame(Canvas c, int[] r) {
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                double u = (x - 63.5) / 64, v = (y - 63.5) / 64; // v: -1 top, 1 bottom
                double t = (v + 1) / 2; // 0 at the tip, 1 at the base
                double width = Math.pow(Math.max(0, t), 0.75) * 0.58 * (1 - Math.max(0, t - 0.82) * 4);
                double wob = (fbm(x / 16.0, y / 10.0, 11) - 0.5) * 0.25;
                double d = Math.abs(u + wob * (1 - t)) / Math.max(1e-3, width);
                double a = Math.max(0, 1 - d);
                a = Math.pow(a, 0.8) * Math.min(1, t * 2.2);
                c.over(r[0] + x, r[1] + y, 0xFFFFFF, a);
            }
        }
    }

    private static void spark(Canvas c, int[] r) {
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                double u = Math.abs(x - 63.5) / 64, v = Math.abs(y - 63.5) / 64;
                double star = Math.max(0, 1 - (Math.pow(u, 0.5) + Math.pow(v, 0.5)) * 1.0);
                double core = Math.max(0, 1 - Math.hypot(u, v) * 3.2);
                double glow = Math.max(0, 1 - Math.hypot(u, v)) * 0.25;
                c.over(r[0] + x, r[1] + y, 0xFFFFFF, Math.min(1, star * 1.6 + core + glow * glow));
            }
        }
    }

    private static void dot(Canvas c, int[] r) {
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                double d = Math.hypot(x - 63.5, y - 63.5) / 64;
                double a = Math.max(0, 1 - d);
                c.over(r[0] + x, r[1] + y, 0xFFFFFF, a * a * (3 - 2 * a));
            }
        }
    }

    private static void ring(Canvas c, int[] r) {
        for (int y = 0; y < 128; y++) {
            for (int x = 0; x < 128; x++) {
                double d = Math.hypot(x - 63.5, y - 63.5) / 64;
                double a = Math.max(0, 1 - Math.abs(d - 0.82) / 0.1);
                double glow = Math.max(0, 1 - Math.abs(d - 0.82) / 0.3) * 0.35;
                c.over(r[0] + x, r[1] + y, 0xFFFFFF, Math.min(1, a * a + glow * glow));
            }
        }
    }

    /** Ground crack decal: branching dark lines (drawn white, tinted dark). */
    private static void crack(Canvas c, int[] r) {
        double cx = r[0] + 64, cy = r[1] + 64;
        java.util.Random rnd = new java.util.Random(7);
        for (int k = 0; k < 7; k++) {
            double a = k * Math.PI * 2 / 7 + rnd.nextDouble() * 0.5, x = cx, y = cy;
            double w = 4.5;
            for (int s = 0; s < 7; s++) {
                a += (rnd.nextDouble() - 0.5) * 0.9;
                double nx = x + Math.cos(a) * 8.5, ny = y + Math.sin(a) * 8.5;
                c.line(x, y, nx, ny, w, 0xFFFFFF, 1);
                if (s == 3) {
                    double b = a + (rnd.nextBoolean() ? 0.9 : -0.9), bx = nx, by = ny;
                    for (int q = 0; q < 3; q++) {
                        double ex = bx + Math.cos(b) * 7, ey = by + Math.sin(b) * 7;
                        c.line(bx, by, ex, ey, w * 0.5, 0xFFFFFF, 1);
                        bx = ex;
                        by = ey;
                        b += (rnd.nextDouble() - 0.5) * 0.8;
                    }
                }
                x = nx;
                y = ny;
                w *= 0.82;
            }
        }
        c.sdf(r[0], r[1], 128, 128, (x, y) -> Math.hypot(x - cx, y - cy) - 7, 0xFFFFFF, 1);
    }

    /** A rune: strokes between points of a 3 x 4 lattice, with a soft glow. */
    private static void rune(Canvas c, int[] r, int i, double al) {
        double x0 = r[0] + 28, y0 = r[1] + 18, sx = 36, sy = 30;
        java.util.Random rnd = new java.util.Random(1000 + i * 31L);
        double[][] pts = new double[12][];
        for (int k = 0; k < 12; k++) pts[k] = new double[]{x0 + (k % 3) * sx, y0 + (k / 3) * sy};
        int strokes = 4 + rnd.nextInt(3);
        int cur = 1 + rnd.nextInt(1) * 3; // start near the top
        java.util.List<double[]> segs = new java.util.ArrayList<>();
        segs.add(new double[]{pts[1][0], pts[1][1], pts[10][0], pts[10][1]}); // a spine
        for (int s = 0; s < strokes; s++) {
            int next;
            do {
                next = rnd.nextInt(12);
            } while (next == cur || Math.abs(next % 3 - cur % 3) > 1 && Math.abs(next / 3 - cur / 3) > 1);
            segs.add(new double[]{pts[cur][0], pts[cur][1], pts[next][0], pts[next][1]});
            cur = rnd.nextBoolean() ? next : rnd.nextInt(12);
        }
        for (double[] sg : segs) c.glowLine(sg[0], sg[1], sg[2], sg[3], 16, 0xFFFFFF, 0.3 * al);
        for (double[] sg : segs) c.line(sg[0], sg[1], sg[2], sg[3], 6.5, 0xFFFFFF, al);
        if (rnd.nextBoolean()) {
            double[] p = pts[rnd.nextInt(12)];
            c.sdf((int) p[0] - 12, (int) p[1] - 12, 24, 24, (x, y) -> Math.abs(Math.hypot(x - p[0], y - p[1]) - 7) - 2.2, 0xFFFFFF, al);
        }
    }

    /** Gravestone front: arched stone, bevel, moss, a cross and "RIP". Alpha = outline. */
    private static void grave(Canvas c, int[] r) {
        int x0 = r[0], y0 = r[1], w = r[2], h = r[3];
        double cx = x0 + w / 2.0, archR = w / 2.0 - 2, archCy = y0 + archR + 2, bottom = y0 + h - 2;
        Sdf shape = (x, y) -> {
            double box = Math.max(Math.abs(x - cx) - archR, Math.max(archCy - y, y - bottom));
            double arch = Math.hypot(x - cx, y - archCy) - archR;
            return y < archCy ? arch : box;
        };
        for (int y = y0; y < y0 + h; y++) {
            for (int x = x0; x < x0 + w; x++) {
                double px = x + 0.5, py = y + 0.5;
                double d = shape.d(px, py);
                double cov = Math.max(0, Math.min(1, 0.5 - d));
                if (cov <= 0) continue;
                double n = fbm(px / 18.0, py / 18.0, 21), fine = fbm(px / 4.0, py / 4.0, 33);
                double v = 0.46 + (n - 0.5) * 0.25 + (fine - 0.5) * 0.12;
                double bevel = Math.max(0, 1 + d / 9.0); // near the edge
                v += bevel * 0.12;
                if (d > -3) v -= 0.12;
                double moss = Math.max(0, fbm(px / 26.0, py / 26.0, 44) - 0.52) * 3 * Math.max(0, (py - y0) / h - 0.55) * 2.2;
                int gr = (int) (255 * Math.min(1, v * (1 - moss * 0.35)));
                int gg = (int) (255 * Math.min(1, v * (1 + moss * 0.12)));
                int gb = (int) (255 * Math.min(1, v * 1.04 * (1 - moss * 0.45)));
                c.over(x, y, (gr << 16) | (gg << 8) | gb, cov);
            }
        }
        // engraved cross and RIP: dark groove with a light lower lip
        double crossY = y0 + 58;
        c.line(cx, crossY - 30, cx, crossY + 30, 9, 0xE6E6E6, 0.5);
        c.line(cx - 20, crossY - 10, cx + 20, crossY - 10, 9, 0xE6E6E6, 0.5);
        c.line(cx, crossY - 32, cx, crossY + 28, 8, 0x2E2E30, 0.95);
        c.line(cx - 21, crossY - 12, cx + 21, crossY - 12, 8, 0x2E2E30, 0.95);
        double px = 7.2, tw = 3 * 5 * px + 2 * px * 1.6, tx = cx - tw / 2, ty = y0 + 118;
        String word = "RIP";
        for (int k = 0; k < 3; k++) {
            double lx = tx + k * (5 * px + px * 1.6);
            letter(c, word.charAt(k), lx, ty + 1.6, px, 0xDADADA, 0.55);
            letter(c, word.charAt(k), lx, ty, px, 0x262628, 0.95);
        }
        // a line under the text
        c.line(cx - 52, ty + 7 * px + 18, cx + 52, ty + 7 * px + 18, 2.5, 0x303032, 0.7);
    }

    /** Full magic circle: double rings, a band of runes, spokes, petal circles and ticks (white, alpha = ink). */
    private static void circle(Canvas c, int[] r) {
        int n = r[2];
        double cx = r[0] + n / 2.0, cy = r[1] + n / 2.0, R = n / 2.0 - 6;
        java.util.function.BiConsumer<Double, Double> ring = (rad, wid) ->
            c.sdf(r[0], r[1], n, n, (x, y) -> Math.abs(Math.hypot(x - cx, y - cy) - rad) - wid, 0xFFFFFF, 1);
        // soft inner glow
        for (int y = r[1]; y < r[1] + n; y++) {
            for (int x = r[0]; x < r[0] + n; x++) {
                double d = Math.hypot(x + 0.5 - cx, y + 0.5 - cy) / R;
                if (d < 1) c.over(x, y, 0xFFFFFF, 0.1 * (1 - d) * (1 - d));
            }
        }
        ring.accept(R, 3.2);
        ring.accept(R - 12, 1.6);
        ring.accept(R * 0.72, 2.6);
        ring.accept(R * 0.72 - 10, 1.2);
        ring.accept(R * 0.3, 2.4);
        ring.accept(R * 0.22, 1.2);
        // ticks between the outer rings
        for (int k = 0; k < 72; k++) {
            double a = k * Math.PI * 2 / 72, len = k % 6 == 0 ? 9 : 4;
            c.line(cx + Math.cos(a) * (R - 12), cy + Math.sin(a) * (R - 12), cx + Math.cos(a) * (R - 12 - len), cy + Math.sin(a) * (R - 12 - len), 1.6, 0xFFFFFF, 0.9);
        }
        // band of small runes between R-12 and 0.72R
        double band = (R - 12 + R * 0.72) / 2;
        for (int k = 0; k < 16; k++) {
            double a = k * Math.PI * 2 / 16;
            miniRune(c, cx + Math.cos(a) * band, cy + Math.sin(a) * band, a + Math.PI / 2, 15, k);
        }
        // spokes between the inner rings, and a ring of six overlapping petal circles
        double rr = R * 0.72 - 10;
        for (int k = 0; k < 24; k++) {
            double a = k * Math.PI * 2 / 24, r0 = R * 0.3 + 6, r1 = k % 2 == 0 ? rr - 4 : R * 0.5;
            c.line(cx + Math.cos(a) * r0, cy + Math.sin(a) * r0, cx + Math.cos(a) * r1, cy + Math.sin(a) * r1, k % 2 == 0 ? 2.0 : 1.2, 0xFFFFFF, 0.85);
        }
        for (int k = 0; k < 6; k++) {
            double a = -Math.PI / 2 + k * Math.PI / 3, pr = R * 0.25;
            double px = cx + Math.cos(a) * pr * 1.55, py = cy + Math.sin(a) * pr * 1.55;
            c.sdf((int) (px - pr - 4), (int) (py - pr - 4), (int) (pr * 2 + 8), (int) (pr * 2 + 8), (x, y) -> Math.abs(Math.hypot(x - px, y - py) - pr) - 1.4, 0xFFFFFF, 0.9);
        }
        // six small circles on the inner ring
        for (int k = 0; k < 6; k++) {
            double a = -Math.PI / 2 + k * Math.PI / 3;
            double px = cx + Math.cos(a) * rr, py = cy + Math.sin(a) * rr;
            c.sdf((int) px - 16, (int) py - 16, 32, 32, (x, y) -> Math.abs(Math.hypot(x - px, y - py) - 10) - 1.8, 0xFFFFFF, 1);
        }
        // centre: an eye-like diamond
        c.sdf(r[0], r[1], n, n, (x, y) -> (Math.abs(x - cx) * 0.8 + Math.abs(y - cy) * 1.3) - R * 0.12, 0xFFFFFF, 0.9);
    }

    private static void miniRune(Canvas c, double x, double y, double ang, double size, int seed) {
        java.util.Random rnd = new java.util.Random(seed * 13L + 5);
        double ca = Math.cos(ang), sa = Math.sin(ang);
        double[][] p = new double[6][];
        for (int k = 0; k < 6; k++) {
            double lx = ((k % 2) - 0.5) * size * 0.8, ly = ((k / 2) - 1) * size * 0.6;
            p[k] = new double[]{x + lx * ca - ly * sa, y + lx * sa + ly * ca};
        }
        c.line(p[0][0], p[0][1], p[4][0], p[4][1], 2.2, 0xFFFFFF, 1);
        for (int s = 0; s < 3; s++) {
            int a = rnd.nextInt(6), b = rnd.nextInt(6);
            if (a != b) c.line(p[a][0], p[a][1], p[b][0], p[b][1], 2.0, 0xFFFFFF, 1);
        }
    }
}
