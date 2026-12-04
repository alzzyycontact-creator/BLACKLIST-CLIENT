/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.ParticleEngine$Style
 *  com.blacklist.render.Render3D
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gv;
import com.blacklist.loader.features.render.w3;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import java.util.Arrays;
import java.util.Comparator;
import net.minecraft.util.math.Vec3d;

public final class wi {
    public static final double hJ = 0.625;
    public static final double P = 0.4;
    public static final double hI = 0.81;
    public static final double k = 1.0;
    public static final double A = 3.2;
    public static final double m = 6.0;
    public static final double F = 5.0;
    public static final double J = 6.0;
    public static final double hs = 6.9;
    public static final double C = 8.0;
    public static final double W = 1.45;
    public static final double hd = 1.15;
    public static final double j = 2.9;
    public static final double t = 13.0;
    public static final double x = 16.0;
    public static final double hN = 0.24;
    public static final double hX = 44.0;
    public static final int N = 220;
    public static final int ht = 280;
    public static final int hY = 60;
    public static final int b = 10;
    public static final int M = 18;
    static final int K = 100;
    static final int Q = 430;
    static final int h_ = 70;
    static final int hK = 72;
    private static final double a = 0.3;
    private static final double i = 0.55;
    private static final int h = -1;
    private static final int n = -14018528;
    private final w3 D;
    private final double[] I;
    private final double[] h4;
    private final double[] Z;
    private final double[] E;
    private final double[] hw;
    private final double[] f;
    private final double[] V;
    private final double[] p;
    private final double[] S;
    private final double[] hQ;
    private final double[] g;
    private final double[] h5;
    private final double[] B;
    private final double[] c;
    private final double[] X;
    private final double[] R;
    private final double[] q;
    private final double[] z;
    private final double[] hn;
    private final double[] s;
    private final double[] U;
    private final double[] y;
    private final double[] hR;
    private final double[] o;
    private final double[] d;
    private final double[] H;
    private final double[] v;
    private final double[] G;
    private final double[] L;
    private final double[] h1;
    private final double[] u;
    private final double[] e;
    private final double[] T;
    private final double[] l;
    private final double[] O;
    private final byte[] r;
    private int w;
    public static final double Y = 2.1;

