/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.Item
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public interface WebPlan
extends AutoCloseable {
    public List<BlockPos> feet(PlayerEntity var1, ClientWorld var2, double var3);

    public List<BlockPos> trapFeet(List<BlockPos> var1, List<BlockPos> var2);

    public Cells cells(List<BlockPos> var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6);

    public Item sign(ClientPlayerEntity var1);

    @Override
    default public void close() {
    }

    public record Cells(List<BlockPos> webs, List<BlockPos> signs) {
    }
}

