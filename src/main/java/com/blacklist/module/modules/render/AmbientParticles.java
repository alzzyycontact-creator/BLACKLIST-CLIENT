/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.AmbientParticleField;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;

public final class AmbientParticles
extends Module {
    private static AmbientParticles R;
    public final ModeSetting style = this.addSetting(new ModeSetting("Style", "Flying world ambience", "Both", "Both", "Sparkles", "Comets"));
    public final NumberSetting radius = this.K("Radius", "Spawn region in blocks", 12.0, 4.0, 32.0, 1.0);
    public final NumberSetting height = this.K("Height", "Spawn region height in blocks", 10.0, 2.0, 24.0, 1.0);
    public final NumberSetting density = this.K("Density", "Sparkles per second; fills the region on enable", 160.0, 0.0, 512.0, 1.0);
    public final NumberSetting lifetime = this.K("Lifetime", "Sparkle lifetime in seconds", 5.0, 1.0, 8.0, 0.25);
    public final NumberSetting speed = this.K("Speed", "Motion multiplier; zero freezes flight", 1.5, 0.0, 6.0, 0.1);
    public final NumberSetting verticalTravel = this.K("Vertical Travel", "Peak-to-peak rise and fall in blocks", 3.0, 0.0, 8.0, 0.25);
    public final NumberSetting sidewaysTravel = this.K("Sideways Travel", "Peak-to-peak sideways motion in blocks", 2.5, 0.0, 8.0, 0.25);
    public final NumberSetting motionPeriod = this.K("Motion Period", "Seconds per rise and fall at Speed 1", 5.0, 1.0, 12.0, 0.25);
    public final NumberSetting maximum = this.K("Maximum Particles", "Hard ambient sprite limit, independent of combat", 1536.0, 128.0, 2048.0, 64.0);
    public final NumberSetting size = this.K("Size", "Sparkle radius in blocks", 0.05, 0.015, 0.15, 0.005);
    public final NumberSetting comets = this.K("Comet Count", "Maximum simultaneous flying comets", 12.0, 0.0, 32.0, 1.0);
    public final NumberSetting trailLength = this.K("Trail Length", "Comet history in seconds", 0.8, 0.2, 2.0, 0.1);
    public final NumberSetting trailWidth = this.K("Trail Width", "Comet ribbon width in blocks", 0.025, 0.01, 0.08, 0.005);
    public final BooleanSetting theme = this.addSetting(new BooleanSetting("Theme Colors", "Use the current theme palette", true));
    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Sparkles and comet heads", -1517057));
    public final ColorSetting tailColor = this.addSetting(new ColorSetting("Tail Color", "Custom comet tails and sparkle fade", -6794006));
    public final NumberSetting opacity = this.K("Opacity", "Ambient effect strength", 0.7, 0.1, 1.0, 0.05);
    public final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Shared world glow", true));
    private final AmbientParticleField m = new AmbientParticleField();

    private NumberSetting K(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public AmbientParticles() {
        super("Ambient Particles", "Puts sparkles and comets around you", Category.VISUALS, -1);
        R = this;
        this.density.visibleWhen(() -> !this.style.is("Comets"));
        this.lifetime.visibleWhen(() -> !this.style.is("Comets"));
        for (Setting setting : new Setting[]{this.comets, this.trailLength, this.trailWidth}) {
            setting.visibleWhen(() -> !this.style.is("Sparkles"));
        }
        this.motionPeriod.visibleWhen(() -> (Double)this.verticalTravel.getValue() > 0.0 || (Double)this.sidewaysTravel.getValue() > 0.0);
        this.color.visibleWhen(() -> (Boolean)this.theme.getValue() == false);
        this.tailColor.visibleWhen(() -> (Boolean)this.theme.getValue() == false);
        this.theme.onChange(bl -> BlacklistLog.info("Ambient Particles", "Theme colors: {}", bl));
        this.style.onChange(string -> this.clear());
    }

    public AmbientParticleField.Options options() {
        return new AmbientParticleField.Options(!this.style.is("Comets"), !this.style.is("Sparkles"), (Double)this.radius.getValue(), (Double)this.height.getValue(), (Double)this.density.getValue(), (Double)this.lifetime.getValue(), (Double)this.speed.getValue(), (Double)this.size.getValue(), ((Double)this.comets.getValue()).intValue(), (Double)this.trailLength.getValue(), (Double)this.trailWidth.getValue(), (Boolean)this.theme.getValue() != false ? Theme.accent : (Integer)this.color.getValue(), (Boolean)this.theme.getValue() != false ? Theme.secondary : (Integer)this.tailColor.getValue(), (Double)this.opacity.getValue(), (Boolean)this.bloom.getValue(), (Double)this.verticalTravel.getValue(), (Double)this.sidewaysTravel.getValue(), (Double)this.motionPeriod.getValue(), ((Double)this.maximum.getValue()).intValue());
    }

    public static AmbientParticles getInstance() {
        return R;
    }

    public AmbientParticleField field() {
        return this.m;
    }

    public void clear() {
        this.m.clear();
    }

    @Override
    public void onTick() {
        if (this.isInGame() && !mc.isPaused()) {
            this.m.tick(AmbientParticles.mc.gameRenderer.getCamera().getCameraPos(), this.options());
        }
    }

    @Override
    public void onEnable() {
        this.clear();
        BlacklistLog.info("Ambient Particles", "Enabled {}; density={}/s; sprite limit={}; comets={}; vertical travel={} blocks", this.style.getValue(), this.density.getValue(), this.maximum.getValue(), this.comets.getValue(), this.verticalTravel.getValue());
    }

    @Override
    public void onDisable() {
        this.clear();
    }
}

