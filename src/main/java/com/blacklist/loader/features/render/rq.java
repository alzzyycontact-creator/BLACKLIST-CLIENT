/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Arrays;

public final class rq {
    public static final float l = 0.9f;
    public static final float o = 4.8f;
    public static final float I = 12.0f;
    public static final int X = 64;
    private static final float[][] t = new float[][]{{0.9f, 0.64f}, {1.4f, 0.57f}, {2.06f, 0.51f}, {2.73f, 0.46f}, {3.39f, 0.39f}, {3.97f, 0.3f}, {4.39f, 0.18f}};
    private static final float[] b = new float[]{1.0f, 0.86f, 0.95f, 1.08f, 0.9f, 0.97f};
    private static final float g = 0.88f;
    private static final float c = 0.24f;
    private static final float s = 0.08f;
    private static final float z = 0.4f;
    private static c p;

    private rq() {
    }

    public static synchronized c U() {
        if (p == null) {
            p = rq.n();
        }
        return p;
    }

    static c n() {
        float f2;
        f f3 = new f();
        f3.W(0.3f, -0.05f, 0.05f, 1.0f, 0.9f, 0.95f, 8, 5, 11);
        f3.W(-0.45f, 0.4f, -0.1f, 0.6f, 0.55f, 0.58f, 7, 4, 23);
        int n2 = b.length;
        int[] nArray = null;
        for (int i2 = 0; i2 < t.length; ++i2) {
            int n3;
            f2 = t[i2][0];
            float f4 = t[i2][1];
            float f5 = rq.U(f2);
            float f6 = rq.X(f5, true);
            float f7 = rq.X(f5, false);
            float f8 = t[Math.max(0, i2 - 1)][1];
            float f9 = i2 + 1 < t.length ? t[i2 + 1][1] : 0.0f;
            float f10 = (i2 + 1 < t.length ? t[i2 + 1][0] : 4.8f) - t[Math.max(0, i2 - 1)][0];
            float f11 = (f8 - f9) / f10;
            int[] nArray2 = new int[n2 + 1];
            for (n3 = 0; n3 <= n2; ++n3) {
                double d2 = Math.PI * 2 * (double)n3 / (double)n2 + (double)(0.4f * f5);
                float f12 = f4 * b[n3 % n2];
                float f13 = f6 + (float)Math.cos(d2) * f12;
                float f14 = f7 + (float)Math.sin(d2) * f12 * 0.88f;
                nArray2[n3] = f3.U(f13, f2, f14, (float)Math.cos(d2), f11, (float)Math.sin(d2) / 0.88f, rq.h((float)n3 / (float)n2), rq.Z(0.25f + 0.75f * f5), 0.1f + 0.9f * f5, 1.0f);
            }
            if (nArray != null) {
                for (n3 = 0; n3 < n2; ++n3) {
                    f3.C(nArray[n3], nArray2[n3], nArray2[n3 + 1], nArray[n3 + 1]);
                }
            } else {
                int n4;
                n3 = f3.U(f6, f2, f7, 0.0f, -1.0f, 0.0f, rq.h(0.5f), rq.Z(0.25f), 0.1f, 1.0f);
                float[] fArray = new float[]{0.0f, -1.0f, 0.0f};
                int[] nArray3 = new int[n2 + 1];
                for (n4 = 0; n4 <= n2; ++n4) {
                    nArray3[n4] = f3.O(nArray2[n4], fArray);
                }
                for (n4 = 0; n4 < n2; ++n4) {
                    f3.C(n3, nArray3[n4], nArray3[n4 + 1], nArray3[n4 + 1]);
                }
            }
            nArray = nArray2;
        }
        float f15 = rq.X(1.0f, true);
        f2 = rq.X(1.0f, false);
        for (int i3 = 0; i3 < n2; ++i3) {
            int var6_9 = nArray[i3];
            int var7_11 = nArray[i3 + 1];
            float[] fArray = f3.P((int)var6_9, (int)var7_11, f15, 4.8f, f2);
            int n5 = f3.O((int)var6_9, fArray);
            int n6 = f3.O((int)var7_11, fArray);
            int n7 = f3.U(f15, 4.8f, f2, fArray[0], fArray[1], fArray[2], rq.h(((float)i3 + 0.5f) / (float)n2), rq.Z(1.0f), 1.0f, 1.0f);
            f3.C(n5, n7, n7, n6);
        }
        return f3.G();
    }

