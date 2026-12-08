/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.loader;

import com.blacklist.loader.BlackjackRig;
import net.minecraft.client.MinecraftClient;

public interface BlackjackForceRig
extends BlackjackRig {
    public boolean hasImportedTemplates();

    public String importHotbar();

    public boolean visibleScreen(MinecraftClient var1);

    public void setForceOnlySide(String var1);
}

