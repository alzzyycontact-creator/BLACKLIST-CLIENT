package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.PaperRig;

public final class PaperRigRuntime
implements PaperRig {
    private final lc k = new lc();

    public CasinoRig engine() {
        return this.k;
    }

    public boolean hasLearnedItems(boolean bl) {
        return s.R().hasLearnedItems(bl);
    }

    public boolean setUniversalItems(boolean bl) {
        return s.R().setUniversalItems(bl);
    }

    public void setTarget(String string) {
        s.R().setTarget(string);
    }

    public void close() {
        this.k.close();
    }
}

