/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.hit.EntityHitResult
 */
package com.blacklist.render;

import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.render.VisualRuntime;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;

public final class CombatVisualTarget {
    public static LivingEntity resolve(String string) {
        HitResult hitResult;
        Aura aura;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        LivingEntity livingEntity = null;
        if ((string.equals("Auto") || string.equals("Aura")) && (aura = Aura.getInstance()) != null) {
            livingEntity = aura.getTarget();
        }
        if (livingEntity == null && (string.equals("Auto") || string.equals("Combat"))) {
            livingEntity = VisualRuntime.target();
        }
        if (livingEntity == null && (string.equals("Auto") || string.equals("Crosshair")) && (hitResult = minecraftClient.crosshairTarget) instanceof EntityHitResult && (hitResult = (aura = (EntityHitResult)hitResult).getEntity()) instanceof LivingEntity) {
            LivingEntity livingEntity2;
            livingEntity = livingEntity2 = (LivingEntity)hitResult;
        }
        return livingEntity != null && livingEntity.isAlive() && livingEntity.getEntityWorld() == minecraftClient.world && minecraftClient.player != null && livingEntity.squaredDistanceTo((Entity)minecraftClient.player) < 4096.0 ? livingEntity : null;
    }
}

