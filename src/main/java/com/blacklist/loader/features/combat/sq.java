/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ClickCadence
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.ClickCadence;
import com.blacklist.loader.features.combat.si;
import java.util.concurrent.ThreadLocalRandom;

public final class sq
implements ClickCadence {
    private final si N = new si();
    private final si m = new si();
    private boolean L;

    public boolean ready(boolean bl, long l5) {
        return (bl ? this.m : this.N).r(l5);
    }

    public void completed(boolean bl, long l5, double d2, double d3) {
        (bl ? this.m : this.N).S(l5, d2, d3, ThreadLocalRandom.current().nextDouble());
        this.L = !bl;
    }

    public boolean preferRight() {
        return this.L;
    }

    public void clear(boolean bl) {
        (bl ? this.m : this.N).clear();
    }

    public void clear() {
        this.N.clear();
        this.m.clear();
    }

    public void reset() {
        this.clear();
        this.L = false;
    }
}

