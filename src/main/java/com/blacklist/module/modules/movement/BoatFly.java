/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.BoatFlyFactory
 *  net.minecraft.entity.vehicle.AbstractBoatEntity
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.module.modules.movement;

import com.blacklist.loader.BoatSteering;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.vehicle.AbstractBoatEntity;
import net.minecraft.client.MinecraftClient;

public final class BoatFly
extends Module {
    private static BoatFly H;
    private final NumberSetting G = this.addSetting(new NumberSetting("Speed", "Horizontal flight speed", 20.0, 2.0, 80.0, 1.0)).decimalUnit(" b/s");
    private final NumberSetting U = this.addSetting(new NumberSetting("Vertical Speed", "Climb speed while holding Jump and descent speed while holding Sprint", 10.0, 1.0, 40.0, 1.0)).decimalUnit(" b/s");
    private final NumberSetting M = this.addSetting(new NumberSetting("Fall Speed", "Slow descent with no vertical input; 0 hovers in place", 0.0, 0.0, 10.0, 0.1)).decimalUnit(" b/s");
    private final NumberSetting N = this.addSetting(new NumberSetting("Smoothing", "Ticks to reach full speed or come to a stop; 0 is instant", 3.0, 0.0, 20.0, 1.0));
    private final BooleanSetting J = this.addSetting(new BooleanSetting("Anti Kick", "Dip slightly every 2 seconds in open air so a vanilla server does not kick you for floating", true));
    private String W = "Ride a boat";
    private static final boolean C;
    private static Supplier<BoatSteering> S;
    private static Supplier<BoatSteering> j;
    private final BoatSteering g;
    private BoatSteering u = this.g = C ? null : new com.blacklist.loader.features.gameplay.e();
    private final BoatSteering.Host l = new BoatSteering.Host(){

        @Override
        public double speed() {
            return (Double)BoatFly.this.G.getValue();
        }

        @Override
        public double verticalSpeed() {
            return (Double)BoatFly.this.U.getValue();
        }

        @Override
        public double fallSpeed() {
            return (Double)BoatFly.this.M.getValue();
        }

        @Override
        public int smoothing() {
            return ((Double)BoatFly.this.N.getValue()).intValue();
        }

        @Override
        public boolean antiKick() {
            return (Boolean)BoatFly.this.J.getValue();
        }

        @Override
        public void status(String string) {
            BoatFly.this.W = string;
        }
    };

    public BoatFly() {
        super("Boat Fly", "Flies your boat wherever you look. Jump goes up and sprint goes down", Category.MOVEMENT, -1);
        H = this;
    }

    public static BoatFly getInstance() {
        return H;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        return this.isEnabled() ? this.W : "";
    }

    private BoatSteering L() {
        BoatSteering boatSteering;
        if (!C) {
            return this.g;
        }
        BoatSteering boatSteering2 = boatSteering = S == null ? null : S.get();
        if (boatSteering != this.u) {
            this.u = boatSteering;
            if (boatSteering != null) {
                BlacklistLog.debug("BoatFly", "Boat flight attached", new Object[0]);
            }
        }
        return boatSteering;
    }

    private BoatSteering n() {
        if (!C) {
            return this.g;
        }
        BoatSteering boatSteering = j == null ? null : j.get();
        return boatSteering != null && boatSteering == this.u ? boatSteering : null;
    }

    public static void useStreamedSteering(Supplier<BoatSteering> supplier, Supplier<BoatSteering> supplier2) {
        if (!C) {
            throw new IllegalStateException("The streamed Boat Fly host requires its bootstrap marker");
        }
        S = Objects.requireNonNull(supplier);
        j = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        this.b(null);
        BlacklistLog.debug("BoatFly", "Enabled: speed {} b/s, vertical {} b/s, fall {} b/s, smoothing {}, anti kick {}", this.G.getValue(), this.U.getValue(), this.M.getValue(), this.N.getValue(), this.J.getValue());
    }

    @Override
    public void onTick() {
        BoatSteering boatSteering = this.n();
        if (boatSteering != null) {
            boatSteering.tick(this.l);
        }
    }

    @Override
    public void onDisable() {
        this.b("Disabled");
    }

    public static boolean control(AbstractBoatEntity abstractBoatEntity) {
        BoatFly boatFly = H;
        if (boatFly == null || !boatFly.isRuntimeActive() || abstractBoatEntity == null) {
            return false;
        }
        try {
            MinecraftClient minecraftClient = BoatFly.getMc();
            if (minecraftClient.player == null || !minecraftClient.player.isAlive() || abstractBoatEntity.getEntityWorld() != minecraftClient.world || abstractBoatEntity.getControllingPassenger() != minecraftClient.player) {
                return false;
            }
            BoatSteering boatSteering = boatFly.L();
            if (boatSteering == null) {
                return false;
            }
            boatSteering.fly(boatFly.l, abstractBoatEntity);
            return true;
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error("BoatFly", "Boat control failed; disabling and returning native boat steering", runtimeException);
            boatFly.disable();
            return false;
        }
    }

    public static void corrected() {
        BoatFly boatFly = H;
        if (boatFly == null) {
            return;
        }
        BoatSteering boatSteering = boatFly.n();
        if (boatSteering != null) {
            boatSteering.corrected(boatFly.l);
        }
    }

    private void b(String string) {
        BoatSteering boatSteering = this.n();
        if (boatSteering != null) {
            boatSteering.release(this.l, string);
        } else {
            this.W = "Ride a boat";
        }
    }

    static {
        C = BoatFly.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

