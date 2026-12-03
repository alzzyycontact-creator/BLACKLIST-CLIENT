/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.MovementControl
 *  com.blacklist.loader.BoatSteering
 *  com.blacklist.loader.BoatSteering$Host
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.BoatSteering;
import com.blacklist.loader.features.gameplay.s;
import com.blacklist.render.BlacklistLog;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.block.AbstractBlock;

public final class e
implements BoatSteering {
    private AbstractBoatEntity S;
    private s X;
    private double f;
    private long L;
    private int T;
    private int N;

    public void tick(BoatSteering.Host host) {
        if (this.S == null) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null || minecraftClient.player.getVehicle() != this.S || this.S.getControllingPassenger() != minecraftClient.player) {
            this.release(host, "Left the boat");
        }
    }

    public void corrected(BoatSteering.Host host) {
        if (this.S == null || this.X == null) {
            return;
        }
        this.X.f();
        ++this.T;
        this.N = 40;
        host.status("Server corrected the boat; try a lower speed");
        if (this.T == 1 || this.T % 20 == 0) {
            BlacklistLog.warn((String)"BoatFly", (String)"Server corrected the boat position ({} so far, speed {} b/s)", (Object[])new Object[]{this.T, host.speed()});
        }
    }

    public void fly(BoatSteering.Host host, AbstractBoatEntity abstractBoatEntity) {
        Vec3d vec3d;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (abstractBoatEntity != this.S) {
            this.release(host, this.S == null ? null : "Changed boats");
            this.S = abstractBoatEntity;
            this.X = new s();
            this.f = abstractBoatEntity.getY();
            BlacklistLog.debug((String)"BoatFly", (String)"Flying {} at {}", (Object[])new Object[]{abstractBoatEntity.getName().getString(), abstractBoatEntity.getBlockPos().toShortString()});
        }
        ++this.L;
        this.X.p(abstractBoatEntity.getY() - this.f, abstractBoatEntity.groundCollision || !e.V(abstractBoatEntity));
        this.f = abstractBoatEntity.getY();
        GameOptions gameOptions = minecraftClient.options;
        boolean bl = minecraftClient.currentScreen == null && MovementControl.canMove();
        Vec3d vec3d2 = vec3d = bl ? MovementControl.direction() : Vec3d.ZERO;
        int n2 = !bl ? 0 : (gameOptions.jumpKey.isPressed() ? 1 : 0) - (MovementControl.physicalKeyDown((KeyBinding)gameOptions.sprintKey) ? 1 : 0);
        int n3 = this.X.h();
        Vec3d vec3d3 = this.X.C(vec3d, host.speed() / 20.0, host.smoothing(), n2, host.verticalSpeed() / 20.0, host.fallSpeed() / 20.0, host.antiKick());
        if (this.X.h() == 1 && n3 == 0) {
            BlacklistLog.debug((String)"BoatFly", (String)"Anti Kick dip after {} floating ticks; later dips are not logged", (Object[])new Object[]{40});
        }
        abstractBoatEntity.setYaw(minecraftClient.player.getYaw());
        abstractBoatEntity.setVelocity(vec3d3);
        boolean bl2 = this.X.w().lengthSquared() > 1.0E-4;
        abstractBoatEntity.setPaddlesMoving(bl2, bl2);
        if (this.N > 0) {
            --this.N;
            return;
        }
        if (this.X.e()) {
            host.status("Anti Kick dip");
        } else if (bl2 || n2 != 0) {
            host.status("Flying");
        } else {
            host.status(host.fallSpeed() > 0.0 ? "Gliding down" : "Hovering");
        }
    }

    private static boolean V(AbstractBoatEntity abstractBoatEntity) {
        return abstractBoatEntity.getEntityWorld().getStatesInBox(abstractBoatEntity.getBoundingBox().expand(0.0625).stretch(0.0, -0.55, 0.0)).allMatch(AbstractBlock$AbstractBlockState::isAir);
    }

    public void release(BoatSteering.Host host, String string) {
        this.F(string);
        if (host != null) {
            host.status("Ride a boat");
        }
    }

    private void F(String string) {
        if (this.S != null && string != null) {
            BlacklistLog.debug((String)"BoatFly", (String)"{} after {} ticks: {} anti kick dips, {} server corrections", (Object[])new Object[]{string, this.L, this.X == null ? 0 : this.X.h(), this.T});
        }
        this.S = null;
        this.X = null;
        this.L = 0L;
        this.T = 0;
        this.N = 0;
    }

    public void close() {
        this.F("Feature closed");
    }
}

