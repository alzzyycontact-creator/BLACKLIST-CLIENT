/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 */
package com.blacklist.loader;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

public interface TotemHover
extends AutoCloseable {
    public void swap(MinecraftClient var1, HandledScreen<?> var2, boolean var3, int var4);

    @Override
    default public void close() {
    }
}

