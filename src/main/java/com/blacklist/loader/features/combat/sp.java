/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class sp {
    public static s c(Vec3d vec3d, float f2, float f3) {
        double d2 = Math.toRadians(f2);
        Vec3d vec3d2 = new Vec3d(-Math.sin(d2), 0.0, Math.cos(d2));
        Vec3d vec3d3 = new Vec3d(vec3d2.x, Math.clamp(-Math.tan(Math.toRadians(f3)), -5.0, 5.0), vec3d2.z);
        return new s(vec3d.add(vec3d2.multiply(0.3)), vec3d3.multiply(0.6 / vec3d3.length() + 0.5));
    }

    public static m f(Vec3d vec3d, Vec3d vec3d2, int n2) {
        double d2 = vec3d2.x - vec3d.x;
        double d3 = vec3d2.z - vec3d.z;
        double d4 = Math.hypot(d2, d3);
        if (!(d4 > 0.5) || !Double.isFinite(vec3d2.y)) {
            return null;
        }
        float f2 = (float)Math.toDegrees(Math.atan2(d3, d2)) - 90.0f;
        float f3 = -35.0f;
        float f4 = 35.0f;
        if (sp.k(vec3d, f2, f3, d4, vec3d2.y, n2) < 0.0) {
            return null;
        }
        if (sp.k(vec3d, f2, f4, d4, vec3d2.y, n2) > 0.0) {
            return null;
        }
        for (int i2 = 0; i2 < 32; ++i2) {
            float f5 = (f3 + f4) / 2.0f;
            if (sp.k(vec3d, f2, f5, d4, vec3d2.y, n2) > 0.0) {
                f3 = f5;
                continue;
            }
            f4 = f5;
        }
        float f6 = (f3 + f4) / 2.0f;
        int n3 = sp.m(vec3d, f2, f6, d4, n2);
        return n3 < 0 ? null : new m(f2, f6, n3);
    }

    static double k(Vec3d vec3d, float f2, float f3, double d2, double d3, int n2) {
        s s10 = sp.c(vec3d, f2, f3);
        for (int i2 = 0; i2 < n2; ++i2) {
            Vec3d vec3d2 = s10.P();
            Vec3d vec3d3 = s10.f();
            double d4 = Math.hypot(vec3d2.x - vec3d.x, vec3d2.z - vec3d.z);
            double d5 = Math.hypot(vec3d3.x - vec3d.x, vec3d3.z - vec3d.z);
            if (d5 >= d2) {
                double d6 = d5 - d4 < 1.0E-9 ? 1.0 : Math.clamp((d2 - d4) / (d5 - d4), 0.0, 1.0);
                return vec3d2.y + (vec3d3.y - vec3d2.y) * d6 - d3;
            }
            s10 = s10.m();
        }
        return Double.NEGATIVE_INFINITY;
    }

    private static int m(Vec3d vec3d, float f2, float f3, double d2, int n2) {
        s s10 = sp.c(vec3d, f2, f3);
        for (int i2 = 0; i2 < n2; ++i2) {
            Vec3d vec3d2 = s10.f();
            if (Math.hypot(vec3d2.x - vec3d.x, vec3d2.z - vec3d.z) >= d2) {
                return i2 + 1;
            }
            s10 = s10.m();
        }
        return -1;
    }

    public static double r(Vec3d vec3d, Vec3d vec3d2, Box box) {
        if (box.contains(vec3d)) {
            return 0.0;
        }
        return box.raycast(vec3d, vec3d2).map(vec3d::squaredDistanceTo).orElse(Double.POSITIVE_INFINITY);
    }

    public static double F(int n2) {
        return Math.clamp((double)(n2 - 1) / 20.0, 0.0, 0.3);
    }

    public static Vec3d H(Vec3d vec3d, int n2) {
        double d2 = vec3d.length();
        return vec3d.multiply((d2 > 0.6 ? 0.6 / d2 : 1.0) * (double)Math.min(n2, 6));
    }

    private sp() {
    }

    public static final class s {
        private final Vec3d S;
        private final Vec3d j;

        public s(Vec3d vec3d, Vec3d vec3d2) {
            this.S = vec3d;
            this.j = vec3d2;
        }

        public Vec3d f() {
            return this.S.add(this.j);
        }

        public s m() {
            Vec3d vec3d = this.j.add(0.0, -0.03, 0.0);
            return new s(this.S.add(vec3d), vec3d.multiply(0.92));
        }




        public Vec3d P() {
            return this.S;
        }

        public Vec3d F() {
            return this.j;
        }
    }

    public static final class m {
        private final float Z;
        private final float x;
        private final int V;

        public m(float f2, float f3, int n2) {
            this.Z = f2;
            this.x = f3;
            this.V = n2;
        }




        public float u() {
            return this.Z;
        }

        public float p() {
            return this.x;
        }

        public int T() {
            return this.V;
        }
    }
}

