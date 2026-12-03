/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.client.network.ClientPlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.combat.AimAssist;
import com.blacklist.module.modules.combat.WTap;
import com.blacklist.module.modules.movement.GrimSpeed;
import com.blacklist.module.modules.movement.Speed;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.modules.render.SelfVisuals;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Entity.class})
public class SpeedPositionBaselineMixin {
    @Inject(method={"updatePosition(DDD)V", "refreshPositionAndAngles(DDDFF)V", "setPosition(Lnet/minecraft/entity/EntityPosition;Lnet/minecraft/entity/EntityPosition;Ljava/util/Set;)V"}, at={@At(value="RETURN")})
    private void rebaseAfterTeleport(CallbackInfo callbackInfo) {
        SpeedPositionBaselineMixin speedPositionBaselineMixin = this;
        if (speedPositionBaselineMixin instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)speedPositionBaselineMixin;
            Speed.onPositionCorrection(clientPlayerEntity);
            TargetStrafe.onPositionCorrection(clientPlayerEntity);
            GrimSpeed.onPositionCorrection(clientPlayerEntity);
            AimAssist.onPositionCorrection(clientPlayerEntity);
            WTap.onPositionCorrection(clientPlayerEntity);
            SelfVisuals.clearComets();
        }
    }
}

