/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.BlackjackRig
 *  com.blacklist.loader.CasinoRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.BlackjackRig;
import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.ly;
import com.blacklist.loader.features.donut.mt;

public final class p
implements BlackjackRig {
    private final lc D = new lc();

    public CasinoRig engine() {
        return this.D;
    }

    public String handText(int n2) {
        return ly.P().handText(n2);
    }

    public int countTemplates() {
        return mt.z().countTemplates();
    }

    public void setHandCount(int n2) {
        ly.P().setHandCount(n2);
    }

    public void selectHand(int n2) {
        ly.P().selectHand(n2);
    }

    public int selectedHand() {
        return ly.P().selectedHand();
    }

    public String planText() {
        return ly.P().B();
    }

    public void close() {
        this.D.close();
    }
}

