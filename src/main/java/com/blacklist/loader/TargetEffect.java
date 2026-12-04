/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.Render3D;
import net.minecraft.entity.LivingEntity;

public interface TargetEffect
extends AutoCloseable {
    public void tick(Settings var1, LivingEntity var2);

    public void prepare(Settings var1, LivingEntity var2, float var3, boolean var4);

    public boolean glowing();

    public void render(Render3D var1, boolean var2);

    public void restyle();

    public void clear();

    @Override
    default public void close() {
        this.clear();
    }

    public record Settings(ModeSetting style, NumberSetting speed, NumberSetting width, NumberSetting rate, BooleanSetting bloom, BooleanSetting theme, ColorSetting color, ColorSetting end) {
    }
}

