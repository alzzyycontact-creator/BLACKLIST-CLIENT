/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.render;

import com.blacklist.gui.HudOverlay;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;

public final class TargetHUD
extends Module {
    public final BooleanSetting glow = this.addSetting(new BooleanSetting("Glow", "Pulsing accent halo behind the target card", true));
    public final NumberSetting glowStrength = this.addSetting(new NumberSetting("Glow Strength", "Halo intensity", 1.0, 0.2, 2.0, 0.1));
    public final ModeSetting equipmentPosition = this.addSetting(new ModeSetting("Equipment Pos", "Place the health and gear line above or below the health bar", "Above", "Above", "Below"));
    public final ModeSetting healthPosition = this.addSetting(new ModeSetting("Health Bar", "Place the health bar below or above the name", "Below", "Below", "Above"));
    public final ModeSetting handPosition = this.addSetting(new ModeSetting("Hands items", "Place hand items left or right of the armor", "Right", "Right", "Left"));

    public TargetHUD() {
        super("TargetHUD", "Compact opponent card: name, distance, health and separate absorption", Category.RENDER, -1);
        // Read legacy configuration without exposing controls removed by the compact layout.
        equipmentPosition.visibleWhen(() -> false);
        healthPosition.visibleWhen(() -> false);
        handPosition.visibleWhen(() -> false);
    }

    @Override
    public void onDisable() {
        HudOverlay.clearTarget();
    }
}

