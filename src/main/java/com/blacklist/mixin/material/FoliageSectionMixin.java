/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.render.model.BlockModelPart
 *  net.minecraft.world.BlockRenderView
 *  net.minecraft.world.BlockView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.block.BlockRenderManager
 *  net.minecraft.client.render.chunk.SectionBuilder
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin.material;

import com.blacklist.material.SnowMesh;
import com.blacklist.material.TerrainVertexTags;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.chunk.SectionBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={SectionBuilder.class})
public abstract class FoliageSectionMixin {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapOperation(method={"build"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/block/BlockRenderManager;renderBlock(Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;ZLjava/util/List;)V")})
    private void y(BlockRenderManager blockRenderManager, BlockState blockState, BlockPos blockPos, BlockRenderView blockRenderView, MatrixStack matrixStack, VertexConsumer vertexConsumer, boolean bl, List<BlockModelPart> list, Operation<Void> operation) {
        if (!TerrainVertexTags.beginBlock(blockState, blockPos.getX() & 0xF, blockPos.getY() & 0xF, blockPos.getZ() & 0xF, (BlockView)blockRenderView, blockPos)) {
            operation.call(new Object[]{blockRenderManager, blockState, blockPos, blockRenderView, matrixStack, vertexConsumer, bl, list});
            return;
        }
        try {
            operation.call(new Object[]{blockRenderManager, blockState, blockPos, blockRenderView, matrixStack, SnowMesh.wrap(vertexConsumer), bl, list});
        }
        finally {
            TerrainVertexTags.endBlock();
        }
    }
}

