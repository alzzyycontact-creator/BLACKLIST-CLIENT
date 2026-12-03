/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.world.World
 *  net.minecraft.particle.ParticleEffect
 *  net.minecraft.client.MinecraftClient
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.blacklist.mixin;

import net.minecraft.entity.LivingEntity;
import net.minecraft.world.World;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={LivingEntity.class})
public class SelfPotionParticleMixin {
    @Redirect(method={"tickStatusEffects"}, at={@At(value="INVOKE", target="Lnet/minecraft/world/World;addParticleClient(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V")}, require=1)
    private void hideOwnPotionParticles(World world, ParticleEffect particleEffect, double d, double d2, double d3, double d4, double d5, double d6) {
        if ((Object)this != MinecraftClient.getInstance().player) {
            world.addParticleClient(particleEffect, d, d2, d3, d4, d5, d6);
        }
    }
}

