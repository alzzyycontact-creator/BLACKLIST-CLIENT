/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.gameplay;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Vec3d;

public final class k {
    public static final double Q = 1.5;
    public static final double g = 1.2;
    public static final double n = 2.4;
    public static final double v = 1.22;
    public static final double M = 0.25;
    public static final double C = 0.42;
    public static final double H = 0.08;
    public static final double A = 0.98;
    public static final int T = 6;
    public static final double k = 0.3;
    public static final double Y = 0.9;

    public static Vec3d d(Vec3d vec3d, double d2, Vec3d vec3d2) {
        double d3 = vec3d.distanceTo(vec3d2) / 2.4;
        if (d3 > 1.0) {
            return Vec3d.ZERO;
        }
        Vec3d vec3d3 = vec3d.add(0.0, d2, 0.0).subtract(vec3d2);
        if (vec3d3.lengthSquared() < 1.0E-12) {
            return Vec3d.ZERO;
        }
        return vec3d3.normalize().multiply((1.0 - d3) * 1.22);
    }

    public static o K(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3, i i2) {
        Vec3d vec3d4 = vec3d2.normalize().multiply(1.5).add(vec3d3);
        Vec3d vec3d5 = vec3d;
        for (int i3 = 1; i3 <= 6; ++i3) {
            Vec3d vec3d6 = vec3d5.add(vec3d4);
            m m10 = i2.k(vec3d5, vec3d6);
            if (m10 != null) {
                return new o(0.0f, 0.0f, i3, m10.H().add(m10.Y().multiply(0.25)), Vec3d.ZERO);
            }
            vec3d5 = vec3d6;
        }
        return null;
    }

    public static Vec3d J(Vec3d vec3d, Vec3d vec3d2, boolean bl, boolean bl2, int n2) {
        double d2 = vec3d.y;
        double d3 = bl2 && bl ? 0.42 : (bl ? 0.0 : vec3d2.y);
        for (int i2 = 0; i2 < n2; ++i2) {
            d2 += d3;
            d3 = (d3 - 0.08) * 0.98;
            if (!bl || bl2) continue;
            d2 = vec3d.y;
            d3 = 0.0;
        }
        return new Vec3d(vec3d.x + vec3d2.x * (double)n2, d2, vec3d.z + vec3d2.z * (double)n2);
    }

    public static o r(Vec3d vec3d, double d2, Vec3d vec3d2, boolean bl, boolean bl2, float f2, boolean bl3, i i2) {
        int n2;
        o o2 = null;
        double d3 = Double.NEGATIVE_INFINITY;
        float f3 = bl3 ? f2 + 180.0f : f2;
        int n3 = n2 = bl3 ? 40 : 90;
        while (n2 <= 90) {
            o o3 = com.blacklist.loader.features.gameplay.k.S(vec3d, d2, vec3d2, bl, bl2, f3, n2, i2);
            if (o3 != null) {
                double d4 = com.blacklist.loader.features.gameplay.k.j(o3, f2, bl3);
                if (o3.u().length() >= 0.3 && d4 > d3) {
                    d3 = d4;
                    o2 = o3;
                }
            }
            ++n2;
        }
        return o2;
    }

    public static o S(Vec3d vec3d, double d2, Vec3d vec3d2, boolean bl, boolean bl2, float f2, float f3, i i2) {
        Vec3d vec3d3 = vec3d.add(0.0, d2, 0.0);
        Vec3d vec3d4 = bl ? new Vec3d(vec3d2.x, 0.0, vec3d2.z) : vec3d2;
        o o2 = com.blacklist.loader.features.gameplay.k.K(vec3d3, Vec3d.fromPolar(f3, f2), vec3d4, i2);
        if (o2 == null) {
            return null;
        }
        Vec3d vec3d5 = com.blacklist.loader.features.gameplay.k.J(vec3d, vec3d2, bl, bl2, o2.K());
        return new o(f2, f3, o2.K(), o2.F(), com.blacklist.loader.features.gameplay.k.d(vec3d5, d2, o2.F()));
    }

    public static double j(o o2, float f2, boolean bl) {
        Vec3d vec3d = o2.u();
        Vec3d vec3d2 = Vec3d.fromPolar(0.0f, f2);
        double d2 = vec3d.x * vec3d2.x + vec3d.z * vec3d2.z;
        return bl ? (vec3d.y >= 0.15 ? d2 + 0.25 * vec3d.y : Double.NEGATIVE_INFINITY) : vec3d.y;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean l(o o2, o o3, float f2, boolean bl) {
        if (o2 == null) return false;
        if (o3 == null) return false;
        if (o3.u().length() < 0.3) {
            return false;
        }
        double d2 = com.blacklist.loader.features.gameplay.k.j(o2, f2, bl);
        double d3 = com.blacklist.loader.features.gameplay.k.j(o3, f2, bl);
        if (!Double.isFinite(d3)) return false;
        double d4 = d2 > 0.0 ? d2 * 0.9 : d2;
        if (!(d3 >= d4)) return false;
        return true;
    }

    public static int U(int n2, int n3, int n4) {
        int n5 = n4 > 0 ? n4 : n2 + 1 + Math.max(0, n3);
        return Math.max(0, n5 - 2);
    }

    public static double n(double d2) {
        double d3 = 0.0;
        for (int i2 = 0; i2 < 200 && d2 > 0.0; ++i2) {
            d3 += d2;
            d2 = (d2 - 0.08) * 0.98;
        }
        return d3;
    }

    private k() {
    }

    public static interface i {
        public m k(Vec3d var1, Vec3d var2);
    }

    public static final class m {
        private final Vec3d x;
        private final Vec3d J;

        public m(Vec3d vec3d, Vec3d vec3d2) {
            this.x = vec3d;
            this.J = vec3d2;
        }




        public Vec3d H() {
            return this.x;
        }

        public Vec3d Y() {
            return this.J;
        }
    }

    public static final class o {
        private final float V;
        private final float v;
        private final int A;
        private final Vec3d R;
        private final Vec3d o;

        public o(float f2, float f3, int n2, Vec3d vec3d, Vec3d vec3d2) {
            this.V = f2;
            this.v = f3;
            this.A = n2;
            this.R = vec3d;
            this.o = vec3d2;
        }




        public float x() {
            return this.V;
        }

        public float s() {
            return this.v;
        }

        public int K() {
            return this.A;
        }

        public Vec3d F() {
            return this.R;
        }

        public Vec3d u() {
            return this.o;
        }
    }
}

