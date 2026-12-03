/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatServices
 *  com.blacklist.loader.CollisionBoost
 *  com.blacklist.loader.CollisionBoost$Host
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CombatServices;
import com.blacklist.loader.CollisionBoost;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.entity.Entity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class v
implements CollisionBoost {
    private int t;
    private ClientPlayerEntity x;
    private ClientWorld A;
    private int e = -1;
    private Box T;
    private boolean d;

    public static double f(double d2, int n2) {
        if (!Double.isFinite(d2)) {
            return 0.0;
        }
        return Math.min(0.08, Math.max(0.0, d2) * (double)Math.max(0, n2));
    }

    public static Box A(Box box, Box box2) {
        return box.union(box2).expand(0.19);
    }

    public static Vec3d x(float f2, float f3, float f4) {
        if (!(Float.isFinite(f2) && Float.isFinite(f3) && Float.isFinite(f4))) {
            return Vec3d.ZERO;
        }
        double d2 = Math.toRadians(f4);
        return new Vec3d(Math.cos(d2) * (double)f2 - Math.sin(d2) * (double)f3, 0.0, Math.cos(d2) * (double)f3 + Math.sin(d2) * (double)f2).normalize();
    }

    public static boolean J(Entity entity2) {
        return (entity2 instanceof LivingEntity || entity2 instanceof AbstractBoatEntity || entity2 instanceof AbstractMinecartEntity) && !(entity2 instanceof ArmorStandEntity) && !(entity2 instanceof BatEntity) && !(entity2 instanceof ParrotEntity) && !entity2.noClip && entity2.isAlive() && !entity2.isSpectator() && !entity2.hasVehicle() && entity2.isPushable();
    }

    public void reset() {
        this.t = 0;
        this.d = false;
        this.d();
    }

    public void corrected(CollisionBoost.Host host) {
        if (this.t == 0) {
            BlacklistLog.debug((String)"GrimSpeed", (String)"Position correction: suspending sprint assistance and collision boost for 20 ticks", (Object[])new Object[0]);
        }
        this.t = 20;
        this.d();
        host.status("Recovering after correction");
    }

    public void tick(CollisionBoost.Host host) {
        this.d = false;
        this.d();
        if (this.t > 0) {
            if (--this.t == 0) {
                BlacklistLog.debug((String)"GrimSpeed", (String)"Correction recovery complete; checking contact next tick", (Object[])new Object[0]);
            }
            host.status("Recovering after correction");
            return;
        }
        if (!host.available()) {
            return;
        }
        host.status("Waiting for collision");
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.x = minecraftClient.player;
        this.A = minecraftClient.world;
        this.e = this.x.age;
        this.T = this.x.getBoundingBox();
    }

    private void d() {
        this.x = null;
        this.A = null;
        this.e = -1;
        this.T = null;
    }

    public PlayerInput assistInput(CollisionBoost.Host host, ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.x != clientPlayerEntity || clientPlayerEntity != minecraftClient.player || this.A != minecraftClient.world || this.e != clientPlayerEntity.age) {
            return playerInput;
        }
        if (!host.available() || !playerInput.comp_3159() || playerInput.comp_3160() || playerInput.sneak() || clientPlayerEntity.getHungerManager().getFoodLevel() <= 6 || CombatServices.tunnelSteering()) {
            return playerInput;
        }
        if (Aura.suppressSprint()) {
            return playerInput;
        }
        boolean bl = clientPlayerEntity.isSprinting() && clientPlayerEntity.isOnGround() && !clientPlayerEntity.horizontalCollision && !clientPlayerEntity.getAbilities().allowFlying && clientPlayerEntity.getVelocity().y <= 0.0 && minecraftClient.world.isSpaceEmpty(clientPlayerEntity, clientPlayerEntity.getBoundingBox().stretch(0.0, 1.3, 0.0));
        this.d = true;
        return new PlayerInput(playerInput.comp_3159(), playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162(), playerInput.comp_3163() || bl, playerInput.sneak(), true);
    }

    public void afterMovement(CollisionBoost.Host host, ClientPlayerEntity clientPlayerEntity) {
        if (this.x != clientPlayerEntity) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Box box = this.T;
        boolean bl = clientPlayerEntity == minecraftClient.player && this.A == minecraftClient.world && this.e == clientPlayerEntity.age;
        this.d();
        if (!bl || box == null) {
            host.status("Movement unavailable");
            return;
        }
        if (!host.available()) {
            return;
        }
        Vec3d vec3d = v.x(clientPlayerEntity.sidewaysSpeed, clientPlayerEntity.forwardSpeed, clientPlayerEntity.getYaw());
        if (vec3d.lengthSquared() == 0.0) {
            host.status("Waiting for movement input");
            return;
        }
        int n2 = 0;
        for (Entity entity2 : minecraftClient.world.getOtherEntities(clientPlayerEntity, v.A(box, clientPlayerEntity.getBoundingBox()), v::J)) {
            if (EntityPredicates.canBePushedBy(entity2).test(clientPlayerEntity) && ++n2 >= host.limit()) break;
        }
        if (n2 == 0) {
            host.status(this.d ? "Sprint assist" : "Waiting for collision");
            return;
        }
        Vec3d vec3d2 = clientPlayerEntity.getVelocity();
        double d2 = v.f(host.boost(), n2);
        clientPlayerEntity.setVelocity(vec3d2.x + vec3d.x * d2, vec3d2.y, vec3d2.z + vec3d.z * d2);
        host.status(String.format(Locale.ROOT, "Boosting: %d %s (+%.2f)", n2, n2 == 1 ? "entity" : "entities", d2));
    }
}

