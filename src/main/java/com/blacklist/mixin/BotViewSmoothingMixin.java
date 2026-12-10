/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.control.RotationController;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayerEntity.class})
public abstract class BotViewSmoothingMixin {
    @Inject(method={"getYaw(F)F"}, at={@At(value="HEAD")}, cancellable=true, require=1)
    private void blacklist$smoothBotYaw(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        float f2 = RotationController.smoothedYaw((ClientPlayerEntity)(Object)this, f);
        if (!Float.isNaN(f2)) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(f2));
        }
    }

    @Inject(method={"getPitch(F)F"}, at={@At(value="HEAD")}, cancellable=true, require=1)
    private void blacklist$smoothBotPitch(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        float f2 = RotationController.smoothedPitch((ClientPlayerEntity)(Object)this, f);
        if (!Float.isNaN(f2)) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(f2));
        }
    }
}

