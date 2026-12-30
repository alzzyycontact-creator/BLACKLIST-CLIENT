package com.blacklist.gui;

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

