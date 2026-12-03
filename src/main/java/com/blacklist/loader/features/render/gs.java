/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.Headwear$Band
 *  com.blacklist.loader.Headwear$Design
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.ParticleEmitter$Blend
 *  org.joml.Matrix4f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.Headwear;
import com.blacklist.loader.features.render.g7;
import com.blacklist.loader.features.render.gh;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.ParticleEmitter;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

public final class gs {
    static final double o = 0.2815;
    static final double i = 0.2925;
    static final double v = -0.375;
    static final double I = 0.045;
    static final double H = 0.03;
    private static final double x = 0.004;
    private static final double y = 0.251;
    private static final double Q = 0.0015;
    static final double T = 0.2945;
    static final double M = 0.03;
    static final double h = 0.034;
    static final double P = 0.022;
    static final double Z = 0.052;
    static final double f = 0.034;
    static final double r = 0.13;
    static final double N = 0.042;
    static final double w = 0.006;
    public static final double V = 0.26249999999999996 * Math.sqrt(2.0) + 0.03 + 0.004;
    public static final int X = 6;
    static final double D = 0.08;
    private static final int g = 8;
    private static final int t = 6;
    private static final int W = 24;
    private static final int O = 12;
    private static final int F = 5;
    private static final byte m = 0;
    private static final byte s = 1;
    private static final byte a = 2;
    private static final byte c = 3;
    private static final byte e = 4;
    private static final byte J = 5;
    private static final byte L = 6;
    private static final double[] n = new double[]{-1.0, -0.6, 0.6, 1.0};
    private static final int j = 5;
    private static final float[] z;
    private static final byte[] d;

    private gs() {
    }

    public static int E() {
        return d.length;
    }

    public static int v(Headwear.Band band) {
        int n2 = 0;
        for (byte by : d) {
            if (!gs.K(band, by)) continue;
            ++n2;
        }
        return n2;
    }

    public static int y(Headwear.Design design) {
        return 16 * (design == Headwear.Design.RAINBOW ? 6 : 3);
    }

    public static float g(int n2, int n3, int n4) {
        return z[(n2 * 4 + n3) * 5 + n4];
    }

    public static boolean f(int n2) {
        return d[n2] == 0;
    }

    private static boolean K(Headwear.Band band, byte by) {
        if (by == 0) {
            return true;
        }
        if (by == 1) {
            return band.design() == Headwear.Design.KARATE && band.emblem();
        }
        if (by == 2 || by == 3 || by == 4) {
            return band.design() == Headwear.Design.NINJA;
        }
        return band.design() == Headwear.Design.FLAME;
    }

    public static int c(int n2, double d2) {
        double d3 = (double)n2 * 0.83 / 6.0 + d2;
        return ColorUtil.hsv((float)((float)(d3 - Math.floor(d3))), (float)0.78f, (float)1.0f) | 0xFF000000;
    }

    private static double X(double d2, double d3, double d4) {
        return 0.78 + 0.16 * Math.max(0.0, d3) + 0.12 * Math.max(0.0, d2 * -0.5 + d4 * -0.35 + d3 * 0.3) - 0.1 * Math.max(0.0, -d3);
    }

    private static double i(double d2) {
        return Math.clamp(Math.floor((d2 - -0.42) / 0.09 * 6.0), 0.0, 5.0);
    }

    private static double[] p(double d2, double d3, double d4, double d5, double d6) {
        return new double[]{d2, d3, d4, d5, d6};
    }

    private static void Q(List<float[]> list, List<Byte> list2, byte by, double[] dArray, double[] dArray2, double[] dArray3, double[] dArray4) {
        float[] fArray = new float[20];
        double[][] dArrayArray = new double[][]{dArray, dArray2, dArray3, dArray4};
        for (int i2 = 0; i2 < 4; ++i2) {
            for (int i3 = 0; i3 < 5; ++i3) {
                fArray[i2 * 5 + i3] = (float)dArrayArray[i2][i3];
            }
        }
        list.add(fArray);
        list2.add(by);
    }

