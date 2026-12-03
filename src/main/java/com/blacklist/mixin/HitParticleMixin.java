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

import com.blacklist.module.modules.render.HitFX;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerEntity.class})
public class HitParticleMixin {
    @Inject(method={"addCritParticles", "addEnchantedHitParticles"}, at={@At(value="HEAD")}, cancellable=true)
    private void suppressDefaultHitEmitter(Entity entity, CallbackInfo callbackInfo) {
        HitFX hitFX = HitFX.getInstance();
        if (hitFX != null && hitFX.suppressesVanillaHitParticles()) {
            callbackInfo.cancel();
        }
    }
}

