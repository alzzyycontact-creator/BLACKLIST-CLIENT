/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.CrystalChamsFactory
 */
package com.blacklist.cosmetic;

import com.blacklist.cosmetic.CrystalIdentity;
import com.blacklist.loader.CrystalModels;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.VisualRuntime;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class CrystalChams
extends Module {
    private static final boolean u = CrystalChams.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<CrystalModels> U;
    private static Supplier<CrystalModels> j;
    private static CrystalChams r;
    private final ModeSetting t = this.addSetting(new ModeSetting("Model", "Crystal appearance", "Vanilla", "Vanilla", "Gem", "Orb", "Prism"));
    private final ModeSetting M = this.addSetting(new ModeSetting("Color mode", "Crystal palette", "Theme", "Theme", "Custom", "Rainbow", "Original"));
    private final ColorSetting J = this.addSetting(new ColorSetting("Color", "Custom crystal tint", -1459895));
    private final NumberSetting c = this.addSetting(new NumberSetting("Opacity", "Crystal opacity in percent", 100.0, 10.0, 100.0, 5.0));
    private final BooleanSetting d = this.addSetting(new BooleanSetting("Glow", "Full brightness and luminous core", true));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Rings", "Thin orbiting rings", true));
    private final NumberSetting z = this.addSetting(new NumberSetting("Size", "Visual scale in percent", 100.0, 20.0, 300.0, 5.0));
    private final NumberSetting R = this.addSetting(new NumberSetting("Spin rate", "Rotation speed in percent", 100.0, 0.0, 600.0, 10.0));
    private final NumberSetting O = this.addSetting(new NumberSetting("Bounce", "Bob height in percent", 100.0, 0.0, 300.0, 10.0));
    private final ModeSetting P = this.addSetting(new ModeSetting("Base", "Base plate visibility", "Default", "Default", "Always", "Never"));
    private final CrystalModels b = u ? null : new com.blacklist.loader.features.render.c();

    public CrystalChams() {
        super("Crystal Chams", "Change end crystal colors and motion, or swap them for Gem, Orb or Prism models", Category.RENDER, -1);
        r = this;
        this.J.visibleWhen(() -> this.M.is("Custom"));
        this.p.visibleWhen(() -> !this.t.is("Vanilla"));
    }

    public static CrystalChams getInstance() {
        return r;
    }

    public List<Setting<?>> modelSettings() {
        return List.of(this.t, this.z, this.p, this.P);
    }

    public List<Setting<?>> appearanceSettings() {
        return List.of(this.M, this.J, this.c, this.d);
    }

    public List<Setting<?>> motionSettings() {
        return List.of(this.R, this.O);
    }

    public boolean customModel() {
        return this.isRuntimeActive() && !this.t.is("Vanilla");
    }

    public float scale() {
        return this.isRuntimeActive() ? ((Double)this.z.getValue()).floatValue() / 100.0f : 1.0f;
    }

    public float spin() {
        return this.isRuntimeActive() ? ((Double)this.R.getValue()).floatValue() / 100.0f : 1.0f;
    }

    public float bounce() {
        return this.isRuntimeActive() ? ((Double)this.O.getValue()).floatValue() / 100.0f : 1.0f;
    }

    public boolean fullBright() {
        return this.isRuntimeActive() && (Boolean)this.d.getValue() != false;
    }

    public boolean translucent() {
        return (Double)this.c.getValue() < 100.0;
    }

    public boolean changesMaterial() {
        return this.isRuntimeActive() && (!this.M.is("Original") || this.translucent() || (Boolean)this.d.getValue() != false);
    }

    public Boolean baseOverride() {
        return !this.isRuntimeActive() || this.P.is("Default") ? null : Boolean.valueOf(this.P.is("Always"));
    }

    public int tint(int n) {
        double d = VisualClock.time();
        int n2 = switch ((String)this.M.getValue()) {
            case "Custom" -> (Integer)this.J.getValue();
            case "Original" -> -1;
            case "Rainbow" -> ColorUtil.hsv((float)((d * 0.12 + (double)n * 0.13) % 1.0), 0.7f, 1.0f);
            default -> ColorUtil.mix(Theme.accent, Theme.secondary, 0.5 + 0.5 * Math.sin(d + (double)n * 0.1));
        };
        return ColorUtil.alpha(n2, (Double)this.c.getValue() / 100.0);
    }

    @Override
    public void onEnable() {
        BlacklistLog.debug("CrystalChams", "Native crystal appearance activated: {}", this.t.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }

    public void clear() {
        CrystalModels crystalModels = this.y();
        if (crystalModels != null) {
            crystalModels.clear();
        }
    }

    public boolean replaces(Object object) {
        if (!(VisualRuntime.available() && this.customModel() && object instanceof CrystalIdentity)) {
            return false;
        }
        CrystalIdentity crystalIdentity = (CrystalIdentity)object;
        CrystalModels crystalModels = this.y();
        return crystalModels != null && crystalModels.replaces(crystalIdentity.blacklistCrystalId());
    }

    public void prepare(float f) {
        if (!this.customModel() || !this.isInGame()) {
            this.clear();
            return;
        }
        CrystalModels crystalModels = this.W();
        if (crystalModels == null) {
            return;
        }
        crystalModels.prepare(new CrystalModels.Look((String)this.t.getValue(), this.M.is("Original"), (Double)this.c.getValue(), this.scale(), (Boolean)this.p.getValue(), (Boolean)this.d.getValue(), this.bounce(), this.spin(), this.baseOverride()), this::tint, f);
    }

    public boolean preparedGlowing() {
        CrystalModels crystalModels = this.y();
        return crystalModels != null && crystalModels.glowing();
    }

    public void render(Render3D render3D, boolean bl) {
        CrystalModels crystalModels = this.y();
        if (crystalModels != null) {
            crystalModels.render(render3D, bl);
        }
    }

    private CrystalModels W() {
        return u ? (U == null ? null : U.get()) : this.b;
    }

    private CrystalModels y() {
        return u ? (j == null ? null : j.get()) : this.b;
    }

    public static void useStreamedModels(Supplier<CrystalModels> supplier, Supplier<CrystalModels> supplier2) {
        if (!u) {
            throw new IllegalStateException("The streamed Crystal Chams host requires its bootstrap marker");
        }
        U = Objects.requireNonNull(supplier);
        j = Objects.requireNonNull(supplier2);
    }
}

