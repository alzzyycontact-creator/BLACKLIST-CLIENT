/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.util.math.BlockPos;

public interface WaterDrain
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

        public NumberSetting range();

        public NumberSetting delay();

        public BooleanSetting waterlogged();

        public BooleanSetting ignoreOwn();

        public Long ownWater(BlockPos var1);

        public void pruneOwnWater(long var1);

        public void clearOwnWater();
    }
}

