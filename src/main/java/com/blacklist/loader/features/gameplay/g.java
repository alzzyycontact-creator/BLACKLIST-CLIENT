/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.gameplay;

public final class g {
    private Object E;
    private long H;
    private long Z;
    private long m = Long.MIN_VALUE;

    public boolean j(Object object, long l5, int n2) {
        if (object == null) {
            this.clear();
            return false;
        }
        if (object != this.E || l5 < this.Z) {
            this.E = object;
            this.H = l5;
            this.m = Long.MIN_VALUE;
        }
        this.Z = l5;
        return l5 != this.m && l5 - this.H >= (long)Math.max(0, n2);
    }

    public void E(Object object, long l5) {
        if (object != this.E) {
            return;
        }
        this.Z = this.m = l5;
        this.H = this.m;
    }

    public void clear() {
        this.E = null;
        this.Z = 0L;
        this.H = 0L;
        this.m = Long.MIN_VALUE;
    }
}

