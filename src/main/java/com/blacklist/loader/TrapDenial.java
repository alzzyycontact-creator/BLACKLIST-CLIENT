/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.world.ClientWorld;

public interface TrapDenial
extends AutoCloseable {
    public List<BlockPos> feet(PlayerEntity var1);

    public List<BlockPos> trapCells(List<BlockPos> var1);

    public List<BlockPos> bases(List<BlockPos> var1);

    public List<BlockPos> covered(BlockPos var1, List<BlockPos> var2);

    public boolean crystalSpot(ClientWorld var1, BlockPos var2);

    public boolean open(ClientWorld var1, BlockPos var2);

    public List<BlockPos> candidates(ClientWorld var1, List<BlockPos> var2, List<BlockPos> var3, Vec3d var4);

    @Override
    default public void close() {
    }
}

