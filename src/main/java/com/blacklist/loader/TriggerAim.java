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

public interface TriggerAim
extends AutoCloseable {
    public Entity target(ClientPlayerEntity var1, ClientWorld var2, boolean var3);

    public boolean valid(Entity var1, ClientPlayerEntity var2, ClientWorld var3, boolean var4);

    public boolean ready(Entity var1, long var2, int var4);

    public void completed(Entity var1, long var2);

    public void clear();

    @Override
    default public void close() {
    }
}

