/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.List;
import java.util.Locale;

public final class s5 {
    public static final int q = 5;
    public static final int y = 4;
    public static final int U = 1000;

    public static int z(boolean bl) {
        return bl ? 4 : 0;
    }

    public static int W(int n2, float f2, float f3, int n3) {
        if (f3 <= 0.0f || !(f2 > 0.0f)) {
            return 0;
        }
        for (int i2 = 0; i2 < 1000; ++i2) {
            if ((float)(n2 + i2 + n3) / f2 < f3) continue;
            return i2;
        }
        return 1000;
    }

    public static boolean y(d d2, boolean bl, j j2) {
        return !bl && !d2.Q() && j2 == j.e;
    }

    public static int i(d d2, boolean bl, j j2, int n2, float f2, boolean bl2) {
        if (!s5.y(d2, bl, j2)) {
            return s5.W(n2, f2, d2.E(), s5.z(bl2));
        }
        return 1 + s5.W(0, d2.W(), d2.E(), bl2 ? 5 : 0);
    }

    public static int X(float f2, float f3) {
        return s5.W(0, f2, f3, 5);
    }

    public static int w(c c2, d d2, boolean bl) {
        return 1 + s5.W(0, c2.D(), d2.E(), s5.z(bl));
    }

    public static x w(List<d> list, int n2, j j2, int n3, float f2, boolean bl) {
        return s5.u(list, n2, j2, n3, f2, bl, List.of());
    }

    public static x u(List<d> list, int n2, j j2, int n3, float f2, boolean bl, List<c> list2) {
        d d222d;
        d d3 = null;
        int n4 = 1000;
        for (d d222d : list) {
            boolean bl2 = d222d.H() == n2;
            int n5 = s5.i(d222d, bl2, j2, n3, f2, bl);
            if (d3 != null && !s5.J(d222d, bl2, n5, d3, d3.H() == n2, n4)) continue;
            d3 = d222d;
            n4 = n5;
        }
        if (d3 == null) {
            return null;
        }
        x x2 = new x(d3.H(), n4, d3.H() != n2, d3.B(), s5.y(d3, d3.H() == n2, j2));
        if (j2 != j.Y || n4 == 0 || list2.isEmpty()) {
            return x2;
        }
        d222d = null;
        for (d d4 : list) {
            if (d222d != null && !s5.J(d4, false, 0, d222d, false, 0)) continue;
            d222d = d4;
        }
        Object object = null;
        int n6 = 1000;
        for (c c2 : list2) {
            if (c2.a() == n2 || c2.a() == d222d.H()) continue;
            int n7 = s5.w(c2, d222d, bl);
            if (object != null && n7 >= n6 && (n7 != n6 || !(c2.C() != ((c)object).C() ? c2.C() : c2.a() < ((c)object).a()))) continue;
            object = c2;
            n6 = n7;
        }
        return object != null && n6 < n4 ? new x(d222d.H(), n6, true, d222d.B(), false, ((c)object).a()) : x2;
    }

    private static boolean J(d d2, boolean bl, int n2, d d3, boolean bl2, int n3) {
        if (n2 != n3) {
            return n2 < n3;
        }
        if (bl != bl2) {
            return bl;
        }
        if (d2.F() != d3.F()) {
            return !d2.F();
        }
        if (d2.B() != d3.B()) {
            return d2.B() > d3.B();
        }
        if (d2.O() != d3.O()) {
            return d2.O() > d3.O();
        }
        return d2.H() < d3.H();
    }

    public static String d(int n2, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl3) {
            return "Lunge does not work while riding";
        }
        if (bl4) {
            return "Lunge does not work while gliding";
        }
        if (bl2) {
            return "Lunge does not work in water";
        }
        if (!bl && n2 < 7) {
            return "Lunge needs 7 food (you have " + n2 + ")";
        }
        return null;
    }

    public static String G(int n2) {
        return String.format(Locale.ROOT, "%.2f s", (double)Math.max(0, n2) / 20.0);
    }

    private s5() {
    }

    public static final class d {
        private final int a;
        private final float W;
        private final float K;
        private final int E;
        private final int f;
        private final boolean b;
        private final boolean e;

        public d(int n2, float f2, float f3, int n3, int n4, boolean bl, boolean bl2) {
            this.a = n2;
            this.W = f2;
            this.K = f3;
            this.E = n3;
            this.f = n4;
            this.b = bl;
            this.e = bl2;
        }




        public int H() {
            return this.a;
        }

        public float W() {
            return this.W;
        }

        public float E() {
            return this.K;
        }

        public int B() {
            return this.E;
        }

        public int O() {
            return this.f;
        }

        public boolean F() {
            return this.b;
        }

        public boolean Q() {
            return this.e;
        }
    }

    public static enum j {

        Y,
        e;

    }

    public static final class c {
        private final int k;
        private final float O;
        private final boolean e;

        public c(int n2, float f2, boolean bl) {
            this.k = n2;
            this.O = f2;
            this.e = bl;
        }




        public int a() {
            return this.k;
        }

        public float D() {
            return this.O;
        }

        public boolean C() {
            return this.e;
        }
    }

    public static final class x {
        private final int h;
        private final int j;
        private final boolean e;
        private final int B;
        private final boolean A;
        private final int L;

        public x(int n2, int n3, boolean bl, int n4, boolean bl2) {
            this(n2, n3, bl, n4, bl2, -1);
        }

        public x(int n2, int n3, boolean bl, int n4, boolean bl2, int n5) {
            this.h = n2;
            this.j = n3;
            this.e = bl;
            this.B = n4;
            this.A = bl2;
            this.L = n5;
        }

        public boolean j() {
            return this.L >= 0;
        }




        public int x() {
            return this.h;
        }

        public int e() {
            return this.j;
        }

        public boolean A() {
            return this.e;
        }

        public int V() {
            return this.B;
        }

        public boolean w() {
            return this.A;
        }

        public int h() {
            return this.L;
        }
    }
}

