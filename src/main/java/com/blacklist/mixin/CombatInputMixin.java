/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.module.Module;
import com.blacklist.module.ModuleEnvironment;
import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.modules.combat.RodSwap;
import com.blacklist.render.BlacklistLog;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MinecraftClient.class})
public abstract class CombatInputMixin {
    @Inject(method={"tick"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/hud/InGameHud;tick(Z)V")})
    private void blacklistCombatBeforeInput(CallbackInfo callbackInfo) {
        Mace mace;
        InteractionController.beginInput();
        if (!ModuleEnvironment.checkContext()) {
            return;
        }
        CameraState.beforeInput();
        RodSwap rodSwap = ControlServices.module(RodSwap.class);
        if (rodSwap != null && rodSwap.isRuntimeActive()) {
            CombatInputMixin.Q(rodSwap, rodSwap::beforeInputTick);
        }
        if ((mace = Mace.getInstance()) != null && mace.isRuntimeActive()) {
            CombatInputMixin.Q(mace, Mace::beforeInputTick);
        }
    }

    @Unique
    private static void Q(Module module, Runnable runnable) {
        try {
            runnable.run();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("Combat", "Pre-input tick failed; releasing " + module.getName(), runtimeException);
            module.disable();
        }
    }
}

