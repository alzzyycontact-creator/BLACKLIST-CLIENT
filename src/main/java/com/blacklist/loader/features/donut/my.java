/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BaccaratRig
 *  com.blacklist.loader.CasinoRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.BaccaratRig;
import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.m7;
import com.blacklist.loader.features.donut.ml;
import com.blacklist.loader.features.donut.mn;

public final class my
implements BaccaratRig {
    private final lc y = new lc();

    public CasinoRig engine() {
        return this.y;
    }

    public boolean swapBusy() {
        return mn.g().v();
    }

    public boolean queuePreset(int n2, int[] nArray) {
        return m7.t().u(n2, nArray);
    }

    public int dealtCards() {
        return ml.W().K();
    }

    public int playerTotal() {
        return ml.W().V();
    }

    public int bankerTotal() {
        return ml.W().C();
    }

    public String presetText() {
        return ml.W().presetText();
    }

    public String pendingLabel() {
        return mn.g().pendingLabel();
    }

    public int countTemplates() {
        return mn.g().countTemplates();
    }

    public void setTarget(String string) {
        ml.W().j(string, mn.g());
    }

    public void setPresetValues(int[] nArray) {
        m7.t().I(nArray);
    }

    public void close() {
        this.y.close();
    }
}

