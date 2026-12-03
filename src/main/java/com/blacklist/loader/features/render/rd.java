/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.r6;
import com.blacklist.loader.features.render.wp;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongPredicate;

public final class rd {
    private final Map<Long, b> a = new HashMap<Long, b>();
    private final Map<Long, b> g = new HashMap<Long, b>();
    private final Map<Long, Long> x = new HashMap<Long, Long>();
    private final LinkedHashMap<Long, Long> S = new LinkedHashMap();
    public static final int G = 1024;
    private static final long v = 1200L;
    private static final long X = 6000L;
    private final Map<Long, b> d = Collections.unmodifiableMap(this.g);

    public Map<Long, b> H() {
        return Map.copyOf(this.a);
    }

    public void x(long l5) {
        this.x.remove(l5);
    }

    public Map<Long, b> n() {
        return Map.copyOf(this.g);
    }

    public Map<Long, b> E() {
        return this.d;
    }

    public int size() {
        return this.g.size();
    }

    public int tracked() {
        return this.x.size();
    }

    public int l() {
        return this.S.size();
    }

    public boolean S(long l5, long l9, long l10) {
        Long l11 = this.x.get(l5);
        return l11 == null || l9 - l11 >= l10;
    }

    public boolean e(long l5, b b3, boolean bl, long l9) {
        if (this.a.size() >= 1024 && !this.a.containsKey(l5)) {
            return false;
        }
        this.x.put(l5, l9);
        this.a.put(l5, b3);
        return this.y(l5, b3, bl, l9);
    }

    public boolean y(long l5, b b3, boolean bl, long l9) {
        if (!this.a.containsKey(l5)) {
            return false;
        }
        if (!bl) {
            this.g.remove(l5);
            return false;
        }
        boolean bl2 = this.g.put(l5, b3) == null;
        Long l10 = this.S.get(l5);
        if (!bl2 || l10 != null && l9 - l10 < 1200L) {
            return false;
        }
        this.S.remove(l5);
        this.S.put(l5, l9);
        while (this.S.size() > 1024) {
            this.S.remove(this.S.keySet().iterator().next());
        }
        return true;
    }

    public void X(long l5) {
        this.g.remove(l5);
        this.a.remove(l5);
        this.x.remove(l5);
    }

    public void z(LongPredicate longPredicate, long l10) {
        this.a.keySet().removeIf(l5 -> !longPredicate.test((long)l5));
        this.g.keySet().removeIf(l5 -> !longPredicate.test((long)l5));
        this.x.keySet().removeIf(l5 -> !longPredicate.test((long)l5));
        this.S.values().removeIf(l9 -> l10 - l9 >= 6000L);
    }

    public void clear() {
        this.a.clear();
        this.g.clear();
        this.x.clear();
        this.S.clear();
    }

    public static final class b {
        private final int U;
        private final int I;
        private final int t;
        private final int O;
        private final wp S;
        private final r6 g;
        private final List<z> G;

        public b(int n2, int n3, int n4, int n5, wp wp2, r6 r62, List<z> list) {
            list = List.copyOf(list);
            this.U = n2;
            this.I = n3;
            this.t = n4;
            this.O = n5;
            this.S = wp2;
            this.g = r62;
            this.G = list;
        }

        public b(int n2, int n3, int n4, int n5, wp wp2) {
            this(n2, n3, n4, n5, wp2, r6.G, List.of());
        }

        public b(int n2, int n3, int n4, int n5) {
            this(n2, n3, n4, n5, wp.l);
        }

        public boolean T(int n2, int n3) {
            long l5 = (long)this.U + (long)this.I;
            return this.U >= n2 && l5 > 0L && (long)this.U * 100L >= l5 * (long)n3;
        }

        public int e() {
            long l5 = (long)this.U + (long)this.I;
            return l5 == 0L ? 0 : (int)((long)this.U * 100L / l5);
        }




        public int n() {
            return this.U;
        }

        public int O() {
            return this.I;
        }

        public int T() {
            return this.t;
        }

        public int m() {
            return this.O;
        }

        public wp w() {
            return this.S;
        }

        public r6 q() {
            return this.g;
        }

        public List<z> h() {
            return this.G;
        }
    }

    public static final class z {
        private final int u;
        private final int d;
        private final int e;
        private final boolean S;
        private final String x;

        public z(int n2, int n3, int n4, boolean bl, String string) {
            this.u = n2;
            this.d = n3;
            this.e = n4;
            this.S = bl;
            this.x = string;
        }




        public int S() {
            return this.u;
        }

        public int U() {
            return this.d;
        }

        public int p() {
            return this.e;
        }

        public boolean a() {
            return this.S;
        }

        public String Q() {
            return this.x;
        }
    }
}

