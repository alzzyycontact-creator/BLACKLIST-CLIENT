/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.loader;

import net.minecraft.util.PlayerInput;
import net.minecraft.client.network.ClientPlayerEntity;

public interface CollisionBoost
extends AutoCloseable {
    public void reset();

    public void corrected(Host var1);

    public void tick(Host var1);

    public PlayerInput assistInput(Host var1, ClientPlayerEntity var2, PlayerInput var3);

    public void afterMovement(Host var1, ClientPlayerEntity var2);

    @Override
    default public void close() {
        this.reset();
    }

    public static interface Host {
        public double boost();

        public int limit();

        public boolean available();

        public void status(String var1);
    }
}

