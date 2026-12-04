/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CasinoRig
 *  com.blacklist.loader.PaperRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.PaperRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.s;

public final class lr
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

