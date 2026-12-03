/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.MouseAssist$Nudge
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.MouseAssist;
import com.blacklist.loader.features.combat.l;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class q {
    public static final long y = 1500L;
    public static final long K = 150L;
    public static final double d = 0.5;
    public static final double z = 1.3;
    public static final double M = 0.05;

    public static boolean g(double d2, double d3, double d4, double d5) {
        return Double.isFinite(d2) && Double.isFinite(d3) && d2 >= 0.0 && d3 >= 0.0 && d2 <= d4 && d3 <= d5;
    }

    public static <T> T M(List<a<T>> list, T t2, long l5, T t3, double d2, double d3) {
        double d4 = d3 / 2.0;
        for (a<T> a2 : list) {
            if (a2.O != t2 || l5 < 0L || l5 > 1500L || !q.g(a2.M, a2.N, d2, d4)) continue;
            return t2;
        }
        for (a<T> a2 : list) {
            if (a2.O != t3 || !q.g(a2.M, a2.N, d2 + 0.5, d4 * 1.3)) continue;
            return t3;
        }
        Iterator<a<T>> iterator = null;
        double d5 = d4;
        for (a<T> a3 : list) {
            if (!q.g(a3.M, a3.N, d2, d5)) continue;
            iterator = a3.O;
            d5 = a3.N;
        }
        return (T)iterator;
    }

    public static Box t(Box box) {
        return box.contract(box.getLengthX() * 0.25, box.getLengthY() * 0.1, box.getLengthX() * 0.25);
    }

    public static Vec3d x(Vec3d vec3d, Box box) {
        return new Vec3d(Math.clamp(vec3d.x, box.minX, box.maxX), Math.clamp(vec3d.y, box.minY, box.maxY), Math.clamp(vec3d.z, box.minZ, box.maxZ));
    }

    public static float[] q(float f2, float f3, double d2, double d3) {
        return new float[]{f2 + (float)d2 * 0.15f, Math.clamp(f3 + (float)d3 * 0.15f, -90.0f, 90.0f)};
    }

    public static Vec3d P(Vec3d vec3d, Vec3d vec3d2, Box box, double d2) {
        if (box.contains(vec3d)) {
            return vec3d;
        }
        Optional<Vec3d> optional = box.raycast(vec3d, vec3d.add(vec3d2.multiply(d2 + 1.0)));
        return optional.orElseGet(() -> q.x(vec3d.add(vec3d2.multiply(vec3d.distanceTo(box.getCenter()))), box));
    }

    public static float[] D(Vec3d vec3d, Vec3d vec3d2, Box box, double d2) {
        if (box.contains(vec3d) || box.raycast(vec3d, vec3d.add(vec3d2.multiply(d2 + 1.0))).isPresent()) {
            return null;
        }
        Vec3d vec3d3 = q.P(vec3d, vec3d2, box, d2).subtract(vec3d);
        return new float[]{(float)l.s(Math.toDegrees(Math.atan2(vec3d3.z, vec3d3.x)) - 90.0), (float)Math.clamp(-Math.toDegrees(Math.atan2(vec3d3.y, Math.hypot(vec3d3.x, vec3d3.z))), -90.0, 90.0)};
    }

    public static double N(float f2, float f3, float[] fArray) {
        return fArray == null ? 0.0 : Math.hypot(l.s(fArray[0] - f2), fArray[1] - f3);
    }

    public static double t(double d2, boolean bl, boolean bl2) {
        double d3 = d2 * (double)0.6f + (double)0.2f;
        return d3 * d3 * d3 * (double)(bl && bl2 ? 1 : 8);
    }

    private q() {
    }

    public static final class a<T> {
        private final T O;
        private final double M;
        private final double N;

        public a(T t2, double d2, double d3) {
            this.O = t2;
            this.M = d2;
            this.N = d3;
        }




        public T Q() {
            return this.O;
        }

        public double x() {
            return this.M;
        }

        public double e() {
            return this.N;
        }
    }

    public static final class u {
        private double W;
        private double n;
        private double A;
        private double L;
        private long a;
        private long G;
        private long K;
        private boolean o;

        public MouseAssist.Nudge N(double d2, double d3, double d4, double d5, boolean bl, boolean bl2, double d6, double d7, double d8, double d9, long l5) {
            double d10;
            if (!Double.isFinite(d2) || !Double.isFinite(d3) || !Double.isFinite(d6) || d6 < 0.0 || !Double.isFinite(d9) || d9 <= 0.0 || !Double.isFinite(d4) || !Double.isFinite(d5) || !Double.isFinite(d7) || d7 <= 0.0 || !Double.isFinite(d8) || d8 <= 0.0) {
                this.clear();
                return MouseAssist.Nudge.STILL;
            }
            if (d2 != 0.0 || d3 != 0.0) {
                this.a = l5;
                this.o = true;
            }
            if (d2 != 0.0) {
                this.A = Math.signum(d2);
                this.G = l5;
            } else if (this.A != 0.0 && (l5 < this.G || l5 - this.G > 150L)) {
                this.A = 0.0;
                this.W = 0.0;
            }
            if (d3 != 0.0) {
                this.L = Math.signum(d3);
                this.K = l5;
            } else if (this.L != 0.0 && (l5 < this.K || l5 - this.K > 150L)) {
                this.L = 0.0;
                this.n = 0.0;
            }
            if (!bl || !this.o || l5 < this.a || l5 - this.a > 150L) {
                this.k();
                this.L = 0.0;
                this.A = 0.0;
                return MouseAssist.Nudge.STILL;
            }
            double d11 = Math.min(d6, 0.05);
            double d12 = d7 * d8 * d11;
            double d13 = -Math.expm1(-12.0 * d11);
            double d14 = (float)d9 * 0.15f;
            double d15 = l.s(d4);
            if (this.A * d15 < 0.0) {
                d15 = 0.0;
            }
            double d16 = d10 = bl2 && this.L * d5 >= 0.0 ? d5 : 0.0;
            if (d15 == 0.0 || this.W * d15 < 0.0) {
                this.W = 0.0;
            }
            if (d10 == 0.0 || this.n * d10 < 0.0) {
                this.n = 0.0;
            }
            this.W += Math.clamp(d15 * d13, -d12, d12) / d14;
            this.n += Math.clamp(d10 * d13 * 0.6, -d12, d12) / d14;
            long l9 = (long)this.W;
            long l10 = (long)this.n;
            this.W -= (double)l9;
            this.n -= (double)l10;
            return new MouseAssist.Nudge((double)l9 * d9, (double)l10 * d9);
        }

        public void k() {
            this.n = 0.0;
            this.W = 0.0;
        }

        public void clear() {
            this.k();
            this.L = 0.0;
            this.A = 0.0;
            this.a = 0L;
            this.K = 0L;
            this.G = 0L;
            this.o = false;
        }

        public double O() {
            return this.W;
        }

        public double V() {
            return this.n;
        }

        public boolean x(long l5) {
            return this.o && l5 >= this.a && l5 - this.a <= 150L;
        }

        public boolean v(double d2, double d3, boolean bl) {
            boolean bl2 = d2 != 0.0;
            boolean bl3 = bl && d3 != 0.0;
            return !(!bl2 && !bl3 || bl2 && this.A * d2 >= 0.0 || bl3 && this.L * d3 >= 0.0);
        }
    }
}

