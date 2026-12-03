/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.AbstractBlock$AbstractBlockState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.NoBlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.AbstractBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={AbstractBlock.AbstractBlockState.class})
public abstract class UniformBlockModelSeedMixin {
    @Inject(method={"getRenderingSeed(Lnet/minecraft/util/math/BlockPos;)J"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$uniformModelSeed(BlockPos blockPos, CallbackInfoReturnable<Long> callbackInfoReturnable) {
        if (NoBlockRotation.terrainModelSeed()) {
            callbackInfoReturnable.setReturnValue((Object)42L);
        }
    }
}

