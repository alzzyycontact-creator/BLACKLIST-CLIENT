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

public final class MatrixRotation
implements RotationMode {
    private final SecureRandom I = new SecureRandom();
    private float X = 0.0f;
    private float u = 0.0f;

    @Override
    public AuraRotation rotate(AuraRotation auraRotation, AuraRotation auraRotation2, LivingEntity livingEntity, boolean bl, boolean bl2) {
        if (auraRotation == null || auraRotation2 == null) {
            return auraRotation != null ? auraRotation : auraRotation2;
        }
        float f = RotationMath.wrappedDelta(auraRotation.yaw, auraRotation2.yaw);
        float f2 = auraRotation2.pitch - auraRotation.pitch;
        float f3 = (float)Math.hypot(f, f2);
        float f4 = !bl2 ? this.g(45.0f, 65.0f) : (bl ? this.g(35.0f, 50.0f) : this.g(28.0f, 42.0f));
        this.X = MathHelper.lerp((float)0.35f, (float)this.X, (float)f4);
        this.u = MathHelper.lerp((float)0.3f, (float)this.u, (float)(f4 * 0.75f));
        float f5 = MathHelper.clamp((float)f, (float)(-this.X), (float)this.X);
        float f6 = MathHelper.clamp((float)f2, (float)(-this.u), (float)this.u);
        if (f3 < 8.0f) {
            float f7 = Math.max(0.45f, f3 / 8.0f);
            f5 *= f7;
            f6 *= f7;
        }
        return new AuraRotation(auraRotation.yaw + f5, MathHelper.clamp((float)(auraRotation.pitch + f6), (float)-90.0f, (float)90.0f));
    }

    private float g(float f, float f2) {
        return f + this.I.nextFloat() * (f2 - f);
    }

    @Override
    public void reset() {
        this.X = 0.0f;
        this.u = 0.0f;
    }
}

