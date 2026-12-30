package com.blacklist.loader.features.donut;

import com.blacklist.loader.ArmorGameRig;
import com.blacklist.loader.CasinoRig;

public final class ArmorGameRigRuntime
implements ArmorGameRig {
    private final lc O = new lc();

    private static mb s() {
        return mb.e;
    }

    public CasinoRig engine() {
        return this.O;
    }

    public String choiceName(int n2) {
        return ArmorGameRigRuntime.s().choiceName(n2);
    }

    public void choose(int n2) {
        mb mb2 = ArmorGameRigRuntime.s();
        mb2.choose(n2);
        mb2.i(true);
    }

    public String status() {
        return ArmorGameRigRuntime.s().status();
    }

    public void close() {
        this.O.close();
    }
}

