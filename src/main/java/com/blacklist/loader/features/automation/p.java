/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public final class p {
    public static final int m = 12000;
    private static final int[][] F;
    private static final int[][] c;
    private static final int[][] z;
    private final f M;
    private final Map<Long, Integer> s = new HashMap<Long, Integer>();
    private final Map<Long, h> B = new HashMap<Long, h>();
    private final double i;
    private final double f;
    private final double A;
    private final double N;
    private final int y;
    private final boolean H;
    private final boolean p;
    private int a;
    private i t;
    private static final double[][] x;
    public static final double O = 0.25;
    public static final int P = 24;

    private p(f f2, double d2, double d3, double d4, double d5, int n2, boolean bl, boolean bl2) {
        this.M = f2;
        this.i = d2;
        this.f = d3;
        this.A = d4;
        this.N = d5;
        this.y = n2;
        this.H = bl;
        this.p = bl2;
    }

    public static i T(f f2, double d2, double d3, double d4, double d5, int n2, boolean bl, boolean bl2) {
        if (f2 == null || !Double.isFinite(d2) || !Double.isFinite(d3)) {
            return null;
        }
        p p2 = new p(f2, d2, d3, d4, d5, Math.clamp((long)n2, 0, 512), bl, bl2);
        return p2.t();
    }

    private i t() {
        for (int i2 = 0; !(i2 > this.y || this.a >= 12000 || this.t != null && (double)(i2 - 12) >= this.t.u()); i2 += i2 < 6 ? 1 : 3) {
            int n2 = i2 == 0 ? 1 : Math.max(6, (int)Math.ceil(Math.PI * 2 * (double)i2 / 3.0));
            int n3 = Integer.MIN_VALUE;
            int n4 = Integer.MIN_VALUE;
            for (int i3 = 0; i3 < n2 && this.a < 12000; ++i3) {
                double d2 = Math.PI * 2 * (double)i3 / (double)n2;
                int n5 = (int)Math.floor(this.i + (double)i2 * Math.cos(d2));
                int n6 = (int)Math.floor(this.f + (double)i2 * Math.sin(d2));
                if (n5 == n3 && n6 == n4) continue;
                n3 = n5;
                n4 = n6;
                this.Z(n5, n6);
            }
        }
        return this.t;
    }

    private boolean h(h h2) {
        return h2 == h.L || this.H && h2 == h.i || this.H && this.p && h2 == h.B;
    }

    private void Z(int n2, int n3) {
        double d2;
        double d3 = (double)n2 + 0.5 - this.i;
        double d4 = (double)n3 + 0.5 - this.f;
        double d5 = Math.sqrt(d3 * d3 + d4 * d4);
        if (d5 > (double)this.y + 0.75) {
            return;
        }
        int n4 = this.L(n2, n3);
        if (n4 == Integer.MIN_VALUE) {
            return;
        }
        h h2 = this.y(n2, n4, n3);
        if (!this.h(h2)) {
            return;
        }
        double d6 = d5 + (double)(h2 == h.i ? 400 : 0) + (double)(h2 == h.B ? 240 : 0);
        if (this.t != null && d6 - 10.0 >= this.t.u()) {
            return;
        }
        boolean bl = false;
        if (!this.P(n2, n4, n3, h2)) {
            if (!this.p || h2 != h.L || !this.n(n2, n4, n3)) {
                return;
            }
            bl = true;
        }
        if (Double.isNaN(d2 = this.z(n2, n4, n3))) {
            return;
        }
        int n5 = this.d(n2, n4, n3);
        if (n5 == 0) {
            return;
        }
        int n6 = 0;
        double d7 = 0.0;
        for (int[] nArray : z) {
            int n7 = this.L(n2 + nArray[0], n3 + nArray[1]);
            if (n7 == Integer.MIN_VALUE) continue;
            h h3 = this.y(n2 + nArray[0], n7, n3 + nArray[1]);
            if (h3 == h.C || h3 == h.w) {
                d7 += 1.0;
                continue;
            }
            if (n7 != n4 || h3 != h2) continue;
            ++n6;
        }
        double d8 = this.A - this.i;
        double d9 = this.N - this.f;
        double d10 = Math.hypot(d8, d9);
        double d11 = d10 > 1.0 && d5 > 0.5 ? 0.35 * Math.min(d5, 10.0) * (d3 * d8 + d4 * d9) / (d10 * d5) : 0.0;
        double d12 = d6 + 5.0 * (d2 + d7) - 6.0 * (double)n6 / (double)z.length - d11 + (double)(bl ? 25 : 0) + this.C(n2, n4, n3) + 3.0 * (double)(x.length - n5);
        if (this.t == null || d12 < this.t.u()) {
            this.t = new i(n2, n4, n3, d12, h2 == h.i);
        }
    }

    public int d(int n2, int n3, int n4) {
        int n5 = 0;
        for (double[] dArray : x) {
            boolean bl = true;
            for (int i2 = 3; i2 <= 24 && bl; ++i2) {
                int n6 = this.L((int)Math.floor((double)n2 + 0.5 + dArray[0] * (double)i2), (int)Math.floor((double)n4 + 0.5 + dArray[1] * (double)i2));
                if (n6 == Integer.MIN_VALUE || !((double)n6 > (double)(n3 + 1) + (double)(i2 - 2) * 0.25)) continue;
                bl = false;
            }
            if (!bl) continue;
            ++n5;
        }
        return n5;
    }

    private boolean P(int n2, int n3, int n4, h h2) {
        if (this.L(n2, n4) != n3) {
            return false;
        }
        for (int[] nArray : F) {
            if (this.L(n2 + nArray[0], n4 + nArray[1]) == n3 && this.y(n2 + nArray[0], n3, n4 + nArray[1]) == h2) continue;
            return false;
        }
        return true;
    }

    private boolean n(int n2, int n3, int n4) {
        for (int[] nArray : F) {
            int n5 = this.L(n2 + nArray[0], n4 + nArray[1]);
            if (n5 != Integer.MIN_VALUE && Math.abs(n5 - n3) <= 1 && this.y(n2 + nArray[0], n5, n4 + nArray[1]) == h.L) continue;
            return false;
        }
        return true;
    }

    private double z(int n2, int n3, int n4) {
        double d2 = 0.0;
        int n5 = 0;
        for (int[] nArray : c) {
            int n6 = this.L(n2 + nArray[0], n4 + nArray[1]);
            if (n6 == Integer.MIN_VALUE) {
                d2 += 0.5;
                continue;
            }
            int n7 = n6 - n3;
            if (n7 > 3) {
                if (nArray[0] * nArray[0] + nArray[1] * nArray[1] <= 9) {
                    return Double.NaN;
                }
                ++n5;
                d2 += 6.0;
                continue;
            }
            d2 += n7 == 3 ? 3.0 : (n7 == 2 ? 1.2 : (n7 == 1 ? 0.4 : (n7 < -4 ? 0.25 : 0.0)));
        }
        if (n5 * 3 > c.length) {
            return Double.NaN;
        }
        return 10.0 * d2 / (double)c.length;
    }

    private double C(int n2, int n3, int n4) {
        double d2 = this.A - ((double)n2 + 0.5);
        double d3 = this.N - ((double)n4 + 0.5);
        double d4 = Math.hypot(d2, d3);
        double d5 = 0.0;
        int n5 = 0;
        for (int i2 = -14; i2 <= 14; i2 += 2) {
            for (int i3 = -14; i3 <= 14; i3 += 2) {
                int n6 = i2 * i2 + i3 * i3;
                if (n6 < 36 || n6 > 196) continue;
                ++n5;
                int n7 = this.L(n2 + i2, n4 + i3);
                if (n7 == Integer.MIN_VALUE) {
                    d5 += 0.5;
                    continue;
                }
                int n8 = n7 - n3 - 6;
                if (n8 <= 0) continue;
                double d6 = d4 >= 4.0 ? 0.7 + 0.3 * ((double)i2 * d2 + (double)i3 * d3) / (Math.sqrt(n6) * d4) : 0.7;
                d5 += d6 * (double)Math.min(n8, 30);
            }
        }
        return n5 == 0 ? 0.0 : 2.0 * d5 / (double)n5;
    }

    private int L(int n2, int n3) {
        long l5 = (long)n2 << 32 ^ (long)n3 & 0xFFFFFFFFL;
        Integer n4 = this.s.get(l5);
        if (n4 != null) {
            return n4;
        }
        ++this.a;
        int n5 = this.M.z(n2, n3);
        this.s.put(l5, n5);
        return n5;
    }

    private h y(int n2, int n3, int n4) {
        long l5 = (long)n2 << 32 ^ (long)n4 & 0xFFFFFFFFL;
        h h2 = this.B.get(l5);
        if (h2 != null && this.s.getOrDefault(l5, -2147483647) == n3) {
            return h2;
        }
        ++this.a;
        h h3 = this.M.q(n2, n3, n4);
        if (this.s.getOrDefault(l5, -2147483647) == n3) {
            this.B.put(l5, h3);
        }
        return h3 == null ? h.S : h3;
    }

    static {
        int n3;
        int n4;
        F = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        ArrayList<int[]> arrayList = new ArrayList<int[]>();
        for (int i2 = 4; i2 <= 30; ++i2) {
            for (n4 = -5; n4 <= 5; ++n4) {
                for (n3 = -5; n3 <= 5; ++n3) {
                    if (n4 * n4 + n3 * n3 != i2) continue;
                    arrayList.add(new int[]{n4, n3});
                }
            }
        }
        c = (int[][])arrayList.toArray(n2 -> new int[n2][]);
        ArrayList<int[]> arrayList2 = new ArrayList<int[]>();
        for (n4 = -2; n4 <= 2; ++n4) {
            for (n3 = -2; n3 <= 2; ++n3) {
                if (Math.max(Math.abs(n4), Math.abs(n3)) != 2) continue;
                arrayList2.add(new int[]{n4, n3});
            }
        }
        z = (int[][])arrayList2.toArray(n2 -> new int[n2][]);
        x = new double[8][];
        for (int i3 = 0; i3 < 8; ++i3) {
            com.blacklist.loader.features.automation.p.x[i3] = new double[]{Math.cos(0.7853981633974483 * (double)i3), Math.sin(0.7853981633974483 * (double)i3)};
        }
    }

    public static interface f {
        public int z(int var1, int var2);

        public h q(int var1, int var2, int var3);
    }

    public static final class i {
        private final int I;
        private final int R;
        private final int v;
        private final double P;
        private final boolean K;

        public i(int n2, int n3, int n4, double d2, boolean bl) {
            this.I = n2;
            this.R = n3;
            this.v = n4;
            this.P = d2;
            this.K = bl;
        }




        public int Z() {
            return this.I;
        }

        public int X() {
            return this.R;
        }

        public int A() {
            return this.v;
        }

        public double u() {
            return this.P;
        }

        public boolean w() {
            return this.K;
        }
    }

    public static enum h {

        L,
        i,
        B,
        C,
        w,
        S;

    }
}

