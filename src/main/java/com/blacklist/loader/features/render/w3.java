/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.EffectCurve
 *  com.blacklist.render.ParticleContact$Hit
 *  com.blacklist.render.ParticleContact$Trace
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gb;
import com.blacklist.loader.features.render.gv;
import com.blacklist.loader.features.render.h;
import com.blacklist.loader.features.render.l;
import com.blacklist.loader.features.render.r8;
import com.blacklist.loader.features.render.rx;
import com.blacklist.loader.features.render.wi;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.ParticleContact;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionfc;

public final class w3 {
    public static final int Q = 6;
    public static final double k = 1.25;
    public static final double O = 4.6;
    public static final double s = 0.9375;
    public static final double[][] V = new double[][]{{0.0, -4.0, 0.0}, {0.0, 6.0, 0.0}, {-6.0, 6.0, 0.0}, {6.0, 6.0, 0.0}, {-1.9, 18.0, 0.0}, {1.9, 18.0, 0.0}};
    private final Vec3d[] l = new Vec3d[6];
    private final Vec3d[] h = new Vec3d[6];
    private final Vec3d[] a = new Vec3d[6];
    private final double[] J = new double[6];
    private final double[] i = new double[6];
    private final boolean[] N = new boolean[6];
    public final j Z;
    public final Vec3d P;
    public Vec3d soulDestination;
    public final double u;
    public final double S;
    public final long p;
    public final boolean x;
    private final gv T;
    private final wi K;
    private final l I;
    private final rx d;
    private double G;
    private boolean y;

    public w3(j j2, Vec3d vec3d, double d2, double d3, long l5) {
        this(j2, vec3d, d2, d3, l5, false);
    }

    public w3(j j2, Vec3d vec3d, double d2, double d3, long l5, boolean bl) {
        this.Z = j2;
        this.P = vec3d;
        this.soulDestination = vec3d.add(0.0, 1.0, 0.0);
        this.u = d2;
        this.S = d3;
        this.p = l5;
        this.x = bl;
        this.G = d3;
        this.T = j2 == j.Q || j2 == j.z ? new gv(vec3d) : null;
        this.K = j2 == j.Q ? new wi(this, this.T) : null;
        this.I = j2 == j.z ? new l(this, this.T) : null;
        this.d = j2 == j.Y ? new rx(this) : null;
    }

    public gv j() {
        return this.T;
    }

    public wi O() {
        return this.K;
    }

    public l c() {
        return this.I;
    }

    public rx V() {
        return this.d;
    }

    public double release() {
        return this.Z == j.b ? 1.25 : (this.Z == j.z ? 1.32 : Double.POSITIVE_INFINITY);
    }

    public static double N(double d2) {
        return EffectCurve.smooth((double)d2);
    }

    public static double c(double d2, double d3, double d4) {
        return d2 < d3 || d2 >= d4 ? 0.0 : w3.N((d2 - d3) / 0.09) * w3.N((d4 - d2) / 0.22);
    }

    public Vec3d E(int n2) {
        double d2 = w3.t(n2, this.x) / 16.0 * 0.9375;
        return new Vec3d(d2 * Math.cos(this.u), (24.0 - V[n2][1]) / 16.0 * 0.9375, d2 * Math.sin(this.u));
    }

    public static double t(int n2, boolean bl) {
        return bl && (n2 == 2 || n2 == 3) ? V[n2][0] + (n2 == 2 ? 0.5 : -0.5) : V[n2][0];
    }

    public static double S(int n2) {
        return n2 == 0 ? 0.46 : (n2 == 1 ? 0.47 : 0.42);
    }

