/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import java.util.Random;

public final class CinematicParticles {
    public static final int CAPACITY = 160;
    private final Seed[] s = new Seed[160];
    private long A;
    private double G;

    public CinematicParticles() {
        Random random = new Random(14044L);
        for (int i = 0; i < this.s.length; ++i) {
            this.s[i] = new Seed(random.nextDouble(), random.nextDouble(), 0.25 + random.nextDouble() * 0.75, random.nextDouble() * Math.PI * 2.0);
        }
    }

    public void update(long l, boolean bl) {
        if (bl && this.A != 0L && l > this.A && l - this.A <= 500000000L) {
            this.G += Math.min(0.1, (double)(l - this.A) / 1.0E9);
        }
        this.A = l;
    }

    public double seconds() {
        return this.G;
    }

    public Seed seed(int n) {
        return this.s[n];
    }

    public static double wrap(double d) {
        return d - Math.floor(d);
    }

    public record Seed(double x, double y, double depth, double phase) {
    }
}

