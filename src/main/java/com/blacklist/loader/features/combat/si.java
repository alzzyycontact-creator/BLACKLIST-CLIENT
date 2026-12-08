/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

public final class si {
    private long w;

    public boolean r(long l5) {
        return l5 >= this.w;
    }

    public void clear() {
        this.w = 0L;
    }

    public void S(long l5, double d2, double d3, double d4) {
        this.w = l5 + si.m(d2, d3, d4);
    }

    public static long m(double d2, double d3, double d4) {
        double d5 = Math.clamp(d3, 1.0, 20.0);
        double d6 = Math.clamp(d2, 1.0, d5);
        double d7 = d6 + (d5 - d6) * Math.clamp(d4, 0.0, 1.0);
        return (long)Math.ceil(1.0E9 / d7);
    }
}

