/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.movement.NoSlowdown;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Entity.class})
public abstract class SlowdownMixin {
    @Inject(method={"slowMovement"}, at={@At(value="HEAD")}, cancellable=true)
    private void web(BlockState blockState, Vec3d vec3d, CallbackInfo callbackInfo) {
        if ((Object)this == MinecraftClient.getInstance().player && NoSlowdown.skipsStuck(blockState)) {
            ((Entity)(Object)this).onLanding();
            callbackInfo.cancel();
        }
    }

    @Inject(method={"getVelocityMultiplier"}, at={@At(value="RETURN")}, cancellable=true)
    private void soulSand(CallbackInfoReturnable<Float> callbackInfoReturnable) {
        Entity entity = (Entity)(Object)this;
        if (entity == MinecraftClient.getInstance().player && NoSlowdown.skipsBlockSpeed(entity)) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(1.0f));
        }
    }
}

