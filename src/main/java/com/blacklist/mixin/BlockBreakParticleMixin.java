package com.blacklist.mixin;

import com.blacklist.module.modules.render.Removals;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientWorld.class})
public class BlockBreakParticleMixin {
    @Inject(method={"addBlockBreakParticles"}, at={@At(value="HEAD")}, cancellable=true)
    private void onAddBlockBreakParticles(BlockPos blockPos, BlockState blockState, CallbackInfo callbackInfo) {
        if (Removals.removes("breakParticles")) {
            callbackInfo.cancel();
            return;
        }
    }

    @Inject(method={"spawnBlockBreakingParticle"}, at={@At(value="HEAD")}, cancellable=true)
    private void breaking(BlockPos blockPos, Direction direction, CallbackInfo callbackInfo) {
        if (Removals.removes("breakParticles")) {
            callbackInfo.cancel();
        }
    }
}

