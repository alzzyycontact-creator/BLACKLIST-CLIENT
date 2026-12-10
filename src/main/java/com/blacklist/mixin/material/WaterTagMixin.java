/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  net.minecraft.world.BlockRenderView
 *  net.minecraft.world.BlockView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.fluid.FluidState
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.block.FluidRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package com.blacklist.mixin.material;

import com.blacklist.material.TerrainVertexTags;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.FluidState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.FluidRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={FluidRenderer.class})
public abstract class WaterTagMixin {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapMethod(method={"render"})
    private void f(BlockRenderView blockRenderView, BlockPos blockPos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState, Operation<Void> operation) {
        if (!TerrainVertexTags.beginFluid((BlockView)blockRenderView, blockPos, fluidState)) {
            operation.call(new Object[]{blockRenderView, blockPos, vertexConsumer, blockState, fluidState});
            return;
        }
        try {
            operation.call(new Object[]{blockRenderView, blockPos, vertexConsumer, blockState, fluidState});
        }
        finally {
            TerrainVertexTags.endFluid();
        }
    }

    @ModifyArg(method={"vertex"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/VertexConsumer;color(FFFF)Lnet/minecraft/client/render/VertexConsumer;")}, index=3)
    private float blacklist$waterKind(float f) {
        return (float)(TerrainVertexTags.fluidColor(-16777216) >>> 24) / 255.0f;
    }
}

