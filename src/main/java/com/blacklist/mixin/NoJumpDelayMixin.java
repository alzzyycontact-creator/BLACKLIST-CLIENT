/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Constant
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyConstant
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.movement.NoJumpDelay;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LivingEntity.class})
public class NoJumpDelayMixin {
    @Shadow
    private int jumpingCooldown;

    @Inject(method={"tickMovement()V"}, at={@At(value="HEAD")})
    private void blacklist$capExistingCooldown(CallbackInfo callbackInfo) {
        this.jumpingCooldown = Math.min(this.jumpingCooldown, NoJumpDelay.rearm((LivingEntity)(Object)this, this.jumpingCooldown));
    }

    @ModifyConstant(method={"tickMovement()V"}, constant={@Constant(intValue=10)}, require=1, allow=1)
    private int S(int n) {
        return NoJumpDelay.rearm((LivingEntity)(Object)this, n);
    }
}