    static float h(float f2) {
        return (0.5f + 31.0f * f2) / 64.0f;
    }

    static float Z(float f2) {
        return (0.5f + 63.0f * f2) / 64.0f;
    }

    static float U(float f2) {
        return Math.clamp((f2 - 0.9f) / 3.9f, 0.0f, 1.0f);
    }

    private static float X(float f2, boolean bl) {
        return bl ? 0.08f * f2 : -0.24f * (float)Math.sin(Math.PI * (double)f2);
    }

    public static float z(float f2, float f3, double d2) {
        return f2 + (f2 - 0.9f) * (float)(d2 - 1.0) * f3;
    }

    public static double P() {
        return 2.846153974533081;
    }

    public static void l(c c2, int n2, double d2, double d3, boolean bl, float[] fArray) {
        float f2 = c2.j[n2 * 3];
        float f3 = c2.j[n2 * 3 + 1];
        float f4 = c2.j[n2 * 3 + 2];
        float f5 = c2.l[n2];
        float f6 = (float)d3;
        float f7 = bl ? -1.0f : 1.0f;
        boolean bl2 = f5 > 0.0f;
        float f8 = bl2 ? 1.0f + (float)(d2 - 1.0) * f5 : f6;
        fArray[0] = f2 * f6 * f7;
        fArray[1] = bl2 ? rq.z(f3, f5, d2) : f3 * f6;
        fArray[2] = f4 * f6;
        float f9 = c2.S[n2 * 3] / f6 * f7;
        float f10 = c2.S[n2 * 3 + 1] / f8;
        float f11 = c2.S[n2 * 3 + 2] / f6;
        float f12 = (float)Math.sqrt(f9 * f9 + f10 * f10 + f11 * f11);
        fArray[3] = f9 / f12;
        fArray[4] = f10 / f12;
        fArray[5] = f11 / f12;
    }

    public static int O(int n2, int n3, float f2) {
        float f3 = Math.clamp((f2 - 0.1f) / 0.9f, 0.0f, 1.0f);
        int n4 = -16777216;
        for (int i2 = 16; i2 >= 0; i2 -= 8) {
            int n5 = n2 >> i2 & 0xFF;
            int n6 = n3 >> i2 & 0xFF;
            n4 |= Math.round((float)n5 + (float)(n6 - n5) * f3) << i2;
        }
        return n4;
    }

    public static float L(float f2) {
        float f3 = Math.clamp((f2 - 0.45f) / 0.55f, 0.0f, 1.0f);
        return f3 * f3 * (3.0f - 2.0f * f3);
    }

    public static int E(int n2, double d2, float f2) {
        float f3 = (float)(Math.clamp(d2, 0.0, 1.0) * (double)rq.L(f2) * 2.2);
        int n3 = -16777216;
        for (int i2 = 16; i2 >= 0; i2 -= 8) {
            n3 |= Math.min(255, Math.round((float)(n2 >> i2 & 0xFF) * f3)) << i2;
        }
        return n3;
    }