    wi(w3 w32, gv gv2) {
        double d2;
        double d3;
        int n3;
        int n4;
        double d4;
        double d5;
        int n5;
        this.D = w32;
        this.I = new double[220];
        this.h4 = new double[220];
        this.Z = new double[220];
        this.E = new double[220];
        this.hw = new double[220];
        this.f = new double[220];
        for (n5 = 0; n5 < 220; ++n5) {
            d5 = Math.sqrt(1.6 + 110.76 * w32.o(n5 + 2000));
            d4 = w32.o(n5 + 2200) * Math.PI * 2.0;
            this.Z[n5] = d5;
            this.I[n5] = Math.cos(d4) * d5;
            this.h4[n5] = Math.sin(d4) * d5;
            this.E[n5] = w32.o(n5 + 2400) * Math.PI * 2.0;
            this.hw[n5] = 0.28 + 0.18 * w32.o(n5 + 2600);
            this.f[n5] = w32.o(n5 + 2800);
        }
        n5 = 340;
        this.V = new double[n5];
        this.p = new double[n5];
        this.S = new double[n5];
        this.hQ = new double[n5];
        this.g = new double[n5];
        this.h5 = new double[n5];
        this.B = new double[n5];
        this.c = new double[n5];
        this.X = new double[n5];
        this.R = new double[n5];
        this.q = new double[n5];
        this.z = new double[n5];
        this.hn = new double[n5];
        this.s = new double[n5];
        this.U = new double[n5];
        this.y = new double[n5];
        this.hR = new double[n5];
        this.o = new double[n5];
        this.d = new double[n5];
        this.H = new double[n5];
        this.v = new double[n5];
        this.G = new double[n5];
        d5 = Math.cos(w32.u);
        d4 = Math.sin(w32.u);
        for (n4 = 0; n4 < n5; ++n4) {
            double d6 = w32.o(n4 + 3000) * 2.0 - 1.0;
            double d7 = w32.o(n4 + 3200) * Math.PI * 2.0;
            double d8 = Math.sqrt(1.0 - d6 * d6);
            double d9 = d8 * Math.cos(d7);
            double d10 = d6;
            double d11 = d8 * Math.sin(d7);
            double d12 = Math.abs(d10) > 0.9 ? 1.0 : 0.0;
            double d13 = Math.abs(d10) > 0.9 ? 0.0 : 1.0;
            double d14 = d13 * d11;
            double d15 = -d12 * d11;
            double d16 = d12 * d10 - d13 * d9;
            double d17 = Math.sqrt(d14 * d14 + d15 * d15 + d16 * d16);
            this.V[n4] = d14 / d17;
            this.p[n4] = d15 / d17;
            this.S[n4] = d16 / d17;
            this.hQ[n4] = d10 * this.S[n4] - d11 * this.p[n4];
            this.g[n4] = d11 * this.V[n4] - d9 * this.S[n4];
            this.h5[n4] = d9 * this.p[n4] - d10 * this.V[n4];
            this.B[n4] = w32.o(n4 + 3400) * Math.PI * 2.0;
            this.c[n4] = (1.0 + 0.9 * w32.o(n4 + 3600)) * (double)(w32.o(n4 + 3800) < 0.5 ? -1 : 1);
            this.X[n4] = 0.82 + 0.26 * w32.o(n4 + 4000);
            if (n4 < 100) {
                double var33_7 = 0.1 + 1.6 * w32.o(n4 + 4200);
                double var35_8 = (w32.o(n4 + 4400) - 0.5) * 0.3;
                this.R[n4] = 0.4 + 0.45 * (double)n4 / 100.0;
                this.q[n4] = d5 * var33_7 - d4 * var35_8;
                this.hn[n4] = d4 * var33_7 + d5 * var35_8;
                this.z[n4] = 0.2 + 0.15 * w32.o(n4 + 4600);
            } else if (n4 < 280) {
                double var33_7 = 0.4 + 1.6 * w32.o(n4 + 4200);
                double var35_8 = w32.o(n4 + 4400) * Math.PI * 2.0;
                this.R[n4] = 0.75 + 0.75 * (double)(n4 - 100) / 180.0;
                this.q[n4] = Math.cos(var35_8) * var33_7;
                this.hn[n4] = Math.sin(var35_8) * var33_7;
                this.z[n4] = 0.04;
            } else {
                this.R[n4] = 3.2;
            }
            this.s[n4] = 1.6 + 3.4 * w32.o(n4 + 4800);
            this.U[n4] = 0.5 + 2.4 * Math.pow(w32.o(n4 + 5000), 1.5);
            this.y[n4] = 1.3 + 1.0 * w32.o(n4 + 5200);
            this.hR[n4] = 0.2 + 0.7 * w32.o(n4 + 5400);
            this.o[n4] = 1.5 + 1.5 * w32.o(n4 + 5600);
            this.d[n4] = w32.o(n4 + 5800) * Math.PI * 2.0;
            this.H[n4] = w32.o(n4 + 6000) * Math.PI * 2.0;
            this.v[n4] = 1.4 + 2.2 * w32.o(n4 + 6200);
            this.G[n4] = n4 >= 280 ? 1.0 : w32.o(n4 + 6400) * 0.7;
        }
        n4 = 572;
        this.L = new double[n4];
        this.h1 = new double[n4];
        this.u = new double[n4];
        this.e = new double[n4];
        this.T = new double[n4];
        this.l = new double[n4];
        this.O = new double[n4];
        this.r = new byte[n4];
        for (n3 = 0; n3 < 430; ++n3) {
            d3 = 0.965 * Math.sqrt(((double)n3 + 0.5) / 430.0);
            d2 = (double)n3 * 2.399963229728653;
            this.J(Math.cos(d2) * d3, Math.sin(d2) * d3, wi.h(Math.cos(d2) * d3, Math.sin(d2) * d3) ? 0 : 1, n3 == 0 ? 0.2 : 0.2 + 0.05 * w32.o(n3 + 7000), 0.0, 0.0, w32.o(n3 + 7200));
        }
        for (n3 = 0; n3 < 70; ++n3) {
            d3 = ((double)n3 + 0.3 * w32.o(n3 + 7400)) * Math.PI * 2.0 / 70.0;
            d2 = 0.975 + 0.065 * w32.o(n3 + 7600);
            this.J(Math.cos(d3) * d2, Math.sin(d3) * d2, 2, 0.17 + 0.03 * w32.o(n3 + 7800), 0.0, 0.0, w32.o(n3 + 8000));
        }
        for (n3 = 0; n3 < 72; ++n3) {
            d3 = w32.o(n3 + 8200) * Math.PI * 2.0;
            d2 = 1.05 + 0.45 * Math.sqrt(w32.o(n3 + 8400));
            this.J(Math.cos(d3) * d2, Math.sin(d3) * d2, 3, 0.2 + 0.1 * w32.o(n3 + 8600), 0.22 * Math.pow(w32.o(n3 + 8800), 2.0), 0.6 * w32.o(n3 + 9000), w32.o(n3 + 9200));
        }
        Integer[] integerArray = new Integer[220];
        for (int i2 = 0; i2 < 220; ++i2) {
            integerArray[i2] = i2;
        }
        Arrays.sort(integerArray, Comparator.comparingDouble(n2 -> this.Z[n2]));
        gv2.c(w32.P.x, w32.P.z);
        gv2.B(w32.P.x, w32.P.z, 2.0);
        Integer[] integerArray2 = integerArray;
        int n6 = integerArray2.length;
        for (int i3 = 0; i3 < n6; ++i3) {
            int n7 = integerArray2[i3];
            gv2.c(w32.P.x + this.I[n7], w32.P.z + this.h4[n7]);
        }
        gv2.B(w32.P.x, w32.P.z, 4.75);
    }

