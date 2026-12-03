/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.FakeLag;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerEntity.class})
public class FakeLagPositionMixin {
    @Shadow
    private int ticksSinceLastPositionPacketSent;
    @Shadow
    private float lastPitchClient;
    @Shadow
    private float lastYawClient;

    @Inject(method={"sendMovementPackets"}, at={@At(value="HEAD")})
    private void resendCurrentPosition(CallbackInfo callbackInfo) {
        if (!FakeLag.consumePositionResend((ClientPlayerEntity)(Object)this)) {
            return;
        }
        this.ticksSinceLastPositionPacketSent = 20;
        this.lastPitchClient = Float.NaN;
        this.lastYawClient = Float.NaN;
    }
}

