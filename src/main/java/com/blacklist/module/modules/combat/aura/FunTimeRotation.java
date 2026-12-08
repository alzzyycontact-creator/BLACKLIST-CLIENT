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
import com.blacklist.module.modules.combat.aura.RotationMode;
import java.security.SecureRandom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

public final class FunTimeRotation
implements RotationMode {
    private final SecureRandom O = new SecureRandom();
    private float V;
    private float P;
    private float Y = 0.0f;
    private float q = 0.0f;

    @Override
    public AuraRotation rotate(AuraRotation auraRotation, AuraRotation auraRotation2, LivingEntity livingEntity, boolean bl, boolean bl2) {
        if (auraRotation == null || auraRotation2 == null) {
            return auraRotation != null ? auraRotation : auraRotation2;
        }
        this.V += 0.065f;
        this.P += 0.045f;
        float f = (float)(Math.sin(this.V) * (double)0.8f + Math.cos((double)this.V * 0.5) * (double)0.4f);
        float f2 = (float)(Math.cos(this.P) * 0.5);
        float f3 = RotationMath.unwrap(auraRotation.yaw, auraRotation2.yaw + f);
        float f4 = MathHelper.clamp((float)(auraRotation2.pitch + f2), (float)-90.0f, (float)90.0f);
        float f5 = f3 - auraRotation.yaw;
        float f6 = f4 - auraRotation.pitch;
        float f7 = (float)Math.hypot(f5, f6);
        float f8 = bl2 ? this.T(40.0f, 60.0f) : this.T(55.0f, 85.0f);
        float f9 = bl2 ? this.T(25.0f, 40.0f) : this.T(35.0f, 55.0f);
        this.Y = MathHelper.lerp((float)0.3f, (float)this.Y, (float)f8);
        this.q = MathHelper.lerp((float)0.3f, (float)this.q, (float)f9);
        float f10 = MathHelper.clamp((float)f5, (float)(-this.Y), (float)this.Y);
        float f11 = MathHelper.clamp((float)f6, (float)(-this.q), (float)this.q);
        if (f7 < 6.0f) {
            float f12 = Math.max(0.4f, f7 / 6.0f);
            f10 *= f12;
            f11 *= f12;
        }
        return new AuraRotation(auraRotation.yaw + f10, MathHelper.clamp((float)(auraRotation.pitch + f11), (float)-90.0f, (float)90.0f));
    }

    private float T(float f, float f2) {
        return f + this.O.nextFloat() * (f2 - f);
    }

    @Override
    public void reset() {
        this.q = 0.0f;
        this.Y = 0.0f;
        this.P = 0.0f;
        this.V = 0.0f;
    }
}

