/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class w {
    private w() {
    }

    public static Vec3d C(LivingEntity livingEntity, double d2) {
        double d3 = MathHelper.clamp(d2, 0.0, 4.0);
        Vec3d vec3d = livingEntity.getEntityPos();
        if (d3 <= (double)1.0E-4f) {
            return vec3d;
        }
        Vec3d vec3d2 = new Vec3d(livingEntity.getX() - livingEntity.lastX, livingEntity.getY() - livingEntity.lastY, livingEntity.getZ() - livingEntity.lastZ);
        Vec3d vec3d3 = vec3d2.multiply(0.7f).add(livingEntity.getVelocity().multiply(0.3f));
        if (!Double.isFinite(vec3d3.x) || !Double.isFinite(vec3d3.y) || !Double.isFinite(vec3d3.z) || vec3d3.lengthSquared() < (double)1.0E-6f) {
            return vec3d;
        }
        if (livingEntity.isOnGround()) {
            vec3d3 = new Vec3d(vec3d3.x, 0.0, vec3d3.z);
        }
        Vec3d vec3d4 = vec3d3.multiply(d3);
        double d4 = 6.0;
        if (vec3d4.lengthSquared() > d4 * d4) {
            vec3d4 = vec3d4.normalize().multiply(d4);
        }
        return vec3d.add(vec3d4);
    }
}

