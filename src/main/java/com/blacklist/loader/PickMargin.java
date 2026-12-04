/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.entity.Entity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface PickMargin
extends AutoCloseable {
    public float margin(Entity var1, ClientPlayerEntity var2, ClientWorld var3, boolean var4, boolean var5, float var6);

    @Override
    default public void close() {
    }
}

