/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.AnchorHunter
 */
package com.blacklist.loader.features.automation;

import com.blacklist.bot.AnchorHunter;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class v {
    public static final long n = 12000L;
    public static final long O = 15000L;
    public static final long a = 3000L;
    public static final long M = 60000L;
    public static final int sV = 4;
    public static final int G = 5;
    public static final long[] r = new long[]{10000L, 20000L, 40000L, 60000L};
    public static final long v = 10000L;
    public static final long k = 1500L;
    public static final long z = 3000L;
    public static final long Q = 600L;
    private static final long B = -2305843009213693952L;
    private final ArrayDeque<Long> q = new ArrayDeque();
    private boolean R;
    private long d = -2305843009213693952L;
    private long N = -2305843009213693952L;
    private long S = -2305843009213693952L;
    private long f = -2305843009213693952L;
    private long e = -1L;
    private int E;
    private int g;
    public static final List<String> X = AnchorHunter.REGION_CHOICES;
    public static final List<String> C = List.of("asia", "east", "eu central", "eu west", "oceania", "west");
    public static final long A = 15000L;
    public static final double o = 5.0;
    public static final float w = 8.0f;
    public static final float c = 10.0f;

    public void reset() {
        this.q.clear();
        this.R = false;
        this.f = -2305843009213693952L;
        this.S = -2305843009213693952L;
        this.N = -2305843009213693952L;
        this.d = -2305843009213693952L;
        this.e = -1L;
        this.g = 0;
        this.E = 0;
    }

    public boolean d() {
        return this.R;
    }

    public long B(long l5) {
        this.H(l5);
        long l9 = Math.max(this.S, this.N + 3000L);
        if (this.q.size() >= 4) {
            l9 = Math.max(l9, this.q.peekFirst() + 60000L);
        }
        return l9;
    }

    public boolean O(long l5) {
        return !this.R && l5 >= this.B(l5);
    }

    public void k(long l5) {
        this.H(l5);
        this.q.addLast(l5);
        this.N = l5;
        this.R = true;
        this.d = l5 + 12000L;
    }

    public long S(long l5) {
        return this.R ? Math.max(0L, this.d - l5) : Math.max(0L, this.B(l5) - l5);
    }

    public boolean W(long l5) {
        return this.R && l5 >= this.d;
    }

    public void x(long l5) {
        if (this.R) {
            this.d = Math.max(this.d, l5 + 15000L);
        }
        this.g = 0;
    }

    public boolean F(long l5) {
        this.R = false;
        ++this.g;
        this.S = Math.max(this.S, l5 + this.A());
        return this.g >= 5;
    }

    public void Q(long l5, long l9) {
        this.R = false;
        this.g = 0;
        if (l9 < 0L) {
            this.S = Math.max(this.S, l5 + this.A());
            return;
        }
        this.E = 0;
        this.S = Math.max(l5 + 1L, l5 + l9 + 600L);
        if (this.f != -2305843009213693952L) {
            this.e = Math.clamp(l5 - this.f + l9, 5000, 600000);
        }
    }

    public void D(long l5, long l9) {
        this.R = false;
        this.S = Math.max(this.S, l5 + l9);
    }

    public void b(long l5) {
        this.R = false;
        this.E = 0;
        this.g = 0;
        this.f = l5;
        this.S = this.e > 0L ? l5 + this.e + 600L : -2305843009213693952L;
    }

    public long w() {
        return this.e;
    }

    private long A() {
        return r[Math.min(this.E++, r.length - 1)];
    }

    private void H(long l5) {
        while (!this.q.isEmpty() && l5 - this.q.peekFirst() >= 60000L) {
            this.q.removeFirst();
        }
    }

    public static s l(boolean bl, boolean bl2, boolean bl3, boolean bl4, double d2, long l5, boolean bl5, long l9) {
        boolean bl6;
        if (!bl) {
            return com.blacklist.loader.features.automation.v.s.y;
        }
        if (bl3) {
            return bl4 && d2 >= 12.0 ? com.blacklist.loader.features.automation.v.s.J : com.blacklist.loader.features.automation.v.s.f;
        }
        if (bl2) {
            return com.blacklist.loader.features.automation.v.s.l;
        }
        boolean bl7 = bl6 = l9 >= 0L && l9 < 15000L;
        if (bl5 && d2 <= 5.0 && l5 > 3000L && !bl6) {
            return com.blacklist.loader.features.automation.v.s.h;
        }
        return com.blacklist.loader.features.automation.v.s.f;
    }

    public static boolean d(boolean bl, boolean bl2, double d2, double d3, float f2) {
        return !bl && !bl2 && f2 > 8.0f && d2 <= d3;
    }

    public static boolean O(boolean bl, boolean bl2, float f2) {
        return !bl && !bl2 && f2 > 8.0f;
    }

    public static boolean Y(double d2, boolean bl, boolean bl2, float f2, boolean bl3) {
        boolean bl4;
        boolean bl5 = bl4 = f2 <= 10.0f;
        if (bl3) {
            return d2 <= (double)(bl ? 16 : (bl4 ? 12 : 10));
        }
        if (!bl2 && d2 > 3.0) {
            return false;
        }
        if (bl) {
            return d2 <= 7.0;
        }
        return d2 <= 5.0 || bl4 && d2 <= 8.0;
    }

    public static double[] w(double d2, double d3, List<double[]> list, double d4) {
        double d5 = 0.0;
        double d6 = 0.0;
        for (double[] dArray : list) {
            double d7;
            double d8 = d2 - dArray[0];
            double d9 = Math.hypot(d8, d7 = d3 - dArray[1]);
            if (d9 < 0.001) {
                d8 = 1.0;
                d7 = 0.0;
                d9 = 1.0;
            }
            d5 += d8 / d9 / Math.max(1.0, d9);
            d6 += d7 / d9 / Math.max(1.0, d9);
        }
        double d10 = Math.hypot(d5, d6);
        if (list.isEmpty() || d10 < 1.0E-9) {
            return null;
        }
        return new double[]{d2 + d5 / d10 * d4, d3 + d6 / d10 * d4};
    }

    public static enum s {

        y,
        l,
        f,
        J,
        h;

    }

    public static final class b {
        private final Map<String, Integer> v = new HashMap<String, Integer>();
        private int J;

        public void reset() {
            this.v.clear();
            this.J = 0;
        }

        public String O(String string) {
            String string2;
            String string3 = string2 = string == null ? "" : string.trim().toLowerCase(Locale.ROOT);
            if (C.contains(string2)) {
                return string2;
            }
            for (int i2 = 0; i2 < C.size(); ++i2) {
                String string4 = C.get(Math.floorMod(this.J + i2, C.size()));
                if (this.v.getOrDefault(string4, 0) >= 2) continue;
                this.J = Math.floorMod(this.J + i2 + 1, C.size());
                return string4;
            }
            this.v.clear();
            String string5 = C.get(Math.floorMod(this.J, C.size()));
            this.J = Math.floorMod(this.J + 1, C.size());
            return string5;
        }

        public void i(String string) {
            if (string != null && C.contains(string)) {
                this.v.merge(string, 1, Integer::sum);
            }
        }

        public void C(String string) {
            if (string != null) {
                this.v.remove(string);
            }
        }
    }
}

