/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.StrafeFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.StrafeOrbit;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.network.ClientPlayerEntity;

public final class TargetStrafe
extends Module {
    private static TargetStrafe n;
    private final ModeSetting g = this.addSetting(new ModeSetting("Mode", "Native presses real movement keys at normal speed for anti-cheat servers; Fast overrides your speed and will flag on them", "Native", "Native", "Fast"));
    private final NumberSetting H = this.addSetting(new NumberSetting("Distance", "Distance to hold from the target center, capped inside actual attack reach", 2.4, 1.5, 3.0, 0.1));
    private final NumberSetting F = this.addSetting(new NumberSetting("Speed", "Horizontal orbit speed in blocks per tick", 1.0, 0.1, 1.2, 0.1));
    private final NumberSetting L = this.addSetting(new NumberSetting("Radius", "Distance from the target center, capped inside actual attack reach", 1.0, 1.0, 3.0, 0.1));
    private final ModeSetting p = this.addSetting(new ModeSetting("Direction", "Starting orbit direction; reverse when the path is blocked", "Clockwise", "Clockwise", "Counterclockwise"));
    private final BooleanSetting h = this.addSetting(new BooleanSetting("Auto Jump", "Jump while orbiting when grounded with clear headroom", false));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Avoid Edges", "Require ground below the orbit path; sneak pauses automatic movement", true));
    private long s;
    private String B = "Waiting for Kill Aura";
    private static final boolean c;
    private static Supplier<StrafeOrbit> C;
    private static Supplier<StrafeOrbit> A;
    private final StrafeOrbit J;
    private StrafeOrbit x = this.J = c ? null : new com.blacklist.loader.features.gameplay.f();
    private final StrafeOrbit.Host G = new StrafeOrbit.Host(){

        @Override
        public boolean active() {
            return TargetStrafe.this.isRuntimeActive();
        }

        @Override
        public boolean fast() {
            return TargetStrafe.this.Y();
        }

        @Override
        public double distance() {
            return (Double)TargetStrafe.this.H.getValue();
        }

        @Override
        public double speed() {
            return (Double)TargetStrafe.this.F.getValue();
        }

        @Override
        public double radius() {
            return (Double)TargetStrafe.this.L.getValue();
        }

        @Override
        public boolean clockwise() {
            return TargetStrafe.this.p.is("Clockwise");
        }

        @Override
        public String direction() {
            return (String)TargetStrafe.this.p.getValue();
        }

        @Override
        public boolean autoJump() {
            return (Boolean)TargetStrafe.this.h.getValue();
        }

        @Override
        public boolean avoidEdges() {
            return (Boolean)TargetStrafe.this.M.getValue();
        }

        @Override
        public LivingEntity availableTarget() {
            return TargetStrafe.this.b();
        }

        @Override
        public double reach() {
            return Aura.getInstance().getRange();
        }

        @Override
        public void status(String string) {
            TargetStrafe.this.G(string);
        }

        @Override
        public void diagnostic(String string) {
            TargetStrafe.this.i(string);
        }
    };

    public TargetStrafe() {
        super("Target Strafe", "Circles around Kill Aura's target for you", Category.MOVEMENT, -1);
        n = this;
        this.H.visibleWhen(() -> !this.Y());
        this.F.visibleWhen(this::Y);
        this.L.visibleWhen(this::Y);
    }

    private boolean Y() {
        return this.g.is("Fast");
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() ? this.B : "Inactive";
    }

    private StrafeOrbit z() {
        StrafeOrbit strafeOrbit;
        if (!c) {
            return this.J;
        }
        StrafeOrbit strafeOrbit2 = strafeOrbit = C == null ? null : C.get();
        if (strafeOrbit != this.x) {
            this.x = strafeOrbit;
            if (strafeOrbit != null) {
                BlacklistLog.debug("TargetStrafe", "Orbit attached in {} mode", this.g.getValue());
            }
        }
        return strafeOrbit;
    }

    private StrafeOrbit t() {
        if (!c) {
            return this.J;
        }
        StrafeOrbit strafeOrbit = A == null ? null : A.get();
        return strafeOrbit != null && strafeOrbit == this.x ? strafeOrbit : null;
    }

    public static void useStreamedOrbit(Supplier<StrafeOrbit> supplier, Supplier<StrafeOrbit> supplier2) {
        if (!c) {
            throw new IllegalStateException("The streamed Target Strafe host requires its bootstrap marker");
        }
        C = Objects.requireNonNull(supplier);
        A = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        StrafeOrbit strafeOrbit = this.t();
        if (strafeOrbit != null) {
            strafeOrbit.reset();
        }
        this.G("Waiting for Kill Aura");
        BlacklistLog.debug("TargetStrafe", "Enabled: mode={}, distance={}, fast speed={} blocks/tick, fast radius={}, auto jump={}, edge checks={}", this.g.getValue(), this.H.getValue(), this.F.getValue(), this.L.getValue(), this.h.getValue(), this.M.getValue());
    }

    @Override
    public void onDisable() {
        StrafeOrbit strafeOrbit = this.t();
        if (strafeOrbit != null) {
            strafeOrbit.reset();
        }
        this.G("Inactive");
    }

    private void G(String string) {
        if (!this.B.equals(string)) {
            this.i(string);
        }
        this.B = string;
    }

    private void i(String string) {
        long l = System.nanoTime();
        if (l - this.s >= 1000000000L) {
            BlacklistLog.debug("TargetStrafe", "{}", string);
            this.s = l;
        }
    }

    @Override
    public void onTick() {
        StrafeOrbit strafeOrbit = this.z();
        if (strafeOrbit == null) {
            this.G("Waiting for the feature to load");
            return;
        }
        strafeOrbit.tick(this.G);
    }

    private LivingEntity b() {
        LivingEntity livingEntity;
        if (!this.isInGame() || !MovementControl.canMove() || !mc.isWindowFocused() || TargetStrafe.mc.currentScreen != null || mc.isPaused()) {
            this.G("Waiting for gameplay");
            return null;
        }
        ClientPlayerEntity clientPlayerEntity = TargetStrafe.mc.player;
        Fly fly = Fly.getInstance();
        AirStuck airStuck = AirStuck.getInstance();
        ElytraMotion elytraMotion = ElytraMotion.getInstance();
        if (fly != null && fly.controlsMotion() || airStuck != null && airStuck.shouldFreeze() || elytraMotion != null && elytraMotion.shouldFreeze() || CombatServices.tunnelSteering() || CameraState.owner() == CameraState.Owner.AUTOTRAP || CameraState.owner() == CameraState.Owner.AUTOWEB || CameraState.owner() == CameraState.Owner.AUTOANCHOR || CameraState.owner() == CameraState.Owner.ANTITRAP) {
            this.G("Paused for another movement controller");
            return null;
        }
        if (clientPlayerEntity.hasVehicle() || clientPlayerEntity.isSpectator() || clientPlayerEntity.getAbilities().flying || clientPlayerEntity.isGliding() || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.isClimbing() || clientPlayerEntity.isSleeping() || clientPlayerEntity.hasBlindnessEffect() || clientPlayerEntity.noClip || clientPlayerEntity.isUsingItem() || clientPlayerEntity.isInSneakingPose() || clientPlayerEntity.isSneaking() || TargetStrafe.mc.options.sneakKey.isPressed()) {
            this.G("Paused for player movement or item use");
            return null;
        }
        if (this.Y() && clientPlayerEntity.hurtTime > 0) {
            this.G("Paused for knockback");
            return null;
        }
        Aura aura = Aura.getInstance();
        LivingEntity livingEntity2 = livingEntity = aura == null ? null : aura.getTarget();
        if (livingEntity == null) {
            this.G("Waiting for Kill Aura target");
            return null;
        }
        StrafeOrbit strafeOrbit = this.t();
        if (strafeOrbit == null || strafeOrbit.ring(clientPlayerEntity.getEyePos(), livingEntity.getBoundingBox(), this.X(), aura.getRange()) <= 0.0) {
            this.G("Target is outside vertical attack reach");
            return null;
        }
        return livingEntity;
    }

    private double X() {
        return this.Y() ? (Double)this.L.getValue() : (Double)this.H.getValue();
    }

    public static boolean controlling() {
        TargetStrafe targetStrafe = n;
        if (targetStrafe == null) {
            return false;
        }
        StrafeOrbit strafeOrbit = targetStrafe.t();
        if (strafeOrbit == null) {
            return false;
        }
        try {
            return targetStrafe.isRuntimeActive() && strafeOrbit.prepared(targetStrafe.G, TargetStrafe.getMc().player);
        }
        catch (RuntimeException runtimeException) {
            targetStrafe.b("movement ownership", runtimeException);
            return false;
        }
    }

    public static boolean overridesSpeed() {
        TargetStrafe targetStrafe = n;
        return targetStrafe != null && targetStrafe.Y() && TargetStrafe.controlling();
    }

    public static PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        TargetStrafe targetStrafe = n;
        if (targetStrafe == null) {
            return playerInput;
        }
        StrafeOrbit strafeOrbit = targetStrafe.t();
        if (strafeOrbit == null) {
            return playerInput;
        }
        try {
            return strafeOrbit.assistInput(targetStrafe.G, clientPlayerEntity, playerInput);
        }
        catch (RuntimeException runtimeException) {
            targetStrafe.b("input", runtimeException);
            return playerInput;
        }
    }

    public static boolean usingOrbitInput() {
        TargetStrafe targetStrafe = n;
        if (targetStrafe == null) {
            return false;
        }
        StrafeOrbit strafeOrbit = targetStrafe.t();
        return strafeOrbit != null && strafeOrbit.usingOrbitInput();
    }

    public static Vec3d movement(ClientPlayerEntity clientPlayerEntity, Vec3d vec3d) {
        TargetStrafe targetStrafe = n;
        if (targetStrafe == null) {
            return vec3d;
        }
        StrafeOrbit strafeOrbit = targetStrafe.t();
        if (strafeOrbit == null) {
            return vec3d;
        }
        try {
            return strafeOrbit.movement(targetStrafe.G, clientPlayerEntity, vec3d);
        }
        catch (RuntimeException runtimeException) {
            targetStrafe.b("movement", runtimeException);
            return vec3d;
        }
    }

    private void b(String string, RuntimeException runtimeException) {
        BlacklistLog.error("TargetStrafe", "Failed during " + string + "; disabling and releasing orbit input", runtimeException);
        this.disable();
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        TargetStrafe targetStrafe = n;
        if (targetStrafe == null || !targetStrafe.isRuntimeActive() || clientPlayerEntity != TargetStrafe.getMc().player) {
            return;
        }
        StrafeOrbit strafeOrbit = targetStrafe.t();
        if (strafeOrbit == null) {
            return;
        }
        if (strafeOrbit.corrected()) {
            BlacklistLog.info("TargetStrafe", "Position correction while active: mode=" + (String)targetStrafe.g.getValue() + ", status=" + targetStrafe.B + "; pausing for 20 ticks", new Object[0]);
        }
        targetStrafe.G("Recovering after position correction");
    }

    static {
        c = TargetStrafe.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

