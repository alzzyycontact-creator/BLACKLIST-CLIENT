/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;

public final class BlacklistTargetParticles {
    public static final int MAX_PARTICLES = 118;
    private final List<Dot> L = new ArrayList<Dot>();

    public List<Dot> dots() {
        return Collections.unmodifiableList(this.L);
    }

    public void clear() {
        this.L.clear();
    }

    public void burst(double d, RandomGenerator randomGenerator) {
        double d2 = Math.clamp(d / 6.0, 0.0, 1.0);
        if (d <= 0.05) {
            return;
        }
        while (this.L.size() > 80) {
            this.L.removeFirst();
        }
        int n = 24 + (int)Math.round(d2 * 14.0);
        for (int i = 0; i < n; ++i) {
            double d3 = randomGenerator.nextDouble(Math.PI * 2);
            double d4 = 2.0 * (randomGenerator.nextDouble(62.0, 118.0) + d2 * 48.0);
            double d5 = randomGenerator.nextDouble(0.0, 8.0);
            this.L.add(new Dot(Math.cos(d3) * d5, Math.sin(d3) * d5, Math.cos(d3) * d4, Math.sin(d3) * d4, randomGenerator.nextDouble(8.4, 14.8), randomGenerator.nextDouble(0.62, 0.92), randomGenerator.nextBoolean()));
        }
    }

    public void update(double d) {
        double d2;
        for (double d3 = Math.clamp(d, 0.0, 0.25); d3 > 0.0; d3 -= d2) {
            d2 = Math.min(0.008333333333333333, d3);
            for (Dot dot2 : this.L) {
                dot2.age += d2;
                dot2.x += dot2.vx * d2;
                dot2.y += dot2.vy * d2;
                dot2.vx *= Math.max(0.0, 1.0 - 3.2 * d2);
                dot2.vy = dot2.vy * Math.max(0.0, 1.0 - 3.2 * d2) + 16.0 * d2;
            }
        }
        this.L.removeIf(dot -> dot.age >= dot.lifetime);
    }

    public static final class Dot {
        public double x;
        public double y;
        public double vx;
        public double vy;
        public double age;
        public final double size;
        public final double lifetime;
        public final boolean accent;

        private Dot(double d, double d2, double d3, double d4, double d5, double d6, boolean bl) {
            this.x = d;
            this.y = d2;
            this.vx = d3;
            this.vy = d4;
            this.size = d5;
            this.lifetime = d6;
            this.accent = bl;
        }
    }
}

