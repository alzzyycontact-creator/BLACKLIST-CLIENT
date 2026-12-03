/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.gui.DrawContext;

public interface EntityHighlight
extends AutoCloseable {
    public void clear();

    public void tick(Settings var1, boolean var2);

    public boolean outlining();

    public int outlineColor(Settings var1, LivingEntity var2);

    public void renderBoxes(Settings var1);

    public void renderScreen(Settings var1, DrawContext var2, float var3);

    @Override
    default public void close() {
        this.clear();
    }

    public record Settings(ModeSetting mode, BooleanSetting players, BooleanSetting mobs, BooleanSetting animals, NumberSetting range, EspStyle style, NumberSetting limit, BooleanSetting healthBars, NumberSetting healthWidth, BooleanSetting healthText, BooleanSetting notifications) {
    }
}

