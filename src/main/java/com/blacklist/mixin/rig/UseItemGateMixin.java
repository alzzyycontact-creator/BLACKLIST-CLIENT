/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.rig;

import com.blacklist.module.modules.casino.CasinoPicker;
import com.blacklist.rig.RigHooks;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MinecraftClient.class})
public abstract class UseItemGateMixin {
    @Inject(method={"doItemUse"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistRig$waitForSwapBeforeUseCooldown(CallbackInfo callbackInfo) {
        if (CasinoPicker.consumeUse(MinecraftClient.getInstance())) {
            callbackInfo.cancel();
            return;
        }
        if (RigHooks.gateUse()) {
            callbackInfo.cancel();
        }
    }
}

