/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.SpeedFactory
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.MovementControl;
import com.blacklist.loader.SpeedBoost;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.network.ClientPlayerEntity;

public class Speed
extends Module {
    private static Speed o;
    private final NumberSetting z = this.addSetting(new NumberSetting("Speed", "Speed multiplier", 1.5, 1.0, 10.0, 0.1));
    private final ModeSetting D = this.addSetting(new ModeSetting("Mode", "Speed method", "Vanilla", "Vanilla", "BHop", "Strafe", "LowHop", "Entity Collision"));
    private final BooleanSetting W = this.addSetting(new BooleanSetting("Auto Jump", "Jump automatically", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Only On Ground", "Only boost when grounded", false));
    private final BooleanSetting N = this.addSetting(new BooleanSetting("Damage Boost", "Speed after taking damage", false));
    private final NumberSetting G = this.addSetting(new NumberSetting("Strafe", "Air strafe strength", 0.8, 0.1, 2.0, 0.1));
    private final BooleanSetting k = this.addSetting(new BooleanSetting("Smooth Accel", "Gradual speed increase", true));
    private final NumberSetting C = this.addSetting(new NumberSetting("Collision Boost", "Entity Collision only: horizontal boost per nearby entity", 0.02, 0.01, 0.06, 0.01));
    private final NumberSetting K = this.addSetting(new NumberSetting("Collision Limit", "Entity Collision only: maximum entities contributing to the boost", 1.0, 1.0, 3.0, 1.0));
    private static final boolean T;
    private static Supplier<SpeedBoost> m;
    private static Supplier<SpeedBoost> j;
    private final SpeedBoost R;
    private SpeedBoost i = this.R = T ? null : new com.blacklist.loader.features.gameplay.b();
    private final SpeedBoost.Host M = new SpeedBoost.Host(){

        @Override
        public String mode() {
            return (String)Speed.this.D.getValue();
        }

        @Override
        public double multiplier() {
            return (Double)Speed.this.z.getValue();
        }

        @Override
        public boolean autoJump() {
            return (Boolean)Speed.this.W.getValue();
        }

        @Override
        public boolean onlyOnGround() {
            return (Boolean)Speed.this.Y.getValue();
        }

        @Override
        public boolean damageBoost() {
            return (Boolean)Speed.this.N.getValue();
        }

        @Override
        public double strafeStrength() {
            return (Double)Speed.this.G.getValue();
        }

        @Override
        public boolean smoothAccel() {
            return (Boolean)Speed.this.k.getValue();
        }

        @Override
        public double collisionBoost() {
            return (Double)Speed.this.C.getValue();
        }

        @Override
        public int collisionLimit() {
            return ((Double)Speed.this.K.getValue()).intValue();
        }

        @Override
        public boolean moving() {
            return Speed.this.A();
        }
    };

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public Speed() {
        super("Speed", "Makes you move faster", Category.MOVEMENT, -1);
        o = this;
        this.C.visibleWhen(() -> this.D.is("Entity Collision"));
        this.K.visibleWhen(() -> this.D.is("Entity Collision"));
        this.z.visibleWhen(() -> !this.D.is("Entity Collision"));
        this.W.visibleWhen(() -> this.D.is("BHop") || this.D.is("Strafe") || this.D.is("LowHop"));
        this.Y.visibleWhen(() -> !this.D.is("Entity Collision"));
        this.N.visibleWhen(() -> !this.D.is("Entity Collision"));
        this.G.visibleWhen(() -> this.D.is("Strafe"));
        this.k.visibleWhen(() -> !this.D.is("Entity Collision"));
    }

    private SpeedBoost I() {
        SpeedBoost speedBoost;
        if (!T) {
            return this.R;
        }
        SpeedBoost speedBoost2 = speedBoost = m == null ? null : m.get();
        if (speedBoost != this.i) {
            this.i = speedBoost;
            if (speedBoost != null) {
                speedBoost.enable((String)this.D.getValue());
                BlacklistLog.debug("Speed", "Boost attached in {} mode", this.D.getValue());
            }
        }
        return speedBoost;
    }

    private SpeedBoost w() {
        if (!T) {
            return this.R;
        }
        SpeedBoost speedBoost = j == null ? null : j.get();
        return speedBoost != null && speedBoost == this.i ? speedBoost : null;
    }

    public static void useStreamedBoost(Supplier<SpeedBoost> supplier, Supplier<SpeedBoost> supplier2) {
        if (!T) {
            throw new IllegalStateException("The streamed Speed host requires its bootstrap marker");
        }
        m = Objects.requireNonNull(supplier);
        j = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        SpeedBoost speedBoost = this.w();
        if (speedBoost != null) {
            speedBoost.enable((String)this.D.getValue());
        }
    }

    @Override
    public void onDisable() {
        SpeedBoost speedBoost = this.w();
        if (speedBoost != null) {
            speedBoost.disable();
        }
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        SpeedBoost speedBoost;
        if (o != null && o.isRuntimeActive() && clientPlayerEntity == Speed.getMc().player && (speedBoost = o.w()) != null) {
            speedBoost.corrected();
        }
    }

    private boolean A() {
        return MovementControl.canMove() && !TargetStrafe.controlling() && Speed.mc.currentScreen == null && !Speed.mc.player.isTouchingWater() && !Speed.mc.player.isInLava() && !Speed.mc.player.isClimbing();
    }

    @Override
    public void onTick() {
        SpeedBoost speedBoost = this.I();
        if (speedBoost != null) {
            speedBoost.tick(this.M);
        }
    }

    @Override
    public String getStatus() {
        if (!this.D.is("Entity Collision")) {
            return "";
        }
        if (!this.isRuntimeActive()) {
            return "Inactive";
        }
        SpeedBoost speedBoost = this.w();
        if (speedBoost == null) {
            return "Waiting for the feature to load";
        }
        if (speedBoost.recovering()) {
            return "Collision boost recovering";
        }
        return speedBoost.collisionEntities() == 0 ? "Waiting for collision" : "Collision boost active";
    }

    static {
        T = Speed.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

