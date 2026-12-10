/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.shape.VoxelShapes
 *  net.minecraft.util.shape.VoxelShape
 *  net.minecraft.block.BlockState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.XRay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets={"net/caffeinemc/mods/sodium/client/render/model/AbstractBlockRenderContext"}, remap=false)
public abstract class XRaySodiumFaceMixin {
    @WrapOperation(method={"shouldDrawSide"}, require=0, remap=false, at={@At(value="INVOKE", ordinal=0, target="Lnet/minecraft/block/BlockState;getCullingFace(Lnet/minecraft/util/math/Direction;)Lnet/minecraft/util/shape/VoxelShape;", remap=true)})
    private VoxelShape w(BlockState blockState, Direction direction, Operation<VoxelShape> operation) {
        return XRay.terrainSeeThrough() && !XRay.isVisibleBlock(blockState.getBlock()) ? VoxelShapes.empty() : (VoxelShape)operation.call(new Object[]{blockState, direction});
    }
}

