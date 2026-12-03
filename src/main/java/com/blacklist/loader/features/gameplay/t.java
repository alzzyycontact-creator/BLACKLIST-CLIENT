/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.MovementControl
 *  com.blacklist.loader.FlightControl
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.FlightControl;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class t
implements FlightControl {
    private ClientPlayerEntity X;
    private boolean q;
    private boolean p;
    private boolean K;
    private float J;
    private float s;

    public void tick(ClientPlayerEntity clientPlayerEntity, boolean bl, double d2, double d3) {
        if (bl) {
            this.t(clientPlayerEntity, d2);
        } else {
            this.p(clientPlayerEntity, d2, d3);
        }
    }

    private void t(ClientPlayerEntity clientPlayerEntity, double d2) {
        PlayerAbilities playerAbilities = clientPlayerEntity.getAbilities();
        if (this.X != clientPlayerEntity) {
            this.release();
            this.X = clientPlayerEntity;
            this.K = playerAbilities.allowFlying;
            this.q = playerAbilities.flying;
            this.J = playerAbilities.flySpeed;
        }
        if (playerAbilities.flying != this.p) {
            this.q = playerAbilities.flying;
        }
        if (playerAbilities.flySpeed != this.s) {
            this.J = playerAbilities.flySpeed;
        }
        if (!playerAbilities.allowFlying) {
            this.K = false;
        }
        boolean bl = !playerAbilities.flying;
        playerAbilities.allowFlying = true;
        this.p = true;
        playerAbilities.flying = true;
        playerAbilities.flySpeed = this.s = (float)d2 * 0.05f;
        if (bl) {
            clientPlayerEntity.sendAbilitiesUpdate();
        }
    }

    private void p(ClientPlayerEntity clientPlayerEntity, double d2, double d3) {
        this.release();
        Vec3d vec3d = clientPlayerEntity.getVelocity();
        if (!clientPlayerEntity.isOnGround() && vec3d.y < 0.0 && !clientPlayerEntity.isTouchingWater() && !clientPlayerEntity.isInLava()) {
            Vec3d vec3d2 = MovementControl.direction().multiply(d2 * 0.15);
            Vec3d vec3d3 = MovementControl.approach((Vec3d)new Vec3d(vec3d.x, 0.0, vec3d.z), (Vec3d)vec3d2, (double)0.04);
            clientPlayerEntity.setVelocity(vec3d3.x, Math.min(0.0, vec3d.y + Math.min(0.08, -d3 - vec3d.y)), vec3d3.z);
        }
    }

    public void release() {
        if (this.X == null) {
            return;
        }
        PlayerAbilities playerAbilities = this.X.getAbilities();
        boolean bl = playerAbilities.flying;
        if (playerAbilities.allowFlying) {
            playerAbilities.allowFlying = this.K;
        }
        if (playerAbilities.flying == this.p) {
            boolean bl2 = playerAbilities.flying = playerAbilities.allowFlying && this.q;
        }
        if (playerAbilities.flySpeed == this.s) {
            playerAbilities.flySpeed = this.J;
        }
        if (bl != playerAbilities.flying && this.X == MinecraftClient.getInstance().player && this.X.isAlive()) {
            this.X.sendAbilitiesUpdate();
        }
        this.X = null;
    }

    public void serverAbilities() {
        this.X = null;
    }
}

