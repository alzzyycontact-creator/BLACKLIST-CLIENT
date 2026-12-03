/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.render.model.BlockModelPart
 *  net.minecraft.world.BlockRenderView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.render.model.BakedQuad
 *  net.minecraft.client.render.block.BlockModelRenderer
 *  net.minecraft.client.render.block.BlockModelRenderer$LightmapCache
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.XRay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import net.minecraft.client.render.model.BlockModelPart;
import net.minecraft.world.BlockRenderView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.block.BlockModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={BlockModelRenderer.class})
public abstract class XRayMixin {
    private static final String o = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;renderModelFaceFlat(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;IIZLcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;Ljava/util/List;Lnet/minecraft/client/renderer/block/ModelBlockRenderer$CommonRenderStorage;)V";

    @Inject(method={"renderSmooth"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$xrayFlat(BlockRenderView blockRenderView, List<BlockModelPart> list, BlockState blockState, BlockPos blockPos, MatrixStack matrixStack, VertexConsumer vertexConsumer, boolean bl, int n, CallbackInfo callbackInfo) {
        if (XRay.terrainSeeThrough() && XRay.isVisibleBlock(blockState.getBlock())) {
            ((BlockModelRenderer)(Object)this).renderFlat(blockRenderView, list, blockState, blockPos, matrixStack, vertexConsumer, bl, n);
            callbackInfo.cancel();
        }
    }

    @WrapOperation(method={"renderFlat"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/block/BlockModelRenderer;renderQuadsFlat(Lnet/minecraft/world/BlockRenderView;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/BlockPos;IIZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;Ljava/util/List;Lnet/minecraft/client/render/block/BlockModelRenderer$LightmapCache;)V")})
    private void x(BlockModelRenderer blockModelRenderer, BlockRenderView blockRenderView, BlockState blockState, BlockPos blockPos, int n, int n2, boolean bl, MatrixStack matrixStack, VertexConsumer vertexConsumer, List<BakedQuad> list, BlockModelRenderer.LightmapCache lightmapCache, Operation<Void> operation) {
        boolean bl2 = XRay.terrainSeeThrough() && XRay.isVisibleBlock(blockState.getBlock());
        operation.call(new Object[]{blockModelRenderer, blockRenderView, blockState, blockPos, bl2 ? 0xF000F0 : n, n2, bl && !bl2, matrixStack, vertexConsumer, list, lightmapCache});
    }
}

