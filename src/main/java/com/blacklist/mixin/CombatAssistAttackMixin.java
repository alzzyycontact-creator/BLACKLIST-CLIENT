/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.PlayerEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.combat.AimAssist;
import com.blacklist.module.modules.combat.WTap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntity.class})
public class CombatAssistAttackMixin {
    @Inject(method={"attack(Lnet/minecraft/entity/Entity;)V"}, at={@At(value="HEAD")})
    private void blacklist$captureAttack(Entity entity, CallbackInfo callbackInfo) {
        WTap.beforeAttack((PlayerEntity)(Object)this, entity);
    }

    @Inject(method={"attack(Lnet/minecraft/entity/Entity;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerEntity;beforePlayerAttack()V")}, require=1, allow=1)
    private void blacklist$observeNativeAttack(Entity entity, CallbackInfo callbackInfo) {
        WTap.nativeAttack((PlayerEntity)(Object)this, entity);
        AimAssist.nativeAttack((PlayerEntity)(Object)this, entity);
    }

    @Inject(method={"attack(Lnet/minecraft/entity/Entity;)V"}, at={@At(value="RETURN")})
    private void blacklist$finishAttack(Entity entity, CallbackInfo callbackInfo) {
        WTap.afterAttack((PlayerEntity)(Object)this, entity);
    }
}

