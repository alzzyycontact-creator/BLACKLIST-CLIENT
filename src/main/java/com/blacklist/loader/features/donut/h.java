package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.HorseRaceRig;

public final class h
implements HorseRaceRig {
    private final lc u = new lc();

    private static mb r() {
        return mb.R;
    }

    public CasinoRig engine() {
        return this.u;
    }

    public String choiceName(int n2) {
        return h.r().choiceName(n2);
    }

    public void choose(int n2) {
        mb mb2 = h.r();
        mb2.choose(n2);
        mb2.i(true);
    }

    public String status() {
        return h.r().status();
    }

    public void close() {
        this.u.close();
    }
}

