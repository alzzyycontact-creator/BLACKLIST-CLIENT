package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.MexicanJackRig;

public final class MexicanJackRigRuntime
implements MexicanJackRig {
    private final lc C = new lc();

    public CasinoRig engine() {
        return this.C;
    }

    public void setTarget(String string) {
        lh.S().a(string, m3.c());
    }

    public String playerLabel() {
        return lh.S().e();
    }

    public String dealerLabel() {
        return lh.S().Q();
    }

    public int next() {
        return lh.S().A();
    }

    public int countTemplates() {
        return m3.c().countTemplates();
    }

    public void close() {
        this.C.close();
    }
}

