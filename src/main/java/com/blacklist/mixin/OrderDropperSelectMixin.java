/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.finding.OrderDropper;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MinecraftClient.class})
public abstract class OrderDropperSelectMixin {
    @Inject(method={"doItemUse"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$selectShulkerUse(CallbackInfo callbackInfo) {
        if (OrderDropper.consumesClicks()) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"doAttack"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$selectShulkerAttack(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (OrderDropper.consumesClicks()) {
            callbackInfoReturnable.setReturnValue((Object)false);
        }
    }

    @Inject(method={"handleBlockBreaking"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$selectShulkerMining(boolean bl, CallbackInfo callbackInfo) {
        if (OrderDropper.consumesClicks()) {
            callbackInfo.cancel();
        }
    }
}

