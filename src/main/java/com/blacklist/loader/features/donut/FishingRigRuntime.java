package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.FishingRig;

public final class FishingRigRuntime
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

