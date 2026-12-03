/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.donut.HomeMacroFactory
 */
package com.blacklist.module.modules.finding;

import com.blacklist.loader.HomeReplacer;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class HomeMacro
extends Module {
    private static final boolean z = HomeMacro.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<HomeReplacer> N;
    private static Supplier<HomeReplacer> p;
    private final NumberSetting d = this.addSetting(new NumberSetting("Home Slot", "Numbered home to delete and set again", 1.0, 1.0, 5.0, 1.0));
    private final BooleanSetting n = this.addSetting(new BooleanSetting("Chat Feedback", "Confirm when the replacement command is sent", true));
    private final HomeReplacer.Host D = new HomeReplacer.Host(){

        @Override
        public Module module() {
            return HomeMacro.this;
        }

        @Override
        public boolean inGame() {
            return HomeMacro.this.isInGame();
        }

        @Override
        public int homeSlot() {
            return ((Double)HomeMacro.this.d.getValue()).intValue();
        }

        @Override
        public boolean feedback() {
            return (Boolean)HomeMacro.this.n.getValue();
        }
    };
    private HomeReplacer x;
    private HomeReplacer f;
    private boolean G;

    public HomeMacro() {
        super("Home Macro", "Deletes a numbered home and sets it again a second later", Category.PLAYER, -1);
    }

    @Override
    public String getDisplayName() {
        return "Home Macro";
    }

    public List<Setting<?>> macroSettings() {
        return List.of(this.d, this.n);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    @Override
    public String getStatus() {
        HomeReplacer homeReplacer = this.w();
        int n = homeReplacer == null ? 0 : homeReplacer.pendingSlot();
        return n != 0 ? "Replacing Home " + n : "";
    }

    @Override
    public void onEnable() {
        if (this.D() == null) {
            BlacklistLog.info("HomeMacro", "Enabled; waiting for the delivered replacement to attach", new Object[0]);
        }
    }

    @Override
    public void onTick() {
        HomeReplacer homeReplacer = this.D();
        if (homeReplacer != null && this.isRuntimeActive()) {
            homeReplacer.tick();
        }
    }

    @Override
    public void onDisable() {
        HomeReplacer homeReplacer = this.w();
        if (homeReplacer != null) {
            homeReplacer.disable();
        }
        this.G = false;
    }

    private HomeReplacer D() {
        HomeReplacer homeReplacer;
        if (z) {
            homeReplacer = N == null ? null : N.get();
        } else {
            if (this.x == null) {
                this.x = null;
            }
            homeReplacer = this.x;
        }
        if (homeReplacer != this.f) {
            boolean bl = this.G && this.f != null;
            this.f = homeReplacer;
            this.G = false;
            if (bl) {
                BlacklistLog.info("HomeMacro", "Replacement interrupted when its delivered instance closed; turning off", new Object[0]);
                this.f = null;
                this.disable();
                return null;
            }
            if (homeReplacer != null) {
                homeReplacer.attach(this.D);
            }
        }
        if (homeReplacer != null && !this.G && this.isRuntimeActive()) {
            this.G = true;
            homeReplacer.enable();
        }
        return homeReplacer;
    }

    private HomeReplacer w() {
        HomeReplacer homeReplacer = z ? (p == null ? null : p.get()) : this.x;
        return homeReplacer != null && homeReplacer == this.f ? homeReplacer : null;
    }

    public static void useStreamedReplacer(Supplier<HomeReplacer> supplier, Supplier<HomeReplacer> supplier2) {
        if (!z) {
            throw new IllegalStateException("The streamed Home Macro host requires its bootstrap marker");
        }
        N = Objects.requireNonNull(supplier);
        p = Objects.requireNonNull(supplier2);
    }
}

