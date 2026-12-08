/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.loader;

import net.minecraft.util.math.BlockPos;

public interface ToolSwitch
extends AutoCloseable {
    public void enable(Host var1);

    public void tick(Host var1);

    public void release(Host var1);

    public boolean beforeMine(Host var1, BlockPos var2);

    @Override
    public void close();

    public static interface Host {
        public boolean restore();

        public boolean protect();

        public boolean mining();
    }
}

