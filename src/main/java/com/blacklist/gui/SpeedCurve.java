/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

public final class SpeedCurve {
    public static final int SUBDIVISIONS = 4;

    private static double m(double d, double d2) {
        if (d == 0.0 || d2 == 0.0 || Math.signum(d) != Math.signum(d2)) {
            return 0.0;
        }
        return 2.0 * d * d2 / (d + d2);
    }

    public static double sample(double d, double d2, double d3, double d4, double d5) {
        d5 = Math.clamp(d5, 0.0, 1.0);
        double d6 = d3 - d2;
        double d7 = SpeedCurve.m(d2 - d, d6);
        double d8 = SpeedCurve.m(d6, d4 - d3);
        double d9 = d5 * d5;
        double d10 = d9 * d5;
        double d11 = (2.0 * d10 - 3.0 * d9 + 1.0) * d2 + (d10 - 2.0 * d9 + d5) * d7 + (-2.0 * d10 + 3.0 * d9) * d3 + (d10 - d9) * d8;
        return Math.clamp(d11, Math.min(d2, d3), Math.max(d2, d3));
    }

    private SpeedCurve() {
    }
}

