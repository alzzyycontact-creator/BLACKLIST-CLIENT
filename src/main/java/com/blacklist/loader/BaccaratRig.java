/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.CasinoGameRig;

public interface BaccaratRig
extends CasinoGameRig {
    public boolean swapBusy();

    public boolean queuePreset(int var1, int[] var2);

    public int dealtCards();

    public int playerTotal();

    public int bankerTotal();

    public String presetText();

    public String pendingLabel();

    public int countTemplates();

    public void setTarget(String var1);

    public void setPresetValues(int[] var1);
}

