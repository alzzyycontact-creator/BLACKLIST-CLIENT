/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.InteractionController;
import com.blacklist.module.ModuleEnvironment;
import com.blacklist.module.modules.combat.JumpReset;
import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.modules.combat.WTap;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.movement.AutoSprint;
import com.blacklist.module.modules.movement.AutoWalk;
import com.blacklist.module.modules.movement.GrimSpeed;
import com.blacklist.module.modules.movement.Scaffold;
import com.blacklist.module.modules.movement.SnapTap;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.util.math.Vec2f;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerEntity.class})
public class ClientPlayerEntityMixin {
    @Inject(method={"tickMovement()V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/input/Input;tick()V", shift=At.Shift.AFTER)})
    private void grimSpeedInput(CallbackInfo callbackInfo) {
        ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)(Object)this;
        clientPlayerEntity.input.playerInput = SnapTap.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = JumpReset.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = AutoWalk.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = AutoSprint.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = Aura.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = TargetStrafe.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = GrimSpeed.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = WTap.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = Mace.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = CameraMovement.steerKeys(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        clientPlayerEntity.input.playerInput = Scaffold.assistInput(clientPlayerEntity, clientPlayerEntity.input.playerInput);
        if (Mace.suppressSprint() || Aura.suppressSprint()) {
            clientPlayerEntity.input.playerInput = CombatPortSupport.withoutSprint(clientPlayerEntity.input.playerInput);
        }
        Aura.traceMovement(clientPlayerEntity, "input-final");
    }

    @WrapOperation(method={"tickMovementInput"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getYaw()F")}, require=1, allow=1)
    private float t(ClientPlayerEntity clientPlayerEntity, Operation<Float> operation) {
        float f = CameraState.handYaw(clientPlayerEntity.renderYaw);
        return Float.isNaN(f) ? ((Float)operation.call(new Object[]{clientPlayerEntity})).floatValue() : f;
    }

    @WrapOperation(method={"tickMovementInput"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getPitch()F")}, require=1, allow=1)
    private float Z(ClientPlayerEntity clientPlayerEntity, Operation<Float> operation) {
        float f = CameraState.handPitch();
        return Float.isNaN(f) ? ((Float)operation.call(new Object[]{clientPlayerEntity})).floatValue() : f;
    }

    @Inject(method={"canStartSprinting"}, at={@At(value="HEAD")}, cancellable=true)
    private void criticalSprintWindow(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (WTap.suppressSprint() || Mace.suppressSprint() || Aura.suppressSprint()) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void tickModules(CallbackInfo callbackInfo) {
        ModuleEnvironment.tickModules((ClientPlayerEntity)(Object)this);
    }

    @Inject(method={"tick"}, at={@At(value="RETURN")})
    private void auraMovementReport(CallbackInfo callbackInfo) {
        Aura.traceMovement((ClientPlayerEntity)(Object)this, "tick-end");
    }

    @Inject(method={"applyMovementSpeedFactors"}, at={@At(value="RETURN")}, cancellable=true)
    private void cameraMovement(Vec2f vec2f, CallbackInfoReturnable<Vec2f> callbackInfoReturnable) {
        callbackInfoReturnable.setReturnValue(CameraMovement.apply((Vec2f)callbackInfoReturnable.getReturnValue()));
    }

    @Inject(method={"tick"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V")})
    private void interactionsBeforeMovement(CallbackInfo callbackInfo) {
        InteractionController.prepareMovement();
        InteractionController.flush();
    }
}

