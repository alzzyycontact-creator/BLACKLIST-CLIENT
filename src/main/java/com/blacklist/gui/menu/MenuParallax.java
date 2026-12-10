/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

public final class MenuParallax {
    private double t;
    private double M;
    private long Z;

    public void update(double d, double d2, long l, boolean bl) {
        if (!bl) {
            this.M = 0.0;
            this.t = 0.0;
            this.Z = l;
            return;
        }
        double d3 = this.Z == 0L || l <= this.Z || l - this.Z > 500000000L ? 0.0 : (double)(l - this.Z) / 1.0E9;
        this.Z = l;
        double d4 = 1.0 - Math.exp(-Math.min(0.1, d3) / 0.16);
        this.t += (MenuParallax.B(d) - this.t) * d4;
        this.M += (MenuParallax.B(d2) - this.M) * d4;
    }

    private static double B(double d) {
        return Double.isFinite(d) ? Math.clamp(d, -1.0, 1.0) : 0.0;
    }

    public double x() {
        return this.t;
    }

    public double y() {
        return this.M;
    }
}

