/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.BlacklistAppearanceFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.BlacklistAppearance;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;

public final class Mimic
extends Module {
    private static final boolean L = Mimic.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static final String n = "Local only";
    private static Supplier<BlacklistAppearance> T;
    private static Supplier<BlacklistAppearance> Y;
    private static Mimic t;
    public final BooleanSetting sharing = this.addSetting(new BooleanSetting("Share Appearance", "Retired sharing preference", false));
    public final BooleanSetting receive = this.addSetting(new BooleanSetting("Receive Cosmetics", "Retired receive preference", true));
    private final BlacklistAppearance d = L ? null : new com.blacklist.loader.features.render.w1();
    private BlacklistAppearance u;

    public Mimic() {
        super("Mimic", "Copies someone's skin, cape and name on your screen only", Category.PLAYER, -1);
        this.sharing.visibleWhen(() -> false);
        this.receive.visibleWhen(() -> false);
        t = this;
    }

    public static Mimic getInstance() {
        return t;
    }

    @Override
    public void onEnable() {
        this.g();
        if (this.u == null) {
            BlacklistLog.info("Appearance", "Mimic enabled; the appearance applies once its implementation attaches", new Object[0]);
        }
    }

    @Override
    public void onTick() {
        this.g();
    }

    private void g() {
        BlacklistAppearance blacklistAppearance = this.y();
        if (blacklistAppearance == null || blacklistAppearance == this.u) {
            return;
        }
        this.u = blacklistAppearance;
        blacklistAppearance.activate();
    }

    @Override
    public void onDisable() {
        BlacklistAppearance blacklistAppearance = this.s();
        this.u = null;
        if (blacklistAppearance != null) {
            blacklistAppearance.deactivate();
        }
    }

    @Override
    public String getStatus() {
        String string = this.appearanceStatus();
        return (String)(string.isEmpty() ? "" : string + " \u00b7 ") + n;
    }

    public String appearanceStatus() {
        BlacklistAppearance blacklistAppearance = this.s();
        return blacklistAppearance == null ? "" : blacklistAppearance.status();
    }

    public boolean importing() {
        BlacklistAppearance blacklistAppearance = this.s();
        return blacklistAppearance != null && blacklistAppearance.importing();
    }

    public void importUser(String string) {
        BlacklistAppearance blacklistAppearance = this.y();
        if (blacklistAppearance == null) {
            BlacklistLog.warn("Appearance", "Copy of {} skipped: the appearance is not attached", string);
            return;
        }
        blacklistAppearance.importUser(string);
    }

    public void report(String string) {
        BlacklistAppearance blacklistAppearance = this.s();
        if (blacklistAppearance != null) {
            blacklistAppearance.report(string);
        }
    }

    private BlacklistAppearance y() {
        return L ? (T == null ? null : T.get()) : this.d;
    }

    private BlacklistAppearance s() {
        return L ? (Y == null ? null : Y.get()) : this.d;
    }

    public static void useStreamedAppearance(Supplier<BlacklistAppearance> supplier, Supplier<BlacklistAppearance> supplier2) {
        if (!L) {
            throw new IllegalStateException("The streamed Blacklist host requires its bootstrap marker");
        }
        T = Objects.requireNonNull(supplier);
        Y = Objects.requireNonNull(supplier2);
    }
}

