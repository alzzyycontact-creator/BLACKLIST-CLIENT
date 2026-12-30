package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.HigherLowerRig;

public final class HigherLowerRigRuntime
implements HigherLowerRig {
    private final lc B = new lc();

    public CasinoRig engine() {
        return this.B;
    }

    public void setTarget(String string) {
        mz.Us().setTarget(string);
    }

    public int referenceValue() {
        return mz.Us().W();
    }

    public String pendingLabel() {
        return mz.Us().pendingLabel();
    }

    public int countTemplates() {
        return mz.Us().countTemplates();
    }

    public void close() {
        this.B.close();
    }
}

