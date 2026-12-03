/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public final class m {
    public static final double N = 2.0;
    public static final double o = Math.sqrt(2.0);
    public static final double U = 1.5;
    public static final double Q = 0.5;
    private static final int[][] iV = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
    private static final int[][] d = new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    public static q z(c c2, int n2, int n3, int n4, s s10, x x2, a a2) {
        if (s10.H(n2, n3, n4)) {
            return new q(List.of(), true, 0, 0.0);
        }
        HashMap<Long, k> hashMap = new HashMap<Long, k>();
        PriorityQueue<k> priorityQueue = new PriorityQueue<k>();
        k k2 = new k(m.L(n2, n3, n4), n2, n3, n4);
        k2.D = k2.U = s10.T(n2, n3, n4);
        hashMap.put(k2.R, k2);
        priorityQueue.add(k2);
        k k3 = k2;
        int n5 = 0;
        e e2 = new e(c2, s10, x2, a2, hashMap, priorityQueue);
        while (!priorityQueue.isEmpty()) {
            k k4 = priorityQueue.poll();
            if (k4.j) continue;
            k4.j = true;
            if (s10.H(k4.r, k4.H, k4.C)) {
                return new q(m.r(k4), true, n5, k4.G);
            }
            if (k4.U < k3.U || k4.U == k3.U && k4.G < k3.G) {
                k3 = k4;
            }
            if (++n5 > a2.s()) break;
            e2.v(k4);
        }
        if (a2.K() && k3 != k2) {
            return new q(m.r(k3), false, n5, k3.G);
        }
        return new q(null, false, n5, 0.0);
    }

    private static List<r> r(k k2) {
        ArrayList<r> arrayList = new ArrayList<r>();
        k k3 = k2;
        while (k3.c != null) {
            arrayList.add(new r(k3.r, k3.H, k3.C, k3.f, k3.O));
            k3 = k3.c;
        }
        Collections.reverse(arrayList);
        return arrayList;
    }

    public static double n(int n2, int n3, int n4) {
        int n5 = Math.abs(n2);
        int n6 = Math.abs(n4);
        return (double)Math.max(n5, n6) + (o - 1.0) * (double)Math.min(n5, n6) + (double)Math.abs(n3) * 0.5;
    }

    public static long L(int n2, int n3, int n4) {
        return (long)(n2 & 0x3FFFFFF) << 38 | (long)(n4 & 0x3FFFFFF) << 12 | (long)(n3 & 0xFFF);
    }

    public static int T(long l5) {
        return (int)(l5 >> 38);
    }

    public static int b(long l5) {
        return (int)(l5 << 52 >> 52);
    }

    public static int d(long l5) {
        return (int)(l5 << 26 >> 38);
    }

    private m() {
    }

    public static interface s {
        public boolean H(int var1, int var2, int var3);

        public double T(int var1, int var2, int var3);

        public static s J(final int n2, final int n3, final int n4) {
            return new s(){

                @Override
                public boolean H(int n22, int n32, int n42) {
                    return n22 == n2 && n32 == n3 && n42 == n4;
                }

                @Override
                public double T(int n22, int n32, int n42) {
                    return m.n(n22 - n2, n32 - n3, n42 - n4);
                }
            };
        }

        public static s W(final double d2, final double d3, final double d4, final double d5, final double d6) {
            return new s(){

                @Override
                public boolean H(int n2, int n3, int n4) {
                    return Math.hypot((double)n2 + 0.5 - d2, (double)n4 + 0.5 - d4) <= d5 && Math.abs((double)n3 - d3) <= d6;
                }

                @Override
                public double T(int n2, int n3, int n4) {
                    return Math.max(0.0, Math.hypot((double)n2 + 0.5 - d2, (double)n4 + 0.5 - d4) - d5) + Math.max(0.0, Math.abs((double)n3 - d3) - d6);
                }
            };
        }

        public static s q(final List<double[]> list, final double d2) {
            return new s(){

                private double K(int n2, int n3) {
                    double d22 = Double.MAX_VALUE;
                    for (double[] dArray : list) {
                        d22 = Math.min(d22, Math.hypot((double)n2 + 0.5 - dArray[0], (double)n3 + 0.5 - dArray[1]));
                    }
                    return d22;
                }

                @Override
                public boolean H(int n2, int n3, int n4) {
                    return this.K(n2, n4) >= d2;
                }

                @Override
                public double T(int n2, int n3, int n4) {
                    return Math.max(0.0, d2 - this.K(n2, n4));
                }
            };
        }

        public static s q(final Set<Long> set, final int n2, final int n3, final int n4, final double d2) {
            return new s(){

                @Override
                public boolean H(int n22, int n32, int n42) {
                    return set.contains(m.L(n22, n32, n42));
                }

                @Override
                public double T(int n22, int n32, int n42) {
                    return Math.max(0.0, m.n(n22 - n2, n32 - n3, n42 - n4) - d2);
                }
            };
        }
    }

    public static final class q {
        private final List<r> v;
        private final boolean H;
        private final int z;
        private final double p;

        public q(List<r> list, boolean bl, int n2, double d2) {
            this.v = list;
            this.H = bl;
            this.z = n2;
            this.p = d2;
        }

        public boolean N() {
            return this.v != null;
        }

        public int V() {
            if (this.v == null) {
                return 0;
            }
            int n2 = 0;
            for (r r10 : this.v) {
                n2 += r10.b().size();
            }
            return n2;
        }




        public List<r> A() {
            return this.v;
        }

        public boolean n() {
            return this.H;
        }

        public int r() {
            return this.z;
        }

        public double M() {
            return this.p;
        }
    }

    private static final class k
    implements Comparable<k> {
        public final long R;
        public final int r;
        public final int H;
        public final int C;
        public double G;
        public double D;
        public double U;
        public k c;
        public i f;
        public List<b> O;
        public boolean j;

        public k(long l5, int n2, int n3, int n4) {
            this.R = l5;
            this.r = n2;
            this.H = n3;
            this.C = n4;
        }

        @Override
        public int compareTo(k k2) {
            int n2 = Double.compare(this.D, k2.D);
            return n2 != 0 ? n2 : Double.compare(this.U, k2.U);
        }
    }

    private static final class e {
        public final c E;
        public final s I;
        public final x W;
        public final a a;
        public final Map<Long, k> D;
        public final PriorityQueue<k> k;

        public e(c c2, s s10, x x2, a a2, Map<Long, k> map, PriorityQueue<k> priorityQueue) {
            this.E = c2;
            this.I = s10;
            this.W = x2;
            this.a = a2;
            this.D = map;
            this.k = priorityQueue;
        }

        public void v(k k2) {
            int n2 = k2.r;
            int n3 = k2.H;
            int n4 = k2.C;
            for (int[] nArray : iV) {
                int n5 = n2 + nArray[0];
                int n6 = n4 + nArray[1];
                this.a(k2, n5, n3, n6);
                this.q(k2, n5, n6);
                this.Q(k2, n5, n6);
            }
            for (int[] nArray : d) {
                this.d(k2, n2 + nArray[0], n4 + nArray[1], nArray);
            }
            this.x(k2);
            this.c(k2);
        }

        private boolean b(int n2, int n3, int n4) {
            return this.E.k(n2, n3 - 1, n4) || this.E.I(n2, n3, n4);
        }

        private void c(k k2) {
            int n2 = k2.r;
            int n3 = k2.H;
            int n4 = k2.C;
            if (!(this.E.I(n2, n3, n4) && this.n(n2, n3 + 1, n4) && this.E.I(n2, n3 + 1, n4) && this.E.p(n2, n3 + 2, n4))) {
                return;
            }
            this.t(k2, n2, n3 + 1, n4, com.blacklist.loader.features.automation.m.i.z, 1.5, List.of());
        }

        private void a(k k2, int n2, int n3, int n4) {
            if (!this.n(n2, n3, n4) || !this.b(n2, n3, n4)) {
                return;
            }
            ArrayList<b> arrayList = new ArrayList<b>(2);
            double d2 = 1.0;
            double d3 = this.b(n2, n3 + 1, n4, arrayList);
            if (d3 < 0.0) {
                return;
            }
            double d4 = this.b(n2, n3, n4, arrayList);
            if (d4 < 0.0) {
                return;
            }
            this.t(k2, n2, n3, n4, com.blacklist.loader.features.automation.m.i.t, d2 + d3 + d4, arrayList);
        }

        private void q(k k2, int n2, int n3) {
            int n4 = k2.H;
            if (!(this.n(n2, n4 + 1, n3) && this.n(k2.r, n4 + 2, k2.C) && this.E.k(n2, n4, n3))) {
                return;
            }
            ArrayList<b> arrayList = new ArrayList<b>(3);
            double d2 = this.b(k2.r, n4 + 2, k2.C, arrayList);
            if (d2 < 0.0) {
                return;
            }
            double d3 = this.b(n2, n4 + 2, n3, arrayList);
            if (d3 < 0.0) {
                return;
            }
            double d4 = this.b(n2, n4 + 1, n3, arrayList);
            if (d4 < 0.0) {
                return;
            }
            this.t(k2, n2, n4 + 1, n3, com.blacklist.loader.features.automation.m.i.x, 2.0 + d2 + d3 + d4, arrayList);
        }

        private void Q(k k2, int n2, int n3) {
            int n4 = k2.H;
            if (!(this.n(n2, n4, n3) && this.E.p(n2, n4, n3) && this.E.p(n2, n4 + 1, n3) && this.E.p(n2, n4 - 1, n3))) {
                return;
            }
            for (int i2 = 1; i2 <= this.a.N(); ++i2) {
                int n5 = n4 - i2;
                if (!this.n(n2, n5, n3) || !this.E.p(n2, n5, n3)) {
                    return;
                }
                if (!this.b(n2, n5, n3)) continue;
                this.t(k2, n2, n5, n3, com.blacklist.loader.features.automation.m.i.A, 1.0 + 0.5 * (double)i2, List.of());
                return;
            }
        }

        private void d(k k2, int n2, int n3, int[] nArray) {
            int n4 = k2.H;
            if (!(this.n(n2, n4, n3) && this.b(n2, n4, n3) && this.E.p(n2, n4, n3) && this.E.p(n2, n4 + 1, n3))) {
                return;
            }
            if (!(this.E.p(k2.r + nArray[0], n4, k2.C) && this.E.p(k2.r + nArray[0], n4 + 1, k2.C) && this.E.p(k2.r, n4, k2.C + nArray[1]) && this.E.p(k2.r, n4 + 1, k2.C + nArray[1]))) {
                return;
            }
            this.t(k2, n2, n4, n3, com.blacklist.loader.features.automation.m.i.n, o, List.of());
        }

        private void x(k k2) {
            if (!this.a.v()) {
                return;
            }
            int n2 = k2.r;
            int n3 = k2.H - 1;
            int n4 = k2.C;
            if (!this.n(n2, n3, n4) || this.E.p(n2, n3, n4) || !this.E.k(n2, n3 - 1, n4)) {
                return;
            }
            double d2 = this.E.T(n2, n3, n4);
            if (d2 < 0.0) {
                return;
            }
            this.t(k2, n2, n3, n4, com.blacklist.loader.features.automation.m.i.c, 1.5 + d2 * this.a.l(), List.of(new b(n2, n3, n4)));
        }

        private double b(int n2, int n3, int n4, List<b> list) {
            if (!this.n(n2, n3, n4)) {
                return -1.0;
            }
            if (this.E.p(n2, n3, n4)) {
                return 0.0;
            }
            if (!this.a.v()) {
                return -1.0;
            }
            double d2 = this.E.T(n2, n3, n4);
            if (d2 < 0.0) {
                return -1.0;
            }
            list.add(new b(n2, n3, n4));
            return d2 * this.a.l();
        }

        private boolean n(int n2, int n3, int n4) {
            return this.W.A(n2, n3, n4) && this.E.B(n2, n3, n4);
        }

        private void t(k k2, int n2, int n3, int n4, i i2, double d2, List<b> list) {
            long l5 = m.L(n2, n3, n4);
            double d3 = k2.G + d2 + this.E.c(n2, n3, n4);
            k k3 = this.D.get(l5);
            if (k3 == null) {
                k3 = new k(l5, n2, n3, n4);
                k3.U = this.I.T(n2, n3, n4);
                this.D.put(l5, k3);
            } else if (k3.j || d3 >= k3.G - 1.0E-9) {
                return;
            }
            k3.G = d3;
            k3.D = d3 + k3.U;
            k3.c = k2;
            k3.f = i2;
            k3.O = list.isEmpty() ? List.of() : List.copyOf(list);
            this.k.add(k3);
        }
    }

    public static interface c {
        public boolean B(int var1, int var2, int var3);

        public boolean p(int var1, int var2, int var3);

        public boolean k(int var1, int var2, int var3);

        public double T(int var1, int var2, int var3);

        default public double c(int n2, int n3, int n4) {
            return 0.0;
        }

        default public boolean I(int n2, int n3, int n4) {
            return false;
        }
    }

    public static final class x {
        private final int s;
        private final int g;
        private final int E;
        private final int o;
        private final int I;
        private final int u;

        public x(int n2, int n3, int n4, int n5, int n6, int n7) {
            this.s = n2;
            this.g = n3;
            this.E = n4;
            this.o = n5;
            this.I = n6;
            this.u = n7;
        }

        public boolean A(int n2, int n3, int n4) {
            return n2 >= this.s && n2 <= this.o && n3 >= this.g && n3 <= this.I && n4 >= this.E && n4 <= this.u;
        }

        public static x a(int n2, int n3, int n4, int n5, int n6, int n7, int n8, int n9, int n10) {
            return new x(Math.min(n2, n5) - n8, Math.min(n3, n6) - n9, Math.min(n4, n7) - n8, Math.max(n2, n5) + n8, Math.max(n3, n6) + n10, Math.max(n4, n7) + n8);
        }




        public int S() {
            return this.s;
        }

        public int C() {
            return this.g;
        }

        public int H() {
            return this.E;
        }

        public int F() {
            return this.o;
        }

        public int v() {
            return this.I;
        }

        public int p() {
            return this.u;
        }
    }

    public static final class a {
        private final int Q;
        private final boolean o;
        private final int d;
        private final boolean l;
        private final double K;

        public a(int n2, boolean bl, int n3, boolean bl2, double d2) {
            this.Q = n2;
            this.o = bl;
            this.d = n3;
            this.l = bl2;
            this.K = d2;
        }

        public static a f(int n2) {
            return new a(n2, false, 3, false, 1.0);
        }

        public static a K(int n2) {
            return new a(n2, true, 3, false, 1.0);
        }

        public a I(boolean bl) {
            return new a(this.Q, this.o, this.d, bl, this.K);
        }




        public int s() {
            return this.Q;
        }

        public boolean v() {
            return this.o;
        }

        public int N() {
            return this.d;
        }

        public boolean K() {
            return this.l;
        }

        public double l() {
            return this.K;
        }
    }

    public static final class r {
        private final int r;
        private final int s;
        private final int Y;
        private final i i;
        private final List<b> t;

        public r(int n2, int n3, int n4, i i2, List<b> list) {
            this.r = n2;
            this.s = n3;
            this.Y = n4;
            this.i = i2;
            this.t = list;
        }

        public boolean I() {
            return !this.t.isEmpty();
        }




        public int s() {
            return this.r;
        }

        public int t() {
            return this.s;
        }

        public int J() {
            return this.Y;
        }

        public i l() {
            return this.i;
        }

        public List<b> b() {
            return this.t;
        }
    }

    public static enum i {

        t,
        n,
        x,
        A,
        c,
        z;

    }

    public static final class b {
        private final int N;
        private final int G;
        private final int X;

        public b(int n2, int n3, int n4) {
            this.N = n2;
            this.G = n3;
            this.X = n4;
        }




        public int U() {
            return this.N;
        }

        public int Y() {
            return this.G;
        }

        public int S() {
            return this.X;
        }
    }
}

