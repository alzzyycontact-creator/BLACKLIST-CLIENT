/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.LightType
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Position
 *  net.minecraft.world.dimension.DimensionType$Skybox
 */
package com.blacklist.module.modules.render;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.DistanceFogRenderer;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import net.minecraft.world.LightType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Position;
import net.minecraft.world.dimension.DimensionType;

public final class DistanceFog
extends Module {
    private static DistanceFog J;
    public final NumberSetting start = this.C("Start Distance", "Clear range before fog begins, in blocks", 0.0, 0.0, 256.0, 4.0);
    public final NumberSetting end = this.C("End Distance", "Distance where fog reaches full density, in blocks", 48.0, 16.0, 1024.0, 8.0);
    public final NumberSetting height = this.C("Height", "Fog thins above sea level over this many blocks", 256.0, 8.0, 256.0, 4.0);
    public final NumberSetting sunGlow = this.C("Sun Glow", "Warm light scattered through the fog toward the sun", 0.45, 0.0, 1.0, 0.05);
    public final ModeSetting colorMode = this.addSetting(new ModeSetting("Color", "Sky follows the native and sky module fog color", "Sky", "Sky", "Custom"));
    public final ColorSetting color = this.addSetting(new ColorSetting("Custom Color", "Fog color when Color is Custom", -4601895));
    public final NumberSetting skyHeight = this.C("Sky Height", "Degrees above the horizon the fog covers the sky; zero keeps the sky clear", 30.0, 0.0, 30.0, 1.0);
    public final BooleanSetting clearSky = this.addSetting(new BooleanSetting("Clear Sky", "Keep vanilla fog from climbing high up the sky", true));
    public final BooleanSetting underground = this.addSetting(new BooleanSetting("Fade Underground", "Fade the fog where the camera cannot see the sky", true));
    public final ModeSetting dimension = this.addSetting(new ModeSetting("Dimension Filter", "Choose where the fog appears", "Overworld", "Overworld", "All"));
    public static final float CLEAR_SKY_END = 512.0f;
    public static final float DENSITY = 1.0f;
    private double d = 1.0;
    private double m = 1.0;
    private int A;

    private NumberSetting C(String string, String string2, double d, double d2, double d3, double d4) {
        return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
    }

    public DistanceFog() {
        super("Fog", "Adds soft fog in the distance without covering the sky", Category.VISUALS, -1);
        J = this;
        this.color.visibleWhen(() -> this.colorMode.is("Custom"));
    }

    public static DistanceFog getInstance() {
        return J;
    }

    public List<Setting<?>> distanceSettings() {
        return List.of(this.start, this.end);
    }

    public List<Setting<?>> atmosphereSettings() {
        return List.of(this.height, this.sunGlow, this.colorMode, this.color);
    }

    public List<Setting<?>> skySettings() {
        return List.of(this.skyHeight, this.clearSky);
    }

    public List<Setting<?>> advancedSettings() {
        return List.of(this.underground, this.dimension);
    }

    public boolean activeHere() {
        if (!this.isRuntimeActive() || mc == null || DistanceFog.mc.world == null) {
            return false;
        }
        return this.dimension.is("All") || DistanceFog.mc.world.getDimension().comp_5220() == DimensionType$Skybox.field_64386;
    }

    public static boolean clearsSky() {
        return J != null && (Boolean)DistanceFog.J.clearSky.getValue() != false && J.activeHere();
    }

    public float endDistance() {
        return (float)Math.max((Double)this.end.getValue(), (Double)this.start.getValue() + 8.0);
    }

    public float exposure(float f) {
        return (float)(this.m + (this.d - this.m) * (double)Math.clamp(f, 0.0f, 1.0f));
    }

    @Override
    public void onTick() {
        this.m = this.d;
        if (!this.isInGame()) {
            return;
        }
        double d = 1.0;
        if (((Boolean)this.underground.getValue()).booleanValue()) {
            BlockPos blockPos = BlockPos.ofFloored((Position)DistanceFog.mc.gameRenderer.getCamera().getCameraPos());
            d = DistanceFog.mc.world.isChunkLoaded(blockPos) ? Math.clamp((double)(DistanceFog.mc.world.getLightLevel(LightType.field_9284, blockPos) - 3) / 7.0, 0.0, 1.0) : this.d;
        }
        this.d += Math.clamp(d - this.d, -0.04, 0.04);
        if (this.A++ % 100 == 0 && Math.abs(d - this.d) > 0.5) {
            BlacklistLog.debug("Fog", "Underground fade toward {}", d);
        }
    }

    @Override
    public void onEnable() {
        this.m = 1.0;
        this.d = 1.0;
        this.A = 0;
        BlacklistLog.info("Fog", "Enabled; start={}; end={}; height={}; sky height={} degrees; clear sky={}", this.start.getValue(), Float.valueOf(this.endDistance()), this.height.getValue(), this.skyHeight.getValue(), this.clearSky.getValue());
    }

    @Override
    public void onDisable() {
        DistanceFogRenderer.close();
    }
}

