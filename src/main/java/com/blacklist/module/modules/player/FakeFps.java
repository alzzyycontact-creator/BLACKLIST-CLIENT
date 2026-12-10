/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.FpsFactory
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.FpsDisplay;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;

public final class FakeFps
extends Module {
    private static final boolean A = FakeFps.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<FpsDisplay> o;
    private static FakeFps O;
    private final ModeSetting J = this.addSetting(new ModeSetting("Mode", "How the shown number is made", "Multiply", "Multiply", "Add", "Fixed"));
    private final NumberSetting z = this.addSetting(new NumberSetting("Multiplier", "Real FPS is multiplied by this", 2.0, 1.0, 20.0, 0.1));
    private final NumberSetting w = this.addSetting(new NumberSetting("Extra FPS", "Added to the real FPS", 200.0, 0.0, 5000.0, 10.0));
    private final NumberSetting v = this.addSetting(new NumberSetting("Shown FPS", "Shown instead of the real FPS", 1000.0, 10.0, 10000.0, 10.0));
    private final NumberSetting P = this.addSetting(new NumberSetting("Variation", "How far the number drifts each second so it looks measured", 3.0, 0.0, 25.0, 0.5).decimalUnit("%"));
    private FpsDisplay r = A ? null : com.blacklist.loader.features.visuals.p.A();

    public FakeFps() {
        super("Fake FPS", "Shows a fake FPS number on the HUD and F3 screen", Category.PLAYER, -1);
        O = this;
        this.z.visibleWhen(() -> this.J.is("Multiply"));
        this.w.visibleWhen(() -> this.J.is("Add"));
        this.v.visibleWhen(() -> this.J.is("Fixed"));
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public void onEnable() {
        if (!A) {
            this.r = com.blacklist.loader.features.visuals.p.A();
        }
        BlacklistLog.info("FakeFps", "Showing {} FPS on the HUD and F3; the real value is unchanged", this.J.getValue());
    }

    public static int displayed(int n) {
        FakeFps fakeFps = O;
        if (fakeFps == null || !fakeFps.isRuntimeActive()) {
            return n;
        }
        FpsDisplay fpsDisplay = A ? (o == null ? null : o.get()) : fakeFps.r;
        return fpsDisplay == null ? n : fpsDisplay.shown(n, (String)fakeFps.J.getValue(), (Double)fakeFps.z.getValue(), (Double)fakeFps.w.getValue(), (Double)fakeFps.v.getValue(), (Double)fakeFps.P.getValue());
    }

    public static void useStreamedDisplay(Supplier<FpsDisplay> supplier) {
        if (!A) {
            throw new IllegalStateException("The streamed Fake FPS host requires its bootstrap marker");
        }
        o = Objects.requireNonNull(supplier);
    }
}

