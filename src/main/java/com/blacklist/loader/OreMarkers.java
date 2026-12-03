/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;

public interface OreMarkers
extends AutoCloseable {
    public static final String BASE_BLOCKS = "Base Blocks";

    public void reset();

    public void scan(Settings var1, Set<Block> var2);

    public void render(Settings var1);

    @Override
    default public void close() {
        this.reset();
    }

    public record Settings(NumberSetting range, NumberSetting maxOres, BooleanSetting oreColors, BooleanSetting labels, ModeSetting overlayStyle, EspStyle style, Map<Block, Integer> colors, Map<Block, String> groups) {
    }
}

