/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CasinoRig
 *  com.blacklist.loader.RouletteRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.RouletteRig;
import com.blacklist.loader.features.donut.lc;
import com.blacklist.loader.features.donut.lw;
import net.minecraft.item.Item;

public final class m
implements RouletteRig {
    private final lc r = new lc();

    public CasinoRig engine() {
        return this.r;
    }

    public Item normalItem() {
        return lw.n().N;
    }

    public Item triggerItem() {
        return lw.n().k;
    }

    public void setNormalItem(Item item) {
        lw.n().N = item;
    }

    public void setTriggerItem(Item item) {
        lw.n().k = item;
    }

    public boolean armed() {
        return lw.n().S;
    }

    public boolean toggleArm() {
        lw lw2 = lw.n();
        if (lw2.S) {
            lw2.S = false;
        } else {
            lw2.h();
        }
        return lw2.S;
    }

    public void close() {
        this.r.close();
    }
}

