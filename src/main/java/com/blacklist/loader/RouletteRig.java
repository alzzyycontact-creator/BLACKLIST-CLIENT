package com.blacklist.loader;

import net.minecraft.item.Item;

public interface RouletteRig
extends CasinoGameRig {
    public Item normalItem();

    public Item triggerItem();

    public void setNormalItem(Item var1);

    public void setTriggerItem(Item var1);

    public boolean armed();

    public boolean toggleArm();
}

