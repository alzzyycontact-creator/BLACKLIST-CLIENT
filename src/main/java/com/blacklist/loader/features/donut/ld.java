/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CasinoRig
 *  com.blacklist.loader.FortyFiveTenRig
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.FortyFiveTenRig;
import com.blacklist.loader.features.donut.c;
import com.blacklist.loader.features.donut.lc;
import net.minecraft.item.Item;

public final class ld
implements FortyFiveTenRig {
    private final lc v = new lc();

    public CasinoRig engine() {
        return this.v;
    }

    public int[] slotTargets() {
        return c.q().K();
    }

    public void applySlotTargets(int[] nArray) {
        c.q().Y(nArray);
    }

    public Item item(int n2) {
        c c2 = c.q();
        return n2 == 0 ? c2.B : (n2 == 1 ? c2.v : c2.J);
    }

    public void setItem(int n2, Item item2) {
        c c2 = c.q();
        if (n2 == 0) {
            c2.B = item2;
        } else if (n2 == 1) {
            c2.v = item2;
        } else {
            c2.J = item2;
        }
    }

    public void setWinner(String string) {
        c c2 = c.q();
        c2.Q = switch (string) {
            case "Second" -> c.e.A;
            case "Middle" -> c.e.t;
            default -> c.e.q;
        };
    }

    public Item winnerItem() {
        c c2 = c.q();
        return switch (c2.Q) {
            default -> throw new MatchException(null, null);
            case q -> c2.B;
            case A -> c2.v;
            case t -> c2.J;
        };
    }

    public void close() {
        this.v.close();
    }
}

