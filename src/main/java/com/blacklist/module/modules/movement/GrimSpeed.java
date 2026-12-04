/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.CollisionBoostFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.CollisionBoost;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.network.ClientPlayerEntity;

public final class GrimSpeed
extends Module {
    private static GrimSpeed Y;
    private final NumberSetting O = this.addSetting(new NumberSetting(this, "Collision Boost", "Horizontal impulse per colliding entity, up to 0.08 total", 0.02, 0.01, 0.06, 0.01){

        @Override
        public String getValueAsString() {
            return String.format(Locale.ROOT, "%.2f", this.getValue());
        }
    });
    private final NumberSetting J = this.addSetting(new NumberSetting("Collision Limit", "Maximum contributing entities", 1.0, 1.0, 3.0, 1.0));
    private final BooleanSetting l = this.addSetting(new BooleanSetting("Sprint Jump", "Sprint and jump normally while moving forward, including in open space", true));
    private String n = "Waiting for collision";
    private static final boolean S;
    private static Supplier<CollisionBoost> u;
    private static Supplier<CollisionBoost> K;
    private final CollisionBoost G;
    private CollisionBoost x = this.G = S ? null : new com.blacklist.loader.features.gameplay.v();
    private final CollisionBoost.Host U = new CollisionBoost.Host(){

        @Override
        public double boost() {
            return (Double)GrimSpeed.this.O.getValue();
        }

        @Override
        public int limit() {
            return ((Double)GrimSpeed.this.J.getValue()).intValue();
        }

        @Override
        public boolean available() {
            return GrimSpeed.this.O();
        }

        @Override
        public void status(String string) {
            GrimSpeed.this.n = string;
        }
    };

    public GrimSpeed() {
        super("Grim Speed", "Sprint jumps normally and adds an experimental speed boost when you bump into entities", Category.MOVEMENT, -1);
        Y = this;
    }

    private CollisionBoost P() {
        CollisionBoost collisionBoost;
        if (!S) {
            return this.G;
        }
        CollisionBoost collisionBoost2 = collisionBoost = u == null ? null : u.get();
        if (collisionBoost != this.x) {
            this.x = collisionBoost;
            if (collisionBoost != null) {
                BlacklistLog.debug("GrimSpeed", "Sprint assistance and collision boost attached", new Object[0]);
            }
        }
        return collisionBoost;
    }

    private CollisionBoost p() {
        if (!S) {
            return this.G;
        }
        CollisionBoost collisionBoost = K == null ? null : K.get();
        return collisionBoost != null && collisionBoost == this.x ? collisionBoost : null;
    }

    public static void useStreamedBoost(Supplier<CollisionBoost> supplier, Supplier<CollisionBoost> supplier2) {
        if (!S) {
            throw new IllegalStateException("The streamed Grim Speed host requires its bootstrap marker");
        }
        u = Objects.requireNonNull(supplier);
        K = Objects.requireNonNull(supplier2);
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        CollisionBoost collisionBoost;
        if (Y != null && Y.isRuntimeActive() && clientPlayerEntity == GrimSpeed.getMc().player && (collisionBoost = Y.p()) != null) {
            collisionBoost.corrected(GrimSpeed.Y.U);
        }
    }

    @Override
    public void onEnable() {
        this.onDisable();
        BlacklistLog.debug("GrimSpeed", "Enabled: sprint jump={}, collision boost={}, limit={}, total collision cap=0.08", this.l.getValue(), this.O.getValue(), ((Double)this.J.getValue()).intValue());
    }

    @Override
    public void onDisable() {
        CollisionBoost collisionBoost = this.p();
        if (collisionBoost != null) {
            collisionBoost.reset();
        }
        this.n = "Waiting for collision";
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() ? this.n : "Inactive";
    }

    @Override
    public void onTick() {
        CollisionBoost collisionBoost = this.P();
        if (collisionBoost == null) {
            this.n = "Waiting for the feature to load";
            return;
        }
        collisionBoost.tick(this.U);
    }

    private boolean O() {
        if (!this.isInGame() || !MovementControl.canMove()) {
            this.n = "Movement unavailable";
            return false;
        }
        if (TargetStrafe.overridesSpeed()) {
            this.n = "Pause: Target Strafe is orbiting";
            return false;
        }
        if (MovementControl.enabled("Speed")) {
            this.n = "Pause: Speed is enabled";
            return false;
        }
        Fly fly = Fly.getInstance();
        if (fly != null && fly.controlsMotion()) {
            this.n = "Pause: Fly is enabled";
            return false;
        }
        AirStuck airStuck = AirStuck.getInstance();
        if (airStuck != null && airStuck.shouldFreeze()) {
            this.n = "Pause: AirStuck is enabled";
            return false;
        }
        ElytraMotion elytraMotion = ElytraMotion.getInstance();
        if (elytraMotion != null && elytraMotion.shouldFreeze()) {
            this.n = "Pause: ElytraMotion is holding";
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = GrimSpeed.mc.player;
        if (GrimSpeed.mc.currentScreen != null || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.isClimbing() || clientPlayerEntity.hasVehicle() || clientPlayerEntity.isSpectator() || clientPlayerEntity.getAbilities().flying || clientPlayerEntity.isGliding() || clientPlayerEntity.isInSneakingPose() || clientPlayerEntity.isSneaking() || clientPlayerEntity.isSleeping() || clientPlayerEntity.hasBlindnessEffect() || clientPlayerEntity.noClip || clientPlayerEntity.hurtTime > 0) {
            this.n = "Waiting for normal movement";
            return false;
        }
        if (clientPlayerEntity.isUsingItem()) {
            this.n = "Pause: using item";
            return false;
        }
        return true;
    }

    public static PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        GrimSpeed grimSpeed = Y;
        if (clientPlayerEntity == null || grimSpeed == null || !grimSpeed.isRuntimeActive() || !((Boolean)grimSpeed.l.getValue()).booleanValue()) {
            return playerInput;
        }
        CollisionBoost collisionBoost = grimSpeed.p();
        if (collisionBoost == null) {
            return playerInput;
        }
        try {
            return collisionBoost.assistInput(grimSpeed.U, clientPlayerEntity, playerInput);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("GrimSpeed", "Input assistance failed; disabling and keeping native input", runtimeException);
            grimSpeed.disable();
            return playerInput;
        }
    }

    public static void afterMovement(ClientPlayerEntity clientPlayerEntity) {
        GrimSpeed grimSpeed = Y;
        if (clientPlayerEntity == null || grimSpeed == null || !grimSpeed.isRuntimeActive()) {
            return;
        }
        CollisionBoost collisionBoost = grimSpeed.p();
        if (collisionBoost == null) {
            return;
        }
        try {
            collisionBoost.afterMovement(grimSpeed.U, clientPlayerEntity);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("GrimSpeed", "Collision phase failed; disabling and clearing pending boost", runtimeException);
            grimSpeed.disable();
        }
    }

    static {
        S = GrimSpeed.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

