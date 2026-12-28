package com.blacklist.mixin;

import com.blacklist.module.modules.finding.NewChunks;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Feeds every pushed block change to the new chunk tracker.
 *
 * <p>This is the one and only channel the tracker reads, and it is the safest one there
 * is: the server decided to send the update, so reading it cannot be noticed. Nothing is
 * requested and nothing goes back on the wire.
 *
 * <p>The injection is at HEAD so the state is seen before vanilla applies it; a fluid that
 * is still settling is dropped by the tracker itself, so the hook stays a single call.
 */
@Mixin(ClientWorld.class)
public abstract class BlockUpdateHookMixin {
    @Inject(method = {"handleBlockUpdate"}, at = @At(value = "HEAD"))
    private void blacklist$trackBlockUpdate(BlockPos pos, BlockState state, int flags,
                                            CallbackInfo callbackInfo) {
        NewChunks.onBlockUpdate(pos, state);
    }
}