    private static void h(List<float[]> list, List<Byte> list2) {
        double d2;
        double d3;
        double d4;
        double d5;
        int n2;
        int n3 = 56;
        int n4 = 0;
        double[] dArray = new double[n3];
        double[] dArray2 = new double[n3];
        double[] dArray3 = new double[n3];
        double[] dArray4 = new double[n3];
        double[] dArray5 = new double[n3];
        double d6 = 0.26249999999999996;
        for (n2 = 0; n2 < 4; ++n2) {
            double d7 = -1.5707963267948966 + (double)n2 * Math.PI / 2.0;
            d5 = Math.cos(d7);
            d4 = Math.sin(d7);
            d3 = Math.cos(d7 + 1.5707963267948966);
            d2 = Math.sin(d7 + 1.5707963267948966);
            double d8 = Math.cos(d7 - 1.5707963267948966);
            double d9 = Math.sin(d7 - 1.5707963267948966);
            double d10 = d6 * (d8 + d5) + 0.03 * d5;
            double d11 = d6 * (d9 + d4) + 0.03 * d4;
            double d12 = d6 * (d5 + d3) + 0.03 * d5;
            double d13 = d6 * (d4 + d2) + 0.03 * d4;
            int n5 = 0;
            while (n5 < 8) {
                double d14 = (double)n5 / 8.0;
                dArray[n4] = d10 + (d12 - d10) * d14;
                dArray2[n4] = d11 + (d13 - d11) * d14;
                dArray3[n4] = d5;
                dArray4[n4] = d4;
                ++n5;
                ++n4;
            }
            double d15 = d6 * (d5 + d3);
            double d16 = d6 * (d4 + d2);
            int n6 = 0;
            while (n6 < 6) {
                double d17 = d7 + (double)n6 / 6.0 * Math.PI / 2.0;
                dArray3[n4] = Math.cos(d17);
                dArray4[n4] = Math.sin(d17);
                dArray[n4] = d15 + 0.03 * dArray3[n4];
                dArray2[n4] = d16 + 0.03 * dArray4[n4];
                ++n6;
                ++n4;
            }
        }
        for (n2 = 0; n2 < n3; ++n2) {
            dArray5[n2] = dArray4[n2] > 0.99 ? 1.0 - 0.32 * Math.max(0.0, 1.0 - Math.abs(dArray[n2]) / 0.085) : 1.0;
        }
        for (n2 = 0; n2 < n3; ++n2) {
            int n7;
            int n8 = (n2 + 1) % n3;
            for (n7 = 0; n7 < 6; ++n7) {
                d5 = -1.0 + 2.0 * (double)n7 / 6.0;
                d4 = -1.0 + 2.0 * (double)(n7 + 1) / 6.0;
                d3 = (n7 % 2 == 0 ? 1.02 : 0.97) * (n7 == 0 || n7 == 5 ? 0.9 : 1.0);
                gs.Q(list, list2, (byte)0, gs.F(dArray, dArray2, dArray3, dArray4, dArray5, n2, d5, d3, n7), gs.F(dArray, dArray2, dArray3, dArray4, dArray5, n2, d4, d3, n7), gs.F(dArray, dArray2, dArray3, dArray4, dArray5, n8, d4, d3, n7), gs.F(dArray, dArray2, dArray3, dArray4, dArray5, n8, d5, d3, n7));
            }
            for (n7 = -1; n7 <= 1; n7 += 2) {
                d5 = gs.X(0.0, -n7, 0.0) * (n7 < 0 ? 0.85 : 1.0);
                d4 = n7 < 0 ? 0.0 : 5.0;
                d3 = -0.375 + (double)n7 * 0.045 * dArray5[n2];
                d2 = -0.375 + (double)n7 * 0.045 * dArray5[n8];
                gs.Q(list, list2, (byte)0, gs.p(dArray[n2], d3, dArray2[n2], d5, d4), gs.p(gs.Z(dArray[n2]), d3, gs.Z(dArray2[n2]), d5, d4), gs.p(gs.Z(dArray[n8]), d2, gs.Z(dArray2[n8]), d5, d4), gs.p(dArray[n8], d2, dArray2[n8], d5, d4));
            }
        }
    }

