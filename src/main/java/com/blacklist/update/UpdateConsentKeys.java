/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.update;

import java.util.HashSet;
import java.util.Set;
import java.util.function.IntPredicate;

public final class UpdateConsentKeys {
    private static final int[] f = new int[]{32, 257, 335};
    private final Set<Integer> U = new HashSet<Integer>();

    public void begin(IntPredicate intPredicate) {
        this.U.clear();
        for (int n : f) {
            if (!intPredicate.test(n)) continue;
            this.U.add(n);
        }
    }

    public boolean press(int n) {
        for (int n2 : f) {
            if (n != n2) continue;
            return this.U.add(n);
        }
        return true;
    }

    void release(int n) {
        this.U.remove(n);
    }

    public void reconcile(IntPredicate intPredicate) {
        this.U.removeIf(n -> !intPredicate.test((int)n));
    }
}

