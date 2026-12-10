/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.Module;

public interface ElytraLaunch
extends AutoCloseable {
    public void attach(Host var1);

    public void enable();

    public void disable();

    public void tick();

    public String status();

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public int fireworkKey();

        public boolean autoStart();

        public boolean fastStart();

        public boolean combatRelaunch();

        public double relaunchDelay();

        public boolean relaunchFirework();

        public boolean autoFirework();

        public double delay();

        public boolean onlyWithTarget();

        public boolean onlyWhileGliding();

        public boolean frozen();

        public boolean claimedByOther();
    }
}

