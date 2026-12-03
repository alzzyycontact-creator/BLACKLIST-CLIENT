/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.control.InteractionController;
import com.blacklist.module.modules.combat.AutoClicker;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MinecraftClient.class})
public abstract class AutoClickerInputMixin {
    @Inject(method={"doAttack"}, at={@At(value="HEAD")}, cancellable=true)
    private void scheduledAttack(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        AutoClicker autoClicker = AutoClicker.getInstance();
        if (autoClicker != null && autoClicker.controlsLeft() && !autoClicker.nativeClick() && !InteractionController.automatedInteraction()) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    @Inject(method={"doItemUse"}, at={@At(value="HEAD")}, cancellable=true)
    private void scheduledUse(CallbackInfo callbackInfo) {
        AutoClicker autoClicker = AutoClicker.getInstance();
        if (autoClicker != null && autoClicker.controlsRight() && !autoClicker.nativeClick() && !InteractionController.automatedInteraction()) {
            callbackInfo.cancel();
        }
    }

    @WrapMethod(method={"handleBlockBreaking"})
    private void Z(boolean bl2, Operation<Void> operation) {
        AutoClicker autoClicker = AutoClicker.getInstance();
        if (autoClicker == null) {
            operation.call(new Object[]{bl2});
        } else {
            autoClicker.continueMining(bl -> operation.call(new Object[]{bl}), bl2);
        }
    }

    @WrapOperation(method={"handleInputEvents"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/option/KeyBinding;isPressed()Z")})
    private boolean u(KeyBinding keyBinding, Operation<Boolean> operation) {
        AutoClicker autoClicker = AutoClicker.getInstance();
        return (Boolean)operation.call(new Object[]{keyBinding}) != false || keyBinding == MinecraftClient.getInstance().options.useKey && autoClicker != null && autoClicker.keepUsing();
    }
}

