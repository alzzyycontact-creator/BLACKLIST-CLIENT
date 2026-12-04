/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.EffectCurve
 *  com.blacklist.render.EffectCurve$Alpha
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gz;
import com.blacklist.render.EffectCurve;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class w0 {
    public static final int y = 6;
    private final List<h> S = new ArrayList<h>();

    public void g(h h2) {
        if (this.S.size() == 6) {
            this.S.removeFirst();
        }
        this.S.add(h2);
    }

    public void n(double d2) {
        this.S.removeIf(h2 -> d2 - h2.U >= h2.l);
    }

    public void clear() {
        this.S.clear();
    }

    public List<h> C() {
        return Collections.unmodifiableList(this.S);
    }

    public static double m(h h2, double d2) {
        double d3 = Math.clamp((d2 - h2.U) / h2.l, 0.0, 1.0);
        return h2.i * (1.0 - Math.pow(1.0 - d3, 3.0));
    }

    public static double Z(h h2, double d2) {
        double d3 = (d2 - h2.U) / h2.l;
        return d3 < 0.0 || d3 >= 1.0 ? 0.0 : EffectCurve.Alpha.HOLD_FADE.at(d3);
    }

    public static double r(h h2, double d2, double d3) {
        double d4 = (d3 - h2.U) / h2.l;
        if (d4 < 0.0 || d4 >= 1.0 || d2 > h2.i) {
            return 0.0;
        }
        double d5 = h2.i * (1.0 - Math.pow(1.0 - d4, 3.0));
        double d6 = EffectCurve.smooth((double)(1.0 - Math.abs(d2 - d5) / h2.C));
        return d6 * EffectCurve.Alpha.HOLD_FADE.at(d4);
    }

    public static final class h {
        private final Vec3d B;
        private final double U;
        private final double i;
        private final double l;
        private final double C;
        private final double z;
        private final int x;
        private final int a;
        private final double d;
        private final double b;
        private final List<gz.r> F;
        private final z Z;

        public h(Vec3d vec3d, double d2, double d3, double d4, double d5, double d6, int n2, int n3, double d7, double d8, List<gz.r> list) {
            this(vec3d, d2, d3, d4, d5, d6, n2, n3, d7, d8, list, com.blacklist.loader.features.render.w0.z.m);
        }

        public h(Vec3d vec3d, double d2, double d3, double d4, double d5, double d6, int n2, int n3, double d7, double d8, List<gz.r> list, z z2) {
            this.B = vec3d;
            this.U = d2;
            this.i = d3;
            this.l = d4;
            this.C = d5;
            this.z = d6;
            this.x = n2;
            this.a = n3;
            this.d = d7;
            this.b = d8;
            this.F = list;
            this.Z = z2;
        }




        public Vec3d g() {
            return this.B;
        }

        public double t() {
            return this.U;
        }

        public double p() {
            return this.i;
        }

        public double e() {
            return this.l;
        }

        public double f() {
            return this.C;
        }

        public double R() {
            return this.z;
        }

        public int i() {
            return this.x;
        }

        public int M() {
            return this.a;
        }

        public double d() {
            return this.d;
        }

        public double Q() {
            return this.b;
        }

        public List<gz.r> n() {
            return this.F;
        }

        public z V() {
            return this.Z;
        }
    }

    public static enum z {

        m,
        g;

    }
}

