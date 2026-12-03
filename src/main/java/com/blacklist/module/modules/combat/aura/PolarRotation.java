/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.modules.combat.aura.RotationMode;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;

public final class PolarRotation
implements RotationMode {
    private final Random i = new Random();
    private final float[] M = new float[30];
    private int A;
    private int l;
    private int L;

    public PolarRotation() {
        this.reset();
    }

    @Override
    public AuraRotation rotate(AuraRotation auraRotation, AuraRotation auraRotation2, LivingEntity livingEntity, boolean bl, boolean bl2) {
        if (auraRotation == null || auraRotation2 == null) {
            return auraRotation != null ? auraRotation : auraRotation2;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        System.arraycopy(this.M, 0, this.M, 1, 29);
        this.M[0] = auraRotation2.pitch;
        ++this.A;
        if (bl) {
            this.L = 2;
        } else if (this.L > 0) {
            --this.L;
        }
        float f = (float)(minecraftClient.player != null ? minecraftClient.player.age : 0) + minecraftClient.getRenderTickCounter().getTickProgress(false);
        float f2 = (float)(Math.sin((double)f * 0.4000000008323731) * 3.0 + Math.sin((double)f * 0.9500002390239708 + 1.4000004888461306) * 2.0);
        float f3 = (float)(Math.cos((double)(f * 0.5f) + 0.7000001555309916) * 0.5 + Math.cos((double)f * 0.7800000620494261 + 3.10000031689524) * 1.5);
        int n = MathHelper.clamp((int)(10 - this.A), (int)0, (int)29);
        float f4 = this.M[n] + f3 * 1.5f;
        float f5 = this.K(auraRotation.pitch, f4, this.p(0.1f, 0.5f));
        float f6 = this.K(auraRotation.yaw, auraRotation2.yaw + f2, this.p(0.1f, 0.4f));
        if (bl || this.L > 0) {
            if (!bl2) {
                f6 = auraRotation2.yaw;
                f5 = auraRotation2.pitch;
            }
            f2 = MathHelper.clamp((float)f2, (float)-0.05f, (float)0.05f);
            f3 = MathHelper.clamp((float)f3, (float)-0.05f, (float)0.05f);
        }
        if (this.A <= 4 && this.l % 2 == 0 && minecraftClient.player != null && !bl) {
            f6 = Aura.viewYaw();
        }
        if (bl) {
            ++this.l;
            this.A = 0;
        }
        return new AuraRotation(f6 + f2, MathHelper.clamp((float)(f5 + f3), (float)-90.0f, (float)90.0f));
    }

    private float K(float f, float f2, float f3) {
        float f4 = MathHelper.clamp((float)f3, (float)0.0f, (float)1.0f);
        float f5 = RotationMath.wrappedDelta(f, f2);
        if (Math.abs(f5) < 0.5f) {
            return f2;
        }
        float f6 = RotationMath.gcdSnap(f, f + f5 * f4);
        return Math.abs(RotationMath.wrappedDelta(f6, f2)) < 0.5f ? f2 : f6;
    }

    private float p(float f, float f2) {
        return f + this.i.nextFloat() * (f2 - f);
    }

    @Override
    public int ticksToReach(AuraRotation auraRotation, AuraRotation auraRotation2) {
        if (auraRotation == null || auraRotation2 == null) {
            return 0;
        }
        float f = Math.abs(RotationMath.wrappedDelta(auraRotation.yaw, auraRotation2.yaw));
        float f2 = Math.abs(auraRotation2.pitch - auraRotation.pitch);
        return MathHelper.clamp((int)((int)Math.ceil(Math.max(f / 45.0f, f2 / 25.0f))), (int)0, (int)8);
    }

    @Override
    public float yawSpeed() {
        return 45.0f;
    }

    @Override
    public float pitchSpeed() {
        return 25.0f;
    }

    @Override
    public void reset() {
        Arrays.fill(this.M, PolarRotation.g() ? Aura.viewPitch() : 0.0f);
        this.A = 0;
        this.l = 0;
        this.L = 0;
    }

    private static boolean g() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && minecraftClient.player != null;
    }

    @Override
    public void targetChanged(LivingEntity livingEntity) {
        Arrays.fill(this.M, PolarRotation.g() ? Aura.viewPitch() : 0.0f);
        this.A = 0;
    }
}

