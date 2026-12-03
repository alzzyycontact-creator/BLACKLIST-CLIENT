/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.world.ClientWorld
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.finding.BaseFinder;
import com.blacklist.module.modules.finding.HolesESP;
import com.blacklist.module.modules.finding.PrimeChunkFinder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientWorld.class})
public abstract class BaseVisibilityMixin {
    @Inject(method={"handleBlockUpdate"}, at={@At(value="HEAD")})
    private void observeVisibility(BlockPos blockPos, BlockState blockState, int n, CallbackInfo callbackInfo) {
        BaseFinder.observeServerUpdate((ClientWorld)(Object)this, blockPos, blockState);
    }

    @Inject(method={"handleBlockUpdate"}, at={@At(value="HEAD")})
    private void observeUndergroundActivity(BlockPos blockPos, BlockState blockState, int n, CallbackInfo callbackInfo) {
        PrimeChunkFinder.blockUpdate((ClientWorld)(Object)this, blockPos, blockState);
    }

    @Inject(method={"handleBlockUpdate"}, at={@At(value="TAIL")})
    private void observePassages(BlockPos blockPos, BlockState blockState, int n, CallbackInfo callbackInfo) {
        HolesESP.observeBlockUpdate((ClientWorld)(Object)this, blockPos);
    }
}

