/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui;

import com.blacklist.gui.WorkspaceView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

public interface WorkspaceHost {
    public MinecraftClient client();

    public Screen screen();

    public int viewportWidth();

    public int viewportHeight();

    public boolean embeds(WorkspaceView var1);

    public void rememberView();

    public void close();

    public void openHudEditor();

    public void closeSelection();
}

