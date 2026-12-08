/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.CasinoGameRig;

public interface EvenOddRig
extends CasinoGameRig {
    public void setParity(boolean var1);

    public String pendingLabel();

    public int countTemplates();
}

