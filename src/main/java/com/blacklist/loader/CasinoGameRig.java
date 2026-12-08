/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.loader.CasinoRig;

public interface CasinoGameRig
extends AutoCloseable {
    public CasinoRig engine();

    @Override
    public void close();
}

