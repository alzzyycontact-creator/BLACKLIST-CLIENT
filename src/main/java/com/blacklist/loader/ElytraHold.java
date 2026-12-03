/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.Module;

public interface ElytraHold
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public boolean holds();

    public String status();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public double distance();

        public boolean swapChestplate();

        public boolean useFirework();

        public boolean shouldFreeze();
    }
}

