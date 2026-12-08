/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.WorldGradeFactory
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.WorldGrade;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;

public final class WorldColor
extends Module {
    private static final boolean l = WorldColor.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<WorldGrade> c;
    private static Supplier<WorldGrade> L;
    private static WorldColor M;
    private final WorldGrade B = l ? null : new com.blacklist.loader.features.render.ro();
    public final NumberSetting saturation = this.addSetting(new NumberSetting("Saturation", "Color intensity", 1.0, 0.0, 2.0, 0.05));
    public final NumberSetting contrast = this.addSetting(new NumberSetting("Contrast", "Mid-tone contrast", 1.0, 0.5, 1.5, 0.025));
    public final NumberSetting exposure = this.addSetting(new NumberSetting("Exposure", "Exposure stops", 0.0, -2.0, 2.0, 0.05));
    public final NumberSetting gamma = this.addSetting(new NumberSetting("Gamma", "Display gamma adjustment", 1.0, 0.5, 2.0, 0.05));
    public final ColorSetting tint = this.addSetting(new ColorSetting("Tint", "Overall multiplicative tint", -1));
    public final ColorSetting shadows = this.addSetting(new ColorSetting("Shadow Tint", "Dark-region tint", -1));
    public final ColorSetting highlights = this.addSetting(new ColorSetting("Highlight Tint", "Bright-region tint", -1));
    public final NumberSetting vignette = this.addSetting(new NumberSetting("Vignette", "Subtle edge darkening", 0.0, 0.0, 0.4, 0.01));
    public final ColorSetting ambient = this.addSetting(new ColorSetting("Ambient Color", "Flat tint of native world lighting", -5342721));
    public final NumberSetting ambientStrength = this.addSetting(new NumberSetting("Ambient Strength", "Lighting tint strength; zero keeps native lighting", 0.0, 0.0, 1.0, 0.05));

    public WorldColor() {
        super("WorldColor", "Changes the colors of the world", Category.RENDER, -1);
        M = this;
        this.ambient.visibleWhen(() -> (Double)this.ambientStrength.getValue() > 0.0);
    }

    public static WorldColor getInstance() {
        return M;
    }

    public boolean appliesAmbientTint() {
        return this.isRuntimeActive();
    }

    public static void screenImpact(int n) {
        WorldGrade worldGrade;
        WorldGrade worldGrade2 = worldGrade = M == null ? null : M.O();
        if (worldGrade != null) {
            worldGrade.impact(n);
        }
    }

    public boolean gradeAdmitted() {
        return this.isRuntimeActive();
    }

    public static void renderFrame() {
        WorldGrade worldGrade;
        WorldColor worldColor = M;
        if (worldColor == null) {
            return;
        }
        boolean bl = worldColor.gradeAdmitted();
        WorldGrade worldGrade2 = worldGrade = bl ? worldColor.O() : worldColor.m();
        if (worldGrade != null) {
            worldGrade.render(worldColor, bl);
        }
    }

    public static void resetGrade() {
        WorldGrade worldGrade;
        WorldGrade worldGrade2 = worldGrade = M == null ? null : M.m();
        if (worldGrade != null) {
            worldGrade.reset();
        }
    }

    public static void closeGrade() {
        WorldGrade worldGrade;
        WorldGrade worldGrade2 = worldGrade = M == null ? null : M.m();
        if (worldGrade != null) {
            worldGrade.close();
        }
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("WorldColor", "Native lighting tint enabled; color={}; strength={}; grading controls retained", Integer.toHexString((Integer)this.ambient.getValue()), this.ambientStrength.getValue());
    }

    @Override
    public void onDisable() {
        WorldColor.closeGrade();
    }

    private WorldGrade O() {
        return l ? (c == null ? null : c.get()) : this.B;
    }

    private WorldGrade m() {
        return l ? (L == null ? null : L.get()) : this.B;
    }

    public static void useStreamedGrade(Supplier<WorldGrade> supplier, Supplier<WorldGrade> supplier2) {
        if (!l) {
            throw new IllegalStateException("The streamed WorldColor host requires its bootstrap marker");
        }
        c = Objects.requireNonNull(supplier);
        L = Objects.requireNonNull(supplier2);
    }
}

