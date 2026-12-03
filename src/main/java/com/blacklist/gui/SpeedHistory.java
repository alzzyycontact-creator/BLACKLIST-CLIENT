/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

public final class SpeedHistory {
    public static final int CAPACITY = 120;
    private final double[] n = new double[120];
    private int P;
    private int E;
    private double J;
    private double L;
    private double t;
    private Object w;
    private Object s;
    private boolean d;

    public void clear() {
        this.E = 0;
        this.P = 0;
        this.J = 0.0;
        this.d = false;
        this.s = null;
        this.w = null;
    }

    public void pause() {
        this.d = false;
    }

    public void sample(Object object, Object object2, double d, double d2, double d3) {
        if (object == null || object2 == null || !Double.isFinite(d) || !Double.isFinite(d2) || !Double.isFinite(d3) || d3 <= 0.0) {
            this.clear();
            return;
        }
        if (this.w != object || this.s != object2) {
            this.clear();
            this.w = object;
            this.s = object2;
        }
        if (!this.d) {
            this.L = d;
            this.t = d2;
            this.d = true;
            return;
        }
        double d4 = Math.hypot(d - this.L, d2 - this.t);
        this.L = d;
        this.t = d2;
        if (d4 > 16.0) {
            this.E = 0;
            this.P = 0;
            this.J = 0.0;
            return;
        }
        double d5 = d4 * d3;
        if (!Double.isFinite(d5)) {
            this.clear();
            return;
        }
        if (this.E == 120) {
            this.J -= this.n[this.P];
            this.n[this.P] = d5;
            this.P = (this.P + 1) % 120;
        } else {
            this.n[(this.P + this.E++) % 120] = d5;
        }
        this.J += d5;
    }

    public int size() {
        return this.E;
    }

    public double get(int n) {
        if (n < 0 || n >= this.E) {
            throw new IndexOutOfBoundsException(n);
        }
        return this.n[(this.P + n) % 120];
    }

    public double current() {
        return this.E == 0 ? 0.0 : this.get(this.E - 1);
    }

    public double average() {
        return this.E == 0 ? 0.0 : Math.max(0.0, this.J / (double)this.E);
    }
}

