/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.material;

import com.blacklist.material.TerrainMaterials;
import com.blacklist.material.VolumetricWater;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;

public final class RealisticWater
extends Module {
    private static RealisticWater g;
    public final NumberSetting intensity = this.addSetting(new NumberSetting("Intensity", "Strength of the water material, percent", 100.0, 0.0, 100.0, 5.0));
    public final NumberSetting waves = this.addSetting(new NumberSetting("Waves", "Height of rolling surface waves, percent", 60.0, 0.0, 100.0, 5.0));
    public final BooleanSetting reflections = this.addSetting(new BooleanSetting("World reflections", "Reflect visible surroundings; costs GPU time", true));
    public final BooleanSetting foam = this.addSetting(new BooleanSetting("Foam", "Shoreline foam and waterfall streaks", true));
    public final BooleanSetting caustics = this.addSetting(new BooleanSetting("Caustics", "Sunlight patterns on the bed of shallow water", true));
    public final BooleanSetting underwater = this.addSetting(new BooleanSetting("Underwater", "Clear depth color, light shafts and caustics beneath water", true));
    public final BooleanSetting volumetric = this.addSetting(new BooleanSetting("Volumetric", "Poured or newly released water becomes persistent droplets; real fluid still controls swimming and drowning", false));

    public RealisticWater() {
        super("Realistic Water", "Gives water waves, reflections, refraction, darker deep spots and foam along the shore", Category.RENDER, -1);
        g = this;
        this.volumetric.onChange(bl -> {
            VolumetricWater.clear();
            TerrainMaterials.refreshTags();
        });
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() && TerrainMaterials.isFailed() ? "Material fallback" : "";
    }

    public static RealisticWater getInstance() {
        return g;
    }

    @Override
    public void onEnable() {
        TerrainMaterials.refreshTags();
    }

    @Override
    public void onDisable() {
        VolumetricWater.clear();
        TerrainMaterials.refreshTags();
        TerrainMaterials.releaseIfIdle();
    }

    public static boolean replacesUnderwaterOverlay() {
        RealisticWater realisticWater = g;
        return realisticWater != null && realisticWater.isRuntimeActive() && (Boolean)realisticWater.underwater.getValue() != false && TerrainMaterials.isReady();
    }
}

