/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.world.WorldAutomation;

public interface AirPlacement
extends AutoCloseable {
    public void reset();

    public void tick(Host var1);

    @Override
    public void close();

    public static interface Host {
        public WorldAutomation module();

        public boolean ready();

        public boolean legit();

        public double range();

        public int delay();

        public void status(String var1);
    }
}

