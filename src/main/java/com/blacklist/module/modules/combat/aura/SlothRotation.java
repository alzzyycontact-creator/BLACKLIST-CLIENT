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

public final class SlothRotation
implements RotationMode {
    public static final float YAW_FULL = 12.0f;
    public static final float PITCH_FULL = 8.0f;
    public static final float GAIN = 0.6f;
    public static final float YAW_ACCEL = 18.0f;
    public static final float PITCH_ACCEL = 12.0f;
    private final SecureRandom E = new SecureRandom();
    private final boolean m;
    private int S;
    private int p;
    private float A;
    private float L;
    private float b;
    private float u;

    public SlothRotation() {
        this(false);
    }

    private SlothRotation(boolean bl) {
        this.m = bl;
    }

    public static SlothRotation eased() {
        return new SlothRotation(true);
    }

    @Override
    public AuraRotation rotate(AuraRotation auraRotation, AuraRotation auraRotation2, LivingEntity livingEntity, boolean bl, boolean bl2) {
        float f;
        float f2;
        float f3;
        ++this.S;
        ++this.p;
        float f4 = RotationMath.wrappedDelta(auraRotation.yaw, auraRotation2.yaw);
        float f5 = auraRotation2.pitch - auraRotation.pitch;
        if (this.S % 5 == 0) {
            f3 = bl2 ? this.J(-1.0f, 1.0f) : this.J(-3.0f, 3.0f);
            float f6 = f2 = bl2 ? this.J(-0.5f, 0.5f) : this.J(-1.5f, 1.5f);
            if (Math.abs(f4) < 8.0f && Math.abs(f5) < 6.0f) {
                f3 *= 0.2f;
                f2 *= 0.2f;
            }
            f = this.p > 20 ? 0.45f : 0.25f;
            this.A = MathHelper.lerp((float)f, (float)this.A, (float)f3);
            this.L = MathHelper.lerp((float)f, (float)this.L, (float)f2);
        }
        if (this.m) {
            f3 = SlothRotation.easedStep(f4 + this.A, this.b, 12.0f, 18.0f, bl ? this.J(40.0f, 50.0f) : this.J(28.0f, 36.0f));
            f2 = SlothRotation.easedStep(f5 + this.L, this.u, 8.0f, 12.0f, bl ? this.J(25.0f, 32.0f) : this.J(18.0f, 24.0f));
            this.b = f3;
            this.u = f2;
            return new AuraRotation(auraRotation.yaw + f3, MathHelper.clamp((float)(auraRotation.pitch + f2), (float)-90.0f, (float)90.0f));
        }
        f3 = bl ? this.J(80.0f, 130.0f) : this.J(50.0f, 80.0f);
        f2 = bl ? this.J(50.0f, 80.0f) : this.J(30.0f, 50.0f);
        f = MathHelper.clamp((float)(f4 + this.A), (float)(-f3), (float)f3);
        float f7 = MathHelper.clamp((float)(f5 + this.L), (float)(-f2), (float)f2);
        return new AuraRotation(auraRotation.yaw + f, MathHelper.clamp((float)(auraRotation.pitch + f7), (float)-90.0f, (float)90.0f));
    }

    public static float easedStep(float f, float f2, float f3, float f4, float f5) {
        float f6 = Math.abs(f);
        if (f6 <= 1.0E-4f) {
            return 0.0f;
        }
        float f7 = f6 <= f3 ? f6 : Math.min(f5, f3 + (f6 - f3) * 0.6f);
        float f8 = Math.signum(f2) == Math.signum(f) ? Math.abs(f2) : 0.0f;
        float f9 = Math.min(f7, Math.max(f3, f8 + f4));
        return Math.copySign(Math.min(f9, f6), f);
    }

    private float J(float f, float f2) {
        return f + this.E.nextFloat() * (f2 - f);
    }

    @Override
    public void reset() {
        this.S = 0;
        this.p = 0;
        this.A = 0.0f;
        this.L = 0.0f;
        this.b = 0.0f;
        this.u = 0.0f;
    }

    @Override
    public void targetChanged(LivingEntity livingEntity) {
        this.p = 0;
    }
}

