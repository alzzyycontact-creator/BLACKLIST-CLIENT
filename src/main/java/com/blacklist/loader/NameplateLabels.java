/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.gui.DrawContext;

public interface NameplateLabels
extends AutoCloseable {
    public void clear();

    public boolean drew(int var1);

    public void render(Settings var1, DrawContext var2, float var3);

    @Override
    default public void close() {
        this.clear();
    }

    public record Settings(BooleanSetting players, BooleanSetting self, BooleanSetting mobs, BooleanSetting animals, BooleanSetting health, BooleanSetting distance, BooleanSetting items, NumberSetting range, NumberSetting scale, NumberSetting height, NumberSetting opacity, BooleanSetting background) {
    }
}

