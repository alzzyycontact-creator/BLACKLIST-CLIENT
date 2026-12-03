/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.util.Hand
 *  net.minecraft.util.ActionResult
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerInteractionManager.class})
public class ClientPlayerInteractionManagerMixin {
    @WrapOperation(method={"clickSlot"}, at={@At(value="INVOKE", target="Lnet/minecraft/screen/ScreenHandler;getRevision()I")})
    private int K(ScreenHandler screenHandler, Operation<Integer> operation) {
        Integer n = RigHooks.clickRevision(screenHandler);
        return n == null ? (Integer)operation.call(new Object[]{screenHandler}) : n;
    }

    @Inject(method={"clickSlot"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$trackContainerInteraction(int n, int n2, int n3, SlotActionType slotActionType, PlayerEntity playerEntity, CallbackInfo callbackInfo) {
        if (RigHooks.containerInput(n, n2, n3, slotActionType, playerEntity)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"clickSlot"}, at={@At(value="TAIL")})
    private void blacklistRig$visualCardTransfer(int n, int n2, int n3, SlotActionType slotActionType, PlayerEntity playerEntity, CallbackInfo callbackInfo) {
        RigHooks.afterContainerInput();
    }

    @ModifyVariable(method={"interactEntityAtLocation"}, at={@At(value="HEAD")}, argsOnly=true)
    private EntityHitResult blacklistRig$armorHit(EntityHitResult entityHitResult) {
        return RigHooks.armorHit(entityHitResult);
    }

    @Inject(method={"interactEntityAtLocation"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$denyEntityUseDuringSwap(PlayerEntity playerEntity, Entity entity, EntityHitResult entityHitResult, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        if (RigHooks.deniesEntityUse(hand)) {
            callbackInfoReturnable.setReturnValue((Object)ActionResult.FAIL);
        }
    }

    @Inject(method={"interactEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$denyItemFrameRightClickDuringSwap(PlayerEntity playerEntity, Entity entity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        ActionResult actionResult = RigHooks.interact(playerEntity, entity, hand);
        if (actionResult != null) {
            callbackInfoReturnable.setReturnValue((Object)actionResult);
        }
    }

    @Inject(method={"interactEntity"}, at={@At(value="RETURN")})
    private void blacklistRig$releaseHandOnFramePlacement(PlayerEntity playerEntity, Entity entity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        RigHooks.afterInteract(entity, hand, (ActionResult)callbackInfoReturnable.getReturnValue());
    }

    @Inject(method={"attackEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$denyItemFrameAttackDuringSwap(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        if (RigHooks.attack(playerEntity, entity)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"interactBlock"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$arrowLeverTrigger(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        ActionResult actionResult = RigHooks.useItemOn(clientPlayerEntity, hand, blockHitResult);
        if (actionResult != null) {
            callbackInfoReturnable.setReturnValue((Object)actionResult);
        }
    }

    @Inject(method={"interactItem"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$silentFishingCast(PlayerEntity playerEntity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
        ActionResult actionResult = RigHooks.useItem(playerEntity, hand);
        if (actionResult != null) {
            callbackInfoReturnable.setReturnValue((Object)actionResult);
        }
    }
}

