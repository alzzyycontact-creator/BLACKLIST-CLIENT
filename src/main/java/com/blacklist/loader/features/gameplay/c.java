/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.WaterSurface
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.WaterSurface;
import net.minecraft.world.CollisionView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.fluid.FluidState;
import net.minecraft.block.EntityShapeContext;

public final class c
implements WaterSurface {
    public static final WaterSurface F = new c();
    private final VoxelShape[] E = c.f();

    public VoxelShape surface(BlockState blockState, CollisionView collisionView, BlockPos blockPos, EntityShapeContext entityShapeContext) {
        FluidState fluidState = blockState.getFluidState();
        if (!fluidState.isIn(FluidTags.field_15517) || collisionView.getFluidState(blockPos.up()).isIn(FluidTags.field_15517)) {
            return null;
        }
        float f2 = fluidState.getHeight(collisionView, blockPos);
        if (!Float.isFinite(f2) || f2 <= 0.0f || f2 > 1.0f) {
            return null;
        }
        int n2 = Math.round(f2 * 9.0f);
        VoxelShape voxelShape = (double)Math.abs(f2 - (float)n2 / 9.0f) < 1.0E-6 ? this.E[n2] : VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, f2, 1.0);
        return entityShapeContext.isAbove(voxelShape, blockPos, false) ? voxelShape : null;
    }

    private static VoxelShape[] f() {
        VoxelShape[] VoxelShapeArray = new VoxelShape[10];
        VoxelShapeArray[0] = VoxelShapes.empty();
        for (int i2 = 1; i2 <= 9; ++i2) {
            VoxelShapeArray[i2] = VoxelShapes.cuboid(0.0, 0.0, 0.0, 1.0, (float)i2 / 9.0f, 1.0);
        }
        return VoxelShapeArray;
    }
}

