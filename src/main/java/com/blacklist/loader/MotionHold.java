/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.client.network.ClientPlayerEntity;

public interface MotionHold
extends AutoCloseable {
    public boolean holds(ClientPlayerEntity var1);

    @Override
    default public void close() {
    }
}

