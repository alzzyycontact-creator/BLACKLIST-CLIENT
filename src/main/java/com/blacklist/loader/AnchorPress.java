/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.hit.BlockHitResult
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import net.minecraft.util.hit.BlockHitResult;

public interface AnchorPress
extends AutoCloseable {
    public boolean claimed();

    public void tick(Host var1, long var2);

    public void endPress();

    public void reset();

    @Override
    default public void close() {
        this.reset();
    }

    public static interface Host {
        public Module module();

        public long switchDelay();

        public long chargeDelay();

        public int totemSlot();

        public boolean autoExplode();

        public boolean spam();

        public BlockHitResult anchorTarget();

        public void status(String var1);
    }
}

