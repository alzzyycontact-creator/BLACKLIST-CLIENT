/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CasinoRig
 *  com.blacklist.loader.FiftyFiftyRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.FiftyFiftyRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.m2;

public final class u
implements FiftyFiftyRig {
    private final lc A = new lc();

    public CasinoRig engine() {
        return this.A;
    }

    public void choose(int n2) {
        m2.S().choose(n2);
    }

    public boolean connected() {
        return m2.S().connected();
    }

    public void close() {
        this.A.close();
    }
}