    public int B() {
        return this.w;
    }

    public int T(int n2) {
        return this.r[n2];
    }

    public double h(int n2) {
        return this.Z[n2];
    }

    private void J(double d2, double d3, int n2, double d4, double d5, double d6, double d7) {
        int n3 = this.w++;
        this.L[n3] = d2;
        this.h1[n3] = d3;
        this.r[n3] = (byte)n2;
        this.e[n3] = d4;
        this.T[n3] = d5;
        this.l[n3] = d6;
        this.u[n3] = d7 * Math.PI * 2.0;
        this.O[n3] = this.D.o(n3 + 9400);
    }

    public static boolean h(double d2, double d3) {
        double d4 = d2 * d2 + (d3 - 0.5) * (d3 - 0.5);
        double d5 = d2 * d2 + (d3 + 0.5) * (d3 + 0.5);
        if (d4 <= 0.019600000000000003) {
            return true;
        }
        if (d5 <= 0.019600000000000003) {
            return false;
        }
        if (d4 <= 0.25) {
            return false;
        }
        if (d5 <= 0.25) {
            return true;
        }
        return d2 > 0.0;
    }

    public static w3.n c(w3 w32, int n2, double d2) {
        double d3 = Math.min(1.0, Math.sqrt(Math.max(0.0, d2) * 1.6));
        double d4 = d3 * Math.PI / 2.0;
        double d5 = w3.t(n2, w32.x) / 16.0 * 0.9375;
        double d6 = (24.0 - w3.V[n2][1]) / 16.0 * 0.9375;
        double d7 = d5 * Math.cos(d4) + d6 * Math.sin(d4);
        double d8 = -d5 * Math.sin(d4) + d6 * Math.cos(d4) + 0.24 * Math.sin(d4);
        double d9 = w32.P.y + (w32.j().z() - w32.P.y) * w3.N(d2 / 0.45);
        int n3 = (new int[]{4, 2, 0, 3, 5, 1})[n2];
        double d10 = w3.N((d2 - 0.4 - (double)n3 * 0.025) / 0.28);
        return new w3.n(new Vec3d(w32.P.x + d7 * Math.cos(w32.u), d9 + d8, w32.P.z + d7 * Math.sin(w32.u)), 0.0, 0.0, d4, 1.0, 1.0, d10, d3 >= 1.0);
    }

    public static double k(double d2, double d3, double d4, double d5) {
        double d6 = Math.clamp(d2 / d4, 0.0, 0.999);
        return d3 + d5 * (1.0 - Math.cbrt(1.0 - d6));
    }

    private static double Y(double d2, double d3, double d4) {
        double d5 = Math.clamp(d2 / d4, 0.0, 1.0);
        return d3 * (1.0 - (1.0 - d5) * (1.0 - d5) * (1.0 - d5));
    }

    public double E(double d2) {
        double d3 = 0.5 + 0.5 * w3.N((d2 - 0.45) / 1.05);
        return 1.15 * d3 * (1.0 - 0.24 * w3.N((d2 - 2.6500000000000004) / 0.55));
    }

    public Vec3d f(int n2, double d2) {
        double d3 = this.E(d2) * this.X[n2];
        double d4 = this.B[n2] + this.c[n2] * d2;
        double d5 = Math.cos(d4);
        double d6 = Math.sin(d4);
        double d7 = (this.V[n2] * d5 + this.hQ[n2] * d6) * d3;
        double d8 = (this.p[n2] * d5 + this.g[n2] * d6) * d3;
        double d9 = (this.S[n2] * d5 + this.h5[n2] * d6) * d3;
        double d10 = 0.55 * d2;
        double d11 = Math.cos(d10);
        double d12 = Math.sin(d10);
        return new Vec3d(d7 * d11 - d9 * d12, 1.45 + d8, d7 * d12 + d9 * d11);
    }

