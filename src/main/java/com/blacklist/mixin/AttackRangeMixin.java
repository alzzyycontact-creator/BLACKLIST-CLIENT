package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.control.InteractionController;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.player.AutoTool;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerInteractionManager.class})
public class AttackRangeMixin {
    @Shadow
    private void syncSelectedSlot() {
        throw new AssertionError();
    }

    @Inject(method={"attackEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void validateAttack(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        if (!InteractionController.beforeAttack(entity)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"interactBlock", "interactItem", "interactEntity", "interactEntityAtLocation"}, at={@At(value="HEAD")}, cancellable=true)
    private void blockDetachedUse(CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        if (Aura.blocksUse() || !InteractionController.beforeUse()) {
            callbackInfoReturnable.setReturnValue(ActionResult.PASS);
        }
    }

    @Inject(method={"attackWithPiercingWeapon"}, at={@At(value="HEAD")}, cancellable=true)
    private void validatePiercingAttack(CallbackInfo callbackInfo) {
        if (!InteractionController.beforeUse()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"attackBlock", "updateBlockBreakingProgress"}, at={@At(value="HEAD")}, cancellable=true)
    private void blockDetachedMining(BlockPos blockPos, Direction direction, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (CameraState.free()) {
            callbackInfoReturnable.setReturnValue(false);
        } else if (AutoTool.beforeMine(blockPos)) {
            this.syncSelectedSlot();
        }
    }
}

