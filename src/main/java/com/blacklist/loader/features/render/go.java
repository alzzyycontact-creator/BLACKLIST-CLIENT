/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

public final class go {
    static final double T = 0.5;
    static final double S = 0.5;
    private Object K;
    private float N;
    private boolean O;
    private boolean W;
    private boolean I;
    private boolean x;
    private int P;
    private double a;
    private double A;
    private double B;

    public void clear() {
        this.K = null;
        this.x = false;
        this.I = false;
        this.W = false;
        this.O = false;
    }

    public float Q(Object object, float f2, boolean bl) {
        float f3;
        float f4 = f3 = Float.isFinite(f2) ? Math.clamp(f2, 0.0f, 1.0f) : 0.0f;
        if (bl) {
            return f3;
        }
        if (object != this.K) {
            this.K = object;
            this.N = 1.0f;
            this.O = true;
        }
        if (!this.O) {
            return 0.0f;
        }
        this.N = Math.min(this.N, f3);
        if (this.N <= 0.01f) {
            this.O = false;
        }
        return this.O ? this.N : 0.0f;
    }

    public void p(boolean bl, int n2, double d2) {
        boolean bl2 = this.W && bl && (!this.I || n2 < this.P);
        this.W = true;
        this.I = bl;
        this.P = n2;
        if (!bl2) {
            return;
        }
        if (this.x) {
            if (this.v(d2) < 0.5) {
                return;
            }
            this.a = this.O(d2);
            this.A += 360.0;
        } else {
            this.a = 0.0;
            this.A = 360.0;
        }
        this.B = d2;
        this.x = true;
    }

    public float R(double d2) {
        if (!this.x) {
            return 0.0f;
        }
        if (this.v(d2) >= 1.0) {
            this.x = false;
            return 0.0f;
        }
        return (float)(this.O(d2) % 360.0);
    }

    private double v(double d2) {
        return Math.clamp((d2 - this.B) / 0.5, 0.0, 1.0);
    }

    private double O(double d2) {
        double d3 = 1.0 - this.v(d2);
        return this.a + (this.A - this.a) * (1.0 - d3 * d3 * d3);
    }
}

