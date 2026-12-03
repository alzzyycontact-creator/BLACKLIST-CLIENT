/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.LungeSwapFactory
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.InputBinding;
import com.blacklist.loader.LungeCycle;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class LungeSwap
extends Module {
    private static LungeSwap Y;
    private final ModeSetting h = this.addSetting(new ModeSetting("Mode", "Legit waits for full charges like vanilla; Blatant jabs as soon as the server accepts it", "Legit", "Legit", "Blatant"));
    private final KeybindSetting c = this.addSetting(new KeybindSetting("Activation Key", "Press to swap to your Lunge spear and jab; separate from the module toggle", 86));
    private final BooleanSetting x = this.addSetting(new BooleanSetting("Swap Back", "Return after the jab; Blatant always returns", true));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Swap Back To Slot", "Return to a fixed hotbar slot instead of your previous one", false));
    private final NumberSetting O = this.addSetting(new NumberSetting("Swap Back Slot", "Hotbar slot to return to", 1.0, 1.0, 9.0, 1.0));
    private final BooleanSetting b = this.addSetting(new BooleanSetting("Hold To Lunge", "Keep jabbing while the activation key is held", false));
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Charge After Swap", "On a server that resets charge on a swap, hold the spear until its own charge is ready. Off always jabs in the swap tick", true));
    private final ModeSetting z = this.addSetting(new ModeSetting("Swap Rule", "How the server treats charge across a swap. Detect jabs in the swap tick and waits for the spear's charge on a server where that did not lunge", "Detect", "Detect", "Kept", "Reset"));
    private final NumberSetting K = this.addSetting(new NumberSetting("Jab Delay", "Fewest ticks from your press to the swap and jab; your held item keeps charging meanwhile. 0 jabs in the press tick", 0.0, 0.0, 10.0, 1.0));
    private final NumberSetting n = this.addSetting(new NumberSetting("Jab Delay Max", "Most ticks from your press to the swap and jab", 0.0, 0.0, 10.0, 1.0));
    private final NumberSetting F = this.addSetting(new NumberSetting("Swap Back Delay", "Fewest ticks after the jab before you return to your slot. 1 is the next tick", 1.0, 1.0, 20.0, 1.0));
    private final NumberSetting H = this.addSetting(new NumberSetting("Swap Back Delay Max", "Most ticks after the jab before you return to your slot", 1.0, 1.0, 20.0, 1.0));
    private final NumberSetting L = this.addSetting(new NumberSetting("Hold Interval", "Fewest extra ticks between lunges while Hold To Lunge is held", 0.0, 0.0, 40.0, 1.0));
    private final NumberSetting M = this.addSetting(new NumberSetting("Hold Interval Max", "Most extra ticks between lunges while Hold To Lunge is held", 0.0, 0.0, 40.0, 1.0));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Fast Slot", "While your item recharges, wait on an empty or non-weapon hotbar slot, which recharges in 5 ticks, when that lunges sooner. That jab hits with fist damage", true));
    private final LungeCycle.Host d = new LungeCycle.Host(){

        @Override
        public Module module() {
            return LungeSwap.this;
        }

        @Override
        public ModeSetting mode() {
            return LungeSwap.this.h;
        }

        @Override
        public KeybindSetting key() {
            return LungeSwap.this.c;
        }

        @Override
        public BooleanSetting swapBack() {
            return LungeSwap.this.x;
        }

        @Override
        public BooleanSetting toSlot() {
            return LungeSwap.this.i;
        }

        @Override
        public NumberSetting slot() {
            return LungeSwap.this.O;
        }

        @Override
        public BooleanSetting hold() {
            return LungeSwap.this.b;
        }

        @Override
        public BooleanSetting charge() {
            return LungeSwap.this.j;
        }

        @Override
        public ModeSetting rule() {
            return LungeSwap.this.z;
        }

        @Override
        public NumberSetting jabDelay() {
            return LungeSwap.this.K;
        }

        @Override
        public NumberSetting jabDelayMax() {
            return LungeSwap.this.n;
        }

        @Override
        public NumberSetting backDelay() {
            return LungeSwap.this.F;
        }

        @Override
        public NumberSetting backDelayMax() {
            return LungeSwap.this.H;
        }

        @Override
        public NumberSetting holdInterval() {
            return LungeSwap.this.L;
        }

        @Override
        public NumberSetting holdIntervalMax() {
            return LungeSwap.this.M;
        }

        @Override
        public BooleanSetting fastSlot() {
            return LungeSwap.this.A;
        }
    };
    private static final boolean P;
    private static Supplier<LungeCycle> o;
    private static Supplier<LungeCycle> l;
    private LungeCycle B;
    private LungeCycle g;
    private boolean r;

    public LungeSwap() {
        super("Lunge Swap", "Press a key to swap to your Lunge spear and jab", Category.COMBAT, -1);
        Y = this;
        this.x.visibleWhen(this::N);
        this.i.visibleWhen(this::V);
        this.O.visibleWhen(() -> this.V() && (Boolean)this.i.getValue() != false);
        this.z.visibleWhen(this.j::getValue);
        this.K.rangeWith(this.n).label("Jab Delay");
        this.F.rangeWith(this.H).label("Swap Back Delay");
        this.L.rangeWith(this.M).label("Hold Interval");
        this.F.visibleWhen(this::V);
        this.H.visibleWhen(this::V);
        this.L.visibleWhen(this.b::getValue);
        this.M.visibleWhen(this.b::getValue);
        this.A.visibleWhen(() -> (Boolean)this.j.getValue() == false || !this.z.is("Reset"));
        this.A.onChange(bl -> this.Y(false));
        this.h.onChange(string -> this.Y(false));
        this.c.onChange(n -> this.Y(true));
        this.z.onChange(string -> this.Y(false));
    }

    private boolean N() {
        return this.h.is("Legit");
    }

    private boolean o() {
        return this.h.is("Blatant");
    }

    private boolean V() {
        return this.o() || (Boolean)this.x.getValue() != false;
    }

    private void Y(boolean bl) {
        LungeCycle lungeCycle = this.b();
        if (lungeCycle != null) {
            lungeCycle.settingChanged(bl);
        }
    }

    public static void pressed(int n) {
        LungeSwap lungeSwap = Y;
        if (lungeSwap == null || !lungeSwap.isRuntimeActive() || !InputBinding.bound(n) || n != (Integer)lungeSwap.c.getValue()) {
            return;
        }
        LungeCycle lungeCycle = lungeSwap.j();
        if (lungeCycle != null) {
            lungeCycle.press();
        }
    }

    public boolean ownsHotbar() {
        if (!this.isRuntimeActive()) {
            return false;
        }
        LungeCycle lungeCycle = this.j();
        return lungeCycle != null && lungeCycle.ownsHotbar();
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
        LungeCycle lungeCycle = this.b();
        if (lungeCycle == null) {
            return P ? "Waiting for the feature to load" : "Ready";
        }
        return lungeCycle.status();
    }

    @Override
    public void onEnable() {
        this.r = false;
        this.j();
    }

    @Override
    public void onDisable() {
        LungeCycle lungeCycle = this.b();
        if (lungeCycle != null) {
            lungeCycle.disable();
        }
        this.r = false;
    }

    @Override
    public void onTick() {
        LungeCycle lungeCycle = this.j();
        if (lungeCycle != null) {
            lungeCycle.tick();
        }
    }

    private LungeCycle j() {
        LungeCycle lungeCycle;
        if (P) {
            lungeCycle = o == null ? null : o.get();
        } else {
            if (this.B == null) {
                this.B = null;
            }
            lungeCycle = this.B;
        }
        if (lungeCycle != this.g) {
            this.g = lungeCycle;
            this.r = false;
            if (lungeCycle != null) {
                lungeCycle.attach(this.d);
            }
        }
        if (lungeCycle != null && !this.r && this.isRuntimeActive()) {
            this.r = true;
            lungeCycle.enable();
        }
        return lungeCycle;
    }

    private LungeCycle b() {
        LungeCycle lungeCycle = P ? (l == null ? null : l.get()) : this.B;
        return lungeCycle != null && lungeCycle == this.g ? lungeCycle : null;
    }

    public static void useStreamedCycle(Supplier<LungeCycle> supplier, Supplier<LungeCycle> supplier2) {
        if (!P) {
            throw new IllegalStateException("The streamed Lunge Swap host requires its bootstrap marker");
        }
        o = Objects.requireNonNull(supplier);
        l = Objects.requireNonNull(supplier2);
    }

    static {
        P = LungeSwap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

