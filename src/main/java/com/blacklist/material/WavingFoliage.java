/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.material;

import com.blacklist.material.TerrainMaterials;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;

public final class WavingFoliage
extends Module {
    private static WavingFoliage K;
    public final BooleanSetting leaves = this.addSetting(new BooleanSetting("Leaves", "Leaves and vines sway", true));
    public final BooleanSetting trees = this.addSetting(new BooleanSetting("Trees", "Bend natural trees from their planted base; log buildings stay still", true));
    public final BooleanSetting plants = this.addSetting(new BooleanSetting("Plants", "Grass, flowers, crops and saplings bend from their base", true));
    public final NumberSetting strength = this.addSetting(new NumberSetting("Strength", "How far foliage sways", 1.0, 0.2, 3.0, 0.1));
    public final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Wind animation speed", 1.0, 0.2, 3.0, 0.1));
    public final NumberSetting gusts = this.addSetting(new NumberSetting("Gusts", "Variation in wind strength, percent", 60.0, 0.0, 100.0, 5.0));

    public WavingFoliage() {
        super("Waving Foliage", "Makes trees, grass, flowers and crops sway in the wind", Category.RENDER, -1);
        K = this;
        this.trees.visibleWhen(() -> (Boolean)this.leaves.getValue());
        this.leaves.onChange(bl -> this.v());
        this.trees.onChange(bl -> this.v());
        this.plants.onChange(bl -> this.v());
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() && TerrainMaterials.isFailed() ? "Material fallback" : "";
    }

    public static WavingFoliage getInstance() {
        return K;
    }

    private void v() {
        TerrainMaterials.refreshTags();
    }

    @Override
    public void onEnable() {
        this.v();
    }

    @Override
    public void onDisable() {
        this.v();
        TerrainMaterials.releaseIfIdle();
    }
}

