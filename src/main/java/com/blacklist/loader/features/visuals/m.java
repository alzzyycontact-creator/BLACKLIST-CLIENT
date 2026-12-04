/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ZoomMotion
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.ZoomMotion;

public final class m
implements ZoomMotion {
    public static final double J = 16.0;
    private boolean f;
    private boolean n;
    private boolean Y;
    private boolean X;
    private double F = Double.NaN;
    private double W = 4.0;
    private double V = 1.0;
    private long z;

    public void reset(boolean bl) {
        this.f = bl;
        this.n = bl;
        this.X = false;
        this.Y = false;
        this.F = Double.NaN;
        this.V = 1.0;
        this.z = 0L;
    }

    public void input(boolean bl, boolean bl2, boolean bl3, double d2, boolean bl4) {
        boolean bl5;
        boolean bl6;
        if (!bl) {
            this.reset(true);
            return;
        }
        double d3 = m.e(d2);
        if (this.F != d3) {
            this.F = d3;
            this.W = d3;
        }
        if (!bl2) {
            this.f = false;
        }
        if (this.f) {
            this.n = bl2;
            this.X = false;
            return;
        }
        boolean bl7 = bl6 = bl2 && !this.n;
        if (!bl3 && bl6) {
            this.Y = !this.Y;
        }
        boolean bl8 = bl5 = bl3 ? bl2 : this.Y;
        if (!bl5 && this.X && !bl4) {
            this.W = this.F;
        }
        this.X = bl5;
        this.n = bl2;
    }

    public boolean scroll(double d2) {
        if (!this.X || !Double.isFinite(d2) || d2 == 0.0) {
            return false;
        }
        this.W = m.e(this.W * Math.pow(1.2, Math.clamp(d2, -8.0, 8.0)));
        return true;
    }

    public double sample(long l5, double d2, boolean bl) {
        double d3;
        double d4 = d3 = this.X ? 1.0 / this.W : 1.0;
        if (!bl || d2 <= 0.0 || !Double.isFinite(d2)) {
            this.V = d3;
        } else if (this.z != 0L && l5 > this.z) {
            double d5 = Math.min((double)(l5 - this.z) * 1.0E-9, 0.05);
            this.V += (d3 - this.V) * -Math.expm1(-4.605170185988092 * d5 / d2);
            if (Math.abs(d3 - this.V) < 1.0E-4) {
                this.V = d3;
            }
        }
        this.z = l5;
        return this.V;
    }

    public boolean active() {
        return this.X;
    }

    public double factor() {
        return this.V;
    }

    public double magnification() {
        return this.W;
    }

    public float fieldOfView(float f2) {
        return m.M(f2, this.V);
    }

    public static double e(double d2) {
        return Double.isFinite(d2) ? Math.clamp(d2, 1.0, 16.0) : 4.0;
    }

    public static float M(float f2, double d2) {
        double d3;
        if (!Float.isFinite(f2) || f2 <= 0.0f) {
            return f2;
        }
        double d4 = Math.clamp(f2, 1.0f, 179.0f);
        double d5 = d3 = Double.isFinite(d2) ? Math.clamp(d2, 0.0625, 1.0) : 1.0;
        if (d3 == 1.0) {
            return f2;
        }
        return (float)Math.max(1.0, Math.toDegrees(2.0 * Math.atan(Math.tan(Math.toRadians(d4) * 0.5) * d3)));
    }
}

