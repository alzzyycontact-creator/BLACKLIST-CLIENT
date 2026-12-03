/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.function.Predicate;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.gui.DrawContext;

public interface StorageHighlight
extends AutoCloseable {
    public void reset();

    public void invalidate();

    public void clear();

    public void tick(Settings var1);

    public boolean scanned(Object var1);

    public void draw(Settings var1);

    public void renderLabels(Settings var1, DrawContext var2);

    @Override
    default public void close() {
        this.clear();
    }

    public record Settings(Predicate<BlockEntity> included, NumberSetting range, NumberSetting limit, ModeSetting mode, BooleanSetting labels, NumberSetting labelRange, NumberSetting labelLimit, NumberSetting labelScale, BooleanSetting labelIcons, BooleanSetting labelOverlap, BooleanSetting boxes, BooleanSetting tracers, ModeSetting tracerOrigin, NumberSetting tracerRange, NumberSetting tracerLimit, EspStyle style) {
    }
}

