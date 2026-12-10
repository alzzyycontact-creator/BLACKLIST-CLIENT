/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.Frustum
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.GradientChamsSettings;
import com.blacklist.render.RenderBatch;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.Frustum;

public interface ChamsModels
extends AutoCloseable {
    public void prepare(Settings var1, float var2, Frustum var3, boolean var4);

    public boolean render(MatrixStack var1, RenderBatch var2, Object var3, Object var4);

    public boolean stale(Object var1, Object var2);

    public void clear();

    @Override
    default public void close() {
        this.clear();
    }

    public record Settings(BooleanSetting players, BooleanSetting mobs, NumberSetting range, NumberSetting limit, GradientChamsSettings appearance, BooleanSetting renderSelf, BooleanSetting teamColors, ModeSetting style, NumberSetting styleOpacity, NumberSetting patternScale, BooleanSetting throughWalls) {
    }
}

