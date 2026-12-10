/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderProfiler
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.wx;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.HashMap;
import java.util.Random;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Vec3d;

public final class rw {
    public static final int u = 3200;
    public static final int g = 8192;
    public static final int N = 128;
    private final double[] L = new double[3200];
    private final double[] x = new double[3200];
    private final double[] U = new double[3200];
    private final double[] t = new double[3200];
    private final double[] k = new double[3200];
    private final double[] P = new double[3200];
    private final double[] f = new double[3200];
    private final double[] F = new double[3200];
    private final double[] W = new double[3200];
    private final double[] m = new double[3200];
    private final double[] d = new double[3200];
    private final double[] M = new double[3200];
    private final double[] I = new double[3200];
    private final int[] a = new int[3200];
    private final HashMap<Long, r> w = new HashMap();
    private final Random h = new Random(1397641047L);
    private Vec3d X;
    private q Z;
    private int i;
    private int Y;
    private int j;
    private long b;
    private final double[] V = new double[3200];

    public void clear() {
        this.X = null;
        this.Z = null;
        this.j = 0;
        this.Y = 0;
        this.i = 0;
        this.b = 0L;
        this.w.clear();
        this.h.setSeed(1397641047L);
    }

    public int g() {
        return this.i;
    }

    public int z() {
        return this.Y;
    }

    public int Q() {
        return this.w.size();
    }

    public static long I(int n2, int n3) {
        return (long)n2 << 32 ^ (long)n3 & 0xFFFFFFFFL;
    }

    private void c(int n2, Vec3d vec3d, boolean bl) {
        double d2 = this.h.nextDouble() * Math.PI * 2.0;
        double d3 = Math.sqrt(this.h.nextDouble()) * this.Z.e();
        this.L[n2] = vec3d.x + Math.cos(d2) * d3;
        this.U[n2] = vec3d.z + Math.sin(d2) * d3;
        this.x[n2] = vec3d.y + (bl ? this.h.nextDouble() * 24.0 - 6.0 : 16.0 + this.h.nextDouble() * 2.0);
        this.f[n2] = this.h.nextDouble() * Math.PI * 2.0;
        this.F[n2] = 0.8 + this.h.nextDouble() * 1.6;
        this.W[n2] = 0.018 + Math.pow(this.h.nextDouble(), 3.0) * 0.065;
        this.t[n2] = this.L[n2];
        this.k[n2] = this.x[n2];
        this.P[n2] = this.U[n2];
    }

    public void t(Vec3d vec3d, q q2, z z2) {
        int n2;
        if (this.X == null || vec3d.squaredDistanceTo(this.X) > q2.e() * q2.e() || this.Z == null || this.Z.e() != q2.e()) {
            this.clear();
        }
        this.Z = q2;
        this.X = vec3d;
        ++this.b;
        this.Y = 0;
        int n3 = this.Z.O();
        int n4 = this.i;
        this.i = n3;
        for (int i2 = n4; i2 < this.i; ++i2) {
            this.c(i2, vec3d, true);
        }
        double d2 = (double)this.b * 0.05;
        double d3 = 0.65 + 0.35 * Math.sin(d2 * 0.43);
        for (n2 = 0; n2 < this.i; ++n2) {
            this.t[n2] = this.L[n2];
            this.k[n2] = this.x[n2];
            this.P[n2] = this.U[n2];
            int n5 = n2;
            this.L[n5] = this.L[n5] + 0.05 * (this.Z.Z() * 2.8 * d3 + Math.sin(d2 * 1.4 + this.f[n2]) * 0.22);
            int n6 = n2;
            this.U[n6] = this.U[n6] + 0.05 * (this.Z.Z() * 0.9 * d3 + Math.cos(d2 * 0.9 + this.f[n2]) * 0.16);
            int n7 = n2;
            this.x[n7] = this.x[n7] - this.F[n2] * 0.05;
            r r10 = this.w.get(rw.I((int)Math.floor(this.L[n2]), (int)Math.floor(this.U[n2])));
            double d4 = this.L[n2] - vec3d.x;
            double d5 = this.U[n2] - vec3d.z;
            if (!(d4 * d4 + d5 * d5 > this.Z.e() * this.Z.e() || this.x[n2] < vec3d.y - 6.0 || this.x[n2] > vec3d.y + 20.0) && (r10 == null || !(this.x[n2] <= r10.C.t() + 0.16))) continue;
            this.c(n2, vec3d, false);
        }
        if (this.w.size() >= 8192) {
            this.w.entrySet().removeIf(entry -> this.b - ((r)entry.getValue()).tick() > 20L);
        }
        n2 = 0;
        int n8 = 0;
        while (this.i > 0 && n8++ < this.i && n2 < 128) {
            int n9;
            long l5;
            r r11;
            if ((r11 = this.w.get(l5 = rw.I((int)Math.floor(this.L[n9 = this.j++ % this.i]), (int)Math.floor(this.U[n9])))) != null && this.b - r11.tick() <= 20L || this.w.size() >= 8192) continue;
            this.w.put(l5, new r(z2.Q((int)Math.floor(this.L[n9]), (int)Math.floor(this.U[n9])), this.b));
            ++n2;
        }
        if (this.b % 20L == 0L) {
            this.w.entrySet().removeIf(entry -> this.b - ((r)entry.getValue()).tick() > 40L);
        }
        if (this.j > 320000) {
            this.j %= Math.max(1, this.i);
        }
    }

