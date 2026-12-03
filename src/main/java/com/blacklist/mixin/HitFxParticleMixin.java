/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.particle.ParticleEffect
 *  net.minecraft.particle.ParticleType
 *  net.minecraft.particle.ParticleTypes
 *  net.minecraft.client.particle.ParticleManager
 *  net.minecraft.client.particle.Particle
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.HitFX;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ParticleManager.class})
public class HitFxParticleMixin {
    @Inject(method={"addParticle"}, at={@At(value="HEAD")}, cancellable=true)
    private void suppressVanillaParticles(ParticleEffect particleEffect, double d, double d2, double d3, double d4, double d5, double d6, CallbackInfoReturnable<Particle> callbackInfoReturnable) {
        ParticleType particleType = particleEffect.getType();
        HitFX hitFX = HitFX.getInstance();
        if (hitFX == null) {
            return;
        }
        if ((particleType == ParticleTypes.field_11251 || particleType == ParticleTypes.field_11237 || particleType == ParticleTypes.field_46911 || particleType == ParticleTypes.field_17430 || particleType == ParticleTypes.field_17431 || particleType == ParticleTypes.field_11205 || particleType == ParticleTypes.field_11208 || particleType == ParticleTypes.field_11209 || particleType == ParticleTypes.field_11227) && hitFX.suppressesVanillaSpawnParticles()) {
            callbackInfoReturnable.setReturnValue(null);
        }
    }
}