    public Vec3d B(int n2, double d2) {
        double d3;
        double d4;
        double d5;
        if (d2 < this.R[n2]) {
            return null;
        }
        if (d2 < 3.2) {
            Vec3d vec3d = this.f(n2, d2);
            double d6 = w3.N((d2 - this.R[n2]) / 0.55);
            if (d6 >= 1.0) {
                return vec3d;
            }
            double d7 = Math.sin(d6 * Math.PI);
            return new Vec3d(this.q[n2], this.z[n2], this.hn[n2]).lerp(vec3d, d6).add(-vec3d.z * d7 * 0.18, d7 * 0.35, vec3d.x * d7 * 0.18);
        }
        double d8 = d2 - 3.2;
        if (n2 < 280) {
            Vec3d vec3d2 = this.f(n2, 3.2);
            d5 = Math.hypot(vec3d2.x, vec3d2.z);
            d4 = Math.atan2(vec3d2.z, vec3d2.x);
            d3 = vec3d2.y;
        } else {
            d5 = 0.08;
            d4 = this.d[n2];
            d3 = 1.45 + (this.H[n2] / Math.PI - 1.0) * 0.3;
        }
        if (d8 >= this.y[n2] + 0.5) {
            return null;
        }
        double d9 = 1.0 - Math.exp(-d8 * 5.0);
        double d10 = w3.N((d8 - 0.45) / (this.y[n2] - 0.45));
        double d11 = d5 + (this.s[n2] - d5) * d9;
        double d12 = d3 + this.U[n2] * d9;
        double d13 = d11 + (this.hR[n2] - d11) * d10;
        double d14 = d12 + (0.04 - d12) * Math.pow(d10, 1.3);
        double d15 = Math.min(d8, this.y[n2]);
        double d16 = d4 + this.o[n2] * (d15 + 0.8 * d10 * d15);
        return new Vec3d(Math.cos(d16) * d13, d14, Math.sin(d16) * d13);
    }

    public static void K(Render3D render3D, w3 w32, double d2, int n2, int n3, double d3, boolean bl) {
        wi wi2 = w32.O();
        if (wi2 != null) {
            wi2.x(render3D, d2, n2, n3, d3, bl);
        }
    }

