/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public final class v {
    public static final int I = 8;
    public static final int y = 40;
    private final List<p> k = new ArrayList<p>(8);

    public void h(BlockPos blockPos, long l5, int n2) {
        this.k.removeIf(p2 -> p2.w.equals(blockPos));
        if (this.k.size() == 8) {
            this.k.remove(0);
        }
        this.k.add(new p(blockPos.toImmutable(), l5, Math.max(0, n2)));
    }

    public List<BlockPos> p() {
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(this.k.size());
        for (p p2 : this.k) {
            arrayList.add(p2.w);
        }
        return arrayList;
    }

    public j Q(BlockPos blockPos, boolean bl, long l5, int n2) {
        p p2 = this.W(blockPos);
        if (p2 == null) {
            return j.l;
        }
        if (!bl) {
            if (p2.i < 0L && l5 - p2.D <= 40L) {
                return j.i;
            }
            this.k.remove(p2);
            return j.l;
        }
        if (p2.i < 0L) {
            p2.i = Math.max(l5 + (long)p2.y, p2.D + 1L);
        }
        if (l5 >= p2.i + (long)Math.max(1, n2)) {
            this.k.remove(p2);
            return j.l;
        }
        return l5 >= p2.i ? j.s : j.i;
    }

    public long n(BlockPos blockPos, long l5) {
        p p2 = this.W(blockPos);
        return p2 == null ? -1L : l5 - p2.D;
    }

    public void X(BlockPos blockPos) {
        this.k.removeIf(p2 -> p2.w.equals(blockPos));
    }

    public boolean isEmpty() {
        return this.k.isEmpty();
    }

    public void clear() {
        this.k.clear();
    }

    private p W(BlockPos blockPos) {
        for (p p2 : this.k) {
            if (!p2.w.equals(blockPos)) continue;
            return p2;
        }
        return null;
    }

    private static final class p {
        final BlockPos w;
        final long D;
        final int y;
        long i = -1L;

        p(BlockPos blockPos, long l5, int n2) {
            this.w = blockPos;
            this.D = l5;
            this.y = n2;
        }
    }

    public static enum j {

        i,
        s,
        l;

    }
}

