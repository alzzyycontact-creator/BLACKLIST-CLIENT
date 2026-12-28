/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.ActionResult
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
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
import net.minecraft.client.MinecraftClient;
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
        // Consume owned local dummies at the canonical attack gate, before server-range checks.
        if(playerEntity==MinecraftClient.getInstance().player && com.blacklist.module.modules.player.FakePlayer.onAttack(entity)) {
            callbackInfo.cancel();return;
        }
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

