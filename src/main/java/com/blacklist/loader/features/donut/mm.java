/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ArmorGameRig
 *  com.blacklist.loader.CasinoRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.ArmorGameRig;
import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.mb;

public final class mm
implements ArmorGameRig {
    private final lc O = new lc();

    private static mb s() {
        return mb.e;
    }

    public CasinoRig engine() {
        return this.O;
    }

    public String choiceName(int n2) {
        return mm.s().choiceName(n2);
    }

    public void choose(int n2) {
        mb mb2 = mm.s();
        mb2.choose(n2);
        mb2.i(true);
    }

    public String status() {
        return mm.s().status();
    }

    public void close() {
        this.O.close();
    }
}

