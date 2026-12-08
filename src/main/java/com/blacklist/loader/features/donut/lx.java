/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CasinoRig
 *  com.blacklist.loader.HigherLowerRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.HigherLowerRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.mz;

public final class lx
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

