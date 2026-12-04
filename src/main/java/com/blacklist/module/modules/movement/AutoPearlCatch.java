/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.PearlCatchFactory
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.SilentAim;
import com.blacklist.loader.PearlThrows;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class AutoPearlCatch
extends Module {
    private static AutoPearlCatch B;
    private final KeybindSetting S = this.addSetting(new KeybindSetting("Catch Bind", "Press for one pearl catch; pressing again while it throws cancels it. Separate from the module toggle", -1));
    private final ModeSetting P = this.addSetting(new ModeSetting("Direction", "Up throws straight up for height; Look throws where you aim for distance", "Up", "Up", "Look"));
    private final ModeSetting u = this.addSetting(new ModeSetting("Timing", "Instant throws both in one tick for a catch a few blocks out; Solved aims the wind charge a tick or more later for a farther catch; Fixed Delay throws it along the same look after Delay", "Instant", "Instant", "Solved", "Fixed Delay"));
    private final NumberSetting w = this.addSetting(new NumberSetting("Delay", "Ticks from the pearl to the wind charge; same-look catches work near straight up", 2.0, 1.0, 10.0, 1.0));
    private final NumberSetting d = this.addSetting(new NumberSetting("Turn Speed", "Maximum player turn in degrees per tick; your camera stays on your look. 180 with Humanize off turns at once", 90.0, 10.0, 180.0, 5.0));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Swap Back", "Return to your previous hotbar slot after each throw", true));
    private final NumberSetting h = this.addSetting(new NumberSetting("Return Speed", "Most the player turns per tick back to your look after the last throw. 180 returns at once", 40.0, 10.0, 180.0, 5.0));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Humanize", "Turn like a hand on a mouse: speed up, ease in, drift a little and move in whole sensitivity steps. Off turns in straight lines", true));
    private final SilentAim z = new SilentAim();
    private final PearlThrows.Host l = new PearlThrows.Host(){

        @Override
        public Module module() {
            return AutoPearlCatch.this;
        }

        @Override
        public KeybindSetting bind() {
            return AutoPearlCatch.this.S;
        }

        @Override
        public ModeSetting direction() {
            return AutoPearlCatch.this.P;
        }

        @Override
        public ModeSetting timing() {
            return AutoPearlCatch.this.u;
        }

        @Override
        public NumberSetting delay() {
            return AutoPearlCatch.this.w;
        }

        @Override
        public NumberSetting turnSpeed() {
            return AutoPearlCatch.this.d;
        }

        @Override
        public BooleanSetting swapBack() {
            return AutoPearlCatch.this.F;
        }

        @Override
        public NumberSetting returnSpeed() {
            return AutoPearlCatch.this.h;
        }

        @Override
        public BooleanSetting humanize() {
            return AutoPearlCatch.this.D;
        }

        @Override
        public SilentAim aim() {
            return AutoPearlCatch.this.z;
        }
    };
    private static final boolean L;
    private static Supplier<PearlThrows> v;
    private static Supplier<PearlThrows> f;
    private PearlThrows k;
    private PearlThrows p;
    private boolean x;

    public AutoPearlCatch() {
        super("Auto Pearl Catch", "Throws a pearl and then a wind charge for it to hit, so you teleport in the air", Category.MOVEMENT, -1);
        B = this;
        this.w.visibleWhen(this::g);
        this.P.onChange(string -> this.B("Direction changed"));
        this.u.onChange(string -> this.B("Timing changed"));
        this.S.onChange(n -> this.B("Bind changed"));
    }

    public static AutoPearlCatch getInstance() {
        return B;
    }

    public List<Setting<?>> catchSettings() {
        return List.of(this.S, this.P, this.u, this.w);
    }

    public List<Setting<?>> aimSettings() {
        return List.of(this.d, this.h, this.D, this.F);
    }

    public SilentAim returnTurn() {
        return this.z;
    }

    public double returnSpeed() {
        return (Double)this.h.getValue();
    }

    public boolean humanize() {
        return (Boolean)this.D.getValue();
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
        PearlThrows pearlThrows = this.F();
        if (pearlThrows == null) {
            return "Waiting for the feature to load";
        }
        return pearlThrows.status();
    }

    public boolean wantsView() {
        if (!this.isRuntimeActive()) {
            return false;
        }
        PearlThrows pearlThrows = this.F();
        return pearlThrows != null && pearlThrows.wantsView();
    }

    public static void pressed(int n) {
        AutoPearlCatch autoPearlCatch = B;
        if (autoPearlCatch == null || !autoPearlCatch.isRuntimeActive() || n <= 0 || n != (Integer)autoPearlCatch.S.getValue()) {
            return;
        }
        PearlThrows pearlThrows = autoPearlCatch.k();
        if (pearlThrows != null) {
            pearlThrows.press();
        }
    }

    @Override
    public void onTick() {
        PearlThrows pearlThrows = this.k();
        if (pearlThrows != null) {
            pearlThrows.tick();
        }
    }

    @Override
    public void onEnable() {
        this.x = false;
        PearlThrows pearlThrows = this.g(this.e());
        if (pearlThrows == null) {
            return;
        }
        this.x = true;
        pearlThrows.enable();
    }

    @Override
    public void onDisable() {
        PearlThrows pearlThrows = this.F();
        if (pearlThrows != null) {
            pearlThrows.disable();
        }
        this.x = false;
    }

    private boolean g() {
        return this.u.is("Fixed Delay");
    }

    private void B(String string) {
        PearlThrows pearlThrows = this.F();
        if (pearlThrows != null) {
            pearlThrows.cancel(string);
        }
    }

    private PearlThrows k() {
        PearlThrows pearlThrows = this.g(this.e());
        if (pearlThrows != null && !this.x && this.isRuntimeActive()) {
            this.x = true;
            pearlThrows.enable();
        }
        return pearlThrows;
    }

    private PearlThrows F() {
        if (!L) {
            return this.g(this.o());
        }
        PearlThrows pearlThrows = f == null ? null : f.get();
        return pearlThrows != null && pearlThrows == this.p ? pearlThrows : null;
    }

    private PearlThrows e() {
        return L ? (v == null ? null : v.get()) : this.o();
    }

    private PearlThrows o() {
        if (this.k == null) {
            this.k = null;
        }
        return this.k;
    }

    private PearlThrows g(PearlThrows pearlThrows) {
        if (pearlThrows != this.p) {
            this.p = pearlThrows;
            this.x = false;
            if (pearlThrows != null) {
                pearlThrows.attach(this.l);
                if (L) {
                    BlacklistLog.info("PearlCatch", "Delivered throws attached", new Object[0]);
                }
            }
        }
        return pearlThrows;
    }

    public static void useStreamedThrows(Supplier<PearlThrows> supplier, Supplier<PearlThrows> supplier2) {
        if (!L) {
            throw new IllegalStateException("The streamed Auto Pearl Catch host requires its bootstrap marker");
        }
        v = Objects.requireNonNull(supplier);
        f = Objects.requireNonNull(supplier2);
    }

    static {
        L = AutoPearlCatch.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

