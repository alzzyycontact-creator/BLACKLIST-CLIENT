/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

public final class EffectPhase {
    private double R = Double.NaN;
    private double q;
    private double g;

    public double advance(double d, double d2) {
        if (Double.isFinite(this.R)) {
            this.g += Math.max(0.0, d - this.R) * this.q * Math.PI * 2.0;
        }
        this.R = d;
        this.q = d2;
        return this.g;
    }

    public void reset() {
        this.R = Double.NaN;
        this.g = 0.0;
        this.q = 0.0;
    }
}