    private void x(Render3D render3D, double d2, int n2, int n3, double d3, boolean bl) {
        double d4;
        double d5;
        double d6;
        gv gv2 = this.D.j();
        Vec3d vec3d = new Vec3d(this.D.P.x, gv2.z(), this.D.P.z);
        Vec3d vec3d2 = vec3d.add(0.0, 1.45, 0.0);
        int n4 = ColorUtil.mix((int)n3, (int)-1, (double)0.55);
        double d7 = w3.c(d2, 0.0, 0.42) * d3;
        wi.V(render3D, this.D.P.add(0.0, 0.9, 0.0), 0.45 + d2 * 1.6, ColorUtil.fade((int)n4, (double)d7));
        wi.j(render3D, vec3d, d2, n4, d3);
        double d8 = w3.N((d2 - 1.0) / 0.35);
        double d9 = 1.0 - w3.N((d2 - 5.0) / 1.0);
        double d10 = 1.0 + 0.45 * w3.c(d2, 3.2, 3.9000000000000004);
        double d11 = d8 * d9 * d3 * (0.93 + 0.07 * Math.sin(d2 * 9.0));
        if (d11 > 0.001) {
            d6 = 44.0 * w3.N((d2 - 1.0) / 0.5);
            d5 = (0.16 + 0.1 * d9) * d10;
            Vec3d vec3d3 = vec3d.add(0.0, -0.1, 0.0);
            Vec3d vec3d4 = vec3d.add(0.0, Math.min(d6, 3.5), 0.0);
            Vec3d vec3d5 = vec3d.add(0.0, d6, 0.0);
            int n5 = ColorUtil.mix((int)n4, (int)n2, (double)0.35);
            double[] dArray = new double[]{8.0, 4.5, 2.2, 1.0};
            double[] dArray2 = new double[]{0.035, 0.09, 0.3, 1.0};
            int[] nArray = new int[]{n5, n4, n4, -1};
            for (int i2 = 0; i2 < dArray.length; ++i2) {
                double d12 = d5 * dArray[i2];
                double d13 = d11 * dArray2[i2];
                render3D.ribbon(vec3d3, vec3d4, d12, ColorUtil.fade((int)nArray[i2], (double)d13), ColorUtil.fade((int)nArray[i2], (double)(d13 * 0.9)));
                render3D.ribbon(vec3d4, vec3d5, d12, ColorUtil.fade((int)nArray[i2], (double)(d13 * 0.9)), ColorUtil.fade((int)nArray[i2], (double)0.0));
            }
            wi.V(render3D, vec3d.add(0.0, 0.08, 0.0), 0.7 * d10, ColorUtil.fade((int)n4, (double)(d11 * 0.55)));
        }
        if ((d6 = w3.N((d2 - 0.6) / 0.8) * (1.0 - w3.N((d2 - 3.2) / 0.15)) * d3) > 0.001) {
            d5 = w3.N((d2 - 2.6500000000000004) / 0.55);
            wi.V(render3D, vec3d2, this.E(d2) * 1.7, ColorUtil.fade((int)n2, (double)(d6 * (0.2 + 0.15 * d5))));
            wi.V(render3D, vec3d2, 0.4 + 0.25 * d5, ColorUtil.fade((int)-1, (double)(d6 * (0.35 + 0.45 * d5))));
        }
        d5 = w3.N((d2 - 1.3) / 0.6) * (1.0 - w3.N((d2 - 2.9000000000000004) / 0.3)) * d3;
        for (int i3 = 0; i3 < 10 && d5 > 0.001; ++i3) {
            double d14 = this.D.o(i3 + 9600) * Math.PI * 2.0 + d2 * 0.15;
            double d15 = -0.15 + 0.75 * this.D.o(i3 + 9700);
            double d16 = 4.0 + 3.0 * this.D.o(i3 + 9800);
            double d17 = 0.6 + 0.4 * Math.sin(d2 * 1.7 + (double)i3 * 2.1);
            Vec3d vec3d6 = vec3d2.add(Math.cos(d14) * Math.cos(d15) * d16, Math.sin(d15) * d16, Math.sin(d14) * Math.cos(d15) * d16);
            render3D.ribbon(vec3d2.x, vec3d2.y, vec3d2.z, vec3d6.x, vec3d6.y, vec3d6.z, 0.05, 0.45, ColorUtil.fade((int)n4, (double)(d5 * d17 * 0.3)), ColorUtil.fade((int)n4, (double)0.0));
        }
        double d18 = d2 - 3.2;
        if (d18 >= 0.0) {
            double d19 = w3.c(d18, 0.0, 0.55) * d3;
            wi.V(render3D, vec3d2, 1.1 + d18 * 2.4, ColorUtil.fade((int)-1, (double)d19));
            wi.V(render3D, vec3d.add(0.0, 0.1, 0.0), 1.6 + d18 * 3.0, ColorUtil.fade((int)n4, (double)(d19 * 0.8)));
            double d20 = w3.c(d18, 0.0, 0.85) * d3;
            for (int i4 = 0; i4 < 18 && d20 > 0.001; ++i4) {
                double d21 = ((double)i4 + 0.5 * this.D.o(i4 + 9900)) * Math.PI * 2.0 / 18.0;
                double d22 = 0.05 + 0.85 * this.D.o(i4 + 10000);
                double d23 = (5.0 + 4.0 * this.D.o(i4 + 10100)) * w3.N(d18 / 0.18);
                Vec3d vec3d7 = vec3d.add(0.0, 0.15, 0.0);
                Vec3d vec3d8 = vec3d7.add(Math.cos(d21) * Math.cos(d22) * d23, Math.sin(d22) * d23, Math.sin(d21) * Math.cos(d22) * d23);
                render3D.ribbon(vec3d7.x, vec3d7.y, vec3d7.z, vec3d8.x, vec3d8.y, vec3d8.z, 0.14, 0.03, ColorUtil.fade((int)-1, (double)(d20 * 0.7)), ColorUtil.fade((int)n4, (double)0.0));
            }
            wi.z(render3D, vec3d, d18 - 0.02, 16.0, 1.3, 1.4, n4, d3);
        }
        if ((d4 = w3.N((d2 - 4.300000000000001) / 1.0) * (1.0 - w3.N((d2 - 5.0 - 0.4) / 0.6))) > 0.001) {
            wi.N(render3D, vec3d.add(0.0, 0.05, 0.0), 0.7 + 0.35 * d4, ColorUtil.fade((int)n4, (double)(d4 * 0.8 * d3)));
        }
        double d24 = w3.N((d2 - 5.0) / 0.8) * (1.0 - w3.N((d2 - 6.9) / 1.0999999999999996));
        double d25 = this.A(d2);
        if (d24 > 0.001) {
            render3D.softRing(vec3d.x, vec3d.y + 0.05, vec3d.z, d25, 0.3, ColorUtil.fade((int)n4, (double)(d24 * 0.55 * d3)));
            wi.N(render3D, vec3d.add(0.0, 0.045, 0.0), d25 * 1.05, ColorUtil.fade((int)n4, (double)(d24 * 0.14 * d3)));
        }
        render3D.blend(bl ? ParticleEmitter.Blend.ADDITIVE : ParticleEmitter.Blend.ALPHA);
        if (!bl) {
            this.f(render3D, gv2, d2, n2, n3);
        }
        this.L(render3D, vec3d, d2, n2, n3, bl ? 0.35 * d3 : 1.0);
        this.c(render3D, gv2, vec3d, d2, n2, n3, bl ? 0.4 * d3 : 1.0, bl);
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
    }

