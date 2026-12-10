/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.material;

import com.blacklist.material.TerrainMaterials;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;

public final class WetGround
extends Module {
    private static WetGround f;
    public final ModeSetting style = this.addSetting(new ModeSetting("Style", "Patches of puddles or a reflective sheet across exposed ground", "Puddles", "Puddles", "Flooded"));
    public final NumberSetting puddles = this.addSetting(new NumberSetting("Puddles", "Coverage of exposed ground, percent", 45.0, 0.0, 100.0, 5.0));
    public final NumberSetting wetness = this.addSetting(new NumberSetting("Wetness", "Soaked look: darker soil, wider puddles and mirror-like reflections, percent", 50.0, 0.0, 100.0, 5.0));
    public final NumberSetting shine = this.addSetting(new NumberSetting("Shine", "Strength of sky, world and sun reflections, percent", 70.0, 0.0, 100.0, 5.0));
    public final BooleanSetting reflections = this.addSetting(new BooleanSetting("World reflections", "Reflect visible trees, buildings and entities; costs GPU time", true));
    public final BooleanSetting raindrops = this.addSetting(new BooleanSetting("Raindrops", "Expanding rings disturb puddle reflections", true));
    public final BooleanSetting wetterInRain = this.addSetting(new BooleanSetting("Wetter in rain", "Rain increases puddle coverage and sheen", true));

    public WetGround() {
        super("Wet Ground", "Wet looking dirt, shiny puddles and raindrop ripples on open ground", Category.RENDER, -1);
        f = this;
        this.puddles.visibleWhen(() -> this.style.is("Puddles"));
    }

    @Override
    public String getStatus() {
        return this.isRuntimeActive() && TerrainMaterials.groundFailed() ? "Material fallback" : "";
    }

    public static WetGround getInstance() {
        return f;
    }

    @Override
    public void onEnable() {
        TerrainMaterials.activated();
    }

    @Override
    public void onDisable() {
        TerrainMaterials.releaseIfIdle();
    }
}