    public void prepare(Vec3d vec3d, float f2) {
        this.Y = 0;
        if (this.X == null || this.Z == null || vec3d.squaredDistanceTo(this.X) > this.Z.e() * this.Z.e()) {
            return;
        }
        double d2 = Math.clamp(f2, 0.0f, 1.0f);
        double d3 = ((double)(this.b - 1L) + d2) * 0.05;
        for (int i2 = 0; i2 < this.i; ++i2) {
            double d4 = this.t[i2] + (this.L[i2] - this.t[i2]) * d2;
            double d5 = this.k[i2] + (this.x[i2] - this.k[i2]) * d2;
            double d6 = this.P[i2] + (this.U[i2] - this.P[i2]) * d2;
            r r10 = this.w.get(rw.I((int)Math.floor(d4), (int)Math.floor(d6)));
            if (r10 == null || this.b - r10.tick() > 20L || d5 <= r10.C.t() + 0.16) continue;
            double d7 = Math.sqrt((d4 - vec3d.x) * (d4 - vec3d.x) + (d5 - vec3d.y) * (d5 - vec3d.y) + (d6 - vec3d.z) * (d6 - vec3d.z));
            double d8 = Math.clamp((this.Z.e() - d7) / (this.Z.e() * 0.2), 0.0, 1.0) * Math.clamp((d7 - 0.35) / 0.9, 0.0, 1.0);
            int n2 = (int)Math.round(210.0 * (d8 *= Math.clamp((d5 - r10.C.t() - 0.16) / 0.4, 0.0, 1.0)));
            if (n2 <= 1) continue;
            double d9 = 0.22 + 0.78 * Math.clamp(r10.C.j(), 0.0, 1.0);
            int n3 = (int)(232.0 * d9);
            int n4 = (int)(241.0 * d9);
            int n5 = (int)(255.0 * d9);
            this.a[this.Y] = n2 << 24 | n3 << 16 | n4 << 8 | n5;
            this.m[this.Y] = d4;
            this.d[this.Y] = d5;
            this.M[this.Y] = d6;
            this.I[this.Y] = this.f[i2] + d3 * (0.35 + 0.15 * this.F[i2]);
            this.V[this.Y] = this.W[i2];
            ++this.Y;
        }
    }

    public void render(Render3D render3D) {
        if (this.Y == 0) {
            return;
        }
        RenderLayer renderLayer = wx.A();
        for (int i2 = 0; i2 < this.Y; ++i2) {
            render3D.texturedBillboard(renderLayer, this.m[i2], this.d[i2], this.M[i2], this.V[i2], this.I[i2], this.a[i2]);
        }
        RenderProfiler.add((String)"Snow flakes", (long)this.Y);
    }

    public Vec3d M(int n2) {
        if (n2 < 0 || n2 >= this.Y) {
            throw new IndexOutOfBoundsException();
        }
        return new Vec3d(this.m[n2], this.d[n2], this.M[n2]);
    }

    public static final class q {
        private final double o;
        private final double N;
        private final double P;
        private final int F;

        public q(double d2, double d3, double d4, int n2) {
            if (!(Double.isFinite(d2) && Double.isFinite(d3) && Double.isFinite(d4))) {
                throw new IllegalArgumentException("Non-finite snow options");
            }
            d2 = Math.clamp(d2, 12.0, 40.0);
            d3 = Math.clamp(d3, 0.0, 1.0);
            d4 = Math.clamp(d4, 0.0, 1.0);
            n2 = Math.clamp((long)n2, 0, 3200);
            this.o = d2;
            this.N = d3;
            this.P = d4;
            this.F = n2;
        }

        public int O() {
            return (int)Math.round((double)this.F * this.N);
        }




        public double e() {
            return this.o;
        }

        public double C() {
            return this.N;
        }

        public double Z() {
            return this.P;
        }

        public int a() {
            return this.F;
        }
    }

    private static final class r {
        private final l C;
        private final long d;

        private r(l l5, long l9) {
            this.C = l5;
            this.d = l9;
        }




        public l c() {
            return this.C;
        }

        public long tick() {
            return this.d;
        }
    }

    public static final class l {
        private final double Y;
        private final double L;
        public static final l A = new l(Double.POSITIVE_INFINITY, 0.0);

        public l(double d2, double d3) {
            this.Y = d2;
            this.L = d3;
        }




        public double t() {
            return this.Y;
        }

        public double j() {
            return this.L;
        }
    }

    @FunctionalInterface
    public static interface z {
        public l Q(int var1, int var2);
    }
}

