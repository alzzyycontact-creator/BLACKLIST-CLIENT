/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.ParticleEmitter$Blend
 *  org.joml.Matrix4f
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.ParticleEmitter;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import org.joml.Matrix4f;

public final class gh {
    public static final int c = 16;
    public static final double x = 0.25;
    public static final double o = 0.0315;
    public static final double Q = 0.085;
    private static final double h = 0.028;
    private static final int s = 48;
    private static final int S = 12;
    private static final int m = 8;
    private static final int N = 10;
    private static t Y;

    private gh() {
    }

    public static List<h> J(double d2, double d3, double d4) {
        t t2 = Y;
        if (t2 != null && t2.k == d2 && t2.T == d3 && t2.c == d4) {
            return t2.F;
        }
        List<h> list = gh.K(d2, d3, d4);
        Y = new t(d2, d3, d4, list);
        return list;
    }

    private static double[] M(double d2) {
        double d3;
        double d4 = Math.signum(d2);
        double d5 = Math.abs(d2);
        if (d5 <= (d3 = 0.222)) {
            return new double[]{d2, 0.0, 0.0, 1.0};
        }
        double d6 = d5 - d3;
        double d7 = 0.0439822971502571;
        if (d6 <= d7) {
            double d8 = d6 / 0.028;
            return new double[]{d4 * (d3 + 0.028 * Math.sin(d8)), 0.028 * (Math.cos(d8) - 1.0), d4 * Math.sin(d8), Math.cos(d8)};
        }
        return new double[]{d4 * 0.25, -0.028 - (d6 - d7), d4, 0.0};
    }

    private static double[] C(double d2, double d3, double d4, double d5, double d6, double d7) {
        double d8 = Math.min(1.0, Math.hypot(d2, d3));
        double[] dArray = gh.M(d2 * d4);
        double[] dArray2 = gh.M(0.085 + d3 * d4);
        double d9 = dArray[2];
        double d10 = dArray[3] * dArray2[3];
        double d11 = dArray2[2];
        double d12 = Math.sqrt(d9 * d9 + d10 * d10 + d11 * d11);
        double d13 = d5 * Math.max(0.0, 1.0 - d8 * d8) * dArray[3] * dArray2[3];
        double d14 = 0.0315 + d6 + d13 + d7;
        return new double[]{dArray[0] + (d9 /= d12) * d14, dArray[1] + dArray2[1] + (d10 /= d12) * d14, dArray2[0] + (d11 /= d12) * d14, d9, d10, d11, d8};
    }

    private static double P(double d2, double d3, double d4) {
        return 0.66 + 0.3 * Math.max(0.0, d3) + 0.14 * Math.max(0.0, d2 * -0.5 + d4 * -0.3 + d3 * 0.6);
    }

    private static q l(double d2, double d3, double d4, double d5, double d6, double d7) {
        double[] dArray = gh.C(d3 * Math.cos(d2), d3 * Math.sin(d2), d4, d5, d6, 0.0);
        return new q(dArray[0], dArray[1], dArray[2], gh.P(dArray[3], dArray[4], dArray[5]) * d7);
    }

    private static List<h> K(double d2, double d3, double d4) {
        int n2;
        ArrayList<h> arrayList = new ArrayList<h>(816);
        double d5 = 0.1308996938995747;
        for (int i2 = 0; i2 < 12; ++i2) {
            double d6 = (double)i2 / 12.0;
            double d7 = (double)(i2 + 1) / 12.0;
            for (int i3 = 0; i3 < 48; ++i3) {
                arrayList.add(new h(gh.l((double)i3 * d5, d6, d2, d3, d4, gh.U(i3, i2)), gh.l((double)i3 * d5, d7, d2, d3, d4, gh.U(i3, i2 + 1)), gh.l((double)(i3 + 1) * d5, d7, d2, d3, d4, gh.U(i3 + 1, i2 + 1)), gh.l((double)(i3 + 1) * d5, d6, d2, d3, d4, gh.U(i3 + 1, i2)), false, false));
            }
        }
        double d8 = 0.0315 + d4 - 0.001;
        for (n2 = 0; n2 < 48; ++n2) {
            q q2 = gh.l((double)n2 * d5, 1.0, d2, d3, d4, 0.7);
            q q3 = gh.l((double)(n2 + 1) * d5, 1.0, d2, d3, d4, 0.7);
            arrayList.add(new h(q2, gh.b(q2, (double)n2 * d5, d2, d3, d4, d8), gh.b(q3, (double)(n2 + 1) * d5, d2, d3, d4, d8), q3, false, false));
        }
        gh.i(arrayList, d2, d3, d4);
        for (n2 = 0; n2 < 96; ++n2) {
            double d9 = (double)n2 * d5 / 2.0;
            double d10 = (double)(n2 + 1) * d5 / 2.0;
            double d11 = n2 % 2 == 0 ? 1.06 : 0.88;
            arrayList.add(new h(gh.M(d9, 0.875, d2, d3, d4, d11), gh.M(d9, 0.965, d2, d3, d4, d11), gh.M(d10, 0.965, d2, d3, d4, d11), gh.M(d10, 0.875, d2, d3, d4, d11), false, true));
        }
        return List.copyOf(arrayList);
    }

    private static double U(int n2, int n3) {
        double d2 = Math.floorMod(n2, 6) == 0 && n3 > 0 ? 0.78 : 1.0;
        return d2 * (n3 % 2 == 0 ? 1.02 : 0.97);
    }

    private static q b(q q2, double d2, double d3, double d4, double d5, double d6) {
        double[] dArray = gh.C(Math.cos(d2), Math.sin(d2), d3, d4, d5, -d6);
        return new q(dArray[0], dArray[1], dArray[2], q2.g * 0.75);
    }

