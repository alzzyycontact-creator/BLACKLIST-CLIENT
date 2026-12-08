/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.loader;

import net.minecraft.client.gui.screen.Screen;

public interface InventoryWalk
extends AutoCloseable {
    public void tick(Host var1, Screen var2);

    public void release(Screen var1);

    @Override
    public void close();

    public static interface Host {
        public boolean sneak();

        public boolean sprint();

        public String blocked();

        public void report(String var1);
    }
}

