/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

public final class ww {
    public static final int W = 512;
    public static final int I = 256;
    public static final double f = 2.5;
    private final HashMap<Integer, p> S = new HashMap();
    private final HashMap<Integer, g> R = new HashMap();
    private final ArrayList<a> x = new ArrayList();
    private final Random a;

    public ww(long l5) {
        this.a = new Random(l5);
    }

    public void clear() {
        this.S.clear();
        this.R.clear();
        this.x.clear();
    }

    public int X() {
        return this.x.size();
    }

    public int Q() {
        return this.S.size();
    }

    public void f(int n2) {
        this.R.remove(n2);
    }

    public void a(int n2, Object object, float f2, double d2) {
        if (object == null || !Float.isFinite(f2) || !Double.isFinite(d2)) {
            return;
        }
        if (this.R.size() >= 512 && !this.R.containsKey(n2)) {
            return;
        }
        this.R.put(n2, new g(object, d2 + 2.5));
        p p2 = this.S.get(n2);
        if ((p2 == null || p2.D != object) && this.S.size() < 512) {
            this.S.put(n2, new p(object, f2, d2));
        }
    }

    public void W(int n2, Object object, float f2, double d2, double d3, double d4, double d5, boolean bl, double d6, double d7) {
        boolean bl2;
        if (!(object != null && Float.isFinite(f2) && Double.isFinite(d6) && Double.isFinite(d2) && Double.isFinite(d3) && Double.isFinite(d4) && Double.isFinite(d5) && Double.isFinite(d7) && !(d7 <= 0.0))) {
            return;
        }
        p p2 = this.S.get(n2);
        if (p2 == null && this.S.size() >= 512) {
            return;
        }
        this.S.put(n2, new p(object, f2, d6));
        if (p2 == null || p2.D != object) {
            this.R.remove(n2);
            return;
        }
        float f3 = p2.J - f2;
        g g10 = this.R.get(n2);
        boolean bl3 = bl2 = g10 != null && g10.m == object && d6 <= g10.z;
        if (!(f3 > 0.0f) || !bl && !bl2) {
            return;
        }
        if (this.x.size() >= 256) {
            this.x.removeFirst();
        }
        this.x.add(new a(object, ww.P(f3), f3, d2 + this.a.nextDouble(-0.25, 0.25), d3 + d5 * 0.62 + this.a.nextDouble(-0.05, 0.12), d4 + this.a.nextDouble(-0.25, 0.25), d6, Math.clamp(d7, 0.3, 2.5)));
    }

    public void x(double d2, Predicate<Object> predicate) {
        this.S.entrySet().removeIf(entry -> d2 - ((p)entry.getValue()).l > 2.5 || predicate.test(((p)entry.getValue()).D));
        this.R.entrySet().removeIf(entry -> d2 > ((g)entry.getValue()).z || predicate.test(((g)entry.getValue()).m));
        this.x.removeIf(a2 -> d2 - a2.R >= a2.F || predicate.test(a2.e));
    }

    public List<t> u(double d2) {
        ArrayList<t> arrayList = new ArrayList<t>(this.x.size());
        for (a a2 : this.x) {
            double d3 = Math.clamp((d2 - a2.R) / a2.F, 0.0, 1.0);
            if (d3 >= 1.0) continue;
            arrayList.add(new t(a2.C, a2.O, a2.c, a2.r + d3 * 0.55, a2.Q, 1.0 - d3, 1.0 + 0.12 * (1.0 - d3)));
        }
        return List.copyOf(arrayList);
    }

    public static String P(float f2) {
        return BigDecimal.valueOf(f2).setScale(1, RoundingMode.HALF_UP).toPlainString();
    }

    public static int e(float f2) {
        return f2 >= 5.0f ? -48060 : (f2 >= 3.0f ? -22016 : (f2 >= 1.0f ? -171 : -11141291));
    }

    private static final class g {
        private final Object m;
        private final double z;

        private g(Object object, double d2) {
            this.m = object;
            this.z = d2;
        }




        public Object h() {
            return this.m;
        }

        public double w() {
            return this.z;
        }
    }

    private static final class p {
        private final Object D;
        private final float J;
        private final double l;

        private p(Object object, float f2, double d2) {
            this.D = object;
            this.J = f2;
            this.l = d2;
        }




        public Object o() {
            return this.D;
        }

        public float B() {
            return this.J;
        }

        public double G() {
            return this.l;
        }
    }

    private static final class a {
        private final Object e;
        private final String C;
        private final float O;
        private final double c;
        private final double r;
        private final double Q;
        private final double R;
        private final double F;

        private a(Object object, String string, float f2, double d2, double d3, double d4, double d5, double d6) {
            this.e = object;
            this.C = string;
            this.O = f2;
            this.c = d2;
            this.r = d3;
            this.Q = d4;
            this.R = d5;
            this.F = d6;
        }




        public Object j() {
            return this.e;
        }

        public String X() {
            return this.C;
        }

        public float Z() {
            return this.O;
        }

        public double S() {
            return this.c;
        }

        public double T() {
            return this.r;
        }

        public double e() {
            return this.Q;
        }

        public double n() {
            return this.R;
        }

        public double F() {
            return this.F;
        }
    }

    public static final class t {
        private final String H;
        private final float B;
        private final double z;
        private final double b;
        private final double u;
        private final double h;
        private final double P;

        public t(String string, float f2, double d2, double d3, double d4, double d5, double d6) {
            this.H = string;
            this.B = f2;
            this.z = d2;
            this.b = d3;
            this.u = d4;
            this.h = d5;
            this.P = d6;
        }




        public String U() {
            return this.H;
        }

        public float F() {
            return this.B;
        }

        public double t() {
            return this.z;
        }

        public double G() {
            return this.b;
        }

        public double Z() {
            return this.u;
        }

        public double T() {
            return this.h;
        }

        public double l() {
            return this.P;
        }
    }
}

