/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.client.network.ClientPlayerEntity;

public interface FlightControl
extends AutoCloseable {
    public void tick(ClientPlayerEntity var1, boolean var2, double var3, double var5);

    public void release();

    public void serverAbilities();

    @Override
    default public void close() {
        this.release();
    }
}

