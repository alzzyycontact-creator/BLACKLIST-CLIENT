/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.BlockPos;

public interface AnchorPlanner
extends AutoCloseable {
    public void tick(Host var1);

    public void clear(Host var1, String var2);

    public void forget();

    @Override
    default public void close() {
        this.forget();
    }

    public static interface Host {
        public Module module();

        public double range();

        public int delay();

        public boolean autoSwitch();

        public boolean safeAnchor();

        public boolean obsidianShield();

        public boolean players();

        public boolean mobs();

        public double targetRange();

        public double minDamage();

        public boolean antiSelf();

        public double maxSelf();

        public boolean visible();

        public String pauseReason();

        public void highlight(BlockPos var1, BlockPos var2);

        public void engage(LivingEntity var1);

        public void status(String var1);
    }
}

