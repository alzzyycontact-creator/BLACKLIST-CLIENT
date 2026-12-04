/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.AutoFarmFactory
 */
package com.blacklist.world;

import com.blacklist.world.NativeMining;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.CropHarvest;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;

public final class AutoFarm
extends WorldAutomation {
    private final BooleanSetting O = this.flag("Legit", "Look at reachable crops and harvest through the real crosshair", false);
    private final NumberSetting U = this.number("Range", "Harvest radius measured from your eyes", 4.0, 1.0, 6.0, 1.0);
    private static final boolean F = AutoFarm.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CropHarvest> p;
    private CropHarvest n;
    private final View l = new View();

    public AutoFarm() {
        super("Auto Farm", "Harvests grown crops around you as you walk through a farm");
    }

    @Override
    public void onTick() {
        if (!this.ready()) {
            NativeMining.release(this);
            return;
        }
        CropHarvest cropHarvest = this.b();
        if (cropHarvest == null) {
            NativeMining.release(this);
            this.status("Waiting for the feature to load");
            return;
        }
        cropHarvest.tick(this.l);
    }

    private CropHarvest b() {
        if (F) {
            return p == null ? null : p.get();
        }
        if (this.n == null) {
            this.n = null;
        }
        return this.n;
    }

    public static void useStreamedHarvest(Supplier<CropHarvest> supplier) {
        if (!F) {
            throw new IllegalStateException("The streamed Auto Farm host requires its bootstrap marker");
        }
        p = Objects.requireNonNull(supplier);
        BlacklistLog.info("Auto Farm", "Streamed harvest bound", new Object[0]);
    }

    private final class View
    implements CropHarvest.Host {
        private View() {
        }

        @Override
        public WorldAutomation module() {
            return AutoFarm.this;
        }

        @Override
        public boolean legit() {
            return (Boolean)AutoFarm.this.O.getValue();
        }

        @Override
        public double range() {
            return (Double)AutoFarm.this.U.getValue();
        }

        @Override
        public void status(String string) {
            AutoFarm.this.status(string);
        }
    }
}

