/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class TrailGeometry {
    private TrailGeometry() {
    }

    public static Vec3d interpolate(Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5, double d) {
        if (d <= 0.0) {
            return vec3d3;
        }
        if (d >= 1.0) {
            return vec3d4;
        }
        return TrailGeometry.I(vec3d2, vec3d3, vec3d4, vec3d5, d, Math.sqrt(vec3d2.distanceTo(vec3d3)), Math.sqrt(vec3d3.distanceTo(vec3d4)), Math.sqrt(vec3d4.distanceTo(vec3d5)));
    }

    private static Vec3d I(Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5, double d, double d2, double d3, double d4) {
        if (d2 < 1.0E-6 || d3 < 1.0E-6 || d4 < 1.0E-6) {
            return vec3d3.lerp(vec3d4, d);
        }
        double d5 = d2 + d * d3;
        double d6 = d5 / d2;
        double d7 = (d5 - d2) / d3;
        double d8 = (d5 - d2 - d3) / d4;
        double d9 = d5 / (d2 + d3);
        double d10 = (d5 - d2) / (d3 + d4);
        return new Vec3d(TrailGeometry.i(vec3d2.x, vec3d3.x, vec3d4.x, vec3d5.x, d6, d7, d8, d9, d10), TrailGeometry.i(vec3d2.y, vec3d3.y, vec3d4.y, vec3d5.y, d6, d7, d8, d9, d10), TrailGeometry.i(vec3d2.z, vec3d3.z, vec3d4.z, vec3d5.z, d6, d7, d8, d9, d10));
    }

    private static double i(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
        double d10 = MathHelper.lerp((double)d5, (double)d, (double)d2);
        double d11 = MathHelper.lerp((double)d6, (double)d2, (double)d3);
        double d12 = MathHelper.lerp((double)d7, (double)d3, (double)d4);
        double d13 = MathHelper.lerp((double)d8, (double)d10, (double)d11);
        double d14 = MathHelper.lerp((double)d9, (double)d11, (double)d12);
        return MathHelper.lerp((double)d6, (double)d13, (double)d14);
    }

    public static final class Path {
        final Vec3d[] points;
        final Vec3d[] offsets;
        final double[] widths;
        final int[] colors;
        int size;
        double maximumDistanceSquared = Double.POSITIVE_INFINITY;

        public Path(int n) {
            this.points = new Vec3d[n];
            this.offsets = new Vec3d[n];
            this.widths = new double[n];
            this.colors = new int[n];
        }

        public void clear() {
            this.size = 0;
        }

        public int size() {
            return this.size;
        }

        public void add(Vec3d vec3d2, double d, int n) {
            if (this.size == this.points.length) {
                throw new IllegalStateException("Ribbon capacity exceeded");
            }
            this.points[this.size] = vec3d2;
            this.widths[this.size] = d;
            this.colors[this.size++] = n;
        }

        public void taperTail() {
            if (this.size < 2) {
                return;
            }
            double d = 0.0;
            for (int i = 1; i < this.size; ++i) {
                d += this.points[i - 1].distanceTo(this.points[i]);
            }
            if (d < 1.0E-8) {
                return;
            }
            double d2 = d * 0.18;
            double d3 = 0.0;
            this.widths[0] = 0.0;
            this.colors[0] = this.colors[0] & 0xFFFFFF;
            for (int i = 1; i < this.size && !((d3 += this.points[i - 1].distanceTo(this.points[i])) >= d2); ++i) {
                double d4 = EffectCurve.smooth(d3 / d2);
                int n = i;
                this.widths[n] = this.widths[n] * d4;
                this.colors[i] = ColorUtil.fade(this.colors[i], d4);
            }
        }

        public void join(Vec3d vec3d2) {
            if (this.size < 2) {
                return;
            }
            Vec3d vec3d3 = Path.Q(this.points[0], this.points[1], vec3d2, new Vec3d(1.0, 0.0, 0.0));
            this.offsets[0] = vec3d3.multiply(this.widths[0] * 0.5);
            for (int i = 1; i < this.size; ++i) {
                Vec3d vec3d4;
                Vec3d vec3d5;
                Vec3d vec3d6 = vec3d5 = i + 1 < this.size ? Path.Q(this.points[i], this.points[i + 1], vec3d2, vec3d3) : vec3d3;
                if (vec3d5.dotProduct(vec3d3) < 0.0) {
                    vec3d5 = vec3d5.multiply(-1.0);
                }
                Vec3d vec3d7 = (vec3d4 = vec3d3.add(vec3d5)).lengthSquared() < 1.0E-12 ? vec3d3 : vec3d4.normalize();
                double d = Math.min(2.0, 1.0 / Math.max(0.5, Math.abs(vec3d7.dotProduct(vec3d5))));
                this.offsets[i] = vec3d7.multiply(this.widths[i] * 0.5 * d);
                vec3d3 = vec3d5;
            }
        }

        public Vec3d offset(int n) {
            return this.offsets[n];
        }

        private static Vec3d Q(Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5) {
            Vec3d vec3d6 = vec3d3.subtract(vec3d2);
            Vec3d vec3d7 = vec3d6.crossProduct(vec3d4.subtract(vec3d2));
            if (vec3d7.lengthSquared() >= 1.0E-12) {
                return vec3d7.normalize();
            }
            if (vec3d6.lengthSquared() < 1.0E-12) {
                return vec3d5;
            }
            Vec3d vec3d8 = vec3d6.normalize();
            Vec3d vec3d9 = vec3d5.subtract(vec3d8.multiply(vec3d5.dotProduct(vec3d8)));
            if (vec3d9.lengthSquared() >= 1.0E-12) {
                return vec3d9.normalize();
            }
            Vec3d vec3d = Math.abs(vec3d8.y) < 0.9 ? new Vec3d(0.0, 1.0, 0.0) : new Vec3d(0.0, 0.0, 1.0);
            return vec3d8.crossProduct(vec3d).normalize();
        }
    }

    static final class Segment {
        private Vec3d D;
        private Vec3d x;
        private Vec3d t;
        private Vec3d g;
        private double W;
        private double v;
        private double B;

        Segment() {
        }

        void set(Vec3d vec3d2, Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5) {
            this.D = vec3d2;
            this.x = vec3d3;
            this.t = vec3d4;
            this.g = vec3d5;
            this.W = Math.sqrt(vec3d2.distanceTo(vec3d3));
            this.v = Math.sqrt(vec3d3.distanceTo(vec3d4));
            this.B = Math.sqrt(vec3d4.distanceTo(vec3d5));
        }

        Vec3d at(double d) {
            if (d <= 0.0) {
                return this.x;
            }
            if (d >= 1.0) {
                return this.t;
            }
            return TrailGeometry.I(this.D, this.x, this.t, this.g, d, this.W, this.v, this.B);
        }
    }
}