    public void G(double d2, ParticleContact.Trace trace) {
        double d3;
        double d4 = this.G - this.S;
        double d5 = d2 - this.S;
        this.G = d2;
        if (this.T != null) {
            this.T.I(trace, 48);
        }
        if (!Double.isFinite(d3 = this.release()) || d5 < d3 || d2 < this.S) {
            return;
        }
        if (!this.y) {
            this.y = true;
            for (int i2 = 0; i2 < 6; ++i2) {
                if (this.Z == j.z) {
                    this.l[i2] = this.h[i2] = com.blacklist.loader.features.render.l.d(this, i2, d3).W();
                    this.a[i2] = com.blacklist.loader.features.render.l.r(this, i2);
                    continue;
                }
                this.l[i2] = this.h[i2] = this.P.add(this.E(i2)).add(0.0, 1.7, 0.0);
                double d6 = (double)i2 * Math.PI * 2.0 / 6.0 + this.o(i2) * 0.6;
                this.a[i2] = new Vec3d(Math.cos(d6) * (1.1 + this.o(i2 + 8)), 0.65 + this.o(i2 + 15), Math.sin(d6) * (1.1 + this.o(i2 + 8)));
            }
            d4 = d3;
        }
        double d7 = Math.clamp(d5 - Math.max(d4, d3), 0.0, 0.05);
        for (int i3 = 0; i3 < 6; ++i3) {
            this.h[i3] = this.l[i3];
            this.i[i3] = this.J[i3];
            if (this.N[i3] || d7 == 0.0) continue;
            this.a[i3] = this.a[i3].add(0.0, -8.8 * d7, 0.0);
            Vec3d vec3d = this.l[i3].add(this.a[i3].multiply(d7));
            double d8 = w3.S(i3);
            Vec3d vec3d2 = new Vec3d(0.0, -d8, 0.0);
            ParticleContact.Hit hit = trace == null ? null : trace.trace(this.l[i3].add(vec3d2), vec3d.add(vec3d2));
            Vec3d vec3d3 = vec3d.subtract(this.l[i3]);
            for (int i4 = 0; i4 < 2 && trace != null; ++i4) {
                Vec3d vec3d4;
                Vec3d vec3d5;
                ParticleContact.Hit hit2;
                double d9;
                double d10 = d9 = i4 == 0 ? vec3d3.x : vec3d3.z;
                if (Math.abs(d9) < 1.0E-8 || (hit2 = trace.trace(vec3d5 = this.l[i3].add(vec3d4 = i4 == 0 ? new Vec3d(Math.copySign(d8, d9), 0.0, 0.0) : new Vec3d(0.0, 0.0, Math.copySign(d8, d9))), vec3d.add(vec3d4))) == null || hit != null && !(vec3d5.squaredDistanceTo(hit2.point()) < this.l[i3].add(vec3d2).squaredDistanceTo(hit.point()))) continue;
                hit = hit2;
                vec3d2 = vec3d4;
            }
            if (hit != null) {
                this.l[i3] = hit.point().subtract(vec3d2).add(hit.normal().multiply(d8 + 0.025 + vec3d2.dotProduct(hit.normal())));
                if (hit.normal().y > 0.5) {
                    this.N[i3] = true;
                    this.a[i3] = Vec3d.ZERO;
                    this.l[i3] = new Vec3d(this.l[i3].x, hit.point().y + (i3 == 0 ? 0.27 : 0.15), this.l[i3].z);
                } else {
                    this.a[i3] = new Vec3d(0.0, this.a[i3].y * 0.85, 0.0);
                }
            } else {
                this.l[i3] = vec3d;
            }
            if (this.N[i3]) continue;
            int n2 = i3;
            this.J[n2] = this.J[n2] + d7 * (2.8 + this.o(i3 + 22) * 2.0);
        }
    }

    public n J(int n2, double d2, double d3) {
        return this.Y(n2, d2, d3, com.blacklist.loader.features.render.h.W);
    }

