/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.client.network.ClientPlayerEntity;

final class rz {
    static final double q = 1.25;
    static final double A = 3.5;
    private static final double[] v = new double[]{1.25, 0.6, 0.0};

    private rz() {
    }

    static Vec3d a(ClientPlayerEntity clientPlayerEntity, Vec3d vec3d) {
        World world = clientPlayerEntity.getEntityWorld();
        EntityDimensions entityDimensions = clientPlayerEntity.getDimensions(EntityPose.STANDING);
        for (double d2 : v) {
            double d3 = 0.0d;
            Box box = entityDimensions.getBoxAt(vec3d.x, clientPlayerEntity.getY() + d2, vec3d.z);
            if (!world.isSpaceEmpty(box)) continue;
            double d4 = Entity.adjustMovementForCollisions((Entity)clientPlayerEntity, (Vec3d)new Vec3d((double)0.0, (double)(-d3), (double)0.0), (Box)box, (World)world, List.of()).y;
            d3 = d2 + 3.5;
            if (d4 <= -d3 + 1.0E-6) {
                return new Vec3d(vec3d.x, clientPlayerEntity.getY(), vec3d.z);
            }
            return new Vec3d(vec3d.x, clientPlayerEntity.getY() + d2 + d4 + rz.U(clientPlayerEntity), vec3d.z);
        }
        return null;
    }

    static double U(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity.isOnGround()) {
            return 0.0;
        }
        World world = clientPlayerEntity.getEntityWorld();
        Box box = clientPlayerEntity.getBoundingBox();
        double d2 = Entity.adjustMovementForCollisions((Entity)clientPlayerEntity, (Vec3d)new Vec3d((double)0.0, (double)-3.5, (double)0.0), (Box)box, (World)world, List.of()).y;
        return d2 <= -3.499999 ? 0.0 : -d2;
    }

    static float b(Entity entity, Entity entity2) {
        return (float)(MathHelper.atan2(entity2.getZ() - entity.getZ(), entity2.getX() - entity.getX()) * 57.2957763671875) - 90.0f;
    }

    static float I(Entity entity, Entity entity2) {
        double d2 = entity2.getX() - entity.getX();
        double d3 = entity2.getZ() - entity.getZ();
        double d4 = entity2.getEyeY() - entity.getEyeY();
        return (float)(-(MathHelper.atan2(d4, Math.sqrt(d2 * d2 + d3 * d3)) * 57.2957763671875));
    }
}

