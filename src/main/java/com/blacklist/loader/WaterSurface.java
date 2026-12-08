/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.CollisionView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.shape.VoxelShape
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.EntityShapeContext
 */
package com.blacklist.loader;

import net.minecraft.world.CollisionView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;

public interface WaterSurface
extends AutoCloseable {
    public VoxelShape surface(BlockState var1, CollisionView var2, BlockPos var3, EntityShapeContext var4);

    @Override
    default public void close() {
    }
}

