/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.control.CameraState;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Entity.class})
public class EntityLookDirectionMixin {
    @Inject(method={"changeLookDirection"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$onChangeLookDirection(double d, double d2, CallbackInfo callbackInfo) {
        Entity entity = (Entity)(Object)this;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (CameraState.owner() != CameraState.Owner.NONE && entity == minecraftClient.player) {
            CameraState.mouse(d, d2);
            callbackInfo.cancel();
        }
    }
}

