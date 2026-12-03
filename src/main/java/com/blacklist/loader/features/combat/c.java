/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import java.util.Objects;
import net.minecraft.util.math.BlockPos;

public final class c {
    private BlockPos v;
    private Object C;
    private Object R;
    private int m;
    private int P;
    private int V;
    private boolean n;

    public BlockPos selection() {
        return this.v;
    }

    public void clear() {
        this.v = null;
        this.R = null;
        this.C = null;
        this.n = false;
    }

    public void select(BlockPos blockPos, Object object, Object object2, int n2) {
        if (!Objects.equals(this.v, blockPos) || this.C != object || this.R != object2 || n2 - this.P != 1) {
            this.v = blockPos == null ? null : blockPos.toImmutable();
            this.C = object;
            this.R = object2;
            this.m = n2;
            this.n = false;
        }
        this.P = n2;
    }

    public boolean ready(int n2, int n3, boolean bl) {
        if (this.v == null || n2 < this.m) {
            return false;
        }
        if (!bl) {
            this.n = false;
            return false;
        }
        if (!this.n) {
            this.n = true;
            this.V = n2;
        }
        return n2 - this.m >= Math.max(2, n3) && n2 - this.V >= 1;
    }
}

