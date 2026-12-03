/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.gameplay;

public final class mm {
    public static final int h = 30;
    private l P = l.B;
    private boolean U;
    private long a;
    private long W;
    private long z = -1L;

    public l S() {
        return this.P;
    }

    public boolean Q() {
        return this.P != l.B;
    }

    public boolean press() {
        if (this.Q()) {
            return false;
        }
        this.U = true;
        return true;
    }

    public boolean H() {
        boolean bl = this.U;
        this.U = false;
        return bl;
    }

    public void D(long l5) {
        if (this.z < 0L) {
            this.z = l5;
        }
    }

    public boolean a() {
        return this.z >= 0L;
    }

    public boolean s(long l5) {
        return this.z >= 0L && l5 - this.z > 30L;
    }

    public void I() {
        this.z = -1L;
    }

    public void j(long l5, int n2) {
        if (this.Q()) {
            throw new IllegalStateException("Pearl catch already active");
        }
        this.U = false;
        this.z = -1L;
        this.P = l.R;
        this.a = l5 + (long)n2;
    }

    public void K(long l5, int n2) {
        if (this.P != l.R) {
            throw new IllegalStateException("No pearl throw pending");
        }
        this.P = l.c;
        this.W = l5;
        this.a = l5 + (long)n2;
    }

    public void Z(long l5, int n2) {
        if (this.P != l.c) {
            throw new IllegalStateException("No wind charge pending");
        }
        this.a = l5 + (long)n2;
    }

    public void P() {
        if (this.P != l.c) {
            throw new IllegalStateException("No wind charge pending");
        }
        this.P = l.B;
    }

    public long h(long l5) {
        return this.P == l.c ? l5 - this.W : -1L;
    }

    public boolean m(long l5) {
        return this.Q() && l5 - this.a >= 0L;
    }

    public void clear() {
        this.P = l.B;
        this.U = false;
        this.z = -1L;
    }

    public static enum l {

        B,
        R,
        c;

    }
}

