/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.combat.aura.AuraRaycast
 *  com.blacklist.module.modules.combat.aura.RotationMath
 */
package com.blacklist.loader.features.combat;

import com.blacklist.module.modules.combat.aura.AuraRaycast;
import com.blacklist.module.modules.combat.aura.RotationMath;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;

public final class st {
    private static int Q = Integer.MIN_VALUE;
    private static Vec3d L = Vec3d.ZERO;
    private static Vec3d N = Vec3d.ZERO;

    private st() {
    }

    public static void reset() {
        Q = Integer.MIN_VALUE;
        L = Vec3d.ZERO;
        N = Vec3d.ZERO;
    }

    public static Vec3d O(Box box) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return box.getCenter();
        }
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        Vec3d vec3d2 = null;
        double d2 = Double.MAX_VALUE;
        for (double d3 = box.minX; d3 <= box.maxX; d3 += (double)0.1f) {
            for (double d4 = box.minY; d4 <= box.maxY; d4 += (double)0.1f) {
                for (double d5 = box.minZ; d5 <= box.maxZ; d5 += (double)0.1f) {
                    Vec3d vec3d3 = new Vec3d(d3, d4, d5);
                    double d6 = vec3d.distanceTo(vec3d3);
                    if (!(d6 < d2)) continue;
                    d2 = d6;
                    vec3d2 = vec3d3;
                }
            }
        }
        return vec3d2 != null ? vec3d2 : box.getCenter();
    }

    public static Vec3d b(Entity entity, Box box, double d2) {
        if (MinecraftClient.getInstance().player == null) {
            return box.getCenter();
        }
        float f2 = 0.005f;
        float f3 = 0.015f;
        float f4 = 0.0015f;
        float f5 = 0.015f;
        double d3 = box.getLengthX();
        double d4 = box.getLengthY();
        double d5 = box.getLengthZ();
        if (Q != entity.getId()) {
            Q = entity.getId();
            L = new Vec3d(0.0, d4 * (double)0.55f, 0.0);
            N = new Vec3d(st.Y(-0.02f, 0.02f), st.Y(-0.02f, 0.02f), st.Y(-0.02f, 0.02f));
        }
        L = L.add(N);
        double d6 = (d3 - (double)0.1f) / 2.0;
        double d7 = (d5 - (double)0.1f) / 2.0;
        if (st.L.x >= d6) {
            N = new Vec3d(-st.Y(f2, f3), st.N.y, st.N.z);
        } else if (st.L.x <= -d6) {
            N = new Vec3d(st.Y(f2, f3), st.N.y, st.N.z);
        }
        if (st.L.y >= d4 * 0.75) {
            N = new Vec3d(st.N.x, -st.Y(f4, f5), st.N.z);
        } else if (st.L.y <= d4 * (double)0.3f) {
            N = new Vec3d(st.N.x, st.Y(f4, f5), st.N.z);
        }
        if (st.L.z >= d7) {
            N = new Vec3d(st.N.x, st.N.y, -st.Y(f2, f3));
        } else if (st.L.z <= -d7) {
            N = new Vec3d(st.N.x, st.N.y, st.Y(f2, f3));
        }
        L = L.add(st.Y(-0.05f, 0.05f), 0.0, st.Y(-0.05f, 0.05f));
        L = new Vec3d(MathHelper.clamp(st.L.x, -d6, d6), MathHelper.clamp(st.L.y, d4 * (double)0.3f, d4 * 0.75), MathHelper.clamp(st.L.z, -d7, d7));
        Vec3d vec3d = new Vec3d(box.getCenter().x, box.minY, box.getCenter().z);
        Vec3d vec3d2 = vec3d.add(L);
        if (!AuraRaycast.rayEnters((Vec3d)RotationMath.toward((Vec3d)vec3d2).vector(), (double)d2, (Box)box)) {
            float f6 = (float)(d3 / 2.0) * 0.8f;
            for (float f7 = -f6; f7 <= f6; f7 += 0.1f) {
                for (float f8 = -f6; f8 <= f6; f8 += 0.1f) {
                    float f9 = (float)(d4 * (double)0.9f);
                    while ((double)f9 >= d4 * (double)0.3f) {
                        Vec3d vec3d3 = vec3d.add(f7, f9, f8);
                        if (AuraRaycast.rayEnters((Vec3d)RotationMath.toward((Vec3d)vec3d3).vector(), (double)d2, (Box)box)) {
                            L = new Vec3d(f7, f9, f8);
                            return vec3d.add(L);
                        }
                        f9 -= 0.1f;
                    }
                }
            }
        }
        return vec3d2;
    }

    public static Vec3d m(Box box, Vec3d vec3d, double d2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (vec3d == null || minecraftClient.player == null || minecraftClient.world == null) {
            return vec3d;
        }
        if (st.R(box, vec3d, d2)) {
            return vec3d;
        }
        Vec3d vec3d2 = null;
        double d3 = Double.MAX_VALUE;
        for (double d4 = box.minX; d4 <= box.maxX; d4 += 0.12) {
            for (double d5 = box.minY; d5 <= box.maxY; d5 += 0.12) {
                for (double d6 = box.minZ; d6 <= box.maxZ; d6 += 0.12) {
                    double d7;
                    Vec3d vec3d3 = new Vec3d(d4, d5, d6);
                    if (!st.R(box, vec3d3, d2) || !((d7 = vec3d3.squaredDistanceTo(vec3d)) < d3)) continue;
                    d3 = d7;
                    vec3d2 = vec3d3;
                }
            }
        }
        return vec3d2 != null ? vec3d2 : vec3d;
    }

    private static boolean R(Box box, Vec3d vec3d, double d2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return false;
        }
        Vec3d vec3d2 = minecraftClient.player.getEyePos();
        double d3 = vec3d2.distanceTo(vec3d);
        if (d3 > d2) {
            return false;
        }
        Vec3d vec3d3 = vec3d.subtract(vec3d2).normalize();
        if (!AuraRaycast.rayEnters((Vec3d)vec3d3, (double)(d3 + 0.2), (Box)box)) {
            return false;
        }
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, minecraftClient.player));
        return blockHitResult == null || blockHitResult.getType() == HitResult.Type.field_1333 || vec3d2.squaredDistanceTo(blockHitResult.getPos()) >= vec3d2.squaredDistanceTo(vec3d) - 1.0E-4;
    }

    private static float Y(float f2, float f3) {
        return (float)(ThreadLocalRandom.current().nextDouble() * (double)(f3 - f2) + (double)f2);
    }
}

