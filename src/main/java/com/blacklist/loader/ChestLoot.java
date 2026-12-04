/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.Module;

public interface ChestLoot
extends AutoCloseable {
    public void attach(Host var1);

    public void tick();

    public void reset();

    @Override
    default public void close() {
        this.reset();
    }

    public static interface Host {
        public Module module();

        public boolean inGame();

        public int delay();
    }
}