    private static double Z(double d2) {
        return Math.clamp(d2, -0.251, 0.251);
    }

    private static double[] F(double[] dArray, double[] dArray2, double[] dArray3, double[] dArray4, double[] dArray5, int n2, double d2, double d3, int n3) {
        double d4 = 0.045 * dArray5[n2];
        double d5 = gs.s(d2);
        double d6 = 0.008 * d2 / d4;
        double d7 = Math.sqrt(dArray3[n2] * dArray3[n2] + d6 * d6 + dArray4[n2] * dArray4[n2]);
        double d8 = 1.0 - 0.25 * (1.0 - dArray5[n2]) * (0.6 + 0.4 * Math.cos(d2 * Math.PI * 3.0));
        return gs.p(dArray[n2] + dArray3[n2] * d5, -0.375 + d2 * d4, dArray2[n2] + dArray4[n2] * d5, gs.X(dArray3[n2] / d7, -d6 / d7, dArray4[n2] / d7) * d3 * d8, n3);
    }

    private static double s(double d2) {
        return 0.004 * (1.0 - d2 * d2);
    }

    private static void n(List<float[]> list, List<Byte> list2) {
        double d2 = gs.X(0.0, 0.0, -1.0);
        double[] dArray = gs.h(0.0, 0.0, d2 * 1.06);
        for (int i2 = 0; i2 < 24; ++i2) {
            double d3 = (double)i2 * Math.PI * 2.0 / 24.0;
            double d4 = (double)(i2 + 1) * Math.PI * 2.0 / 24.0;
            double[] dArray2 = gs.h(d3, 0.6, d2 * 1.02);
            double[] dArray3 = gs.h(d4, 0.6, d2 * 1.02);
            gs.Q(list, list2, (byte)1, dArray, dArray2, dArray3, dArray3);
            gs.Q(list, list2, (byte)1, dArray2, gs.h(d3, 1.0, d2 * 0.96), gs.h(d4, 1.0, d2 * 0.96), dArray3);
        }
    }

    private static double[] h(double d2, double d3, double d4) {
        double d5 = 0.034 * d3 * Math.cos(d2);
        double d6 = 0.034 * d3 * Math.sin(d2);
        double d7 = d6 / 0.045;
        return gs.p(d5, -0.375 + d6, -(0.2925 + gs.s(d7) + 0.0015), d4, 0.0);
    }

    private static void i(List<float[]> list, List<Byte> list2) {
        for (int i2 = 0; i2 < 5; ++i2) {
            for (int i3 = 0; i3 < 12; ++i3) {
                double d2;
                double[] dArray = gs.k(i2, i3);
                double[] dArray2 = gs.k(i2 + 1, i3);
                double[] dArray3 = gs.k(i2 + 1, i3 + 1);
                double[] dArray4 = gs.k(i2, i3 + 1);
                dArray3[4] = dArray4[4] = (d2 = gs.i((dArray[1] + dArray2[1] + dArray3[1] + dArray4[1]) / 4.0));
                dArray2[4] = dArray4[4];
                dArray[4] = dArray4[4];
                gs.Q(list, list2, (byte)0, dArray, dArray2, dArray3, dArray4);
            }
        }
    }

    private static double[] k(int n2, int n3) {
        double d2 = (double)n2 / 5.0 * Math.PI / 2.0;
        double d3 = (double)n3 * Math.PI * 2.0 / 12.0;
        double d4 = Math.sin(d2) * Math.cos(d3);
        double d5 = Math.sin(d2) * Math.sin(d3);
        double d6 = Math.cos(d2);
        double d7 = d4 / 0.03;
        double d8 = d5 / 0.034;
        double d9 = d6 / 0.022;
        double d10 = Math.sqrt(d7 * d7 + d8 * d8 + d9 * d9);
        return gs.p(0.03 * d4, -0.375 + 0.034 * d5, 0.2945 + 0.022 * d6, gs.X(d7 / d10, -d8 / d10, d9 / d10) * (0.92 + 0.08 * Math.cos(3.0 * d3 + 4.0 * d2)), 0.0);
    }

