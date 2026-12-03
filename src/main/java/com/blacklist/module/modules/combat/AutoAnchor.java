/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.AutoAnchorFactory
 *  net.minecraft.world.attribute.EnvironmentAttributes
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.PlacementPreview;
import com.blacklist.control.RotationController;
import com.blacklist.loader.AnchorPlanner;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;

public final class AutoAnchor
extends Module
implements PlacementPreview.Source,
PlacementControl.AimSource {
    public static final double HIGHLIGHT_HOLD = 1.5;
    public static final double HIGHLIGHT_FADE = 0.75;
    private static AutoAnchor C;
    private final NumberSetting k = this.E("Range", "Anchor reach, capped by native block interaction distance", 4.5, 2.0, 6.0, 0.1);
    private final NumberSetting s = this.E("Delay", "Ticks between confirmed anchor steps", 0.0, 0.0, 20.0, 1.0);
    private final BooleanSetting d = this.M("Auto Switch", "Use hotbar items and restore the selected slot after each step", true);
    private final BooleanSetting v = this.M("Safe Anchor", "Place a block between you and the anchor before detonating, where it leaves you least exposed", true);
    private final ModeSetting h = this.addSetting(new ModeSetting("Shield Block", "Block placed as the shield; the blast hurts players before it breaks blocks", "Glowstone", "Glowstone", "Obsidian"));
    private final BooleanSetting L = this.M("Players", "Target other survival players", true);
    private final BooleanSetting u = this.M("Mobs", "Also target hostile mobs for combat or testing", false);
    private final NumberSetting w = this.E("Target Range", "Search distance for opponents", 8.0, 2.0, 14.0, 0.5);
    private final NumberSetting N = this.E("Min Damage", "Minimum estimated target damage in HP", 6.0, 0.0, 36.0, 0.5);
    private final BooleanSetting m = this.M("Anti Self", "Reject excessive or lethal estimated self damage", true);
    private final NumberSetting P = this.E("Max Self Damage", "Maximum estimated self damage in HP", 8.0, 0.0, 36.0, 0.5);
    private final BooleanSetting x = this.M("Pause Using Item", "Pause while eating, drinking or using an item", true);
    private final ModeSetting W = this.addSetting(new ModeSetting("Rotation", "Visible turns the player while your camera stays free; Crosshair waits for your aim", "Visible", "Visible", "Crosshair"));
    private final PlacementPreview f;
    private static final boolean l;
    private static Supplier<AnchorPlanner> M;
    private static Supplier<AnchorPlanner> c;
    private AnchorPlanner R;
    private final View o = new View();
    private String G = "";
    private String z = "Waiting for a target";
    private Object j;
    private Object K;
    private Object T;
    private Object i;
    private int O;

    public AutoAnchor() {
        super("AutoAnchor", "Places, charges and blows up respawn anchors for you", Category.COMBAT, -1);
        C = this;
        this.h.visibleWhen(this.v::getValue);
        this.P.visibleWhen(this.m::getValue);
        this.W.onChange(string -> {
            this.n("Rotation changed");
            this.n();
        });
        AutoAnchor autoAnchor = this;
        this.f = CombatServices.placementPreview(this, setting -> autoAnchor.addSetting(setting), 1.5, 0.75, true);
    }

    private NumberSetting E(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    private BooleanSetting M(String string, String string2, boolean bl) {
        return this.addSetting(new BooleanSetting(string, string2, bl));
    }

    public static AutoAnchor getInstance() {
        return C;
    }

    public List<Setting<?>> actionSettings() {
        return List.of(this.k, this.s, this.d, this.v, this.h);
    }

    public List<Setting<?>> targetSettings() {
        return List.of(this.L, this.u, this.w);
    }

    public List<Setting<?>> safetySettings() {
        return List.of(this.N, this.m, this.P, this.x);
    }

    public List<Setting<?>> aimSettings() {
        return List.of(this.W);
    }

    @Override
    public PlacementPreview placementPreview() {
        return this.f;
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
        return this.isEnabled() ? this.z : "";
    }

    @Override
    public void onEnable() {
        this.K = null;
        this.j = null;
        this.n("Waiting for a target");
        this.f.onEnable();
        BlacklistLog.info("AutoAnchor", "Enabled; rotation={}, range={}, safeAnchor={}, minDamage={}, maxSelf={}", this.W.getValue(), this.k.getValue(), this.v.getValue(), this.N.getValue(), (Boolean)this.m.getValue() != false ? this.P.getValue() : "off");
    }

    @Override
    public void onDisable() {
        this.n("Waiting for a target");
        this.n();
        this.f.clear();
        this.K = null;
        this.j = null;
        BlacklistLog.info("AutoAnchor", "Disabled; anchor intents and server waits cleared", new Object[0]);
    }

    @Override
    public void aimPlacement(float f, float f2) {
        if (!CameraState.canAcquire(CameraState.Owner.AUTOANCHOR)) {
            return;
        }
        RotationController.request(RotationController.Owner.PLACEMENT, f, f2, 1.0);
        if (RotationController.owns(RotationController.Owner.PLACEMENT)) {
            this.T = AutoAnchor.mc.player;
            this.i = AutoAnchor.mc.world;
            this.O = AutoAnchor.mc.player.age;
            CameraState.acquire(CameraState.Owner.AUTOANCHOR);
        } else {
            this.n();
        }
    }

    private void n() {
        this.i = null;
        this.T = null;
        CameraState.release(CameraState.Owner.AUTOANCHOR);
    }

    public boolean wantsFreeView() {
        return this.isRuntimeActive() && this.W.is("Visible") && AutoAnchor.mc.player != null && this.T == AutoAnchor.mc.player && this.i == AutoAnchor.mc.world && AutoAnchor.mc.player.age >= this.O && AutoAnchor.mc.player.age - this.O <= 1 && ((Boolean)this.x.getValue() == false || !AutoAnchor.mc.player.isUsingItem());
    }

    public float modelBodyYaw(float f) {
        if (!this.isRuntimeActive() || CameraState.owner() != CameraState.Owner.AUTOANCHOR || !RotationController.owns(RotationController.Owner.PLACEMENT)) {
            return f;
        }
        AutoAnchor.mc.player.setHeadYaw(AutoAnchor.mc.player.getYaw());
        return AutoAnchor.mc.player.getYaw();
    }

    @Override
    public void onTick() {
        block8: {
            AnchorPlanner anchorPlanner;
            block6: {
                block7: {
                    this.f.select(null, null);
                    PlacementControl.cancel(this);
                    if (!this.isInGame()) {
                        this.n("Waiting for a world");
                        return;
                    }
                    if (this.j != AutoAnchor.mc.player || this.K != AutoAnchor.mc.world) {
                        this.n("Waiting for a target");
                        this.j = AutoAnchor.mc.player;
                        this.K = AutoAnchor.mc.world;
                    }
                    try {
                        anchorPlanner = this.r();
                        if (anchorPlanner != null) break block6;
                        this.n("Waiting for the feature to load");
                        if (this.z.equals(this.G)) break block7;
                        this.G = this.z;
                    }
                    catch (Throwable throwable) {
                        if (!this.z.equals(this.G)) {
                            this.G = this.z;
                            BlacklistLog.debug("AutoAnchor", "Status: {}", this.z);
                        }
                        throw throwable;
                    }
                    BlacklistLog.debug("AutoAnchor", "Status: {}", this.z);
                }
                return;
            }
            anchorPlanner.tick(this.o);
            if (this.z.equals(this.G)) break block8;
            this.G = this.z;
            BlacklistLog.debug("AutoAnchor", "Status: {}", this.z);
        }
    }

    private String x() {
        if (!InteractionController.allowed() || !mc.isWindowFocused()) {
            return "Paused: screen, focus or detached camera";
        }
        if (((Boolean)this.x.getValue()).booleanValue() && AutoAnchor.mc.player.isUsingItem()) {
            return "Paused while using an item";
        }
        if (AutoAnchor.mc.player.shouldCancelInteraction()) {
            return "Paused while sneaking";
        }
        if (this.H(AutoAnchor.mc.player.getBlockPos())) {
            return "Anchors set spawn here, so they cannot explode";
        }
        if (this.W.is("Visible") && !CameraState.canAcquire(CameraState.Owner.AUTOANCHOR)) {
            return "Paused for another camera owner";
        }
        return null;
    }

    private boolean H(BlockPos blockPos) {
        return Boolean.TRUE.equals(AutoAnchor.mc.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, blockPos));
    }

    private AnchorPlanner r() {
        if (l) {
            return M == null ? null : M.get();
        }
        if (this.R == null) {
            this.R = null;
        }
        return this.R;
    }

    private AnchorPlanner U() {
        return l ? (c == null ? null : c.get()) : this.R;
    }

    public static void useStreamedPlanner(Supplier<AnchorPlanner> supplier, Supplier<AnchorPlanner> supplier2) {
        if (!l) {
            throw new IllegalStateException("The streamed AutoAnchor host requires its bootstrap marker");
        }
        M = Objects.requireNonNull(supplier);
        c = Objects.requireNonNull(supplier2);
    }

    private void n(String string) {
        AnchorPlanner anchorPlanner = this.U();
        if (anchorPlanner != null) {
            anchorPlanner.clear(this.o, string);
            return;
        }
        PlacementControl.cancel(this);
        this.z = string;
    }

    static {
        l = AutoAnchor.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    private final class View
    implements AnchorPlanner.Host {
        private View() {
        }

        @Override
        public Module module() {
            return AutoAnchor.this;
        }

        @Override
        public double range() {
            return (Double)AutoAnchor.this.k.getValue();
        }

        @Override
        public int delay() {
            return ((Double)AutoAnchor.this.s.getValue()).intValue();
        }

        @Override
        public boolean autoSwitch() {
            return (Boolean)AutoAnchor.this.d.getValue();
        }

        @Override
        public boolean safeAnchor() {
            return (Boolean)AutoAnchor.this.v.getValue();
        }

        @Override
        public boolean obsidianShield() {
            return AutoAnchor.this.h.is("Obsidian");
        }

        @Override
        public boolean players() {
            return (Boolean)AutoAnchor.this.L.getValue();
        }

        @Override
        public boolean mobs() {
            return (Boolean)AutoAnchor.this.u.getValue();
        }

        @Override
        public double targetRange() {
            return (Double)AutoAnchor.this.w.getValue();
        }

        @Override
        public double minDamage() {
            return (Double)AutoAnchor.this.N.getValue();
        }

        @Override
        public boolean antiSelf() {
            return (Boolean)AutoAnchor.this.m.getValue();
        }

        @Override
        public double maxSelf() {
            return (Double)AutoAnchor.this.P.getValue();
        }

        @Override
        public boolean visible() {
            return AutoAnchor.this.W.is("Visible");
        }

        @Override
        public String pauseReason() {
            return AutoAnchor.this.x();
        }

        @Override
        public void highlight(BlockPos blockPos, BlockPos blockPos2) {
            AutoAnchor.this.f.select(blockPos, blockPos2);
        }

        @Override
        public void engage(LivingEntity livingEntity) {
            CombatServices.engageCrystalTarget(livingEntity);
        }

        @Override
        public void status(String string) {
            AutoAnchor.this.z = string;
        }
    }
}

