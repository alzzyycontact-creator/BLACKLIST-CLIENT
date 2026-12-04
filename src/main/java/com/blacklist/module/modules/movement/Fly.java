/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.FlightFactory
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.FlightControl;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public class Fly
extends Module {
    private final NumberSetting Q = this.addSetting(new NumberSetting("Speed", "Flight speed", 2.0, 0.5, 10.0, 0.1));
    private final ModeSetting P = this.addSetting(new ModeSetting("Mode", "Vanilla flight or gradual glide descent", "Vanilla", "Vanilla", "Glide"));
    private final NumberSetting K = this.addSetting(new NumberSetting("Glide Speed", "Target descent speed", 0.02, 0.0, 0.1, 0.005));
    private static final boolean H = Fly.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<FlightControl> w;
    private static Supplier<FlightControl> z;
    private static Fly o;
    private FlightControl C;

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public Fly() {
        super("Fly", "Lets you fly or slowly glide", Category.MOVEMENT, -1);
        o = this;
        this.K.visibleWhen(() -> this.P.is("Glide"));
    }

    public static Fly getInstance() {
        return o;
    }

    public boolean controlsMotion() {
        return this.isRuntimeActive() && Fly.getMc().player != null && Fly.getMc().player.isAlive() && this.c() != null;
    }

    @Override
    public String getStatus() {
        if (!this.isEnabled()) {
            return "Vanilla flight or gradual glide descent";
        }
        return this.controlsMotion() ? "Flight active" : "Waiting for player";
    }

    @Override
    public void onTick() {
        if (!(this.isInGame() && this.controlsMotion() && MovementControl.canMove())) {
            this.q();
            return;
        }
        this.c().tick(Fly.mc.player, this.P.is("Vanilla"), (Double)this.Q.getValue(), (Double)this.K.getValue());
    }

    private FlightControl c() {
        if (H) {
            return w == null ? null : w.get();
        }
        if (this.C == null) {
            this.C = null;
        }
        return this.C;
    }

    private FlightControl T() {
        return H ? (z == null ? null : z.get()) : this.C;
    }

    private void q() {
        FlightControl flightControl = this.T();
        if (flightControl != null) {
            flightControl.release();
        }
    }

    public void beforeServerAbilities() {
        FlightControl flightControl = this.T();
        if (flightControl != null) {
            flightControl.serverAbilities();
        }
    }

    @Override
    public void onDisable() {
        this.q();
    }

    public static void useStreamedFlight(Supplier<FlightControl> supplier, Supplier<FlightControl> supplier2) {
        if (!H) {
            throw new IllegalStateException("The streamed Fly host requires its bootstrap marker");
        }
        w = Objects.requireNonNull(supplier);
        z = Objects.requireNonNull(supplier2);
    }
}