    private static void a(List<float[]> list, List<Byte> list2) {
        int n2;
        double d2 = -0.3025;
        int n3 = 4;
        for (n2 = 0; n2 < n3; ++n2) {
            double d3 = -0.042 + 0.084 * (double)n2 / (double)n3;
            double d4 = -0.042 + 0.084 * (double)(n2 + 1) / (double)n3;
            double d5 = gs.n(d3);
            double d6 = gs.n(d4);
            gs.Q(list, list2, (byte)2, gs.p(-0.13, -0.375 + d3, d2, d5, 0.0), gs.p(-0.13, -0.375 + d4, d2, d6, 0.0), gs.p(0.13, -0.375 + d4, d2, d6, 0.0), gs.p(0.13, -0.375 + d3, d2, d5, 0.0));
        }
        gs.j(list, list2, (byte)2, 0.0, 0.13, 0.042, d2, 1.04, 0.62, 0.9, 0.74);
        for (n2 = -1; n2 <= 1; n2 += 2) {
            for (int i2 = -1; i2 <= 1; i2 += 2) {
                gs.L(list, list2, (byte)4, (double)n2 * 0.10800000000000001, (double)i2 * 0.029000000000000005, 0.0065, 0.0065, d2 - 0.0035, 1.08, 0.7, 1.0, 0.85, d2);
            }
        }
        double[][] dArrayArray = new double[][]{{0.0, -0.026}, {0.052, 0.0}, {0.0, 0.026}, {-0.052, 0.0}};
        for (int i3 = 0; i3 < 4; ++i3) {
            gs.V(list, list2, dArrayArray[i3], dArrayArray[(i3 + 1) % 4], d2 - 8.0E-4);
        }
        gs.V(list, list2, new double[]{-0.024, 0.0}, new double[]{0.024, 0.0}, d2 - 8.0E-4);
    }

    private static double n(double d2) {
        return 0.94 - 0.12 * (d2 / 0.042);
    }

    private static void j(List<float[]> list, List<Byte> list2, byte by, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
        gs.L(list, list2, by, d2, 0.0, d3, d4, d5, d6, d7, d8, d9, Double.NaN);
    }

    private static void L(List<float[]> list, List<Byte> list2, byte by, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11) {
        double d12;
        double d13 = d2 - d4;
        double d14 = d2 + d4;
        double d15 = -0.375 + d3 - d5;
        double d16 = -0.375 + d3 + d5;
        double d17 = Double.isNaN(d11) ? -(0.2925 + gs.s(Math.clamp((d3 - d5) / 0.045, -1.0, 1.0))) : d11;
        double d18 = d12 = Double.isNaN(d11) ? -(0.2925 + gs.s(Math.clamp((d3 + d5) / 0.045, -1.0, 1.0))) : d11;
        if (!Double.isNaN(d11)) {
            gs.Q(list, list2, by, gs.p(d13, d15, d6, d7, 0.0), gs.p(d13, d16, d6, d8, 0.0), gs.p(d14, d16, d6, d8, 0.0), gs.p(d14, d15, d6, d7, 0.0));
        }
        gs.Q(list, list2, by, gs.p(d13, d15, d6, d7, 0.0), gs.p(d13, d15, d17, d7, 0.0), gs.p(d14, d15, d17, d7, 0.0), gs.p(d14, d15, d6, d7, 0.0));
        gs.Q(list, list2, by, gs.p(d13, d16, d6, d8, 0.0), gs.p(d14, d16, d6, d8, 0.0), gs.p(d14, d16, d12, d8, 0.0), gs.p(d13, d16, d12, d8, 0.0));
        gs.Q(list, list2, by, gs.p(d13, d15, d6, d9, 0.0), gs.p(d13, d16, d6, d9, 0.0), gs.p(d13, d16, d12, d9, 0.0), gs.p(d13, d15, d17, d9, 0.0));
        gs.Q(list, list2, by, gs.p(d14, d15, d6, d10, 0.0), gs.p(d14, d15, d17, d10, 0.0), gs.p(d14, d16, d12, d10, 0.0), gs.p(d14, d16, d6, d10, 0.0));
    }

