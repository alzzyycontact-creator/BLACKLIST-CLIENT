/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.MovementControl
 *  com.blacklist.loader.SpeedBoost
 *  com.blacklist.loader.SpeedBoost$Host
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.SpeedBoost;
import net.minecraft.entity.Entity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class b
implements SpeedBoost {
    private double x;
    private String q = "";
    private boolean e;
    private int Y;
    private boolean G;
    private String h = "";
    private int H;
    private int J;

    public void enable(String string) {
        this.disable();
        this.h = string;
    }

    public void disable() {
        this.p();
        this.h = "";
        this.H = 0;
        this.J = 0;
    }

    private void p() {
        this.x = 0.0;
        this.q = "";
        this.Y = 0;
        this.G = false;
        this.e = false;
    }

    public void corrected() {
        this.H = 20;
        this.J = 0;
    }

    public boolean recovering() {
        return this.H > 0;
    }

    public int collisionEntities() {
        return this.J;
    }

    public void tick(SpeedBoost.Host host) {
        boolean bl;
        boolean bl2;
        this.J = 0;
        boolean bl3 = bl2 = this.H > 0;
        if (bl2) {
            --this.H;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            return;
        }
        String string = host.mode();
        if (!this.h.equals(string)) {
            this.p();
            this.h = string;
        }
        if (!host.moving()) {
            this.p();
            return;
        }
        Vec3d vec3d = MovementControl.direction();
        boolean bl4 = minecraftClient.player.isOnGround();
        if (string.equals("Entity Collision")) {
            if (!bl2) {
                this.A(host, minecraftClient, vec3d);
            }
            return;
        }
        if (vec3d.lengthSquared() == 0.0 || host.onlyOnGround() && !bl4) {
            this.x = 0.0;
            return;
        }
        if (!this.q.equals(string)) {
            this.x = 0.0;
            this.q = string;
        }
        boolean bl5 = bl = minecraftClient.player.hurtTime > 0;
        if (host.damageBoost() && bl && !this.G) {
            this.Y = 10;
        }
        this.G = bl;
        boolean bl6 = this.e = host.damageBoost() && this.Y-- > 0;
        if (this.Y < 0) {
            this.Y = 0;
        }
        if (string.equals("Vanilla") && !bl4) {
            return;
        }
        double d2 = switch (string) {
            case "BHop" -> 0.26;
            case "Strafe" -> 0.28;
            case "LowHop" -> 0.22;
            default -> 0.13;
        };
        double d3 = d2 * host.multiplier() * (this.e ? 1.15 : 1.0);
        this.x = host.smoothAccel() ? this.x + (d3 - this.x) * 0.3 : d3;
        Vec3d vec3d2 = minecraftClient.player.getVelocity();
        Vec3d vec3d3 = vec3d.multiply(this.x);
        Vec3d vec3d4 = new Vec3d(vec3d2.x, 0.0, vec3d2.z);
        double d4 = (string.equals("Strafe") && !bl4 ? 0.04 * host.strafeStrength() : 0.08) * b.y(host.multiplier());
        vec3d4 = MovementControl.approach((Vec3d)vec3d4, (Vec3d)vec3d3, (double)d4);
        minecraftClient.player.setVelocity(vec3d4.x, vec3d2.y, vec3d4.z);
        if (bl4 && host.autoJump() && !string.equals("Vanilla") && vec3d2.y <= 0.0) {
            if (string.equals("LowHop")) {
                minecraftClient.player.setVelocity(vec3d4.x, 0.32, vec3d4.z);
            } else {
                minecraftClient.player.jump();
            }
        }
    }

    public static double y(double d2) {
        return Math.max(1.0, d2 - 4.0);
    }

    private void A(SpeedBoost.Host host, MinecraftClient minecraftClient, Vec3d vec3d) {
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (vec3d.lengthSquared() == 0.0 || clientPlayerEntity.hasVehicle() || clientPlayerEntity.isSpectator() || clientPlayerEntity.getAbilities().flying || clientPlayerEntity.isGliding() || clientPlayerEntity.isInSneakingPose() || clientPlayerEntity.hurtTime > 0) {
            return;
        }
        Box box = clientPlayerEntity.getBoundingBox().expand(0.19);
        for (Entity entity2 : minecraftClient.world.getOtherEntities(clientPlayerEntity, box, entity -> entity instanceof LivingEntity && !(entity instanceof ArmorStandEntity) && entity.isAlive() && !entity.isSpectator() && !entity.hasVehicle() && entity.isPushable())) {
            if (EntityPredicates.canBePushedBy(entity2).test(clientPlayerEntity) && ++this.J >= host.collisionLimit()) break;
        }
        if (this.J == 0) {
            return;
        }
        double d2 = Math.min(0.08, host.collisionBoost() * (double)this.J);
        Vec3d vec3d2 = clientPlayerEntity.getVelocity();
        clientPlayerEntity.setVelocity(vec3d2.x + vec3d.x * d2, vec3d2.y, vec3d2.z + vec3d.z * d2);
    }
}

