/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.RotationController
 */
package com.blacklist.loader.features.donut;

import com.blacklist.control.RotationController;
import java.util.function.BooleanSupplier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;

public final class mv {
    private static ClientPlayerEntity V;
    private static BlockHitResult v;
    private static BooleanSupplier H;
    private static int E;
    private static boolean S;
    private static int W;

    public static void b(MinecraftClient minecraftClient, BlockHitResult blockHitResult, BooleanSupplier booleanSupplier) {
        if (V == minecraftClient.player && v != null && minecraftClient.player.age - E <= 5) {
            return;
        }
        V = minecraftClient.player;
        v = blockHitResult;
        H = booleanSupplier;
        E = mv.V.age;
        S = false;
        W = -1;
    }

    private static boolean C(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity == V && v != null && clientPlayerEntity.age - E <= 5 && MinecraftClient.getInstance().player == clientPlayerEntity && !clientPlayerEntity.hasVehicle() && !RotationController.hasOwner();
    }

    public static float x(ClientPlayerEntity clientPlayerEntity) {
        if (!mv.C(clientPlayerEntity)) {
            return clientPlayerEntity.getYaw();
        }
        S = true;
        Vec3d vec3d = v.getPos().subtract(clientPlayerEntity.getEyePos());
        return (float)Math.toDegrees(Math.atan2(-vec3d.x, vec3d.z));
    }

    public static float p(ClientPlayerEntity clientPlayerEntity) {
        if (!mv.C(clientPlayerEntity)) {
            return clientPlayerEntity.getPitch();
        }
        Vec3d vec3d = v.getPos().subtract(clientPlayerEntity.getEyePos());
        return (float)(-Math.toDegrees(Math.atan2(vec3d.y, Math.hypot(vec3d.x, vec3d.z))));
    }

    public static void afterMovement(ClientPlayerEntity clientPlayerEntity) {
        if (mv.C(clientPlayerEntity) && S) {
            if (W < 0) {
                W = clientPlayerEntity.age;
                return;
            }
            if (clientPlayerEntity.age <= W) {
                return;
            }
            if (H != null) {
                if (!H.getAsBoolean()) {
                    return;
                }
                H = null;
                W = clientPlayerEntity.age - 1;
            }
            if (clientPlayerEntity.age <= W + 2) {
                return;
            }
        }
        V = null;
        v = null;
        H = null;
        S = false;
        W = -1;
    }

    static {
        W = -1;
    }
}