    private static void V(List<float[]> list, List<Byte> list2, double[] dArray, double[] dArray2, double d2) {
        double d3 = dArray2[0] - dArray[0];
        double d4 = dArray2[1] - dArray[1];
        double d5 = Math.hypot(d3, d4);
        double d6 = 0.0045;
        double d7 = -d4 / d5 * d6;
        double d8 = d3 / d5 * d6;
        double d9 = d3 / d5 * d6 * 0.6;
        double d10 = d4 / d5 * d6 * 0.6;
        double d11 = dArray[0] - d9;
        double d12 = dArray[1] - d10;
        double d13 = dArray2[0] + d9;
        double d14 = dArray2[1] + d10;
        double d15 = gs.n((dArray[1] + dArray2[1]) / 2.0) * 0.8;
        gs.Q(list, list2, (byte)3, gs.p(d11 + d7, -0.375 + d12 + d8, d2, d15, 0.0), gs.p(d13 + d7, -0.375 + d14 + d8, d2, d15, 0.0), gs.p(d13 - d7, -0.375 + d14 - d8, d2, d15, 0.0), gs.p(d11 - d7, -0.375 + d12 - d8, d2, d15, 0.0));
    }

    private static void R(List<float[]> list, List<Byte> list2) {
        double d2 = 0.26249999999999996;
        double d3 = 0.058;
        int n2 = 0;
        for (int i2 = 0; i2 < 4; ++i2) {
            double d4 = -d2 + 0.03;
            while (d4 <= d2 - 0.03) {
                if (i2 != 2 || !(Math.abs(d4) < 0.1)) {
                    double d5 = 0.6 + 0.35 * gs.V(Math.sin((double)n2 * 12.9898) * 43758.5453);
                    double d6 = i2 == 1 || i2 == 3 ? 0.022 : (n2 % 2 == 0 ? 0.006 : -0.006);
                    gs.Q(list, list2, (byte)5, i2, d4, 0.027, d5, d6, 0.0015);
                    gs.Q(list, list2, (byte)6, i2, d4 + d6 * 0.15, 0.014, d5 * 0.58, d6 * 0.6, 0.0025);
                }
                d4 += d3;
                ++n2;
            }
        }
    }

    private static double V(double d2) {
        return d2 - Math.floor(d2);
    }

    private static void Q(List<float[]> list, List<Byte> list2, byte by, int n2, double d2, double d3, double d4, double d5, double d6) {
        double d7 = 1.0 - d4;
        double d8 = 1.0 - 2.0 * d4;
        double[] dArray = gs.b(n2, d2 - d3, 1.0, d6, 1.0);
        double[] dArray2 = gs.b(n2, d2 + d3, 1.0, d6, 1.0);
        double[] dArray3 = gs.b(n2, d2 - d3 * 0.65 + d5 * 0.5, d7, d6, 0.55);
        double[] dArray4 = gs.b(n2, d2 + d3 * 0.65 + d5 * 0.5, d7, d6, 0.55);
        double[] dArray5 = gs.b(n2, d2 + d5, d8, d6, 0.0);
        gs.Q(list, list2, by, dArray, dArray3, dArray4, dArray2);
        gs.Q(list, list2, by, dArray3, dArray5, dArray5, dArray4);
    }

