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
package com.blacklist.mixin.bot;

import com.blacklist.bot.AreaMiner;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MinecraftClient.class})
public abstract class BotSelectMixin {
    @Inject(method={"doAttack"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$pickCornerOne(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (!AreaMiner.selectingArea()) {
            return;
        }
        AreaMiner.selectClick(0);
        callbackInfoReturnable.setReturnValue((Object)false);
    }

    @Inject(method={"doItemUse"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$pickCornerTwo(CallbackInfo callbackInfo) {
        if (!AreaMiner.selectingArea()) {
            return;
        }
        AreaMiner.selectClick(1);
        callbackInfo.cancel();
    }

    @Inject(method={"handleBlockBreaking"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$noMiningWhilePicking(boolean bl, CallbackInfo callbackInfo) {
        if (AreaMiner.selectingArea()) {
            callbackInfo.cancel();
        }
    }
}

