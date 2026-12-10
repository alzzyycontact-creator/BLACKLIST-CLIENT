/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.ParticleEmitter$Blend
 *  org.joml.Matrix4f
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.ParticleEmitter;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class gg {
    public static final float E = 0.262f;
    public static final float V = 0.0115f;
    public static final float M = 0.155f;
    private static final float W = 0.012f;
    private static final float v;
    public static final float l = 0.15f;
    public static final float c;
    private static final int S = 96;
    private static final int Z = 10;
    private static final int J = 48;
    private static final int d = 12;
    private static final int z = 16776168;
    private static final int s = 16765034;
    private static final int m = 0xFFCF55;
    private static final int L = 16757294;
    private static final int t = 16748316;
    private static final float[] U;
    private static final float[] f;
    private static final float[] o;
    private static final float[] B;
    private static final float[] g;
    private static final float[] F;
    private static final float[] P;
    private static final int[] w;
    private static final float[] O;
    private static final float[] A;
    private static final float[] n;

    private gg() {
    }

    public static void c(GeometrySink geometrySink, Matrix4f matrix4f, double d2, double d3, double d4) {
        float f2 = (float)d2;
        float f3 = (float)Math.clamp(d3, 0.0, 1.0);
        gg.r(geometrySink, matrix4f, f2, f3);
        Vector3f vector3f = geometrySink.viewer(matrix4f, new Vector3f());
        float f4 = 1.0f + 0.07f * (float)Math.sin(d4 * 1.5);
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
        gg.M(geometrySink, matrix4f, f2, f3 * f4, d4, vector3f);
        geometrySink.blend(ParticleEmitter.Blend.ADDITIVE);
        gg.s(geometrySink, matrix4f, f2, f3 * f4, d4, vector3f);
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
    }

    public static void M(GeometrySink geometrySink, Matrix4f matrix4f, double d2, double d3, double d4) {
        float f2 = (float)d2;
        float f3 = (float)Math.clamp(d3, 0.0, 1.0);
        gg.r(geometrySink, matrix4f, f2, f3);
        geometrySink.blend(ParticleEmitter.Blend.ADDITIVE);
        gg.s(geometrySink, matrix4f, f2, f3, d4, geometrySink.viewer(matrix4f, new Vector3f()));
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void r(GeometrySink geometrySink, Matrix4f matrix4f, float f2, float f3) {
        int n2 = (int)(f3 * 255.0f) << 24;
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
        geometrySink.solid((double)f3 >= 0.995);
        try {
            for (int i2 = 0; i2 < 96; ++i2) {
                for (int i3 = 0; i3 < 10; ++i3) {
                    gg.c(geometrySink, matrix4f, f2, n2, i2, i3);
                    gg.c(geometrySink, matrix4f, f2, n2, i2 + 1, i3);
                    gg.c(geometrySink, matrix4f, f2, n2, i2 + 1, i3 + 1);
                    gg.c(geometrySink, matrix4f, f2, n2, i2, i3 + 1);
                }
            }
        }
        finally {
            geometrySink.solid(false);
        }
    }

    private static void c(GeometrySink geometrySink, Matrix4f matrix4f, float f2, int n2, int n3, int n4) {
        int n5 = n3 * 11 + n4;
        int n6 = n5 * 3;
        geometrySink.modelVertex(matrix4f, P[n6] * f2, -0.5f - P[n6 + 1] * f2, P[n6 + 2] * f2, n2 | w[n5]);
    }

    private static float G(int n2, double d2) {
        double d3 = (double)n2 * Math.PI * 2.0 / 96.0;
        return 1.0f + 0.2f * (float)Math.sin(d3 * 3.0 - d2 * 0.9) * (float)Math.sin(d3 * 2.0 + d2 * 0.55);
    }

    private static void s(GeometrySink geometrySink, Matrix4f matrix4f, float f2, float f3, double d2, Vector3f vector3f) {
        float f4;
        float f5;
        float f6;
        float f7;
        int n2;
        for (n2 = 0; n2 <= 96; ++n2) {
            float f8 = -F[n2 * 3 + 1];
            float f9 = g[n2 * 3 + 2] * f2;
            float f10 = vector3f.z - f9;
            float f11 = F[n2 * 3 + 2];
            f7 = -0.5f - g[n2 * 3 + 1] * f2;
            f6 = vector3f.y - f7;
            float f12 = f8 * f10 - f11 * f6;
            f5 = g[n2 * 3] * f2;
            f4 = vector3f.x - f5;
            float f13 = F[n2 * 3];
            float f14 = f11 * f4 - f13 * f10;
            float f15 = f13 * f6 - f8 * f4;
            float f16 = (float)Math.sqrt(f12 * f12 + f14 * f14 + f15 * f15);
            if (f16 < 1.0E-6f) {
                f12 = 0.0f;
                f14 = 1.0f;
                f15 = 0.0f;
                f16 = 1.0f;
            }
            gg.n[n2 * 3] = f12 / f16;
            gg.n[n2 * 3 + 1] = f14 / f16;
            gg.n[n2 * 3 + 2] = f15 / f16;
        }
        for (n2 = 0; n2 < 96; ++n2) {
            f5 = n[n2 * 3] * n[n2 * 3 + 3] + n[n2 * 3 + 1] * n[n2 * 3 + 4] + n[n2 * 3 + 2] * n[n2 * 3 + 5] < 0.0f ? -1.0f : 1.0f;
            f7 = f3 * gg.G(n2, d2);
            for (int i2 = 0; i2 < U.length - 1; ++i2) {
                f4 = U[i2] * f2;
                f6 = U[i2 + 1] * f2;
                int n3 = gg.S(16776168, 16748316, (float)i2 / 3.0f, f[i2] * f7);
                int n4 = gg.S(16776168, 16748316, (float)(i2 + 1) / 3.0f, f[i2 + 1] * f7);
                for (int i3 = -1; i3 <= 1; i3 += 2) {
                    gg.Q(geometrySink, matrix4f, f2, n2, (float)i3 * f4, 1.0f, n3);
                    gg.Q(geometrySink, matrix4f, f2, n2, (float)i3 * f6, 1.0f, n4);
                    gg.Q(geometrySink, matrix4f, f2, n2 + 1, (float)i3 * f6, f5, n4);
                    gg.Q(geometrySink, matrix4f, f2, n2 + 1, (float)i3 * f4, f5, n3);
                }
            }
        }
    }

    private static void Q(GeometrySink geometrySink, Matrix4f matrix4f, float f2, int n2, float f3, float f4, int n3) {
        float f5 = f3 * f4;
        geometrySink.modelVertex(matrix4f, g[n2 * 3] * f2 + n[n2 * 3] * f5, -0.5f - g[n2 * 3 + 1] * f2 + n[n2 * 3 + 1] * f5, g[n2 * 3 + 2] * f2 + n[n2 * 3 + 2] * f5, n3);
    }

    private static void M(GeometrySink geometrySink, Matrix4f matrix4f, float f2, float f3, double d2, Vector3f vector3f) {
        float f4 = 0.0f;
        float f5 = vector3f.x - f4;
        float f6 = -0.5f - 0.155f * f2;
        float f7 = vector3f.y - f6;
        float f8 = 0.012f * f2;
        float f9 = vector3f.z - f8;
        float f10 = (float)Math.sqrt(f5 * f5 + f7 * f7 + f9 * f9);
        if (f10 < 1.0E-5f) {
            return;
        }
        f5 /= f10;
        f7 /= f10;
        float f11 = -(f9 /= f10);
        float f12 = f5;
        float f13 = (float)Math.sqrt(f11 * f11 + f12 * f12);
        if (f13 < 1.0E-4f) {
            f11 = 1.0f;
            f12 = 0.0f;
            f13 = 1.0f;
        }
        float f14 = -f7 * (f12 /= f13);
        float f15 = f9 * (f11 /= f13) - f5 * f12;
        float f16 = f7 * f11;
        for (int i2 = 0; i2 < 48; ++i2) {
            int n2 = i2 * 96 / 48;
            float f17 = g[n2 * 3] * f2;
            float f18 = -0.5f - g[n2 * 3 + 1] * f2;
            float f19 = g[n2 * 3 + 2] * f2;
            float f20 = f3 * gg.G(n2, d2);
            gg.h(geometrySink, matrix4f, f17, f18, f19, 0.15f * f2, 0.085f * f20, 16757294, 16748316, f11, f12, f14, f15, f16);
            gg.h(geometrySink, matrix4f, f17, f18, f19, 0.0675f * f2, 0.2f * f20, 0xFFCF55, 16757294, f11, f12, f14, f15, f16);
        }
    }

    private static void h(GeometrySink geometrySink, Matrix4f matrix4f, float f2, float f3, float f4, float f5, float f6, int n2, int n3, float f7, float f8, float f9, float f10, float f11) {
        for (int i2 = 0; i2 < o.length - 1; ++i2) {
            float f12 = o[i2] * f5;
            float f13 = o[i2 + 1] * f5;
            int n4 = gg.S(n2, n3, o[i2], f6 * B[i2]);
            int n5 = gg.S(n2, n3, o[i2 + 1], f6 * B[i2 + 1]);
            for (int i3 = 0; i3 < 12; ++i3) {
                gg.f(geometrySink, matrix4f, f2, f3, f4, f12, i3, f7, f8, f9, f10, f11, n4);
                gg.f(geometrySink, matrix4f, f2, f3, f4, f13, i3, f7, f8, f9, f10, f11, n5);
                gg.f(geometrySink, matrix4f, f2, f3, f4, f13, i3 + 1, f7, f8, f9, f10, f11, n5);
                gg.f(geometrySink, matrix4f, f2, f3, f4, f12, i3 + 1, f7, f8, f9, f10, f11, n4);
            }
        }
    }

    private static void f(GeometrySink geometrySink, Matrix4f matrix4f, float f2, float f3, float f4, float f5, int n2, float f6, float f7, float f8, float f9, float f10, int n3) {
        float f11 = O[n2] * f5;
        float f12 = A[n2] * f5;
        geometrySink.modelVertex(matrix4f, f2 + f6 * f11 + f8 * f12, f3 + f9 * f12, f4 + f7 * f11 + f10 * f12, n3);
    }

    private static int S(int n2, int n3, float f2, float f3) {
        int n4 = Math.clamp((long)((int)(f3 * 255.0f)), 0, 255);
        return n4 << 24 | ColorUtil.mix((int)n2, (int)n3, (double)f2) & 0xFFFFFF;
    }

    static {
        double d2;
        int n2;
        v = (float)Math.tan(Math.toRadians(8.0));
        c = 0.155f + 0.262f * v + 0.0115f + 0.09f;
        U = new float[]{0.0f, 0.012f, 0.026f, 0.046f};
        f = new float[]{0.62f, 0.36f, 0.12f, 0.0f};
        o = new float[]{0.0f, 0.22f, 0.48f, 0.75f, 1.0f};
        B = new float[]{1.0f, 0.72f, 0.32f, 0.08f, 0.0f};
        g = new float[291];
        F = new float[291];
        P = new float[3201];
        w = new int[1067];
        O = new float[13];
        A = new float[13];
        n = new float[291];
        for (n2 = 0; n2 <= 96; ++n2) {
            d2 = (double)n2 * Math.PI * 2.0 / 96.0;
            float f2 = (float)Math.sin(d2);
            float f3 = (float)(-Math.cos(d2));
            float f4 = f2 * 0.262f;
            float f5 = f3 * 0.262f;
            float f6 = 0.155f - f5 * v;
            gg.g[n2 * 3] = f4;
            gg.g[n2 * 3 + 1] = f6;
            gg.g[n2 * 3 + 2] = f5 + 0.012f;
            float f7 = (float)Math.cos(d2);
            float f8 = (float)Math.sin(d2);
            float f9 = -f8 * v;
            float f10 = (float)Math.sqrt(f7 * f7 + f9 * f9 + f8 * f8);
            gg.F[n2 * 3] = f7 / f10;
            gg.F[n2 * 3 + 1] = f9 / f10;
            gg.F[n2 * 3 + 2] = f8 / f10;
            for (int i2 = 0; i2 <= 10; ++i2) {
                double d3 = (double)i2 * Math.PI * 2.0 / 10.0;
                float f11 = (float)Math.cos(d3) * 0.0115f;
                float f12 = (float)Math.sin(d3) * 0.0115f;
                int n3 = (n2 * 11 + i2) * 3;
                gg.P[n3] = f4 + f2 * f11;
                gg.P[n3 + 1] = f6 + f12;
                gg.P[n3 + 2] = f5 + 0.012f + f3 * f11;
                gg.w[n3 / 3] = ColorUtil.mix((int)16765034, (int)16776168, (double)(0.5 + 0.5 * Math.sin(d3)));
            }
        }
        for (n2 = 0; n2 <= 12; ++n2) {
            d2 = (double)n2 * Math.PI * 2.0 / 12.0;
            gg.O[n2] = (float)Math.cos(d2);
            gg.A[n2] = (float)Math.sin(d2);
        }
    }
}

