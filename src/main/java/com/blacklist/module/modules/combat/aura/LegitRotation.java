/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.GcdFilter;
import com.blacklist.module.modules.combat.aura.HumanMotion;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.modules.combat.aura.RotationMode;
import java.util.SplittableRandom;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;

public final class LegitRotation
implements RotationMode {
    private final SplittableRandom P = new SplittableRandom();
    private final HumanMotion Q = new HumanMotion(HumanMotion.LEGIT);
    private final GcdFilter R = new GcdFilter();
    private boolean h;
    private float H;
    private float N;
    private float k;
    private float F;
    private float l;
    private float O;
    private float D;
    private float i;
    private int G;

    @Override
    public AuraRotation rotate(AuraRotation auraRotation, AuraRotation auraRotation2, LivingEntity livingEntity, boolean bl, boolean bl2) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (auraRotation == null || auraRotation2 == null || livingEntity == null || clientPlayerEntity == null) {
            return auraRotation != null ? auraRotation : auraRotation2;
        }
        boolean bl3 = bl || !bl2;
        this.Q.updateWrist();
        double d = livingEntity.getX() - clientPlayerEntity.getX();
        double d2 = livingEntity.getZ() - clientPlayerEntity.getZ();
        double d3 = d * d + d2 * d2;
        float f = RotationMath.unwrap(auraRotation.yaw, this.l(auraRotation, auraRotation2, d3, bl3));
        float f2 = MathHelper.clamp((float)auraRotation2.pitch, (float)-90.0f, (float)90.0f);
        float f3 = f - auraRotation.yaw;
        float f4 = f2 - auraRotation.pitch;
        float f5 = (float)Math.hypot(f3, f4);
        if (bl3) {
            this.i = 0.0f;
            this.G = 0;
        } else if (f5 > 25.0f && this.G <= 0 && this.P.nextDouble() < 0.18) {
            this.i = (float)(this.P.nextDouble() * 2.5 - 1.25);
            this.G = this.P.nextInt(4, 10);
        } else if (this.G > 0) {
            --this.G;
            this.i *= 0.65f;
        } else {
            this.i = 0.0f;
        }
        float f6 = bl3 ? 0.0f : this.l(f5, d3, bl, bl2);
        this.Q(f6);
        this.e(livingEntity, f + this.i, f2, f6);
        float f7 = this.Q.subMovement(f5, bl3);
        float f8 = this.Q.noise(HumanMotion.Axis.YAW) * 0.07f;
        float f9 = this.Q.noise(HumanMotion.Axis.PITCH) * 0.055f;
        float f10 = this.Q.gain(HumanMotion.Axis.YAW, bl3);
        float f11 = this.Q.gain(HumanMotion.Axis.PITCH, bl3);
        float f12 = this.B(this.O - auraRotation.yaw, 20.0f, 54.0f, 42.0f, f7, f8, f10, bl3, bl2);
        float f13 = this.B(this.D - auraRotation.pitch, 14.0f, 42.0f, 28.0f, f7, f9, f11, bl3, bl2);
        if (!bl3) {
            f13 += this.Q.wristPitch(f12);
        }
        return new AuraRotation(auraRotation.yaw + f12, MathHelper.clamp((float)(auraRotation.pitch + f13), (float)-90.0f, (float)90.0f));
    }

    public AuraRotation filter(AuraRotation auraRotation, AuraRotation auraRotation2) {
        return this.R.apply(auraRotation, auraRotation2);
    }

    private float l(AuraRotation auraRotation, AuraRotation auraRotation2, double d, boolean bl) {
        if (bl || d >= (double)0.16f) {
            this.H = auraRotation2.yaw;
            this.h = true;
            return this.H;
        }
        return this.h ? this.H : auraRotation.yaw;
    }

    private float l(float f, double d, boolean bl, boolean bl2) {
        if (d < (double)0.16f || !bl && !bl2) {
            return 0.0f;
        }
        float f2 = 1.0f - MathHelper.clamp((float)(f / 14.0f), (float)0.0f, (float)1.0f);
        return f2 * f2 * (bl ? 0.35f : 0.65f);
    }

    private void Q(float f) {
        if (f <= 1.0E-5f) {
            this.N *= 0.5f;
            this.k *= 0.5f;
            this.F = 0.0f;
            this.l = 0.0f;
            return;
        }
        float f2 = this.z() * (0.22f + f * 0.22f);
        float f3 = this.z() * (0.15f + f * 0.15f);
        this.F = MathHelper.clamp((float)(this.F * 0.68f + f2), (float)-0.65f, (float)0.65f);
        this.l = MathHelper.clamp((float)(this.l * 0.68f + f3), (float)-0.45f, (float)0.45f);
        this.N = MathHelper.clamp((float)(this.N + this.F), (float)-4.1f, (float)4.1f);
        this.k = MathHelper.clamp((float)(this.k + this.l), (float)-2.85f, (float)2.85f);
    }

    private void e(LivingEntity livingEntity, float f, float f2, float f3) {
        if (f3 <= 1.0E-5f) {
            this.O = f;
            this.D = f2;
            return;
        }
        float f4 = f + this.N * f3;
        float f5 = MathHelper.clamp((float)(f2 + this.k * f3), (float)-90.0f, (float)90.0f);
        if (LegitRotation.Y(livingEntity, f4, f5)) {
            this.O = f4;
            this.D = f5;
            return;
        }
        this.N *= 0.5f;
        this.k *= 0.5f;
        f4 = f + this.N * f3;
        f5 = MathHelper.clamp((float)(f2 + this.k * f3), (float)-90.0f, (float)90.0f);
        if (LegitRotation.Y(livingEntity, f4, f5)) {
            this.O = f4;
            this.D = f5;
            return;
        }
        this.l = 0.0f;
        this.F = 0.0f;
        this.k = 0.0f;
        this.N = 0.0f;
        this.O = f;
        this.D = f2;
    }

    private float B(float f, float f2, float f3, float f4, float f5, float f6, float f7, boolean bl, boolean bl2) {
        float f8;
        float f9;
        float f10 = Math.abs(f);
        if (f10 <= 1.0E-5f) {
            return 0.0f;
        }
        float f11 = MathHelper.clamp((float)(f10 / f4), (float)0.0f, (float)1.0f);
        float f12 = f11 * f11 * (3.0f - 2.0f * f11);
        float f13 = Math.min(f10, f2 + (f3 - f2) * f12);
        if (!bl && bl2) {
            f9 = 0.78f + (float)this.P.nextDouble() * 0.22000003f;
            f8 = MathHelper.clamp((float)(f9 * f5 * f7 + f6), (float)0.65f, (float)1.08f);
        } else {
            f8 = MathHelper.clamp((float)(f7 + f6 * 0.18f), (float)0.92f, (float)1.15f);
        }
        f9 = !bl && bl2 ? Math.min(f10, Math.min(f3, f13 * f8)) : Math.min(f10, Math.min(f3, Math.max(f13 * f8, f10 * 0.93f)));
        return Math.copySign(f9, f);
    }

    private float z() {
        return (float)(this.P.nextDouble() * 2.0 - 1.0);
    }

    private static boolean Y(LivingEntity livingEntity, float f, float f2) {
        Vec3d vec3d;
        double d;
        double d2;
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        Box box = livingEntity.getBoundingBox();
        double d3 = Math.min(0.0125, Math.max(0.0, box.getLengthX() * 0.25));
        Box box2 = new Box(box.minX + d3, box.minY + (d2 = Math.min(0.0125, Math.max(0.0, box.getLengthY() * 0.25))), box.minZ + (d = Math.min(0.0125, Math.max(0.0, box.getLengthZ() * 0.25))), box.maxX - d3, box.maxY - d2, box.maxZ - d);
        if (box2.contains(vec3d = clientPlayerEntity.getEyePos())) {
            return true;
        }
        Vec3d vec3d2 = RotationMath.direction(f, f2);
        double d4 = vec3d.distanceTo(box2.getCenter()) + Math.max(box2.getLengthX(), Math.max(box2.getLengthY(), box2.getLengthZ())) + 1.0;
        return box2.raycast(vec3d, vec3d.add(vec3d2.multiply(d4))).isPresent();
    }

    @Override
    public float yawSpeed() {
        return 22.0f;
    }

    @Override
    public float pitchSpeed() {
        return 14.0f;
    }

    @Override
    public void reset() {
        this.h = false;
        this.H = 0.0f;
        this.l = 0.0f;
        this.F = 0.0f;
        this.k = 0.0f;
        this.N = 0.0f;
        this.D = 0.0f;
        this.O = 0.0f;
        this.i = 0.0f;
        this.G = 0;
        this.Q.reset();
        this.R.reset();
    }

    @Override
    public void targetChanged(LivingEntity livingEntity) {
        this.reset();
    }
}

