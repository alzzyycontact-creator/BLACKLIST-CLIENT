/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.vehicle.AbstractBoatEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.movement.BoatFly;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={AbstractBoatEntity.class})
public abstract class BoatFlyMixin {
    @Shadow
    private float yawVelocity;

    @Inject(method={"updatePaddles"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistBoatFly(CallbackInfo callbackInfo) {
        if (!BoatFly.control((AbstractBoatEntity)(Object)this)) {
            return;
        }
        this.yawVelocity = 0.0f;
        callbackInfo.cancel();
    }
}

