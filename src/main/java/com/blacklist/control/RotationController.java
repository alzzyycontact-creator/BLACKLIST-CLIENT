/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.network.ClientPlayerEntity;

public final class RotationController {
    private static Owner W;
    private static Module k;
    private static float y;
    private static float f;
    private static int K;
    private static long m;
    private static Object j;
    private static int h;
    private static float b;
    private static float J;
    private static float C;
    private static float N;

    public static void clear() {
        W = null;
        k = null;
    }

    public static boolean owns(Owner owner) {
        return W == owner;
    }

    public static boolean hasOwner() {
        return W != null;
    }

    public static Owner owner() {
        return W;
    }

    public static boolean outranks(Owner owner, Owner owner2) {
        return owner2 == null || owner.ordinal() > owner2.ordinal();
    }

    public static void request(Owner owner, float f, float f2, double d) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity != null) {
            RotationController.requestFrom(owner, f, f2, d, clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
        }
    }

    public static void requestFrom(Owner owner, float f, float f2, double d, float f3, float f4) {
        if (owner != W && !RotationController.outranks(owner, W)) {
            return;
        }
        W = owner;
        k = null;
        float[] fArray = RotationController.step(f3, f4, f, f2, d);
        y = fArray[0];
        RotationController.f = fArray[1];
    }

    public static void request(Module module, Owner owner, float f, float f2, double d) {
        RotationController.request(owner, f, f2, d);
        if (W == owner) {
            k = module;
        }
    }

    public static float[] step(float f, float f2, float f3, float f4, double d) {
        double d2 = d <= 0.0 ? 1.0 : Math.clamp(d, 0.0, 1.0);
        return new float[]{f + MathHelper.wrapDegrees((float)(f3 - f)) * (float)d2, MathHelper.clamp((float)(f2 + (f4 - f2) * (float)d2), (float)-90.0f, (float)90.0f)};
    }

    public static void commit() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (W == null || !InteractionController.allowed(k) || k != null && !k.isRuntimeActive()) {
            return;
        }
        if (InteractionController.manualUseThisTick()) {
            RotationController.i();
            return;
        }
        float f = minecraftClient.player.getYaw();
        float f2 = minecraftClient.player.getPitch();
        minecraftClient.player.setYaw(y);
        minecraftClient.player.setPitch(RotationController.f);
        if (W == Owner.BOT) {
            j = minecraftClient.player;
            h = minecraftClient.player.age;
            b = f;
            J = f2;
            C = y;
            N = RotationController.f;
        }
    }

    public static float smoothedYaw(ClientPlayerEntity clientPlayerEntity, float f) {
        if (!RotationController.r(clientPlayerEntity)) {
            return Float.NaN;
        }
        return b + MathHelper.wrapDegrees((float)(C - b)) * MathHelper.clamp((float)f, (float)0.0f, (float)1.0f);
    }

    public static float smoothedPitch(ClientPlayerEntity clientPlayerEntity, float f) {
        if (!RotationController.r(clientPlayerEntity)) {
            return Float.NaN;
        }
        return MathHelper.lerp((float)MathHelper.clamp((float)f, (float)0.0f, (float)1.0f), (float)J, (float)N);
    }

    private static boolean r(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity == j && clientPlayerEntity.age == h && !clientPlayerEntity.hasVehicle() && clientPlayerEntity.getYaw() == C && clientPlayerEntity.getPitch() == N && !ControlServices.cameraFree();
    }

    private static void i() {
        ++K;
        long l = System.nanoTime();
        if (m != 0L && l - m < 5000000000L) {
            return;
        }
        BlacklistLog.info("Rotation", "Held {} turn for your own right-click so the use and movement facing match ({} held since last note)", new Object[]{W, K});
        m = l;
        K = 0;
    }

    public static float[] toward(Vec3d vec3d, Vec3d vec3d2) {
        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        return new float[]{(float)Math.toDegrees(Math.atan2(vec3d3.z, vec3d3.x)) - 90.0f, (float)(-Math.toDegrees(Math.atan2(vec3d3.y, Math.hypot(vec3d3.x, vec3d3.z))))};
    }

    private RotationController() {
    }

    static {
        h = Integer.MIN_VALUE;
    }

    public static enum Owner {

        RETURN,
        AUTODRAIN,
        ORDERS,
        BOT,
        TUNNEL,
        PLACEMENT,
        AURA,
        MACE,
        ELYTRAMACE,
        AUTOCART,
        AUTOCRYSTAL,
        AUTOMLG,
        WINDHOP,
        PEARLCATCH;

    }
}

