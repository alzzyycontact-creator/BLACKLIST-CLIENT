package com.blacklist.loader;

import net.minecraft.client.MinecraftClient;

public interface BlackjackForceRig
extends BlackjackRig {
    public boolean hasImportedTemplates();

    public String importHotbar();

    public boolean visibleScreen(MinecraftClient var1);

    public void setForceOnlySide(String var1);
}

