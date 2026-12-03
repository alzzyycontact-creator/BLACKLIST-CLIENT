/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public interface TrapPlan
extends AutoCloseable {
    public List<BlockPos> positions(PlayerEntity var1, Vec3d var2, String var3, double var4, boolean var6);

    public boolean openRoof(List<BlockPos> var1, String var2);

    public List<BlockPos> roofSupports(List<BlockPos> var1, Vec3d var2);

    public BlockPos selection();

    public void select(BlockPos var1, Object var2, Object var3, int var4);

    public boolean ready(int var1, int var2, boolean var3);

    public float[] turn(int var1, float var2, float var3, float var4, float var5, double var6);

    public void clearPreview();

    public void clear();

    @Override
    default public void close() {
        this.clear();
    }
}