    public double A(double d2) {
        double d3 = Math.clamp((d2 - 5.0) / 1.0, 0.0, 1.0);
        return 2.9 * (0.25 + 0.75 * (1.0 - (1.0 - d3) * (1.0 - d3) * (1.0 - d3)));
    }

    private void f(Render3D render3D, gv gv2, double d2, int n2, int n3) {
        for (int i2 = 0; i2 < 220; ++i2) {
            double d3;
            double d4;
            double d5;
            double d6;
            double d7 = w3.N((d2 - wi.k(this.Z[i2], 0.06, 13.0, 1.5)) / 0.3);
            if (d7 <= 0.0 || (d6 = w3.N((d2 - wi.k(this.Z[i2], 3.22, 16.0, 1.3)) / 0.4)) >= 1.0 || Double.isNaN(d5 = gv2.x(d4 = this.D.P.x + this.I[i2], d3 = this.D.P.z + this.h4[i2]))) continue;
            double d8 = this.I[i2] / this.Z[i2];
            double d9 = this.h4[i2] / this.Z[i2];
            double d10 = (1.0 - d7) * -0.7 + d6 * 1.1;
            double d11 = (1.0 - d7) * 0.4 + d6 * 0.6;
            double d12 = (1.0 - d7) * 0.9 + d6 * 1.4 + 0.08 * Math.sin(this.E[i2] * 3.0);
            int n4 = ColorUtil.mix((int)ColorUtil.mix((int)n2, (int)-2065764, (double)(this.f[i2] * 0.3)), (int)n3, (double)Math.max(0.0, this.f[i2] - 0.55));
            wi.k(render3D, d4 + d8 * d10, d5 + 0.03 + (double)i2 * 3.0E-4 + d11, d3 + d9 * d10, this.E[i2] + d6 * 2.0, d12, this.hw[i2] * Math.sqrt(d7), ColorUtil.fade((int)n4, (double)((1.0 - d6) * 0.97)));
        }
    }

    private void L(Render3D render3D, Vec3d vec3d, double d2, int n2, int n3, double d3) {
        int n4 = 340;
        for (int i2 = 0; i2 < n4; ++i2) {
            double d4;
            Vec3d vec3d2 = this.B(i2, d2);
            if (vec3d2 == null) continue;
            double d5 = Math.min(1.0, 0.55 + (d2 - this.R[i2]) * 1.6);
            double d6 = 1.0;
            if (d2 >= 3.2) {
                d4 = 3.2 + this.y[i2];
                d6 = 1.0 - w3.N((d2 - d4) / 0.5);
                if (i2 >= 280) {
                    d5 = Math.min(1.0, (d2 - 3.2) * 6.0);
                }
            }
            d4 = (i2 >= 280 ? 0.065 : 0.12) * d5;
            int n5 = ColorUtil.mix((int)n2, (int)(i2 >= 280 ? -1 : n3), (double)this.G[i2]);
            boolean bl = d2 >= 3.2 + this.y[i2];
            double d7 = bl ? 3.2 + this.y[i2] : d2;
            double d8 = this.d[i2] + d7 * this.v[i2];
            double d9 = this.H[i2] + d7 * this.v[i2] * 0.7;
            double d10 = d7 * this.v[i2] * 1.3;
            if (bl) {
                d9 = 0.0;
                d10 = 0.0;
            }
            double d11 = Math.cos(d9) * Math.cos(d8);
            double d12 = Math.sin(d9);
            double d13 = Math.cos(d9) * Math.sin(d8);
            double d14 = -Math.sin(d8);
            double d15 = Math.cos(d8);
            double d16 = d12 * d15;
            double d17 = d13 * d14 - d11 * d15;
            double d18 = -d12 * d14;
            double d19 = d14 * Math.cos(d10) + d16 * Math.sin(d10);
            double d20 = d17 * Math.sin(d10);
            double d21 = d15 * Math.cos(d10) + d18 * Math.sin(d10);
            if (bl) {
                d11 = Math.cos(d8);
                d12 = 0.0;
                d13 = Math.sin(d8);
                d19 = -Math.sin(d8);
                d20 = 0.0;
                d21 = Math.cos(d8);
            }
            double d22 = d4 * 1.15;
            double d23 = d4 * 0.85;
            render3D.orientedParticle(vec3d.x + vec3d2.x, vec3d.y + vec3d2.y, vec3d.z + vec3d2.z, d19 * d23, d20 * d23, d21 * d23, d11 * d22, d12 * d22, d13 * d22, ColorUtil.fade((int)n5, (double)(d6 * d3)), ParticleEngine.Style.Petal);
        }
    }

