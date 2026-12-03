/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.AirPlaceFactory
 */
package com.blacklist.world;

import com.blacklist.control.PlacementControl;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.AirPlacement;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;

public final class AirPlace
extends WorldAutomation {
    private final BooleanSetting U = this.flag("Legit", "Repeat normal crosshair placement at normal use speed", false);
    private final NumberSetting v = this.number("Range", "Distance along your view to search for a supported position", 4.5, 1.0, 6.0, 0.5);
    private final NumberSetting x = this.number("Delay", "Ticks between placement attempts", 4.0, 0.0, 20.0, 1.0);
    private static final boolean J = AirPlace.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<AirPlacement> w;
    private static Supplier<AirPlacement> s;
    private AirPlacement i;
    private final View G = new View();

    public AirPlace() {
        super("Air Place", "Places your held block where you aim, using nearby block faces to place against");
    }

    @Override
    public void onTick() {
        if (!this.ready() || !AirPlace.mc.options.useKey.isPressed()) {
            PlacementControl.cancel(this);
            return;
        }
        AirPlacement airPlacement = this.Y();
        if (airPlacement == null) {
            this.status("Waiting for the feature to load");
            return;
        }
        airPlacement.tick(this.G);
    }

    private AirPlacement Y() {
        if (J) {
            return w == null ? null : w.get();
        }
        if (this.i == null) {
            this.i = null;
        }
        return this.i;
    }

    private AirPlacement u() {
        return J ? (s == null ? null : s.get()) : this.i;
    }

    public static void useStreamedPlacement(Supplier<AirPlacement> supplier, Supplier<AirPlacement> supplier2) {
        if (!J) {
            throw new IllegalStateException("The streamed Air Place host requires its bootstrap marker");
        }
        w = Objects.requireNonNull(supplier);
        s = Objects.requireNonNull(supplier2);
        BlacklistLog.info("Air Place", "Streamed placement bound", new Object[0]);
    }

    @Override
    public void onEnable() {
        super.onEnable();
        AirPlacement airPlacement = this.u();
        if (airPlacement != null) {
            airPlacement.reset();
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        PlacementControl.cancel(this);
        AirPlacement airPlacement = this.u();
        if (airPlacement != null) {
            airPlacement.reset();
        }
    }

    private final class View
    implements AirPlacement.Host {
        private View() {
        }

        @Override
        public WorldAutomation module() {
            return AirPlace.this;
        }

        @Override
        public boolean ready() {
            return AirPlace.this.ready();
        }

        @Override
        public boolean legit() {
            return (Boolean)AirPlace.this.U.getValue();
        }

        @Override
        public double range() {
            return (Double)AirPlace.this.v.getValue();
        }

        @Override
        public int delay() {
            return ((Double)AirPlace.this.x.getValue()).intValue();
        }

        @Override
        public void status(String string) {
            AirPlace.this.status(string);
        }
    }
}

