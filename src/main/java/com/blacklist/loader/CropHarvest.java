/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.world.WorldAutomation;

public interface CropHarvest
extends AutoCloseable {
    public void tick(Host var1);

    @Override
    public void close();

    public static interface Host {
        public WorldAutomation module();

        public boolean legit();

        public double range();

        public void status(String var1);
    }
}

