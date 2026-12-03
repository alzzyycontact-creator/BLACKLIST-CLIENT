/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import net.minecraft.util.math.BlockPos;

public final class s4 {
    private final Map<Integer, Long> C = new HashMap<Integer, Long>();
    private BlockPos r;
    private long Q;
    private long o;
    private long n;

    public void z(long l5, IntPredicate intPredicate, Predicate<BlockPos> predicate) {
        this.C.entrySet().removeIf(entry -> l5 >= (Long)entry.getValue() || !intPredicate.test((Integer)entry.getKey()));
        if (this.r != null && (l5 >= this.Q || predicate.test(this.r))) {
            this.r = null;
        }
    }

    public boolean y(long l5, int n2) {
        return l5 >= this.o && !this.C.containsKey(n2);
    }

    public boolean e(long l5) {
        return l5 >= this.n && this.r == null && this.C.isEmpty();
    }

    public boolean f() {
        return !this.C.isEmpty();
    }

    public boolean a() {
        return this.r != null;
    }

    public void g(long l5, int n2, int n3) {
        this.c(l5, n2, n3, 10);
    }

    public void H(long l5, BlockPos blockPos, int n2, boolean bl) {
        this.F(l5, blockPos, n2, bl, 10);
    }

    public void c(long l5, int n2, int n3, int n4) {
        this.o = l5 + (long)Math.max(1, n3);
        this.C.put(n2, l5 + (long)Math.clamp((long)n4, 2, 40));
    }

    public void F(long l5, BlockPos blockPos, int n2, boolean bl, int n3) {
        this.n = l5 + (long)Math.max(1, n2);
        if (bl) {
            this.r = blockPos.toImmutable();
            this.Q = l5 + (long)Math.clamp((long)n3, 2, 40);
        }
    }

    public void S(long l5, int n2) {
        this.n = l5 + (long)Math.max(1, n2);
    }

    public void clear() {
        this.C.clear();
        this.r = null;
        this.Q = 0L;
        this.n = 0L;
        this.o = 0L;
    }
}

