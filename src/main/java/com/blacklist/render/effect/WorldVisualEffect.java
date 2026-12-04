/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.state.CameraRenderState
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.render.effect;

import com.blacklist.render.Render3D;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.MinecraftClient;

public interface WorldVisualEffect {
    public String effectName();

    public void tick(MinecraftClient var1);

    public void prepare(float var1, CameraRenderState var2);

    public void render(Render3D var1, boolean var2);

    public boolean glowing();

    default public boolean soft() {
        return false;
    }

    public void clear();

    default public void reload() {
        this.clear();
    }
}

