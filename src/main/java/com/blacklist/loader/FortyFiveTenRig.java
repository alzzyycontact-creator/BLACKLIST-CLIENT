/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Item
 */
package com.blacklist.loader;

import com.blacklist.loader.CasinoGameRig;
import net.minecraft.item.Item;

public interface FortyFiveTenRig
extends CasinoGameRig {
    public int[] slotTargets();

    public void applySlotTargets(int[] var1);

    public Item item(int var1);

    public void setItem(int var1, Item var2);

    public void setWinner(String var1);

    public Item winnerItem();
}

