/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.vehicle.AbstractBoatEntity
 */
package com.blacklist.loader;

import net.minecraft.entity.vehicle.AbstractBoatEntity;

public interface BoatSteering
extends AutoCloseable {
    public void fly(Host var1, AbstractBoatEntity var2);

    public void tick(Host var1);

    public void corrected(Host var1);

    public void release(Host var1, String var2);

    @Override
    public void close();

    public static interface Host {
        public double speed();

        public double verticalSpeed();

        public double fallSpeed();

        public int smoothing();

        public boolean antiKick();

        public void status(String var1);
    }
}

