/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.HashMap;
import java.util.Map;

public final class d {
    public static final int j = 10;
    private final Map<Integer, e> U = new HashMap<Integer, e>();

    public void a(int n2, long l5, boolean bl) {
        e e2 = this.U.get(n2);
        boolean bl2 = e2 != null && e2.X() && l5 < e2.F() + 10L;
        this.U.put(n2, new e(l5, bl, bl2 && e2.m(), false));
    }

    public void A(int n2, long l5, int n3, boolean bl) {
        this.U.put(n2, new e(l5 + (long)Math.clamp((long)n3, 0, 10), bl, bl, true));
    }

    public void m(int n2, long l5) {
        e e2 = this.U.get(n2);
        if (e2 != null && d.w(e2, l5, 0, 0)) {
            this.U.put(n2, new e(e2.F(), e2.Y(), true, e2.X()));
        }
    }

    public w E(int n2, long l5, int n3, int n4) {
        e e2 = this.U.get(n2);
        if (e2 == null || !d.w(e2, l5, n3, n4)) {
            return w.W;
        }
        return e2.Y() || e2.m() ? w.C : w.p;
    }

    public boolean T(int n2, long l5, int n3, int n4) {
        return this.E(n2, l5, n3, n4) == w.p;
    }

    public long g(int n2, long l5, int n3, int n4) {
        e e2 = this.U.get(n2);
        return e2 == null ? 0L : Math.max(0L, d.h(e2, n3, n4) - l5);
    }

    public boolean p(int n2, long l5) {
        e e2 = this.U.get(n2);
        return e2 != null && l5 < e2.F() + 10L + 1L;
    }

    public void R(long l5) {
        this.U.values().removeIf(e2 -> l5 >= e2.F() + 10L + 1L);
    }

    public void clear() {
        this.U.clear();
    }

    private static long h(e e2, int n2, int n3) {
        return Math.max(e2.F() + 1L, e2.F() + 10L - (long)Math.clamp((long)n2, 0, 10) + (long)n3);
    }

    private static boolean w(e e2, long l5, int n2, int n3) {
        return l5 < d.h(e2, n2, n3);
    }

    private static final class e {
        private final long a;
        private final boolean I;
        private final boolean q;
        private final boolean j;

        private e(long l5, boolean bl, boolean bl2, boolean bl3) {
            this.a = l5;
            this.I = bl;
            this.q = bl2;
            this.j = bl3;
        }




        public long F() {
            return this.a;
        }

        public boolean Y() {
            return this.I;
        }

        public boolean m() {
            return this.q;
        }

        public boolean X() {
            return this.j;
        }
    }

    public static enum w {

        W,
        p,
        C;

    }
}

