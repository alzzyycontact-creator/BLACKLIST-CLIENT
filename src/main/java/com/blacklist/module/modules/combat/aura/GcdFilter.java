/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import net.minecraft.util.math.MathHelper;

public final class GcdFilter {
    private float E;
    private float p;
    private float x = Float.NaN;

    public AuraRotation apply(AuraRotation auraRotation, AuraRotation auraRotation2) {
        return this.apply(auraRotation, auraRotation2, RotationMath.gcd());
    }

    public AuraRotation apply(AuraRotation auraRotation, AuraRotation auraRotation2, float f) {
        if (auraRotation == null || auraRotation2 == null) {
            return auraRotation2 != null ? auraRotation2 : auraRotation;
        }
        float f2 = RotationMath.unwrap(auraRotation.yaw, auraRotation2.yaw) - auraRotation.yaw;
        float f3 = auraRotation2.pitch - auraRotation.pitch;
        if (!Float.isFinite(f) || f <= 1.0E-5f) {
            this.reset();
            return new AuraRotation(auraRotation.yaw + GcdFilter.l(f2), MathHelper.clamp((float)(auraRotation.pitch + GcdFilter.l(f3)), (float)-90.0f, (float)90.0f));
        }
        if (!Float.isFinite(this.x) || Math.abs(this.x - f) > 1.0E-5f) {
            this.E = 0.0f;
            this.p = 0.0f;
            this.x = f;
        }
        float f4 = this.D(f2, f);
        float f5 = this.g(f3, f);
        float f6 = auraRotation.pitch + f5;
        float f7 = MathHelper.clamp((float)f6, (float)-90.0f, (float)90.0f);
        if (f7 != f6) {
            this.p = 0.0f;
        }
        return new AuraRotation(auraRotation.yaw + f4, f7);
    }

    private float D(float f, float f2) {
        if (!Float.isFinite(f)) {
            this.E = 0.0f;
            return 0.0f;
        }
        float f3 = f + this.E;
        float f4 = (float)Math.round(f3 / f2) * f2;
        this.E = f3 - f4;
        return f4;
    }

    private float g(float f, float f2) {
        if (!Float.isFinite(f)) {
            this.p = 0.0f;
            return 0.0f;
        }
        float f3 = f + this.p;
        float f4 = (float)Math.round(f3 / f2) * f2;
        this.p = f3 - f4;
        return f4;
    }

    private static float l(float f) {
        return Float.isFinite(f) ? f : 0.0f;
    }

    public void reset() {
        this.E = 0.0f;
        this.p = 0.0f;
        this.x = Float.NaN;
    }
}