    private void c(Render3D render3D, gv gv2, Vec3d vec3d, double d2, int n2, int n3, double d3, boolean bl) {
        if (d2 < 5.0) {
            return;
        }
        double d4 = this.A(d2);
        double d5 = this.D.u + 0.3 * (d2 - 5.0);
        double d6 = Math.cos(d5);
        double d7 = Math.sin(d5);
        int n4 = ColorUtil.mix((int)n3, (int)-1, (double)0.7);
        for (int i2 = 0; i2 < this.w; ++i2) {
            double d8;
            double d9;
            double d10;
            byte by = this.r[i2];
            if (bl && (by == 1 || by == 3) || (d10 = w3.N((d2 - 5.0 - 0.5 * Math.min(d9 = Math.hypot(this.L[i2], this.h1[i2]), 1.2) - 0.08 * this.O[i2]) / 0.35)) <= 0.0 || (d8 = w3.N((d2 - 6.9 - 0.3 * this.O[i2]) / 0.8)) >= 1.0) continue;
            double d11 = this.L[i2] * d4;
            double d12 = this.h1[i2] * d4;
            double d13 = d11 * d6 - d12 * d7;
            double d14 = d11 * d7 + d12 * d6;
            double d15 = 1.0 + d8 * 0.5 / Math.max(0.3, d9 * d4);
            double d16 = gv2.x(vec3d.x + (d13 *= d15), vec3d.z + (d14 *= d15));
            if (Double.isNaN(d16)) continue;
            double d17 = by == 3 ? 0.025 * Math.sin(d2 * 2.0 + this.u[i2] * 4.0) * d10 : 0.0;
            double d18 = d16 + 0.035 + (double)by * 0.004 + (double)(i2 % 7) * 6.0E-4 + this.T[i2] * d10 + d17 + d8 * 0.35;
            double d19 = this.e[i2] * Math.max(0.6, d4 / 2.9) * Math.sqrt(d10);
            double d20 = (1.0 - d8) * d10;
            int n5 = switch (by) {
                case 0, 2 -> ColorUtil.fade((int)n4, (double)(d20 * d3));
                case 1 -> ColorUtil.fade((int)-14018528, (double)(d20 * 0.28));
                default -> ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)n3, (double)(this.O[i2] * 0.5)), (double)(d20 * d3));
            };
            wi.k(render3D, vec3d.x + d13, d18, vec3d.z + d14, this.u[i2] + d5, this.l[i2] + d8 * 0.8, d19, n5);
        }
    }

    private static void k(Render3D render3D, double d2, double d3, double d4, double d5, double d6, double d7, int n2) {
        if (n2 >>> 24 == 0 || d7 <= 0.001) {
            return;
        }
        double d8 = Math.cos(d5);
        double d9 = Math.sin(d5);
        double d10 = Math.cos(d6);
        double d11 = Math.sin(d6);
        double d12 = d7;
        double d13 = d7 * 0.74;
        render3D.orientedParticle(d2, d3 + d11 * d12 * 0.5, d4, -d9 * d13, 0.0, d8 * d13, d8 * d10 * d12, d11 * d12, d9 * d10 * d12, n2, ParticleEngine.Style.Petal);
    }

    private static void V(Render3D render3D, Vec3d vec3d, double d2, int n2) {
        if (n2 >>> 24 > 0) {
            render3D.particle(vec3d.x, vec3d.y, vec3d.z, d2, 0.0, n2, ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
        }
    }

    public static double R(double d2) {
        if (d2 < 0.06 || d2 >= 3.2) {
            return 0.0;
        }
        if (d2 < 2.1) {
            return wi.Y(d2 - 0.06, 13.0, 1.5);
        }
        double d3 = (d2 - 2.1) / 1.1;
        return 13.0 * (1.0 - d3 * d3);
    }

    private static void j(Render3D render3D, Vec3d vec3d, double d2, int n2, double d3) {
        double d4 = wi.R(d2);
        if (d4 < 0.05) {
            return;
        }
        double d5 = d2 < 1.6 ? 1.0 - 0.55 * w3.N((d2 - 0.06) / 1.5) : (d2 < 2.1 ? 0.45 + 0.08 * Math.sin((d2 - 1.6) * 4.0) : 0.45 + 0.55 * w3.N((d2 - 2.1) / 1.1));
        render3D.softRing(vec3d.x, vec3d.y + 0.06, vec3d.z, d4, 0.6 + d4 * 0.06, ColorUtil.fade((int)n2, (double)((d5 *= d3) * 0.85)));
        wi.b(render3D, vec3d, d4, 0.95, ColorUtil.fade((int)n2, (double)(d5 * 0.6)));
    }

    static void z(Render3D render3D, Vec3d vec3d, double d2, double d3, double d4, double d5, int n2, double d6) {
        if (d2 < 0.0 || d2 > d5) {
            return;
        }
        double d7 = wi.Y(d2, d3, d4);
        double d8 = Math.pow(1.0 - d2 / d5, 1.5) * d6;
        if (d7 < 0.05 || d8 < 0.001) {
            return;
        }
        render3D.softRing(vec3d.x, vec3d.y + 0.06, vec3d.z, d7, 0.6 + d7 * 0.06, ColorUtil.fade((int)n2, (double)(d8 * 0.85)));
        wi.b(render3D, vec3d, d7, 0.95 * (1.0 - d2 / d5 * 0.5), ColorUtil.fade((int)n2, (double)(d8 * 0.6)));
    }

    static void b(Render3D render3D, Vec3d vec3d, double d2, double d3, int n2) {
        int n3 = n2 & 0xFFFFFF;
        int n4 = 72;
        double d4 = vec3d.y - 0.35;
        double d5 = vec3d.y + 0.08;
        double d6 = vec3d.y + d3;
        for (int i2 = 0; i2 < n4; ++i2) {
            double d7 = (double)i2 * Math.PI * 2.0 / (double)n4;
            double d8 = (double)(i2 + 1) * Math.PI * 2.0 / (double)n4;
            double d9 = vec3d.x + Math.cos(d7) * d2;
            double d10 = vec3d.z + Math.sin(d7) * d2;
            double d11 = vec3d.x + Math.cos(d8) * d2;
            double d12 = vec3d.z + Math.sin(d8) * d2;
            render3D.vertex(d9, d4, d10, n3);
            render3D.vertex(d11, d4, d12, n3);
            render3D.vertex(d11, d5, d12, n2);
            render3D.vertex(d9, d5, d10, n2);
            render3D.vertex(d9, d5, d10, n2);
            render3D.vertex(d11, d5, d12, n2);
            render3D.vertex(d11, d6, d12, n3);
            render3D.vertex(d9, d6, d10, n3);
        }
    }

    static void N(Render3D render3D, Vec3d vec3d, double d2, int n2) {
        if (n2 >>> 24 == 0 || d2 <= 0.001) {
            return;
        }
        int n3 = n2 & 0xFFFFFF;
        int n4 = 40;
        for (int i2 = 0; i2 < n4; ++i2) {
            double d3 = (double)i2 * Math.PI * 2.0 / (double)n4;
            double d4 = (double)(i2 + 1) * Math.PI * 2.0 / (double)n4;
            render3D.vertex(vec3d.x, vec3d.y, vec3d.z, n2);
            render3D.vertex(vec3d.x + Math.cos(d3) * d2, vec3d.y, vec3d.z + Math.sin(d3) * d2, n3);
            render3D.vertex(vec3d.x + Math.cos(d4) * d2, vec3d.y, vec3d.z + Math.sin(d4) * d2, n3);
            render3D.vertex(vec3d.x, vec3d.y, vec3d.z, n2);
        }
    }
}