    public n Y(int n2, double d2, double d3, h.f f2) {
        if (this.Z == j.l) {
            return com.blacklist.loader.features.render.h.u(this, n2, d2, f2);
        }
        if (this.Z == j.n) {
            return gb.i(this, n2, d2);
        }
        if (this.Z == j.I) {
            return r8.J(this, n2, d2);
        }
        if (this.Z == j.Q) {
            return wi.c(this, n2, d2);
        }
        if (this.Z == j.Y) {
            return rx.i(this, n2, d2);
        }
        Vec3d vec3d = this.E(n2);
        double d4 = w3.N((4.6 - d2) / 0.75);
        if (this.Z == j.SOUL_ARC || this.Z == j.SOUL_BURST) {
            double lift = 0.18 * Math.sin(Math.min(1, d2 / 1.2) * Math.PI);
            double fade = w3.N((3.3 - d2) / 1.0);
            return new n(this.P.add(vec3d).add(0, lift, 0), 0, 0,
                    n2 == 2 ? -0.18 : n2 == 3 ? 0.18 : 0, 1.0, fade, 0, false);
        }
        if (this.Z == j.PORTAL_HAND) {
            double sink = 2.2 * w3.N((d2 - 1.05) / 2.0);
            double fade = w3.N((3.8 - d2) / 0.7);
            return new n(this.P.add(vec3d).add(0, -sink, 0), -0.12 * w3.N(d2), 0,
                    n2 == 2 ? -0.25 : n2 == 3 ? 0.25 : 0, 1, fade, 0, false);
        }
        if (this.Z == j.z) {
            if (d2 < 1.32 || !this.y) {
                return com.blacklist.loader.features.render.l.d(this, n2, d2);
            }
            double d5 = this.i[n2] + (this.J[n2] - this.i[n2]) * Math.clamp(d3, 0.0, 1.0);
            double d6 = w3.N((d2 - 2.7 - this.o(n2 + 40) * 0.3) / 1.2);
            return new n(this.h[n2].lerp(this.l[n2], Math.clamp(d3, 0.0, 1.0)), this.N[n2] ? 1.5707963267948966 : d5 * 0.75 + com.blacklist.loader.features.render.l.a(), this.N[n2] ? 0.0 : d5 * 0.45, this.N[n2] ? d5 * 0.45 : d5 + com.blacklist.loader.features.render.l.u(n2), 1.0, d4, d6, this.N[n2]);
        }
        if (this.Z == j.b) {
            if (d2 < 1.25 || !this.y) {
                double d7 = 1.7 * w3.N(d2 / 0.85);
                double d8 = w3.N(d2 / 0.8);
                return new n(this.P.add(vec3d).add(0.0, d7, 0.0), n2 < 2 ? -0.07 * d8 : 0.0, 0.0, n2 == 2 ? -0.32 * d8 : (n2 == 3 ? 0.32 * d8 : 0.0), 1.0, d4, 0.0, false);
            }
            double d9 = this.i[n2] + (this.J[n2] - this.i[n2]) * Math.clamp(d3, 0.0, 1.0);
            return new n(this.h[n2].lerp(this.l[n2], Math.clamp(d3, 0.0, 1.0)), this.N[n2] ? 1.5707963267948966 : d9 * 0.75 + (n2 < 2 ? -0.07 : 0.0), this.N[n2] ? 0.0 : d9 * 0.45, this.N[n2] ? d9 * 0.45 : d9 + (n2 == 2 ? -0.32 : (n2 == 3 ? 0.32 : 0.0)), 1.0, d4, 0.0, this.N[n2]);
        }
        if (this.Z == j.T) {
            double d10 = w3.N((d2 - 0.45) / 1.45);
            double d11 = d10 * 8.5;
            Vec3d vec3d2 = vec3d.subtract(0.0, 1.05, 0.0).multiply(1.0 - d10);
            double d12 = Math.cos(d11);
            double d13 = Math.sin(d11);
            Vec3d vec3d3 = new Vec3d(vec3d2.x * d12 - vec3d2.z * d13, vec3d2.y, vec3d2.x * d13 + vec3d2.z * d12);
            return new n(this.P.add(0.0, 1.05 + 0.35 * Math.sin(d10 * Math.PI), 0.0).add(vec3d3), d10 * 2.0, d11, d10 * 1.2, Math.max(0.0, 1.0 - d10), 1.0 - d10, 0.0, false);
        }
        double d14 = w3.N((d2 - 0.35 - (1.8 - vec3d.y) * 0.3) / 1.2);
        return new n(this.P.add(vec3d).add(Math.sin(d2 * 2.0 + (double)n2) * d14 * 0.04, d14 * 0.38, 0.0), d14 * 0.1, 0.0, 0.0, 1.0, 1.0 - d14 * 0.2, d14, false);
    }

    public double A() {
        return this.Z == j.SOUL_ARC || this.Z == j.SOUL_BURST ? 3.8 : this.Z == j.PORTAL_HAND ? 4.1 : this.Z == j.I ? 7.5 : (this.Z == j.Q ? 8.0 : (this.Z == j.Y ? 6.4 : 4.6));
    }

    public boolean x(double d2) {
        return d2 - this.S >= this.A();
    }

    public boolean a(int n2) {
        return this.N[n2];
    }

    public double o(int n2) {
        long l5 = this.p + (long)n2 * -7046029254386353131L;
        l5 = (l5 ^ l5 >>> 30) * -4658895280553007687L;
        l5 = (l5 ^ l5 >>> 27) * -7723592293110705685L;
        return (double)((l5 ^ l5 >>> 31) >>> 11) * (double)1.110223E-16f;
    }

    public static enum j {

        SOUL_ARC,
        SOUL_BURST,
        PORTAL_HAND,
        b,
        T,
        X,
        l,
        n,
        I,
        Q,
        z,
        Y;

    }

    public static final class n {
        private final Vec3d N;
        private final double a;
        private final double d;
        private final double t;
        private final double y;
        private final double u;
        private final double V;
        private final boolean m;
        private final Quaternionfc j;
        private final Vec3d b;

        public n(Vec3d vec3d, double d2, double d3, double d4, double d5, double d6, double d7, boolean bl) {
            this(vec3d, d2, d3, d4, d5, d6, d7, bl, null, null);
        }

        public n(Vec3d vec3d, double d2, double d3, double d4, double d5, double d6, double d7, boolean bl, Quaternionfc quaternionfc, Vec3d vec3d2) {
            this.N = vec3d;
            this.a = d2;
            this.d = d3;
            this.t = d4;
            this.y = d5;
            this.u = d6;
            this.V = d7;
            this.m = bl;
            this.j = quaternionfc;
            this.b = vec3d2;
        }




        public Vec3d W() {
            return this.N;
        }

        public double v() {
            return this.a;
        }

        public double y() {
            return this.d;
        }

        public double L() {
            return this.t;
        }

        public double b() {
            return this.y;
        }

        public double f() {
            return this.u;
        }

        public double j() {
            return this.V;
        }

        public boolean O() {
            return this.m;
        }

        public Quaternionfc z() {
            return this.j;
        }

        public Vec3d n() {
            return this.b;
        }
    }
}

