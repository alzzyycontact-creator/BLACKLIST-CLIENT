/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.control.CameraReturn;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;

public final class RotationMath {
    private RotationMath() {
    }

    public static float gcd() {
        return CameraReturn.mouseStep();
    }

    public static float wrappedDelta(float f, float f2) {
        float f3;
        for (f3 = f2 - f; f3 > 180.0f; f3 -= 360.0f) {
        }
        while (f3 < -180.0f) {
            f3 += 360.0f;
        }
        return f3;
    }

    public static float unwrap(float f, float f2) {
        return f + RotationMath.wrappedDelta(f, f2);
    }

    public static AuraRotation toward(Vec3d vec3d) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        double d = vec3d.x - clientPlayerEntity.getX();
        double d2 = vec3d.y - (clientPlayerEntity.getY() + (double)clientPlayerEntity.getEyeHeight(clientPlayerEntity.getPose()));
        double d3 = vec3d.z - clientPlayerEntity.getZ();
        double d4 = Math.sqrt(d * d + d3 * d3);
        float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0f;
        float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
        return new AuraRotation(f, f2);
    }

    public static AuraRotation gcdStep(AuraRotation auraRotation, AuraRotation auraRotation2) {
        float f = RotationMath.gcd();
        if (f <= 1.0E-6f || !Float.isFinite(f)) {
            return auraRotation2;
        }
        float f2 = RotationMath.wrappedDelta(auraRotation.yaw, auraRotation2.yaw);
        float f3 = auraRotation2.pitch - auraRotation.pitch;
        int n = Math.round(f2 / f);
        int n2 = Math.round(f3 / f);
        if (n == 0 && Math.abs(f2) >= f * 0.25f && Math.abs(f2) > 0.001f) {
            n = (int)Math.signum(f2);
        }
        if (n2 == 0 && Math.abs(f3) >= f * 0.25f && Math.abs(f3) > 0.001f) {
            n2 = (int)Math.signum(f3);
        }
        return new AuraRotation(auraRotation.yaw + (float)n * f, MathHelper.clamp((float)(auraRotation.pitch + (float)n2 * f), (float)-90.0f, (float)90.0f));
    }

    public static float gcdSnap(float f, float f2) {
        float f3 = RotationMath.gcd();
        if (f3 <= 1.0E-6f || !Float.isFinite(f3)) {
            return f2;
        }
        return f + (float)Math.round((f2 - f) / f3) * f3;
    }

    public static Vec3d direction(float f, float f2) {
        float f3 = f2 * ((float)Math.PI / 180);
        float f4 = -f * ((float)Math.PI / 180);
        float f5 = MathHelper.cos((double)f4);
        float f6 = MathHelper.sin((double)f4);
        float f7 = MathHelper.cos((double)f3);
        float f8 = MathHelper.sin((double)f3);
        return new Vec3d((double)(f6 * f7), (double)(-f8), (double)(f5 * f7));
    }
}

