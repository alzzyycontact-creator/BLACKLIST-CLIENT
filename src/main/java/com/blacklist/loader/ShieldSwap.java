/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface ShieldSwap
extends AutoCloseable {
    public boolean blocks(ClientPlayerEntity var1, PlayerEntity var2);

    public int axe(ClientPlayerEntity var1);

    public void hit(PlayerEntity var1);

    public boolean retry(ClientWorld var1);

    public void clear();

    @Override
    default public void close() {
        this.clear();
    }
}

