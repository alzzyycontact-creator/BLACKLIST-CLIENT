/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.decoration.EndCrystalEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;

public interface CrystalRemoval
extends AutoCloseable {
    public boolean removeHit(PlayerEntity var1, EndCrystalEntity var2, ClientWorld var3);

    @Override
    default public void close() {
    }
}

