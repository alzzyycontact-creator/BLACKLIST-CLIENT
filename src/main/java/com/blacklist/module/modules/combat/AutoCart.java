/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.AutoCartFactory
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementPreview;
import com.blacklist.loader.CartShot;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class AutoCart
extends Module
implements PlacementPreview.Source {
    private static final int x = 40;
    private static AutoCart S;
    private final ModeSetting r = this.addSetting(new ModeSetting("Rotation", "Visible picks a rail spot by an opponent and turns the real view; Crosshair uses the block you aim at", "Visible", "Visible", "Crosshair"));
    private final NumberSetting n = this.E("Turn Speed", "Maximum visible turn in degrees per tick", 60.0, 5.0, 180.0, 5.0);
    private final NumberSetting z = this.E("Charge", "Bow draw ticks before release; 20 is full power", 20.0, 3.0, 20.0, 1.0);
    private final NumberSetting k = this.E("Range", "Rail and cart reach, capped by native block interaction distance", 4.5, 2.0, 6.0, 0.1);
    private final BooleanSetting b = this.V("Players", "Target other survival players", true);
    private final BooleanSetting g = this.V("Mobs", "Also target hostile mobs for combat or testing", false);
    private final NumberSetting j = this.E("Target Range", "Search distance for opponents", 7.0, 2.0, 12.0, 0.5);
    private final NumberSetting W = this.E("Min Damage", "Minimum expected target damage in HP", 6.0, 0.0, 36.0, 0.5);
    private final BooleanSetting N = this.V("Anti Self", "Reject shots whose strongest possible blast is excessive or lethal for you", true);
    private final NumberSetting v = this.E("Max Self Damage", "Maximum self damage from the strongest possible blast, in HP", 10.0, 0.0, 36.0, 0.5);
    private final PlacementPreview R;
    private static final boolean i;
    private static Supplier<CartShot> D;
    private static Supplier<CartShot> s;
    private CartShot H;
    private final View l = new View();
    private long J = Long.MIN_VALUE;
    private Object d;
    private Object u;
    private String o = "Draw a Flame bow to arm";

    public AutoCart() {
        super("AutoCart", "Shoots your drawn Flame bow into a TNT cart right after it's placed", Category.COMBAT, -1);
        S = this;
        this.n.visibleWhen(this::e);
        for (Setting setting2 : List.of(this.b, this.g, this.j, this.W)) {
            setting2.visibleWhen(this::e);
        }
        this.v.visibleWhen(this.N::getValue);
        this.r.onChange(string -> this.R("Rotation changed"));
        AutoCart autoCart = this;
        this.R = CombatServices.placementPreview(this, setting -> autoCart.addSetting(setting), -1.0, -1.0, false);
    }

    private NumberSetting E(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    private BooleanSetting V(String string, String string2, boolean bl) {
        return this.addSetting(new BooleanSetting(string, string2, bl));
    }

    public List<Setting<?>> aimSettings() {
        return List.of(this.r, this.n);
    }

    public List<Setting<?>> shotSettings() {
        return List.of(this.z, this.k);
    }

    public List<Setting<?>> targetSettings() {
        return List.of(this.b, this.g, this.j, this.W);
    }

    public List<Setting<?>> safetySettings() {
        return List.of(this.N, this.v);
    }

    @Override
    public PlacementPreview placementPreview() {
        return this.R;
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
        return this.isEnabled() ? this.o : "";
    }

    public static void explosionObserved(Vec3d vec3d, float f) {
        AutoCart autoCart = S;
        if (autoCart == null) {
            return;
        }
        CartShot cartShot = autoCart.Q();
        if (cartShot != null) {
            cartShot.explosion(vec3d, f);
        }
    }

    @Override
    public void onTick() {
        CartShot cartShot;
        this.R.select(null, null);
        if (!this.isInGame()) {
            this.R("Waiting for a world");
            return;
        }
        if (this.d != AutoCart.mc.player || this.u != AutoCart.mc.world) {
            this.R("Draw a Flame bow to arm");
            this.d = AutoCart.mc.player;
            this.u = AutoCart.mc.world;
        }
        if ((cartShot = this.t()) == null) {
            this.R("Waiting for the feature to load");
            return;
        }
        cartShot.tick(this.l, AutoCart.mc.world.getTime());
    }

    private CartShot t() {
        if (i) {
            return D == null ? null : D.get();
        }
        if (this.H == null) {
            this.H = null;
        }
        return this.H;
    }

    private CartShot Q() {
        return i ? (s == null ? null : s.get()) : this.H;
    }

    public static void useStreamedShot(Supplier<CartShot> supplier, Supplier<CartShot> supplier2) {
        if (!i) {
            throw new IllegalStateException("The streamed AutoCart host requires its bootstrap marker");
        }
        D = Objects.requireNonNull(supplier);
        s = Objects.requireNonNull(supplier2);
    }

    private boolean e() {
        return this.r.is("Visible");
    }

    private void U(String string) {
        long l;
        long l2 = l = AutoCart.mc.world == null ? 0L : AutoCart.mc.world.getTime();
        if (!(string.equals(this.o) || this.J != Long.MIN_VALUE && l >= this.J && l - this.J < 40L)) {
            BlacklistLog.debug("AutoCart", "{}", string);
            this.J = l;
        }
        this.o = string;
    }

    private void R(String string) {
        InteractionController.cancel(this);
        this.R.clear();
        CartShot cartShot = this.Q();
        if (cartShot != null) {
            cartShot.done(this.l, string);
        } else {
            this.o = string;
        }
    }

    @Override
    public void onEnable() {
        this.u = null;
        this.d = null;
        this.J = Long.MIN_VALUE;
        this.R("Draw a Flame bow to arm");
        this.R.onEnable();
        BlacklistLog.info("AutoCart", "Insta-cart armed; rotation={}, charge={} ticks, range={}", this.r.getValue(), ((Double)this.z.getValue()).intValue(), this.k.getValue());
    }

    @Override
    public void onDisable() {
        this.R("Draw a Flame bow to arm");
        this.u = null;
        this.d = null;
        BlacklistLog.info("AutoCart", "Insta-cart disarmed; aim, pending release and detonation wait cleared", new Object[0]);
    }

    static {
        i = AutoCart.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    private final class View
    implements CartShot.Host {
        private View() {
        }

        @Override
        public Module module() {
            return AutoCart.this;
        }

        @Override
        public boolean running() {
            return AutoCart.this.isRuntimeActive();
        }

        @Override
        public boolean paused() {
            return !InteractionController.allowed() || !mc.isWindowFocused() || CameraState.owner() != CameraState.Owner.NONE;
        }

        @Override
        public boolean visible() {
            return AutoCart.this.e();
        }

        @Override
        public double turnSpeed() {
            return (Double)AutoCart.this.n.getValue();
        }

        @Override
        public int charge() {
            return ((Double)AutoCart.this.z.getValue()).intValue();
        }

        @Override
        public double range() {
            return (Double)AutoCart.this.k.getValue();
        }

        @Override
        public boolean players() {
            return (Boolean)AutoCart.this.b.getValue();
        }

        @Override
        public boolean mobs() {
            return (Boolean)AutoCart.this.g.getValue();
        }

        @Override
        public double targetRange() {
            return (Double)AutoCart.this.j.getValue();
        }

        @Override
        public double minDamage() {
            return (Double)AutoCart.this.W.getValue();
        }

        @Override
        public boolean antiSelf() {
            return (Boolean)AutoCart.this.N.getValue();
        }

        @Override
        public double maxSelf() {
            return (Double)AutoCart.this.v.getValue();
        }

        @Override
        public void highlight(BlockPos blockPos) {
            AutoCart.this.R.select(blockPos, null);
        }

        @Override
        public void status(String string) {
            AutoCart.this.o = string;
        }

        @Override
        public void report(String string) {
            AutoCart.this.U(string);
        }
    }
}

