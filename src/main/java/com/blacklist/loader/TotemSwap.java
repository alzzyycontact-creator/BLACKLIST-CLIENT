/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.client.network.ClientPlayerEntity;

public interface TotemSwap
extends AutoCloseable {
    public int sword(ClientPlayerEntity var1);

    public boolean due(long var1, long var3, double var5);

    @Override
    default public void close() {
    }
}

