/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CasinoRig
 *  com.blacklist.loader.FishingRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.FishingRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.me;

public final class m5
implements FishingRig {
    private final lc Q = new lc();

    public CasinoRig engine() {
        return this.Q;
    }

    public void setRigOn(boolean bl) {
        me.z().setRigOn(bl);
    }

    public boolean rigOn() {
        return me.z().a;
    }

    public boolean rodHidden() {
        return me.z().C;
    }

    public void toggleRodHidden() {
        me.z().E();
    }

    public int rodSlot() {
        return me.z().o();
    }

    public void close() {
        this.Q.close();
    }
}