    public static int[] j() {
        int n2 = 64;
        int n3 = n2 / 2;
        int n4 = n2 / 4;
        int[] nArray = new int[n2 * n2];
        for (int i2 = 0; i2 < n2; ++i2) {
            for (int i3 = 0; i3 < n3; ++i3) {
                float f2;
                float f3;
                if (i2 < n4) {
                    f3 = 0.8f + 0.07f * rq.f(i3, i2, 5);
                    f2 = 0.0f;
                } else {
                    float f4 = ((float)(i2 - n4) + 0.5f) / (float)(n2 - n4);
                    float f5 = ((float)i3 + 0.5f) / (float)n3;
                    float f6 = 0.0f;
                    for (int i4 = 0; i4 < 3; ++i4) {
                        float f7 = (float)((double)i4 * 0.33 + 0.12 + 0.05 * Math.sin((double)(f4 * 9.0f) + (double)i4 * 2.1));
                        float f8 = Math.abs(f5 - (f7 - (float)Math.floor(f7)));
                        f8 = Math.min(f8, 1.0f - f8) * (float)n3;
                        float f9 = (float)(0.55 + 0.45 * Math.sin((double)(f4 * 13.0f) + (double)i4 * 1.7));
                        f6 += (float)Math.exp((double)(-f8 * f8) / 1.2) * f9;
                    }
                    f6 = Math.min(1.0f, f6);
                    f3 = Math.min(1.0f, 0.86f + 0.05f * rq.f(i3, i2, 9) + 0.2f * f6);
                    f2 = (float)Math.pow(Math.clamp((f4 - 0.45f) / 0.55f, 0.0f, 1.0f), 1.5) * (0.35f + 0.65f * f6);
                }
                nArray[i2 * n2 + i3] = rq.b(f3);
                nArray[i2 * n2 + i3 + n3] = rq.b(f2);
            }
        }
        return nArray;
    }

    static float f(int n2, int n3, int n4) {
        int n5 = n2 * 374761393 + n3 * 668265263 + n4 * Integer.MAX_VALUE;
        n5 = (n5 ^ n5 >>> 13) * 1274126177;
        n5 ^= n5 >>> 16;
        return (float)(n5 & 0xFFFF) / 32767.5f - 1.0f;
    }

    private static int b(float f2) {
        int n2 = Math.round(Math.clamp(f2, 0.0f, 1.0f) * 255.0f);
        return 0xFF000000 | n2 << 16 | n2 << 8 | n2;
    }

    public static final class c {
        private final float[] j;
        private final float[] S;
        private final float[] c;
        private final float[] X;
        private final float[] l;
        private final int[] p;

        public c(float[] fArray, float[] fArray2, float[] fArray3, float[] fArray4, float[] fArray5, int[] nArray) {
            this.j = fArray;
            this.S = fArray2;
            this.c = fArray3;
            this.X = fArray4;
            this.l = fArray5;
            this.p = nArray;
        }

        public int Y() {
            return this.X.length;
        }

        public int l() {
            return this.p.length / 4;
        }




        public float[] S() {
            return this.j;
        }

        public float[] Z() {
            return this.S;
        }

        public float[] v() {
            return this.c;
        }

        public float[] b() {
            return this.X;
        }

        public float[] w() {
            return this.l;
        }

        public int[] h() {
            return this.p;
        }
    }

    private static final class f {
        private float[] o = new float[384];
        private float[] J = new float[384];
        private float[] A = new float[256];
        private float[] S = new float[128];
        private float[] p = new float[128];
        private int[] R = new int[512];
        private int b;
        private int I;

        private f() {
        }

        int U(float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11) {
            float f12;
            if (this.b == this.S.length) {
                this.o = Arrays.copyOf(this.o, this.b * 6);
                this.J = Arrays.copyOf(this.J, this.b * 6);
                this.A = Arrays.copyOf(this.A, this.b * 4);
                this.S = Arrays.copyOf(this.S, this.b * 2);
                this.p = Arrays.copyOf(this.p, this.b * 2);
            }
            if ((f12 = (float)Math.sqrt(f5 * f5 + f6 * f6 + f7 * f7)) < 1.0E-6f) {
                f5 = 0.0f;
                f6 = 1.0f;
                f7 = 0.0f;
                f12 = 1.0f;
            }
            this.o[this.b * 3] = f2;
            this.o[this.b * 3 + 1] = f3;
            this.o[this.b * 3 + 2] = f4;
            this.J[this.b * 3] = f5 / f12;
            this.J[this.b * 3 + 1] = f6 / f12;
            this.J[this.b * 3 + 2] = f7 / f12;
            this.A[this.b * 2] = f8;
            this.A[this.b * 2 + 1] = f9;
            this.S[this.b] = f10;
            this.p[this.b] = f11;
            return this.b++;
        }

