/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

public final class mo {
    private long J = -1L;

    public void reset() {
        this.J = -1L;
    }

    public boolean d(boolean bl, boolean bl2, long l5) {
        if (!bl || !bl2) {
            this.reset();
            return false;
        }
        if (this.J < 0L) {
            this.J = l5;
        }
        return l5 - this.J >= 3L;
    }
}

