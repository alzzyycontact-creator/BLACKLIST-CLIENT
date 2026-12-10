/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.features.combat.s_;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class sf {
    private static final long f = 511L;
    private static final long T = 0xFFFFFFFFFL;

    public static int K(int n2) {
        if (n2 >= 9 && n2 < 36) {
            return n2;
        }
        if (n2 >= 36 && n2 < 45) {
            return n2 - 36;
        }
        return n2 == 45 ? 40 : -1;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean Y(boolean bl, boolean bl2, boolean bl3, double d2, double d3, boolean bl4, double d4) {
        if (bl) return false;
        if (bl3) return true;
        if (bl2) return true;
        double d5 = bl4 ? d3 : 0.0;
        if (!(d2 + d5 <= d4)) return false;
        return true;
    }

    public static w g(long l5, int n2, boolean bl, boolean bl2, boolean bl3, int n3) {
        long l9 = (l5 &= 0xFFFFFFFFFL) & 0x1FFL;
        long l10 = l5 & 0xFFFFFFFFFFFFFE00L;
        n2 &= 0x1FF;
        if (bl && bl2 && l9 != 0L) {
            return new w(Long.numberOfTrailingZeros(l9), 40, true);
        }
        if (bl && l5 != 0L) {
            int n4 = Long.numberOfTrailingZeros(l10 != 0L ? l10 : l5);
            if (bl2 && n2 != 0) {
                return new w(n4, Integer.numberOfTrailingZeros(n2), false);
            }
            return new w(n4, 40, true);
        }
        if (!bl && bl3 && Long.bitCount(l9) < Math.clamp((long)n3, 1, 9) && l10 != 0L && n2 != 0) {
            return new w(Long.numberOfTrailingZeros(l10), Integer.numberOfTrailingZeros(n2), false);
        }
        return null;
    }

    public static w Z(w w10, int n2, boolean bl, boolean bl2) {
        if (w10 == null || !w10.j() || w10.B() < 9 || (n2 &= 0x1FF) == 0 || !bl || bl2) {
            return w10;
        }
        return new w(Integer.numberOfTrailingZeros(n2), 40, true);
    }

    public static boolean f(boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7) {
        return s_.K(bl, bl2, bl3, bl4, bl5, bl6, bl7);
    }

    public static int k(int n2, int n3, double d2) {
        int n4 = Math.max(0, Math.min(n2, n3));
        int n5 = Math.max(0, Math.max(n2, n3));
        return n4 + (int)Math.floor(Math.clamp(d2, 0.0, 0.999999) * (double)(n5 - n4 + 1));
    }

    private sf() {
    }

    public static final class w {
        private final int T;
        private final int H;
        private final boolean s;

        public w(int n2, int n3, boolean bl) {
            this.T = n2;
            this.H = n3;
            this.s = bl;
        }

        public int y() {
            return this.T < 9 ? this.T + 36 : this.T;
        }




        public int B() {
            return this.T;
        }

        public int T() {
            return this.H;
        }

        public boolean j() {
            return this.s;
        }
    }

    public static final class h {
        public static final long o = 750L;
        public static final long y = 5000L;
        public static final int R = 3;
        public static final int u = 12;
        private final ArrayList<z> L = new ArrayList();
        private int O;
        private int f;
        private final long[] P = new long[6];
        private int B;

        public void T(int n2) {
            this.O = Math.clamp((long)n2, 0, 30000);
            this.w();
        }

        public int s() {
            return this.f;
        }

        private void w() {
            long l5 = 0L;
            for (long l9 : this.P) {
                l5 = Math.max(l5, l9);
            }
            this.f = (int)Math.min(30000L, Math.max((long)this.O, l5));
        }

        private void g(long l5) {
            this.P[this.B] = Math.max(0L, l5);
            this.B = (this.B + 1) % this.P.length;
            this.w();
        }

        public long K() {
            return Math.clamp(2L * (long)this.f + 250L, 750L, 2500L);
        }

        public long U() {
            return Math.min(5000L, 2L * (long)this.f + 150L);
        }

        public int t() {
            return 3 + this.f / 1000;
        }

        public long Z() {
            return Math.max(5000L, 3L * (long)this.f + 1000L);
        }

        public void g(long l5, int n2, int n3) {
            this.A(new z(n.R, true, n2, n3, l5, l5));
        }

        public void W(long l5, int n2) {
            this.A(new z(n.L, true, n2, 40, l5, -1L));
        }

        public boolean K(long l5, int n2) {
            for (z z2 : this.L) {
                if (z2.o != n.L || !z2.U || z2.I()) continue;
                z2.Q = l5;
                return true;
            }
            this.A(new z(n.L, false, n2, 40, l5, l5));
            return false;
        }

        public boolean z() {
            for (z z2 : this.L) {
                if (z2.o != n.L || !z2.U || z2.I()) continue;
                return true;
            }
            return false;
        }

        public f e(long l5) {
            Iterator<z> iterator = this.L.iterator();
            while (iterator.hasNext()) {
                z z2 = iterator.next();
                if (z2.o != n.L || !z2.U || z2.I()) continue;
                iterator.remove();
                return new f(n.L, true, z2.A, 40, j.w, l5 - z2.W);
            }
            return null;
        }

        public boolean r(long l5, int n2) {
            boolean bl = false;
            for (z z2 : this.L) {
                if (!z2.I() || z2.A != n2 && z2.j != n2) continue;
                if (z2.a < 0L) {
                    z2.a = l5;
                    this.g(l5 - z2.Q);
                }
                bl = true;
            }
            return bl;
        }

        public void Q() {
            for (z z2 : this.L) {
                if (!z2.I()) continue;
                z2.F = true;
            }
        }

        public void B() {
            for (z z2 : this.L) {
                if (!z2.I()) continue;
                z2.S = true;
            }
        }

        public void timeSync() {
            for (z z2 : this.L) {
                if (!z2.I()) continue;
                ++z2.I;
            }
        }

        public List<f> y(long l5, g g10) {
            ArrayList<f> arrayList = new ArrayList<f>(2);
            Iterator<z> iterator = this.L.iterator();
            while (iterator.hasNext()) {
                z z2 = iterator.next();
                j j2 = this.b(z2, l5, g10);
                if (j2 == null) continue;
                iterator.remove();
                arrayList.add(new f(z2.o, z2.U, z2.A, z2.j, j2, l5 - (z2.I() ? z2.Q : z2.W)));
            }
            return arrayList;
        }

        private j b(z z2, long l5, g g10) {
            if (!z2.I()) {
                return l5 - z2.W > this.Z() ? j.G : null;
            }
            long l9 = l5 - z2.Q;
            if (z2.o == n.L) {
                if (g10.g() || !g10.S(z2.A)) {
                    if (z2.U) {
                        this.g(l9);
                    }
                    return j.e;
                }
                if (z2.S) {
                    return j.f;
                }
                if (z2.I >= this.t() && l9 >= this.K()) {
                    return j.y;
                }
                return l9 > this.Z() ? j.G : null;
            }
            if (z2.F) {
                return j.B;
            }
            if (z2.S && z2.j == 40) {
                return j.f;
            }
            if (z2.a >= 0L) {
                if (!z2.t) {
                    z2.t = true;
                    if (h.u(z2, g10)) {
                        return j.e;
                    }
                    z2.L = true;
                }
                return l9 >= this.U() ? j.D : null;
            }
            return l9 >= this.U() ? j.A : null;
        }

        private static boolean u(z z2, g g10) {
            boolean bl = z2.j == 40 ? g10.g() : g10.S(z2.j);
            return bl && !g10.S(z2.A);
        }

        public boolean K(int n2) {
            for (z z2 : this.L) {
                if (z2.o == n.L && z2.A == n2) {
                    return true;
                }
                if (z2.o != n.R || z2.a < 0L || z2.A != n2 && z2.j != n2) continue;
                return true;
            }
            return false;
        }

        public boolean V(long l5) {
            for (z z2 : this.L) {
                if (z2.o != n.L || z2.I() && l5 - z2.Q >= this.K()) continue;
                return true;
            }
            return false;
        }

        public boolean q() {
            for (z z2 : this.L) {
                if (z2.o != n.L) continue;
                return true;
            }
            return false;
        }

        public boolean active() {
            return !this.L.isEmpty();
        }

        public int k() {
            return this.L.size();
        }

        public void clear() {
            this.L.clear();
        }

        private void A(z z2) {
            if (this.L.size() >= 12) {
                this.L.removeFirst();
            }
            this.L.add(z2);
        }

        private static final class z {
            final n o;
            final boolean U;
            final int A;
            final int j;
            final long W;
            long Q = -1L;
            long a = -1L;
            int I;
            boolean S;
            boolean F;
            boolean t;
            boolean L;

            z(n n2, boolean bl, int n3, int n4, long l5, long l9) {
                this.o = n2;
                this.U = bl;
                this.A = n3;
                this.j = n4;
                this.W = l5;
                this.Q = l9;
            }

            boolean I() {
                return this.Q >= 0L;
            }
        }

        public static enum n {

        R,
        L;

    }

        public static final class f
        {
            private final n T;
            private final boolean V;
            private final int w;
            private final int L;
            private final j h;
            private final long v;

            public f(n n2, boolean bl, int n3, int n4, j j2, long l5) {
                this.T = n2;
                this.V = bl;
                this.w = n3;
                this.L = n4;
                this.h = j2;
                this.v = l5;
            }




            public n j() {
                return this.T;
            }

            public boolean v() {
                return this.V;
            }

            public int U() {
                return this.w;
            }

            public int target() {
                return this.L;
            }

            public j Q() {
                return this.h;
            }

            public long M() {
                return this.v;
            }
        }

        public static enum j {

        e,
        D,
        B,
        f,
        A,
        w,
        y,
        G;

    }

        public static interface g {
            public boolean g();

            public boolean S(int var1);
        }
    }

    public static final class z {
        public static final long g = 2000L;
        private s h = s.C;
        private int m = -1;
        private int d = -1;
        private long y;
        private long t;

        public void a(long l5, int n2, int n3, int n4) {
            this.m = n2;
            this.d = n3;
            this.h = n2 == n3 ? s.M : s.e;
            this.y = l5;
            this.t = l5 + (long)Math.max(0, n4);
        }

        public s p() {
            return this.h;
        }

        public boolean active() {
            return this.h != s.C;
        }

        public int L() {
            return this.m;
        }

        public int S() {
            return this.d;
        }

        public boolean m(long l5) {
            return this.active() && l5 >= this.t;
        }

        public void K(long l5, int n2) {
            this.h = switch (this.h.ordinal()) {
                case 1 -> s.M;
                case 2 -> {
                    if (this.m == this.d) {
                        yield s.C;
                    }
                    yield s.J;
                }
                default -> s.C;
            };
            this.t = l5 + (long)Math.max(0, n2);
        }

        public boolean n(int n2) {
            return this.m != this.d && n2 == this.d;
        }

        public boolean D(long l5) {
            return this.active() && l5 - this.y > 2000L;
        }

        public void X() {
            this.h = s.C;
            this.d = -1;
            this.m = -1;
        }

        public static enum s {

        C,
        e,
        M,
        J;

    }
    }

    public static final class k {
        public static final long X = 1000L;
        public static final long E = 4000L;
        public static final int c = 6;
        private s G = s.Y;
        private long v;
        private long V;
        private int j;
        private boolean l;

        public void G(long l5, boolean bl) {
            this.G = s.a;
            this.v = this.V = l5;
            this.j = 0;
            this.l = bl;
        }

        public s Y() {
            return this.G;
        }

        public boolean active() {
            return this.G != s.Y;
        }

        public int u() {
            return this.j;
        }

        public boolean b() {
            return this.l;
        }

        public boolean q(long l5, boolean bl, int n2) {
            if (this.G != s.a || !bl) {
                return false;
            }
            this.G = s.F;
            this.V = l5 + (long)Math.max(0, n2);
            return true;
        }

        public boolean y(long l5, boolean bl) {
            return this.G == s.F && bl && l5 >= this.V && this.j < 6;
        }

        public boolean j() {
            return this.G == s.F && this.j >= 6;
        }

        public void q(long l5, int n2) {
            ++this.j;
            this.V = l5 + (long)Math.max(0, n2);
        }

        public boolean d(long l5, int n2) {
            if (this.j > 0 && this.l) {
                this.G = s.b;
                this.V = l5 + (long)Math.max(0, n2);
                return true;
            }
            this.G = s.Y;
            return false;
        }

        public boolean O(long l5, boolean bl) {
            return this.G == s.b && bl && l5 >= this.V;
        }

        public boolean S(long l5) {
            return this.active() && l5 - this.v > (this.G == s.a ? 1000L : 4000L);
        }

        public void H() {
            this.G = s.Y;
            this.j = 0;
            this.l = false;
        }

        public static enum s {

        Y,
        a,
        F,
        b;

    }
    }

    public static final class t {
        public static final long y = 100L;
        private long o = -1L;
        private long G;

        public boolean Z() {
            return this.o >= 0L;
        }

        public boolean z(long l5, int n2) {
            if (this.o < 0L) {
                this.o = l5 + (long)Math.max(0, n2);
            }
            return l5 >= this.o;
        }

        public boolean T(long l5) {
            return l5 >= this.G;
        }

        public void J(long l5, boolean bl) {
            this.G = l5 + 100L;
            if (bl) {
                this.o = -1L;
            }
        }

        public void t() {
            this.o = -1L;
        }

        public void reset() {
            this.o = -1L;
            this.G = 0L;
        }
    }
}

