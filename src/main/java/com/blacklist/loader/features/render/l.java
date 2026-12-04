/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.ParticleEngine$Style
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.ShardMesh
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gv;
import com.blacklist.loader.features.render.w3;
import com.blacklist.loader.features.render.wi;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.ShardMesh;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class l {
    public static final double q = 0.16;
    public static final double U = 0.95;
    public static final double z = 1.32;
    public static final double i = 2.7;
    public static final double s = 4.6;
    public static final int J = 48;
    public static final int V = 14;
    public static final int Y = 40;
    public static final int P = 8;
    public static final int E = 40;
    public static final int f = 102;
    static final double F = 0.12;
    static final double d = 9.8;
    private static final double[][] K = new double[][]{{4.0, 4.0, 4.0}, {4.0, 6.0, 2.0}, {2.0, 6.0, 2.0}, {2.0, 6.0, 2.0}, {2.0, 6.0, 2.0}, {2.0, 6.0, 2.0}};
    private static final int[] S = new int[]{6, 9, 5, 5, 5, 5};
    private static final int[][] C = new int[][]{{1, 1}, {1, -1}, {4, 1}, {5, 1}, {2, 1}, {3, -1}, {0, 1}, {5, -1}};
    private final w3 H;
    private final int[] b = new int[102];
    private final double[] n = new double[102];
    private final double[] v = new double[102];
    private final double[] L = new double[102];
    private final double[] w = new double[102];
    private final double[] r = new double[102];
    private final double[] N = new double[102];
    private final double[] Q = new double[102];
    private final double[] k = new double[102];
    private final double[] X = new double[102];
    private final double[] M = new double[102];
    private final double[] x = new double[102];
    private final double[] T = new double[102];
    private final double[] R = new double[102];
    private final double[] h = new double[102];
    private final double[] D = new double[102];
    private final Quaternionf p = new Quaternionf();
    private final Vector3f a = new Vector3f();

    l(w3 w32, gv gv2) {
        this.H = w32;
        int n2 = 0;
        for (int n3 : S) {
            n2 += n3;
        }
        for (int i2 = 0; i2 < 102; ++i2) {
            this.Q[i2] = 0.09 + 0.11 * w32.o(i2 + 11000);
            this.x[i2] = (w32.o(i2 + 11200) - 0.5) * 9.0;
            this.T[i2] = (w32.o(i2 + 11400) - 0.5) * 11.0;
            this.R[i2] = (w32.o(i2 + 11600) - 0.5) * 7.0;
            this.X[i2] = 1.2 + 1.4 * w32.o(i2 + 11800);
            this.M[i2] = 1.0 + 2.0 * w32.o(i2 + 12000);
            this.h[i2] = w32.o(i2 + 12200);
            this.D[i2] = w32.o(i2 + 12400);
            if (i2 < 48) {
                int n4 = 0;
                for (int var5_6 = (int)(w32.o(i2 + 12600) * (double)n2); var5_6 >= S[n4]; var5_6 -= S[n4++]) {
                }
                this.b[i2] = n4;
                double[] dArray = K[n4];
                double var8_13 = n4 >= 2 && n4 <= 3 && w32.x ? 1.5 : dArray[0];
                int n5 = (int)(w32.o(i2 + 12800) * (double)(n4 == 0 ? 5 : 4));
                double d2 = w32.o(i2 + 13000) * 2.0 - 1.0;
                double d3 = w32.o(i2 + 13200) * 2.0 - 1.0;
                double d4 = 0.5;
                switch (n5) {
                    case 0: {
                        this.n[i2] = var8_13 + d4;
                        this.v[i2] = d3 * dArray[1];
                        this.L[i2] = d2 * dArray[2];
                        this.w[i2] = 1.0;
                        break;
                    }
                    case 1: {
                        this.n[i2] = -var8_13 - d4;
                        this.v[i2] = d3 * dArray[1];
                        this.L[i2] = d2 * dArray[2];
                        this.w[i2] = -1.0;
                        break;
                    }
                    case 2: {
                        this.L[i2] = dArray[2] + d4;
                        this.v[i2] = d3 * dArray[1];
                        this.n[i2] = d2 * var8_13;
                        this.N[i2] = 1.0;
                        break;
                    }
                    case 3: {
                        this.L[i2] = -dArray[2] - d4;
                        this.v[i2] = d3 * dArray[1];
                        this.n[i2] = d2 * var8_13;
                        this.N[i2] = -1.0;
                        break;
                    }
                    default: {
                        this.v[i2] = -dArray[1] - d4;
                        this.n[i2] = d2 * var8_13;
                        this.L[i2] = d3 * dArray[2];
                        this.r[i2] = -1.0;
                        break;
                    }
                }
            } else if (i2 < 62) {
                int var5_6 = i2 - 48;
                double d5 = ((double)var5_6 + 0.5 * w32.o(i2 + 13400)) * Math.PI * 2.0 / 14.0;
                double var8_13 = 0.45 + 0.6 * w32.o(i2 + 13600);
                this.b[i2] = -1;
                this.n[i2] = Math.cos(d5) * var8_13;
                this.L[i2] = Math.sin(d5) * var8_13;
                this.w[i2] = Math.cos(d5) * 0.55;
                this.r[i2] = 1.0;
                this.N[i2] = Math.sin(d5) * 0.55;
                this.Q[i2] = 0.12 + 0.18 * w32.o(i2 + 13800);
                int n6 = i2;
                this.X[n6] = this.X[n6] * 0.6;
                int n7 = i2;
                this.M[n7] = this.M[n7] * 0.55;
            } else {
                this.b[i2] = -2;
                double d6 = w32.o(i2 + 13400) * Math.PI * 2.0;
                double d7 = 0.25 * Math.sqrt(w32.o(i2 + 13600));
                this.n[i2] = Math.cos(d6) * d7;
                this.L[i2] = Math.sin(d6) * d7;
                this.v[i2] = 0.1 + 1.7 * w32.o(i2 + 13800);
                this.Q[i2] = 0.05 + 0.07 * w32.o(i2 + 11000);
            }
            this.k[i2] = this.b[i2] == -1 ? 0.05 + 0.45 * Math.hypot(this.n[i2], this.L[i2]) / 1.05 : 0.06 + 0.7 * Math.clamp(this.t(i2) / 1.9, 0.0, 1.0) + 0.08 * this.h[i2];
        }
        gv2.c(w32.P.x, w32.P.z);
        gv2.B(w32.P.x, w32.P.z, 4.0);
    }

    private double t(int n2) {
        if (this.b[n2] < 0) {
            return this.v[n2];
        }
        return (24.0 - w3.V[this.b[n2]][1] - this.v[n2]) / 16.0 * 0.9375;
    }

    private static double r(double d2) {
        return 0.12 * w3.N(d2 / 0.16);
    }

    private static double m(int n2, double d2) {
        double d3 = w3.N(d2 / 0.16) * 0.22;
        return n2 == 2 ? -d3 : (n2 == 3 ? d3 : 0.0);
    }

    private static double Q(double d2) {
        return 0.016 * Math.sin(d2 * 70.0) * w3.N((d2 - 0.95) / 0.25) * (1.0 - w3.N((d2 - 1.32 + 0.07) / 0.07));
    }

    public static w3.n d(w3 w32, int n2, double d2) {
        d2 = Math.min(d2, 1.32);
        double d3 = l.r(d2);
        double d4 = w3.t(n2, w32.x) / 16.0 * 0.9375;
        double d5 = (24.0 - w3.V[n2][1]) / 16.0 * 0.9375;
        double d6 = Math.cos(w32.u);
        double d7 = Math.sin(w32.u);
        double d8 = d5 * Math.sin(d3);
        Vec3d vec3d = w32.P.add(d4 * d6 + d8 * d7, d5 * Math.cos(d3), d4 * d7 - d8 * d6);
        return new w3.n(vec3d, d3, l.Q(d2), l.m(n2, d2), 1.0, 1.0, 0.0, false);
    }

    static double a() {
        return 0.12;
    }

    static double u(int n2) {
        return n2 == 2 ? -0.22 : (n2 == 3 ? 0.22 : 0.0);
    }

    static Vec3d r(w3 w32, int n2) {
        double d2 = (double)n2 * Math.PI * 2.0 / 6.0 + w32.o(n2 + 14000) * 0.8;
        double d3 = 0.9 + 0.7 * w32.o(n2 + 14200);
        return new Vec3d(Math.cos(d2) * d3, 0.5 + 0.8 * w32.o(n2 + 14400), Math.sin(d2) * d3);
    }

    private Vec3d Z(int n2, double d2, Vector3f vector3f) {
        if (this.b[n2] == -1) {
            vector3f.set(this.w[n2], this.r[n2], this.N[n2]).normalize();
            return new Vec3d(this.H.P.x + this.n[n2], this.H.j().z() + 0.02, this.H.P.z + this.L[n2]);
        }
        if (this.b[n2] == -2) {
            vector3f.set(0.0f, 1.0f, 0.0f);
            return this.H.P.add(this.n[n2], this.v[n2], this.L[n2]);
        }
        w3.n n3 = l.d(this.H, this.b[n2], d2);
        this.p.identity().rotateY((float)(Math.PI - this.H.u)).rotateXYZ((float)n3.v(), (float)n3.y(), (float)n3.L());
        double d3 = 0.05859375;
        this.p.transform(this.a.set((float)(-this.n[n2] * d3), (float)(-this.v[n2] * d3), (float)(this.L[n2] * d3)));
        this.p.transform(vector3f.set((float)(-this.w[n2]), (float)(-this.r[n2]), (float)this.N[n2]));
        return n3.W().add(this.a.x, this.a.y, this.a.z);
    }

    private static double R(Vector3f vector3f) {
        return Math.acos(Math.clamp(vector3f.y, -1.0f, 1.0f));
    }

    private static double m(Vector3f vector3f) {
        return Math.atan2(vector3f.x, vector3f.z);
    }

    public t g(int n2, double d2) {
        double d3;
        Vec3d vec3d;
        double d4;
        Vector3f vector3f = new Vector3f();
        double d5 = 1.0 - w3.N((d2 - 3.45 - 0.45 * this.D[n2]) / 0.6);
        if (d2 < 1.32) {
            double d6;
            double d7 = d6 = this.b[n2] == -2 ? 0.0 : w3.N((d2 - this.k[n2]) / 0.28);
            if (d6 <= 0.0) {
                return null;
            }
            Vec3d vec3d2 = this.Z(n2, d2, vector3f);
            double d8 = l.m(vector3f) + (this.h[n2] - 0.5) * 0.7;
            double d9 = l.R(vector3f) + (this.D[n2] - 0.5) * 0.6;
            double d10 = this.Q[n2] * d6;
            return new t(vec3d2.add((double)vector3f.x * d10 * 0.35, (double)vector3f.y * d10 * 0.35, (double)vector3f.z * d10 * 0.35), d8, d9, (this.h[n2] - 0.5) * 0.4, d10, 1.0, false);
        }
        Vec3d vec3d3 = this.Z(n2, 1.32, vector3f);
        if (this.b[n2] != -2) {
            vec3d3 = vec3d3.add((double)vector3f.x * this.Q[n2] * 0.35, (double)vector3f.y * this.Q[n2] * 0.35, (double)vector3f.z * this.Q[n2] * 0.35);
        }
        double d11 = l.m(vector3f) + (this.h[n2] - 0.5) * 0.7;
        double d12 = l.R(vector3f) + (this.D[n2] - 0.5) * 0.6;
        double d13 = (this.h[n2] - 0.5) * 0.4;
        double d14 = vec3d3.x - this.H.P.x;
        double d15 = vec3d3.z - this.H.P.z;
        double d16 = Math.hypot(d14, d15);
        if (d16 < 1.0E-4) {
            d4 = this.h[n2] * Math.PI * 2.0;
            d14 = Math.cos(d4);
            d15 = Math.sin(d4);
            d16 = 1.0;
        }
        d4 = (this.D[n2] - 0.5) * 1.2;
        double d17 = d14 / d16 * this.X[n2] - d15 / d16 * d4;
        double d18 = d15 / d16 * this.X[n2] + d14 / d16 * d4;
        double d19 = this.M[n2];
        double d20 = this.b[n2] == -2 ? this.Q[n2] * Math.min(1.0, (d2 - 1.32) * 8.0) : this.Q[n2];
        double d21 = 1.5707963267948966;
        double d22 = ShardMesh.supportHeight((double)d20, (double)d21, (double)0.0);
        double d23 = this.H.j().z();
        double d24 = l.V(vec3d3.y, d19, d23 + d22);
        for (int i2 = 0; i2 < 2; ++i2) {
            double d25 = this.H.j().x(vec3d3.x + d17 * d24, vec3d3.z + d18 * d24);
            d23 = Double.isNaN(d25) ? this.H.j().z() - 4.5 : d25;
            d24 = l.V(vec3d3.y, d19, d23 + d22);
        }
        double d26 = d2 - 1.32;
        double d27 = 0.28 * Math.abs(d19 - 9.8 * d24);
        double d28 = 2.0 * d27 / 9.8;
        double d29 = Math.min(d26, d24);
        double d30 = 0.0;
        if (d26 < d24) {
            vec3d = vec3d3.add(d17 * d26, d19 * d26 - 4.9 * d26 * d26, d18 * d26);
        } else if (d26 < d24 + d28) {
            d3 = d26 - d24;
            vec3d = new Vec3d(vec3d3.x + d17 * (d24 + 0.45 * d3), d23 + d22 + d27 * d3 - 4.9 * d3 * d3, vec3d3.z + d18 * (d24 + 0.45 * d3));
            d30 = w3.N(d3 / d28);
        } else {
            vec3d = new Vec3d(vec3d3.x + d17 * (d24 + 0.45 * d28), d23 + d22, vec3d3.z + d18 * (d24 + 0.45 * d28));
            d30 = 1.0;
        }
        d3 = d11 + this.x[n2] * d29;
        double d31 = d12 + this.T[n2] * d29;
        double d32 = d13 + this.R[n2] * d29;
        double d33 = (double)Math.round((d31 - d21) / Math.PI) * Math.PI + d21;
        double d34 = (double)Math.round(d32 / Math.PI) * Math.PI;
        d31 += (d33 - d31) * d30;
        d32 += (d34 - d32) * d30;
        if (d30 > 0.0) {
            vec3d = vec3d.add(0.0, (ShardMesh.supportHeight((double)d20, (double)d33, (double)d34) - d22) * d30, 0.0);
        }
        return new t(vec3d, d3, d31, d32, d20, d5, d30 >= 1.0);
    }

    static double V(double d2, double d3, double d4) {
        double d5 = Math.max(0.0, d2 - d4);
        return (d3 + Math.sqrt(d3 * d3 + 19.6 * d5)) / 9.8;
    }

    public static void m(Render3D render3D, w3 w32, double d2, int n2, int n3, double d3, boolean bl) {
        l l5 = w32.c();
        if (l5 != null) {
            l5.z(render3D, d2, n2, n3, d3, bl);
        }
    }

    private void z(Render3D render3D, double d2, int n2, int n3, double d3, boolean bl) {
        t t2;
        int n4;
        double d4;
        Vec3d vec3d = new Vec3d(this.H.P.x, this.H.j().z(), this.H.P.z);
        int n5 = ColorUtil.mix((int)n2, (int)n3, (double)0.45);
        int n6 = ColorUtil.mix((int)n3, (int)-1, (double)0.5);
        double d5 = w3.c(d2, 0.0, 0.35) * d3;
        l.q(render3D, this.H.P.add(0.0, 1.15, 0.0), 0.35 + d2 * 0.9, ColorUtil.fade((int)n6, (double)(d5 * 0.8)));
        double d6 = w3.N((d2 - 0.05) / 0.7);
        double d7 = 1.0 - w3.N((d2 - 1.32 - 0.4) / 2.4);
        double d8 = d6 * d7 * d3;
        if (d8 > 0.001) {
            wi.N(render3D, vec3d.add(0.0, 0.04, 0.0), 0.3 + 1.25 * d6, ColorUtil.fade((int)n2, (double)(d8 * 0.32)));
            render3D.softRing(vec3d.x, vec3d.y + 0.045, vec3d.z, 0.3 + 1.25 * d6, 0.12, ColorUtil.fade((int)n6, (double)(d8 * 0.6)));
        }
        double d9 = w3.N((d2 - 0.95) / 0.29000000000000004);
        double d10 = w3.c(d2, 0.95, 1.37) * d3;
        if (d10 > 0.001) {
            for (int i2 = 0; i2 < 8; ++i2) {
                this.P(render3D, i2, Math.min(d2, 1.32), d9, ColorUtil.fade((int)n6, (double)d10));
            }
        }
        double d11 = w3.c(d2, 0.9700000000000001, 1.3800000000000001) * d3;
        l.q(render3D, this.H.P.add(0.0, 1.05, 0.0), 0.25 + 0.5 * w3.N((d2 - 1.32 + 0.35) / 0.35), ColorUtil.fade((int)n6, (double)(d11 * 0.7)));
        double d12 = d2 - 1.32;
        if (d12 >= 0.0) {
            double d13 = w3.c(d12, 0.0, 0.5) * d3;
            l.q(render3D, this.H.P.add(0.0, 1.0, 0.0), 1.0 + d12 * 2.2, ColorUtil.fade((int)n6, (double)d13));
            if (d12 < 0.7) {
                render3D.softRing(vec3d.x, vec3d.y + 0.06, vec3d.z, 0.3 + 3.4 * (1.0 - Math.pow(1.0 - d12 / 0.7, 3.0)), 0.3, ColorUtil.fade((int)n6, (double)(Math.pow(1.0 - d12 / 0.7, 1.4) * d3)));
            }
            if (d12 < 1.3) {
                wi.b(render3D, vec3d, 0.3 + 2.6 * (1.0 - Math.pow(1.0 - d12 / 1.3, 3.0)), 0.5, ColorUtil.fade((int)n2, (double)((1.0 - d12 / 1.3) * 0.35 * d3)));
            }
            d4 = w3.c(d12, 0.0, 2.3) * d3;
            for (int i3 = 0; i3 < 40 && d4 > 0.001; ++i3) {
                double d14 = this.H.o(i3 + 15000) * Math.PI * 2.0;
                double d15 = 0.2 + 1.6 * this.H.o(i3 + 15200) * (1.0 - Math.exp(-d12 * 2.5));
                double d16 = 0.2 + 1.7 * this.H.o(i3 + 15400) + d12 * (0.5 - 0.45 * d12) * (1.0 + this.H.o(i3 + 15600));
                double d17 = 0.45 + 0.55 * Math.pow(Math.max(0.0, Math.sin(d2 * 6.0 + (double)i3 * 1.9)), 4.0);
                render3D.sprite(this.H.P.x + Math.cos(d14) * d15, this.H.P.y + Math.max(0.05, d16), this.H.P.z + Math.sin(d14) * d15, 0.022 + 0.02 * this.H.o(i3 + 15800), d14 + d2, ColorUtil.fade((int)n6, (double)(d4 * d17)));
            }
        }
        render3D.blend(bl ? ParticleEmitter.Blend.ADDITIVE : ParticleEmitter.Blend.ALPHA);
        for (n4 = 0; n4 < 102; ++n4) {
            t2 = this.g(n4, d2);
            if (t2 == null || t2.K() <= 0.001 || t2.size() <= 0.001) continue;
            d4 = t2.K() * (bl ? 0.3 * d3 : 0.82);
            render3D.shard(t2.f().x, t2.f().y, t2.f().z, t2.size(), t2.s(), t2.l(), t2.z(), ColorUtil.fade((int)(bl ? n6 : n5), (double)d4));
        }
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        if (d12 > 0.3) {
            for (n4 = 0; n4 < 102; n4 += 3) {
                t2 = this.g(n4, d2);
                if (t2 == null || !t2.Q() || !((d4 = Math.pow(Math.max(0.0, Math.sin(d2 * 4.5 + (double)n4 * 1.7)), 12.0) * t2.K() * d3) > 0.02)) continue;
                render3D.sprite(t2.f().x, t2.f().y + 0.04, t2.f().z, 0.07, d2, ColorUtil.fade((int)-1, (double)d4));
            }
        }
    }

    private void P(Render3D render3D, int n2, double d2, double d3, int n3) {
        double d4;
        int n4 = C[n2][0];
        int n5 = C[n2][1];
        w3.n n6 = l.d(this.H, n4, d2);
        this.p.identity().rotateY((float)(Math.PI - this.H.u)).rotateXYZ((float)n6.v(), (float)n6.y(), (float)n6.L());
        double[] dArray = K[n4];
        double d5 = 0.05859375;
        double d6 = (dArray[2] + 0.7) * (double)n5;
        double d7 = (this.H.o(n2 + 16000) - 0.5) * dArray[0];
        double d8 = (this.H.o(n2 + 16200) - 0.5) * dArray[1] * 0.6;
        int n7 = 5;
        Vec3d vec3d = null;
        for (int i2 = 0; i2 <= n7 && !((d4 = (double)i2 / (double)n7) > d3 + 1.0E-9); ++i2) {
            double d9 = d7 + (this.H.o(n2 * 8 + i2 + 16400) - 0.5) * dArray[0] * 0.9;
            double d10 = d8 + (d4 - 0.5) * dArray[1] * 1.6 * (double)(this.H.o(n2 + 16600) < 0.5 ? 1 : -1);
            this.p.transform(this.a.set((float)(-Math.clamp(d9, -dArray[0], dArray[0]) * d5), (float)(-Math.clamp(d10, -dArray[1], dArray[1]) * d5), (float)(d6 * d5)));
            Vec3d vec3d2 = n6.W().add(this.a.x, this.a.y, this.a.z);
            if (vec3d != null) {
                render3D.ribbon(vec3d, vec3d2, 0.028, n3, n3);
            }
            vec3d = vec3d2;
        }
    }

    private static void q(Render3D render3D, Vec3d vec3d, double d2, int n2) {
        if (n2 >>> 24 > 0) {
            render3D.particle(vec3d.x, vec3d.y, vec3d.z, d2, 0.0, n2, ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
        }
    }

    public static final class t {
        private final Vec3d a;
        private final double W;
        private final double d;
        private final double S;
        private final double C;
        private final double E;
        private final boolean w;

        public t(Vec3d vec3d, double d2, double d3, double d4, double d5, double d6, boolean bl) {
            this.a = vec3d;
            this.W = d2;
            this.d = d3;
            this.S = d4;
            this.C = d5;
            this.E = d6;
            this.w = bl;
        }




        public Vec3d f() {
            return this.a;
        }

        public double s() {
            return this.W;
        }

        public double l() {
            return this.d;
        }

        public double z() {
            return this.S;
        }

        public double size() {
            return this.C;
        }

        public double K() {
            return this.E;
        }

        public boolean Q() {
            return this.w;
        }
    }
}