    private static q M(double d2, double d3, double d4, double d5, double d6, double d7) {
        double[] dArray = gh.C(d3 * Math.cos(d2), d3 * Math.sin(d2), d4, d5, d6, 0.0035);
        return new q(dArray[0], dArray[1], dArray[2], gh.P(dArray[3], dArray[4], dArray[5]) * d7);
    }

    private static void i(List<h> list, double d2, double d3, double d4) {
        double d5 = 0.58;
        double d6 = 0.04;
        for (int i2 = 0; i2 < 2; ++i2) {
            for (int i3 = 0; i3 < 3; ++i3) {
                double d7 = (double)(i2 + i3 * 2) * Math.PI / 3.0 + 1.5707963267948966;
                double d8 = d7 + 2.0943951023931953;
                double d9 = d5 * Math.cos(d7);
                double d10 = d5 * Math.sin(d7);
                double d11 = d5 * Math.cos(d8);
                double d12 = d5 * Math.sin(d8);
                double d13 = Math.hypot(d11 - d9, d12 - d10);
                double d14 = -(d12 - d10) / d13 * d6;
                double d15 = (d11 - d9) / d13 * d6;
                double d16 = (d11 - d9) / d13 * d6 * 0.6;
                double d17 = (d12 - d10) / d13 * d6 * 0.6;
                d9 -= d16;
                d10 -= d17;
                d11 += d16;
                d12 += d17;
                for (int i4 = 0; i4 < 10; ++i4) {
                    double d18 = (double)i4 / 10.0;
                    double d19 = (double)(i4 + 1) / 10.0;
                    double d20 = d9 + (d11 - d9) * d18;
                    double d21 = d10 + (d12 - d10) * d18;
                    double d22 = d9 + (d11 - d9) * d19;
                    double d23 = d10 + (d12 - d10) * d19;
                    double d24 = 0.0045 + (double)i2 * 0.0015;
                    list.add(new h(gh.D(d20 + d14, d21 + d15, d2, d3, d4, d24), gh.D(d22 + d14, d23 + d15, d2, d3, d4, d24), gh.D(d22 - d14, d23 - d15, d2, d3, d4, d24), gh.D(d20 - d14, d21 - d15, d2, d3, d4, d24), true, false));
                }
            }
        }
    }

    private static q D(double d2, double d3, double d4, double d5, double d6, double d7) {
        double[] dArray = gh.C(d2, d3, d4, d5, d6, d7);
        return new q(dArray[0], dArray[1], dArray[2], gh.P(dArray[3], dArray[4], dArray[5]) * 1.1);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void N(GeometrySink geometrySink, Matrix4f matrix4f, double d2, double d3, double d4, int n2, int n3, boolean bl, double d5) {
        List<h> list = gh.J(d2, d3, d4);
        int n4 = ColorUtil.mix((int)n2, (int)n3, (double)0.72);
        geometrySink.blend(ParticleEmitter.Blend.ALPHA);
        geometrySink.solid((double)(n2 >>> 24) / 255.0 >= 0.995);
        try {
            for (h h2 : list) {
                if (h2.L && !bl) continue;
                int n5 = h2.e ? n3 : (h2.L ? n4 : n2);
                gh.Z(geometrySink, matrix4f, h2.s, n5, d5);
                gh.Z(geometrySink, matrix4f, h2.H, n5, d5);
                gh.Z(geometrySink, matrix4f, h2.t, n5, d5);
                gh.Z(geometrySink, matrix4f, h2.B, n5, d5);
            }
        }
        finally {
            geometrySink.solid(false);
        }
    }

    private static void Z(GeometrySink geometrySink, Matrix4f matrix4f, q q2, int n2, double d2) {
        geometrySink.modelVertex(matrix4f, (float)q2.u, (float)(-0.5 - q2.T), (float)q2.b, gh.S(n2, q2.g * d2));
    }

    static int S(int n2, double d2) {
        return n2 & 0xFF000000 | gh.O(n2 >> 16, d2) << 16 | gh.O(n2 >> 8, d2) << 8 | gh.O(n2, d2);
    }

    private static int O(int n2, double d2) {
        return Math.min((int)((double)(n2 & 0xFF) * d2), 255);
    }

    private static final class t {
        private final double k;
        private final double T;
        private final double c;
        private final List<h> F;

        private t(double d2, double d3, double d4, List<h> list) {
            this.k = d2;
            this.T = d3;
            this.c = d4;
            this.F = list;
        }




        public double l() {
            return this.k;
        }

        public double g() {
            return this.T;
        }

        public double x() {
            return this.c;
        }

        public List<h> X() {
            return this.F;
        }
    }

    public static final class q {
        private final double u;
        private final double T;
        private final double b;
        private final double g;

        public q(double d2, double d3, double d4, double d5) {
            this.u = d2;
            this.T = d3;
            this.b = d4;
            this.g = d5;
        }




        public double o() {
            return this.u;
        }

        public double q() {
            return this.T;
        }

        public double k() {
            return this.b;
        }

        public double Y() {
            return this.g;
        }
    }

    public static final class h {
        private final q s;
        private final q H;
        private final q t;
        private final q B;
        private final boolean e;
        private final boolean L;

        public h(q q2, q q3, q q4, q q5, boolean bl, boolean bl2) {
            this.s = q2;
            this.H = q3;
            this.t = q4;
            this.B = q5;
            this.e = bl;
            this.L = bl2;
        }




        public q o() {
            return this.s;
        }

        public q R() {
            return this.H;
        }

        public q v() {
            return this.t;
        }

        public q E() {
            return this.B;
        }

        public boolean w() {
            return this.e;
        }

        public boolean O() {
            return this.L;
        }
    }
}

