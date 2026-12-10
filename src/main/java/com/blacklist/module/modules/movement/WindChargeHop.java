/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.WindHopFactory
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.SilentAim;
import com.blacklist.loader.ChargeHop;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class WindChargeHop
extends Module {
    private static WindChargeHop P;
    private final KeybindSetting H = this.addSetting(new KeybindSetting("Hop Bind", "Press for one wind charge hop; separate from the module toggle", -1));
    private final ModeSetting Y = this.addSetting(new ModeSetting("Direction", "Up throws straight down for height; Forward throws behind you so the burst pushes you where you look", "Up", "Up", "Forward"));
    private final ModeSetting z = this.addSetting(new ModeSetting("Jump", "With Throw jumps as you throw, so the push adds to the jump; Timed jumps just before the push arrives, from your ping and measured hops; Off never jumps", "With Throw", "With Throw", "Timed", "Off"));
    private final BooleanSetting S = this.addSetting(new BooleanSetting("Swap Back", "Return to your previous hotbar slot the tick after the throw", true));
    private final NumberSetting A = this.addSetting(new NumberSetting("Turn Speed", "Most the player turns per tick for the throw; your camera stays on your look. 180 with Humanize off turns at once", 45.0, 10.0, 180.0, 5.0));
    private final NumberSetting i = this.addSetting(new NumberSetting("Return Speed", "Most the player turns per tick back to your look after the throw. 180 returns at once", 35.0, 10.0, 180.0, 5.0));
    private final BooleanSetting n = this.addSetting(new BooleanSetting("Humanize", "Turn like a hand on a mouse: speed up, ease in, drift a little and move in whole sensitivity steps. Off turns in straight lines", true));
    private final SilentAim s = new SilentAim();
    private final ChargeHop.Host k = new ChargeHop.Host(){

        @Override
        public Module module() {
            return WindChargeHop.this;
        }

        @Override
        public KeybindSetting bind() {
            return WindChargeHop.this.H;
        }

        @Override
        public ModeSetting direction() {
            return WindChargeHop.this.Y;
        }

        @Override
        public ModeSetting jump() {
            return WindChargeHop.this.z;
        }

        @Override
        public BooleanSetting swapBack() {
            return WindChargeHop.this.S;
        }

        @Override
        public NumberSetting turnSpeed() {
            return WindChargeHop.this.A;
        }

        @Override
        public NumberSetting returnSpeed() {
            return WindChargeHop.this.i;
        }

        @Override
        public BooleanSetting humanize() {
            return WindChargeHop.this.n;
        }

        @Override
        public SilentAim aim() {
            return WindChargeHop.this.s;
        }
    };
    private static final boolean N;
    private static Supplier<ChargeHop> U;
    private static Supplier<ChargeHop> F;
    private ChargeHop T;
    private ChargeHop d;
    private boolean b;

    public WindChargeHop() {
        super("Wind Charge Hop", "Throws a wind charge at the ground for a boost without turning your camera", Category.MOVEMENT, -1);
        P = this;
        this.Y.onChange(string -> this.r("Direction changed"));
        this.H.onChange(n -> this.r("Bind changed"));
    }

    public static WindChargeHop getInstance() {
        return P;
    }

    public SilentAim returnTurn() {
        return this.s;
    }

    public double returnSpeed() {
        return (Double)this.i.getValue();
    }

    public boolean humanize() {
        return (Boolean)this.n.getValue();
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
        if (!this.isEnabled()) {
            return "";
        }
        ChargeHop chargeHop = this.W();
        if (chargeHop == null) {
            return "Waiting for the feature to load";
        }
        return chargeHop.status();
    }

    public boolean wantsView() {
        if (!this.isRuntimeActive()) {
            return false;
        }
        ChargeHop chargeHop = this.W();
        return chargeHop != null && chargeHop.wantsView();
    }

    public static void pressed(int n) {
        WindChargeHop windChargeHop = P;
        if (windChargeHop == null || !windChargeHop.isRuntimeActive() || n <= 0 || n != (Integer)windChargeHop.H.getValue()) {
            return;
        }
        ChargeHop chargeHop = windChargeHop.q();
        if (chargeHop != null) {
            chargeHop.press();
        }
    }

    @Override
    public void onTick() {
        ChargeHop chargeHop = this.q();
        if (chargeHop != null) {
            chargeHop.tick();
        }
    }

    @Override
    public void onEnable() {
        this.b = false;
        ChargeHop chargeHop = this.Y(this.Q());
        if (chargeHop == null) {
            return;
        }
        this.b = true;
        chargeHop.enable();
    }

    @Override
    public void onDisable() {
        ChargeHop chargeHop = this.W();
        if (chargeHop != null) {
            chargeHop.disable();
        }
        this.b = false;
    }

    private void r(String string) {
        ChargeHop chargeHop = this.W();
        if (chargeHop != null) {
            chargeHop.cancel(string);
        }
    }

    private ChargeHop q() {
        ChargeHop chargeHop = this.Y(this.Q());
        if (chargeHop != null && !this.b && this.isRuntimeActive()) {
            this.b = true;
            chargeHop.enable();
        }
        return chargeHop;
    }

    private ChargeHop W() {
        if (!N) {
            return this.Y(this.E());
        }
        ChargeHop chargeHop = F == null ? null : F.get();
        return chargeHop != null && chargeHop == this.d ? chargeHop : null;
    }

    private ChargeHop Q() {
        return N ? (U == null ? null : U.get()) : this.E();
    }

    private ChargeHop E() {
        if (this.T == null) {
            this.T = null;
        }
        return this.T;
    }

    private ChargeHop Y(ChargeHop chargeHop) {
        if (chargeHop != this.d) {
            this.d = chargeHop;
            this.b = false;
            if (chargeHop != null) {
                chargeHop.attach(this.k);
                if (N) {
                    BlacklistLog.info("WindHop", "Delivered hop attached", new Object[0]);
                }
            }
        }
        return chargeHop;
    }

    public static void useStreamedHop(Supplier<ChargeHop> supplier, Supplier<ChargeHop> supplier2) {
        if (!N) {
            throw new IllegalStateException("The streamed Wind Charge Hop host requires its bootstrap marker");
        }
        U = Objects.requireNonNull(supplier);
        F = Objects.requireNonNull(supplier2);
    }

    static {
        N = WindChargeHop.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

