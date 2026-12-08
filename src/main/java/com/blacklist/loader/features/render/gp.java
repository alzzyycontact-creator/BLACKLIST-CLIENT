/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class gp {
    public static final int k = 2048;
    public static final int j = 2048;
    public static final int H = 64;
    public static final long h = 600L;
    private final LinkedHashMap<Long, x> i = new LinkedHashMap();
    private final ArrayDeque<n> e = new ArrayDeque();
    private long y = Long.MIN_VALUE;
    private int X;
    private long d;
    private long I;
    private long Y;
    private long C;
    private long n;
    private long v;
    private long m;
    private long x;
    private long V;

    public void clear() {
        this.i.clear();
        this.e.clear();
        this.y = Long.MIN_VALUE;
        this.X = 0;
        this.V = 0L;
        this.x = 0L;
        this.m = 0L;
        this.v = 0L;
        this.n = 0L;
        this.C = 0L;
        this.Y = 0L;
        this.I = 0L;
        this.d = 0L;
    }

    public void D() {
        ++this.d;
    }

    public boolean a(long l5) {
        if (this.y != l5) {
            this.y = l5;
            this.X = 0;
        }
        return this.X < 2048;
    }

    public void x(p p2, long l5) {
        this.v += Math.max(0L, l5);
        if (p2 == p.X) {
            this.I += Math.max(0L, l5);
        }
    }

    private void j(n n2) {
        if (this.e.size() == 64) {
            this.e.removeFirst();
            ++this.V;
        }
        this.e.addLast(n2);
    }

    public void b(long l5, long l9, String string, boolean bl, boolean bl2, p p2, long l10) {
        if (p2 == p.X) {
            ++this.I;
        }
        if (!this.a(l10)) {
            ++this.v;
            return;
        }
        ++this.X;
        x x2 = this.i.get(l5);
        if (x2 != null && l10 - x2.tick() >= 600L) {
            this.i.remove(l5);
            ++this.x;
            x2 = null;
        }
        if (x2 == null && !bl) {
            return;
        }
        if (bl) {
            ++this.Y;
        }
        if (x2 == null && bl) {
            this.j(new n(l5, l9, "<not previously observed>", string, "identifying state received", p2, l10));
        }
        if (x2 != null && !x2.C().equals(string)) {
            String string2;
            if (x2.b() && !bl) {
                if (bl2) {
                    ++this.C;
                    string2 = "clue to terrain, cause unknown";
                } else {
                    ++this.n;
                    string2 = "clue replaced, cause unknown";
                }
            } else {
                string2 = bl ? (x2.b() ? "identifying state changed" : "identifying state received again") : null;
            }
            if (string2 != null) {
                this.j(new n(l5, l9, x2.C(), string, string2, p2, l10));
            }
        }
        if (x2 == null && this.i.size() == 2048) {
            this.i.remove(this.i.keySet().iterator().next());
            ++this.m;
        }
        this.i.put(l5, new x(l9, string, bl, l10));
    }

    public void Y(long l5) {
        this.i.values().removeIf(x2 -> {
            if (l5 - x2.tick() < 600L) {
                return false;
            }
            ++this.x;
            return true;
        });
        this.e.removeIf(n2 -> {
            if (l5 - n2.tick() < 600L) {
                return false;
            }
            ++this.V;
            return true;
        });
    }

    public void p(long l5) {
        this.i.values().removeIf(x2 -> x2.m() == l5);
        this.e.removeIf(n2 -> n2.q() == l5);
    }

    public List<Long> r(long l5) {
        return this.i.entrySet().stream().filter(entry -> ((x)entry.getValue()).m() == l5).map(Map.Entry::getKey).toList();
    }

    public List<n> Q(int n2) {
        ArrayList<n> arrayList = new ArrayList<n>();
        for (int i2 = 0; i2 < Math.max(0, n2) && !this.e.isEmpty(); ++i2) {
            arrayList.add(this.e.removeFirst());
        }
        return List.copyOf(arrayList);
    }

    public j B() {
        return new j(this.d, this.I, this.Y, this.C, this.n, this.v, this.m, this.x, this.V, this.i.size());
    }

    public static enum p {

        N,
        X;

    }

    private static final class x {
        private final long K;
        private final String R;
        private final boolean z;
        private final long i;

        private x(long l5, String string, boolean bl, long l9) {
            this.K = l5;
            this.R = string;
            this.z = bl;
            this.i = l9;
        }




        public long m() {
            return this.K;
        }

        public String C() {
            return this.R;
        }

        public boolean b() {
            return this.z;
        }

        public long tick() {
            return this.i;
        }
    }

    public static final class n {
        private final long A;
        private final long V;
        private final String M;
        private final String R;
        private final String i;
        private final p m;
        private final long W;

        public n(long l5, long l9, String string, String string2, String string3, p p2, long l10) {
            this.A = l5;
            this.V = l9;
            this.M = string;
            this.R = string2;
            this.i = string3;
            this.m = p2;
            this.W = l10;
        }




        public long e() {
            return this.A;
        }

        public long q() {
            return this.V;
        }

        public String Y() {
            return this.M;
        }

        public String E() {
            return this.R;
        }

        public String s() {
            return this.i;
        }

        public p K() {
            return this.m;
        }

        public long tick() {
            return this.W;
        }
    }

    public static final class j {
        private final long j;
        private final long g;
        private final long v;
        private final long d;
        private final long S;
        private final long s;
        private final long r;
        private final long O;
        private final long D;
        private final int x;

        public j(long l5, long l9, long l10, long l11, long l12, long l13, long l14, long l15, long l16, int n2) {
            this.j = l5;
            this.g = l9;
            this.v = l10;
            this.d = l11;
            this.S = l12;
            this.s = l13;
            this.r = l14;
            this.O = l15;
            this.D = l16;
            this.x = n2;
        }




        public long F() {
            return this.j;
        }

        public long l() {
            return this.g;
        }

        public long N() {
            return this.v;
        }

        public long o() {
            return this.d;
        }

        public long J() {
            return this.S;
        }

        public long T() {
            return this.s;
        }

        public long C() {
            return this.r;
        }

        public long Z() {
            return this.O;
        }

        public long Y() {
            return this.D;
        }

        public int tracked() {
            return this.x;
        }
    }
}

