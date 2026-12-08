/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext
 *  net.minecraft.client.render.state.WorldRenderState
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.hit.HitResult
 */
package com.blacklist.loader;

import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.Render3D;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;

public interface SelectionOverlay
extends AutoCloseable {
    public void clear();

    public void extract(Settings var1, WorldExtractionContext var2, HitResult var3, boolean var4);

    public boolean replaces(BlockPos var1, WorldRenderState var2);

    public boolean glowing(WorldRenderState var1);

    public void render(Render3D var1, boolean var2, WorldRenderState var3);

    @Override
    default public void close() {
        this.clear();
    }

    public record Settings(NumberSetting transition, ModeSetting colorMode, ColorSetting color, NumberSetting opacity, NumberSetting width, BooleanSetting fill, NumberSetting fillOpacity, NumberSetting glow) {
    }
}

