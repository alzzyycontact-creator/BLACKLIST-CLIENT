/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.ElytraLaunchFactory
 *  net.minecraft.entity.LivingEntity
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.ElytraControl;
import com.blacklist.loader.ElytraLaunch;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.entity.LivingEntity;

public final class ElytraHelper
extends Module {
    private final KeybindSetting B = this.addSetting(new KeybindSetting("Firework Key", "Hold this key to use hotbar fireworks while gliding", -1));
    private final BooleanSetting g = this.addSetting(new BooleanSetting("Auto Start", "Start gliding when falling with an elytra equipped", true));
    private final BooleanSetting R = this.addSetting(new BooleanSetting("Fast Start", "Use a firework on the first automatic takeoff", true));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Combat Relaunch", "Jump and relaunch when landing with an elytra equipped", true));
    private final NumberSetting J = this.addSetting(new NumberSetting("Relaunch Delay", "Delay after the relaunch jump in milliseconds", 175.0, 0.0, 1000.0, 25.0));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Relaunch Firework", "Use a firework after the relaunch", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Auto Firework", "Use hotbar fireworks when flight speed drops", false));
    private final NumberSetting h = this.addSetting(new NumberSetting("Delay", "Minimum time between fireworks in milliseconds", 650.0, 100.0, 2000.0, 25.0));
    private final BooleanSetting l = this.addSetting(new BooleanSetting("Only With Target", "Automatic fireworks require the current Kill Aura target", false));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Only While Gliding", "Automatic fireworks require active gliding", true));
    private static final boolean T = ElytraHelper.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ElytraLaunch> N;
    private static Supplier<ElytraLaunch> D;
    private final ElytraLaunch.Host S = new ElytraLaunch.Host(){

        @Override
        public Module module() {
            return ElytraHelper.this;
        }

        @Override
        public int fireworkKey() {
            return (Integer)ElytraHelper.this.B.getValue();
        }

        @Override
        public boolean autoStart() {
            return (Boolean)ElytraHelper.this.g.getValue();
        }

        @Override
        public boolean fastStart() {
            return (Boolean)ElytraHelper.this.R.getValue();
        }

        @Override
        public boolean combatRelaunch() {
            return (Boolean)ElytraHelper.this.p.getValue();
        }

        @Override
        public double relaunchDelay() {
            return (Double)ElytraHelper.this.J.getValue();
        }

        @Override
        public boolean relaunchFirework() {
            return (Boolean)ElytraHelper.this.F.getValue();
        }

        @Override
        public boolean autoFirework() {
            return (Boolean)ElytraHelper.this.Y.getValue();
        }

        @Override
        public double delay() {
            return (Double)ElytraHelper.this.h.getValue();
        }

        @Override
        public boolean onlyWithTarget() {
            return (Boolean)ElytraHelper.this.l.getValue();
        }

        @Override
        public boolean onlyWhileGliding() {
            return (Boolean)ElytraHelper.this.t.getValue();
        }

        @Override
        public boolean frozen() {
            return ElytraHelper.this.F();
        }

        @Override
        public boolean claimedByOther() {
            return ElytraHelper.this.r();
        }
    };
    private final ElytraLaunch r;
    private ElytraLaunch H = this.r = T ? null : new com.blacklist.loader.features.gameplay.w();

    public ElytraHelper() {
        super("ElytraHelper", "Handles elytra takeoff and fireworks for you", Category.MOVEMENT, -1);
        this.R.visibleWhen(this.g::getValue);
        this.J.visibleWhen(this.p::getValue);
        this.F.visibleWhen(this.p::getValue);
        this.h.visibleWhen(this.Y::getValue);
        this.l.visibleWhen(this.Y::getValue);
        this.t.visibleWhen(this.Y::getValue);
        if (this.r != null) {
            this.r.attach(this.S);
        }
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    private ElytraLaunch x() {
        ElytraLaunch elytraLaunch;
        if (!T) {
            return this.r;
        }
        ElytraLaunch elytraLaunch2 = elytraLaunch = N == null ? null : N.get();
        if (elytraLaunch != this.H) {
            this.H = elytraLaunch;
            if (elytraLaunch != null) {
                elytraLaunch.attach(this.S);
                elytraLaunch.enable();
                BlacklistLog.debug("ElytraHelper", "Takeoff and rockets attached", new Object[0]);
            }
        }
        return elytraLaunch;
    }

    private ElytraLaunch S() {
        if (!T) {
            return this.r;
        }
        ElytraLaunch elytraLaunch = D == null ? null : D.get();
        return elytraLaunch != null && elytraLaunch == this.H ? elytraLaunch : null;
    }

    public static void useStreamedLaunch(Supplier<ElytraLaunch> supplier, Supplier<ElytraLaunch> supplier2) {
        if (!T) {
            throw new IllegalStateException("The streamed ElytraHelper host requires its bootstrap marker");
        }
        N = Objects.requireNonNull(supplier);
        D = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        ElytraLaunch elytraLaunch = this.S();
        if (elytraLaunch != null) {
            elytraLaunch.enable();
        }
    }

    @Override
    public void onDisable() {
        ElytraLaunch elytraLaunch = this.S();
        if (elytraLaunch != null) {
            elytraLaunch.disable();
        }
    }

    private boolean F() {
        AirStuck airStuck = AirStuck.getInstance();
        ElytraMotion elytraMotion = ElytraMotion.getInstance();
        return airStuck != null && airStuck.shouldFreeze() || elytraMotion != null && elytraMotion.shouldFreeze();
    }

    private boolean r() {
        return ElytraControl.flightClaimedByOther(this);
    }

    @Override
    public void onTick() {
        ElytraLaunch elytraLaunch = this.x();
        if (elytraLaunch != null) {
            elytraLaunch.tick();
        }
    }

    public static LivingEntity currentTarget() {
        Aura aura = Aura.getInstance();
        LivingEntity livingEntity = aura == null ? null : aura.getTarget();
        return livingEntity != null && livingEntity.isAlive() && !livingEntity.isRemoved() && livingEntity.getEntityWorld() == ElytraHelper.getMc().world ? livingEntity : null;
    }

    @Override
    public String getStatus() {
        ElytraLaunch elytraLaunch = this.S();
        return elytraLaunch == null ? "" : elytraLaunch.status();
    }
}

