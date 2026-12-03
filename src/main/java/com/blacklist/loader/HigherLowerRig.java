/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.CasinoGameRig;

public interface HigherLowerRig
extends CasinoGameRig {
    public void setTarget(String var1);

    public int referenceValue();

    public String pendingLabel();

    public int countTemplates();
}

