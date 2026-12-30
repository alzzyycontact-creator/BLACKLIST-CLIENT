package com.blacklist.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public interface HudRenderFeature
extends AutoCloseable {
    public void render(DrawContext var1, boolean var2, HudOverlay.Element var3, boolean var4);

    public void tick(MinecraftClient var1);

    @Override
    public void close();
}

