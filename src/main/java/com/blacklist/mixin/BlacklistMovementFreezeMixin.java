/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.MovementType
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.ElytraMotion;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Entity.class})
public class BlacklistMovementFreezeMixin {
    @Inject(method={"move"}, at={@At(value="HEAD")}, cancellable=true)
    private void holdMovement(MovementType movementType, Vec3d vec3d, CallbackInfo callbackInfo) {
        if ((Object)this != MinecraftClient.getInstance().player) {
            return;
        }
        AirStuck airStuck = AirStuck.getInstance();
        ElytraMotion elytraMotion = ElytraMotion.getInstance();
        if (airStuck != null && airStuck.shouldFreeze() || elytraMotion != null && elytraMotion.shouldFreeze()) {
            ((Entity)(Object)this).setVelocity(Vec3d.ZERO);
            callbackInfo.cancel();
        }
    }
}

