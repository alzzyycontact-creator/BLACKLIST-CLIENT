/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.VisualClock;
import java.util.List;
import java.util.function.Consumer;

public final class GradientChamsSettings {
    public final ColorSetting color1 = new ColorSetting("Color 1", "First gradient color", -16738561);
    public final ColorSetting color2 = new ColorSetting("Color 2", "Second gradient color", -16111496);
    public final NumberSetting lineWidth = GradientChamsSettings.I("Line Width", "Outline radius in screen pixels", 2.0, 1.0, 8.0, 0.5);
    public final NumberSetting outlineOpacity = GradientChamsSettings.I("Outline Opacity", "Silhouette border opacity", 1.0, 0.0, 1.0, 0.05);
    public final NumberSetting fillOpacity = GradientChamsSettings.I("Fill Opacity", "Gradient inside the silhouette", 0.25, 0.0, 1.0, 0.05);
    public final NumberSetting glowRadius = GradientChamsSettings.I("Glow Radius", "Gaussian halo radius in pixels", 12.0, 0.0, 32.0, 1.0);
    public final NumberSetting glowIntensity = GradientChamsSettings.I("Glow Intensity", "Soft halo strength", 0.75, 0.0, 1.0, 0.05);
    public final NumberSetting speed = GradientChamsSettings.I("Speed", "Gradient cycles per second", 0.5, 0.0, 3.0, 0.1);
    public final NumberSetting scale = GradientChamsSettings.I("Gradient Scale", "Gradient repetitions across the screen", 1.0, 0.25, 4.0, 0.25);
    private final Phase A = new Phase();

    public GradientChamsSettings(Consumer<Setting<?>> consumer) {
        for (Setting setting : List.of(this.color1, this.color2, this.lineWidth, this.outlineOpacity, this.fillOpacity, this.glowRadius, this.glowIntensity, this.speed, this.scale)) {
            consumer.accept(setting);
        }
        this.glowRadius.visibleWhen(() -> (Double)this.glowIntensity.getValue() > 0.0);
    }

    private static NumberSetting I(String string, String string2, double d, double d2, double d3, double d4) {
        return new NumberSetting(string, string2, d, d2, d3, d4);
    }

    public List<Setting<?>> colors() {
        return List.of(this.color1, this.color2);
    }

    public List<Setting<?>> shape() {
        return List.of(this.lineWidth, this.outlineOpacity, this.fillOpacity);
    }

    public List<Setting<?>> glow() {
        return List.of(this.glowRadius, this.glowIntensity);
    }

    public List<Setting<?>> motion() {
        return List.of(this.speed, this.scale);
    }

    public Frame frame(boolean bl) {
        return new Frame((Integer)this.color1.getValue(), (Integer)this.color2.getValue(), ((Double)this.lineWidth.getValue()).floatValue(), ((Double)this.scale.getValue()).floatValue(), ((Double)this.fillOpacity.getValue()).floatValue(), ((Double)this.outlineOpacity.getValue()).floatValue(), ((Double)this.glowRadius.getValue()).floatValue(), ((Double)this.glowIntensity.getValue()).floatValue(), this.A.advance(VisualClock.time(), (Double)this.speed.getValue()), bl);
    }

    public void resetPhase() {
        this.A.reset();
    }

    public static final class Phase {
        private double h = Double.NaN;
        private double P;

        public float advance(double d, double d2) {
            if (!Double.isFinite(d) || !Double.isFinite(d2)) {
                return (float)this.P;
            }
            if (Double.isFinite(this.h) && d >= this.h) {
                this.P = (this.P + (d - this.h) * Math.max(0.0, d2)) % 1.0;
            }
            this.h = d;
            return (float)this.P;
        }

        public void reset() {
            this.h = Double.NaN;
            this.P = 0.0;
        }
    }

    public record Frame(int color1, int color2, float lineWidth, float scale, float fill, float outline, float radius, float intensity, float phase, boolean entityColor) {
        public boolean glowing() {
            return this.radius > 0.0f && this.intensity > 0.0f;
        }
    }
}

