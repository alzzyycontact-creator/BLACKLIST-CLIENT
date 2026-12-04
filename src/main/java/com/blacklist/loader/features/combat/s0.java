/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.ArrayDeque;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class s0 {
    private final ArrayDeque<Runnable> e = new ArrayDeque();
    private final int n;
    private long Y;
    private boolean o;
    private boolean m;

    public s0(int n2) {
        if (n2 < 1) {
            throw new IllegalArgumentException("capacity");
        }
        this.n = n2;
    }

    public void r(long l5, long l9) {
        if (this.o || this.m || !this.e.isEmpty() || l9 < 0L) {
            throw new IllegalStateException("Invalid hold start");
        }
        this.Y = l5 + l9;
        this.o = true;
    }

    public boolean i(Runnable runnable) {
        if (!this.o || this.m || this.e.size() >= this.n) {
            return false;
        }
        this.e.addLast(Objects.requireNonNull(runnable));
        return true;
    }

    public boolean I(long l5) {
        return this.o && l5 - this.Y >= 0L;
    }

    public boolean holding() {
        return this.o;
    }

    public boolean replaying() {
        return this.m;
    }

    public int P() {
        return this.e.size();
    }

    public void l(BooleanSupplier booleanSupplier) {
        if (this.m) {
            return;
        }
        this.o = false;
        this.m = true;
        try {
            while (!this.e.isEmpty() && booleanSupplier.getAsBoolean()) {
                this.e.removeFirst().run();
            }
        }
        finally {
            this.e.clear();
            this.m = false;
            this.Y = 0L;
        }
    }

    public void q() {
        this.e.clear();
        this.o = false;
        this.Y = 0L;
    }
}

