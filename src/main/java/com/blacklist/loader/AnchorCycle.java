/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

import com.blacklist.module.Module;

public interface AnchorCycle
extends AutoCloseable {
    public boolean active();

    public void tick(Host var1, boolean var2);

    public void clear(Host var1, String var2);

    public void forget();

    @Override
    default public void close() {
        this.forget();
    }

    public static interface Host {
        public Module module();

        public int delay();

        public boolean safeAnchor();

        public boolean airReplace();

        public double range();

        public boolean visible();

        public boolean autoSwitch();

        public void status(String var1);
    }
}

