/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.gameplay;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class q {
    private final ArrayDeque<d> z = new ArrayDeque();
    private final int v;
    private boolean P;

    public q(int n2) {
        if (n2 < 1) {
            throw new IllegalArgumentException("capacity");
        }
        this.v = n2;
    }

    public boolean b(long l5, long l9, Runnable runnable) {
        if (l9 < 0L) {
            throw new IllegalArgumentException("duration");
        }
        if (this.P || this.z.size() >= this.v) {
            return false;
        }
        this.z.addLast(new d(l5 + l9, Objects.requireNonNull(runnable)));
        return true;
    }

    public int x() {
        return this.z.size();
    }

    public boolean X() {
        return this.P;
    }

    public void C() {
        this.z.clear();
    }

    public void V(long l5, boolean bl, BooleanSupplier booleanSupplier) {
        if (this.P) {
            return;
        }
        this.P = true;
        try {
            while (!this.z.isEmpty() && booleanSupplier.getAsBoolean() && (bl || l5 - this.z.peekFirst().S() >= 0L)) {
                this.z.removeFirst().W().run();
            }
            if (!booleanSupplier.getAsBoolean()) {
                this.z.clear();
            }
        }
        catch (Error | RuntimeException throwable) {
            this.z.clear();
            throw throwable;
        }
        finally {
            this.P = false;
        }
    }

    private static final class d {
        private final long g;
        private final Runnable Q;

        private d(long l5, Runnable runnable) {
            this.g = l5;
            this.Q = runnable;
        }




        public long S() {
            return this.g;
        }

        public Runnable W() {
            return this.Q;
        }
    }
}

