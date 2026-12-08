/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.screen.GenericContainerScreenHandler
 */
package com.blacklist.loader;

import com.blacklist.finding.ItemSelection;
import com.blacklist.module.Module;
import net.minecraft.screen.GenericContainerScreenHandler;

public interface SellRun
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public String status();

    public void serverClosed(int var1);

    @Override
    public void close();

    public static interface Host {
        public Module module();

        public boolean inGame();

        public ItemSelection.Policy policy();

        public long selectionRevision();

        public GenericContainerScreenHandler sellMenu();

        public String menuTitle();

        public String itemMode();

        public int minCycle();

        public int maxCycle();

        public int openWait();

        public boolean randomize();

        public boolean messages();

        public boolean stats();
    }
}

