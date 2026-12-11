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
import com.blacklist.module.modules.finding.BypassCore;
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

    /**
     * Hands every pushed block change to the passive core.
     *
     * <p>This is the channel the reference client reads, and the safest one there is:
     * the server decided to send this update, so consuming it cannot be detected. No
     * request, no chunk load, nothing of our own on the wire.
     */
    @Inject(method={"handleBlockUpdate"}, at={@At(value="HEAD")})
    private void observePassiveScore(BlockPos blockPos, BlockState blockState, int n, CallbackInfo callbackInfo) {
        BypassCore.observe((ClientWorld)(Object)this, blockPos, blockState);
    }
}

