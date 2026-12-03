/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.ElytraSwapFactory
 */
package com.blacklist.module.modules.movement;

import com.blacklist.control.ElytraControl;
import com.blacklist.loader.ElytraSwapCycle;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class AutoElytraSwap
extends Module {
    private final NumberSetting S = this.addSetting(new NumberSetting("Swap Range", "How close an opponent must be, in clear view, to swap back to your chestplate", 3.0, 1.0, 6.0, 0.1));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Start Gliding", "Open the elytra right after equipping it", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Swap On Landing", "Put your chestplate back when you land without reaching anyone", true));
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Hotbar Only", "Only swap pieces in your hotbar and never click inventory slots, which anticheats can flag while you move", false));
    private String z = "";
    private static final boolean m = AutoElytraSwap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ElytraSwapCycle> r;
    private static Supplier<ElytraSwapCycle> L;
    private final ElytraSwapCycle.Host x = new ElytraSwapCycle.Host(){

        @Override
        public Module module() {
            return AutoElytraSwap.this;
        }

        @Override
        public boolean active() {
            return AutoElytraSwap.this.isRuntimeActive();
        }

        @Override
        public double swapRange() {
            return (Double)AutoElytraSwap.this.S.getValue();
        }

        @Override
        public boolean startGliding() {
            return (Boolean)AutoElytraSwap.this.D.getValue();
        }

        @Override
        public boolean swapOnLanding() {
            return (Boolean)AutoElytraSwap.this.Y.getValue();
        }

        @Override
        public boolean hotbarOnly() {
            return (Boolean)AutoElytraSwap.this.j.getValue();
        }

        @Override
        public boolean claimedByOther() {
            return AutoElytraSwap.this.q();
        }

        @Override
        public void status(String string) {
            AutoElytraSwap.this.z = string;
        }
    };
    private final ElytraSwapCycle t;
    private ElytraSwapCycle v = this.t = m ? null : new com.blacklist.loader.features.gameplay.j();

    public AutoElytraSwap() {
        super("Auto Elytra Swap", "Puts on your elytra after a pearl catch and goes back to your chestplate when someone is in range", Category.MOVEMENT, -1);
        if (this.t != null) {
            this.t.attach(this.x);
        }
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
        ElytraSwapCycle elytraSwapCycle = this.B();
        String string = elytraSwapCycle == null ? null : elytraSwapCycle.phaseStatus();
        return string != null ? string : this.z;
    }

    private ElytraSwapCycle v() {
        ElytraSwapCycle elytraSwapCycle;
        if (!m) {
            return this.t;
        }
        ElytraSwapCycle elytraSwapCycle2 = elytraSwapCycle = r == null ? null : r.get();
        if (elytraSwapCycle != this.v) {
            this.v = elytraSwapCycle;
            if (elytraSwapCycle != null) {
                elytraSwapCycle.attach(this.x);
                elytraSwapCycle.enable();
                BlacklistLog.debug("ElytraSwap", "Swap cycle attached", new Object[0]);
            }
        }
        return elytraSwapCycle;
    }

    private ElytraSwapCycle B() {
        if (!m) {
            return this.t;
        }
        ElytraSwapCycle elytraSwapCycle = L == null ? null : L.get();
        return elytraSwapCycle != null && elytraSwapCycle == this.v ? elytraSwapCycle : null;
    }

    public static void useStreamedCycle(Supplier<ElytraSwapCycle> supplier, Supplier<ElytraSwapCycle> supplier2) {
        if (!m) {
            throw new IllegalStateException("The streamed Auto Elytra Swap host requires its bootstrap marker");
        }
        r = Objects.requireNonNull(supplier);
        L = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        this.z = "";
        ElytraSwapCycle elytraSwapCycle = this.B();
        if (elytraSwapCycle != null) {
            elytraSwapCycle.enable();
        }
    }

    @Override
    public void onDisable() {
        ElytraSwapCycle elytraSwapCycle = this.B();
        if (elytraSwapCycle != null) {
            elytraSwapCycle.disable();
        }
    }

    private boolean q() {
        return ElytraControl.flightClaimedByOther(this);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        ElytraSwapCycle elytraSwapCycle = this.v();
        if (elytraSwapCycle != null) {
            elytraSwapCycle.tick();
        }
    }
}

