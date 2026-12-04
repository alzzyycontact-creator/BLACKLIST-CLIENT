/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.Module;

public interface ElytraSwapCycle
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public String phaseStatus();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public boolean active();

        public double swapRange();

        public boolean startGliding();

        public boolean swapOnLanding();

        public boolean hotbarOnly();

        public boolean claimedByOther();

        public void status(String var1);
    }
}