    private static double[] b(int n2, double d2, double d3, double d4, double d5) {
        double d6 = 0.0d;
        double d7 = 0.2925 + gs.s(d3) + d4;
        double d8 = -0.375 + d3 * 0.045;
        double d9 = n2 == 1 ? 1.0 : (d6 = n2 == 3 ? -1.0 : 0.0);
        double d10 = n2 == 0 ? -1.0 : (n2 == 2 ? 1.0 : 0.0);
        double d11 = d6 == 0.0 ? d2 : d6 * d7;
        double d12 = d10 == 0.0 ? d2 : d10 * d7;
        return gs.p(d11, d8, d12, gs.X(d6, 0.0, d10), d5);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void n(GeometrySink geometrySink, Matrix4f matrix4f, Headwear.Band band, g7 g72, double d2, double d3) {
        int n2;
        int n3 = band.cloth() | 0xFF000000;
        int n4 = band.accent() | 0xFF000000;
        int n5 = band.tip() | 0xFF000000;
        int[] nArray = null;
        if (band.design() == Headwear.Design.RAINBOW) {
            double d4 = band.shift() ? d3 * 0.08 : 0.0;
            nArray = new int[6];
            for (n2 = 0; n2 < 6; ++n2) {
                nArray[n2] = gs.c(n2, d4);
            }
        }
        int n6 = ColorUtil.mix((int)n4, (int)-16777216, (double)0.5);
        int n7 = ColorUtil.mix((int)n4, (int)-1, (double)0.35);
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
        geometrySink.solid(true);
        try {
            for (n2 = 0; n2 < d.length; ++n2) {
                byte by = d[n2];
                if (!gs.K(band, by)) continue;
                for (int i2 = n2 * 4 * 5; i2 < (n2 * 4 + 4) * 5; i2 += 5) {
                    double d5 = z[i2 + 4];
                    int n8 = by == 0 ? (nArray != null ? nArray[(int)d5] : n3) : (by == 1 || by == 2 ? n4 : (by == 3 ? n6 : (by == 4 ? n7 : (by == 5 ? ColorUtil.mix((int)n4, (int)n5, (double)(0.5 * d5)) : ColorUtil.mix((int)n4, (int)n5, (double)(0.6 + 0.4 * d5))))));
                    geometrySink.modelVertex(matrix4f, z[i2], z[i2 + 1], z[i2 + 2], gh.S(n8, (double)z[i2 + 3] * d2));
                }
            }
            if (g72 != null && g72.H()) {
                for (n2 = 0; n2 < 2; ++n2) {
                    gs.o(geometrySink, matrix4f, g72.q(), n2, n3, nArray, d2);
                }
            }
        }
        finally {
            geometrySink.solid(false);
        }
    }

    private static void o(GeometrySink geometrySink, Matrix4f matrix4f, float[] fArray, int n2, int n3, int[] nArray, double d2) {
        double d3;
        double d4;
        double d5;
        double d6;
        double d7;
        double d8;
        int n4;
        int n5;
        int n6 = 9;
        int n7 = n2 * n6 * 3;
        double[] dArray = new double[n6 * 11];
        for (n5 = 0; n5 < n6; ++n5) {
            n4 = n7 + n5 * 3;
            int n8 = n7 + Math.max(0, n5 - 1) * 3;
            int n9 = n7 + Math.min(n6 - 1, n5 + 1) * 3;
            d8 = fArray[n9] - fArray[n8];
            d5 = Math.sqrt(d8 * d8 + (d7 = (double)(fArray[n9 + 1] - fArray[n8 + 1])) * d7 + (d6 = (double)(fArray[n9 + 2] - fArray[n8 + 2])) * d6);
            if (d5 < 1.0E-9) {
                d8 = 0.0;
                d7 = 1.0;
                d6 = 0.0;
            } else {
                d8 /= d5;
                d7 /= d5;
                d6 /= d5;
            }
            double d9 = 1.0 - d8 * d8;
            d4 = -d8 * d7;
            d3 = -d8 * d6;
            double d10 = Math.sqrt(d9 * d9 + d4 * d4 + d3 * d3);
            if (d10 < 1.0E-4) {
                d9 = -d6 * d8;
                d4 = -d6 * d7;
                d3 = 1.0 - d6 * d6;
                d10 = Math.sqrt(d9 * d9 + d4 * d4 + d3 * d3);
            }
            double d11 = d6 * (d9 /= d10) - d8 * (d3 /= d10);
            double d12 = d8 * (d4 /= d10) - d7 * d9;
            int n10 = n5 * 11;
            dArray[n10] = fArray[n4];
            dArray[n10 + 1] = fArray[n4 + 1];
            dArray[n10 + 2] = fArray[n4 + 2];
            dArray[n10 + 3] = d8;
            dArray[n10 + 4] = d7;
            dArray[n10 + 5] = d6;
            dArray[n10 + 6] = d9;
            dArray[n10 + 7] = d4;
            dArray[n10 + 8] = d3;
            dArray[n10 + 9] = 0.026 * (1.0 - 0.15 * (double)n5 / (double)(n6 - 1));
            dArray[n10 + 10] = (0.72 + 0.22 * Math.abs(d11) + 0.1 * Math.abs(d12)) * (n5 == 0 ? 0.9 : 1.0) * d2;
        }
        n5 = n6 - 1;
        n4 = nArray != null ? 6 : 3;
        double d13 = fArray[n7 + n5 * 3] - fArray[n7 + (n5 - 1) * 3];
        d8 = fArray[n7 + n5 * 3 + 1] - fArray[n7 + (n5 - 1) * 3 + 1];
        d7 = fArray[n7 + n5 * 3 + 2] - fArray[n7 + (n5 - 1) * 3 + 2];
        d6 = Math.sqrt(d13 * d13 + d8 * d8 + d7 * d7) * 0.45;
        d5 = n2 == 0 ? 1.0 : -1.0;
        for (int i2 = 0; i2 < n5; ++i2) {
            for (int i3 = 0; i3 < n4; ++i3) {
                d4 = nArray != null ? -1.0 + 2.0 * (double)i3 / 6.0 : n[i3];
                d3 = nArray != null ? -1.0 + 2.0 * (double)(i3 + 1) / 6.0 : n[i3 + 1];
                int n11 = nArray != null ? nArray[i3] : n3;
                double d14 = nArray != null || i3 == 1 ? 1.0 : 0.88;
                gs.D(geometrySink, matrix4f, dArray, i2, d4, 0.0, n11, d14);
                gs.D(geometrySink, matrix4f, dArray, i2 + 1, d4, i2 + 1 == n5 ? d6 * (d4 * d5 + 1.0) / 2.0 : 0.0, n11, d14);
                gs.D(geometrySink, matrix4f, dArray, i2 + 1, d3, i2 + 1 == n5 ? d6 * (d3 * d5 + 1.0) / 2.0 : 0.0, n11, d14);
                gs.D(geometrySink, matrix4f, dArray, i2, d3, 0.0, n11, d14);
            }
        }
    }

    private static void D(GeometrySink geometrySink, Matrix4f matrix4f, double[] dArray, int n2, double d2, double d3, int n3, double d4) {
        int n4 = n2 * 11;
        double d5 = dArray[n4 + 9] * d2;
        geometrySink.modelVertex(matrix4f, (float)(dArray[n4] + dArray[n4 + 6] * d5 - dArray[n4 + 3] * d3), (float)(dArray[n4 + 1] + dArray[n4 + 7] * d5 - dArray[n4 + 4] * d3), (float)(dArray[n4 + 2] + dArray[n4 + 8] * d5 - dArray[n4 + 5] * d3), gh.S(n3, dArray[n4 + 10] * d4));
    }

    static {
        ArrayList<float[]> arrayList = new ArrayList<float[]>(1100);
        ArrayList<Byte> arrayList2 = new ArrayList<Byte>(1100);
        gs.h(arrayList, arrayList2);
        gs.n(arrayList, arrayList2);
        gs.i(arrayList, arrayList2);
        gs.a(arrayList, arrayList2);
        gs.R(arrayList, arrayList2);
        z = new float[arrayList.size() * 4 * 5];
        d = new byte[arrayList.size()];
        for (int i2 = 0; i2 < arrayList.size(); ++i2) {
            System.arraycopy(arrayList.get(i2), 0, z, i2 * 4 * 5, 20);
            gs.d[i2] = arrayList2.get(i2);
        }
    }
}

