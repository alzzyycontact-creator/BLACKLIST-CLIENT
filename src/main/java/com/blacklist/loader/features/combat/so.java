/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

public final class so {
    private z d = z.U;
    private boolean Q;
    private boolean a;
    private long s;
    private long v;
    private int F;

    public z K() {
        return this.d;
    }

    public boolean active() {
        return this.d != z.U;
    }

    public void L(long l5) {
        this.clear();
        this.a = true;
        this.v = l5 + 250000000L;
    }

    public boolean Y(long l5) {
        if (this.a && l5 - this.v >= 0L) {
            this.a = false;
        }
        return !this.a;
    }

    public void P(long l5, long l9, boolean bl) {
        if (this.active()) {
            throw new IllegalStateException("Rod attempt already active");
        }
        this.Q = bl;
        this.s = l5 + l9;
        this.F = 0;
        this.d = z.t;
    }

    public r J(long l5, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5) {
        if (!this.active()) {
            return r.l;
        }
        if (l5 - this.s >= 0L || ++this.F >= 60) {
            return r.M;
        }
        if (this.d == z.t) {
            if (!bl) {
                return r.l;
            }
            this.d = z.x;
        }
        if (!bl || bl3) {
            return r.M;
        }
        if (this.d == z.h) {
            return r.l;
        }
        if (bl2) {
            if (!this.Q) {
                return r.M;
            }
            this.d = z.E;
            return r.x;
        }
        if (bl4 || bl5) {
            return r.M;
        }
        return r.l;
    }

    public void p() {
        if (this.d != z.E) {
            throw new IllegalStateException("No confirmed rod hook");
        }
        this.d = z.h;
    }

    public void clear() {
        this.d = z.U;
        this.a = false;
        this.F = 0;
    }

    public static enum z {

        U,
        t,
        x,
        E,
        h;

    }

    public static enum r {

        l,
        M,
        x;

    }

    public static final class u {
        private long m;
        private boolean P;

        public boolean v(long l5) {
            return !this.P || l5 - this.m >= 0L;
        }

        public void R(long l5, long l9) {
            this.m = l5 + l9;
            this.P = true;
        }

        public void h(long l5, long l9) {
            this.m = l5 + l9;
            this.P = true;
        }

        public void clear() {
            this.P = false;
        }
    }
}

