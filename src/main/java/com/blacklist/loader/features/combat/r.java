/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import net.minecraft.util.math.Vec3d;

public final class r {
    public static final double P = 0.08;
    public static final double u = 0.98;
    public static final double g = 0.91;
    public static final double E = 0.4;
    public static final double F = -0.0784;
    public static final int d = 12;

    public static double[] q(double d2, double d3) {
        double d4 = 1.0 - Math.clamp(d2, 0.0, 1.0);
        double d5 = 0.4 * d4;
        double d6 = Math.min(0.4, -0.0392 + d5);
        double d7 = d5;
        if (d3 > 0.0) {
            double d8 = 0.5 * d3 * d4;
            d6 = Math.min(0.4, d6 / 2.0 + d8);
            d7 = d7 / 2.0 + d8;
        }
        return new double[]{d6, d7};
    }

    public static Vec3d[] o(double d2, double d3, double d4, double d5) {
        Vec3d[] Vec3dArray = new Vec3d[13];
        double d6 = 0.0;
        double d7 = 0.0;
        double d8 = 0.0;
        double d9 = d4 * d3;
        double d10 = d5 * d3;
        Vec3dArray[0] = Vec3d.ZERO;
        for (int i2 = 1; i2 <= 12; ++i2) {
            d6 += d9;
            d7 += d2;
            d8 += d10;
            if (d7 <= 0.0) {
                d7 = 0.0;
                d2 = 0.0;
                d10 = 0.0;
                d9 = 0.0;
            } else {
                d2 = (d2 - 0.08) * 0.98;
                d9 *= 0.91;
                d10 *= 0.91;
            }
            Vec3dArray[i2] = new Vec3d(d6, d7, d8);
        }
        return Vec3dArray;
    }

    public static double Q(double d2, int n2) {
        double d3 = 0.0;
        for (int i2 = 0; i2 < n2; ++i2) {
            d3 += d2;
            d2 = (d2 - 0.08) * 0.98;
        }
        return d3;
    }

    public static double a(double d2) {
        return (d2 - 0.08) * 0.98;
    }

    private r() {
    }
}

