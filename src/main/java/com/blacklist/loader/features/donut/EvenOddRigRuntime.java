package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.EvenOddRig;

public final class EvenOddRigRuntime
implements EvenOddRig {
    private final lc P = new lc();

    public CasinoRig engine() {
        return this.P;
    }

    public void setParity(boolean bl) {
        md md2 = md.XL();
        md2.X(bl ? 1 : 0);
        md2.U();
    }

    public String pendingLabel() {
        return md.XL().pendingLabel();
    }

    public int countTemplates() {
        return md.XL().countTemplates();
    }

    public void close() {
        this.P.close();
    }
}

