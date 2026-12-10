/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public interface CartShot
extends AutoCloseable {
    public void tick(Host var1, long var2);

    public void explosion(Vec3d var1, float var2);

    public void done(Host var1, String var2);

    public void forget();

    @Override
    default public void close() {
        this.forget();
    }

    public static interface Host {
        public Module module();

        public boolean running();

        public boolean paused();

        public boolean visible();

        public double turnSpeed();

        public int charge();

        public double range();

        public boolean players();

        public boolean mobs();

        public double targetRange();

        public double minDamage();

        public boolean antiSelf();

        public double maxSelf();

        public void highlight(BlockPos var1);

        public void status(String var1);

        public void report(String var1);
    }
}

