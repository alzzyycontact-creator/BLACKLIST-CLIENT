/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.CasinoGameRig;

public interface FishingRig
extends CasinoGameRig {
    public void setRigOn(boolean var1);

    public boolean rigOn();

    public boolean rodHidden();

    public void toggleRodHidden();

    public int rodSlot();
}