        int O(int n2, float[] fArray) {
            return this.U(this.o[n2 * 3], this.o[n2 * 3 + 1], this.o[n2 * 3 + 2], fArray[0], fArray[1], fArray[2], this.A[n2 * 2], this.A[n2 * 2 + 1], this.S[n2], this.p[n2]);
        }

        float[] P(int n2, int n3, float f2, float f3, float f4) {
            float f5 = this.o[n2 * 3];
            float f6 = this.o[n2 * 3 + 1];
            float f7 = this.o[n2 * 3 + 2];
            float f8 = f2 - f5;
            float f9 = f3 - f6;
            float f10 = f4 - f7;
            float f11 = this.o[n3 * 3] - f5;
            float f12 = this.o[n3 * 3 + 1] - f6;
            float f13 = this.o[n3 * 3 + 2] - f7;
            return new float[]{f9 * f13 - f10 * f12, f10 * f11 - f8 * f13, f8 * f12 - f9 * f11};
        }

        void C(int n2, int n3, int n4, int n5) {
            if (this.I * 4 == this.R.length) {
                this.R = Arrays.copyOf(this.R, this.R.length * 2);
            }
            this.R[this.I * 4] = n2;
            this.R[this.I * 4 + 1] = n3;
            this.R[this.I * 4 + 2] = n4;
            this.R[this.I * 4 + 3] = n5;
            ++this.I;
        }

        void W(float f2, float f3, float f4, float f5, float f6, float f7, int n2, int n3, int n4) {
            int n5;
            int[][] nArray = new int[n3 + 1][n2 + 1];
            for (n5 = 0; n5 <= n3; ++n5) {
                double d2 = Math.PI * (double)n5 / (double)n3;
                for (int i2 = 0; i2 <= n2; ++i2) {
                    double d3 = Math.PI * 2 * (double)i2 / (double)n2;
                    float f8 = n5 == 0 || n5 == n3 ? 1.0f : 1.0f + 0.07f * rq.f(n5, i2 % n2, n4);
                    float f9 = (float)(Math.sin(d2) * Math.cos(d3));
                    float f10 = (float)(-Math.cos(d2));
                    float f11 = (float)(Math.sin(d2) * Math.sin(d3));
                    nArray[n5][i2] = this.U(f2 + f9 * f5 * f8, f3 + f10 * f6 * f8, f4 + f11 * f7 * f8, f9 / f5, f10 / f6, f11 / f7, rq.h((float)i2 / (float)n2), rq.Z(0.25f * (float)n5 / (float)n3), 0.1f * (float)n5 / (float)n3, 0.0f);
                }
            }
            for (n5 = 0; n5 < n3; ++n5) {
                for (int i3 = 0; i3 < n2; ++i3) {
                    this.C(nArray[n5][i3], nArray[n5 + 1][i3], nArray[n5 + 1][i3 + 1], nArray[n5][i3 + 1]);
                }
            }
        }

        c G() {
            return new c(Arrays.copyOf(this.o, this.b * 3), Arrays.copyOf(this.J, this.b * 3), Arrays.copyOf(this.A, this.b * 2), Arrays.copyOf(this.S, this.b), Arrays.copyOf(this.p, this.b), Arrays.copyOf(this.R, this.I * 4));
        }
    }
}

