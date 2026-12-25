/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.ClickPulse;
import com.blacklist.module.modules.render.HitRing;
import com.blacklist.module.modules.render.DamageMarkers;
import com.blacklist.module.modules.render.HitSounds;
import com.blacklist.render.VisualRuntime;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerInteractionManager.class})
public class AttackVisualMixin {
    @Inject(method={"attackEntity"}, at={@At(value="HEAD")})
    private void blacklistHitSound(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        ClickPulse clickPulse;
        HitSounds hitSounds;
        DamageMarkers damageMarkers = DamageMarkers.getInstance();
        if (damageMarkers != null && playerEntity == MinecraftClient.getInstance().player) {
            damageMarkers.onAttack(entity);
        }
        if ((hitSounds = HitSounds.getInstance()) != null && playerEntity == MinecraftClient.getInstance().player) {
            hitSounds.onAttack(entity);
        }
        if ((clickPulse = ClickPulse.getInstance()) != null && playerEntity == MinecraftClient.getInstance().player) {
            clickPulse.onAttack(entity);
        }
        HitRing hitRing = HitRing.getInstance();
        if (hitRing != null && playerEntity == MinecraftClient.getInstance().player) {
            hitRing.onAttack(entity);
        }
    }

    @Inject(method={"attackEntity"}, at={@At(value="TAIL")})
    private void blacklistAttack(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
        if (entity instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)entity;
            VisualRuntime.attack(livingEntity);
            if (playerEntity == MinecraftClient.getInstance().player) {
                com.blacklist.render.vamp.AttackTracker.attacked(entity);
                var kill = com.blacklist.module.modules.render.KillFX.getInstance();
                if (kill != null) kill.onAttack(entity);
            }
        }
    }
}

