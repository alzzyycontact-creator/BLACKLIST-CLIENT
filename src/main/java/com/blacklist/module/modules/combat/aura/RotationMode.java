/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public interface RotationMode {
    public AuraRotation rotate(AuraRotation var1, AuraRotation var2, LivingEntity var3, boolean var4, boolean var5);

    default public int ticksToReach(AuraRotation auraRotation, AuraRotation auraRotation2) {
        if (auraRotation == null || auraRotation2 == null) {
            return 0;
        }
        float f = Math.abs(RotationMath.wrappedDelta(auraRotation.yaw, auraRotation2.yaw));
        float f2 = Math.abs(auraRotation2.pitch - auraRotation.pitch);
        float f3 = Math.max(1.0f, this.yawSpeed());
        float f4 = Math.max(1.0f, this.pitchSpeed());
        return MathHelper.clamp((int)((int)Math.ceil(Math.max(f / f3, f2 / f4))), (int)0, (int)8);
    }

    default public float yawSpeed() {
        return 30.0f;
    }

    default public float pitchSpeed() {
        return 18.0f;
    }

    default public void reset() {
    }

    default public void targetChanged(LivingEntity livingEntity) {
    }
}

