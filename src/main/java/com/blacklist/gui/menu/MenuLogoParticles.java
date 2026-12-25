package com.blacklist.gui.menu;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.gui.DrawContext;

/**
 * Living pixel logo for the home screen: hundreds of particles hold the
 * BlackList "BL" mark formation, drift back home after the cursor scatters
 * them, and leave a short comet trail behind the pointer. Pure decoration —
 * never interactive, never blocks the buttons underneath.
 */
public final class MenuLogoParticles {
    private static final String[] B = {
            "#########",
            "#.......#",
            "#.......#",
            "#.......#",
            "#########",
            "#.......#",
            "#.......#",
            "#########",
            "#.......#",
            "#.......#",
            "#.......#",
            "#.......#",
            "#.......#",
            "#.......#",
            "#########",
    };
    private static final String[] L = {
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#......",
            "#######",
    };
    private static final int COLS = 19;
    private static final int ROWS = 15;

    private final ArrayList<Float> offX = new ArrayList<Float>();
    private final ArrayList<Float> offY = new ArrayList<Float>();
    private float[] px, py, vx, vy, phase;
    private final ArrayList<float[]> trail = new ArrayList<float[]>();
    private final Random rng = new Random(90210L);
    private long lastNanos = -1L;
    private float lastMx = Float.NaN, lastMy = Float.NaN;

    public MenuLogoParticles() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < 9; col++) {
                if (B[row].charAt(col) == '#') {
                    this.offX.add((float)(col - COLS / 2.0));
                    this.offY.add((float)(row - ROWS / 2.0));
                }
            }
            for (int col = 0; col < 7; col++) {
                if (L[row].charAt(col) == '#') {
                    this.offX.add((float)(12 + col - COLS / 2.0));
                    this.offY.add((float)(row - ROWS / 2.0));
                }
            }
        }
        int n = this.offX.size();
        this.px = new float[n];
        this.py = new float[n];
        this.vx = new float[n];
        this.vy = new float[n];
        this.phase = new float[n];
        for (int i = 0; i < n; i++) {
            this.phase[i] = this.rng.nextFloat() * (float)(Math.PI * 2.0);
        }
    }

    public void draw(DrawContext ctx, int cx, int cy, float cell, int mouseX, int mouseY, double alpha) {
        long now = System.nanoTime();
        float dt = this.lastNanos < 0 ? 1.0f : Math.min(2.5f, (float)(now - this.lastNanos) / 16_666_666.0f);
        this.lastNanos = now;
        double seconds = now / 1_000_000_000.0;
        if (this.px != null && this.px[0] == 0.0f && this.py[0] == 0.0f) {
            for (int i = 0; i < this.px.length; i++) {
                this.px[i] = cx + this.offX.get(i) * cell + (this.rng.nextFloat() - 0.5f) * 240.0f;
                this.py[i] = cy + this.offY.get(i) * cell + (this.rng.nextFloat() - 0.5f) * 160.0f;
            }
        }
        // Cursor comet trail.
        if (!Float.isNaN(this.lastMx)) {
            float moved = Math.abs(mouseX - this.lastMx) + Math.abs(mouseY - this.lastMy);
            if (moved > 5.0f) {
                for (int k = 0; k < 2; k++) {
                    this.trail.add(new float[]{mouseX + (this.rng.nextFloat() - 0.5f) * 5.0f,
                            mouseY + (this.rng.nextFloat() - 0.5f) * 5.0f, 1.0f,
                            (this.rng.nextFloat() - 0.5f) * 0.5f, (this.rng.nextFloat() - 0.5f) * 0.5f - 0.2f});
                }
                if (this.trail.size() > 90) {
                    this.trail.subList(0, this.trail.size() - 90).clear();
                }
            }
        }
        this.lastMx = mouseX;
        this.lastMy = mouseY;

        for (int i = this.trail.size() - 1; i >= 0; i--) {
            float[] t = this.trail.get(i);
            t[0] += t[3] * dt;
            t[1] += t[4] * dt;
            t[2] -= 0.022f * dt;
            if (t[2] <= 0.0f) {
                this.trail.remove(i);
                continue;
            }
            int a = (int)(170.0 * t[2] * alpha);
            ctx.fill((int)t[0], (int)t[1], (int)t[0] + 2, (int)t[1] + 2, (a << 24) | 0xB79CFF);
        }

        float repel = Math.max(44.0f, cell * 9.0f);
        for (int i = 0; i < this.px.length; i++) {
            float hx = cx + this.offX.get(i) * cell;
            float hy = cy + this.offY.get(i) * cell;
            float x = this.px[i], y = this.py[i];
            this.vx[i] += (hx - x) * 0.045f * dt;
            this.vy[i] += (hy - y) * 0.045f * dt;
            float dx = x - mouseX, dy = y - mouseY;
            float dist2 = dx * dx + dy * dy;
            if (dist2 < repel * repel && dist2 > 0.01f) {
                float dist = (float)Math.sqrt(dist2);
                float force = (repel - dist) / repel * 2.6f * dt;
                this.vx[i] += dx / dist * force;
                this.vy[i] += dy / dist * force;
            }
            this.vx[i] *= 0.90f;
            this.vy[i] *= 0.90f;
            x += this.vx[i] * dt + (float)Math.sin(seconds * 2.0 + this.phase[i]) * 0.35f;
            y += this.vy[i] * dt + (float)Math.cos(seconds * 1.7 + this.phase[i]) * 0.35f;
            this.px[i] = x;
            this.py[i] = y;
            double pulse = 0.62 + 0.38 * Math.sin(seconds * 2.2 + this.phase[i] * 1.7);
            int a = (int)(255.0 * pulse * alpha);
            int col = (i % 3 == 0 ? 0xB79CFF : 0xF2EEFF);
            ctx.fill((int)x, (int)y, (int)x + 2, (int)y + 2, (a << 24) | col);
        }
    }
}
