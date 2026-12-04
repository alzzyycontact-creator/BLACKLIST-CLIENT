/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.render;

import com.blacklist.gui.HudOverlay;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.ModeSetting;

public final class TargetHUD
extends Module {
    public final ModeSetting equipmentPosition = this.addSetting(new ModeSetting("Equipment Pos", "Place the health and gear line above or below the health bar", "Above", "Above", "Below"));
    public final ModeSetting healthPosition = this.addSetting(new ModeSetting("Health Bar", "Place the health bar below or above the name", "Below", "Below", "Above"));
    public final ModeSetting handPosition = this.addSetting(new ModeSetting("Hands items", "Place hand items left or right of the armor", "Right", "Right", "Left"));

    public TargetHUD() {
        super("TargetHUD", "Shows info about whoever you last fought", Category.RENDER, -1);
    }

    @Override
    public void onDisable() {
        HudOverlay.clearTarget();
    }
}

