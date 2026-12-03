/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

final class mx {
    static final int A = 32768;
    private Object V;
    private long u;
    private long Z = mx.z(0);
    private long M;
    private long b;
    private long s;
    private long R;
    private long n;
    private int k;
    private int q;

    mx() {
    }

    static long z(int n2) {
        return Math.max(15000L, Math.min(60000L, 5000L + 6L * (long)Math.max(0, n2)));
    }

    void u(int n2) {
        this.Z = mx.z(n2);
    }

    boolean S(long l5) {
        return System.nanoTime() - l5 > 4L * this.Z * 1000000L;
    }

    boolean O() {
        return this.I(System.nanoTime());
    }

    boolean I(long l5) {
        return l5 - this.u > this.Z * 1000000L;
    }

    void S(Object object, int n2, long l5) {
        this.u(object, n2, n2, l5);
    }

    void u(Object object, int n2, int n3, long l5) {
        this.u = System.nanoTime();
        this.V = object;
        this.k = n2;
        this.q = n3;
        this.M = l5;
        this.n = 0L;
        this.R = 0L;
        this.s = 0L;
        this.b = 0L;
    }

    void f(Object object, long l5, boolean bl, int n2, boolean bl2) {
        if (object != this.V || l5 <= this.M) {
            return;
        }
        if (bl) {
            this.b = l5;
        }
        if (n2 == this.k) {
            this.s = l5;
        }
        if (n2 == this.q) {
            this.n = l5;
        }
        if (bl2) {
            this.R = l5;
        }
    }

    boolean a() {
        return this.b > this.M || this.s > this.M && this.n > this.M && this.R > this.M;
    }

    boolean S() {
        return this.b > this.M;
    }

    boolean N(boolean bl) {
        return this.a() && bl;
    }

    boolean s(boolean bl, boolean bl2, boolean bl3) {
        return this.N(bl && bl2 && bl3);
    }

    String z() {
        return "issued=" + this.M + " full=" + this.b + " slot=" + this.s + " other=" + this.n + " cursor=" + this.R;
    }
}

