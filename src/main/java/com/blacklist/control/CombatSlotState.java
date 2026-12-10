/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.control;

public final class CombatSlotState {
    private int b = -1;
    private int W = -1;

    public boolean holding() {
        return this.W >= 0;
    }

    public boolean owns(int n) {
        return this.holding() && n == this.W;
    }

    public void take(int n, int n2) {
        if (n < 0 || n > 8 || n2 < 0 || n2 > 8) {
            throw new IllegalArgumentException("Hotbar slot");
        }
        if (!this.holding()) {
            this.b = n;
        }
        this.W = n2;
    }

    public int restore(int n, boolean bl) {
        int n2 = bl && n == this.W && this.b != this.W ? this.b : -1;
        this.clear();
        return n2;
    }

    public void clear() {
        this.W = -1;
        this.b = -1;
    }
}

