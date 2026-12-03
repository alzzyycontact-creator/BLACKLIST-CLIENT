/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.ParticleEmitter$Blend
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.GeometrySink;
import com.blacklist.render.ParticleEmitter;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Arrays;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class s {
    public static final float p = 0.303f;
    public static final float O = 0.008f;
    public static final float a = -0.062f;
    public static final float Z = 0.06f;
    private static final float I = 0.082f;
    private static final float q = 8.0f;
    private static final int z = 72;
    private static final int R = 12;
    private static final int T = 12;
    private static final int n = 4;
    private static final float d = 0.2f;
    private static final float Q = 0.125f;
    private static final byte y = 0;
    private static final byte L = 1;
    private static final byte h = 2;
    private static final byte B = 3;
    private static final byte G = 4;
    private static final byte F = 5;
    private static final int[] i;
    private static final int c = 128;
    private static final float[][] w;
    private static final float[] C;
    private static final float[] v;
    private static final float[] Y;
    private static final float[] x;
    private static final k j;

    private s() {
    }

    public static k d() {
        return j;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void B(GeometrySink geometrySink, Matrix4f matrix4f, double d2, double d3, boolean bl, double d4) {
        float f2 = (float)d2;
        float f3 = (float)Math.clamp(d4, 0.0, 1.0);
        int n2 = (int)(Math.clamp(d3, 0.0, 1.0) * 255.0) << 24;
        Vector3f vector3f = geometrySink.viewer(matrix4f, new Vector3f());
        float f4 = vector3f.x;
        float f5 = -vector3f.y - 0.5f - 0.08f * f2;
        float f6 = vector3f.z;
        float f7 = (float)Math.sqrt(f4 * f4 + f5 * f5 + f6 * f6);
        if (f7 < 1.0E-5f) {
            f4 = 0.0f;
            f5 = 0.0f;
            f6 = -1.0f;
            f7 = 1.0f;
        }
        f4 /= f7;
        f5 /= f7;
        f6 /= f7;
        k k2 = j;
        float[] fArray = k2.n;
        float[] fArray2 = k2.w;
        float[] fArray3 = k2.T;
        byte[] byArray = k2.L;
        boolean[] blArray = k2.H;
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
        geometrySink.solid(d3 >= 0.995);
        try {
            int n3 = fArray3.length;
            for (int i2 = 0; i2 < n3; ++i2) {
                if (bl && blArray[i2]) continue;
                int n4 = i2 * 3;
                int n5 = s.G(fArray2[n4], fArray2[n4 + 1], fArray2[n4 + 2], f4, f5, f6, fArray3[i2], byArray[i2], f3);
                geometrySink.modelVertex(matrix4f, fArray[n4] * f2, -0.5f - fArray[n4 + 1] * f2, fArray[n4 + 2] * f2, n2 | n5);
            }
        }
        finally {
            geometrySink.solid(false);
        }
    }

    private static int G(float f2, float f3, float f4, float f5, float f6, float f7, float f8, byte by, float f9) {
        float f10 = 0.0f;
        float f11 = 0.0f;
        float f12 = f2 * f5 + f3 * f6 + f4 * f7;
        float f13 = 2.0f * f12 * f2 - f5;
        float f14 = 2.0f * f12 * f3 - f6;
        float f15 = 2.0f * f12 * f4 - f7;
        float f16 = f13 * 0.42f + f14 * 0.78f + f15 * -0.46f;
        float f17 = x[Math.clamp((long)((int)(f16 * 255.0f)), 0, 255)];
        return Math.min((int)(f11 * f9), 255) << 16 | Math.min((int)(f10 * f9), 255) << 8 | Math.min((int)((switch (by) {
            case 0 -> {
                int var18_15 = Math.clamp((long)((int)((f14 * 0.7f + f3 * 0.3f + 1.0f) * 0.5f * 127.0f)), 0, 127);
                f11 = C[var18_15] * f8 + f17 * 255.0f;
                f10 = v[var18_15] * f8 + f17 * 238.0f;
                yield Y[var18_15] * f8 + f17 * 190.0f;
            }
            case 1 -> {
                float var18_16 = 0.84f + 0.16f * Math.max(0.0f, f3);
                float var19_22 = 1.0f - Math.abs(f12);
                f11 = (255.0f * var18_16 + 8.0f * var19_22) * f8 + f17 * 255.0f;
                f10 = (247.0f * var18_16 - 10.0f * var19_22) * f8 + f17 * 255.0f;
                yield (232.0f * var18_16 + 6.0f * var19_22) * f8 + f17 * 255.0f;
            }
            case 2 -> {
                float var18_17 = 0.5f + 0.5f * Math.max(0.0f, f3);
                float var19_23 = 1.0f - Math.abs(f12);
                var19_23 *= var19_23;
                f11 = (58.0f * var18_17 + 54.0f * var19_23) * f8;
                f10 = (10.0f * var18_17 + 18.0f * var19_23) * f8;
                yield (84.0f * var18_17 + 70.0f * var19_23) * f8;
            }
            default -> {
                int var18_18 = i[by];
                float var19_24 = 0.55f + 0.75f * Math.max(0.0f, f12);
                f11 = (float)(var18_18 >> 16 & 0xFF) * var19_24 * f8 + f17 * 255.0f;
                f10 = (float)(var18_18 >> 8 & 0xFF) * var19_24 * f8 + f17 * 255.0f;
                yield (float)(var18_18 & 0xFF) * var19_24 * f8 + f17 * 255.0f;
            }
        }) * f9), 255);
    }

    private static double[] V(double d2) {
        double d3 = Math.abs(Math.cos(d2));
        double d4 = Math.abs(Math.sin(d2));
        double d5 = 1.0 / Math.pow(Math.pow(d3, 8.0) + Math.pow(d4, 8.0), 0.125);
        double d6 = d5 * Math.sin(d2);
        double d7 = -d5 * Math.cos(d2);
        double d8 = Math.signum(d6) * Math.pow(Math.abs(d6), 7.0);
        double d9 = Math.signum(d7) * Math.pow(Math.abs(d7), 7.0);
        double d10 = Math.hypot(d8, d9);
        return new double[]{d6, d7, d8 / d10, d9 / d10};
    }

    private static k p() {
        o o2 = new o();
        s.K(o2);
        s.I(o2);
        s.H(o2);
        for (int i2 = 0; i2 < 4; ++i2) {
            double d2 = (double)i2 * Math.PI / 2.0;
            double[] dArray = s.V(d2);
            double d3 = dArray[2];
            double d4 = dArray[3];
            double d5 = dArray[0] * (double)0.311f;
            double d6 = dArray[1] * (double)0.311f;
            s.b(o2, d5, 0.0, d6, d3, d4, 0.0705, 0.0085, 22, 4);
            s.F(o2, d5 + d3 * 0.002, 0.0, d6 + d4 * 0.002, d3, d4, 0.05, i2 % 2 == 0 ? (byte)3 : 4, true);
            double d7 = d2 + 0.7853981633974483;
            double[] dArray2 = s.V(d7);
            double d8 = dArray2[0] * (double)0.311f;
            double d9 = dArray2[1] * (double)0.311f;
            s.b(o2, d8, 0.0, d9, dArray2[2], dArray2[3], 0.036, 0.0065, 14, 3);
            s.F(o2, d8 + dArray2[2] * 0.001, 0.0, d9 + dArray2[3] * 0.001, dArray2[2], dArray2[3], 0.032, i2 % 2 == 0 ? (byte)5 : 3, false);
        }
        return o2.O();
    }

    private static void K(o o2) {
        double[] dArray;
        double[] dArray2;
        int n2;
        double[][] dArrayArray = new double[][]{{-0.012, -0.086, 0.55}, {0.004, -0.092, 0.75}, {0.016, -0.086, 1.0}, {0.019, -0.074, 1.0}, {0.012, -0.066, 0.7}, {0.008f, -0.062f, 0.68}, {0.008f, 0.06f, 0.72}, {0.013, 0.066, 0.78}, {0.019, 0.074, 1.0}, {0.016, 0.08, 1.0}, {0.004, 0.082f, 0.85}, {-0.012, 0.078, 0.6}};
        int n3 = dArrayArray.length;
        double[][] dArray3 = new double[n3][2];
        for (n2 = 0; n2 < n3; ++n2) {
            dArray2 = dArrayArray[(n2 + n3 - 1) % n3];
            dArray = dArrayArray[(n2 + 1) % n3];
            double d2 = dArray[0] - dArray2[0];
            double d3 = dArray[1] - dArray2[1];
            double d4 = Math.hypot(d2, d3);
            dArray3[n2][0] = d3 / d4;
            dArray3[n2][1] = -d2 / d4;
        }
        for (n2 = 0; n2 < 72; ++n2) {
            dArray2 = s.V((double)n2 * Math.PI * 2.0 / 72.0);
            dArray = s.V((double)(n2 + 1) * Math.PI * 2.0 / 72.0);
            for (int i2 = 0; i2 < n3; ++i2) {
                int n4 = (i2 + 1) % n3;
                s.i(o2, dArray2, dArrayArray[i2], dArray3[i2]);
                s.i(o2, dArray, dArrayArray[i2], dArray3[i2]);
                s.i(o2, dArray, dArrayArray[n4], dArray3[n4]);
                s.i(o2, dArray2, dArrayArray[n4], dArray3[n4]);
            }
        }
    }

    private static void i(o o2, double[] dArray, double[] dArray2, double[] dArray3) {
        o2.h(dArray[0] * (double)0.303f + dArray[2] * dArray2[0], dArray2[1], dArray[1] * (double)0.303f + dArray[3] * dArray2[0], dArray[2] * dArray3[0], dArray3[1], dArray[3] * dArray3[0], dArray2[2], (byte)0, false);
    }

    private static void I(o o2) {
        Object[] objectArray;
        int n2;
        int n3;
        int n4 = 5;
        int n5 = 32;
        double[][][] dArray = new double[n4 + 1][n5 + 1][];
        for (n3 = 0; n3 <= n4; ++n3) {
            for (n2 = 0; n2 <= n5; ++n2) {
                double d2 = (double)n3 / (double)n4;
                double d3 = (double)n2 * Math.PI * 2.0 / (double)n5;
                objectArray = s.V(d3);
                double d4 = 0.2950000030994415 * Math.sin(d2 * Math.PI / 2.0);
                dArray[n3][n2] = new double[]{objectArray[0] * d4, 0.05 + 0.12 * Math.cos(d2 * Math.PI / 2.0), objectArray[1] * d4};
            }
        }
        for (n3 = 0; n3 < n4; ++n3) {
            for (n2 = 0; n2 < n5; ++n2) {
                int[][] nArrayArray;
                int[][] nArrayArray2 = nArrayArray = new int[][]{{n3, n2}, {n3 + 1, n2}, {n3 + 1, n2 + 1}, {n3, n2 + 1}};
                int n6 = nArrayArray2.length;
                for (int i2 = 0; i2 < n6; ++i2) {
                    objectArray = nArrayArray2[i2];
                    double[] dArray2 = dArray[objectArray[0]][objectArray[1]];
                    double[] dArray3 = dArray[Math.max((int)(objectArray[0] - true), 0)][objectArray[1]];
                    double[] dArray4 = dArray[Math.min((int)(objectArray[0] + true), n4)][objectArray[1]];
                    double[] dArray5 = dArray[objectArray[0]][(objectArray[1] + n5 - true) % n5];
                    double[] dArray6 = dArray[objectArray[0]][(objectArray[1] + true) % n5];
                    double[] dArray7 = new double[]{dArray4[0] - dArray3[0], dArray4[1] - dArray3[1], dArray4[2] - dArray3[2]};
                    double[] dArray8 = new double[]{dArray6[0] - dArray5[0], dArray6[1] - dArray5[1], dArray6[2] - dArray5[2]};
                    double d5 = dArray7[1] * dArray8[2] - dArray7[2] * dArray8[1];
                    double d6 = dArray7[2] * dArray8[0] - dArray7[0] * dArray8[2];
                    double d7 = dArray7[0] * dArray8[1] - dArray7[1] * dArray8[0];
                    if (d6 < 0.0) {
                        d5 = -d5;
                        d6 = -d6;
                        d7 = -d7;
                    }
                    if (objectArray[0] == false) {
                        d5 = 0.0;
                        d6 = 1.0;
                        d7 = 0.0;
                    }
                    o2.h(dArray2[0], dArray2[1], dArray2[2], d5, d6, d7, 1.0, (byte)2, false);
                }
            }
        }
        s.w(o2, 0.0, 0.19, 0.0, 0.027, 8, 5, (byte)0);
    }

    private static double L(int n2) {
        return (double)n2 * Math.PI * 2.0 / 12.0;
    }

    private static double u(int n2) {
        return n2 % 3 == 0 ? (double)0.2f : 0.125;
    }

    private static double v(double d2, int n2) {
        double d3 = Math.IEEEremainder(d2 - s.L(n2), Math.PI * 2);
        return Math.abs(d3) / 0.2617993877991494;
    }

    private static int t(double d2) {
        return Math.floorMod(Math.round((float)(d2 / (Math.PI * 2) * 12.0)), 12);
    }

    private static double[] x(double d2, double d3, double d4) {
        int n2 = s.t(d2);
        double d5 = Math.min(s.v(d2, n2), 1.0);
        double d6 = 0.014 + s.u(n2) * Math.pow(1.0 - d5, 1.3);
        double d7 = d6 * d3;
        double d8 = d7 / (double)0.2f;
        double d9 = 0.0055 * Math.pow(Math.max(0.0, 1.0 - d5 * 2.4), 2.0) * Math.min(1.0, d3 * 4.0);
        double[] dArray = s.V(d2);
        double d10 = 0.002 + 0.034 * d8 * d8 + d9 + d4;
        return new double[]{dArray[0] * (double)0.303f + dArray[2] * d10, 0.0700000022649765 + d7, dArray[1] * (double)0.303f + dArray[3] * d10};
    }

    private static double[] d(double d2, double d3, double d4) {
        double d5 = 0.001;
        double[] dArray = s.x(d2 - d5, d3, d4);
        double[] dArray2 = s.x(d2 + d5, d3, d4);
        double[] dArray3 = s.x(d2, Math.max(0.0, d3 - d5), d4);
        double[] dArray4 = s.x(d2, Math.min(1.0, d3 + d5), d4);
        double[] dArray5 = new double[]{dArray2[0] - dArray[0], dArray2[1] - dArray[1], dArray2[2] - dArray[2]};
        double[] dArray6 = new double[]{dArray4[0] - dArray3[0], dArray4[1] - dArray3[1], dArray4[2] - dArray3[2]};
        double d6 = dArray5[1] * dArray6[2] - dArray5[2] * dArray6[1];
        double d7 = dArray5[2] * dArray6[0] - dArray5[0] * dArray6[2];
        double d8 = dArray5[0] * dArray6[1] - dArray5[1] * dArray6[0];
        double[] dArray7 = s.V(d2);
        if (d6 * dArray7[2] + d8 * dArray7[3] < 0.0) {
            d6 = -d6;
            d7 = -d7;
            d8 = -d8;
        }
        return new double[]{d6, d7, d8};
    }

    private static void H(o o2) {
        double d2;
        int n2;
        int n3 = 144;
        double d3 = -0.016;
        for (n2 = 0; n2 < n3; ++n2) {
            double d4;
            double d5;
            int n4;
            double d6 = (double)n2 * Math.PI * 2.0 / (double)n3;
            d2 = (double)(n2 + 1) * Math.PI * 2.0 / (double)n3;
            for (n4 = 0; n4 < 4; ++n4) {
                d5 = (double)n4 / 4.0;
                d4 = (double)(n4 + 1) / 4.0;
                s.w(o2, d6, d5, 0.0, 1.0);
                s.w(o2, d2, d5, 0.0, 1.0);
                s.w(o2, d2, d4, 0.0, 1.0);
                s.w(o2, d6, d4, 0.0, 1.0);
            }
            for (n4 = 0; n4 < 1; ++n4) {
                d5 = n4;
                d4 = n4 + 1;
                s.w(o2, d6, d5, d3, -1.0);
                s.w(o2, d2, d5, d3, -1.0);
                s.w(o2, d2, d4, d3, -1.0);
                s.w(o2, d6, d4, d3, -1.0);
            }
            for (double[] dArray : new double[][]{{d6, 0.0}, {d2, 0.0}, {d2, d3}, {d6, d3}}) {
                double[] dArray2 = s.x(dArray[0], 1.0, dArray[1]);
                o2.h(dArray2[0], dArray2[1], dArray2[2], s.V(dArray[0])[2] * 0.3, 1.0, s.V(dArray[0])[3] * 0.3, 1.0, (byte)0, false);
            }
        }
        for (n2 = 0; n2 < 12; ++n2) {
            double[] dArray = s.x(s.L(n2), 1.0, -0.005);
            boolean bl = n2 % 3 == 0;
            d2 = bl ? 0.025 : 0.019;
            s.w(o2, dArray[0], dArray[1] + d2 * 0.7, dArray[2], d2, bl ? 8 : 6, bl ? 5 : 4, (byte)1);
        }
    }

    private static void w(o o2, double d2, double d3, double d4, double d5) {
        double[] dArray = s.x(d2, d3, d4);
        double[] dArray2 = s.d(d2, d3, d4);
        double d6 = 0.8 + 0.2 * Math.min(1.0, d3 * 2.2);
        o2.h(dArray[0], dArray[1], dArray[2], dArray2[0] * d5, dArray2[1] * d5, dArray2[2] * d5, d6, (byte)0, false);
    }

    private static void w(o o2, double d2, double d3, double d4, double d5, int n2, int n3, byte by) {
        for (int i2 = 0; i2 < n3; ++i2) {
            for (int i3 = 0; i3 < n2; ++i3) {
                for (int[] nArray : new int[][]{{i2, i3}, {i2 + 1, i3}, {i2 + 1, i3 + 1}, {i2, i3 + 1}}) {
                    double d6 = (double)nArray[0] * Math.PI / (double)n3;
                    double d7 = (double)nArray[1] * Math.PI * 2.0 / (double)n2;
                    double d8 = Math.sin(d6) * Math.cos(d7);
                    double d9 = Math.cos(d6);
                    double d10 = Math.sin(d6) * Math.sin(d7);
                    o2.h(d2 + d8 * d5, d3 + d9 * d5, d4 + d10 * d5, d8, d9, d10, 1.0, by, false);
                }
            }
        }
    }

    private static void b(o o2, double d2, double d3, double d4, double d5, double d6, double d7, double d8, int n2, int n3) {
        double d9 = -d6;
        double d10 = d5;
        for (int i2 = 0; i2 < n2; ++i2) {
            for (int i3 = 0; i3 < n3; ++i3) {
                for (int[] nArray : new int[][]{{i2, i3}, {i2 + 1, i3}, {i2 + 1, i3 + 1}, {i2, i3 + 1}}) {
                    double d11 = (double)nArray[0] * Math.PI * 2.0 / (double)n2;
                    double d12 = (double)nArray[1] * Math.PI * 2.0 / (double)n3 + 0.7853981633974483;
                    double d13 = Math.cos(d11);
                    double d14 = Math.sin(d11);
                    double d15 = Math.cos(d12);
                    double d16 = Math.sin(d12);
                    double d17 = d9 * d13;
                    double d18 = d10 * d13;
                    double d19 = d14;
                    double d20 = d17 * d15 + d5 * d16;
                    double d21 = d19 * d15;
                    double d22 = d18 * d15 + d6 * d16;
                    double d23 = d7 + d15 * d8;
                    o2.h(d2 + d17 * d23 + d5 * (d16 * d8 + 0.004), d3 + d19 * d23, d4 + d18 * d23 + d6 * (d16 * d8 + 0.004), d20, d21, d22, 1.0, (byte)0, false);
                }
            }
        }
    }

    private static void F(o o2, double d2, double d3, double d4, double d5, double d6, double d7, byte by, boolean bl) {
        int n2 = 12;
        int n3 = 3;
        double d8 = -d6;
        double d9 = d5;
        for (int i2 = 0; i2 < n3; ++i2) {
            for (int i3 = 0; i3 < n2; ++i3) {
                for (int[] nArray : new int[][]{{i2, i3}, {i2 + 1, i3}, {i2 + 1, i3 + 1}, {i2, i3 + 1}}) {
                    double d10 = (double)nArray[0] * Math.PI / 2.0 / (double)n3;
                    double d11 = (double)nArray[1] * Math.PI * 2.0 / (double)n2;
                    double d12 = Math.sin(d10);
                    double d13 = Math.cos(d10);
                    double d14 = Math.cos(d11) * d12;
                    double d15 = Math.sin(d11) * d12;
                    double d16 = d8 * d14 + d5 * d13;
                    double d17 = d15;
                    double d18 = d9 * d14 + d6 * d13;
                    o2.h(d2 + d16 * d7, d3 + d17 * d7, d4 + d18 * d7, d16, d17, d18, 1.0, by, bl);
                }
            }
        }
    }

    static {
        int n2;
        i = new int[]{0, 0, 0, 14686268, 2053887, 1097840};
        w = new float[][]{{-1.0f, 124.0f, 78.0f, 20.0f}, {-0.4f, 198.0f, 142.0f, 44.0f}, {-0.08f, 152.0f, 100.0f, 28.0f}, {0.1f, 244.0f, 198.0f, 96.0f}, {0.42f, 255.0f, 234.0f, 164.0f}, {0.75f, 236.0f, 184.0f, 78.0f}, {1.0f, 255.0f, 230.0f, 152.0f}};
        C = new float[128];
        v = new float[128];
        Y = new float[128];
        x = new float[256];
        j = s.p();
        for (n2 = 0; n2 < 128; ++n2) {
            int n3;
            float f2 = (float)n2 / 127.0f * 2.0f - 1.0f;
            for (n3 = 0; n3 < w.length - 2 && f2 > w[n3 + 1][0]; ++n3) {
            }
            float[] fArray = w[n3];
            float[] fArray2 = w[n3 + 1];
            float f3 = Math.clamp((f2 - fArray[0]) / (fArray2[0] - fArray[0]), 0.0f, 1.0f);
            f3 = f3 * f3 * (3.0f - 2.0f * f3);
            s.C[n2] = fArray[1] + (fArray2[1] - fArray[1]) * f3;
            s.v[n2] = fArray[2] + (fArray2[2] - fArray[2]) * f3;
            s.Y[n2] = fArray[3] + (fArray2[3] - fArray[3]) * f3;
        }
        for (n2 = 0; n2 < x.length; ++n2) {
            s.x[n2] = (float)Math.pow((double)n2 / 255.0, 26.0);
        }
    }

    public static final class k {
        private final float[] n;
        private final float[] w;
        private final float[] T;
        private final byte[] L;
        private final boolean[] H;
        private final float q;

        public k(float[] fArray, float[] fArray2, float[] fArray3, byte[] byArray, boolean[] blArray, float f2) {
            this.n = fArray;
            this.w = fArray2;
            this.T = fArray3;
            this.L = byArray;
            this.H = blArray;
            this.q = f2;
        }

        public int N() {
            return this.T.length / 4;
        }




        public float[] d() {
            return this.n;
        }

        public float[] R() {
            return this.w;
        }

        public float[] a() {
            return this.T;
        }

        public byte[] o() {
            return this.L;
        }

        public boolean[] r() {
            return this.H;
        }

        public float D() {
            return this.q;
        }
    }

    private static final class o {
        float[] F = new float[48000];
        float[] Z = new float[48000];
        float[] a = new float[16000];
        byte[] Y = new byte[16000];
        boolean[] o = new boolean[16000];
        int g;

        private o() {
        }

        void h(double d2, double d3, double d4, double d5, double d6, double d7, double d8, byte by, boolean bl) {
            double d9;
            if (this.g == this.a.length) {
                this.F = Arrays.copyOf(this.F, this.g * 6);
                this.Z = Arrays.copyOf(this.Z, this.g * 6);
                this.a = Arrays.copyOf(this.a, this.g * 2);
                this.Y = Arrays.copyOf(this.Y, this.g * 2);
                this.o = Arrays.copyOf(this.o, this.g * 2);
            }
            if ((d9 = Math.sqrt(d5 * d5 + d6 * d6 + d7 * d7)) < 1.0E-9) {
                d6 = 1.0;
                d9 = 1.0;
            }
            this.F[this.g * 3] = (float)d2;
            this.F[this.g * 3 + 1] = (float)d3;
            this.F[this.g * 3 + 2] = (float)d4;
            this.Z[this.g * 3] = (float)(d5 / d9);
            this.Z[this.g * 3 + 1] = (float)(d6 / d9);
            this.Z[this.g * 3 + 2] = (float)(d7 / d9);
            this.a[this.g] = (float)d8;
            this.Y[this.g] = by;
            this.o[this.g++] = bl;
        }

        k O() {
            float f2 = 0.0f;
            for (int i2 = 1; i2 < this.g * 3; i2 += 3) {
                f2 = Math.max(f2, this.F[i2]);
            }
            return new k(Arrays.copyOf(this.F, this.g * 3), Arrays.copyOf(this.Z, this.g * 3), Arrays.copyOf(this.a, this.g), Arrays.copyOf(this.Y, this.g), Arrays.copyOf(this.o, this.g), f2);
        }
    }
}

