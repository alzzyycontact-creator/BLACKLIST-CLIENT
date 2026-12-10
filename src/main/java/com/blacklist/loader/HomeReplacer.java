/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.Module;

public interface HomeReplacer
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void tick();

    public void disable();

    public int pendingSlot();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public boolean inGame();

        public int homeSlot();

        public boolean feedback();
    }
}

