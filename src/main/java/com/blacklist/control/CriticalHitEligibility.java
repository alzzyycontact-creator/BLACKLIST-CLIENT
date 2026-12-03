/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket
 *  net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket
 *  net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket$Mode
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.control;

import com.blacklist.control.MovementControl;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.MinecraftClient;

public final class CriticalHitEligibility {
    private static double w;
    private static double c;
    private static boolean s;
    private static boolean e;
    private static boolean u;
    private static float a;
    private static float f;
    private static boolean r;

    public static synchronized void reported(Packet<?> packet) {
        if (packet instanceof PlayerMoveC2SPacket) {
            PlayerMoveC2SPacket playerMoveC2SPacket = (PlayerMoveC2SPacket)packet;
            if (playerMoveC2SPacket.changesLook()) {
                a = playerMoveC2SPacket.getYaw(a);
                f = playerMoveC2SPacket.getPitch(f);
                r = true;
            }
            double d = playerMoveC2SPacket.getY(w);
            if (playerMoveC2SPacket.isOnGround()) {
                c = 0.0;
            } else if (playerMoveC2SPacket.changesPosition() && s) {
                double d2 = w - d;
                double d3 = c = d2 < 0.0 ? 0.0 : c + d2;
            }
            if (playerMoveC2SPacket.changesPosition()) {
                w = d;
                s = true;
            }
            e = playerMoveC2SPacket.isOnGround();
        } else if (packet instanceof ClientCommandC2SPacket) {
            ClientCommandC2SPacket clientCommandC2SPacket = (ClientCommandC2SPacket)packet;
            if (clientCommandC2SPacket.getMode() == ClientCommandC2SPacket.Mode.START_SPRINTING) {
                u = true;
            } else if (clientCommandC2SPacket.getMode() == ClientCommandC2SPacket.Mode.STOP_SPRINTING) {
                u = false;
            }
        }
    }

    public static synchronized void resetReports() {
        s = false;
        c = 0.0;
        w = 0.0;
        e = true;
        u = false;
        r = false;
    }

    public static synchronized boolean sprintReported(boolean bl) {
        return u == bl;
    }

    public static synchronized Vec3d reportedLook(Vec3d vec3d) {
        return r ? Vec3d.fromPolar((float)f, (float)a) : vec3d;
    }

    public static boolean ready(PlayerEntity playerEntity, Entity entity) {
        if (!CriticalHitEligibility.eligible(playerEntity, entity)) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.getServer() != null && MovementControl.enabled("NoFall")) {
            return false;
        }
        return CriticalHitEligibility.reportedWindow(playerEntity.getY(), playerEntity.getVelocity().y, playerEntity.getAttackCooldownProgress(0.0f));
    }

    public static boolean shouldReleaseSprint(PlayerEntity playerEntity, Entity entity) {
        return playerEntity != null && CriticalHitEligibility.shouldReleaseSprint(playerEntity.getVelocity().y, playerEntity.getAttackCooldownProgress(1.0f), playerEntity.isOnGround(), playerEntity.isClimbing(), playerEntity.isTouchingWater() || playerEntity.isInLava(), playerEntity.hasBlindnessEffect(), playerEntity.hasVehicle(), playerEntity.getAbilities().flying || playerEntity.isGliding(), entity instanceof LivingEntity);
    }

    public static boolean shouldReleaseSprint(double d, float f, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7) {
        return d < 0.0 && f >= 1.0f && !bl && !bl2 && !bl3 && !bl4 && !bl5 && !bl6 && bl7;
    }

    public static synchronized boolean reportedWindow(double d, double d2, float f) {
        return CriticalHitEligibility.reportedWindow(s, w, c, e, u, d, d2, f);
    }

    public static boolean reportedWindow(boolean bl, double d, double d2, boolean bl2, boolean bl3, double d3, double d4, float f) {
        return bl && !bl2 && !bl3 && d2 > 0.0 && Math.abs(d3 - d) <= 2.0E-4 && d4 < 0.0 && f >= 1.0f;
    }

    public static boolean eligible(PlayerEntity playerEntity, Entity entity) {
        return playerEntity != null && CriticalHitEligibility.eligible(playerEntity.fallDistance, playerEntity.getAttackCooldownProgress(0.5f), playerEntity.isOnGround(), playerEntity.isClimbing(), playerEntity.isTouchingWater(), playerEntity.hasBlindnessEffect(), playerEntity.hasVehicle(), playerEntity.isSprinting(), entity instanceof LivingEntity);
    }

    public static boolean eligible(double d, float f, boolean bl, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7) {
        return f > 0.9f && d > 0.0 && !bl && !bl2 && !bl3 && !bl4 && !bl5 && !bl6 && bl7;
    }

    private CriticalHitEligibility() {
    }

    static {
        e = true;
    }
}

