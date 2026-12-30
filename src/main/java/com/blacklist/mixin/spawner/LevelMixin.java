package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={World.class})
public abstract class LevelMixin {
    @Inject(method={"getBlockEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$blockEntity(BlockPos blockPos, CallbackInfoReturnable<BlockEntity> callbackInfoReturnable) {
        Object world = this;
        if (world instanceof ClientWorld clientWorld) {
            BlockEntity fake = SpawnerHooks.fakeBlockEntity(clientWorld, blockPos);
            if (fake != null) callbackInfoReturnable.setReturnValue(fake);
        }
    }
}

