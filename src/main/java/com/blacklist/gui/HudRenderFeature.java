/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui;

import com.blacklist.gui.HudOverlay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public interface HudRenderFeature
extends AutoCloseable {
    public void render(DrawContext var1, boolean var2, HudOverlay.Element var3, boolean var4);

    public void tick(MinecraftClient var1);

    @Override
    public void close();
}

