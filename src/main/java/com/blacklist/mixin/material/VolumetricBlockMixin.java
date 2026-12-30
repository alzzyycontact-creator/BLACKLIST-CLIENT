package com.blacklist.mixin.material;

import com.blacklist.material.VolumetricWater;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientWorld.class})
public abstract class VolumetricBlockMixin {
    @Inject(method={"updateListeners"}, at={@At(value="HEAD")})
    private void blacklist$waterChange(BlockPos blockPos, BlockState blockState, BlockState blockState2, int n, CallbackInfo callbackInfo) {
        if (blockState != blockState2) {
            VolumetricWater.blockChanged(blockPos, blockState, blockState2);
        }
    }
}

