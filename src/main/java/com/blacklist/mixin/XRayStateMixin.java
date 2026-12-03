/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.BlockRenderType
 *  net.minecraft.block.AbstractBlock$AbstractBlockState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.XRay;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.AbstractBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={AbstractBlock$AbstractBlockState.class})
public class XRayStateMixin {
    @Inject(method={"isOpaqueFullCube"}, at={@At(value="HEAD")}, cancellable=true)
    private void onIsOpaqueFullCube(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        AbstractBlock$AbstractBlockState abstractBlockState;
        if (XRay.terrainSeeThrough() && !XRay.isVisibleBlock((abstractBlockState = (AbstractBlock$AbstractBlockState)this).getBlock())) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    @Inject(method={"isOpaque"}, at={@At(value="HEAD")}, cancellable=true)
    private void onIsOpaque(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        AbstractBlock$AbstractBlockState abstractBlockState;
        if (XRay.terrainSeeThrough() && !XRay.isVisibleBlock((abstractBlockState = (AbstractBlock$AbstractBlockState)this).getBlock())) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    @Inject(method={"getRenderType"}, at={@At(value="HEAD")}, cancellable=true)
    private void onGetRenderType(CallbackInfoReturnable<BlockRenderType> callbackInfoReturnable) {
        AbstractBlock$AbstractBlockState abstractBlockState;
        if (XRay.terrainSeeThrough() && !XRay.isVisibleBlock((abstractBlockState = (AbstractBlock$AbstractBlockState)this).getBlock())) {
            callbackInfoReturnable.setReturnValue((Object)BlockRenderType.field_11455);
        }
    }
}

