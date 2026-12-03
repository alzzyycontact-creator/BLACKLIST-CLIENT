/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.ScaffoldFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.CameraState;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.loader.BridgePlanner;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.block.PlacementHighlight;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class Scaffold
extends Module
implements PlacementControl.AimSource,
PlacementHighlight.Source {
    private static Scaffold H;
    private final BooleanSetting N = this.addSetting(new BooleanSetting("Auto Switch", "Use suitable hotbar blocks and restore your selected slot", true));
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Safe Walk", "Sneak at a ledge while grounded so you stop at the edge; jumping stays manual", true));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Keep Height", "Build at the height captured when enabled or when this setting changes", false));
    private final NumberSetting Y = this.addSetting(new NumberSetting("Look Ahead", "Extra footprint prediction in your movement direction, in blocks", 0.35, 0.0, 0.6, 0.05));
    private final NumberSetting F = this.addSetting(new NumberSetting("Range", "Placement reach capped by native block reach", 4.1, 1.0, 6.0, 0.1));
    private final NumberSetting M = this.addSetting(new NumberSetting("Delay", "Extra ticks between placement attempts; zero allows one per tick", 0.0, 0.0, 10.0, 1.0));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Pause Using Item", "Pause while eating or using an item", true));
    private final BooleanSetting O = this.addSetting(new BooleanSetting("Pause Mining", "Pause while the attack key is held", true));
    private final PlacementHighlight C;
    private Object t;
    private Object R;
    private static final boolean D;
    private static Supplier<BridgePlanner> W;
    private static Supplier<BridgePlanner> n;
    private final BridgePlanner.Host P;
    private final BridgePlanner p;
    private BridgePlanner K;

    public Scaffold() {
        super("Scaffold", "Places blocks under your feet as you walk. Your player visibly aims while you can still look around", Category.MOVEMENT, -1);
        Scaffold scaffold = this;
        this.C = new PlacementHighlight(this, setting -> scaffold.addSetting(setting));
        this.P = new BridgePlanner.Host(){

            @Override
            public Module module() {
                return Scaffold.this;
            }

            @Override
            public boolean autoSwitch() {
                return (Boolean)Scaffold.this.N.getValue();
            }

            @Override
            public boolean keepHeight() {
                return (Boolean)Scaffold.this.L.getValue();
            }

            @Override
            public double lookAhead() {
                return (Double)Scaffold.this.Y.getValue();
            }

            @Override
            public double range() {
                return (Double)Scaffold.this.F.getValue();
            }

            @Override
            public int delay() {
                return ((Double)Scaffold.this.M.getValue()).intValue();
            }

            @Override
            public PlacementHighlight highlight() {
                return Scaffold.this.C;
            }

            @Override
            public boolean ready() {
                return Scaffold.this.X();
            }

            @Override
            public boolean wantsFreeView() {
                return Scaffold.this.wantsFreeView();
            }

            @Override
            public boolean walking() {
                return Scaffold.this.S();
            }

            @Override
            public boolean outerView() {
                return Scaffold.H();
            }

            @Override
            public Object player() {
                return Scaffold.this.R;
            }
        };
        this.K = this.p = D ? null : new com.blacklist.loader.features.gameplay.r();
        H = this;
        if (this.p != null) {
            this.p.attach(this.P);
        }
        this.L.onChange(bl -> {
            BridgePlanner bridgePlanner = this.x();
            if (bridgePlanner != null) {
                bridgePlanner.settingChanged(this.isInGame());
            }
        });
        this.N.onChange(bl -> {
            BridgePlanner bridgePlanner = this.x();
            if (bridgePlanner != null) {
                bridgePlanner.settingChanged(false);
            }
        });
    }

    public static Scaffold getInstance() {
        return H;
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public PlacementHighlight placementHighlight() {
        return this.C;
    }

    @Override
    public String getStatus() {
        BridgePlanner bridgePlanner = this.x();
        return bridgePlanner != null ? bridgePlanner.status() : (this.isEnabled() ? "Waiting for the feature to load" : "Inactive");
    }

    @Override
    public boolean allowsDetachedCamera() {
        return true;
    }

    public List<Setting<?>> bridgeSettings() {
        return List.of(this.N, this.j, this.L, this.Y, this.F, this.M, this.A, this.O);
    }

    private BridgePlanner p() {
        BridgePlanner bridgePlanner;
        if (!D) {
            return this.p;
        }
        BridgePlanner bridgePlanner2 = bridgePlanner = W == null ? null : W.get();
        if (bridgePlanner != this.K) {
            this.K = bridgePlanner;
            if (bridgePlanner != null) {
                bridgePlanner.attach(this.P);
                bridgePlanner.enable();
                BlacklistLog.debug(this.getName(), "Bridging attached", new Object[0]);
            }
        }
        return bridgePlanner;
    }

    private BridgePlanner x() {
        if (!D) {
            return this.p;
        }
        BridgePlanner bridgePlanner = n == null ? null : n.get();
        return bridgePlanner != null && bridgePlanner == this.K ? bridgePlanner : null;
    }

    public static void useStreamedPlanner(Supplier<BridgePlanner> supplier, Supplier<BridgePlanner> supplier2) {
        if (!D) {
            throw new IllegalStateException("The streamed Scaffold host requires its bootstrap marker");
        }
        W = Objects.requireNonNull(supplier);
        n = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        Scaffold.getMc();
        BridgePlanner bridgePlanner = this.x();
        if (bridgePlanner != null) {
            bridgePlanner.enable();
        }
        this.t = Scaffold.mc.world;
        this.R = Scaffold.mc.player;
        BlacklistLog.info(this.getName(), "Enabled: real instant player aim, free camera (also behind Freelook and Freecam), native placement, safe walk (sneak at ledges)={}, keep height={}; clicks wait until the look already sent reaches the support; selected slot is restored", this.j.getValue(), this.L.getValue());
    }

    @Override
    public void onDisable() {
        BridgePlanner bridgePlanner = this.x();
        if (bridgePlanner != null) {
            bridgePlanner.disable();
        } else {
            CameraState.release(CameraState.Owner.SCAFFOLD);
        }
        this.R = null;
        this.t = null;
    }

    private boolean d() {
        return this.isRuntimeActive() && mc != null && Scaffold.mc.player != null && Scaffold.mc.world != null && this.t == Scaffold.mc.world && this.R == Scaffold.mc.player && Scaffold.mc.player.isAlive() && !Scaffold.mc.player.isSpectator() && Scaffold.mc.currentScreen == null && mc.isWindowFocused();
    }

    private boolean S() {
        ClientPlayerEntity clientPlayerEntity = Scaffold.mc.player;
        return !clientPlayerEntity.hasVehicle() && !clientPlayerEntity.isGliding() && !clientPlayerEntity.getAbilities().flying && !clientPlayerEntity.noClip && !clientPlayerEntity.isSleeping() && !clientPlayerEntity.hasBlindnessEffect() && !clientPlayerEntity.isClimbing() && !clientPlayerEntity.isTouchingWater() && !clientPlayerEntity.isInLava();
    }

    private static boolean l() {
        Fly fly = Fly.getInstance();
        AirStuck airStuck = AirStuck.getInstance();
        ElytraMotion elytraMotion = ElytraMotion.getInstance();
        return fly != null && fly.controlsMotion() || airStuck != null && airStuck.shouldFreeze() || elytraMotion != null && elytraMotion.shouldFreeze() || TargetStrafe.usingOrbitInput();
    }

    private boolean q() {
        if (!this.d() || !this.S()) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = Scaffold.mc.player;
        return !(!(clientPlayerEntity.fallDistance <= 3.0) || (Boolean)this.A.getValue() != false && clientPlayerEntity.isUsingItem() || (Boolean)this.O.getValue() != false && Scaffold.mc.options.attackKey.isPressed());
    }

    private static boolean H() {
        CameraState.Owner owner = CameraState.owner();
        return owner == CameraState.Owner.FREELOOK || owner == CameraState.Owner.FREECAM;
    }

    private boolean X() {
        if (!this.q() || !InteractionController.allowed(this) || InteractionController.criticalPending()) {
            return false;
        }
        if (!Scaffold.H() && !CameraState.canAcquire(CameraState.Owner.SCAFFOLD)) {
            return false;
        }
        return !Scaffold.l();
    }

    private String o(PlayerEntity playerEntity) {
        if (!((Boolean)this.j.getValue()).booleanValue()) {
            return "Safe Walk is off";
        }
        if (!this.d()) {
            return "a screen, focus loss or session change";
        }
        if (!this.S()) {
            return "vehicle, flight, climbing or liquid";
        }
        if (Scaffold.l()) {
            return "another module drives your motion";
        }
        if (!playerEntity.isOnGround()) {
            return "not on the ground";
        }
        if (!CameraState.free() && Scaffold.mc.options.sneakKey.isPressed()) {
            return "you hold Shift";
        }
        return null;
    }

    public static float walkHeading() {
        Scaffold scaffold = H;
        MinecraftClient minecraftClient = Scaffold.getMc();
        if (scaffold == null) {
            return Float.NaN;
        }
        BridgePlanner bridgePlanner = scaffold.x();
        if (bridgePlanner == null || Float.isNaN(bridgePlanner.heading()) || minecraftClient == null || minecraftClient.player == null || minecraftClient.player != scaffold.R || !scaffold.isRuntimeActive()) {
            return Float.NaN;
        }
        return bridgePlanner.heading();
    }

    public static boolean ledgeSneaking(PlayerEntity playerEntity) {
        Scaffold scaffold = H;
        if (scaffold == null) {
            return false;
        }
        BridgePlanner bridgePlanner = scaffold.x();
        return bridgePlanner != null && bridgePlanner.ledgeSneaking() && playerEntity == Scaffold.getMc().player;
    }

    public static void outerCameraReleased() {
        if (H == null) {
            return;
        }
        BridgePlanner bridgePlanner = H.x();
        if (bridgePlanner != null) {
            bridgePlanner.outerCameraReleased();
        }
    }

    public boolean wantsFreeView() {
        if (!this.q()) {
            return false;
        }
        BridgePlanner bridgePlanner = this.x();
        return bridgePlanner != null && bridgePlanner.wantsView();
    }

    @Override
    public void aimPlacement(float f, float f2) {
        if (!this.X() || !InteractionController.canAim(this)) {
            return;
        }
        BridgePlanner bridgePlanner = this.x();
        if (bridgePlanner != null) {
            bridgePlanner.aim(f, f2);
        }
    }

    public float modelBodyYaw(float f) {
        if (!this.isRuntimeActive() || CameraState.owner() != CameraState.Owner.SCAFFOLD && Float.isNaN(Scaffold.walkHeading())) {
            return f;
        }
        Scaffold.mc.player.setHeadYaw(Scaffold.mc.player.getYaw());
        return Scaffold.mc.player.getYaw();
    }

    public static boolean edgeSafety(PlayerEntity playerEntity) {
        Scaffold scaffold = H;
        return scaffold != null && playerEntity == Scaffold.getMc().player && scaffold.o(playerEntity) == null;
    }

    public static PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        boolean bl;
        Scaffold scaffold = H;
        if (scaffold == null) {
            return playerInput;
        }
        BridgePlanner bridgePlanner = scaffold.x();
        if (bridgePlanner == null) {
            return playerInput;
        }
        boolean bl2 = bl = clientPlayerEntity == Scaffold.getMc().player && scaffold.isRuntimeActive();
        String string = Scaffold.edgeSafety((PlayerEntity)clientPlayerEntity) ? null : (clientPlayerEntity == Scaffold.getMc().player ? scaffold.o((PlayerEntity)clientPlayerEntity) : "another player");
        return bridgePlanner.assistInput(clientPlayerEntity, playerInput, bl, string);
    }

    @Override
    public void onTick() {
        BridgePlanner bridgePlanner = this.p();
        if (bridgePlanner != null) {
            bridgePlanner.tick();
        }
    }

    static {
        D = Scaffold.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

