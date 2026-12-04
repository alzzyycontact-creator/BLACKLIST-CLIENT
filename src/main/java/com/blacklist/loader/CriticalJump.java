/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.client.network.ClientPlayerEntity;

public interface CriticalJump
extends AutoCloseable {
    public boolean steady(ClientPlayerEntity var1);

    public boolean rising(ClientPlayerEntity var1);

    public boolean jump(ClientPlayerEntity var1, boolean var2);

    public boolean falling(ClientPlayerEntity var1);

    @Override
    default public void close() {
    }
}

